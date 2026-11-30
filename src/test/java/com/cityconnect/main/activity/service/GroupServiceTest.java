package com.cityconnect.main.activity.service;

import com.cityconnect.main.exception.AlreadyJoinedException;
import com.cityconnect.main.exception.GroupAlreadyExistsException;
import com.cityconnect.main.exception.GroupNotFoundException;
import com.cityconnect.main.group.dto.GroupView;
import com.cityconnect.main.group.model.CityGroup;
import com.cityconnect.main.group.repository.GroupRepository;
import com.cityconnect.main.group.service.GroupService;
import com.cityconnect.main.user.model.User;
import com.cityconnect.main.user.service.UserService;
import com.cityconnect.main.web.dto.GroupRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class GroupServiceTest {

    @Mock
    private GroupRepository groupRepository;
    @Mock
    private UserService userService;
    @InjectMocks
    private GroupService groupService;

    private final UUID userId = UUID.randomUUID();
    private final UUID groupId = UUID.randomUUID();

    @Test
    void create_savesGroupWithTheCreatorAsFirstMember() {
        User creator = buildUser(userId, "ani", "Innsbruck");
        when(userService.getById(userId)).thenReturn(creator);
        when(groupRepository.existsByNameAndCity("Hikers", "Innsbruck")).thenReturn(false);
        groupService.create(userId, buildRequest());
        ArgumentCaptor<CityGroup> captor = ArgumentCaptor.forClass(CityGroup.class);
        verify(groupRepository).save(captor.capture());
        CityGroup saved = captor.getValue();
        assertEquals("Hikers", saved.getName());
        assertEquals("Innsbruck", saved.getCity());
        assertSame(creator, saved.getCreator());
        assertTrue(saved.getMembers().contains(creator));
    }

    @Test
    void create_throwsWhenTheNameIsAlreadyUsedInTheCity() {
        when(userService.getById(userId)).thenReturn(buildUser(userId, "ani", "Innsbruck"));
        when(groupRepository.existsByNameAndCity("Hikers", "Innsbruck")).thenReturn(true);
        assertThrows(GroupAlreadyExistsException.class, () -> groupService.create(userId, buildRequest()));
        verify(groupRepository, never()).save(any(CityGroup.class));
    }

    @Test
    void getGroupsForUser_marksWhetherTheUserIsAMember() {
        User user = buildUser(userId, "ani", "Innsbruck");
        User other = buildUser(UUID.randomUUID(), "ben", "Innsbruck");
        CityGroup group = buildGroup("Innsbruck", other);
        group.getMembers().add(other);
        when(userService.getById(userId)).thenReturn(user);
        when(groupRepository.findAllByCity("Innsbruck")).thenReturn(List.of(group));
        List<GroupView> views = groupService.getGroupsForUser(userId);

        assertEquals(1, views.size());
        assertFalse(views.get(0).isJoined());
        assertEquals(List.of("ben"), views.get(0).getMemberUsernames());
    }

    @Test
    void getGroup_returnsTheViewOfAGroupInTheUsersCity() {
        User user = buildUser(userId, "ani", "Innsbruck");
        CityGroup group = buildGroup("Innsbruck", user);
        group.getMembers().add(user);
        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(userService.getById(userId)).thenReturn(user);
        GroupView view = groupService.getGroup(groupId, userId);
        assertEquals("Hikers", view.getName());
        assertEquals("ani", view.getCreatorUsername());
        assertTrue(view.isJoined());
    }

    @Test
    void join_addsTheUserToTheGroup() {
        User creator = buildUser(UUID.randomUUID(), "ben", "Innsbruck");
        User user = buildUser(userId, "ani", "Innsbruck");
        CityGroup group = buildGroup("Innsbruck", creator);
        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(userService.getById(userId)).thenReturn(user);
        groupService.join(groupId, userId);
        assertTrue(group.getMembers().contains(user));
    }

    @Test
    void join_throwsWhenTheUserIsAlreadyAMember() {
        User user = buildUser(userId, "ani", "Innsbruck");
        CityGroup group = buildGroup("Innsbruck", user);
        group.getMembers().add(user);
        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(userService.getById(userId)).thenReturn(user);
        assertThrows(AlreadyJoinedException.class, () -> groupService.join(groupId, userId));
    }

    @Test
    void join_throwsWhenTheGroupIsInAnotherCity() {
        User user = buildUser(userId, "ani", "Innsbruck");
        CityGroup group = buildGroup("Graz", user);
        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(userService.getById(userId)).thenReturn(user);
        assertThrows(GroupNotFoundException.class, () -> groupService.join(groupId, userId));
    }

    @Test
    void join_throwsWhenTheGroupDoesNotExist() {
        when(groupRepository.findById(groupId)).thenReturn(Optional.empty());
        assertThrows(GroupNotFoundException.class, () -> groupService.join(groupId, userId));
    }

    @Test
    void leave_removesTheUserFromTheGroup() {
        User user = buildUser(userId, "ani", "Innsbruck");
        CityGroup group = buildGroup("Innsbruck", user);
        group.getMembers().add(user);
        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(userService.getById(userId)).thenReturn(user);
        groupService.leave(groupId, userId);
        assertTrue(group.getMembers().isEmpty());
    }
    private User buildUser(UUID id, String username, String city) {
        User user = new User();
        ReflectionTestUtils.setField(user, "id", id);
        user.setUsername(username);
        user.setCity(city);
        return user;
    }
    private CityGroup buildGroup(String city, User creator) {
        CityGroup group = new CityGroup();
        group.setName("Hikers");
        group.setDescription("Weekend hikes");
        group.setCity(city);
        group.setCreator(creator);
        return group;
    }

    private GroupRequest buildRequest() {
        GroupRequest request = new GroupRequest();
        request.setName("Hikers");
        request.setDescription("Weekend hikes");
        return request;
    }

}
