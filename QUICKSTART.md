# 🚀 Guide de Démarrage Rapide

## ⚡ Démarrage en 5 minutes

### Étape 1 : Démarrer l'infrastructure (2 min)

```powershell
# Démarrer Docker Desktop (si pas déjà fait)

# Démarrer les services
cd docker
docker-compose up -d

# Vérifier que tout est démarré
docker ps
```

Vous devriez voir 4 conteneurs :
- ✅ `zookeeper`
- ✅ `kafka`
- ✅ `filebeat`
- ✅ `logstash`

### Étape 2 : Compiler l'application Java (1 min)

```powershell
# Retour à la racine du projet
cd ..

# Compiler
mvn clean compile dependency:copy-dependencies
```

### Étape 3 : Lancer l'application (30 sec)

```powershell
# Démarrer l'analyseur

jrbo li ghatkhdem likom fhado : (ana khdamali tanya)

mvn exec:java -Dexec.mainClass="com.loganalyzer.Main"

 mvn -q exec:java

java -cp "target/classes;target/dependency/*" com.loganalyzer.Main
```

Vous devriez voir :
```
╔════════════════════════════════════════════════════════════╗
║   Système d'Analyse Intelligente de Logs - DÉMARRAGE      ║
╚════════════════════════════════════════════════════════════╝
✅ Consumer Kafka démarré - Topic: enriched-logs
📊 Analyse en cours... (Ctrl+C pour arrêter)
```

### Étape 4 : Générer des logs de test (1 min)

**Dans un nouveau terminal PowerShell :**

```powershell
# Exécuter le script de test
.\test-logs.ps1
```

### Étape 5 : Observer les résultats ! 🎉

Dans le terminal de l'application Java, vous verrez :

1. **Logs traités en temps réel**
```
📈 100 logs traités...
📈 200 logs traités...
```

2. **Anomalies détectées**
```
======================================================================
🚨 ANOMALIE DÉTECTÉE !
======================================================================
Type        : SPIKE_IN_ERRORS
Sévérité    : HIGH
Score       : 150.00
Description : Spike in errors detected for source 'application': 15 errors in last minute
Détectée à  : 2025-11-22T10:30:45Z
======================================================================
```

3. **Statistiques périodiques** (toutes les 30 secondes)
```
═══════════════════════════════════════════════════════════════════
📊 STATISTIQUES PÉRIODIQUES
═══════════════════════════════════════════════════════════════════
Analysis Summary:
  Total Logs: 156
  Errors: 25
  Warnings: 18
  Anomalies Detected: 6
  Patterns Found: 12
  Security Events: 8
```

4. **Résumé final** (Ctrl+C pour arrêter)
```
╔══════════════════════════════════════════════════════════════════
║ RÉSUMÉ FINAL DE L'ANALYSE
╚══════════════════════════════════════════════════════════════════
...
```

---

## 🎯 Ce qui est testé

Le script `test-logs.ps1` génère automatiquement :

| Test | Type d'Anomalie | Attendu |
|------|----------------|---------|
| Pic d'erreurs | `SPIKE_IN_ERRORS` | ✅ Détecté |
| Brute force | `BRUTE_FORCE_ATTACK` | ✅ Détecté |
| SQL injection | `SECURITY_THREAT` | ✅ Détecté |
| XSS | `SECURITY_THREAT` | ✅ Détecté |
| Performance | `PERFORMANCE_DEGRADATION` | ✅ Détecté |
| Accès non autorisé | `UNAUTHORIZED_ACCESS` | ✅ Détecté |
| Échecs répétés | `REPEATED_FAILURES` | ✅ Détecté |

---

## 🔍 Commandes de Debug

### Vérifier Filebeat
```powershell
docker logs filebeat --tail 50
```
Cherchez : `Harvester started for paths`

### Vérifier Kafka
```powershell
# Lister les topics
docker exec kafka kafka-topics --list --bootstrap-server localhost:9092

# Consommer les logs enrichis
docker exec kafka kafka-console-consumer --bootstrap-server localhost:9092 --topic enriched-logs --from-beginning --max-messages 10
```

### Vérifier Logstash
```powershell
docker logs logstash --tail 100
```
Cherchez les logs parsés avec `msg`, `level`, `category`

---

## 🛑 Arrêter le système

### Arrêter l'application Java
```
Ctrl+C dans le terminal de l'application
```

### Arrêter l'infrastructure
```powershell
cd docker
docker-compose down
```

---

## 📚 Pour aller plus loin

Consultez le [README.md](README.md) complet pour :
- Architecture détaillée
- Toutes les fonctionnalités
- Configuration avancée
- API et modèles de données
- Dépannage

---

## ❓ Problèmes courants

### L'application ne reçoit rien
```powershell
# Vérifier que Kafka fonctionne
docker exec kafka kafka-topics --describe --topic enriched-logs --bootstrap-server localhost:9092

# Redémarrer Logstash
docker-compose restart logstash
```

### Erreur de compilation Maven
```powershell
# Nettoyer et recompiler
mvn clean install -U
```

### Filebeat ne lit pas les logs
```powershell
# Vérifier les permissions
docker exec filebeat ls -la /app/logs

# Redémarrer Filebeat
docker-compose restart filebeat
```

---

## ✨ Bon test !

Pour toute question, consultez le README.md ou les logs Docker.

