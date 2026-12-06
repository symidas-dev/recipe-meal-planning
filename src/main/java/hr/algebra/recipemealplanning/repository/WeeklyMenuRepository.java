package hr.algebra.recipemealplanning.repository;

import hr.algebra.recipemealplanning.domain.entity.WeeklyMenu;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WeeklyMenuRepository extends JpaRepository<WeeklyMenu, Long> {

    Optional<WeeklyMenu> findByWeekStartDate(LocalDate targetWeekStartDate);

    // Explicit queries: the entity field is `isClosed`, and a derived name would read as `findByIsClosed...`
    @Query("""
            SELECT openMenu FROM WeeklyMenu openMenu
            WHERE openMenu.weekStartDate < :cutoff AND openMenu.isClosed = false
            """)
    List<WeeklyMenu> findOpenBoardsStartingBefore(@Param("cutoff") LocalDate cutoff);

    @Query("""
            SELECT closedMenu FROM WeeklyMenu closedMenu
            WHERE closedMenu.weekStartDate < :cutoff AND closedMenu.isClosed = true
            """)
    List<WeeklyMenu> findClosedBoardsStartingBefore(@Param("cutoff") LocalDate cutoff);

    Page<WeeklyMenu> findByIsClosedFalse(Pageable pageable);

    @Query("""
            SELECT calendarMenu FROM WeeklyMenu calendarMenu
            LEFT JOIN FETCH calendarMenu.slots calendarSlot
            LEFT JOIN FETCH calendarSlot.recipe assignedRecipe
            WHERE calendarMenu.id = :weeklyMenuId
            """)
    Optional<WeeklyMenu> findMenuWithCalendarSlots(@Param("weeklyMenuId") Long weeklyMenuId);
}
