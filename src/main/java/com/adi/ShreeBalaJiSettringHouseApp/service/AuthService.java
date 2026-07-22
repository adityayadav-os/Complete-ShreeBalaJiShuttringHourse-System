package com.adi.ShreeBalaJiSettringHouseApp.service;

import com.adi.ShreeBalaJiSettringHouseApp.dto.AuthResponse;
import com.adi.ShreeBalaJiSettringHouseApp.dto.LoginRequest;
import com.adi.ShreeBalaJiSettringHouseApp.dto.RegisterRequest;
import com.adi.ShreeBalaJiSettringHouseApp.entity.CustomerEntity;
import com.adi.ShreeBalaJiSettringHouseApp.entity.Role;
import com.adi.ShreeBalaJiSettringHouseApp.entity.UserEntity;
import com.adi.ShreeBalaJiSettringHouseApp.exception.DuplicateResourceException;
import com.adi.ShreeBalaJiSettringHouseApp.exception.InvalidRoleException;
import com.adi.ShreeBalaJiSettringHouseApp.exception.ShopNameMismatchException;
import com.adi.ShreeBalaJiSettringHouseApp.repository.CustomerRepo;
import com.adi.ShreeBalaJiSettringHouseApp.repository.UserRepo;
import com.adi.ShreeBalaJiSettringHouseApp.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuthService {

    @Autowired
    @SuppressWarnings("unused")
    private UserRepo userRepo;

    @Autowired
    @SuppressWarnings("unused")
    private CustomerRepo customerRepo;

    @Autowired
    @SuppressWarnings("unused")
    private PasswordEncoder passwordEncoder;

    @Autowired
    @SuppressWarnings("unused")
    private AuthenticationManager authenticationManager;

    @Autowired
    @SuppressWarnings("unused")
    private JwtUtil jwtUtil;

    @Autowired
    @SuppressWarnings("unused")
    private NotificationService notificationService;

    @Autowired
    @SuppressWarnings("unused")
    private ShopSettingsService shopSettingsService;

    // Unifed Registration for ADMIN and CUSTOMER
    public AuthResponse register(RegisterRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }

        if (userRepo.existsByEmail(request.getEmail()) || customerRepo.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already registered: " + request.getEmail());
        }

        String requestedRole = request.getRole().trim().toUpperCase();

        if (requestedRole.equals("ADMIN")) {
            UserEntity user = new UserEntity();
            user.setName(request.getName());
            user.setEmail(request.getEmail());
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user.setRole(Role.ADMIN);
            userRepo.save(user);

            String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
            return new AuthResponse(token, user.getEmail(), user.getName(), user.getRole().name(), "Registration successful");
        } else if (requestedRole.equals("CUSTOMER")) {
            CustomerEntity customer = new CustomerEntity();
            customer.setName(request.getName());
            customer.setEmail(request.getEmail());
            customer.setPassword(passwordEncoder.encode(request.getPassword()));
            customerRepo.save(customer);


            String token = jwtUtil.generateToken(customer.getEmail(), "CUSTOMER");
            return new AuthResponse(token, customer.getEmail(), customer.getName(), "CUSTOMER", "Registration successful");
        } else {
            throw new InvalidRoleException("Role must be either ADMIN or CUSTOMER");
        }
    }

    // Single login endpoint for everyone (ADMIN, STAFF, CUSTOMER) - email + password, gets back a JWT.
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        Optional<UserEntity> userOpt = userRepo.findByEmail(request.getEmail());
        if (userOpt.isPresent()) {
            UserEntity user = userOpt.get();
            String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
            return new AuthResponse(token, user.getEmail(), user.getName(), user.getRole().name(), "Login successful");
        }

        CustomerEntity customer = customerRepo.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        String token = jwtUtil.generateToken(customer.getEmail(), "CUSTOMER");


        return new AuthResponse(token, customer.getEmail(), customer.getName(), "CUSTOMER", "Login successful");
    }

    // Retrieve all admins
    public List<UserEntity> getAdmins() {
        return userRepo.findAll().stream()
                .filter(user -> user.getRole() == Role.ADMIN)
                .collect(Collectors.toList());
    }
}
