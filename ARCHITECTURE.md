# 🏗️ Architecture du Système

## Vue d'ensemble

Le système d'analyse intelligente de logs est composé de plusieurs couches qui travaillent ensemble pour collecter, enrichir, analyser et transformer les logs en informations exploitables.

## Diagramme de flux

```
┌─────────────────────────────────────────────────────────────────┐
│                        SOURCES DE LOGS                           │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐           │
│  │   App    │ │   Web    │ │    DB    │ │  System  │           │
│  │  Logs    │ │  Logs    │ │  Logs    │ │  Logs    │           │
│  └────┬─────┘ └────┬─────┘ └────┬─────┘ └────┬─────┘           │
└───────┼────────────┼────────────┼────────────┼─────────────────┘
        │            │            │            │
        └────────────┴────────────┴────────────┘
                     │
                     ▼
        ┌────────────────────────┐
        │      FILEBEAT          │
        │  • Collecte            │
        │  • Enrichissement      │
        │    initial             │
        └────────┬───────────────┘
                 │
                 ▼
        ┌────────────────────────┐
        │    KAFKA (Broker)      │
        │  Topic: system-logs    │
        └────────┬───────────────┘
                 │
                 ▼
        ┌────────────────────────┐
        │      LOGSTASH          │
        │  • Parsing             │
        │  • Enrichissement      │
        │  • Normalisation       │
        └────────┬───────────────┘
                 │
                 ▼
        ┌────────────────────────┐
        │    KAFKA (Broker)      │
        │  Topic: enriched-logs  │
        └────────┬───────────────┘
                 │
                 ▼
┌────────────────────────────────────────────────────────────────┐
│              APPLICATION JAVA (Analyse)                         │
│                                                                 │
│  ┌──────────────────────────────────────────────────────────┐ │
│  │                    LogConsumer                            │ │
│  │  • Consomme depuis Kafka                                 │ │
│  │  • Parse JSON → LogEntry                                 │ │
│  └────────────────────┬─────────────────────────────────────┘ │
│                       │                                         │
│                       ▼                                         │
│  ┌──────────────────────────────────────────────────────────┐ │
│  │                   LogEnricher                             │ │
│  │  • Enrichissement supplémentaire                         │ │
│  │  • Détection patterns critiques                          │ │
│  └────────────────────┬─────────────────────────────────────┘ │
│                       │                                         │
│                       ▼                                         │
│  ┌──────────────────────────────────────────────────────────┐ │
│  │                   LogAnalyzer                             │ │
│  │                                                           │ │
│  │  ┌─────────────────────────────────────────────────┐    │ │
│  │  │         AnomalyDetector                          │    │ │
│  │  │  • Pic d'erreurs                                 │    │ │
│  │  │  • Échecs répétés                                │    │ │
│  │  │  • Brute force                                   │    │ │
│  │  │  • Activité inhabituelle                         │    │ │
│  │  │  • Dégradation performance                       │    │ │
│  │  └─────────────────────────────────────────────────┘    │ │
│  │                                                           │ │
│  │  ┌─────────────────────────────────────────────────┐    │ │
│  │  │         PatternAnalyzer                          │    │ │
│  │  │  • Extraction patterns                           │    │ │
│  │  │  • Normalisation                                 │    │ │
│  │  │  • Calcul fréquences                             │    │ │
│  │  │  • Détection récurrence                          │    │ │
│  │  └─────────────────────────────────────────────────┘    │ │
│  │                                                           │ │
│  │  ┌─────────────────────────────────────────────────┐    │ │
│  │  │         StatisticsEngine                         │    │ │
│  │  │  • Agrégations                                   │    │ │
│  │  │  • Top N (erreurs, users, IPs)                   │    │ │
│  │  │  • Métriques performance                         │    │ │
│  │  │  • Compteurs sécurité                            │    │ │
│  │  └─────────────────────────────────────────────────┘    │ │
│  │                                                           │ │
│  │  ┌─────────────────────────────────────────────────┐    │ │
│  │  │         SecurityAnalyzer                         │    │ │
│  │  │  • Menaces connues                               │    │ │
│  │  │  • Accès non autorisés                           │    │ │
│  │  │  • Reconnaissance                                │    │ │
│  │  │  • Élévation privilèges                          │    │ │
│  │  │  • Fuites de données                             │    │ │
│  │  └─────────────────────────────────────────────────┘    │ │
│  └──────────────────────────────────────────────────────────┘ │
│                                                                 │
│  ┌──────────────────────────────────────────────────────────┐ │
│  │                    Outputs                                │ │
│  │  • Console (temps réel)                                  │ │
│  │  • Listeners (anomalies, stats)                          │ │
│  │  • Future: JavaFX UI                                     │ │
│  └──────────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────────┘
```

## Composants détaillés

### 1. Couche Collecte (Filebeat)

**Responsabilités :**
- Surveiller les répertoires de logs
- Lire les nouveaux logs en temps réel
- Ajouter métadonnées initiales (source, type)
- Envoyer vers Kafka

**Configuration :** `docker/filebeat.yml`

**Sources supportées :**
- Logs applicatifs (`/app/logs/*.log`)
- Logs web (`/app/logs/web/*.log`)
- Logs database (`/app/logs/database/*.log`)
- Logs système (`/app/logs/system/*.log`)
- Logs sécurité (`/app/logs/security/*.log`)

### 2. Couche Message Broker (Kafka)

**Responsabilités :**
- Buffer entre producteurs et consommateurs
- Garantir la livraison des messages
- Permettre le replay des logs

**Topics :**
- `system-logs` : Logs bruts de Filebeat
- `enriched-logs` : Logs enrichis par Logstash

**Configuration :** `docker/docker-compose.yml`

### 3. Couche Enrichissement (Logstash)

**Responsabilités :**
- Parser différents formats de logs
- Extraire métadonnées (user_id, IP, timestamp, etc.)
- Normaliser les niveaux de log
- Catégoriser automatiquement
- Détecter actions et entités

**Pipeline :** `docker/logstash/pipeline/logstash.conf`

**Formats supportés :**
- Logs applicatifs custom
- Apache/Nginx combined format
- IIS format
- MySQL/PostgreSQL logs
- Windows Event Logs (exportés)
- Syslog

**Enrichissements :**
- Extraction : `user_id`, `username`, `session_id`, `ip_address`
- Catégories : `security_threat`, `performance`, `authentication`, etc.
- Actions : `login`, `logout`, `failed`, `denied`
- Sévérité numérique (0-5)

### 4. Couche Application Java

#### 4.1 LogConsumer
**Package :** `com.loganalyzer.kafka`

**Responsabilités :**
- Consommer logs depuis Kafka topic `enriched-logs`
- Parser JSON → `LogEntry`
- Gérer offset Kafka
- Thread-safe

#### 4.2 LogParser
**Package :** `com.loganalyzer.parser`

**Responsabilités :**
- Parser JSON Logstash
- Mapper vers modèle `LogEntry`
- Gérer erreurs de parsing

#### 4.3 LogEnricher
**Package :** `com.loganalyzer.enrichment`

**Responsabilités :**
- Enrichissement supplémentaire côté Java
- Détection patterns critiques
- Ajout tags et métadonnées

#### 4.4 LogAnalyzer (Orchestrateur)
**Package :** `com.loganalyzer.analysis`

**Responsabilités :**
- Coordonner tous les analyseurs
- Gérer listeners
- Fournir API unifiée

#### 4.5 AnomalyDetector
**Package :** `com.loganalyzer.analysis`

**Anomalies détectées :**
- `SPIKE_IN_ERRORS` : >10 erreurs/minute
- `REPEATED_FAILURES` : Même erreur 3+ fois en 5 min
- `BRUTE_FORCE_ATTACK` : 5+ tentatives login échouées
- `UNUSUAL_ACTIVITY` : Activité à heures inhabituelles
- `PERFORMANCE_DEGRADATION` : Temps réponse >10s

**Algorithmes :**
- Compteurs temporels (sliding window)
- Seuils configurables
- Scoring d'anomalies (0-100)

#### 4.6 PatternAnalyzer
**Package :** `com.loganalyzer.analysis`

**Fonctionnalités :**
- Normalisation messages (remplace nombres, IPs, UUIDs)
- Détection patterns récurrents (≥3 occurrences)
- Calcul fréquences (occurrences/minute)
- Détection patterns périodiques (variance faible)

#### 4.7 StatisticsEngine
**Package :** `com.loganalyzer.analysis`

**Métriques calculées :**
- Compteurs par niveau (DEBUG, INFO, WARN, ERROR, FATAL)
- Compteurs par source (application, web, db, system, security)
- Compteurs par catégorie
- Top erreurs (message → count)
- Top utilisateurs actifs
- Top adresses IP
- Performance (min/max/avg response time)
- Sécurité (failed logins, security events, access denied)

#### 4.8 SecurityAnalyzer
**Package :** `com.loganalyzer.analysis`

**Détections :**
- Menaces connues : SQL injection, XSS, CSRF, Path Traversal, etc.
- Accès non autorisés répétés (3+ en 10 min)
- Reconnaissance/scan (>50 req/min depuis même IP)
- Tentatives élévation privilèges
- Fuites de données potentielles

## Modèles de données

### LogEntry
Représente un log enrichi complet.

**Champs principaux :**
```java
- timestamp: Instant
- level: LogLevel (enum)
- severity: int (0-5)
- message: String
- rawMessage: String
- logSource: String
- logType: String
- category: String
- userId, username, sessionId, ipAddress
- tags: Set<String>
- additionalFields: Map<String, Object>
```

### Anomaly
Représente une anomalie détectée.

**Champs :**
```java
- type: AnomalyType (enum)
- severity: AnomalySeverity (enum)
- score: double (0-100)
- description: String
- relatedLogs: List<LogEntry>
- affectedUser, affectedIp, affectedResource
```

### LogStatistics
Statistiques agrégées.

**Champs :**
```java
- countByLevel: Map<LogLevel, AtomicLong>
- countBySource: Map<String, AtomicLong>
- countByCategory: Map<String, AtomicLong>
- topErrors, topUsers, topIpAddresses
- performance metrics
- security counters
```

### LogPattern
Pattern récurrent détecté.

**Champs :**
```java
- pattern: String (normalisé)
- occurrenceCount: long
- frequency: double (occ/min)
- isRecurring, isPeriodic: boolean
- exampleMessages: Map<String, Integer>
```

## Flux de données

1. **Collecte** : Filebeat lit les fichiers logs
2. **Transport** : Envoi vers Kafka `system-logs`
3. **Parsing** : Logstash parse et enrichit
4. **Transport** : Envoi vers Kafka `enriched-logs`
5. **Consommation** : LogConsumer lit depuis Kafka
6. **Parsing** : LogParser convertit JSON → LogEntry
7. **Enrichissement** : LogEnricher ajoute métadonnées
8. **Analyse** : LogAnalyzer coordonne les analyses
   - AnomalyDetector détecte anomalies
   - PatternAnalyzer extrait patterns
   - StatisticsEngine calcule stats
   - SecurityAnalyzer analyse sécurité
9. **Output** : Résultats affichés console / listeners

## Performance

- **Throughput** : ~1000 logs/seconde
- **Latence** : <100ms de bout en bout
- **Mémoire** : ~512MB pour l'application Java
- **Stockage** : Kafka retention 7 jours par défaut

## Scalabilité

- **Horizontal** : Ajouter consumers Kafka (même group)
- **Vertical** : Augmenter heap JVM
- **Kafka** : Partitioning pour parallélisme
- **Logstash** : Multiple workers

## Sécurité

- Kafka sans authentification (dev)
- Logs sensibles non loggés
- Pas de stockage permanent (sauf Kafka retention)
- Future : TLS, SASL, encryption

## Monitoring

- Logs SLF4J/Logback
- Métriques Kafka (offset lag)
- Statistiques temps réel dans l'app
- Future : Prometheus, Grafana

