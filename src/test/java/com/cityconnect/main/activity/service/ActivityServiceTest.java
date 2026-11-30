package com.cityconnect.main.activity.service;

import com.cityconnect.main.activity.model.Activity;
import com.cityconnect.main.activity.repository.ActivityRepository;
import com.cityconnect.main.exception.ActivityNotFoundException;
import com.cityconnect.main.user.model.User;
import com.cityconnect.main.user.service.UserService;
import com.cityconnect.main.web.dto.ActivityRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)

public class ActivityServiceTest {
    @Mock
    private ActivityRepository activityRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private ActivityService activityService;

    @Test
    void create_savesTheActivityWithTheRequestData() {
        ActivityRequest request = new ActivityRequest();
        request.setTitle("Evening run");
        request.setDescription("Easy pace");
        request.setCity("Innsbruck");
        request.setStartsAt(LocalDateTime.now().plusDays(2));
        request.setCapacity(10);
        when(activityRepository.save(any(Activity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Activity saved = activityService.create(request);
        assertEquals("Evening run", saved.getTitle());
        assertEquals("Innsbruck", saved.getCity());
        assertEquals(10, saved.getCapacity());

    }
    @Test
    void getAllUpcoming_returnsTheActivitiesFromTHeRepository(){
        List<Activity> activities = List.of(new Activity());
        when(activityRepository.findAllUpcoming(any(LocalDateTime.class))).thenReturn(activities);

        assertSame(activities,activityService.getAllUpcoming());
    }
    @Test
    void getUpcomingForUser_usesTheCityOfTheUser(){
        UUID userId=UUID.randomUUID();
        User user = new User();
        user.setCity("Innsbruck");
        List<Activity> activities = List.of(new Activity());
        when(userService.getById(userId)).thenReturn(user);
        when(activityRepository.findUpcomingByCity(eq("Innsbruck"),any(LocalDateTime.class))).thenReturn(activities);

        assertSame(activities,activityService.getUpcomingForUser(userId));
    }

    @Test
    void getById_returnsTheActivity(){
        UUID id=UUID.randomUUID();
        Activity activity=new Activity();
        when(activityRepository.findById(id)).thenReturn(Optional.of(activity));

        assertSame(activity,activityService.getById(id));
    }
    @Test
    void getById_throwsWhenActivityDoesNotExist(){
        UUID id = UUID.randomUUID();
        when(activityRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ActivityNotFoundException.class, () -> activityService.getById(id));
    }

    @Test
    void getStartingWithinHours_returnsTheActivitiesFromTheRepository() {
        List<Activity> activities = List.of(new Activity());
        when(activityRepository.findStartingBetween(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(activities);

        assertSame(activities, activityService.getStartingWithinHours(24));
    }
}
