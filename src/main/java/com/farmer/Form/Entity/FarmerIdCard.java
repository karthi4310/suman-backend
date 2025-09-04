package com.farmer.Form.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "farmer_id_cards")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FarmerIdCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "farmer_id", nullable = false, unique = true)
    private Farmer farmer;

    @Column(nullable = false, unique = true)
    private String farmerIdCode; // Auto-generated unique ID code

    @Column(nullable = false)
    private String pdfFileName; // Stored PDF file name

    @Column(nullable = false)
    private String pngFileName; // Stored PNG file name

    @Column(nullable = false)
    private LocalDateTime generatedAt;

    @Column(nullable = false)
    private String generatedBy; // Admin/Employee who generated it

    @Column(nullable = false)
    private String status; // ACTIVE, EXPIRED, REPLACED

    @Column
    private LocalDateTime expiresAt; // Optional expiry date

    @Column
    private String remarks; // Any additional notes

    @PrePersist
    protected void onCreate() {
        if (generatedAt == null) {
            generatedAt = LocalDateTime.now();
        }
        if (status == null) {
            status = "ACTIVE";
        }
    }
}

