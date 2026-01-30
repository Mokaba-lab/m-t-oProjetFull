import { useState, useEffect, useCallback } from 'react';
import { WeatherReading, AlertThresholds, WeatherAlert } from '@/app/types/weather';

const API_BASE_URL = 'http://localhost:8080/api/weather';

const DEFAULT_THRESHOLDS: AlertThresholds = {
  temperature: { min: 0, max: 35 },
  humidity: { min: 20, max: 80 },
  pressure: { min: 980, max: 1030 },
  windSpeed: { max: 60 },
};

export function useWeatherSensors() {
  const [currentReading, setCurrentReading] = useState<WeatherReading | null>(null);
  const [history, setHistory] = useState<WeatherReading[]>([]);
  const [thresholds, setThresholds] = useState<AlertThresholds>(DEFAULT_THRESHOLDS);
  const [alerts, setAlerts] = useState<WeatherAlert[]>([]);
  const [isConnected, setIsConnected] = useState(false);
  const [loading, setLoading] = useState(true);

  // Fetch current reading from backend
  const fetchCurrentReading = useCallback(async () => {
    try {
      const response = await fetch(`${API_BASE_URL}/current`);
      const result = await response.json();
      
      if (result.status === 'success' && result.data) {
        const reading: WeatherReading = {
          timestamp: new Date(result.data.timestamp).getTime(),
          temperature: result.data.temperature,
          humidity: result.data.humidity,
          pressure: result.data.pressure,
          windSpeed: result.data.windSpeed,
          windDirection: result.data.windDirection,
        };
        setCurrentReading(reading);
        return reading;
      }
    } catch (error) {
      console.error('Error fetching current reading:', error);
    }
    return null;
  }, []);

  // Fetch history from backend
  const fetchHistory = useCallback(async (limit: number = 50) => {
    try {
      const response = await fetch(`${API_BASE_URL}/history?limit=${limit}`);
      const result = await response.json();
      
      if (result.status === 'success' && result.data) {
        const readings: WeatherReading[] = result.data.map((item: any) => ({
          timestamp: new Date(item.timestamp).getTime(),
          temperature: item.temperature,
          humidity: item.humidity,
          pressure: item.pressure,
          windSpeed: item.windSpeed,
          windDirection: item.windDirection,
        }));
        setHistory(readings);
      }
    } catch (error) {
      console.error('Error fetching history:', error);
    }
  }, []);

  // Fetch thresholds from backend
  const fetchThresholds = useCallback(async () => {
    try {
      const response = await fetch(`${API_BASE_URL}/thresholds`);
      const result = await response.json();
      
      if (result.status === 'success' && result.data) {
        const thresholds: AlertThresholds = {
          temperature: result.data.temperature,
          humidity: result.data.humidity,
          pressure: result.data.pressure,
          windSpeed: result.data.windSpeed,
        };
        setThresholds(thresholds);
      }
    } catch (error) {
      console.error('Error fetching thresholds:', error);
    }
  }, []);

  // Fetch alerts from backend
  const fetchAlerts = useCallback(async (limit: number = 20) => {
    try {
      const response = await fetch(`${API_BASE_URL}/alerts?limit=${limit}`);
      const result = await response.json();
      
      if (result.status === 'success' && result.data) {
        const alerts: WeatherAlert[] = result.data.map((item: any) => ({
          id: item.id,
          title: item.title,
          message: item.message,
          severity: item.severity,
          timestamp: new Date(item.timestamp).getTime(),
          metric: item.metric,
        }));
        setAlerts(alerts);
      }
    } catch (error) {
      console.error('Error fetching alerts:', error);
    }
  }, []);

  // Update thresholds on backend
  const updateThresholds = useCallback(async (newThresholds: AlertThresholds) => {
    try {
      const response = await fetch(`${API_BASE_URL}/thresholds`, {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(newThresholds),
      });
      
      const result = await response.json();
      if (result.status === 'success') {
        setThresholds(newThresholds);
        return true;
      }
    } catch (error) {
      console.error('Error updating thresholds:', error);
    }
    return false;
  }, []);

  // Check connection status
  const checkConnectionStatus = useCallback(async () => {
    try {
      const response = await fetch(`${API_BASE_URL}/status`);
      const result = await response.json();
      
      if (result.status === 'success' && result.data) {
        setIsConnected(result.data.isConnected);
      }
    } catch (error) {
      console.error('Error checking status:', error);
      setIsConnected(false);
    }
  }, []);

  // Initialize data
  useEffect(() => {
    const initializeData = async () => {
      setLoading(true);
      await Promise.all([
        fetchCurrentReading(),
        fetchHistory(),
        fetchThresholds(),
        fetchAlerts(),
        checkConnectionStatus(),
      ]);
      setLoading(false);
    };

    initializeData();

    // Set up periodic updates
    const interval = setInterval(async () => {
      await Promise.all([
        fetchCurrentReading(),
        fetchHistory(),
        fetchAlerts(),
        checkConnectionStatus(),
      ]);
    }, 3000);

    return () => clearInterval(interval);
  }, [fetchCurrentReading, fetchHistory, fetchThresholds, fetchAlerts, checkConnectionStatus]);

  const getStatus = (value: number, min: number, max: number): 'normal' | 'warning' | 'danger' => {
    if (value < min || value > max) {
      if (value < min - (max - min) * 0.1 || value > max + (max - min) * 0.1) {
        return 'danger';
      }
      return 'warning';
    }
    return 'normal';
  };

  const getTrend = (metric: keyof Pick<WeatherReading, 'temperature' | 'humidity' | 'pressure' | 'windSpeed'>): 'up' | 'down' | 'stable' => {
    if (history.length < 5) return 'stable';
    
    const recent = history.slice(-5).map(r => r[metric]);
    const avg = recent.reduce((a, b) => a + b, 0) / recent.length;
    const current = currentReading[metric];
    
    if (current > avg + 0.5) return 'up';
    if (current < avg - 0.5) return 'down';
    return 'stable';
  };

  return {
    currentReading,
    history,
    thresholds,
    setThresholds: updateThresholds,
    alerts,
    isConnected,
    loading,
    getStatus,
    getTrend,
  };
}
