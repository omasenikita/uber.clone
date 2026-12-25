package org.example.uberclone.service;

import org.example.uberclone.dto.RideRequest;
import org.example.uberclone.entity.Ride;
import org.example.uberclone.enums.*;
import org.example.uberclone.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class RideService {
    private final RideRepository rides;
    private final DriverRepository drivers;
    private final UserRepository users;

    public RideService(RideRepository rides, DriverRepository drivers, UserRepository users) {
        this.rides = rides;
        this.drivers = drivers;
        this.users = users;
    }

    // ---------- rider ----------
    public Ride request(RideRequest req, String email) {
        Long riderId = userId(email, Role.RIDER);
        if (rides.existsByRiderIdAndStatusIn(riderId,
                List.of(RideStatus.REQUESTED, RideStatus.ACCEPTED, RideStatus.STARTED)))
            throw conflict("You already have an active ride");
        return rides.save(new Ride(riderId, req, fare(req)));
    }

    public List<Ride> history(String email) {
        return rides.findByRiderIdOrderByCreatedAtDesc(userId(email, Role.RIDER));
    }

    public Ride cancel(Long rideId, String email) {
        Ride ride = rides.findByIdAndRiderId(rideId, userId(email, Role.RIDER))
                .orElseThrow(() -> notFound());
        if (ride.getStatus() != RideStatus.REQUESTED && ride.getStatus() != RideStatus.ACCEPTED)
            throw conflict("Ride cannot be cancelled");
        Long driverId = ride.getDriverId();
        ride.setStatus(RideStatus.CANCELLED);
        if (driverId != null)
            drivers.changeStatus(driverId, DriverStatus.BUSY, DriverStatus.AVAILABLE);
        return rides.saveAndFlush(ride);
    }

    // ---------- driver ----------
    public List<Ride> available(String email) {
        userId(email, Role.DRIVER);
        return rides.findByStatus(RideStatus.REQUESTED);
    }

    public Ride accept(Long rideId, String email) {
        Long driverId = userId(email, Role.DRIVER);
        Ride ride = find(rideId);
        if (ride.getStatus() != RideStatus.REQUESTED) throw conflict("Ride not available");
        if (drivers.changeStatus(driverId, DriverStatus.AVAILABLE, DriverStatus.BUSY) == 0)
            throw conflict("Go online first, or finish your current ride");
        ride.setDriverId(driverId);
        ride.setStatus(RideStatus.ACCEPTED);
        return ride;
    }

    public Ride start(Long rideId, String email) {
        Ride ride = ownRide(rideId, userId(email, Role.DRIVER));
        if (ride.getStatus() != RideStatus.ACCEPTED) throw conflict("Ride is not accepted");
        ride.setStatus(RideStatus.STARTED);
        return ride;
    }

    public Ride complete(Long rideId, String email) {
        Long driverId = userId(email, Role.DRIVER);
        Ride ride = ownRide(rideId, driverId);
        if (ride.getStatus() != RideStatus.STARTED) throw conflict("Ride is not started");
        ride.setStatus(RideStatus.COMPLETED);
        drivers.changeStatus(driverId, DriverStatus.BUSY, DriverStatus.AVAILABLE);
        return ride;
    }

    // ---------- helpers ----------
    private Long userId(String email, Role role) {
        return users.findByEmail(email)
                .filter(u -> u.getRole() == role)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Not allowed for your role"))
                .getId();
    }

    private Ride find(Long id) {
        return rides.findById(id).orElseThrow(() -> notFound());
    }

    private Ride ownRide(Long rideId, Long driverId) {
        Ride ride = find(rideId);
        if (!driverId.equals(ride.getDriverId()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your ride");
        return ride;
    }

    private ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }

    private ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Ride not found");
    }

    // straight-line distance; sample rate: Rs 30 base + Rs 12 per km
    private double fare(RideRequest r) {
        double dLat = Math.toRadians(r.dropLat() - r.pickupLat());
        double dLng = Math.toRadians(r.dropLng() - r.pickupLng());
        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(r.pickupLat())) * Math.cos(Math.toRadians(r.dropLat()))
                * Math.pow(Math.sin(dLng / 2), 2);
        double km = 2 * 6371 * Math.asin(Math.sqrt(a));
        return Math.round((30 + 12 * km) * 100) / 100.0;
    }
}