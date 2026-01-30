package com.weather.weatherbackend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "alert_thresholds")
public class AlertThresholds {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Embedded
    private TemperatureThreshold temperature;
    
    @Embedded
    private HumidityThreshold humidity;
    
    @Embedded
    private PressureThreshold pressure;
    
    @Embedded
    private WindSpeedThreshold windSpeed;
    
    public AlertThresholds() {
        this.temperature = new TemperatureThreshold();
        this.humidity = new HumidityThreshold();
        this.pressure = new PressureThreshold();
        this.windSpeed = new WindSpeedThreshold();
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public TemperatureThreshold getTemperature() {
        return temperature;
    }
    
    public void setTemperature(TemperatureThreshold temperature) {
        this.temperature = temperature;
    }
    
    public HumidityThreshold getHumidity() {
        return humidity;
    }
    
    public void setHumidity(HumidityThreshold humidity) {
        this.humidity = humidity;
    }
    
    public PressureThreshold getPressure() {
        return pressure;
    }
    
    public void setPressure(PressureThreshold pressure) {
        this.pressure = pressure;
    }
    
    public WindSpeedThreshold getWindSpeed() {
        return windSpeed;
    }
    
    public void setWindSpeed(WindSpeedThreshold windSpeed) {
        this.windSpeed = windSpeed;
    }
    
    @Embeddable
    public static class TemperatureThreshold {
        @Column(nullable = false)
        private double min = 0.0;
        
        @Column(nullable = false)
        private double max = 35.0;
        
        public double getMin() { return min; }
        public void setMin(double min) { this.min = min; }
        public double getMax() { return max; }
        public void setMax(double max) { this.max = max; }
    }
    
    @Embeddable
    public static class HumidityThreshold {
        @Column(nullable = false)
        private double min = 20.0;
        
        @Column(nullable = false)
        private double max = 80.0;
        
        public double getMin() { return min; }
        public void setMin(double min) { this.min = min; }
        public double getMax() { return max; }
        public void setMax(double max) { this.max = max; }
    }
    
    @Embeddable
    public static class PressureThreshold {
        @Column(nullable = false)
        private double min = 980.0;
        
        @Column(nullable = false)
        private double max = 1030.0;
        
        public double getMin() { return min; }
        public void setMin(double min) { this.min = min; }
        public double getMax() { return max; }
        public void setMax(double max) { this.max = max; }
    }
    
    @Embeddable
    public static class WindSpeedThreshold {
        @Column(nullable = false)
        private double max = 60.0;
        
        public double getMax() { return max; }
        public void setMax(double max) { this.max = max; }
    }
}
