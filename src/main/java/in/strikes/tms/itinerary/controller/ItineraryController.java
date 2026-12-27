package in.strikes.tms.itinerary.controller;

import in.strikes.tms.itinerary.dto.*;
import in.strikes.tms.itinerary.service.ItineraryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trips/{tripId}/itineraries")
@RequiredArgsConstructor
public class ItineraryController {

    private final ItineraryService itineraryService;

    @PostMapping
    public ResponseEntity<ItineraryResponse> createItinerary(@PathVariable Long tripId,
                                                             Authentication authentication,
                                                             @Valid @RequestBody CreateItineraryRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(itineraryService.createItinerary(tripId, authentication.getName(), request));
    }

    @GetMapping
    public ResponseEntity<List<ItineraryResponse>> getItineraries(@PathVariable Long tripId, Authentication authentication) {
        return ResponseEntity
                .ok(itineraryService.getItineraries(tripId, authentication.getName()));
    }

    @GetMapping("/{itineraryId}")
    public ResponseEntity<ItineraryResponse> getItinerary(@PathVariable Long tripId,
                                                          @PathVariable Long itineraryId,
                                                          Authentication authentication) {
        return ResponseEntity
                .ok(itineraryService.getItinerary(tripId, itineraryId, authentication.getName()));
    }

    @PutMapping("/{itineraryId}")
    public ResponseEntity<ItineraryResponse> updateItinerary(@PathVariable Long tripId,
                                                             @PathVariable Long itineraryId,
                                                             Authentication authentication,
                                                             @Valid @RequestBody UpdateItineraryRequest request) {
        return ResponseEntity
                .ok(itineraryService.updateItinerary(tripId, itineraryId, authentication.getName(), request));
    }

    @DeleteMapping("/{itineraryId}")
    public ResponseEntity<Void> deleteItinerary(@PathVariable Long tripId,
                                                @PathVariable Long itineraryId,
                                                Authentication authentication) {

        itineraryService.deleteItinerary(tripId, itineraryId, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{itineraryId}/activities")
    public ResponseEntity<ActivityResponse> createActivity(@PathVariable Long tripId,
                                                           @PathVariable Long itineraryId,
                                                           Authentication authentication,
                                                           @Valid @RequestBody CreateActivityRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(itineraryService.createActivity(tripId, itineraryId, authentication.getName(), request));
    }

    @GetMapping("/{itineraryId}/activities")
    public ResponseEntity<List<ActivityResponse>> getActivities(@PathVariable Long tripId,
                                                                @PathVariable Long itineraryId,
                                                                Authentication authentication) {
        return ResponseEntity
                .ok(itineraryService.getActivities(tripId, itineraryId, authentication.getName()));
    }

    @PutMapping("/{itineraryId}/activities/{activityId}")
    public ResponseEntity<ActivityResponse> updateActivity(@PathVariable Long tripId,
                                                           @PathVariable Long itineraryId,
                                                           @PathVariable Long activityId,
                                                           Authentication authentication,
                                                           @Valid @RequestBody UpdateActivityRequest request) {

        return ResponseEntity
                .ok(itineraryService.updateActivity(tripId, itineraryId, activityId, authentication.getName(), request));
    }

    @DeleteMapping("/{itineraryId}/activities/{activityId}")
    public ResponseEntity<Void> deleteActivity(@PathVariable Long tripId,
                                               @PathVariable Long itineraryId,
                                               @PathVariable Long activityId,
                                               Authentication authentication) {

        itineraryService.deleteActivity(tripId, itineraryId, activityId, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
