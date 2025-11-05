package com.example.reactnativeproject.controller;

import com.example.reactnativeproject.dto.req.LoginRequest;
import com.example.reactnativeproject.dto.req.RegisterRequest;
import com.example.reactnativeproject.dto.resp.JwtResponse;
import com.example.reactnativeproject.dto.resp.MessageResponse;
import com.example.reactnativeproject.entity.User;
import com.example.reactnativeproject.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import org.springframework.security.core.AuthenticationException; // Bắt các lỗi xác thực từ Spring Security

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        try {
            User newUser = authService.register(request);
            return new ResponseEntity<>(
                    new MessageResponse("Đăng ký tài khoản thành công! Username: " + newUser.getUsername()),
                    HttpStatus.CREATED
            );
        } catch (AuthenticationException e) {
            return new ResponseEntity<>(new MessageResponse("Lỗi xác thực: " + e.getMessage()), HttpStatus.UNAUTHORIZED);
        } catch (Exception e) {
            return new ResponseEntity<>(new MessageResponse(e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            JwtResponse jwtResponse = authService.login(request);
            return ResponseEntity.ok(jwtResponse);

        } catch (AuthenticationException e) {
            return new ResponseEntity<>(
                    new MessageResponse("Đăng nhập thất bại: Tên đăng nhập hoặc mật khẩu không đúng."),
                    HttpStatus.UNAUTHORIZED
            );
        } catch (Exception e) {
            return new ResponseEntity<>(new MessageResponse("Lỗi server: " + e.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
