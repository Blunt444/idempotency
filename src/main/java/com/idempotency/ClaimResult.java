package com.idempotency;

public record ClaimResult(KeyStatus keyStatus) {
    public enum KeyStatus{
        FRESH,
        REPEATED
    }
}
