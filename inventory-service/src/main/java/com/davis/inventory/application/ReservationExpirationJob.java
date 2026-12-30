package com.davis.inventory.application;

import com.davis.inventory.domain.ReservationStatus;
import com.davis.inventory.infrastructure.persistence.ReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReservationExpirationJob {

    private final ReservationRepository reservationRepository;
    private final ReservationService reservationService;

    /**
     * Periodically identifies expired active reservations
     * and delegates their expiration to ReservationService.
     *
     * The interval is configured in milliseconds through
     * inventory.reservation.expiry-check-interval.
     */
    @Scheduled(
            fixedDelayString = "${inventory.reservation.expiry-check-interval}"
    )
    public void expireReservations() {

        // Capture the current time for this execution.
        OffsetDateTime now = OffsetDateTime.now();

        // Find active reservations whose expiry timestamps have passed.
        List<UUID> expiredReservationIds =
                reservationRepository.findExpiredReservationIds(
                        ReservationStatus.ACTIVE,
                        now
                );

        if (expiredReservationIds.isEmpty()) {
            log.info("No expired reservations found.");
            return;
        }

        log.info(
                "Found {} expired reservations to process.",
                expiredReservationIds.size()
        );

        // Process each reservation independently.
        for (UUID reservationId : expiredReservationIds) {
            try {
                reservationService.expireReservation(reservationId);

                log.info(
                        "Processed expiration for reservation: {}",
                        reservationId
                );

            } catch (Exception exception) {
                // Continue processing other reservations if one fails.
                log.error(
                        "Failed to expire reservation: {}",
                        reservationId,
                        exception
                );
            }
        }
    }
}

