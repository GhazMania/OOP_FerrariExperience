package com.name.backend.upgrade;

/** success=false is a normal game outcome (not enough coins / already maxed), not an HTTP error. */
public record UpgradeResult(boolean success, float speed, int currency, String message) {
}
