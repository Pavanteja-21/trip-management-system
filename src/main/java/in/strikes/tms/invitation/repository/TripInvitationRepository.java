package in.strikes.tms.invitation.repository;

import in.strikes.tms.invitation.entity.InvitationStatus;
import in.strikes.tms.invitation.entity.TripInvitation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TripInvitationRepository extends JpaRepository<TripInvitation, Long> {

    List<TripInvitation> findByInviteeEmailIgnoreCase(String inviteeEmail);

    List<TripInvitation> findByTripId(Long tripId);

    Optional<TripInvitation> findByIdAndInviteeEmailIgnoreCase(Long id, String inviteeEmail);

    Optional<TripInvitation> findByTokenHash(String tokenHash);

    Boolean existsByTrip_IdAndInviteeEmailIgnoreCaseAndStatus(Long tripId, String inviteeEmail, InvitationStatus status);
}
