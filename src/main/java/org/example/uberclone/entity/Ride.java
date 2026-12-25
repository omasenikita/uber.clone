package org.example.uberclone.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.example.uberclone.dto.RideRequest;
import org.example.uberclone.enums.RideStatus;

import java.time.Instant;

@Entity
@Data
@Table(name = "rides")
public class Ride {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long riderId;
    private Long driverId;
    private double pickupLat, pickupLng, dropLat, dropLng, fare;
    @Enumerated(EnumType.STRING)
    private RideStatus status = RideStatus.REQUESTED;
    @Version
    private Long version;
    private Instant createdAt = Instant.now();

    protected Ride() {}

    public Ride(Long riderId, RideRequest r, double fare) {
        this.riderId = riderId;
        this.pickupLat = r.pickupLat();
        this.pickupLng = r.pickupLng();
        this.dropLat = r.dropLat();
        this.dropLng = r.dropLng();
        this.fare = fare;
    }

    public void setDriverId(Long driverId) { this.driverId = driverId; }

    //getter setter

}
