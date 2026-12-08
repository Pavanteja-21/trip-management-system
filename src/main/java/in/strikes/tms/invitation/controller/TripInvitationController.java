package in.strikes.tms.invitation.controller;

import in.strikes.tms.invitation.dto.InvitationResponse;
import in.strikes.tms.invitation.dto.InviteMemberRequest;
import in.strikes.tms.invitation.service.TripInvitationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/trips/{tripId}/invitations")
public class TripInvitationController {

    private final TripInvitationService tripInvitationService;

    // Create Invitation & send email
    @PostMapping
    public ResponseEntity<InvitationResponse> inviteMember(@PathVariable Long tripId,
                                                          @Valid @RequestBody InviteMemberRequest request,
                                                          Authentication authentication) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(tripInvitationService.inviteMember(tripId, request, getAuthenticationEmail(authentication)));
    }

    // Accept Invitation
    @PostMapping("/accept")
    public ResponseEntity<InvitationResponse> acceptInvitation(@PathVariable Long tripId,
                                                               @RequestParam String token,
                                                               Authentication authentication) {
       InvitationResponse response = tripInvitationService.acceptInvitation(token, getAuthenticationEmail(authentication));

       if(!response.tripId().equals(tripId)) {
           throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invitation doesn't belongs to this trip");
       }

       return ResponseEntity.ok(response);
    }

    // Reject Invitation
    @PostMapping("/reject")
    public ResponseEntity<InvitationResponse> rejectInvitation(@PathVariable Long tripId,
                                                               @RequestParam String token,
                                                               Authentication authentication) {
        InvitationResponse response = tripInvitationService.rejectInvitation(token, getAuthenticationEmail(authentication));

        if(!response.tripId().equals(tripId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invitation doesn't belongs to this trip");
        }

        return ResponseEntity.ok(response);
    }

    private String getAuthenticationEmail(Authentication authentication) {
        if(authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication is required");
        }

        return authentication.getName();
    }
}
