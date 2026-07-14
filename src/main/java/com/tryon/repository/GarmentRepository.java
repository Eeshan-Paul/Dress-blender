package com.tryon.repository;

import com.tryon.entity.Garment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GarmentRepository extends JpaRepository<Garment, Long> {
    List<Garment> findByUserIdOrderByUploadedAtDesc(Long userId);
    List<Garment> findByUserIdAndCategoryOrderByUploadedAtDesc(Long userId, Garment.GarmentCategory category);
}
