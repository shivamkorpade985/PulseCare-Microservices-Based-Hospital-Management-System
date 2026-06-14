package com.hms.user.jwt;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {

    private static final Long JWT_TOKEN_VALIDITY = 10 * 24 * 60 * 60L; // 10 days (It is done only for testing purpose . After sometime it should be kept as small as possible)


    @Value("${jwt.secret}")
    private String SECRET; // Replace with your actual secret key

    public String generateToken(UserDetails userDetails){
        Map<String, Object> claims = new HashMap<>();

        CustomUserDetails user = (CustomUserDetails) userDetails;
        claims.put("id", user.getId());
        claims.put("email", user.getEmail());
        claims.put("role", user.getRole());
        claims.put("name", user.getName());

        return doGenerateToken(claims, user.getUsername());


    }

    public String doGenerateToken(Map<String, Object> claims, String subject){
        // here subject means username -> email in our case.
        return
                Jwts.builder().setClaims(claims).setSubject(subject)
                        .setIssuedAt(new Date(System.currentTimeMillis()))
                        .setExpiration(new Date(System.currentTimeMillis() + JWT_TOKEN_VALIDITY*1000))//Multiply by 1000 to convert to milliseconds
                        .signWith(SignatureAlgorithm.HS512,SECRET) //it means it uses HS512 algorithm to sign the token (64 bits key (more secure)
//                        .signWith(Keys.hmacShaKeyFor(SECRET.getBytes()), SignatureAlgorithm.HS512)
                        .compact();
    }
}
