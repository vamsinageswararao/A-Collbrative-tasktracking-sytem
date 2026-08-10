package com.taskmanager.service;

import com.taskmanager.dto.team.*;
import com.taskmanager.entity.*;
import com.taskmanager.exception.*;
import com.taskmanager.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TeamService {

    private final TeamRepository teamRepository;
    private final TeamMembershipRepository membershipRepository;
    private final UserRepository userRepository;

    public TeamResponse createTeam(String creatorEmail, TeamRequest request) {
        User creator = userRepository.findByEmail(creatorEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Team team = Team.builder().name(request.getName()).description(request.getDescription()).createdBy(creator).build();
        teamRepository.save(team);

        // creator becomes ADMIN automatically
        membershipRepository.save(TeamMembership.builder().user(creator).team(team).role(Role.ADMIN).build());

        return toResponse(team);
    }

    public List<TeamResponse> getMyTeams(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return membershipRepository.findByUserId(user.getId()).stream()
                .map(m -> toResponse(m.getTeam())).toList();
    }

    public void addMember(Long teamId, String requesterEmail, AddMemberRequest request) {
        Team team = teamRepository.findById(teamId).orElseThrow(() -> new ResourceNotFoundException("Team not found"));
        requireAdmin(teamId, requesterEmail);

        User newMember = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (membershipRepository.existsByUserIdAndTeamId(newMember.getId(), teamId)) {
            throw new BadRequestException("User already in team");
        }

        Role role = Role.valueOf(request.getRole().toUpperCase());
        membershipRepository.save(TeamMembership.builder().user(newMember).team(team).role(role).build());
    }

    public void requireMember(Long teamId, String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (!membershipRepository.existsByUserIdAndTeamId(user.getId(), teamId)) {
            throw new BadRequestException("Not a member of this team");
        }
    }

    public void requireAdmin(Long teamId, String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        TeamMembership membership = membershipRepository.findByUserIdAndTeamId(user.getId(), teamId)
                .orElseThrow(() -> new BadRequestException("Not a member of this team"));
        if (membership.getRole() != Role.ADMIN) {
            throw new BadRequestException("Admin role required");
        }
    }

    private TeamResponse toResponse(Team team) {
        return TeamResponse.builder().id(team.getId()).name(team.getName())
                .description(team.getDescription())
                .createdBy(team.getCreatedBy() != null ? team.getCreatedBy().getName() : null)
                .build();
    }
}
