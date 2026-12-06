package com.name.backend.upgrade;

import jakarta.validation.constraints.PositiveOrZero;

public record UpgradeRequest(@PositiveOrZero float currentSpeed, @PositiveOrZero int currency) {
}
