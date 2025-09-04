package com.farmer.Form.Service;

import com.farmer.Form.DTO.FarmerIdCardDTO;
import org.springframework.core.io.Resource;
import java.util.List;

public interface FarmerIdCardService {
    
    // Generate ID Card
    FarmerIdCardDTO generateFarmerIdCard(Long farmerId, String generatedBy);
    
    // Get ID Card
    FarmerIdCardDTO getFarmerIdCard(Long farmerId);
    FarmerIdCardDTO getFarmerIdCardByCode(String farmerIdCode);
    
    // Get all ID Cards with filters
    List<FarmerIdCardDTO> getAllFarmerIdCards();
    List<FarmerIdCardDTO> getFarmerIdCardsByStatus(String status);
    List<FarmerIdCardDTO> getFarmerIdCardsByLocation(String state, String district, String village);
    List<FarmerIdCardDTO> getFarmerIdCardsByEmployee(String employeeEmail);
    
    // Download ID Card
    Resource downloadIdCardPdf(Long farmerId);
    Resource downloadIdCardPng(Long farmerId);
    
    // Update ID Card
    FarmerIdCardDTO updateIdCardStatus(Long farmerId, String status, String remarks);
    
    // Regenerate ID Card
    FarmerIdCardDTO regenerateFarmerIdCard(Long farmerId, String generatedBy);
    
    // Delete ID Card
    void deleteFarmerIdCard(Long farmerId);
    
    // Search ID Cards
    List<FarmerIdCardDTO> searchFarmerIdCards(String searchTerm);
}

