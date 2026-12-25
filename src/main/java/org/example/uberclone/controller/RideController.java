package org.example.uberclone.controller;

import jakarta.validation.Valid;
import org.example.uberclone.dto.RideRequest;
import org.example.uberclone.entity.Ride;
import org.example.uberclone.service.RideService;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rides")
public class RideController {
    private final RideService service;

    public RideController(RideService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Ride request(@Valid @RequestBody RideRequest req, Authentication auth) {
        return service.request(req, auth.getName());
    }

    @GetMapping("/history")
    public List<Ride> history(Authentication auth) {
        return service.history(auth.getName());
    }

    @PostMapping("/{id}/cancel")
    public Ride cancel(@PathVariable("id") Long id, Authentication auth) {
        return service.cancel(id, auth.getName());
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public void rideChanged() {}
}
