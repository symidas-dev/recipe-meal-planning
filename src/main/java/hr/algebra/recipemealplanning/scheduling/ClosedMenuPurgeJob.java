package hr.algebra.recipemealplanning.scheduling;

import hr.algebra.recipemealplanning.service.WeeklyMenuService;
import lombok.RequiredArgsConstructor;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;

/**
 * Weekly retention job: closed boards older than eight weeks carry no reporting value and only grow the
 * grocery-list cascade.
 */
@DisallowConcurrentExecution
@RequiredArgsConstructor
public class ClosedMenuPurgeJob implements Job {

    private static final Logger log = LoggerFactory.getLogger(ClosedMenuPurgeJob.class);

    private static final int RETENTION_WEEKS = 8;

    private final WeeklyMenuService weeklyMenuService;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        LocalDate cutoff = LocalDate.now().minusWeeks(RETENTION_WEEKS);
        int purged = weeklyMenuService.purgeClosedBoardsOlderThan(cutoff);
        log.info("Closed menu purge: {} board(s) older than {} removed", purged, cutoff);
    }
}
