package com.farmer.Form.Controller;

import com.farmer.Form.DTO.FarmerIdCardDTO;
import com.farmer.Form.Service.FarmerIdCardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/farmer-id-cards")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class FarmerIdCardController {

    private final FarmerIdCardService farmerIdCardService;

    @PostMapping("/generate/{farmerId}")
    public ResponseEntity<FarmerIdCardDTO> generateFarmerIdCard(
            @PathVariable Long farmerId,
            @RequestParam String generatedBy) {
        try {
            FarmerIdCardDTO idCard = farmerIdCardService.generateFarmerIdCard(farmerId, generatedBy);
            return ResponseEntity.ok(idCard);
        } catch (Exception e) {
            log.error("Error generating farmer ID card: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

    @GetMapping("/farmer/{farmerId}")
    public ResponseEntity<FarmerIdCardDTO> getFarmerIdCard(@PathVariable Long farmerId) {
        try {
            FarmerIdCardDTO idCard = farmerIdCardService.getFarmerIdCard(farmerId);
            return ResponseEntity.ok(idCard);
        } catch (Exception e) {
            log.error("Error getting farmer ID card: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(null);
        }
    }

    @GetMapping("/code/{farmerIdCode}")
    public ResponseEntity<FarmerIdCardDTO> getFarmerIdCardByCode(@PathVariable String farmerIdCode) {
        try {
            FarmerIdCardDTO idCard = farmerIdCardService.getFarmerIdCardByCode(farmerIdCode);
            return ResponseEntity.ok(idCard);
        } catch (Exception e) {
            log.error("Error getting farmer ID card by code: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(null);
        }
    }

    @GetMapping("/all")
    public ResponseEntity<List<FarmerIdCardDTO>> getAllFarmerIdCards() {
        try {
            List<FarmerIdCardDTO> idCards = farmerIdCardService.getAllFarmerIdCards();
            return ResponseEntity.ok(idCards);
        } catch (Exception e) {
            log.error("Error getting all farmer ID cards: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<FarmerIdCardDTO>> getFarmerIdCardsByStatus(@PathVariable String status) {
        try {
            List<FarmerIdCardDTO> idCards = farmerIdCardService.getFarmerIdCardsByStatus(status);
            return ResponseEntity.ok(idCards);
        } catch (Exception e) {
            log.error("Error getting farmer ID cards by status: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

    @GetMapping("/location")
    public ResponseEntity<List<FarmerIdCardDTO>> getFarmerIdCardsByLocation(
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String village) {
        try {
            List<FarmerIdCardDTO> idCards = farmerIdCardService.getFarmerIdCardsByLocation(state, district, village);
            return ResponseEntity.ok(idCards);
        } catch (Exception e) {
            log.error("Error getting farmer ID cards by location: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

    @GetMapping("/employee/{employeeEmail}")
    public ResponseEntity<List<FarmerIdCardDTO>> getFarmerIdCardsByEmployee(@PathVariable String employeeEmail) {
        try {
            List<FarmerIdCardDTO> idCards = farmerIdCardService.getFarmerIdCardsByEmployee(employeeEmail);
            return ResponseEntity.ok(idCards);
        } catch (Exception e) {
            log.error("Error getting farmer ID cards by employee: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

    @GetMapping("/download/pdf/{farmerId}")
    public ResponseEntity<Resource> downloadIdCardPdf(@PathVariable Long farmerId) {
        try {
            Resource resource = farmerIdCardService.downloadIdCardPdf(farmerId);
            
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"farmer-id-card-" + farmerId + ".pdf\"")
                    .body(resource);
        } catch (Exception e) {
            log.error("Error downloading farmer ID card PDF: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(null);
        }
    }

    @GetMapping("/download/png/{farmerId}")
    public ResponseEntity<Resource> downloadIdCardPng(@PathVariable Long farmerId) {
        try {
            Resource resource = farmerIdCardService.downloadIdCardPng(farmerId);
            
            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_PNG)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"farmer-id-card-" + farmerId + ".png\"")
                    .body(resource);
        } catch (Exception e) {
            log.error("Error downloading farmer ID card PNG: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(null);
        }
    }

    @PutMapping("/status/{farmerId}")
    public ResponseEntity<FarmerIdCardDTO> updateIdCardStatus(
            @PathVariable Long farmerId,
            @RequestParam String status,
            @RequestParam(required = false) String remarks) {
        try {
            FarmerIdCardDTO idCard = farmerIdCardService.updateIdCardStatus(farmerId, status, remarks);
            return ResponseEntity.ok(idCard);
        } catch (Exception e) {
            log.error("Error updating farmer ID card status: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

    @PostMapping("/regenerate/{farmerId}")
    public ResponseEntity<FarmerIdCardDTO> regenerateFarmerIdCard(
            @PathVariable Long farmerId,
            @RequestParam String generatedBy) {
        try {
            FarmerIdCardDTO idCard = farmerIdCardService.regenerateFarmerIdCard(farmerId, generatedBy);
            return ResponseEntity.ok(idCard);
        } catch (Exception e) {
            log.error("Error regenerating farmer ID card: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

    @DeleteMapping("/{farmerId}")
    public ResponseEntity<Void> deleteFarmerIdCard(@PathVariable Long farmerId) {
        try {
            farmerIdCardService.deleteFarmerIdCard(farmerId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("Error deleting farmer ID card: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<FarmerIdCardDTO>> searchFarmerIdCards(@RequestParam String searchTerm) {
        try {
            List<FarmerIdCardDTO> idCards = farmerIdCardService.searchFarmerIdCards(searchTerm);
            return ResponseEntity.ok(idCards);
        } catch (Exception e) {
            log.error("Error searching farmer ID cards: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }
}

