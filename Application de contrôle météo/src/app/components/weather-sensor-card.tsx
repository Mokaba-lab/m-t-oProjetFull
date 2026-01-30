import { Card, CardContent, CardHeader, CardTitle } from "@/app/components/ui/card";
import { Badge } from "@/app/components/ui/badge";
import { LucideIcon } from "lucide-react";
import { cn } from "@/app/components/ui/utils";

interface WeatherSensorCardProps {
  title: string;
  value: number;
  unit: string;
  icon: LucideIcon;
  trend?: "up" | "down" | "stable";
  status?: "normal" | "warning" | "danger";
  min?: number;
  max?: number;
}

export function WeatherSensorCard({
  title,
  value,
  unit,
  icon: Icon,
  trend,
  status = "normal",
  min,
  max,
}: WeatherSensorCardProps) {
  const statusColors = {
    normal: "bg-green-500/10 text-green-600 border-green-500/20",
    warning: "bg-yellow-500/10 text-yellow-600 border-yellow-500/20",
    danger: "bg-red-500/10 text-red-600 border-red-500/20",
  };

  const iconColors = {
    normal: "text-green-600",
    warning: "text-yellow-600",
    danger: "text-red-600",
  };

  return (
    <Card className={cn("transition-all", statusColors[status])}>
      <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
        <CardTitle className="text-sm font-medium">{title}</CardTitle>
        <Icon className={cn("h-5 w-5", iconColors[status])} />
      </CardHeader>
      <CardContent>
        <div className="text-2xl font-bold">
          {value.toFixed(1)} {unit}
        </div>
        <div className="flex items-center justify-between mt-2">
          {trend && (
            <p className="text-xs text-muted-foreground">
              {trend === "up" && "↑ En hausse"}
              {trend === "down" && "↓ En baisse"}
              {trend === "stable" && "→ Stable"}
            </p>
          )}
          {(min !== undefined || max !== undefined) && (
            <p className="text-xs text-muted-foreground">
              {min !== undefined && `Min: ${min}${unit}`}
              {min !== undefined && max !== undefined && " / "}
              {max !== undefined && `Max: ${max}${unit}`}
            </p>
          )}
        </div>
        {status !== "normal" && (
          <Badge variant="outline" className="mt-2 text-xs">
            {status === "warning" ? "⚠ Attention" : "🚨 Alerte"}
          </Badge>
        )}
      </CardContent>
    </Card>
  );
}
