package com.bloggero.security;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

/** Creates and validates signed JWTs. The secret comes from configuration (JWT_SECRET), never from code. */
@Component
public class JwtTokenHelper {

	private final Key key;
	private final long validityMs;

	public JwtTokenHelper(@Value("${app.jwt.secret}") String secret,
			@Value("${app.jwt.validity-minutes:300}") long validityMinutes) {
		this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
		this.validityMs = validityMinutes * 60_000;
	}

	public String generateToken(UserDetails userDetails) {
		Date now = new Date();
		return Jwts.builder()
				.setSubject(userDetails.getUsername())
				.setIssuedAt(now)
				.setExpiration(new Date(now.getTime() + validityMs))
				.signWith(key, SignatureAlgorithm.HS512)
				.compact();
	}

	/** Returns the username (email) in the token. Throws a JwtException if the token is invalid or expired. */
	public String getUsernameFromToken(String token) {
		return parseClaims(token).getSubject();
	}

	public boolean validateToken(String token, UserDetails userDetails) {
		Claims claims = parseClaims(token);
		return claims.getSubject().equals(userDetails.getUsername()) && claims.getExpiration().after(new Date());
	}

	private Claims parseClaims(String token) {
		return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody();
	}
}
