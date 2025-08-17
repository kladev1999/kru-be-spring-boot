package com.kru.teacher.security;

import java.security.Key;
import java.util.Date;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

public class JwtUtil {
    private static final Key SECRET_KEY = Keys.hmacShaKeyFor("super-secret-key-for-jwt-signing-very-strong".getBytes());
    private static final long EXPIRATION_TIME = 8 * 60 * 60 * 1000; // 8 ชั่วโมง

    // Generate token พร้อม userId และ email
    public static String generateToken(Long userId, String email) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + EXPIRATION_TIME);

        return Jwts.builder()
            .setSubject(email) // optional, หรือจะ set เป็น userId ก็ได้
            .setIssuedAt(now)
            .setExpiration(expiryDate)
            .claim("userId", userId)
            .claim("email", email)
            .signWith(SECRET_KEY, SignatureAlgorithm.HS256)
            .compact();
    }

    // Validate แล้ว return claims ทั้งหมด
    public static Claims validateTokenAndGetClaims(String token) {
        return Jwts.parserBuilder()
            .setSigningKey(SECRET_KEY)
            .build()
            .parseClaimsJws(token)
            .getBody();
    }

    // ดึง userId จาก token
    public static Long extractUserId(String token) {
        Claims claims = validateTokenAndGetClaims(token);
        Object userIdObj = claims.get("userId");
        if (userIdObj instanceof Integer) {
            return ((Integer) userIdObj).longValue();
        } else if (userIdObj instanceof Long) {
            return (Long) userIdObj;
        } else if (userIdObj instanceof String) {
            return Long.valueOf((String) userIdObj);
        }
        return null;
    }

    // ดึง email จาก token
    public static String extractEmail(String token) {
        Claims claims = validateTokenAndGetClaims(token);
        Object emailObj = claims.get("email");
        if (emailObj != null) return emailObj.toString();
        // ถ้าไม่มีใน claims, ใช้ getSubject() (แต่อย่าลืมตอน generate ต้อง set ให้ตรง)
        return claims.getSubject();
    }
}
