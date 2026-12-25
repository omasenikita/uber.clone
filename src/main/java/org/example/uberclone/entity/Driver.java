package org.example.uberclone.entity;

import jakarta.persistence.*;
import org.example.uberclone.enums.DriverStatus;

@Entity
@Table(name = "drivers")
public class Driver {
    @Id
    private Long userId;

    @Column(unique = true, nullable = false)
    private String vehicleNo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DriverStatus status = DriverStatus.OFFLINE;

    public Long getUserId() { return userId; }
    public String getVehicleNo() { return vehicleNo; }
    public DriverStatus getStatus() { return status; }

    public void setUserId(Long userId) { this.userId = userId; }
    public void setVehicleNo(String vehicleNo) { this.vehicleNo = vehicleNo; }
    public void setStatus(DriverStatus status) { this.status = status; }
}
