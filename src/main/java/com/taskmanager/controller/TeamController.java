package com.taskmanager.controller;

import com.taskmanager.dto.team.*;
import com.taskmanager.service.TeamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService teamService;

    @PostMapping
    public TeamResponse createTeam(Authentication auth, @Valid @RequestBody TeamRequest request) {
        return teamService.createTeam(auth.getName(), request);
    }

    @GetMapping
    public List<TeamResponse> getMyTeams(Authentication auth) {
        return teamService.getMyTeams(auth.getName());
    }

    @PostMapping("/{teamId}/members")
    public void addMember(Authentication auth, @PathVariable Long teamId, @Valid @RequestBody AddMemberRequest request) {
        teamService.addMember(teamId, auth.getName(), request);
    }
}
