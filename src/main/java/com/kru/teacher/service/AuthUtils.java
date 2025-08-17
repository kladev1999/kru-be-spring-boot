package com.kru.teacher.service;

import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class AuthUtils {
    public static UUID getCurrentUserId() {
        // สมมุติ Security ใส่ userId ใน principal name หรือใน claims
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) throw new RuntimeException("Unauthenticated");
        // TODO: แก้ตามจริง เช่นดึงจาก JWT claims
        return UUID.fromString(auth.getName()); // หรือ mock: UUID.fromString("00000000-0000-0000-0000-000000000001");
    }
}
