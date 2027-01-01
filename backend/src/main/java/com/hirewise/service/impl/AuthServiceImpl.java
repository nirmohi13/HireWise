
package com.hirewise.service.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hirewise.dto.AuthResponse;
import com.hirewise.dto.LoginRequest;
import com.hirewise.dto.RegisterRequest;
import com.hirewise.entity.CandidateProfile;
import com.hirewise.entity.RecruiterProfile;
import com.hirewise.entity.Role;
import com.hirewise.entity.User;
import com.hirewise.repository.CandidateProfileRepository;
import com.hirewise.repository.RecruiterProfileRepository;
import com.hirewise.repository.UserRepository;
import com.hirewise.security.JwtService;
import com.hirewise.service.AuthService;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final CandidateProfileRepository candidateProfileRepository;
    private final RecruiterProfileRepository recruiterProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthServiceImpl(
            UserRepository userRepository,
            CandidateProfileRepository candidateProfileRepository,
            RecruiterProfileRepository recruiterProfileRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.candidateProfileRepository = candidateProfileRepository;
        this.recruiterProfileRepository = recruiterProfileRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    public AuthResponse register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(
                    "Email is already registered.");
        }

        if (request.getRole() == null ||
                request.getRole() == Role.ADMIN) {
            throw new IllegalArgumentException(
                    "Please select a valid registration role.");
        }

        User user = new User();

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPassword(
                passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user.setEnabled(true);

        User savedUser = userRepository.save(user);

        if (savedUser.getRole() == Role.CANDIDATE) {

            CandidateProfile profile = new CandidateProfile();
            profile.setUser(savedUser);

            candidateProfileRepository.save(profile);

        } else if (savedUser.getRole() == Role.RECRUITER) {
            RecruiterProfile profile = new RecruiterProfile();
            profile.setUser(savedUser);
            profile.setCompanyName(request.getCompanyName());
            recruiterProfileRepository.save(profile);
        }

        String token = jwtService.generateToken(savedUser);

        return new AuthResponse(
                token,
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                savedUser.getRole().name(),
                "Registration successful."
        );
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid email or password."));

        if (!passwordEncoder.matches(
                request.getPassword(), user.getPassword())) {

            throw new IllegalArgumentException(
                    "Invalid email or password.");
        }

        if (!user.isEnabled()) {
            throw new IllegalArgumentException(
                    "Your account is disabled.");
        }

        String token = jwtService.generateToken(user);

        return new AuthResponse(
                token,
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name(),
                "Login successful."
        );
    }
}
