package org.example.uberclone.repository;

import org.example.uberclone.entity.Ride;
import org.example.uberclone.enums.RideStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RideRepository extends JpaRepository<Ride, Long> {
    boolean existsByRiderIdAndStatusIn(Long riderId, List<RideStatus> statuses);
    List<Ride> findByStatus(RideStatus status);
    List<Ride> findByRiderIdOrderByCreatedAtDesc(Long riderId);
    Optional<Ride> findByIdAndRiderId(Long id, Long riderId);
}
