# Guide Complet - Application de Contrôle Météo

## Architecture Complète

```
┌─────────────────┐    WiFi    ┌─────────────────┐    HTTP    ┌─────────────────┐
│   ESP32         │ ────────► │   Backend       │ ────────► │  Frontend       │
│   (Capteurs)    │           │   Spring Boot   │           │   React         │
│                 │           │   (Port 8080)   │           │   (Port 5173)   │
└─────────────────┘           └─────────────────┘           └─────────────────┘
```

## Étapes de Démarrage

### 1. Prérequis

**Outils requis:**
- Java 17+ 
- Maven 3.6+
- Node.js 16+
- Arduino IDE ou PlatformIO
- ESP32 avec capteurs

**Installation:**
```bash
# Vérifier Java
java -version

# Vérifier Maven  
mvn --version

# Vérifier Node
node --version
npm --version
```

### 2. Démarrer le Backend

```bash
cd weather-backend
# Option 1: Script Windows
start-backend.bat

# Option 2: Manuel
mvn clean spring-boot:run
```

**Backend accessible sur:**
- API: `http://localhost:8080`
- Console H2: `http://localhost:8080/h2-console`
  - URL: `jdbc:h2:mem:weatherdb`
  - Username: `sa`
  - Password: vide

### 3. Démarrer le Frontend

```bash
cd "Application de contrôle météo"
npm install
npm run dev
```

**Frontend accessible sur:**
- Application: `http://localhost:5173`

### 4. Configurer l'ESP32

1. **Ouvrir** `esp32-example/esp32_weather_station.ino`
2. **Modifier** les paramètres WiFi:
   ```cpp
   const char* ssid = "VOTRE_SSID_WIFI";
   const char* password = "VOTRE_MOT_DE_PASSE";
   ```
3. **Modifier** l'IP du backend:
   ```cpp
   const char* backend_url = "http://192.168.1.100:8080";
   ```
4. **Uploader** le code sur l'ESP32

### 5. Tester le Système

#### Test avec Python (recommandé)
```bash
cd weather-backend
python test-data.py
```

#### Test avec curl
```bash
# Envoyer des données
curl -X POST http://localhost:8080/api/sensor/data \
  -H "Content-Type: application/json" \
  -d '{
    "temperature": 22.5,
    "humidity": 65.2,
    "pressure": 1013.25,
    "windSpeed": 15.3,
    "windDirection": 180.0
  }'

# Vérifier les données
curl http://localhost:8080/api/weather/current
```

## API Endpoints

### Pour l'ESP32
- `POST /api/sensor/data` - Envoi d'une lecture
- `POST /api/sensor/batch` - Envoi multiple
- `GET /api/sensor/status` - Statut connexion

### Pour le Frontend
- `GET /api/weather/current` - Lecture actuelle
- `GET /api/weather/history?limit=50` - Historique
- `GET /api/weather/thresholds` - Seuils d'alerte
- `PUT /api/weather/thresholds` - Mise à jour seuils
- `GET /api/weather/alerts?limit=20` - Alertes
- `GET /api/weather/status` - Statut station

## Format des Données

### Lecture météo (JSON)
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

### Seuils d'alerte
```json
{
  "temperature": { "min": 0, "max": 35 },
  "humidity": { "min": 20, "max": 80 },
  "pressure": { "min": 980, "max": 1030 },
  "windSpeed": { "max": 60 }
}
```

## Dépannage

### Backend ne démarre pas
1. **Vérifier Java:** `java -version` (doit être 17+)
2. **Vérifier Maven:** `mvn --version`
3. **Port 8080:** Vérifier qu'il n'est pas utilisé
4. **Compilation:** `mvn clean compile`

### Frontend ne se connecte pas
1. **Backend actif:** Vérifier `http://localhost:8080/api/weather/status`
2. **CORS:** Déjà configuré pour localhost
3. **URL API:** Vérifier `API_BASE_URL` dans le hook

### ESP32 n'envoie pas
1. **WiFi:** Vérifier le moniteur série (115200 bauds)
2. **IP backend:** Ping depuis l'ESP32 vers l'ordinateur
3. **Capteurs:** Vérifier les connexions et la calibration

### Base de données vide
1. **Console H2:** `http://localhost:8080/h2-console`
2. **Tables:** Vérifier que les tables existent
3. **Données:** Envoyer des données avec `test-data.py`

## Monitoring

### Logs Backend
- Logs dans la console Maven
- Niveau DEBUG configuré

### Logs Frontend  
- Console navigateur (F12)
- Réseau: Vérifier les requêtes API

### Logs ESP32
- Moniteur série Arduino (115200 bauds)
- Messages d'erreur WiFi et API

## Améliorations Possibles

### Backend
- [ ] Base de données PostgreSQL/MySQL
- [ ] Authentication JWT
- [ ] WebSocket pour temps réel
- [ ] Export CSV/PDF
- [ ] Notifications push

### Frontend
- [ ] Graphiques avancés
- [ ] Mode plein écran
- [ ] Multi-stations
- [ ] Historique détaillé
- [ ] Mode offline

### ESP32
- [ ] Deep sleep
- [ ] OTA updates
- [ ] Configuration WiFi captive portal
- [ ] Stockage local SD card
- [ ] RTC pour timestamp précis

## Sécurité (Production)

### Backend
```properties
# Désactiver console H2
spring.h2.console.enabled=false

# HTTPS
server.ssl.enabled=true

# Restriction CORS
spring.mvc.cors.allowed-origins=https://votredomaine.com
```

### ESP32
- WPA2/WPA3 Enterprise
- Certificats SSL
- VPN si nécessaire

## Support

### Problèmes courants
1. **Port occupé:** Changer `server.port=8080`
2. **WiFi instable:** Ajouter retry automatique
3. **Capteurs faux:** Calibration nécessaire
4. **Mémoire ESP32:** Optimiser le code

### Ressources
- [Spring Boot Docs](https://spring.io/projects/spring-boot)
- [React Docs](https://react.dev/)
- [ESP32 Arduino Core](https://docs.espressif.com/projects/arduino-esp32/en/latest/)
- [PlatformIO Docs](https://docs.platformio.org/)

---

**Le système est maintenant prêt à être utilisé!** 🎉

Suivez les étapes dans l'ordre pour un démarrage réussi.
