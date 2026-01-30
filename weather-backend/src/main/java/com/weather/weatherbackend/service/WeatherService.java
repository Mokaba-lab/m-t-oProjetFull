package com.weather.weatherbackend.service;

import com.weather.weatherbackend.entity.WeatherReading;
import com.weather.weatherbackend.entity.AlertThresholds;
import com.weather.weatherbackend.entity.WeatherAlert;
import com.weather.weatherbackend.repository.WeatherReadingRepository;
import com.weather.weatherbackend.repository.AlertThresholdsRepository;
import com.weather.weatherbackend.repository.WeatherAlertRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class WeatherService {
    
    @Autowired
    private WeatherReadingRepository weatherReadingRepository;
    
    @Autowired
    private AlertThresholdsRepository alertThresholdsRepository;
    
    @Autowired
    private WeatherAlertRepository weatherAlertRepository;
    
    public WeatherReading saveWeatherReading(WeatherReading reading) {
        WeatherReading savedReading = weatherReadingRepository.save(reading);
        checkThresholdsAndCreateAlerts(savedReading);
        return savedReading;
    }
    
    public WeatherReading getLatestReading() {
        return weatherReadingRepository.findLatestReading();
    }
    
    public List<WeatherReading> getLatestReadings(int limit) {
        return weatherReadingRepository.findLatestReadingsWithLimit(limit);
    }
    
    public List<WeatherReading> getReadingsSince(LocalDateTime since) {
        return weatherReadingRepository.findReadingsSince(since);
    }
    
    public AlertThresholds getAlertThresholds() {
        return alertThresholdsRepository.findFirstByOrderByIdAsc()
                .orElseGet(this::createDefaultThresholds);
    }
    
    public AlertThresholds updateAlertThresholds(AlertThresholds thresholds) {
        return alertThresholdsRepository.save(thresholds);
    }
    
    public List<WeatherAlert> getLatestAlerts(int limit) {
        return weatherAlertRepository.findLatestAlertsWithLimit(limit);
    }
    
    public List<WeatherAlert> getAlertsSince(LocalDateTime since) {
        return weatherAlertRepository.findAlertsSince(since);
    }
    
    private void checkThresholdsAndCreateAlerts(WeatherReading reading) {
        AlertThresholds thresholds = getAlertThresholds();
        
        if (reading.getTemperature() < thresholds.getTemperature().getMin()) {
            createAlert(
                "temp-low-" + UUID.randomUUID().toString().substring(0, 8),
                "Température basse",
                String.format("La température est descendue à %.1f°C (seuil: %.1f°C)", 
                    reading.getTemperature(), thresholds.getTemperature().getMin()),
                WeatherAlert.AlertSeverity.WARNING,
                reading,
                "temperature"
            );
        }
        
        if (reading.getTemperature() > thresholds.getTemperature().getMax()) {
            createAlert(
                "temp-high-" + UUID.randomUUID().toString().substring(0, 8),
                "Température élevée",
                String.format("La température a atteint %.1f°C (seuil: %.1f°C)", 
                    reading.getTemperature(), thresholds.getTemperature().getMax()),
                WeatherAlert.AlertSeverity.DANGER,
                reading,
                "temperature"
            );
        }
        
        if (reading.getHumidity() < thresholds.getHumidity().getMin()) {
            createAlert(
                "humidity-low-" + UUID.randomUUID().toString().substring(0, 8),
                "Humidité faible",
                String.format("L'humidité est à %.1f%% (seuil: %.1f%%)", 
                    reading.getHumidity(), thresholds.getHumidity().getMin()),
                WeatherAlert.AlertSeverity.WARNING,
                reading,
                "humidity"
            );
        }
        
        if (reading.getHumidity() > thresholds.getHumidity().getMax()) {
            createAlert(
                "humidity-high-" + UUID.randomUUID().toString().substring(0, 8),
                "Humidité élevée",
                String.format("L'humidité est à %.1f%% (seuil: %.1f%%)", 
                    reading.getHumidity(), thresholds.getHumidity().getMax()),
                WeatherAlert.AlertSeverity.WARNING,
                reading,
                "humidity"
            );
        }
        
        if (reading.getPressure() < thresholds.getPressure().getMin()) {
            createAlert(
                "pressure-low-" + UUID.randomUUID().toString().substring(0, 8),
                "Pression basse",
                String.format("La pression atmosphérique est à %.1f hPa (seuil: %.1f hPa)", 
                    reading.getPressure(), thresholds.getPressure().getMin()),
                WeatherAlert.AlertSeverity.WARNING,
                reading,
                "pressure"
            );
        }
        
        if (reading.getPressure() > thresholds.getPressure().getMax()) {
            createAlert(
                "pressure-high-" + UUID.randomUUID().toString().substring(0, 8),
                "Pression élevée",
                String.format("La pression atmosphérique est à %.1f hPa (seuil: %.1f hPa)", 
                    reading.getPressure(), thresholds.getPressure().getMax()),
                WeatherAlert.AlertSeverity.WARNING,
                reading,
                "pressure"
            );
        }
        
        if (reading.getWindSpeed() > thresholds.getWindSpeed().getMax()) {
            createAlert(
                "wind-high-" + UUID.randomUUID().toString().substring(0, 8),
                "Vent fort",
                String.format("La vitesse du vent est à %.1f km/h (seuil: %.1f km/h)", 
                    reading.getWindSpeed(), thresholds.getWindSpeed().getMax()),
                WeatherAlert.AlertSeverity.DANGER,
                reading,
                "windSpeed"
            );
        }
    }
    
    private void createAlert(String alertId, String title, String message, 
                           WeatherAlert.AlertSeverity severity, WeatherReading reading, String metric) {
        WeatherAlert alert = new WeatherAlert(
            alertId, title, message, severity, reading.getTimestamp(), metric
        );
        weatherAlertRepository.save(alert);
    }
    
    private AlertThresholds createDefaultThresholds() {
        AlertThresholds thresholds = new AlertThresholds();
        thresholds.getTemperature().setMin(0.0);
        thresholds.getTemperature().setMax(35.0);
        thresholds.getHumidity().setMin(20.0);
        thresholds.getHumidity().setMax(80.0);
        thresholds.getPressure().setMin(980.0);
        thresholds.getPressure().setMax(1030.0);
        thresholds.getWindSpeed().setMax(60.0);
        return alertThresholdsRepository.save(thresholds);
    }
}
