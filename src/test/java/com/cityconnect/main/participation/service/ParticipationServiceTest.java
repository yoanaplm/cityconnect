package com.cityconnect.main.participation.service;

import com.cityconnect.main.activity.model.Activity;
import com.cityconnect.main.activity.service.ActivityService;
import com.cityconnect.main.exception.AlreadyJoinedException;
import com.cityconnect.main.exception.ParticipationNotFoundException;
import com.cityconnect.main.exception.ParticipationUnavailableException;
import com.cityconnect.main.participation.client.ParticipationClient;
import com.cityconnect.main.participation.dto.MyParticipation;
import com.cityconnect.main.participation.dto.ParticipationRequest;
import com.cityconnect.main.participation.dto.ParticipationResponse;
import com.cityconnect.main.participation.dto.ParticipationStatus;
import feign.FeignException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ParticipationServiceTest {

    @Mock
    private ParticipationClient participationClient;
    @Mock
    private ActivityService activityService;

    @InjectMocks
    private ParticipationService participationService;


    private final UUID userId = UUID.randomUUID();
    private final UUID activityId = UUID.randomUUID();
    private final UUID registrationId = UUID.randomUUID();


    @Test
    void join_sendsTheActivityCapacityAndReturnsTheResponse(){
        Activity activity = buildActivity();
        ParticipationResponse response= buildResponse(ParticipationStatus.CONFIRMED);
        when(activityService.getById(activityId)).thenReturn(activity);
        when(participationClient.register(any(ParticipationRequest.class))).thenReturn(response);
        ParticipationResponse result= participationService.join(userId,activityId);
        ArgumentCaptor<ParticipationRequest> captor = ArgumentCaptor.forClass(ParticipationRequest.class);
        verify(participationClient).register(captor.capture());
        assertEquals(userId, captor.getValue().getUserId());
        assertEquals(activityId, captor.getValue().getActivityId());
        assertEquals(5, captor.getValue().getCapacity());
        assertSame(response, result);
    }
    @Test
    void join_throwsAlreadyJoinedWhenTheMicroserviceAnswersWithConflict() {
        when(activityService.getById(activityId)).thenReturn(buildActivity());
        when(participationClient.register(any(ParticipationRequest.class)))
                .thenThrow(mock(FeignException.Conflict.class));

        assertThrows(AlreadyJoinedException.class, () -> participationService.join(userId, activityId));
    }
    @Test
    void join_throwsUnavailableWhenTheMicroserviceFails() {
        when(activityService.getById(activityId)).thenReturn(buildActivity());
        when(participationClient.register(any(ParticipationRequest.class)))
                .thenThrow(mock(FeignException.class));

        assertThrows(ParticipationUnavailableException.class, () -> participationService.join(userId, activityId));
    }

    @Test
    void getMyParticipations_combinesTheRegistrationWithTheActivityData() {
        when(participationClient.getForUser(userId))
                .thenReturn(List.of(buildResponse(ParticipationStatus.WAITLISTED)));
        when(activityService.getById(activityId)).thenReturn(buildActivity());

        List<MyParticipation> result = participationService.getMyParticipations(userId);

        assertEquals(1, result.size());
        assertEquals("Evening run", result.get(0).getActivityTitle());
        assertEquals(ParticipationStatus.WAITLISTED, result.get(0).getStatus());
    }
    @Test
    void getMyParticipations_throwsUnavailableWhenTheMicroserviceFails() {
        when(participationClient.getForUser(userId)).thenThrow(mock(FeignException.class));

        assertThrows(ParticipationUnavailableException.class, () -> participationService.getMyParticipations(userId));
    }
    @Test
    void cancel_cancelsARegistrationOfTheUser() {
        when(participationClient.getForUser(userId))
                .thenReturn(List.of(buildResponse(ParticipationStatus.CONFIRMED)));

        participationService.cancel(userId, registrationId);

        verify(participationClient).cancel(registrationId);
    }

    @Test
    void cancel_throwsWhenTheRegistrationBelongsToSomeoneElse() {
        when(participationClient.getForUser(userId)).thenReturn(List.of());

        assertThrows(ParticipationNotFoundException.class, () -> participationService.cancel(userId, registrationId));

        verify(participationClient, never()).cancel(any(UUID.class));
    }

    @Test
    void cancel_throwsNotFoundWhenTheMicroserviceDoesNotKnowTheRegistration() {
        when(participationClient.getForUser(userId))
                .thenReturn(List.of(buildResponse(ParticipationStatus.CONFIRMED)));
        doThrow(mock(FeignException.NotFound.class)).when(participationClient).cancel(registrationId);

        assertThrows(ParticipationNotFoundException.class, () -> participationService.cancel(userId, registrationId));
    }

    @Test
    void cancel_throwsUnavailableWhenTheMicroserviceFails() {
        when(participationClient.getForUser(userId))
                .thenReturn(List.of(buildResponse(ParticipationStatus.CONFIRMED)));
        doThrow(mock(FeignException.class)).when(participationClient).cancel(registrationId);

        assertThrows(ParticipationUnavailableException.class, () -> participationService.cancel(userId, registrationId));
    }



    private Activity buildActivity() {
        Activity activity = new Activity();
        ReflectionTestUtils.setField(activity, "id", activityId);
        activity.setTitle("Evening run");
        activity.setCity("Innsbruck");
        activity.setStartsAt(LocalDateTime.now().plusDays(1));
        activity.setCapacity(5);
        return activity;
    }

    private ParticipationResponse buildResponse(ParticipationStatus status) {
        ParticipationResponse response = new ParticipationResponse();
        response.setId(registrationId);
        response.setUserId(userId);
        response.setActivityId(activityId);
        response.setStatus(status);
        return response;
    }
}
