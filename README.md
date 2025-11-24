# 🔍 Système d'Analyse Intelligente de Logs

## 📋 Table des Matières
- [Vue d'ensemble](#vue-densemble)
- [Architecture](#architecture)
- [Fonctionnalités](#fonctionnalités)
- [Prérequis](#prérequis)
- [Installation](#installation)
- [Configuration](#configuration)
- [Utilisation](#utilisation)
- [Tests](#tests)
- [Structure du Projet](#structure-du-projet)
- [API et Modèles](#api-et-modèles)

---

## 🎯 Vue d'ensemble

**LogAnalyzerJava** est un système complet d'analyse intelligente de journaux système développé en Java. Il collecte, enrichit, analyse et transforme les logs système en informations exploitables en temps réel.

### Objectifs
- ✅ Collecter tous les types de logs système (Application, Web, Database, Security, System)
- ✅ Enrichir automatiquement les logs avec métadonnées et contexte
- ✅ Détecter les anomalies et menaces de sécurité en temps réel
- ✅ Analyser les patterns récurrents et tendances
- ✅ Générer des statistiques et rapports exploitables
- 🚧 Interface desktop JavaFX pour visualisation (en cours)

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                    SOURCES DE LOGS                               │
│  • Fichiers logs applicatifs (C:/logs/*.log)                    │
│  • Logs serveurs web (IIS, Apache, Nginx)                       │
│  • Logs bases de données (MySQL, PostgreSQL, SQL Server)        │
│  • Logs système Windows                                         │
│  • Logs sécurité et audit                                       │
└────────────────────┬────────────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────────────┐
│                    FILEBEAT (Collecteur)                         │
│  • Lecture multi-sources                                         │
│  • Enrichissement initial (source, type)                         │
│  • Envoi vers Kafka topic: system-logs                          │
└────────────────────┬────────────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────────────┐
│                    KAFKA (Message Broker)                        │
│  Topic: system-logs → enriched-logs                             │
└────────────────────┬────────────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────────────┐
│              LOGSTASH (Parsing & Enrichissement)                 │
│  • Parsing multi-formats (JSON, Syslog, Windows Event, etc.)    │
│  • Extraction métadonnées (IP, user, timestamp, severity)       │
│  • Catégorisation automatique                                   │
│  • Normalisation des niveaux                                    │
│  • Output: Kafka topic enriched-logs                            │
└────────────────────┬────────────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────────────┐
│           APPLICATION JAVA (Analyse Intelligente)                │
│                                                                  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │ LogConsumer (Kafka)                                       │  │
│  │  • Consomme logs enrichis depuis Kafka                    │  │
│  │  • Parse JSON → LogEntry                                  │  │
│  └──────────────────┬───────────────────────────────────────┘  │
│                     │                                            │
│                     ▼                                            │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │ LogAnalyzer (Orchestrateur)                              │  │
│  │  ├─ AnomalyDetector                                       │  │
│  │  │   • Détection pics d'erreurs                          │  │
│  │  │   • Échecs répétés                                    │  │
│  │  │   • Attaques brute force                              │  │
│  │  │   • Dégradation performance                           │  │
│  │  │                                                        │  │
│  │  ├─ PatternAnalyzer                                       │  │
│  │  │   • Extraction patterns récurrents                    │  │
│  │  │   • Détection patterns périodiques                    │  │
│  │  │   • Calcul fréquences                                 │  │
│  │  │                                                        │  │
│  │  ├─ StatisticsEngine                                      │  │
│  │  │   • Agrégations par niveau/source/catégorie           │  │
│  │  │   • Top erreurs, users, IPs                           │  │
│  │  │   • Métriques de performance                          │  │
│  │  │                                                        │  │
│  │  └─ SecurityAnalyzer                                      │  │
│  │      • Détection menaces connues (SQL injection, XSS)    │  │
│  │      • Accès non autorisés                               │  │
│  │      • Reconnaissance/scan                                │  │
│  │      • Élévation privilèges                              │  │
│  │      • Fuites de données                                 │  │
│  └──────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
```

---

## ✨ Fonctionnalités

### 1. Collecte Multi-Sources
- **Logs applicatifs** : Fichiers `.log` personnalisés
- **Logs web** : Apache, Nginx, IIS (format combined/IIS)
- **Logs database** : MySQL, PostgreSQL, SQL Server
- **Logs système** : Windows Event Logs (exportés)
- **Logs sécurité** : Audit, authentification, accès

### 2. Enrichissement Intelligent
- Extraction automatique : `user_id`, `username`, `session_id`, `ip_address`
- Catégorisation : `security_threat`, `performance`, `authentication`, `access_control`, etc.
- Détection d'actions : `login`, `logout`, `failed`, `denied`
- Normalisation des niveaux : `debug`, `info`, `warn`, `error`, `fatal`
- Scoring de sévérité (0-5)

### 3. Analyse Intelligente

#### 🚨 Détection d'Anomalies
- **Pic d'erreurs** : Détecte >10 erreurs/minute
- **Échecs répétés** : Même erreur 3+ fois en 5 minutes
- **Attaque brute force** : 5+ tentatives login échouées
- **Activité inhabituelle** : Erreurs à heures inhabituelles (2h-5h)
- **Dégradation performance** : Temps de réponse >10s

#### 🔒 Analyse de Sécurité
- Détection menaces : SQL injection, XSS, CSRF, Path Traversal
- Accès non autorisés répétés
- Reconnaissance/scan de ports (>50 req/min)
- Tentatives élévation privilèges
- Fuites de données potentielles

#### 📊 Statistiques Temps Réel
- Compteurs par niveau (DEBUG, INFO, WARN, ERROR, FATAL)
- Compteurs par source (application, web_server, database, etc.)
- Top 10 erreurs
- Top utilisateurs actifs
- Top adresses IP
- Métriques performance (min/max/avg response time)
- Événements sécurité (failed logins, access denied)

#### 🔍 Analyse de Patterns
- Extraction patterns normalisés (remplace nombres, IPs, UUIDs)
- Détection patterns récurrents (≥3 occurrences)
- Calcul fréquences (occurrences/minute)
- Détection patterns périodiques

---

## 📦 Prérequis

### Logiciels Requis
- **Java** : JDK 25 (ou compatible 17+)
- **Maven** : 3.8+
- **Docker Desktop** : Pour Kafka, Zookeeper, Filebeat, Logstash
- **PowerShell** : Pour scripts de test (Windows)

### Dépendances Maven
```xml
- Kafka Clients 3.7.0
- Kafka Streams 3.7.0
- Elasticsearch REST Client 7.17.15
- JSON 20231013
- SLF4J + Logback
- JUnit 5.10.0
```

---

## 🚀 Installation

### 1. Cloner le projet
```bash
git clone <votre-repo>
cd LogAnalyzerJava
```

### 2. Compiler le projet
```bash
mvn clean install
```

### 3. Démarrer l'infrastructure Docker
```bash
cd docker
docker-compose up -d
```

Vérifier que tous les services sont démarrés :
```bash
docker ps
```

Vous devriez voir :
- `zookeeper`
- `kafka`
- `filebeat`
- `logstash`

---

## ⚙️ Configuration

### Filebeat (`docker/filebeat.yml`)
Configure les sources de logs à surveiller :
```yaml
filebeat.inputs:
  - type: log
    paths:
      - /app/logs/*.log          # Logs applicatifs
      - /app/logs/web/*.log      # Logs web
      - /app/logs/database/*.log # Logs DB
      - /app/logs/system/*.log   # Logs système
```

### Logstash (`docker/logstash/pipeline/logstash.conf`)
- **Input** : Kafka topic `system-logs`
- **Filters** : Parsing multi-formats, enrichissement
- **Output** : Kafka topic `enriched-logs` + stdout

---

## 🎮 Utilisation

### Créer une application Java de test

Créez `src/main/java/com/loganalyzer/Main.java` :

```java
package com.loganalyzer;

import com.loganalyzer.analysis.LogAnalyzer;
import com.loganalyzer.kafka.LogConsumer;
import com.loganalyzer.model.Anomaly;
import com.loganalyzer.model.LogEntry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        logger.info("Starting Log Analyzer System...");

        // Créer l'analyseur
        LogAnalyzer analyzer = new LogAnalyzer();

        // Ajouter des listeners pour les anomalies
        analyzer.addAnomalyListener(anomaly -> {
            System.out.println("🚨 ANOMALY DETECTED: " + anomaly);
        });

        // Créer le consumer Kafka
        LogConsumer consumer = new LogConsumer(
            "localhost:9093",           // Kafka bootstrap servers (voir docker-compose.yml / PLAINTEXT_HOST)
            "log-analyzer-group",       // Consumer group ID
            "enriched-logs",            // Topic à consommer
            logEntry -> {
                // Traiter chaque log
                analyzer.analyze(logEntry);

                // Afficher périodiquement les stats
                if (analyzer.getCurrentStatistics().getTotalLogs().get() % 100 == 0) {
                    System.out.println("\n" + analyzer.getSummary());
                }
            }
        );

        // Démarrer la consommation
        consumer.start();

        // Hook pour arrêt propre
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            logger.info("Shutting down...");
            consumer.stop();
            System.out.println("\n=== FINAL SUMMARY ===");
            System.out.println(analyzer.getSummary());
        }));

        logger.info("Log Analyzer is running. Press Ctrl+C to stop.");
    }
}
```

### Compiler et exécuter
```bash
mvn clean package
mvn exec:java -Dexec.mainClass="com.loganalyzer.Main"
```

---

## 🧪 Tests

### Test 1 : Vérifier l'infrastructure

#### 1.1 Vérifier Filebeat
```powershell
docker logs filebeat --tail 20
```
Cherchez : `Harvester started for paths`

#### 1.2 Vérifier Kafka
```powershell
docker exec kafka kafka-topics --list --bootstrap-server localhost:9092
```
Vous devriez voir : `system-logs` et `enriched-logs`

#### 1.3 Vérifier Logstash
```powershell
docker logs logstash --tail 50
```
Cherchez : `Pipeline started` et `Pipelines running`

---

### Test 2 : Générer des logs de test

#### Script PowerShell de test complet
Créez `test-logs.ps1` :

```powershell
# Test 1: Logs normaux
Write-Host "=== Test 1: Logs normaux ===" -ForegroundColor Green
Add-Content -Path 'C:\logs\test.log' -Value "[$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')] INFO: Application started user_id=1"
Add-Content -Path 'C:\logs\test.log' -Value "[$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')] INFO: User login successful user_id=42 username=john"
Start-Sleep -Seconds 2

# Test 2: Erreurs (devrait déclencher anomalie si répété)
Write-Host "=== Test 2: Erreurs ===" -ForegroundColor Yellow
for ($i = 1; $i -le 15; $i++) {
    Add-Content -Path 'C:\logs\test.log' -Value "[$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')] ERROR: Database connection failed user_id=$i"
    Start-Sleep -Milliseconds 100
}

# Test 3: Tentatives de login échouées (brute force)
Write-Host "=== Test 3: Brute Force Attack ===" -ForegroundColor Red
for ($i = 1; $i -le 7; $i++) {
    Add-Content -Path 'C:\logs\test.log' -Value "[$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')] WARN: Failed login attempt username=admin ip_address=192.168.1.100"
    Start-Sleep -Milliseconds 200
}

# Test 4: Menaces de sécurité
Write-Host "=== Test 4: Security Threats ===" -ForegroundColor Red
Add-Content -Path 'C:\logs\test.log' -Value "[$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')] ERROR: SQL injection attempt detected: SELECT * FROM users WHERE id='1' OR '1'='1'"
Add-Content -Path 'C:\logs\test.log' -Value "[$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')] ERROR: XSS attempt: <script>alert('xss')</script>"
Start-Sleep -Seconds 2

# Test 5: Performance
Write-Host "=== Test 5: Performance Issues ===" -ForegroundColor Yellow
Add-Content -Path 'C:\logs\web\access.log' -Value "192.168.1.50 - - [$(Get-Date -Format 'dd/MMM/yyyy:HH:mm:ss')] `"GET /api/slow HTTP/1.1`" 200 1024 time_taken=15000"
Start-Sleep -Seconds 1

# Test 6: Logs base de données
Write-Host "=== Test 6: Database Logs ===" -ForegroundColor Cyan
Add-Content -Path 'C:\logs\database\mysql.log' -Value "$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss') [ERROR] Query timeout: SELECT * FROM large_table"
Start-Sleep -Seconds 1

# Test 7: Accès non autorisé
Write-Host "=== Test 7: Unauthorized Access ===" -ForegroundColor Red
for ($i = 1; $i -le 5; $i++) {
    Add-Content -Path 'C:\logs\security\audit.log' -Value "[$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')] WARN: Unauthorized access attempt to /admin user_id=999 ip_address=10.0.0.50"
    Start-Sleep -Milliseconds 300
}

Write-Host "`n=== Tests terminés ! ===" -ForegroundColor Green
Write-Host "Vérifiez votre application Java pour voir les anomalies détectées." -ForegroundColor Cyan
```

#### Exécuter les tests
```powershell
# Créer les répertoires nécessaires
New-Item -ItemType Directory -Force -Path C:\logs\web
New-Item -ItemType Directory -Force -Path C:\logs\database
New-Item -ItemType Directory -Force -Path C:\logs\security

# Exécuter le script de test
.\test-logs.ps1
```

---

### Test 3 : Vérifier le traitement

#### 3.1 Vérifier que Kafka reçoit les logs
```powershell
docker exec kafka kafka-console-consumer --bootstrap-server localhost:9092 --topic enriched-logs --from-beginning --max-messages 5
```

#### 3.2 Vérifier les logs Logstash
```powershell
docker logs logstash --tail 100 | Select-String "msg"
```

#### 3.3 Vérifier votre application Java
Dans la console de votre application Java, vous devriez voir :
- ✅ Logs parsés et traités
- ✅ Anomalies détectées (🚨 ANOMALY DETECTED)
- ✅ Statistiques mises à jour tous les 100 logs
- ✅ Résumé final à l'arrêt

---

### Test 4 : Tester les détections d'anomalies

#### Résultats attendus après `test-logs.ps1` :

1. **Spike in Errors** ✅
   - 15 erreurs en <1 minute → Anomalie détectée
   - Type: `SPIKE_IN_ERRORS`
   - Severity: `HIGH`

2. **Brute Force Attack** ✅
   - 7 tentatives login échouées → Anomalie détectée
   - Type: `BRUTE_FORCE_ATTACK`
   - Severity: `CRITICAL`

3. **Security Threats** ✅
   - SQL injection détectée → Anomalie
   - XSS détecté → Anomalie
   - Type: `SECURITY_THREAT`
   - Severity: `CRITICAL`

4. **Performance Degradation** ✅
   - Response time 15000ms → Anomalie
   - Type: `PERFORMANCE_DEGRADATION`
   - Severity: `HIGH`

5. **Unauthorized Access** ✅
   - 5 tentatives accès non autorisé → Anomalie
   - Type: `UNAUTHORIZED_ACCESS`
   - Severity: `HIGH`

---

## 📁 Structure du Projet

```
LogAnalyzerJava/
├── docker/
│   ├── docker-compose.yml          # Infrastructure (Kafka, Filebeat, Logstash)
│   ├── filebeat.yml                # Config Filebeat multi-sources
│   └── logstash/
│       └── pipeline/
│           └── logstash.conf       # Pipeline enrichissement
│
├── src/main/java/com/loganalyzer/
│   ├── Main.java                   # Point d'entrée (à créer)
│   │
│   ├── model/                      # Modèles de données
│   │   ├── LogEntry.java           # Entrée de log enrichie
│   │   ├── LogLevel.java           # Enum niveaux (DEBUG, INFO, WARN, ERROR, FATAL)
│   │   ├── LogStatistics.java      # Statistiques agrégées
│   │   ├── Anomaly.java            # Anomalie détectée
│   │   └── LogPattern.java         # Pattern récurrent
│   │
│   ├── parser/                     # Parsing
│   │   └── LogParser.java          # Parse JSON → LogEntry
│   │
│   ├── enrichment/                 # Enrichissement
│   │   └── LogEnricher.java        # Enrichissement métadonnées
│   │
│   ├── kafka/                      # Kafka
│   │   ├── LogConsumer.java        # Consumer Kafka
│   │   └── LogProducer.java        # Producer (futur)
│   │
│   └── analysis/                   # Analyse intelligente
│       ├── LogAnalyzer.java        # Orchestrateur principal
│       ├── AnomalyDetector.java    # Détection anomalies
│       ├── PatternAnalyzer.java    # Analyse patterns
│       ├── StatisticsEngine.java   # Calcul statistiques
│       └── SecurityAnalyzer.java   # Analyse sécurité
│
├── pom.xml                         # Configuration Maven
└── README.md                       # Ce fichier
```

---

## 🔧 API et Modèles

### LogEntry
Représente une entrée de log enrichie.

**Champs principaux :**
- `timestamp` : Instant du log
- `level` : LogLevel (DEBUG, INFO, WARN, ERROR, FATAL)
- `severity` : int (0-5)
- `message` : Message nettoyé
- `logSource` : Source (application, web_server, database, system, security)
- `category` : Catégorie (security_threat, performance, authentication, etc.)
- `userId`, `username`, `sessionId`, `ipAddress` : Identifiants
- `tags` : Set<String> (failed_login, security_alert, etc.)

### LogAnalyzer
Orchestrateur principal.

**Méthodes :**
```java
void analyze(LogEntry entry)                    // Analyse un log
LogStatistics getCurrentStatistics()            // Stats actuelles
List<Anomaly> getDetectedAnomalies()           // Anomalies détectées
List<LogPattern> getDetectedPatterns()         // Patterns détectés
void addAnomalyListener(Consumer<Anomaly>)     // Écouter anomalies
String getSummary()                             // Résumé textuel
```

### AnomalyDetector
Détecte les anomalies.

**Types détectés :**
- `SPIKE_IN_ERRORS` : Pic d'erreurs
- `REPEATED_FAILURES` : Échecs répétés
- `BRUTE_FORCE_ATTACK` : Attaque brute force
- `UNUSUAL_ACTIVITY` : Activité inhabituelle
- `PERFORMANCE_DEGRADATION` : Dégradation performance

### SecurityAnalyzer
Analyse de sécurité.

**Détections :**
- Menaces connues (SQL injection, XSS, CSRF, etc.)
- Accès non autorisés
- Reconnaissance/scan
- Élévation privilèges
- Fuites de données

### StatisticsEngine
Calcul de statistiques.

**Métriques :**
- Compteurs par niveau/source/catégorie
- Top erreurs, users, IPs
- Performance (min/max/avg response time)
- Sécurité (failed logins, security events)

---

## 🐛 Dépannage

### Problème : Kafka ne démarre pas
```bash
docker-compose down
docker volume prune -f
docker-compose up -d
```

### Problème : Filebeat ne lit pas les logs
```bash
# Vérifier les permissions
docker exec filebeat ls -la /app/logs

# Vérifier la config
docker exec filebeat filebeat test config
```

### Problème : Logstash ne parse pas
```bash
# Voir les logs détaillés
docker logs logstash -f

# Vérifier la config
docker exec logstash logstash --config.test_and_exit -f /usr/share/logstash/pipeline/logstash.conf
```

### Problème : Application Java ne reçoit rien
```bash
# Vérifier que le topic existe
docker exec kafka kafka-topics --describe --topic enriched-logs --bootstrap-server localhost:9092

# Consommer manuellement
docker exec kafka kafka-console-consumer --bootstrap-server localhost:9092 --topic enriched-logs --from-beginning
```

---

## 📊 Prochaines Étapes

- [ ] Interface JavaFX pour visualisation temps réel
- [ ] Dashboard avec graphiques (charts)
- [ ] Export rapports (PDF, Excel)
- [ ] Intégration Elasticsearch pour recherche
- [ ] Machine Learning pour détection avancée
- [ ] Alertes email/Slack
- [ ] API REST pour intégration externe

---

## 📝 Licence

Ce projet est développé dans un cadre éducatif.

---

## 👥 Auteur

Développé pour le cours GI2 - Analyse Intelligente de Logs Système

---

## 🙏 Remerciements

- Apache Kafka
- Elastic (Filebeat, Logstash)
- Java Community

