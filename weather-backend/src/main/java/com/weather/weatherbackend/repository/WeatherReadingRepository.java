package com.weather.weatherbackend.repository;

import com.weather.weatherbackend.entity.WeatherReading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface WeatherReadingRepository extends JpaRepository<WeatherReading, Long> {
    
    @Query("SELECT wr FROM WeatherReading wr ORDER BY wr.timestamp DESC")
    List<WeatherReading> findLatestReadings();
    
    @Query("SELECT wr FROM WeatherReading wr WHERE wr.timestamp >= :since ORDER BY wr.timestamp DESC")
    List<WeatherReading> findReadingsSince(@Param("since") LocalDateTime since);
    
    @Query("SELECT wr FROM WeatherReading wr ORDER BY wr.timestamp DESC LIMIT :limit")
    List<WeatherReading> findLatestReadingsWithLimit(@Param("limit") int limit);
    
    @Query("SELECT wr FROM WeatherReading wr ORDER BY wr.timestamp DESC LIMIT 1")
    WeatherReading findLatestReading();
    
    @Query("SELECT COUNT(wr) FROM WeatherReading wr WHERE wr.timestamp >= :since")
    long countReadingsSince(@Param("since") LocalDateTime since);
}
