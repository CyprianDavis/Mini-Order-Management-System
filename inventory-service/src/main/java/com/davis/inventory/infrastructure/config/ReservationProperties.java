package com.davis.inventory.infrastructure.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "inventory.reservation")
public class ReservationProperties {

    @NotNull(message = "Reservation expiry days must be configured")
    @Min(value = 1, message = "Reservation expiry days must be greater than zero")
    private Long expiryDays;

    @NotNull(message = "Reservation expiry check interval must be configured")
    @Min(value = 1, message = "Reservation expiry check interval must be greater than zero")
    private Long expiryCheckInterval;

}