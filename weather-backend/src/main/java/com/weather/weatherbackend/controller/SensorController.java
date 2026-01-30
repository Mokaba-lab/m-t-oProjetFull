package com.weather.weatherbackend.controller;

import com.weather.weatherbackend.entity.WeatherReading;
import com.weather.weatherbackend.service.WeatherService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/sensor")
@CrossOrigin(origins = "*")
public class SensorController {
    
    @Autowired
    private WeatherService weatherService;
    
    @PostMapping("/data")
    public ResponseEntity<?> receiveSensorData(@Valid @RequestBody SensorDataRequest request) {
        try {
            WeatherReading reading = new WeatherReading();
            reading.setTimestamp(request.getTimestamp() != null ? 
                request.getTimestamp() : LocalDateTime.now());
            reading.setTemperature(request.getTemperature());
            reading.setHumidity(request.getHumidity());
            reading.setPressure(request.getPressure());
            reading.setWindSpeed(request.getWindSpeed());
            reading.setWindDirection(request.getWindDirection());
            
            WeatherReading savedReading = weatherService.saveWeatherReading(reading);
            
            return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Données enregistrées avec succès",
                "id", savedReading.getId(),
                "timestamp", savedReading.getTimestamp()
            ));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "status", "error",
                "message", "Erreur lors de l'enregistrement des données: " + e.getMessage()
            ));
        }
    }
    
    @PostMapping("/batch")
    public ResponseEntity<?> receiveBatchSensorData(@Valid @RequestBody BatchSensorDataRequest request) {
        try {
            int successCount = 0;
            int errorCount = 0;
            
            for (SensorDataRequest data : request.getData()) {
                try {
                    WeatherReading reading = new WeatherReading();
                    reading.setTimestamp(data.getTimestamp() != null ? 
                        data.getTimestamp() : LocalDateTime.now());
                    reading.setTemperature(data.getTemperature());
                    reading.setHumidity(data.getHumidity());
                    reading.setPressure(data.getPressure());
                    reading.setWindSpeed(data.getWindSpeed());
                    reading.setWindDirection(data.getWindDirection());
                    
                    weatherService.saveWeatherReading(reading);
                    successCount++;
                    
                } catch (Exception e) {
                    errorCount++;
                }
            }
            
            return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Traitement du lot terminé",
                "successCount", successCount,
                "errorCount", errorCount,
                "totalCount", request.getData().size()
            ));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "status", "error",
                "message", "Erreur lors du traitement du lot: " + e.getMessage()
            ));
        }
    }
    
    @GetMapping("/status")
    public ResponseEntity<?> getSensorStatus() {
        try {
            WeatherReading latestReading = weatherService.getLatestReading();
            boolean isConnected = latestReading != null && 
                latestReading.getTimestamp().isAfter(LocalDateTime.now().minusMinutes(5));
            
            return ResponseEntity.ok(Map.of(
                "status", "success",
                "connected", isConnected,
                "lastReading", latestReading != null ? latestReading.getTimestamp() : null,
                "message", isConnected ? "Capteur connecté" : "Capteur déconnecté"
            ));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "status", "error",
                "message", "Erreur lors de la vérification du statut: " + e.getMessage()
            ));
        }
    }
    
    public static class SensorDataRequest {
        private LocalDateTime timestamp;
        private double temperature;
        private double humidity;
        private double pressure;
        private double windSpeed;
        private double windDirection;
        
        public LocalDateTime getTimestamp() { return timestamp; }
        public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
        
        public double getTemperature() { return temperature; }
        public void setTemperature(double temperature) { this.temperature = temperature; }
        
        public double getHumidity() { return humidity; }
        public void setHumidity(double humidity) { this.humidity = humidity; }
        
        public double getPressure() { return pressure; }
        public void setPressure(double pressure) { this.pressure = pressure; }
        
        public double getWindSpeed() { return windSpeed; }
        public void setWindSpeed(double windSpeed) { this.windSpeed = windSpeed; }
        
        public double getWindDirection() { return windDirection; }
        public void setWindDirection(double windDirection) { this.windDirection = windDirection; }
    }
    
    public static class BatchSensorDataRequest {
        private java.util.List<SensorDataRequest> data;
        
        public java.util.List<SensorDataRequest> getData() { return data; }
        public void setData(java.util.List<SensorDataRequest> data) { this.data = data; }
    }
}
