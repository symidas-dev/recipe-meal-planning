package hr.algebra.recipemealplanning.config;

import hr.algebra.recipemealplanning.scheduling.ClosedMenuPurgeJob;
import hr.algebra.recipemealplanning.scheduling.WeeklyMenuRolloverJob;
import org.quartz.CronScheduleBuilder;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registers the two scheduled jobs with stable identities, so a restart updates the JDBC store instead of
 * duplicating the triggers.
 */
@Configuration
public class QuartzJobsConfiguration {

    public static final String WEEKLY_MENU_ROLLOVER = "weeklyMenuRollover";
    public static final String CLOSED_MENU_PURGE = "closedMenuPurge";

    @Bean
    public JobDetail weeklyMenuRolloverJobDetail() {
        return JobBuilder.newJob(WeeklyMenuRolloverJob.class)
                .withIdentity(WEEKLY_MENU_ROLLOVER)
                .withDescription("Opens next week's board every night and closes the boards that already ended")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger weeklyMenuRolloverTrigger(
            @Qualifier("weeklyMenuRolloverJobDetail") JobDetail weeklyMenuRolloverJobDetail) {
        return TriggerBuilder.newTrigger()
                .forJob(weeklyMenuRolloverJobDetail)
                .withIdentity(WEEKLY_MENU_ROLLOVER + "Trigger")
                .withSchedule(CronScheduleBuilder.cronSchedule("0 10 0 * * ?")
                        .withMisfireHandlingInstructionDoNothing())
                .build();
    }

    @Bean
    public JobDetail closedMenuPurgeJobDetail() {
        return JobBuilder.newJob(ClosedMenuPurgeJob.class)
                .withIdentity(CLOSED_MENU_PURGE)
                .withDescription("Purges closed boards older than eight weeks")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger closedMenuPurgeTrigger(
            @Qualifier("closedMenuPurgeJobDetail") JobDetail closedMenuPurgeJobDetail) {
        return TriggerBuilder.newTrigger()
                .forJob(closedMenuPurgeJobDetail)
                .withIdentity(CLOSED_MENU_PURGE + "Trigger")
                .withSchedule(CronScheduleBuilder.cronSchedule("0 40 3 ? * SUN")
                        .withMisfireHandlingInstructionDoNothing())
                .build();
    }
}
