import { useWeatherSensors } from "@/app/hooks/use-weather-sensors";
import { WeatherSensorCard } from "@/app/components/weather-sensor-card";
import { AlertSettings } from "@/app/components/alert-settings";
import { WeatherCharts } from "@/app/components/weather-charts";
import { AlertsPanel } from "@/app/components/alerts-panel";
import { 
  Thermometer, 
  Droplets, 
  Gauge, 
  Wind, 
  Radio, 
  Compass,
  CloudSun 
} from "lucide-react";
import { Badge } from "@/app/components/ui/badge";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/app/components/ui/tabs";

export default function App() {
  const {
    currentReading,
    history,
    thresholds,
    setThresholds,
    alerts,
    isConnected,
    getStatus,
    getTrend,
  } = useWeatherSensors();

  const getWindDirection = (degrees: number): string => {
    const directions = ['N', 'NE', 'E', 'SE', 'S', 'SO', 'O', 'NO'];
    const index = Math.round(degrees / 45) % 8;
    return directions[index];
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-50 to-indigo-100 p-4 md:p-8">
      <div className="max-w-7xl mx-auto space-y-6">
        {/* Header */}
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-3">
            <CloudSun className="h-10 w-10 text-blue-600" />
            <div>
              <h1 className="text-3xl font-bold text-gray-900">
                Station Météo
              </h1>
              <p className="text-sm text-gray-600">
                Surveillance et contrôle en temps réel
              </p>
            </div>
          </div>
          <div className="flex items-center gap-2">
            <Radio className={`h-5 w-5 ${isConnected ? 'text-green-600 animate-pulse' : 'text-red-600'}`} />
            <Badge variant={isConnected ? "default" : "destructive"}>
              {isConnected ? 'Connecté' : 'Déconnecté'}
            </Badge>
          </div>
        </div>

        {/* Sensor Cards */}
        <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
          <WeatherSensorCard
            title="Température"
            value={currentReading.temperature}
            unit="°C"
            icon={Thermometer}
            trend={getTrend('temperature')}
            status={getStatus(
              currentReading.temperature,
              thresholds.temperature.min,
              thresholds.temperature.max
            )}
          />
          <WeatherSensorCard
            title="Humidité"
            value={currentReading.humidity}
            unit="%"
            icon={Droplets}
            trend={getTrend('humidity')}
            status={getStatus(
              currentReading.humidity,
              thresholds.humidity.min,
              thresholds.humidity.max
            )}
          />
          <WeatherSensorCard
            title="Pression"
            value={currentReading.pressure}
            unit="hPa"
            icon={Gauge}
            trend={getTrend('pressure')}
            status={getStatus(
              currentReading.pressure,
              thresholds.pressure.min,
              thresholds.pressure.max
            )}
          />
          <WeatherSensorCard
            title="Vitesse du vent"
            value={currentReading.windSpeed}
            unit="km/h"
            icon={Wind}
            trend={getTrend('windSpeed')}
            status={getStatus(
              currentReading.windSpeed,
              0,
              thresholds.windSpeed.max
            )}
          />
        </div>

        {/* Additional Info */}
        <div className="grid gap-4 md:grid-cols-2">
          <div className="bg-white/80 backdrop-blur-sm rounded-lg p-4 shadow-sm border border-gray-200">
            <div className="flex items-center gap-2 text-gray-700">
              <Compass className="h-5 w-5" />
              <span className="text-sm font-medium">Direction du vent:</span>
              <span className="font-bold">{getWindDirection(currentReading.windDirection)} ({currentReading.windDirection.toFixed(0)}°)</span>
            </div>
          </div>
          <div className="bg-white/80 backdrop-blur-sm rounded-lg p-4 shadow-sm border border-gray-200">
            <div className="flex items-center gap-2 text-gray-700">
              <span className="text-sm font-medium">Dernière mise à jour:</span>
              <span className="font-bold">
                {new Date(currentReading.timestamp).toLocaleTimeString('fr-FR')}
              </span>
            </div>
          </div>
        </div>

        {/* Main Content */}
        <Tabs defaultValue="charts" className="space-y-4">
          <TabsList className="grid w-full md:w-auto grid-cols-3">
            <TabsTrigger value="charts">Graphiques</TabsTrigger>
            <TabsTrigger value="alerts">Alertes</TabsTrigger>
            <TabsTrigger value="settings">Paramètres</TabsTrigger>
          </TabsList>

          <TabsContent value="charts" className="space-y-4">
            <WeatherCharts data={history} />
          </TabsContent>

          <TabsContent value="alerts" className="space-y-4">
            <AlertsPanel alerts={alerts} />
          </TabsContent>

          <TabsContent value="settings" className="space-y-4">
            <AlertSettings thresholds={thresholds} onUpdate={setThresholds} />
          </TabsContent>
        </Tabs>
      </div>
    </div>
  );
}
