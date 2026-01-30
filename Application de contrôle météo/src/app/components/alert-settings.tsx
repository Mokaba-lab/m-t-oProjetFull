import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/app/components/ui/card";
import { Label } from "@/app/components/ui/label";
import { Input } from "@/app/components/ui/input";
import { Button } from "@/app/components/ui/button";
import { AlertThresholds } from "@/app/types/weather";

interface AlertSettingsProps {
  thresholds: AlertThresholds;
  onUpdate: (thresholds: AlertThresholds) => void;
}

export function AlertSettings({ thresholds, onUpdate }: AlertSettingsProps) {
  const handleChange = (key: keyof AlertThresholds, field: 'min' | 'max', value: string) => {
    const numValue = parseFloat(value);
    if (!isNaN(numValue)) {
      onUpdate({
        ...thresholds,
        [key]: {
          ...thresholds[key],
          [field]: numValue,
        },
      });
    }
  };

  return (
    <Card>
      <CardHeader>
        <CardTitle>Paramètres d'alerte</CardTitle>
        <CardDescription>
          Configurez les seuils pour déclencher des alertes automatiques
        </CardDescription>
      </CardHeader>
      <CardContent className="space-y-6">
        {/* Temperature */}
        <div className="space-y-2">
          <Label className="text-sm font-semibold">Température (°C)</Label>
          <div className="grid grid-cols-2 gap-4">
            <div>
              <Label htmlFor="temp-min" className="text-xs text-muted-foreground">
                Minimum
              </Label>
              <Input
                id="temp-min"
                type="number"
                value={thresholds.temperature.min}
                onChange={(e) => handleChange('temperature', 'min', e.target.value)}
                step="0.5"
              />
            </div>
            <div>
              <Label htmlFor="temp-max" className="text-xs text-muted-foreground">
                Maximum
              </Label>
              <Input
                id="temp-max"
                type="number"
                value={thresholds.temperature.max}
                onChange={(e) => handleChange('temperature', 'max', e.target.value)}
                step="0.5"
              />
            </div>
          </div>
        </div>

        {/* Humidity */}
        <div className="space-y-2">
          <Label className="text-sm font-semibold">Humidité (%)</Label>
          <div className="grid grid-cols-2 gap-4">
            <div>
              <Label htmlFor="humidity-min" className="text-xs text-muted-foreground">
                Minimum
              </Label>
              <Input
                id="humidity-min"
                type="number"
                value={thresholds.humidity.min}
                onChange={(e) => handleChange('humidity', 'min', e.target.value)}
                step="1"
              />
            </div>
            <div>
              <Label htmlFor="humidity-max" className="text-xs text-muted-foreground">
                Maximum
              </Label>
              <Input
                id="humidity-max"
                type="number"
                value={thresholds.humidity.max}
                onChange={(e) => handleChange('humidity', 'max', e.target.value)}
                step="1"
              />
            </div>
          </div>
        </div>

        {/* Pressure */}
        <div className="space-y-2">
          <Label className="text-sm font-semibold">Pression (hPa)</Label>
          <div className="grid grid-cols-2 gap-4">
            <div>
              <Label htmlFor="pressure-min" className="text-xs text-muted-foreground">
                Minimum
              </Label>
              <Input
                id="pressure-min"
                type="number"
                value={thresholds.pressure.min}
                onChange={(e) => handleChange('pressure', 'min', e.target.value)}
                step="1"
              />
            </div>
            <div>
              <Label htmlFor="pressure-max" className="text-xs text-muted-foreground">
                Maximum
              </Label>
              <Input
                id="pressure-max"
                type="number"
                value={thresholds.pressure.max}
                onChange={(e) => handleChange('pressure', 'max', e.target.value)}
                step="1"
              />
            </div>
          </div>
        </div>

        {/* Wind Speed */}
        <div className="space-y-2">
          <Label className="text-sm font-semibold">Vitesse du vent (km/h)</Label>
          <div className="grid grid-cols-2 gap-4">
            <div>
              <Label htmlFor="wind-max" className="text-xs text-muted-foreground">
                Maximum
              </Label>
              <Input
                id="wind-max"
                type="number"
                value={thresholds.windSpeed.max}
                onChange={(e) => handleChange('windSpeed', 'max', e.target.value)}
                step="1"
              />
            </div>
          </div>
        </div>

        <Button className="w-full" variant="outline">
          Réinitialiser aux valeurs par défaut
        </Button>
      </CardContent>
    </Card>
  );
}
