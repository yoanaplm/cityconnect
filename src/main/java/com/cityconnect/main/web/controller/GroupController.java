package com.cityconnect.main.web.controller;

import com.cityconnect.main.group.service.GroupService;
import com.cityconnect.main.user.model.AuthenticationDetails;
import com.cityconnect.main.web.dto.GroupRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.UUID;

@Controller
@RequestMapping("/groups")
public class GroupController {
    private final GroupService groupService;

    public GroupController(GroupService groupService) {
        this.groupService = groupService;
    }

    @GetMapping
    public ModelAndView getGroupsPage(@AuthenticationPrincipal AuthenticationDetails details, Model model) {
        ModelAndView modelAndView = new ModelAndView("groups");
        modelAndView.addObject("groups", groupService.getGroupsForUser(details.getUserId()));
        return modelAndView;

    }

    @GetMapping("/new")
    public ModelAndView getCreatePage() {
        ModelAndView modelAndView = new ModelAndView("group-form");
        modelAndView.addObject("groupRequest", new GroupRequest());
        return modelAndView;
    }

    @PostMapping
    public ModelAndView create(@Valid GroupRequest groupRequest, BindingResult bindingResult, @AuthenticationPrincipal AuthenticationDetails details) {

        if (bindingResult.hasErrors()) {
            return new ModelAndView("group-form");

        }
        groupService.create(details.getUserId(), groupRequest);
        return new ModelAndView("redirect:/groups");

    }

    @GetMapping("/{id}")
    public ModelAndView getGroupPage(@PathVariable UUID id,
                                     @AuthenticationPrincipal AuthenticationDetails details) {
        ModelAndView modelAndView = new ModelAndView("group-details");
        modelAndView.addObject("group", groupService.getGroup(id, details.getUserId()));
        return modelAndView;
    }
    @PostMapping("/{id}/join")
    public ModelAndView join(@PathVariable UUID id,
                             @AuthenticationPrincipal AuthenticationDetails details) {
        groupService.join(id, details.getUserId());
        return new ModelAndView("redirect:/groups/" + id);
    }

    @PostMapping("/{id}/leave")
    public ModelAndView leave(@PathVariable UUID id,
                              @AuthenticationPrincipal AuthenticationDetails details) {
        groupService.leave(id, details.getUserId());
        return new ModelAndView("redirect:/groups");
    }
}
