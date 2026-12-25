package org.example.uberclone.controller;

import org.example.uberclone.entity.Driver;
import org.example.uberclone.entity.Ride;
import org.example.uberclone.enums.DriverStatus;
import org.example.uberclone.enums.Role;
import org.example.uberclone.repository.DriverRepository;
import org.example.uberclone.repository.UserRepository;
import org.example.uberclone.service.RideService;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/drivers/me")
public class DriverController {
    private final DriverRepository drivers;
    private final UserRepository users;
    private final RideService service;

    public DriverController(DriverRepository drivers, UserRepository users, RideService service) {
        this.drivers = drivers;
        this.users = users;
        this.service = service;
    }

    @PutMapping
    public Driver saveProfile(@RequestParam("vehicleNo") String vehicleNo, Authentication auth) {
        Long id = driverId(auth);
        if (vehicleNo.isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vehicle number required");
        if (drivers.existsByVehicleNoAndUserIdNot(vehicleNo, id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Vehicle already registered");
        Driver d = drivers.findById(id).orElseGet(Driver::new);
        d.setUserId(id);
        d.setVehicleNo(vehicleNo);
        return drivers.save(d);
    }

    @PatchMapping("/status")
    public Driver setStatus(@RequestParam("status") DriverStatus status, Authentication auth) {
        Driver d = drivers.findById(driverId(auth)).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Create driver profile first"));
        if (status == DriverStatus.BUSY || d.getStatus() == DriverStatus.BUSY)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Status not allowed");
        d.setStatus(status);
        return drivers.save(d);
    }

    @GetMapping("/rides/available")
    public List<Ride> available(Authentication auth) {
        return service.available(auth.getName());
    }

    @PostMapping("/rides/{id}/accept")
    public Ride accept(@PathVariable("id") Long id, Authentication auth) {
        return service.accept(id, auth.getName());
    }

    @PostMapping("/rides/{id}/start")
    public Ride start(@PathVariable("id") Long id, Authentication auth) {
        return service.start(id, auth.getName());
    }

    @PostMapping("/rides/{id}/complete")
    public Ride complete(@PathVariable("id") Long id, Authentication auth) {
        return service.complete(id, auth.getName());
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public void alreadyTaken() {}

    private Long driverId(Authentication auth) {
        return users.findByEmail(auth.getName())
                .filter(u -> u.getRole() == Role.DRIVER)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Drivers only"))
                .getId();
    }
}