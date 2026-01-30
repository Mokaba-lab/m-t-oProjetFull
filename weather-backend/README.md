# Weather Backend - Spring Boot

Backend Spring Boot pour l'application de contrôle météo qui reçoit les données des capteurs ESP32 et les sert au frontend React.

## Architecture

### Entités
- **WeatherReading**: Données météorologiques (température, humidité, pression, vent)
- **AlertThresholds**: Seuils d'alerte configurables
- **WeatherAlert**: Alertes générées automatiquement

### API Endpoints

#### Pour l'ESP32 (envoi de données)
- `POST /api/sensor/data` - Envoi d'une lecture de capteur
- `POST /api/sensor/batch` - Envoi multiple de lectures
- `GET /api/sensor/status` - Vérification du statut de connexion

#### Pour le Frontend React
- `GET /api/weather/current` - Lecture actuelle
- `GET /api/weather/history?limit=50` - Historique des lectures
- `GET /api/weather/thresholds` - Seuils d'alerte
- `PUT /api/weather/thresholds` - Mise à jour des seuils
- `GET /api/weather/alerts?limit=20` - Liste des alertes
- `GET /api/weather/status` - Statut de connexion

## Lancement

### Prérequis
- Java 17+
- Maven 3.6+

### Démarrage
```bash
cd weather-backend
mvn spring-boot:run
```

Le serveur démarre sur `http://localhost:8080`

### Base de données
- H2 en mémoire (auto-configurée)
- Console H2 disponible sur `http://localhost:8080/h2-console`
- URL: `jdbc:h2:mem:weatherdb`
- Username: `sa`
- Password: vide

## Format des données ESP32

### JSON pour une seule lecture
```json
{
  "timestamp": "2024-01-29T12:30:00",
  "temperature": 22.5,
  "humidity": 65.2,
  "pressure": 1013.25,
  "windSpeed": 15.3,
  "windDirection": 180.0
}
```

### JSON pour plusieurs lectures
```json
{
  "data": [
    {
      "timestamp": "2024-01-29T12:30:00",
      "temperature": 22.5,
      "humidity": 65.2,
      "pressure": 1013.25,
      "windSpeed": 15.3,
      "windDirection": 180.0
    },
    {
      "timestamp": "2024-01-29T12:33:00",
      "temperature": 22.8,
      "humidity": 64.9,
      "pressure": 1013.1,
      "windSpeed": 16.1,
      "windDirection": 185.0
    }
  ]
}
```

## Configuration CORS

Le backend est configuré pour accepter les requêtes depuis:
- `http://localhost:5173` (Vite dev server)
- `http://localhost:3000` (React dev server)
- `http://127.0.0.1:5173`
- `http://127.0.0.1:3000`

## Logs

Les logs sont configurés pour afficher:
- Requêtes HTTP (DEBUG)
- Requêtes SQL (DEBUG)
- Logs de l'application (INFO)

## Sécurité

Pour le développement, CORS est configuré avec `*`. En production, il faudra restreindre aux domaines spécifiques.
