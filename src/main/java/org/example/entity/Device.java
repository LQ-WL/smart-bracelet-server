package org.example.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "device", indexes = {
    @Index(name = "idx_device_status", columnList = "status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Device {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String deviceId;

    @Column(length = 50)
    private String deviceName;

    @Column(length = 50)
    private String deviceModel;

    @Column
    private Integer battery;

    @Column(length = 20)
    private String status;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", unique = true)
    private Student student;

    @Column(nullable = false, updatable = false)
    private LocalDateTime bindTime;

    private LocalDateTime lastOnlineTime;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        bindTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
        if (battery == null) {
            battery = 100;
        }
        if (status == null) {
            status = "OFFLINE";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}
