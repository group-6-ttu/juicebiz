package com.juicebiz.entity;

/** User role: CUSTOMER (shop, orders, payments) or ADMIN (catalog, all orders, status updates, reports). SessionFilter blocks /api/admin/* for non-ADMIN. */
public enum UserRole {
    CUSTOMER, ADMIN
}
