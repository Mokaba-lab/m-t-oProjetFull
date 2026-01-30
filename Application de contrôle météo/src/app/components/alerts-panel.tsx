import { Card, CardContent, CardHeader, CardTitle } from "@/app/components/ui/card";
import { Alert, AlertDescription, AlertTitle } from "@/app/components/ui/alert";
import { AlertTriangle, AlertCircle, Info } from "lucide-react";
import { WeatherAlert } from "@/app/types/weather";
import { ScrollArea } from "@/app/components/ui/scroll-area";

interface AlertsPanelProps {
  alerts: WeatherAlert[];
}

export function AlertsPanel({ alerts }: AlertsPanelProps) {
  const getAlertIcon = (severity: WeatherAlert['severity']) => {
    switch (severity) {
      case 'danger':
        return AlertCircle;
      case 'warning':
        return AlertTriangle;
      default:
        return Info;
    }
  };

  const getAlertVariant = (severity: WeatherAlert['severity']) => {
    switch (severity) {
      case 'danger':
        return 'destructive';
      default:
        return 'default';
    }
  };

  return (
    <Card>
      <CardHeader>
        <CardTitle className="flex items-center justify-between">
          <span>Alertes actives</span>
          <span className="text-sm font-normal text-muted-foreground">
            {alerts.length} {alerts.length === 1 ? 'alerte' : 'alertes'}
          </span>
        </CardTitle>
      </CardHeader>
      <CardContent>
        <ScrollArea className="h-[300px] pr-4">
          {alerts.length === 0 ? (
            <div className="flex flex-col items-center justify-center h-full text-muted-foreground">
              <Info className="h-12 w-12 mb-2 opacity-50" />
              <p className="text-sm">Aucune alerte active</p>
            </div>
          ) : (
            <div className="space-y-3">
              {alerts.map((alert) => {
                const Icon = getAlertIcon(alert.severity);
                return (
                  <Alert key={alert.id} variant={getAlertVariant(alert.severity)}>
                    <Icon className="h-4 w-4" />
                    <AlertTitle>{alert.title}</AlertTitle>
                    <AlertDescription>
                      {alert.message}
                      <div className="text-xs mt-1 opacity-75">
                        {new Date(alert.timestamp).toLocaleString('fr-FR')}
                      </div>
                    </AlertDescription>
                  </Alert>
                );
              })}
            </div>
          )}
        </ScrollArea>
      </CardContent>
    </Card>
  );
}
