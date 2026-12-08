package in.strikes.tms.invitation.dto;

import in.strikes.tms.invitation.entity.InvitationStatus;
import in.strikes.tms.trip.entity.TripMemberRole;

import java.time.LocalDateTime;

public record InvitationResponse(
        Long invitationId,
        Long tripId,
        String inviteeEmail,
        TripMemberRole proposedRole,
        InvitationStatus status,
        LocalDateTime expiresAt
) {}
