package org.example.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "anomaly_alert", indexes = {
    @Index(name = "idx_alert_time", columnList = "alert_time"),
    @Index(name = "idx_alert_processed", columnList = "processed"),
    @Index(name = "idx_alert_student_time", columnList = "student_id, alert_time"),
    @Index(name = "idx_alert_level_processed", columnList = "alert_level, processed")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnomalyAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String studentId;

    @Column(length = 50)
    private String studentName;

    @Column(length = 50)
    private String className;

    @Column(length = 200)
    private String alertType;

    @Column(nullable = false)
    private String alertLevel;

    @Column(length = 500)
    private String alertMessage;

    @Column
    private Integer heartRate;

    @Column
    private Double temperature;

    @Column
    private Integer steps;

    @Column(nullable = false)
    private Boolean processed = false;

    @Column
    private String processedBy;

    @Column
    private String processedNote;

    @Column(nullable = false, updatable = false)
    private LocalDateTime alertTime;

    private LocalDateTime processedTime;

    @PrePersist
    protected void onCreate() {
        if (alertTime == null) {
            alertTime = LocalDateTime.now();
        }
    }
}
