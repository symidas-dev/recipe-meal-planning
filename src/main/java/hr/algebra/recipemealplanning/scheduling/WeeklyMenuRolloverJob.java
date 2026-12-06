package hr.algebra.recipemealplanning.scheduling;

import hr.algebra.recipemealplanning.service.WeeklyMenuService;
import lombok.RequiredArgsConstructor;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

/**
 * Nightly rollover: guarantees that the week that is about to start has a board, and closes every board whose
 * week has already ended so history stays read-only.
 */
@DisallowConcurrentExecution
@RequiredArgsConstructor
public class WeeklyMenuRolloverJob implements Job {

    private static final Logger log = LoggerFactory.getLogger(WeeklyMenuRolloverJob.class);

    private final WeeklyMenuService weeklyMenuService;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        LocalDate today = LocalDate.now();
        LocalDate nextWeek = today.plusWeeks(1);

        try {
            weeklyMenuService.ensureWeeklyBoardForWeek(nextWeek);
        } catch (IllegalStateException concurrentCreation) {
            // the HTML flow can create the same week between the read and the write
            log.info("Next week's board was created concurrently: {}", concurrentCreation.getMessage());
        }

        int closed = weeklyMenuService.closeBoardsEndedBefore(currentWeekStart(today));
        log.info("Weekly rollover for {}: board for week of {} ensured, {} board(s) closed", today, nextWeek, closed);
    }

    static LocalDate currentWeekStart(LocalDate date) {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }
}
