package org.example.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "anomaly_alert")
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

    @Column(length = 50)
    private String alertType;

    @Column(nullable = false)
    private String alertLevel;

    @Column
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
        alertTime = LocalDateTime.now();
    }
}
