package com.weather.weatherbackend.repository;

import com.weather.weatherbackend.entity.WeatherAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface WeatherAlertRepository extends JpaRepository<WeatherAlert, Long> {
    
    @Query("SELECT wa FROM WeatherAlert wa ORDER BY wa.timestamp DESC")
    List<WeatherAlert> findLatestAlerts();
    
    @Query("SELECT wa FROM WeatherAlert wa ORDER BY wa.timestamp DESC LIMIT :limit")
    List<WeatherAlert> findLatestAlertsWithLimit(@Param("limit") int limit);
    
    @Query("SELECT wa FROM WeatherAlert wa WHERE wa.timestamp >= :since ORDER BY wa.timestamp DESC")
    List<WeatherAlert> findAlertsSince(@Param("since") LocalDateTime since);
    
    @Query("SELECT COUNT(wa) FROM WeatherAlert wa WHERE wa.timestamp >= :since")
    long countAlertsSince(@Param("since") LocalDateTime since);
    
    @Query("SELECT wa FROM WeatherAlert wa WHERE wa.severity = :severity ORDER BY wa.timestamp DESC")
    List<WeatherAlert> findAlertsBySeverity(@Param("severity") WeatherAlert.AlertSeverity severity);
}
