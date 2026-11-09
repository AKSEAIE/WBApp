package com.example.tbd.services;


import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;


@Service
public class JWTService{

    // Bound to the property rather than straight to the secret's name, so where the value comes
    // from is a config concern. This read ${JWTSecret} directly, which tied the code to whatever
    // key Secrets Manager happened to use and left jwt.secretkey defined but unread.
    @Value("${jwt.secretkey}")
    private String jwtSecretKey;

    @Value("${jwt.secretkey.expiration}")
    private String expiration;

    public SecretKey getSigningKey(){
        byte[] key = Decoders.BASE64.decode(jwtSecretKey);
        return Keys.hmacShaKeyFor(key);
    }

    public String generateToken(Long userId){
        return Jwts.builder().
        subject(userId.toString()).
        issuedAt(new Date()).
        expiration(Date.from(LocalDateTime.now().plusSeconds(Long.parseLong(expiration)).atZone(ZoneId.systemDefault()).toInstant())).
        signWith(getSigningKey()).
        compact();
    }

    public String getIdFromToken(String token){
        System.out.println("here");
        Jws<Claims> info = Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(token);
        System.out.println(info.getPayload().getSubject());
        return info.getPayload().getSubject();
    }

}
