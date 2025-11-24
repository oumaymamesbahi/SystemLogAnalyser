# 🚀 COMMENCEZ ICI !

Bienvenue dans le **Système d'Analyse Intelligente de Logs** !

## 📖 Quelle documentation lire ?

### 🏃 Vous voulez tester rapidement (5 minutes) ?
➡️ Lisez **[QUICKSTART.md](QUICKSTART.md)**

### 📚 Vous voulez comprendre le système complet ?
➡️ Lisez **[README.md](README.md)**

### 🏗️ Vous voulez comprendre l'architecture technique ?
➡️ Lisez **[ARCHITECTURE.md](ARCHITECTURE.md)**

### 📝 Vous voulez voir ce qui a été implémenté ?
➡️ Lisez **[IMPLEMENTATION_SUMMARY.md](IMPLEMENTATION_SUMMARY.md)**

---

## ⚡ Démarrage Ultra-Rapide (3 commandes)

```powershell
# 1. Démarrer l'infrastructure
cd docker
docker-compose up -d
cd ..

# 2. Lancer l'application
mvn clean package
mvn exec:java -Dexec.mainClass="com.loganalyzer.Main"
 mvn -q exec:java

# 3. Dans un autre terminal : générer des logs de test
.\test-logs.ps1
```

**C'est tout !** Vous verrez les anomalies détectées en temps réel dans la console.

---

## 🎯 Ce que fait le système

```
Logs système → Filebeat → Kafka → Logstash → Application Java
                                                      ↓
                                    ┌─────────────────┴─────────────────┐
                                    │                                   │
                              Détection          Analyse          Statistiques
                              Anomalies          Patterns         Temps Réel
                                    │                                   │
                                    └─────────────────┬─────────────────┘
                                                      ↓
                                              Console / Alertes
```

### Détecte automatiquement :
- 🚨 **Anomalies** : Pics d'erreurs, attaques brute force, dégradation performance
- 🔒 **Menaces** : SQL injection, XSS, accès non autorisés
- 🔍 **Patterns** : Erreurs récurrentes, comportements périodiques
- 📊 **Statistiques** : Top erreurs, top users, métriques performance

---

## 📁 Structure du projet

```
LogAnalyzerJava/
├── 📄 START_HERE.md              ← Vous êtes ici !
├── 📄 QUICKSTART.md              ← Démarrage rapide
├── 📄 README.md                  ← Documentation complète
├── 📄 ARCHITECTURE.md            ← Architecture technique
├── 📄 IMPLEMENTATION_SUMMARY.md  ← Résumé implémentation
│
├── 🐳 docker/                    ← Infrastructure
│   ├── docker-compose.yml
│   ├── filebeat.yml
│   └── logstash/
│       └── pipeline/
│           └── logstash.conf
│
├── ☕ src/main/java/com/loganalyzer/
│   ├── Main.java                 ← Point d'entrée
│   ├── model/                    ← Modèles de données
│   ├── parser/                   ← Parsers
│   ├── enrichment/               ← Enrichissement
│   ├── kafka/                    ← Kafka consumer
│   └── analysis/                 ← Analyse intelligente
│
├── 🧪 test-logs.ps1              ← Script de test
└── 📦 pom.xml                    ← Configuration Maven
```

---

## 🎓 Concepts clés

### 1. Pipeline de traitement
```
Fichier log → Filebeat → Kafka → Logstash → Java App
```

### 2. Enrichissement
Chaque log est enrichi avec :
- Niveau normalisé (DEBUG, INFO, WARN, ERROR, FATAL)
- Catégorie (security_threat, performance, authentication, etc.)
- Métadonnées (user_id, IP, session_id, etc.)
- Tags (failed_login, security_alert, etc.)

### 3. Analyse intelligente
- **AnomalyDetector** : Détecte comportements anormaux
- **PatternAnalyzer** : Trouve patterns récurrents
- **StatisticsEngine** : Calcule métriques
- **SecurityAnalyzer** : Détecte menaces

---

## 🧪 Tester le système

### Scénario 1 : Logs normaux
```powershell
Add-Content -Path 'C:\logs\test.log' -Value "[$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')] INFO: User login successful user_id=42"
```

### Scénario 2 : Déclencher une anomalie (pic d'erreurs)
```powershell
for ($i = 1; $i -le 15; $i++) {
    Add-Content -Path 'C:\logs\test.log' -Value "[$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')] ERROR: Database error"
}
```

### Scénario 3 : Utiliser le script complet
```powershell
.\test-logs.ps1
```
Ce script génère **11 types de tests** différents !

---

## 🔍 Vérifier que tout fonctionne

### Vérifier Docker
```powershell
docker ps
```
Vous devez voir 4 conteneurs actifs.

### Vérifier Kafka
```powershell
docker exec kafka kafka-topics --list --bootstrap-server localhost:9092
```
Vous devez voir : `system-logs` et `enriched-logs`

### Vérifier les logs enrichis
```powershell
docker exec kafka kafka-console-consumer --bootstrap-server localhost:9092 --topic enriched-logs --from-beginning --max-messages 5
```

---

## 🆘 Problèmes ?

### L'application ne démarre pas
```powershell
# Recompiler
mvn clean install -U
```

### Kafka ne fonctionne pas
```powershell
# Redémarrer l'infrastructure
cd docker
docker-compose down
docker-compose up -d
```

### Aucun log n'arrive
```powershell
# Vérifier Filebeat
docker logs filebeat --tail 50

# Vérifier Logstash
docker logs logstash --tail 50
```

---

## 📞 Besoin d'aide ?

1. Consultez **[README.md](README.md)** section "Dépannage"
2. Vérifiez les logs Docker : `docker logs <container>`
3. Vérifiez que tous les services sont démarrés : `docker ps`

---

## 🎯 Prochaines étapes

Une fois que vous avez testé le système :

1. ✅ Explorez les différents types d'anomalies détectées
2. ✅ Modifiez les seuils dans `AnomalyDetector.java`
3. ✅ Ajoutez vos propres patterns de détection
4. ✅ Intégrez vos propres sources de logs
5. 🚧 Développez l'interface JavaFX (Phase 4)

---

## 🌟 Fonctionnalités principales

| Fonctionnalité | Status | Description |
|----------------|--------|-------------|
| Collecte multi-sources | ✅ | 6 types de logs supportés |
| Parsing intelligent | ✅ | 6 formats différents |
| Enrichissement auto | ✅ | 15+ champs extraits |
| Détection anomalies | ✅ | 5 types d'anomalies |
| Analyse sécurité | ✅ | 5+ types de menaces |
| Statistiques temps réel | ✅ | 10+ métriques |
| Analyse patterns | ✅ | Patterns récurrents et périodiques |
| Interface console | ✅ | Affichage temps réel |
| Interface JavaFX | 🚧 | En développement |

---

## 💡 Conseils

- **Démarrez simple** : Utilisez `QUICKSTART.md`
- **Testez avec le script** : `test-logs.ps1` génère tous les cas de test
- **Observez la console** : Les anomalies s'affichent en temps réel
- **Lisez les logs Docker** : Pour comprendre le pipeline
- **Modifiez les seuils** : Dans `AnomalyDetector.java` pour ajuster la sensibilité

---

## ✨ Bon développement !

Le système est **prêt à l'emploi** pour l'analyse de logs en temps réel.

**Commencez maintenant** avec [QUICKSTART.md](QUICKSTART.md) ! 🚀

