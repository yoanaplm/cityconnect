package com.cityconnect.main.group.dto;

import java.util.List;
import java.util.UUID;

public class GroupView {

    private final UUID id;
    private final String name;
    private final String description;
    private final String creatorUsername;
    private final List<String> memberUsernames;
    private final boolean joined;

    public GroupView(UUID id, String name, String description, String creatorUsername, List<String> memberUsernames, boolean joined) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.creatorUsername = creatorUsername;
        this.memberUsernames = memberUsernames;
        this.joined = joined;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getCreatorUsername() {
        return creatorUsername;
    }

    public List<String> getMemberUsernames() {
        return memberUsernames;
    }

    public boolean isJoined() {
        return joined;
    }
}
