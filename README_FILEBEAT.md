# Filebeat -> Kafka : Guide Rapide

## ⚡ Démarrage rapide (5 minutes)

### 1️⃣ Démarrer les services
```powershell
docker-compose -f .\docker\docker-compose.yml up -d
```

### 2️⃣ Vérifier que tout fonctionne
```powershell
docker logs filebeat | findstr "Harvester\|Connection"
```

**Résultat attendu :** Vous devriez voir ces deux messages :
- `Harvester started for paths: [/app/logs/*.log]`
- `Connection to kafka(kafka:9092) established`

### 3️⃣ Ajouter un log de test
```powershell
docker run --rm -v docker_shared-logs:/logs alpine sh -c "echo '[INFO] $(date) - Test log' >> /logs/app.log"
```

### 4️⃣ Vérifier que Kafka reçoit les logs
```powershell
docker logs filebeat --tail 10 | findstr "published"
```

---

## 📁 Chemin des logs
```
/app/logs/*.log
```

Tous les fichiers `.log` placés dans `/app/logs/` seront automatiquement collectés par Filebeat et envoyés à Kafka.

---

## 📊 Architecture

```
Fichiers logs (.log)
        ↓
    Filebeat (écoute /app/logs/*.log)
        ↓
    Kafka (topic: app-logs)
```

---

## 🔧 Commandes essentielles

| Action | Commande |
|--------|----------|
| Démarrer | `docker-compose -f .\docker\docker-compose.yml up -d` |
| Arrêter | `docker-compose -f .\docker\docker-compose.yml down` |
| Voir les logs Filebeat | `docker logs filebeat` |
| Ajouter un log | `docker run --rm -v docker_shared-logs:/logs alpine sh -c "echo 'votre log' >> /logs/app.log"` |
| Vérifier Filebeat | `docker logs filebeat \| findstr "Harvester"` |
| Vérifier Kafka | `docker logs filebeat \| findstr "Connection"` |

---

## 📋 Fichiers de configuration

- **`docker-compose.yml`** - Services Docker (Zookeeper, Kafka, Filebeat)
- **`filebeat.yml`** - Configuration Filebeat
  - **Input :** `/app/logs/*.log`
  - **Output :** Kafka sur `kafka:9092`
  - **Topic :** `app-logs`

---

## 🧪 Test complet avec script PowerShell

Un script PowerShell est fourni pour faciliter les tests :

```powershell
# Voir toutes les actions disponibles
.\test-filebeat-kafka.ps1

# Exemples :
.\test-filebeat-kafka.ps1 start         # Démarrer les services
.\test-filebeat-kafka.ps1 test          # Exécuter un test complet
.\test-filebeat-kafka.ps1 add-log       # Ajouter un log
.\test-filebeat-kafka.ps1 view-filebeat # Voir les logs Filebeat
.\test-filebeat-kafka.ps1 view-kafka    # Lire les messages Kafka
.\test-filebeat-kafka.ps1 stop          # Arrêter les services
```

---

## ✅ Checklist de vérification

- [ ] Services démarrés : `docker ps` montre 3 conteneurs (zookeeper, kafka, filebeat)
- [ ] Filebeat connecté : `docker logs filebeat` contient "Harvester started"
- [ ] Kafka connecté : `docker logs filebeat` contient "Connection to kafka"
- [ ] Logs créés : Fichiers présents dans `/app/logs/`
- [ ] Logs collectés : `docker logs filebeat` montre "published X"

---

**Pour plus de détails, consultez :** `FILEBEAT_SETUP.md`
