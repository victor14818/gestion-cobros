package com.lan.gestioncobros.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.lan.gestioncobros.security.JwtUtil;
import com.lan.gestioncobros.dto.AuthResponse;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JwtUtil jwtUtil;

    public AuthController(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestParam String username) {
        String token = jwtUtil.generarToken(username);
        return ResponseEntity.ok(new AuthResponse(token));
    }
    
}