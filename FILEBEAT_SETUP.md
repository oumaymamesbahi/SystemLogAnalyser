# Guide Complet : Configuration Filebeat et Kafka

## 📋 Vue d'ensemble

Ce guide explique comment configurer et utiliser Filebeat pour collecter les logs en temps réel et les envoyer vers Kafka.

---

## 🔧 Configuration Initiale

### 1. Démarrer les services

```bash
cd C:\Users\DELL\OneDrive\Documents\LogAnalyzerJava
docker-compose -f .\docker\docker-compose.yml up -d
```

**Sortie attendue :**
```
✔ Container zookeeper   Started   1.0s
✔ Container kafka       Started   1.2s
✔ Container filebeat    Started   1.5s
```

---

## 📁 Chemin d'écoute des logs

**Chemin complet où Filebeat écoute les logs :**
```
/app/logs/*.log
```

**Explication :**
- `/app/logs/` : Répertoire de logs dans le conteneur Docker
- `*.log` : Tous les fichiers avec l'extension `.log`

**Exemple de fichier de log :**
- `/app/logs/app.log`
- `/app/logs/application.log`
- `/app/logs/error.log`

---

## ✅ Vérifier que Filebeat a démarré correctement

### Commande pour vérifier les logs de Filebeat :

```bash
docker logs filebeat
```

### Ce que vous devez voir en cas de succès :

```json
{
  "message": "Harvester started for paths: [/app/logs/*.log]",
  "service.name": "filebeat"
}
```

Cherchez ces messages importants :

| Message | Signification |
|---------|---------------|
| `Harvester started for paths: [/app/logs/*.log]` | ✅ Filebeat surveille le répertoire |
| `Connection to kafka(kafka:9092) established` | ✅ Connexion à Kafka réussie |
| `filebeat start running` | ✅ Filebeat est prêt |

### Exemple de commande pour filtrer les logs pertinents :

```bash
docker logs filebeat | findstr "Harvester\|Connection\|filebeat start"
```

---

## 📝 Ajouter des logs manuellement pour tester

### 1. Créer le répertoire de logs (s'il n'existe pas)

Depuis le conteneur Docker :
```bash
docker exec filebeat mkdir -p /app/logs
```

### 2. Ajouter une ligne de log manuellement

**Important:** Le volume `/app/logs` est en lecture seule depuis l'hôte. Vous devez utiliser un conteneur ou directement depuis l'hôte avec Docker.

Depuis votre machine hôte Windows (PowerShell):

```powershell
# Créer le répertoire de logs sur votre machine
mkdir -Path "C:\app\logs" -Force

# Ajouter une ligne de log
Add-Content -Path "C:\app\logs\app.log" -Value "[INFO] $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss') - Test log entry"
```

Ou directement avec Docker :

```bash
docker run --rm -v docker_shared-logs:/logs alpine sh -c "echo '[INFO] $(date) - Test log entry' >> /logs/app.log"
```

### 3. Vérifier que le log a été créé

```bash
docker run --rm -v docker_shared-logs:/logs alpine cat /logs/app.log
```

**Sortie attendue :**
```
[INFO] 2025-11-13 12:30:45 - Test log entry
```

### 4. Utiliser le script PowerShell (recommandé)

```powershell
.\test-filebeat-kafka.ps1 add-log
```

Cette méthode est plus simple et gère automatiquement le format des logs.

---

## 🔍 Vérifier que Kafka reçoit les logs

### Méthode 1 : Lire les logs de Filebeat pour vérifier l'envoi

```bash
docker logs filebeat --tail 50 | findstr "published\|Connection to kafka"
```

**Ce que vous devez voir :**
```json
{
  "message": "published 10",
  "output": {
    "events": {
      "published": 10,
      "total": 10
    }
  }
}
```

Cela signifie que **10 événements** ont été publiés vers Kafka.

### Méthode 2 : Utiliser kafka-console-consumer pour lire les messages

```bash
docker run --rm --network docker_default confluentinc/cp-kafka:7.5.0 /bin/bash -c '/opt/confluent/bin/kafka-console-consumer --bootstrap-server kafka:9092 --topic app-logs --from-beginning --max-messages 5 --timeout-ms 5000'
```

**Sortie attendue (exemple) :**
```json
{"@timestamp":"2025-11-13T12:30:45.123Z","message":"[INFO] 2025-11-13 12:30:45 - Test log entry","source":"/app/logs/app.log"}
{"@timestamp":"2025-11-13T12:31:10.456Z","message":"[WARN] 2025-11-13 12:31:10 - Memory usage is high","source":"/app/logs/app.log"}
```

### Méthode 3 : Utiliser le script PowerShell (recommandé)

```powershell
.\test-filebeat-kafka.ps1 view-kafka
```

---

## 🧪 Scénario de test complet

### Étape 1 : Démarrer les services

```powershell
.\test-filebeat-kafka.ps1 start
```

### Étape 2 : Vérifier le status

```powershell
.\test-filebeat-kafka.ps1 status
```

**Vous devez voir :**
```
✅ Filebeat surveille les logs
✅ Filebeat connecté à Kafka
```

### Étape 3 : Ajouter un log de test

```powershell
.\test-filebeat-kafka.ps1 add-log
```

### Étape 4 : Vérifier que Filebeat l'a collecté

```powershell
.\test-filebeat-kafka.ps1 view-filebeat
```

### Étape 5 : Lire le message depuis Kafka

```powershell
.\test-filebeat-kafka.ps1 view-kafka
```

### Ou exécuter le test complet en une commande

```powershell
.\test-filebeat-kafka.ps1 test
```

---

## 📊 Architecture et Flux

```
┌─────────────┐
│  Log File   │  (/app/logs/app.log)
│  /app/logs/ │
└──────┬──────┘
       │
       │ (Filebeat écoute)
       ▼
┌──────────────────┐
│  Filebeat        │  (Détecte les changements en temps réel)
│  container_id    │
└──────┬───────────┘
       │ (Envoie les logs)
       ▼
┌──────────────────┐
│  Kafka Broker    │  (topic: app-logs)
│  localhost:9092  │
└──────────────────┘
```

---

## 🐛 Dépannage

### Problème : Filebeat ne détecte pas les logs

**Solution :**
```bash
# Vérifier que le répertoire existe
docker exec filebeat ls -la /app/logs/

# Vérifier les permissions
docker exec filebeat stat /app/logs/
```

### Problème : Kafka ne reçoit pas les messages

**Solution :**
```bash
# Vérifier la connexion entre Filebeat et Kafka
docker logs filebeat | findstr "Connection to kafka"

# Vérifier que Kafka est en marche
docker exec kafka /bin/bash -c '/opt/confluent/bin/kafka-broker-api-versions --bootstrap-server localhost:9092'
```

### Problème : Le topic app-logs n'existe pas

**Filebeat crée le topic automatiquement** lors du premier envoi de message.

Si vous voulez le créer manuellement :
```bash
docker exec kafka /bin/bash -c '/opt/confluent/bin/kafka-topics --create --topic app-logs --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1'
```

---

## 🛑 Arrêter les services

```bash
cd C:\Users\DELL\OneDrive\Documents\LogAnalyzerJava
docker-compose -f .\docker\docker-compose.yml down
```

---

## 📝 Fichiers de configuration

### `filebeat.yml`
- **Localisation :** `./docker/filebeat.yml`
- **Chemin écouté :** `/app/logs/*.log`
- **Output :** Kafka sur `kafka:9092`
- **Topic :** `app-logs`

### `docker-compose.yml`
- **Services :** Zookeeper, Kafka, Filebeat
- **Volume partagé :** `shared-logs` (/app/logs)
- **Network :** docker_default

---

## 📌 Résumé des commandes essentielles

| Commande | Fonction |
|----------|----------|
| `docker-compose -f .\docker\docker-compose.yml up -d` | Démarrer tous les services |
| `docker logs filebeat` | Voir tous les logs de Filebeat |
| `docker exec filebeat sh -c "echo 'test' >> /app/logs/app.log"` | Ajouter un log |
| `docker ps --filter "name=kafka\|filebeat"` | Vérifier les conteneurs actifs |
| `docker exec kafka /bin/bash -c '/opt/confluent/bin/kafka-console-consumer --bootstrap-server localhost:9092 --topic app-logs --from-beginning'` | Lire les messages Kafka |
| `docker-compose -f .\docker\docker-compose.yml down` | Arrêter tous les services |

---

**Date de création :** 13 Novembre 2025  
**Version :** 1.0
