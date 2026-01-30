#include <WiFi.h>
#include <HTTPClient.h>
#include <ArduinoJson.h>
#include <DHT.h>
#include <Adafruit_BMP280.h>

// Configuration WiFi
const char* ssid = "VOTRE_SSID_WIFI";
const char* password = "VOTRE_MOT_DE_PASSE";

// Configuration backend
const char* backend_url = "http://192.168.1.100:8080"; // IP de votre ordinateur
const char* sensor_endpoint = "/api/sensor/data";

// Configuration capteurs
#define DHT_PIN 4
#define DHT_TYPE DHT22
#define BMP_SDA 21
#define BMP_SCL 22
#define ANEMOMETER_PIN 34
#define WIND_VANE_PIN 35

// Objets capteurs
DHT dht(DHT_PIN, DHT_TYPE);
Adafruit_BMP280 bmp;
TwoWire bmpWire = TwoWire(0);

// Variables globales
unsigned long lastSendTime = 0;
const unsigned long sendInterval = 30000; // Envoyer toutes les 30 secondes

void setup() {
  Serial.begin(115200);
  
  // Initialiser les capteurs
  initializeSensors();
  
  // Connexion WiFi
  connectToWiFi();
  
  Serial.println("Station météo ESP32 initialisée");
}

void loop() {
  unsigned long currentTime = millis();
  
  // Envoyer les données à intervalle régulier
  if (currentTime - lastSendTime >= sendInterval) {
    sendWeatherData();
    lastSendTime = currentTime;
  }
  
  // Vérifier la connexion WiFi
  if (WiFi.status() != WL_CONNECTED) {
    connectToWiFi();
  }
  
  delay(1000);
}

void initializeSensors() {
  // Initialiser DHT22
  dht.begin();
  Serial.println("Capteur DHT22 initialisé");
  
  // Initialiser BMP280
  bmpWire.begin(BMP_SDA, BMP_SCL);
  if (!bmp.begin(0x76, &bmpWire)) {
    Serial.println("Erreur: Capteur BMP280 non trouvé!");
    while (1);
  }
  Serial.println("Capteur BMP280 initialisé");
  
  // Configurer les entrées analogiques
  pinMode(ANEMOMETER_PIN, INPUT);
  pinMode(WIND_VANE_PIN, INPUT);
  Serial.println("Entrées analogiques configurées");
}

void connectToWiFi() {
  Serial.println("Connexion au WiFi...");
  WiFi.begin(ssid, password);
  
  int attempts = 0;
  while (WiFi.status() != WL_CONNECTED && attempts < 30) {
    delay(1000);
    Serial.print(".");
    attempts++;
  }
  
  if (WiFi.status() == WL_CONNECTED) {
    Serial.println("\nWiFi connecté!");
    Serial.print("IP: ");
    Serial.println(WiFi.localIP());
  } else {
    Serial.println("\nErreur de connexion WiFi");
  }
}

void sendWeatherData() {
  // Lire les capteurs
  float temperature = readTemperature();
  float humidity = readHumidity();
  float pressure = readPressure();
  float windSpeed = readWindSpeed();
  float windDirection = readWindDirection();
  
  // Créer le document JSON
  StaticJsonDocument<200> doc;
  
  // Ajouter timestamp (optionnel, le backend peut l'ajouter)
  doc["timestamp"] = getISO8601Time();
  doc["temperature"] = temperature;
  doc["humidity"] = humidity;
  doc["pressure"] = pressure;
  doc["windSpeed"] = windSpeed;
  doc["windDirection"] = windDirection;
  
  // Sérialiser en JSON
  String jsonString;
  serializeJson(doc, jsonString);
  
  // Envoyer au backend
  HTTPClient http;
  String url = String(backend_url) + sensor_endpoint;
  
  http.begin(url);
  http.addHeader("Content-Type", "application/json");
  
  Serial.print("Envoi des données: ");
  Serial.println(jsonString);
  
  int httpResponseCode = http.POST(jsonString);
  
  if (httpResponseCode > 0) {
    Serial.print("Réponse du serveur: ");
    Serial.println(httpResponseCode);
    
    String response = http.getString();
    Serial.print("Réponse: ");
    Serial.println(response);
  } else {
    Serial.print("Erreur d'envoi: ");
    Serial.println(httpResponseCode);
  }
  
  http.end();
}

float readTemperature() {
  // Priorité au BMP280 pour la température (plus précis)
  float temp = bmp.readTemperature();
  if (isnan(temp)) {
    temp = dht.readTemperature();
  }
  return temp;
}

float readHumidity() {
  return dht.readHumidity();
}

float readPressure() {
  return bmp.readPressure() / 100.0F; // Convertir en hPa
}

float readWindSpeed() {
  // Lecture simple de l'anémomètre (à adapter selon votre capteur)
  int rawValue = analogRead(ANEMOMETER_PIN);
  // Conversion simple (à calibrer selon votre capteur)
  float voltage = rawValue * (3.3 / 4095.0);
  float windSpeed = voltage * 20.0; // Exemple: 0-3.3V = 0-66 km/h
  return windSpeed;
}

float readWindDirection() {
  // Lecture simple de la girouette (à adapter selon votre capteur)
  int rawValue = analogRead(WIND_VANE_PIN);
  // Conversion simple (à calibrer selon votre capteur)
  float voltage = rawValue * (3.3 / 4095.0);
  float direction = voltage * (360.0 / 3.3); // 0-3.3V = 0-360°
  return direction;
}

String getISO8601Time() {
  // Obtenir le temps actuel (nécessite NTP ou RTC pour une précision absolue)
  // Pour l'instant, utilise un timestamp relatif
  unsigned long epoch = millis() / 1000;
  return String(epoch);
}

// Fonction pour envoyer des données en lot (optionnel)
void sendBatchData() {
  StaticJsonDocument<500> doc;
  JsonArray data = doc.createNestedArray("data");
  
  // Ajouter plusieurs lectures (exemple avec 3 lectures)
  for (int i = 0; i < 3; i++) {
    JsonObject reading = data.createNestedObject();
    reading["timestamp"] = getISO8601Time();
    reading["temperature"] = readTemperature() + (i * 0.1);
    reading["humidity"] = readHumidity();
    reading["pressure"] = readPressure();
    reading["windSpeed"] = readWindSpeed();
    reading["windDirection"] = readWindDirection();
    delay(1000); // Attendre 1 seconde entre chaque lecture
  }
  
  String jsonString;
  serializeJson(doc, jsonString);
  
  HTTPClient http;
  String url = String(backend_url) + "/api/sensor/batch";
  
  http.begin(url);
  http.addHeader("Content-Type", "application/json");
  
  int httpResponseCode = http.POST(jsonString);
  
  if (httpResponseCode > 0) {
    Serial.print("Lot envoyé avec succès: ");
    Serial.println(httpResponseCode);
  } else {
    Serial.print("Erreur d'envoi du lot: ");
    Serial.println(httpResponseCode);
  }
  
  http.end();
}
