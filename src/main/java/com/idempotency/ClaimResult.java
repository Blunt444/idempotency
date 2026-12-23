package com.idempotency;

public record ClaimResult(KeyStatus keyStatus, String result, String id) {
    public enum KeyStatus{
        FRESH,
        IN_PROGRESS,
        COMPLETED,
        MISMATCH
    }
}
