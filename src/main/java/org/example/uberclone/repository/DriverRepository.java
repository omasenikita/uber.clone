package org.example.uberclone.repository;

import org.example.uberclone.entity.Driver;
import org.example.uberclone.enums.DriverStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DriverRepository extends JpaRepository<Driver, Long> {
    boolean existsByVehicleNoAndUserIdNot(String vehicleNo, Long userId);

    @Modifying
    @Query("update Driver d set d.status = :to where d.userId = :id and d.status = :from")
    int changeStatus(@Param("id") Long id,
                     @Param("from") DriverStatus from,
                     @Param("to") DriverStatus to);
}
