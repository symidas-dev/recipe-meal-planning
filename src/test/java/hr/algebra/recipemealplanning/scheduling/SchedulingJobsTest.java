package hr.algebra.recipemealplanning.scheduling;

import hr.algebra.recipemealplanning.domain.entity.WeeklyMenu;
import hr.algebra.recipemealplanning.repository.RawIngredientRepository;
import hr.algebra.recipemealplanning.repository.RecipeRepository;
import hr.algebra.recipemealplanning.repository.WeeklyMenuRepository;
import hr.algebra.recipemealplanning.domain.service.GroceryListConsolidator;
import hr.algebra.recipemealplanning.service.WeeklyMenuService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.quartz.JobExecutionContext;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Quartz jobs: weekly rollover and closed-menu purge")
class SchedulingJobsTest {

    private static final LocalDate TODAY = LocalDate.now();
    private static final LocalDate MONDAY = TODAY.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

    @Mock
    private WeeklyMenuService weeklyMenuService;

    @Mock
    private WeeklyMenuRepository weeklyMenuRepository;

    @Mock
    private RecipeRepository recipeRepository;

    @Mock
    private RawIngredientRepository rawIngredientRepository;

    @Mock
    private GroceryListConsolidator groceryListConsolidator;

    @Mock
    private JobExecutionContext jobExecutionContext;

    @InjectMocks
    private WeeklyMenuService realService;

    private WeeklyMenu board(LocalDate weekStart) {
        return new WeeklyMenu(weekStart);
    }

    @Nested
    @DisplayName("WeeklyMenuRolloverJob")
    class RolloverTests {

        @Test
        @DisplayName("opens the board of the week that is about to start and closes the finished ones")
        void opensNextWeekAndClosesPastBoards() throws Exception {
            when(weeklyMenuService.closeBoardsEndedBefore(any(LocalDate.class))).thenReturn(3);

            new WeeklyMenuRolloverJob(weeklyMenuService).execute(jobExecutionContext);

            ArgumentCaptor<LocalDate> requestedWeek = ArgumentCaptor.forClass(LocalDate.class);
            verify(weeklyMenuService).ensureWeeklyBoardForWeek(requestedWeek.capture());
            assertThat(requestedWeek.getValue())
                    .as("the job asks for the week after today, never for today")
                    .isEqualTo(TODAY.plusWeeks(1));

            verify(weeklyMenuService).closeBoardsEndedBefore(MONDAY);
        }

        @Test
        @DisplayName("a board created concurrently by the HTML flow does not fail the job")
        void survivesConcurrentCreation() {
            when(weeklyMenuService.ensureWeeklyBoardForWeek(any(LocalDate.class)))
                    .thenThrow(new IllegalStateException("A weekly menu board already exists"));

            assertThatCode(() -> new WeeklyMenuRolloverJob(weeklyMenuService).execute(jobExecutionContext))
                    .doesNotThrowAnyException();

            verify(weeklyMenuService).closeBoardsEndedBefore(MONDAY);
        }
    }

    @Nested
    @DisplayName("ClosedMenuPurgeJob")
    class PurgeTests {

        @Test
        @DisplayName("purges what is older than eight weeks")
        void purgesOldClosedBoards() throws Exception {
            when(weeklyMenuService.purgeClosedBoardsOlderThan(any(LocalDate.class))).thenReturn(4);

            new ClosedMenuPurgeJob(weeklyMenuService).execute(jobExecutionContext);

            ArgumentCaptor<LocalDate> cutoff = ArgumentCaptor.forClass(LocalDate.class);
            verify(weeklyMenuService).purgeClosedBoardsOlderThan(cutoff.capture());
            assertThat(cutoff.getValue()).isEqualTo(TODAY.minusWeeks(8));
        }

        @Test
        @DisplayName("an empty history is not an error")
        void toleratesEmptyDatabase() {
            when(weeklyMenuService.purgeClosedBoardsOlderThan(any(LocalDate.class))).thenReturn(0);

            assertThatCode(() -> new ClosedMenuPurgeJob(weeklyMenuService).execute(jobExecutionContext))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("WeeklyMenuService operations behind the jobs")
    class ServiceOperationsTests {

        @Test
        @DisplayName("ensureWeeklyBoardForWeek returns the existing board instead of failing")
        void ensureIsIdempotent() {
            WeeklyMenu existing = board(MONDAY);
            when(weeklyMenuRepository.findByWeekStartDate(MONDAY)).thenReturn(Optional.of(existing));

            var result = realService.ensureWeeklyBoardForWeek(TODAY);

            assertThat(result.weekStartDate()).isEqualTo(MONDAY);
            verify(weeklyMenuRepository, never()).save(any(WeeklyMenu.class));
        }

        @Test
        @DisplayName("ensureWeeklyBoardForWeek creates the Monday board when the week is empty")
        void ensureCreates() {
            when(weeklyMenuRepository.findByWeekStartDate(MONDAY)).thenReturn(Optional.empty());
            when(weeklyMenuRepository.save(any(WeeklyMenu.class))).thenAnswer(invocation -> invocation.getArgument(0));

            var result = realService.ensureWeeklyBoardForWeek(TODAY);

            assertThat(result.weekStartDate()).isEqualTo(MONDAY);
            assertThat(result.isClosed()).isFalse();
        }

        @Test
        @DisplayName("closeBoardsEndedBefore closes every open board the query returns")
        void closesOpenBoards() {
            WeeklyMenu previousWeek = board(MONDAY.minusWeeks(1));
            WeeklyMenu twoWeeksAgo = board(MONDAY.minusWeeks(2));
            when(weeklyMenuRepository.findOpenBoardsStartingBefore(MONDAY))
                    .thenReturn(List.of(previousWeek, twoWeeksAgo));

            int closed = realService.closeBoardsEndedBefore(MONDAY);

            assertThat(closed).isEqualTo(2);
            assertThat(previousWeek.isClosed()).isTrue();
            assertThat(twoWeeksAgo.isClosed()).isTrue();
            verify(weeklyMenuRepository).saveAll(List.of(previousWeek, twoWeeksAgo));
        }

        @Test
        @DisplayName("purgeClosedBoardsOlderThan deletes the boards the query returns")
        void purgesClosedBoards() {
            WeeklyMenu old = board(MONDAY.minusWeeks(10));
            when(weeklyMenuRepository.findClosedBoardsStartingBefore(MONDAY.minusWeeks(8)))
                    .thenReturn(List.of(old));

            int purged = realService.purgeClosedBoardsOlderThan(MONDAY.minusWeeks(8));

            assertThat(purged).isEqualTo(1);
            verify(weeklyMenuRepository).deleteAll(List.of(old));
        }

        @Test
        @DisplayName("purgeClosedBoardsOlderThan does not touch the repository when nothing matches")
        void purgeIsNoOpWhenEmpty() {
            when(weeklyMenuRepository.findClosedBoardsStartingBefore(any(LocalDate.class))).thenReturn(List.of());

            assertThat(realService.purgeClosedBoardsOlderThan(MONDAY)).isZero();
            verify(weeklyMenuRepository, never()).deleteAll(anyList());
            verifyNoInteractions(rawIngredientRepository, groceryListConsolidator, recipeRepository);
        }
    }
}
