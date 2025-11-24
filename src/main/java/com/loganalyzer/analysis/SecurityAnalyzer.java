package com.loganalyzer.analysis;

import com.loganalyzer.model.Anomaly;
import com.loganalyzer.model.Anomaly.AnomalySeverity;
import com.loganalyzer.model.Anomaly.AnomalyType;
import com.loganalyzer.model.LogEntry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Analyseur spécialisé pour la détection de menaces de sécurité
 */
public class SecurityAnalyzer {
    private static final Logger logger = LoggerFactory.getLogger(SecurityAnalyzer.class);
    
    private final List<Anomaly> detectedAnomalies;
    private final List<Consumer<Anomaly>> anomalyListeners;
    
    // Tracking des événements de sécurité
    private final Map<String, List<Instant>> ipAccessAttempts;
    private final Map<String, List<Instant>> userAccessAttempts;
    private final Set<String> knownThreats;

    public SecurityAnalyzer() {
        this.detectedAnomalies = new CopyOnWriteArrayList<>();
        this.anomalyListeners = new CopyOnWriteArrayList<>();
        this.ipAccessAttempts = new ConcurrentHashMap<>();
        this.userAccessAttempts = new ConcurrentHashMap<>();
        this.knownThreats = new HashSet<>();
        
        initializeKnownThreats();
    }

    /**
     * Initialise la liste des menaces connues
     */
    private void initializeKnownThreats() {
        knownThreats.add("sql injection");
        knownThreats.add("xss");
        knownThreats.add("csrf");
        knownThreats.add("path traversal");
        knownThreats.add("command injection");
        knownThreats.add("xxe");
        knownThreats.add("ssrf");
        knownThreats.add("deserialization");
    }

    /**
     * Analyse une entrée de log pour détecter des menaces de sécurité
     */
    public void analyze(LogEntry entry) {
        if (entry == null) return;
        
        // Détection de menaces connues
        detectKnownThreats(entry);
        
        // Détection d'accès non autorisé
        detectUnauthorizedAccess(entry);
        
        // Détection de scan de ports / reconnaissance
        detectReconnaissance(entry);
        
        // Détection d'élévation de privilèges
        detectPrivilegeEscalation(entry);
        
        // Détection de fuite de données potentielle
        detectDataLeak(entry);
    }

    /**
     * Détecte les menaces de sécurité connues
     */
    private void detectKnownThreats(LogEntry entry) {
        if (entry.getMessage() == null) return;
        
        String lowerMsg = entry.getMessage().toLowerCase();
        
        for (String threat : knownThreats) {
            if (lowerMsg.contains(threat)) {
                Anomaly anomaly = new Anomaly(AnomalyType.SECURITY_THREAT,
                    String.format("Known security threat detected: %s", threat));
                anomaly.setSeverity(AnomalySeverity.CRITICAL);
                anomaly.setScore(100.0);
                anomaly.setSource(entry.getLogSource());
                anomaly.setAffectedIp(entry.getIpAddress());
                anomaly.setAffectedUser(entry.getUsername());
                anomaly.addRelatedLog(entry);
                
                reportAnomaly(anomaly);
                return;
            }
        }
        
        // Détection de patterns d'attaque dans les tags
        if (entry.getTags().contains("sql_injection_attempt") ||
            entry.getTags().contains("xss_attempt") ||
            entry.getTags().contains("security_critical")) {
            
            Anomaly anomaly = new Anomaly(AnomalyType.SECURITY_THREAT,
                "Security threat detected via tags: " + entry.getTags());
            anomaly.setSeverity(AnomalySeverity.CRITICAL);
            anomaly.setScore(95.0);
            anomaly.setSource(entry.getLogSource());
            anomaly.setAffectedIp(entry.getIpAddress());
            anomaly.addRelatedLog(entry);
            
            reportAnomaly(anomaly);
        }
    }

    /**
     * Détecte les tentatives d'accès non autorisé
     */
    private void detectUnauthorizedAccess(LogEntry entry) {
        if (!entry.getTags().contains("unauthorized_access") && 
            (entry.getAction() == null || !entry.getAction().equals("denied"))) {
            return;
        }
        
        String identifier = entry.getIpAddress() != null ? entry.getIpAddress() : 
                           entry.getUsername() != null ? entry.getUsername() : null;
        
        if (identifier == null) return;
        
        List<Instant> attempts = userAccessAttempts.computeIfAbsent(identifier, k -> new ArrayList<>());
        attempts.add(entry.getTimestamp());
        
        // Nettoyer les vieux attempts
        Instant cutoff = Instant.now().minus(10, ChronoUnit.MINUTES);
        attempts.removeIf(ts -> ts.isBefore(cutoff));
        
        // Si plus de 3 tentatives en 10 minutes
        if (attempts.size() >= 3) {
            Anomaly anomaly = new Anomaly(AnomalyType.UNAUTHORIZED_ACCESS,
                String.format("Multiple unauthorized access attempts from '%s': %d attempts in 10 minutes",
                    identifier, attempts.size()));
            anomaly.setSeverity(AnomalySeverity.HIGH);
            anomaly.setScore(attempts.size() * 15.0);
            anomaly.setAffectedIp(entry.getIpAddress());
            anomaly.setAffectedUser(entry.getUsername());
            anomaly.addRelatedLog(entry);
            
            reportAnomaly(anomaly);
            attempts.clear();
        }
    }

    /**
     * Détecte les activités de reconnaissance (scan de ports, etc.)
     */
    private void detectReconnaissance(LogEntry entry) {
        if (entry.getIpAddress() == null) return;
        
        // Détecter un grand nombre de requêtes depuis la même IP
        List<Instant> attempts = ipAccessAttempts.computeIfAbsent(entry.getIpAddress(), k -> new ArrayList<>());
        attempts.add(entry.getTimestamp());
        
        // Nettoyer les vieux attempts (dernière minute)
        Instant cutoff = Instant.now().minus(1, ChronoUnit.MINUTES);
        attempts.removeIf(ts -> ts.isBefore(cutoff));
        
        // Si plus de 50 requêtes par minute depuis la même IP
        if (attempts.size() > 50) {
            Anomaly anomaly = new Anomaly(AnomalyType.SECURITY_THREAT,
                String.format("Potential reconnaissance activity from IP %s: %d requests in 1 minute",
                    entry.getIpAddress(), attempts.size()));
            anomaly.setSeverity(AnomalySeverity.HIGH);
            anomaly.setScore(80.0);
            anomaly.setAffectedIp(entry.getIpAddress());
            anomaly.addRelatedLog(entry);
            
            reportAnomaly(anomaly);
            attempts.clear();
        }
    }

    /**
     * Détecte les tentatives d'élévation de privilèges
     */
    private void detectPrivilegeEscalation(LogEntry entry) {
        if (entry.getMessage() == null) return;
        
        String lowerMsg = entry.getMessage().toLowerCase();
        
        if ((lowerMsg.contains("privilege") || lowerMsg.contains("admin") || lowerMsg.contains("root")) &&
            (lowerMsg.contains("escalation") || lowerMsg.contains("elevation") || lowerMsg.contains("unauthorized"))) {
            
            Anomaly anomaly = new Anomaly(AnomalyType.SECURITY_THREAT,
                "Potential privilege escalation attempt detected");
            anomaly.setSeverity(AnomalySeverity.CRITICAL);
            anomaly.setScore(100.0);
            anomaly.setAffectedUser(entry.getUsername());
            anomaly.addRelatedLog(entry);
            
            reportAnomaly(anomaly);
        }
    }

    /**
     * Détecte les fuites de données potentielles
     */
    private void detectDataLeak(LogEntry entry) {
        if (entry.getMessage() == null) return;
        
        String lowerMsg = entry.getMessage().toLowerCase();
        
        // Patterns de fuite de données
        if (lowerMsg.contains("data leak") || lowerMsg.contains("data breach") ||
            lowerMsg.contains("unauthorized download") || lowerMsg.contains("mass export")) {
            
            Anomaly anomaly = new Anomaly(AnomalyType.DATA_LEAK,
                "Potential data leak detected");
            anomaly.setSeverity(AnomalySeverity.CRITICAL);
            anomaly.setScore(100.0);
            anomaly.setAffectedUser(entry.getUsername());
            anomaly.setAffectedIp(entry.getIpAddress());
            anomaly.addRelatedLog(entry);
            
            reportAnomaly(anomaly);
        }
    }

    /**
     * Reporte une anomalie de sécurité
     */
    private void reportAnomaly(Anomaly anomaly) {
        anomaly.setId(UUID.randomUUID().toString());
        detectedAnomalies.add(anomaly);
        logger.warn("Security anomaly detected: {}", anomaly);
        
        // Notifier les listeners
        for (Consumer<Anomaly> listener : anomalyListeners) {
            try {
                listener.accept(anomaly);
            } catch (Exception e) {
                logger.error("Error notifying security anomaly listener: {}", e.getMessage());
            }
        }
    }

    public void addAnomalyListener(Consumer<Anomaly> listener) {
        anomalyListeners.add(listener);
    }

    public List<Anomaly> getDetectedAnomalies() {
        return new ArrayList<>(detectedAnomalies);
    }
}

