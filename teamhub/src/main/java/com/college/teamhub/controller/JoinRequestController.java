package com.college.teamhub.controller;

import com.college.teamhub.dto.JoinRequestRequest;
import com.college.teamhub.dto.JoinRequestResponse;
import com.college.teamhub.service.JoinRequestService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class JoinRequestController {

    private final JoinRequestService joinRequestService;

    public JoinRequestController(JoinRequestService joinRequestService) {
        this.joinRequestService = joinRequestService;
    }

    @PostMapping("/join-requests")
    public JoinRequestResponse createJoinRequest(@RequestBody JoinRequestRequest request) {
        return joinRequestService.createJoinRequest(request);
    }

    @GetMapping("/join-requests/my")
    public List<JoinRequestResponse> getMyRequests() {
        return joinRequestService.getMyRequests();
    }

    @GetMapping("/teams/{teamId}/join-requests")
    public List<JoinRequestResponse> getPendingRequests(@PathVariable Long teamId) {
        return joinRequestService.getPendingRequests(teamId);
    }

    @PutMapping("/join-requests/{requestId}/accept")
    public JoinRequestResponse acceptJoinRequest(@PathVariable Long requestId) {
        return joinRequestService.acceptJoinRequest(requestId);
    }

    @PutMapping("/join-requests/{requestId}/reject")
    public JoinRequestResponse rejectJoinRequest(@PathVariable Long requestId) {
        return joinRequestService.rejectJoinRequest(requestId);
    }

    @DeleteMapping("/join-requests/{requestId}")
    public void deleteJoinRequest(@PathVariable Long requestId) {
        joinRequestService.deleteRequest(requestId);
    }
}