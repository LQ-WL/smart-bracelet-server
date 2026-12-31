package org.example.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "health_data", indexes = {
    @Index(name = "idx_student_time", columnList = "student_id, data_time"),
    @Index(name = "idx_device_time", columnList = "device_id, data_time"),
    @Index(name = "idx_data_time", columnList = "data_time")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HealthData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String deviceId;

    @Column(nullable = false, length = 50)
    private String studentId;

    @Column(length = 50)
    private String studentName;

    @Column
    private Integer heartRate;

    @Column
    private Double temperature;

    @Column
    private Integer steps;

    @Column
    private Integer battery;

    @Column(length = 20)
    private String location;

    @Column(nullable = false)
    private LocalDateTime dataTime;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createTime;

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        if (dataTime == null) {
            dataTime = LocalDateTime.now();
        }
    }
}
