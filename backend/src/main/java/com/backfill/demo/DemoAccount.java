package com.backfill.demo;

import com.backfill.user.Role;

/** The accounts visitors can enter with one click. They have no usable password. */
public enum DemoAccount {
    ADMIN("admin@demo.invalid", "Demo Yönetici", Role.ADMIN),
    AYSE("ayse@demo.invalid", "Ayşe Yılmaz", Role.PATIENT),
    CAN("can@demo.invalid", "Can Öztürk", Role.PATIENT);

    private final String email;
    private final String fullName;
    private final Role role;

    DemoAccount(String email, String fullName, Role role) {
        this.email = email;
        this.fullName = fullName;
        this.role = role;
    }

    public String email() {
        return email;
    }

    String fullName() {
        return fullName;
    }

    Role role() {
        return role;
    }
}
