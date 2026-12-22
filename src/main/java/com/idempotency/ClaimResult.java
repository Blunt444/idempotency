package com.idempotency;

public record ClaimResult(KeyStatus keyStatus, String result) {
    public enum KeyStatus{
        FRESH,
        IN_PROGRESS,
        COMPLETED
    }
}
