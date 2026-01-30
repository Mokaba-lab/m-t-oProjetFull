package com.weather.weatherbackend.controller;

import com.weather.weatherbackend.entity.WeatherReading;
import com.weather.weatherbackend.entity.AlertThresholds;
import com.weather.weatherbackend.entity.WeatherAlert;
import com.weather.weatherbackend.service.WeatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/weather")
@CrossOrigin(origins = "*")
public class WeatherController {
    
    @Autowired
    private WeatherService weatherService;
    
    @GetMapping("/current")
    public ResponseEntity<?> getCurrentReading() {
        try {
            WeatherReading reading = weatherService.getLatestReading();
            if (reading == null) {
                return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "data", (Object) null,
                    "message", "Aucune donnée disponible"
                ));
            }
            
            Map<String, Object> data = new HashMap<>();
            data.put("timestamp", reading.getTimestamp());
            data.put("temperature", reading.getTemperature());
            data.put("humidity", reading.getHumidity());
            data.put("pressure", reading.getPressure());
            data.put("windSpeed", reading.getWindSpeed());
            data.put("windDirection", reading.getWindDirection());
            
            return ResponseEntity.ok(Map.of(
                "status", "success",
                "data", data
            ));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "status", "error",
                "message", "Erreur lors de la récupération des données: " + e.getMessage()
            ));
        }
    }
    
    @GetMapping("/history")
    public ResponseEntity<?> getHistory(@RequestParam(defaultValue = "50") int limit) {
        try {
            List<WeatherReading> readings = weatherService.getLatestReadings(limit);
            
            return ResponseEntity.ok(Map.of(
                "status", "success",
                "data", readings.stream().map(reading -> {
                    Map<String, Object> data = new HashMap<>();
                    data.put("timestamp", reading.getTimestamp());
                    data.put("temperature", reading.getTemperature());
                    data.put("humidity", reading.getHumidity());
                    data.put("pressure", reading.getPressure());
                    data.put("windSpeed", reading.getWindSpeed());
                    data.put("windDirection", reading.getWindDirection());
                    return data;
                }).toList()
            ));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "status", "error",
                "message", "Erreur lors de la récupération de l'historique: " + e.getMessage()
            ));
        }
    }
    
    @GetMapping("/thresholds")
    public ResponseEntity<?> getThresholds() {
        try {
            AlertThresholds thresholds = weatherService.getAlertThresholds();
            
            Map<String, Object> data = new HashMap<>();
            data.put("temperature", Map.of(
                "min", thresholds.getTemperature().getMin(),
                "max", thresholds.getTemperature().getMax()
            ));
            data.put("humidity", Map.of(
                "min", thresholds.getHumidity().getMin(),
                "max", thresholds.getHumidity().getMax()
            ));
            data.put("pressure", Map.of(
                "min", thresholds.getPressure().getMin(),
                "max", thresholds.getPressure().getMax()
            ));
            data.put("windSpeed", Map.of(
                "max", thresholds.getWindSpeed().getMax()
            ));
            
            return ResponseEntity.ok(Map.of(
                "status", "success",
                "data", data
            ));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "status", "error",
                "message", "Erreur lors de la récupération des seuils: " + e.getMessage()
            ));
        }
    }
    
    @PutMapping("/thresholds")
    public ResponseEntity<?> updateThresholds(@RequestBody ThresholdsUpdateRequest request) {
        try {
            AlertThresholds thresholds = weatherService.getAlertThresholds();
            
            if (request.getTemperature() != null) {
                if (request.getTemperature().getMin() != null) {
                    thresholds.getTemperature().setMin(request.getTemperature().getMin());
                }
                if (request.getTemperature().getMax() != null) {
                    thresholds.getTemperature().setMax(request.getTemperature().getMax());
                }
            }
            
            if (request.getHumidity() != null) {
                if (request.getHumidity().getMin() != null) {
                    thresholds.getHumidity().setMin(request.getHumidity().getMin());
                }
                if (request.getHumidity().getMax() != null) {
                    thresholds.getHumidity().setMax(request.getHumidity().getMax());
                }
            }
            
            if (request.getPressure() != null) {
                if (request.getPressure().getMin() != null) {
                    thresholds.getPressure().setMin(request.getPressure().getMin());
                }
                if (request.getPressure().getMax() != null) {
                    thresholds.getPressure().setMax(request.getPressure().getMax());
                }
            }
            
            if (request.getWindSpeed() != null && request.getWindSpeed().getMax() != null) {
                thresholds.getWindSpeed().setMax(request.getWindSpeed().getMax());
            }
            
            AlertThresholds updatedThresholds = weatherService.updateAlertThresholds(thresholds);
            
            return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Seuils mis à jour avec succès",
                "data", updatedThresholds
            ));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "status", "error",
                "message", "Erreur lors de la mise à jour des seuils: " + e.getMessage()
            ));
        }
    }
    
    @GetMapping("/alerts")
    public ResponseEntity<?> getAlerts(@RequestParam(defaultValue = "20") int limit) {
        try {
            List<WeatherAlert> alerts = weatherService.getLatestAlerts(limit);
            
            return ResponseEntity.ok(Map.of(
                "status", "success",
                "data", alerts.stream().map(alert -> {
                    Map<String, Object> data = new HashMap<>();
                    data.put("id", alert.getAlertId());
                    data.put("title", alert.getTitle());
                    data.put("message", alert.getMessage());
                    data.put("severity", alert.getSeverity().name());
                    data.put("timestamp", alert.getTimestamp());
                    data.put("metric", alert.getMetric());
                    return data;
                }).toList()
            ));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "status", "error",
                "message", "Erreur lors de la récupération des alertes: " + e.getMessage()
            ));
        }
    }
    
    @GetMapping("/status")
    public ResponseEntity<?> getConnectionStatus() {
        try {
            WeatherReading latestReading = weatherService.getLatestReading();
            boolean isConnected = latestReading != null && 
                latestReading.getTimestamp().isAfter(LocalDateTime.now().minusMinutes(5));
            
            return ResponseEntity.ok(Map.of(
                "status", "success",
                "data", Map.of(
                    "isConnected", isConnected,
                    "lastReading", latestReading != null ? latestReading.getTimestamp() : null,
                    "message", isConnected ? "Station connectée" : "Station déconnectée"
                )
            ));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "status", "error",
                "message", "Erreur lors de la vérification du statut: " + e.getMessage()
            ));
        }
    }
    
    public static class ThresholdsUpdateRequest {
        private ThresholdValue temperature;
        private ThresholdValue humidity;
        private ThresholdValue pressure;
        private WindSpeedThreshold windSpeed;
        
        public ThresholdValue getTemperature() { return temperature; }
        public void setTemperature(ThresholdValue temperature) { this.temperature = temperature; }
        
        public ThresholdValue getHumidity() { return humidity; }
        public void setHumidity(ThresholdValue humidity) { this.humidity = humidity; }
        
        public ThresholdValue getPressure() { return pressure; }
        public void setPressure(ThresholdValue pressure) { this.pressure = pressure; }
        
        public WindSpeedThreshold getWindSpeed() { return windSpeed; }
        public void setWindSpeed(WindSpeedThreshold windSpeed) { this.windSpeed = windSpeed; }
    }
    
    public static class ThresholdValue {
        private Double min;
        private Double max;
        
        public Double getMin() { return min; }
        public void setMin(Double min) { this.min = min; }
        
        public Double getMax() { return max; }
        public void setMax(Double max) { this.max = max; }
    }
    
    public static class WindSpeedThreshold {
        private Double max;
        
        public Double getMax() { return max; }
        public void setMax(Double max) { this.max = max; }
    }
}
