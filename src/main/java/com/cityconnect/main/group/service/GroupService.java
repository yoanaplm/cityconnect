package com.cityconnect.main.group.service;

import com.cityconnect.main.exception.AlreadyJoinedException;
import com.cityconnect.main.exception.GroupAlreadyExistsException;
import com.cityconnect.main.exception.GroupNotFoundException;
import com.cityconnect.main.group.dto.GroupView;
import com.cityconnect.main.group.model.CityGroup;
import com.cityconnect.main.group.repository.GroupRepository;
import com.cityconnect.main.user.model.User;
import com.cityconnect.main.user.service.UserService;
import com.cityconnect.main.web.dto.GroupRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class GroupService {

    private static final Logger log = LoggerFactory.getLogger(GroupService.class);

    private final GroupRepository groupRepository;
    private final UserService userService;

    public GroupService(GroupRepository groupRepository, UserService userService) {
        this.groupRepository = groupRepository;
        this.userService = userService;
    }


    @Transactional
    public void create(UUID creatorId, GroupRequest request) {
        User creator = userService.getById(creatorId);

        if (groupRepository.existsByNameAndCity(request.getName(), creator.getCity())) {
            throw new GroupAlreadyExistsException("A group with this name already exists in your city.");
        }

        CityGroup group = new CityGroup();
        group.setName(request.getName());
        group.setDescription(request.getDescription());
        group.setCity(creator.getCity());
        group.setCreator(creator);
        group.getMembers().add(creator);
        groupRepository.save(group);
        log.info("User {} created group {} in {}", creator.getUsername(), group.getName(), group.getCity());
    }

    @Transactional(readOnly = true)
    public List<GroupView> getGroupsForUser(UUID userId) {
        User user = userService.getById(userId);
        return groupRepository.findAllByCity(user.getCity())
                .stream()
                .map(group -> toView(group, userId))
                .toList();
    }

    @Transactional(readOnly = true)
    public GroupView getGroup(UUID groupId, UUID userId) {
        return toView(findGroup(groupId, userId), userId);
    }

    @Transactional
    public void join(UUID groupId, UUID userId){
        CityGroup group = findGroup(groupId,userId);
        if(isMember(group,userId)){
            throw new AlreadyJoinedException("You are already a member of this group.");
        }
        group.getMembers().add(userService.getById(userId));
        log.info("User {} joined group {}.",userId,group.getName());
    }

    @Transactional
    public void leave(UUID groupId, UUID userId){
        CityGroup group = findGroup(groupId,userId);
        group.getMembers().removeIf(member ->  member.getId().equals(userId));
        log.info("User {} left group {}.",userId,group.getName());

    }
    private CityGroup findGroup(UUID groupId, UUID userId) {
        CityGroup group = groupRepository.findById(groupId)
                .orElseThrow(() -> new GroupNotFoundException("Group not found."));

        User user = userService.getById(userId);
        if (!group.getCity().equalsIgnoreCase(user.getCity())) {
            throw new GroupNotFoundException("Group not found.");
        }
        return group;
    }
    private boolean isMember(CityGroup group, UUID userId) {
        return group.getMembers().stream().anyMatch(member -> member.getId().equals(userId));
    }

    private GroupView toView(CityGroup group, UUID userId) {
        List<String> usernames = group.getMembers().stream()
                .map(User::getUsername)
                .sorted()
                .toList();

        return new GroupView(group.getId(), group.getName(), group.getDescription(),
                group.getCreator().getUsername(), usernames, isMember(group, userId));
    }
}


