#!/usr/bin/env python3
"""
Script de test pour envoyer des données météo au backend Spring Boot
Simule des lectures de capteurs pour tester l'API
"""

import requests
import json
import time
import random
from datetime import datetime, timedelta

# Configuration
BACKEND_URL = "http://localhost:8080"
SENSOR_ENDPOINT = f"{BACKEND_URL}/api/sensor/data"
BATCH_ENDPOINT = f"{BACKEND_URL}/api/sensor/batch"

def generate_weather_reading():
    """Génère une lecture météo réaliste"""
    return {
        "timestamp": datetime.now().isoformat(),
        "temperature": round(20 + random.uniform(-5, 15), 1),
        "humidity": round(40 + random.uniform(-20, 40), 1),
        "pressure": round(1000 + random.uniform(-20, 30), 1),
        "windSpeed": round(random.uniform(0, 50), 1),
        "windDirection": round(random.uniform(0, 360), 1)
    }

def send_single_reading():
    """Envoie une seule lecture au backend"""
    reading = generate_weather_reading()
    
    try:
        response = requests.post(SENSOR_ENDPOINT, json=reading)
        
        if response.status_code == 200:
            result = response.json()
            print(f"✅ Lecture envoyée avec succès (ID: {result.get('id')})")
            print(f"   Température: {reading['temperature']}°C")
            print(f"   Humidité: {reading['humidity']}%")
            return True
        else:
            print(f"❌ Erreur: {response.status_code} - {response.text}")
            return False
            
    except requests.exceptions.RequestException as e:
        print(f"❌ Erreur de connexion: {e}")
        return False

def send_batch_readings(count=5):
    """Envoie plusieurs lectures en lot"""
    readings = []
    base_time = datetime.now()
    
    for i in range(count):
        reading = generate_weather_reading()
        reading["timestamp"] = (base_time - timedelta(minutes=i*5)).isoformat()
        readings.append(reading)
    
    batch_data = {"data": readings}
    
    try:
        response = requests.post(BATCH_ENDPOINT, json=batch_data)
        
        if response.status_code == 200:
            result = response.json()
            print(f"✅ Lot de {count} lectures envoyé avec succès")
            print(f"   Succès: {result.get('successCount')}")
            print(f"   Erreurs: {result.get('errorCount')}")
            return True
        else:
            print(f"❌ Erreur batch: {response.status_code} - {response.text}")
            return False
            
    except requests.exceptions.RequestException as e:
        print(f"❌ Erreur de connexion batch: {e}")
        return False

def check_backend_status():
    """Vérifie le statut du backend"""
    try:
        response = requests.get(f"{BACKEND_URL}/api/weather/status")
        
        if response.status_code == 200:
            result = response.json()
            print(f"🟢 Backend connecté: {result.get('data', {}).get('isConnected', False)}")
            return True
        else:
            print(f"🔴 Backend inaccessible: {response.status_code}")
            return False
            
    except requests.exceptions.RequestException as e:
        print(f"🔴 Erreur de connexion au backend: {e}")
        return False

def get_current_data():
    """Récupère les données actuelles du backend"""
    try:
        response = requests.get(f"{BACKEND_URL}/api/weather/current")
        
        if response.status_code == 200:
            result = response.json()
            if result.get('data'):
                data = result['data']
                print(f"📊 Données actuelles:")
                print(f"   Température: {data['temperature']}°C")
                print(f"   Humidité: {data['humidity']}%")
                print(f"   Pression: {data['pressure']} hPa")
                print(f"   Vent: {data['windSpeed']} km/h @ {data['windDirection']}°")
                print(f"   Timestamp: {data['timestamp']}")
            else:
                print("📊 Aucune donnée disponible")
        else:
            print(f"❌ Erreur récupération données: {response.status_code}")
            
    except requests.exceptions.RequestException as e:
        print(f"❌ Erreur de connexion: {e}")

def main():
    """Fonction principale de test"""
    print("🚀 Test du backend météo")
    print("=" * 50)
    
    # Vérifier le statut du backend
    print("\n1. Vérification du statut du backend...")
    if not check_backend_status():
        print("❌ Le backend n'est pas accessible. Assurez-vous qu'il tourne sur http://localhost:8080")
        return
    
    # Envoyer une lecture test
    print("\n2. Envoi d'une lecture test...")
    send_single_reading()
    
    # Envoyer un lot de lectures
    print("\n3. Envoi d'un lot de lectures...")
    send_batch_readings(5)
    
    # Récupérer les données actuelles
    print("\n4. Récupération des données actuelles...")
    get_current_data()
    
    # Simulation continue (optionnel)
    print("\n5. Simulation continue (appuyez Ctrl+C pour arrêter)...")
    try:
        while True:
            time.sleep(10)  # Attendre 10 secondes
            send_single_reading()
            get_current_data()
            print("-" * 30)
    except KeyboardInterrupt:
        print("\n👋 Arrêt de la simulation")

if __name__ == "__main__":
    main()
