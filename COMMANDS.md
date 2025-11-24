# 🛠️ Commandes Utiles

## 📦 Maven

### Compiler le projet
```powershell
mvn clean compile
```

### Compiler et créer le JAR
```powershell
mvn clean package
```

### Exécuter l'application
```powershell
mvn exec:java -Dexec.mainClass="com.loganalyzer.Main"
```

### Nettoyer le projet
```powershell
mvn clean
```

### Mettre à jour les dépendances
```powershell
mvn clean install -U
```

### Exécuter les tests
```powershell
mvn test
```

---

## 🐳 Docker

### Démarrer tous les services
```powershell
cd docker
docker-compose up -d
```

### Arrêter tous les services
```powershell
docker-compose down
```

### Voir les logs d'un service
```powershell
# Filebeat
docker logs filebeat --tail 50 -f

# Logstash
docker logs logstash --tail 50 -f

# Kafka
docker logs kafka --tail 50 -f

# Zookeeper
docker logs zookeeper --tail 50 -f
```

### Redémarrer un service
```powershell
docker-compose restart filebeat
docker-compose restart logstash
docker-compose restart kafka
```

### Voir l'état des services
```powershell
docker ps
```

### Entrer dans un conteneur
```powershell
docker exec -it filebeat sh
docker exec -it logstash bash
docker exec -it kafka bash
```

### Nettoyer tout (ATTENTION : supprime les données)
```powershell
docker-compose down -v
docker volume prune -f
```

---

## 📊 Kafka

### Lister les topics
```powershell
docker exec kafka kafka-topics --list --bootstrap-server localhost:9092
```

### Créer un topic
```powershell
docker exec kafka kafka-topics --create --topic test-topic --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1
```

### Décrire un topic
```powershell
docker exec kafka kafka-topics --describe --topic enriched-logs --bootstrap-server localhost:9092
```

### Consommer des messages (depuis le début)
```powershell
docker exec kafka kafka-console-consumer --bootstrap-server localhost:9092 --topic enriched-logs --from-beginning --max-messages 10
```

### Consommer des messages (temps réel)
```powershell
docker exec kafka kafka-console-consumer --bootstrap-server localhost:9092 --topic enriched-logs
```

### Produire un message de test
```powershell
docker exec -it kafka kafka-console-producer --bootstrap-server localhost:9092 --topic system-logs
# Puis tapez votre message et Ctrl+C pour quitter
```

### Voir les consumer groups
```powershell
docker exec kafka kafka-consumer-groups --list --bootstrap-server localhost:9092
```

### Décrire un consumer group
```powershell
docker exec kafka kafka-consumer-groups --describe --group log-analyzer-group --bootstrap-server localhost:9092
```

### Supprimer un topic
```powershell
docker exec kafka kafka-topics --delete --topic test-topic --bootstrap-server localhost:9092
```

---

## 📝 Filebeat

### Tester la configuration
```powershell
docker exec filebeat filebeat test config
```

### Voir les modules disponibles
```powershell
docker exec filebeat filebeat modules list
```

### Redémarrer Filebeat
```powershell
docker-compose restart filebeat
```

---

## 🔧 Logstash

### Tester la configuration
```powershell
docker exec logstash logstash --config.test_and_exit -f /usr/share/logstash/pipeline/logstash.conf
```

### Voir les pipelines actifs
```powershell
docker exec logstash curl -XGET 'localhost:9600/_node/pipelines?pretty'
```

### Redémarrer Logstash
```powershell
docker-compose restart logstash
```

---

## 📁 Gestion des logs de test

### Créer les répertoires
```powershell
New-Item -ItemType Directory -Force -Path C:\logs
New-Item -ItemType Directory -Force -Path C:\logs\web
New-Item -ItemType Directory -Force -Path C:\logs\database
New-Item -ItemType Directory -Force -Path C:\logs\security
New-Item -ItemType Directory -Force -Path C:\logs\system
New-Item -ItemType Directory -Force -Path C:\logs\errors
```

### Ajouter un log manuellement
```powershell
Add-Content -Path 'C:\logs\test.log' -Value "[$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')] INFO: Test message user_id=1"
```

### Voir le contenu d'un fichier log
```powershell
Get-Content C:\logs\test.log -Tail 20
```

### Vider un fichier log
```powershell
Clear-Content C:\logs\test.log
```

### Supprimer tous les logs
```powershell
Remove-Item C:\logs\*.log -Force
Remove-Item C:\logs\*\*.log -Force
```

---

## 🧪 Tests

### Exécuter le script de test complet
```powershell
.\test-logs.ps1
```

### Générer des logs normaux
```powershell
for ($i = 1; $i -le 10; $i++) {
    Add-Content -Path 'C:\logs\test.log' -Value "[$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')] INFO: Normal log $i user_id=$i"
}
```

### Générer des erreurs (déclencher anomalie)
```powershell
for ($i = 1; $i -le 15; $i++) {
    Add-Content -Path 'C:\logs\test.log' -Value "[$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')] ERROR: Test error $i"
}
```

### Générer une attaque brute force
```powershell
for ($i = 1; $i -le 7; $i++) {
    Add-Content -Path 'C:\logs\security\audit.log' -Value "[$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')] WARN: Failed login attempt username=admin ip_address=192.168.1.100"
}
```

---

## 🔍 Debug

### Vérifier la connectivité Kafka depuis l'hôte
```powershell
# Installer kafkacat (optionnel)
# Ou utiliser docker exec comme ci-dessus
```

### Voir tous les conteneurs (même arrêtés)
```powershell
docker ps -a
```

### Voir l'utilisation des ressources
```powershell
docker stats
```

### Voir les volumes Docker
```powershell
docker volume ls
```

### Inspecter un conteneur
```powershell
docker inspect kafka
```

### Voir les réseaux Docker
```powershell
docker network ls
docker network inspect docker_default
```

---

## 🧹 Nettoyage

### Nettoyer les conteneurs arrêtés
```powershell
docker container prune -f
```

### Nettoyer les images non utilisées
```powershell
docker image prune -a -f
```

### Nettoyer les volumes non utilisés
```powershell
docker volume prune -f
```

### Nettoyer tout (ATTENTION)
```powershell
docker system prune -a --volumes -f
```

---

## 📊 Monitoring

### Voir les métriques Kafka
```powershell
docker exec kafka kafka-broker-api-versions --bootstrap-server localhost:9092
```

### Voir le lag des consumers
```powershell
docker exec kafka kafka-consumer-groups --describe --group log-analyzer-group --bootstrap-server localhost:9092
```

---

## 💡 Astuces

### Suivre les logs en temps réel (tous les services)
```powershell
docker-compose logs -f
```

### Suivre les logs d'un service spécifique
```powershell
docker-compose logs -f logstash
```

### Redémarrer tout proprement
```powershell
docker-compose down
docker-compose up -d
docker-compose logs -f
```

### Vérifier que tout fonctionne
```powershell
# 1. Vérifier les conteneurs
docker ps

# 2. Vérifier les topics Kafka
docker exec kafka kafka-topics --list --bootstrap-server localhost:9092

# 3. Vérifier Filebeat
docker logs filebeat --tail 20 | Select-String "Harvester"

# 4. Vérifier Logstash
docker logs logstash --tail 20 | Select-String "Pipeline"

# 5. Consommer un message de test
docker exec kafka kafka-console-consumer --bootstrap-server localhost:9092 --topic enriched-logs --max-messages 1
```

