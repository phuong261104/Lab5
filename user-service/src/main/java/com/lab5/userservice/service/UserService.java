package com.lab5.userservice.service;

import com.lab5.userservice.dto.*;
import com.lab5.userservice.entity.User;
import com.lab5.userservice.entity.InvalidatedToken;
import com.lab5.userservice.repository.UserRepository;
import com.lab5.userservice.repository.InvalidatedTokenRepository;
import com.lab5.userservice.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final InvalidatedTokenRepository invalidatedTokenRepository;

    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username đã tồn tại: " + request.getUsername());
        }

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .email(request.getEmail())
                .role("USER")
                .build();

        User saved = userRepository.save(user);
        return toResponse(saved);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Sai username hoặc password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Sai username hoặc password");
        }

        String token = jwtUtil.generateToken(user.getUsername());
        String refreshToken = jwtUtil.generateRefreshToken(user.getUsername());

        return AuthResponse.builder()
                .token(token)
                .refreshToken(refreshToken)
                .username(user.getUsername())
                .message("Đăng nhập thành công")
                .build();
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String requestRefreshToken = request.getRefreshToken();
        if (jwtUtil.validateToken(requestRefreshToken) && !invalidatedTokenRepository.existsById(requestRefreshToken)) {
            String username = jwtUtil.extractUsername(requestRefreshToken);
            String newToken = jwtUtil.generateToken(username);
            return AuthResponse.builder()
                    .token(newToken)
                    .refreshToken(requestRefreshToken)
                    .username(username)
                    .message("Làm mới token thành công")
                    .build();
        }
        throw new RuntimeException("Refresh token không hợp lệ hoặc đã hết hạn");
    }

    public UserResponse getMe() {
        String username = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));
        return toResponse(user);
    }

    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user với ID: " + id));
        return toResponse(user);
    }

    public IntrospectResponse introspect(IntrospectRequest request) {
        boolean isValid = jwtUtil.validateToken(request.getToken());
        if (isValid && invalidatedTokenRepository.existsById(request.getToken())) {
            isValid = false;
        }
        return IntrospectResponse.builder()
                .valid(isValid)
                .build();
    }

    public void logout(LogoutRequest request) {
        try {
            if (invalidatedTokenRepository.existsById(request.getToken())) {
                return;
            }
            java.util.Date expiryTime = jwtUtil.extractExpiration(request.getToken());
            InvalidatedToken invalidatedToken = InvalidatedToken.builder()
                    .id(request.getToken())
                    .expiryTime(expiryTime)
                    .build();
            invalidatedTokenRepository.save(invalidatedToken);
        } catch (Exception e) {
        }
    }

    private UserResponse toResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }
}
