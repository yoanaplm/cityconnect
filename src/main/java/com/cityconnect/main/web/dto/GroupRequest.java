package com.cityconnect.main.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class GroupRequest {


    @NotBlank(message = "Name required")
    @Size(max=50, message = "The name can have up to 50 characters.")
    private String name;


    @NotBlank(message = "Description required")
    @Size(max=500,message = "The description can have up to 500 characters")
    private String description;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
