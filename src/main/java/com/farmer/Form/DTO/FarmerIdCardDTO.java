package com.farmer.Form.DTO;

import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FarmerIdCardDTO {

    private Long id;
    private Long farmerId;
    private String farmerIdCode;
    private String pdfFileName;
    private String pngFileName;
    private LocalDateTime generatedAt;
    private String generatedBy;
    private String status;
    private LocalDateTime expiresAt;
    private String remarks;
    
    // Farmer details for display
    private String farmerName;
    private String farmerPhoto;
    private String farmerAge;
    private String farmerVillage;
    private String farmerDistrict;
    private String farmerState;
    private String farmerContact;
    private String farmerEmail;
}

