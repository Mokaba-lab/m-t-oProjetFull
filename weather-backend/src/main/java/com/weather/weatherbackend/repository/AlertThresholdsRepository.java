package com.weather.weatherbackend.repository;

import com.weather.weatherbackend.entity.AlertThresholds;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AlertThresholdsRepository extends JpaRepository<AlertThresholds, Long> {
    
    Optional<AlertThresholds> findFirstByOrderByIdAsc();
}
