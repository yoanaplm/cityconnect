package com.cityconnect.main.activity.service;

import com.cityconnect.main.activity.model.Activity;
import com.cityconnect.main.activity.repository.ActivityRepository;
import com.cityconnect.main.exception.ActivityNotFoundException;
import com.cityconnect.main.user.model.User;
import com.cityconnect.main.user.service.UserService;
import com.cityconnect.main.web.dto.ActivityRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ActivityService {

    public static final String UPCOMING_ACTIVITIES_CACHE = "upcomingActivities";
    private static final Logger log = LoggerFactory.getLogger(ActivityService.class);

    private final ActivityRepository activityRepository;
    private final UserService userService;

    public ActivityService(ActivityRepository activityRepository, UserService userService) {
        this.activityRepository = activityRepository;
        this.userService = userService;
    }

    @CacheEvict(value=UPCOMING_ACTIVITIES_CACHE,allEntries = true)
    @Transactional
    public Activity create(ActivityRequest request) {
        Activity activity = new Activity();
        activity.setTitle(request.getTitle());
        activity.setDescription(request.getDescription());
        activity.setCity(request.getCity());
        activity.setStartsAt(request.getStartsAt());
        activity.setCapacity(request.getCapacity());


        Activity saved = activityRepository.save(activity);
        log.info("Created activity {} in {}", saved.getTitle(), saved.getCity());
        return saved;
    }

    @Transactional(readOnly=true)
    public List<Activity> getAllUpcoming(){
        return activityRepository.findAllUpcoming(LocalDateTime.now());
    }


    @Cacheable(value = UPCOMING_ACTIVITIES_CACHE,key = "#userId")
    @Transactional(readOnly = true)
    public List<Activity> getUpcomingForUser(UUID userId) {
       log.info("Loading upcoming activities for user {}",userId);
        User user = userService.getById(userId);
        return activityRepository.findUpcomingByCity(user.getCity(), LocalDateTime.now());
    }
    @Transactional(readOnly = true)
    public Activity getById(UUID id) {
        return activityRepository.findById(id)
                .orElseThrow(() -> new ActivityNotFoundException("Activity not found."));
    }
    @Transactional(readOnly = true)
    public List<Activity> getStartingWithinHours(int hours) {
        LocalDateTime now = LocalDateTime.now();
        return activityRepository.findStartingBetween(now, now.plusHours(hours));
    }
}


