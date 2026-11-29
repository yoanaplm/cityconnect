package com.cityconnect.main.scheduling;

import com.cityconnect.main.activity.model.Activity;
import com.cityconnect.main.activity.service.ActivityService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ActivityScheduledTasks {
    private static final Logger log = LoggerFactory.getLogger(ActivityScheduledTasks.class);
    private final ActivityService activityService;
    private final CacheManager cacheManager;

    public ActivityScheduledTasks(ActivityService activityService, CacheManager cacheManager) {
        this.activityService = activityService;
        this.cacheManager = cacheManager;
    }

    @Scheduled(cron="${app.scheduling.digest-cron}")
    public void logDailyDigest(){
        List<Activity> startingSoon = activityService.getStartingWithinHours(24);
        log.info("Daily digest: {} activities start within next 24 hours",startingSoon.size());
        startingSoon.forEach(activity -> log.info("Starting soon: {} in {} at {}", activity.getTitle(), activity.getCity(), activity.getStartsAt()));


    }
    @Scheduled(fixedRateString = "${app.scheduling.cache-evict-ms}")
    public void clearUpcomingActivitiesCache(){
        Cache cache = cacheManager.getCache(ActivityService.UPCOMING_ACTIVITIES_CACHE);

        if (cache!=null){
            cache.clear();
            log.info("Cleared the upcoming activities cache");

        }
    }
}
