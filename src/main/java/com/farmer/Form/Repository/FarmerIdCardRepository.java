package com.farmer.Form.Repository;

import com.farmer.Form.Entity.FarmerIdCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface FarmerIdCardRepository extends JpaRepository<FarmerIdCard, Long> {
    
    Optional<FarmerIdCard> findByFarmerId(Long farmerId);
    
    Optional<FarmerIdCard> findByFarmerIdCode(String farmerIdCode);
    
    List<FarmerIdCard> findByStatus(String status);
    
    List<FarmerIdCard> findByGeneratedBy(String generatedBy);
    
    @Query("SELECT fic FROM FarmerIdCard fic WHERE fic.farmer.state = :state")
    List<FarmerIdCard> findByFarmerState(@Param("state") String state);
    
    @Query("SELECT fic FROM FarmerIdCard fic WHERE fic.farmer.district = :district")
    List<FarmerIdCard> findByFarmerDistrict(@Param("district") String district);
    
    @Query("SELECT fic FROM FarmerIdCard fic WHERE fic.farmer.village = :village")
    List<FarmerIdCard> findByFarmerVillage(@Param("village") String village);
    
    @Query("SELECT fic FROM FarmerIdCard fic WHERE fic.farmer.assignedEmployee.email = :employeeEmail")
    List<FarmerIdCard> findByAssignedEmployeeEmail(@Param("employeeEmail") String employeeEmail);
    
    boolean existsByFarmerId(Long farmerId);
    
    boolean existsByFarmerIdCode(String farmerIdCode);
}

