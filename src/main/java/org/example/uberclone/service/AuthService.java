package org.example.uberclone.service;

import org.example.uberclone.dto.LoginRequest;
import org.example.uberclone.dto.RegisterRequest;
import org.example.uberclone.entity.Driver;
import org.example.uberclone.entity.User;
import org.example.uberclone.enums.Role;
import org.example.uberclone.repository.DriverRepository;
import org.example.uberclone.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final UserRepository users;
    private final DriverRepository drivers;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository users, DriverRepository drivers,
                       PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.users = users;
        this.drivers = drivers;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public void register(RegisterRequest req) {
        if (req.role() != Role.RIDER && req.role() != Role.DRIVER) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid role");
        }
        if (users.existsByEmail(req.email()) || users.existsByMobile(req.mobile())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email or mobile already registered");
        }

        User user = new User();
        user.setEmail(req.email());
        user.setMobile(req.mobile());
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setRole(req.role());
        User saved = users.save(user);

        if (saved.getRole() == Role.DRIVER) {
            if (req.vehicleNo() == null || req.vehicleNo().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vehicle number is required");
            }
            Driver driver = new Driver();
            driver.setUserId(saved.getId());
            driver.setVehicleNo(req.vehicleNo());
            drivers.save(driver);
        }
    }

    public String login(LoginRequest req) {
        System.out.println("LOGIN email=[" + req.email() + "]");

        User user = users.findByEmail(req.email()).orElse(null);
        System.out.println("User found: " + (user != null));

        if (user == null || !passwordEncoder.matches(req.password(), user.getPassword())) {
            System.out.println("Login failed");
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong email or password");
        }
        return jwtService.createToken(user);
    }
}