package com.farmer.Form.Service.Impl;

import com.farmer.Form.DTO.FarmerIdCardDTO;
import com.farmer.Form.Entity.Farmer;
import com.farmer.Form.Entity.FarmerIdCard;
import com.farmer.Form.Repository.FarmerIdCardRepository;
import com.farmer.Form.Repository.FarmerRepository;
import com.farmer.Form.Service.FarmerIdCardService;
import com.farmer.Form.Service.FileStorageService;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FarmerIdCardServiceImpl implements FarmerIdCardService {

    private final FarmerIdCardRepository farmerIdCardRepository;
    private final FarmerRepository farmerRepository;
    private final FileStorageService fileStorageService;

    @Override
    public FarmerIdCardDTO generateFarmerIdCard(Long farmerId, String generatedBy) {
        try {
            Farmer farmer = farmerRepository.findById(farmerId)
                    .orElseThrow(() -> new RuntimeException("Farmer not found"));

            // Check if ID card already exists
            Optional<FarmerIdCard> existingCard = farmerIdCardRepository.findByFarmerId(farmerId);
            if (existingCard.isPresent()) {
                throw new RuntimeException("Farmer ID card already exists");
            }

            // Generate unique farmer ID code
            String farmerIdCode = generateUniqueFarmerIdCode(farmer);

            // Generate PDF
            byte[] pdfBytes = generateIdCardPdf(farmer, farmerIdCode);
            String pdfFileName = storePdfFile(pdfBytes, farmerIdCode);

            // Generate PNG preview
            byte[] pngBytes = generateIdCardPng(farmer, farmerIdCode);
            String pngFileName = storePngFile(pngBytes, farmerIdCode);

            // Save to database
            FarmerIdCard idCard = FarmerIdCard.builder()
                    .farmer(farmer)
                    .farmerIdCode(farmerIdCode)
                    .pdfFileName(pdfFileName)
                    .pngFileName(pngFileName)
                    .generatedAt(LocalDateTime.now())
                    .generatedBy(generatedBy)
                    .status("ACTIVE")
                    .build();

            FarmerIdCard savedCard = farmerIdCardRepository.save(idCard);

            return convertToDTO(savedCard, farmer);
        } catch (Exception e) {
            log.error("Error generating farmer ID card: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to generate farmer ID card", e);
        }
    }

    @Override
    public FarmerIdCardDTO getFarmerIdCard(Long farmerId) {
        FarmerIdCard idCard = farmerIdCardRepository.findByFarmerId(farmerId)
                .orElseThrow(() -> new RuntimeException("Farmer ID card not found"));
        
        return convertToDTO(idCard, idCard.getFarmer());
    }

    @Override
    public FarmerIdCardDTO getFarmerIdCardByCode(String farmerIdCode) {
        FarmerIdCard idCard = farmerIdCardRepository.findByFarmerIdCode(farmerIdCode)
                .orElseThrow(() -> new RuntimeException("Farmer ID card not found"));
        
        return convertToDTO(idCard, idCard.getFarmer());
    }

    @Override
    public List<FarmerIdCardDTO> getAllFarmerIdCards() {
        return farmerIdCardRepository.findAll().stream()
                .map(card -> convertToDTO(card, card.getFarmer()))
                .collect(Collectors.toList());
    }

    @Override
    public List<FarmerIdCardDTO> getFarmerIdCardsByStatus(String status) {
        return farmerIdCardRepository.findByStatus(status).stream()
                .map(card -> convertToDTO(card, card.getFarmer()))
                .collect(Collectors.toList());
    }

    @Override
    public List<FarmerIdCardDTO> getFarmerIdCardsByLocation(String state, String district, String village) {
        List<FarmerIdCard> cards;
        if (village != null && !village.isEmpty()) {
            cards = farmerIdCardRepository.findByFarmerVillage(village);
        } else if (district != null && !district.isEmpty()) {
            cards = farmerIdCardRepository.findByFarmerDistrict(district);
        } else if (state != null && !state.isEmpty()) {
            cards = farmerIdCardRepository.findByFarmerState(state);
        } else {
            cards = farmerIdCardRepository.findAll();
        }
        
        return cards.stream()
                .map(card -> convertToDTO(card, card.getFarmer()))
                .collect(Collectors.toList());
    }

    @Override
    public List<FarmerIdCardDTO> getFarmerIdCardsByEmployee(String employeeEmail) {
        return farmerIdCardRepository.findByAssignedEmployeeEmail(employeeEmail).stream()
                .map(card -> convertToDTO(card, card.getFarmer()))
                .collect(Collectors.toList());
    }

    @Override
    public Resource downloadIdCardPdf(Long farmerId) {
        try {
            FarmerIdCard idCard = farmerIdCardRepository.findByFarmerId(farmerId)
                    .orElseThrow(() -> new RuntimeException("Farmer ID card not found"));
            
            Path filePath = Paths.get("uploads", "id-cards", "pdf", idCard.getPdfFileName());
            Resource resource = new UrlResource(filePath.toUri());
            
            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new RuntimeException("PDF file not found");
            }
        } catch (MalformedURLException e) {
            throw new RuntimeException("Error accessing PDF file", e);
        }
    }

    @Override
    public Resource downloadIdCardPng(Long farmerId) {
        try {
            FarmerIdCard idCard = farmerIdCardRepository.findByFarmerId(farmerId)
                    .orElseThrow(() -> new RuntimeException("Farmer ID card not found"));
            
            Path filePath = Paths.get("uploads", "id-cards", "png", idCard.getPngFileName());
            Resource resource = new UrlResource(filePath.toUri());
            
            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new RuntimeException("PNG file not found");
            }
        } catch (MalformedURLException e) {
            throw new RuntimeException("Error accessing PNG file", e);
        }
    }

    @Override
    public FarmerIdCardDTO updateIdCardStatus(Long farmerId, String status, String remarks) {
        FarmerIdCard idCard = farmerIdCardRepository.findByFarmerId(farmerId)
                .orElseThrow(() -> new RuntimeException("Farmer ID card not found"));
        
        idCard.setStatus(status);
        idCard.setRemarks(remarks);
        
        FarmerIdCard updatedCard = farmerIdCardRepository.save(idCard);
        return convertToDTO(updatedCard, updatedCard.getFarmer());
    }

    @Override
    public FarmerIdCardDTO regenerateFarmerIdCard(Long farmerId, String generatedBy) {
        // Delete existing card
        deleteFarmerIdCard(farmerId);
        
        // Generate new card
        return generateFarmerIdCard(farmerId, generatedBy);
    }

    @Override
    public void deleteFarmerIdCard(Long farmerId) {
        Optional<FarmerIdCard> idCard = farmerIdCardRepository.findByFarmerId(farmerId);
        if (idCard.isPresent()) {
            // Delete files
            try {
                if (idCard.get().getPdfFileName() != null) {
                    fileStorageService.deleteFile(idCard.get().getPdfFileName(), "id-cards/pdf");
                }
                if (idCard.get().getPngFileName() != null) {
                    fileStorageService.deleteFile(idCard.get().getPngFileName(), "id-cards/png");
                }
            } catch (Exception e) {
                log.warn("Error deleting ID card files: {}", e.getMessage());
            }
            
            // Delete from database
            farmerIdCardRepository.deleteById(idCard.get().getId());
        }
    }

    @Override
    public List<FarmerIdCardDTO> searchFarmerIdCards(String searchTerm) {
        // This is a simple search implementation
        // In a real application, you might want to use a more sophisticated search engine
        return getAllFarmerIdCards().stream()
                .filter(card -> 
                    card.getFarmerName().toLowerCase().contains(searchTerm.toLowerCase()) ||
                    card.getFarmerIdCode().toLowerCase().contains(searchTerm.toLowerCase()) ||
                    card.getFarmerVillage().toLowerCase().contains(searchTerm.toLowerCase()) ||
                    card.getFarmerDistrict().toLowerCase().contains(searchTerm.toLowerCase())
                )
                .collect(Collectors.toList());
    }

    // Private helper methods

    private String generateUniqueFarmerIdCode(Farmer farmer) {
        String baseCode = "FARMER-" + farmer.getState().substring(0, 2).toUpperCase() + 
                         farmer.getDistrict().substring(0, 2).toUpperCase() + "-";
        
        String uniquePart = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return baseCode + uniquePart;
    }

    private byte[] generateIdCardPdf(Farmer farmer, String farmerIdCode) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf, PageSize.A4);

        try {
            // Add header
            addPdfHeader(document, farmerIdCode);
            
            // Add farmer photo and details
            addFarmerDetails(document, farmer, farmerIdCode);
            
            // Add footer
            addPdfFooter(document);
            
        } finally {
            document.close();
        }

        return baos.toByteArray();
    }

    private void addPdfHeader(Document document, String farmerIdCode) {
        // Title
        Paragraph title = new Paragraph("DIGITAL AGRISTACK")
                .setFontSize(24)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(ColorConstants.GREEN);
        
        Paragraph subtitle = new Paragraph("Farmer Identity Card")
                .setFontSize(18)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(ColorConstants.GRAY);
        
        document.add(title);
        document.add(subtitle);
        
        // ID Code
        Paragraph idCode = new Paragraph("ID: " + farmerIdCode)
                .setFontSize(14)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(ColorConstants.BLACK);
        
        document.add(idCode);
        document.add(new Paragraph(""));
    }

    private void addFarmerDetails(Document document, Farmer farmer, String farmerIdCode) throws IOException {
        // Create a table for layout
        Table table = new Table(2);
        table.setWidth(UnitValue.createPercentValue(100));
        
        // Left column - Photo
        Cell photoCell = new Cell();
        photoCell.setBorder(null);
        
        if (farmer.getPhotoFileName() != null) {
            try {
                // Load farmer photo
                Path photoPath = Paths.get("uploads", "photos", farmer.getPhotoFileName());
                if (photoPath.toFile().exists()) {
                    com.itextpdf.layout.element.Image photo = new com.itextpdf.layout.element.Image(
                        ImageDataFactory.create(photoPath.toString())
                    );
                    photo.setWidth(150);
                    photo.setHeight(180);
                    photoCell.add(photo);
                } else {
                    // Placeholder if photo not found
                    photoCell.add(new Paragraph("Photo\nNot Available")
                        .setTextAlignment(TextAlignment.CENTER)
                        .setFontSize(12));
                }
            } catch (Exception e) {
                photoCell.add(new Paragraph("Photo\nNot Available")
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(12));
            }
        } else {
            photoCell.add(new Paragraph("Photo\nNot Available")
                .setTextAlignment(TextAlignment.CENTER)
                .setFontSize(12));
        }
        
        // Right column - Details
        Cell detailsCell = new Cell();
        detailsCell.setBorder(null);
        
        // Calculate age
        int age = Period.between(farmer.getDateOfBirth(), LocalDate.now()).getYears();
        
        // Add farmer details
        detailsCell.add(createDetailRow("Name:", getFullName(farmer)));
        detailsCell.add(createDetailRow("Age:", String.valueOf(age)));
        detailsCell.add(createDetailRow("Village:", farmer.getVillage()));
        detailsCell.add(createDetailRow("District:", farmer.getDistrict()));
        detailsCell.add(createDetailRow("State:", farmer.getState()));
        detailsCell.add(createDetailRow("Contact:", farmer.getContactNumber()));
        detailsCell.add(createDetailRow("Father's Name:", farmer.getFatherName()));
        detailsCell.add(createDetailRow("Nationality:", farmer.getNationality()));
        
        table.addCell(photoCell);
        table.addCell(detailsCell);
        
        document.add(table);
        document.add(new Paragraph(""));
    }

    private Paragraph createDetailRow(String label, String value) {
        return new Paragraph(label + " " + (value != null ? value : "Not provided"))
                .setFontSize(12)
                .setMarginBottom(5);
    }

    private void addPdfFooter(Document document) {
        document.add(new Paragraph(""));
        
        // Validity and security features
        Paragraph validity = new Paragraph("This card is valid for identification purposes")
                .setFontSize(10)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(ColorConstants.GRAY);
        
        Paragraph security = new Paragraph("Generated on: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))
                .setFontSize(10)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(ColorConstants.GRAY);
        
        document.add(validity);
        document.add(security);
    }

    private byte[] generateIdCardPng(Farmer farmer, String farmerIdCode) throws IOException {
        // For now, we'll return a simple placeholder
        // In a real implementation, you might want to use a library like Flying Saucer or similar
        // to convert HTML to image, or use a different approach
        
        // Create a simple colored rectangle as placeholder
        BufferedImage image = new BufferedImage(400, 250, BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g2d = image.createGraphics();
        
        // Set background
        g2d.setColor(java.awt.Color.WHITE);
        g2d.fillRect(0, 0, 400, 250);
        
        // Set text color
        g2d.setColor(java.awt.Color.BLACK);
        g2d.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 16));
        
        // Draw text
        g2d.drawString("Farmer ID Card", 20, 30);
        g2d.drawString("ID: " + farmerIdCode, 20, 60);
        g2d.drawString("Name: " + getFullName(farmer), 20, 90);
        g2d.drawString("Village: " + farmer.getVillage(), 20, 120);
        g2d.drawString("District: " + farmer.getDistrict(), 20, 150);
        g2d.drawString("State: " + farmer.getState(), 20, 180);
        
        g2d.dispose();
        
        // Convert to PNG
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "PNG", baos);
        return baos.toByteArray();
    }

    private String getFullName(Farmer farmer) {
        StringBuilder name = new StringBuilder();
        if (farmer.getSalutation() != null) name.append(farmer.getSalutation()).append(" ");
        if (farmer.getFirstName() != null) name.append(farmer.getFirstName()).append(" ");
        if (farmer.getMiddleName() != null) name.append(farmer.getMiddleName()).append(" ");
        if (farmer.getLastName() != null) name.append(farmer.getLastName());
        return name.toString().trim();
    }

    private String storePdfFile(byte[] pdfBytes, String farmerIdCode) throws IOException {
        String fileName = "ID_CARD_" + farmerIdCode + "_" + System.currentTimeMillis() + ".pdf";
        // Store in id-cards/pdf directory
        // This would need to be implemented in FileStorageService
        return fileName;
    }

    private String storePngFile(byte[] pngBytes, String farmerIdCode) throws IOException {
        String fileName = "ID_CARD_" + farmerIdCode + "_" + System.currentTimeMillis() + ".png";
        // Store in id-cards/png directory
        // This would need to be implemented in FileStorageService
        return fileName;
    }

    private FarmerIdCardDTO convertToDTO(FarmerIdCard idCard, Farmer farmer) {
        return FarmerIdCardDTO.builder()
                .id(idCard.getId())
                .farmerId(farmer.getId())
                .farmerIdCode(idCard.getFarmerIdCode())
                .pdfFileName(idCard.getPdfFileName())
                .pngFileName(idCard.getPngFileName())
                .generatedAt(idCard.getGeneratedAt())
                .generatedBy(idCard.getGeneratedBy())
                .status(idCard.getStatus())
                .expiresAt(idCard.getExpiresAt())
                .remarks(idCard.getRemarks())
                .farmerName(getFullName(farmer))
                .farmerPhoto(farmer.getPhotoFileName())
                .farmerAge(String.valueOf(Period.between(farmer.getDateOfBirth(), LocalDate.now()).getYears()))
                .farmerVillage(farmer.getVillage())
                .farmerDistrict(farmer.getDistrict())
                .farmerState(farmer.getState())
                .farmerContact(farmer.getContactNumber())
                .farmerEmail(farmer.getEmail())
                .build();
    }
}

