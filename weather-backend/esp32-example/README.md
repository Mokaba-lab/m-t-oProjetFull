# Code ESP32 pour Station Météo

Ce dossier contient le code Arduino pour votre ESP32 qui enverra les données météorologiques au backend Spring Boot.

## Matériel requis

### Capteurs
- **DHT22** (AM2302) - Température et humidité
- **BMP280** - Température et pression atmosphérique  
- **Anémomètre** - Vitesse du vent (entrée analogique)
- **Girouette** - Direction du vent (entrée analogique)

### Connexions ESP32
```
DHT22:
- VCC -> 3.3V
- GND -> GND  
- DATA -> GPIO 4

BMP280 (I2C):
- VCC -> 3.3V
- GND -> GND
- SDA -> GPIO 21
- SCL -> GPIO 22

Anémomètre:
- Signal -> GPIO 34 (ADC1_CH6)

Girouette:
- Signal -> GPIO 35 (ADC1_CH7)
```

## Configuration

### 1. Modifier les paramètres WiFi
```cpp
const char* ssid = "VOTRE_SSID_WIFI";
const char* password = "VOTRE_MOT_DE_PASSE";
```

### 2. Modifier l'IP du backend
```cpp
const char* backend_url = "http://192.168.1.100:8080";
```
Remplacez `192.168.1.100` par l'IP de votre ordinateur où tourne le backend.

## Bibliothèques requises

Installez ces bibliothèques via l'Arduino IDE ou PlatformIO:

### Arduino IDE
1. **WiFi** (incluse avec ESP32)
2. **HTTPClient** (incluse avec ESP32)
3. **ArduinoJson** par Benoit Blanchon
4. **DHT sensor library** par Adafruit
5. **Adafruit BMP280 Library**
6. **Adafruit Unified Sensor**

### PlatformIO (platformio.ini)
```ini
[env:esp32dev]
platform = espressif32
board = esp32dev
framework = arduino
lib_deps = 
    adafruit/DHT sensor library@^1.4.4
    adafruit/Adafruit BMP280 Library@^2.7.0
    adafruit/Adafruit Unified Sensor@^1.1.9
    bblanchon/ArduinoJson@^6.21.3
```

## Installation

### Avec Arduino IDE
1. Ouvrir le fichier `esp32_weather_station.ino`
2. Sélectionner la board "ESP32 Dev Module"
3. Configurer les paramètres WiFi et IP
4. Uploader le code

### Avec PlatformIO
1. Créer un nouveau projet PlatformIO
2. Copier le code dans `src/main.cpp`
3. Ajouter les dépendances dans `platformio.ini`
4. Compiler et uploader

## Fonctionnement

### Envoi des données
- L'ESP32 envoie les données toutes les 30 secondes
- Format JSON envoyé au backend:
```json
{
  "timestamp": "1640789400",
  "temperature": 22.5,
  "humidity": 65.2,
  "pressure": 1013.25,
  "windSpeed": 15.3,
  "windDirection": 180.0
}
```

### Endpoints utilisés
- `POST /api/sensor/data` - Envoi d'une lecture
- `POST /api/sensor/batch` - Envoi multiple (optionnel)

### Calibration des capteurs

#### Anémomètre
La fonction `readWindSpeed()` utilise une conversion simple. Calibrez-la selon votre capteur:
```cpp
float voltage = rawValue * (3.3 / 4095.0);
float windSpeed = voltage * FACTEUR_CALIBRAGE; // À ajuster
```

#### Girouette  
Même principe pour la direction du vent:
```cpp
float voltage = rawValue * (3.3 / 4095.0);
float direction = voltage * (360.0 / 3.3); // À ajuster
```

## Débogage

### Monitor série
Ouvrez le moniteur série (115200 bauds) pour voir:
- L'état de connexion WiFi
- Les données envoyées
- Les réponses du serveur

### Problèmes courants
1. **WiFi ne se connecte pas**: Vérifiez SSID et mot de passe
2. **Backend inaccessible**: Vérifiez l'IP et que le backend tourne
3. **Capteurs non détectés**: Vérifiez les connexions et l'adressage I2C

## Tests

### Test avec curl
Vous pouvez tester le backend avec curl:
```bash
# Envoyer une lecture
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

## Améliorations possibles

1. **Gestion d'erreurs** - Retry automatique en cas d'échec
2. **Mode économie** - Deep sleep entre les envois
3. **RTC/NTP** - Timestamp précis avec synchronisation NTP
4. **OTA** - Mises à jour Over-The-Air
5. **Configuration WiFi** - Portail captif pour configuration
6. **Stockage local** - Sauvegarder les données si réseau indisponible
