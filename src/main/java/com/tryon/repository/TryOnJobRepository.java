package com.tryon.repository;

import com.tryon.entity.TryOnJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TryOnJobRepository extends JpaRepository<TryOnJob, String> {
    Optional<TryOnJob> findByUserIdAndGarmentId(Long userId, Long garmentId);
}
