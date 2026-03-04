package com.juicebiz.entity;

/**
 * Lifecycle of a juice order. Customer can cancel only in PENDING or PARTIAL_PAID.
 * Flow: PENDING → (50%+ paid) PARTIAL_PAID → IN_PRODUCTION → READY → DELIVERED.
 */
public enum JuiceOrderStatus {
    PENDING, PARTIAL_PAID, IN_PRODUCTION, READY, DELIVERED, CANCELLED
}
