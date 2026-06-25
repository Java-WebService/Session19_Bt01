package com.session19_bai1;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class TokenServiceDemo {
    public static void main(String[] args) {
        TokenService tokenService = new TokenService();

        String username = "nguyenvana";
        String accessToken = tokenService.generateAccessToken(username);

        System.out.println("=== DEMO ACCESS TOKEN ===");
        System.out.println("Username: " + username);
        System.out.println("Access Token: " + accessToken);

        boolean isValid = tokenService.validateToken(accessToken);
        System.out.println("Token hop le: " + isValid);

        Claims claims = Jwts.parser()
                .setSigningKey("superSecretKey")
                .parseClaimsJws(accessToken)
                .getBody();

        Date issuedAt = claims.getIssuedAt();
        Date expiration = claims.getExpiration();
        long durationMs = expiration.getTime() - issuedAt.getTime();
        long durationMinutes = TimeUnit.MILLISECONDS.toMinutes(durationMs);

        System.out.println("Thoi gian tao (iat): " + issuedAt);
        System.out.println("Thoi gian het han (exp): " + expiration);
        System.out.println("Thoi gian song: " + durationMs + " ms = " + durationMinutes + " phut");
        System.out.println("Ket qua: Access Token het han dung sau 15 phut: " + (durationMinutes == 15));
    }
}
