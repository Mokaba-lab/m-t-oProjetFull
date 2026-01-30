export interface WeatherReading {
  timestamp: number;
  temperature: number;
  humidity: number;
  pressure: number;
  windSpeed: number;
  windDirection: number;
}

export interface AlertThresholds {
  temperature: {
    min: number;
    max: number;
  };
  humidity: {
    min: number;
    max: number;
  };
  pressure: {
    min: number;
    max: number;
  };
  windSpeed: {
    max: number;
  };
}

export interface WeatherAlert {
  id: string;
  title: string;
  message: string;
  severity: 'info' | 'warning' | 'danger';
  timestamp: number;
  metric: string;
}
