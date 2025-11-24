package com.loganalyzer.analysis;

import com.loganalyzer.model.Anomaly;
import com.loganalyzer.model.Anomaly.AnomalySeverity;
import com.loganalyzer.model.Anomaly.AnomalyType;
import com.loganalyzer.model.LogEntry;
import com.loganalyzer.model.LogLevel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Détecteur d'anomalies dans les logs
 */
public class AnomalyDetector {
    private static final Logger logger = LoggerFactory.getLogger(AnomalyDetector.class);
    
    // Seuils de détection
    private static final int ERROR_SPIKE_THRESHOLD = 10;  // Erreurs par minute
    private static final int FAILED_LOGIN_THRESHOLD = 5;  // Tentatives échouées
    private static final long TIME_WINDOW_MINUTES = 5;
    
    // Stockage des anomalies détectées
    private final List<Anomaly> detectedAnomalies;
    private final List<Consumer<Anomaly>> anomalyListeners;
    
    // Compteurs pour détection
    private final Map<String, ErrorCounter> errorCounters;
    private final Map<String, FailedLoginCounter> failedLoginCounters;
    private final Map<String, List<Instant>> eventTimestamps;

    public AnomalyDetector() {
        this.detectedAnomalies = new CopyOnWriteArrayList<>();
        this.anomalyListeners = new CopyOnWriteArrayList<>();
        this.errorCounters = new ConcurrentHashMap<>();
        this.failedLoginCounters = new ConcurrentHashMap<>();
        this.eventTimestamps = new ConcurrentHashMap<>();
    }

    /**
     * Analyse une entrée de log pour détecter des anomalies
     */
    public void analyze(LogEntry entry) {
        if (entry == null) return;
        
        // Détection de pic d'erreurs
        detectErrorSpike(entry);
        
        // Détection d'échecs répétés
        detectRepeatedFailures(entry);
        
        // Détection d'attaque par force brute
        detectBruteForceAttack(entry);
        
        // Détection d'activité inhabituelle
        detectUnusualActivity(entry);
        
        // Détection de dégradation de performance
        detectPerformanceDegradation(entry);
    }

    /**
     * Détecte un pic d'erreurs
     */
    private void detectErrorSpike(LogEntry entry) {
        if (entry.getLevel() != LogLevel.ERROR && entry.getLevel() != LogLevel.FATAL) {
            return;
        }
        
        String source = entry.getLogSource() != null ? entry.getLogSource() : "unknown";
        ErrorCounter counter = errorCounters.computeIfAbsent(source, k -> new ErrorCounter());
        
        counter.increment();
        
        // Vérifier si on dépasse le seuil
        if (counter.getCountInLastMinute() > ERROR_SPIKE_THRESHOLD) {
            Anomaly anomaly = new Anomaly(AnomalyType.SPIKE_IN_ERRORS, 
                String.format("Spike in errors detected for source '%s': %d errors in last minute", 
                    source, counter.getCountInLastMinute()));
            anomaly.setSeverity(AnomalySeverity.HIGH);
            anomaly.setSource(source);
            anomaly.setScore(calculateScore(counter.getCountInLastMinute(), ERROR_SPIKE_THRESHOLD));
            anomaly.addRelatedLog(entry);
            
            reportAnomaly(anomaly);
            counter.reset();
        }
    }

    /**
     * Détecte des échecs répétés
     */
    private void detectRepeatedFailures(LogEntry entry) {
        if (entry.getAction() == null || !entry.getAction().equals("failed")) {
            return;
        }
        
        String key = entry.getMessage() != null ? entry.getMessage().substring(0, Math.min(50, entry.getMessage().length())) : "unknown";
        
        List<Instant> timestamps = eventTimestamps.computeIfAbsent(key, k -> new ArrayList<>());
        timestamps.add(entry.getTimestamp());
        
        // Nettoyer les vieux timestamps
        Instant cutoff = Instant.now().minus(TIME_WINDOW_MINUTES, ChronoUnit.MINUTES);
        timestamps.removeIf(ts -> ts.isBefore(cutoff));
        
        if (timestamps.size() >= 3) {
            Anomaly anomaly = new Anomaly(AnomalyType.REPEATED_FAILURES,
                String.format("Repeated failures detected: '%s' failed %d times in %d minutes",
                    key, timestamps.size(), TIME_WINDOW_MINUTES));
            anomaly.setSeverity(AnomalySeverity.MEDIUM);
            anomaly.setScore(timestamps.size() * 10.0);
            anomaly.addRelatedLog(entry);
            
            reportAnomaly(anomaly);
        }
    }

    /**
     * Détecte une attaque par force brute (tentatives de login répétées)
     */
    private void detectBruteForceAttack(LogEntry entry) {
        if (!entry.getTags().contains("failed_login") && !entry.getTags().contains("auth_failure")) {
            return;
        }
        
        String identifier = entry.getIpAddress() != null ? entry.getIpAddress() : 
                           entry.getUsername() != null ? entry.getUsername() : "unknown";
        
        FailedLoginCounter counter = failedLoginCounters.computeIfAbsent(identifier, 
            k -> new FailedLoginCounter());
        counter.increment();
        
        if (counter.getCount() >= FAILED_LOGIN_THRESHOLD) {
            Anomaly anomaly = new Anomaly(AnomalyType.BRUTE_FORCE_ATTACK,
                String.format("Potential brute force attack from '%s': %d failed login attempts",
                    identifier, counter.getCount()));
            anomaly.setSeverity(AnomalySeverity.CRITICAL);
            anomaly.setScore(100.0);
            anomaly.setAffectedIp(entry.getIpAddress());
            anomaly.setAffectedUser(entry.getUsername());
            anomaly.addRelatedLog(entry);
            
            reportAnomaly(anomaly);
            counter.reset();
        }
    }

    /**
     * Détecte une activité inhabituelle
     */
    private void detectUnusualActivity(LogEntry entry) {
        // Activité à des heures inhabituelles (exemple simple)
        if (entry.getTimestamp() != null) {
            int hour = entry.getTimestamp().atZone(java.time.ZoneId.systemDefault()).getHour();
            
            // Activité entre 2h et 5h du matin
            if (hour >= 2 && hour <= 5 && entry.getLevel() == LogLevel.ERROR) {
                Anomaly anomaly = new Anomaly(AnomalyType.UNUSUAL_ACTIVITY,
                    String.format("Unusual activity detected at %02d:00 - Error: %s", 
                        hour, entry.getMessage()));
                anomaly.setSeverity(AnomalySeverity.MEDIUM);
                anomaly.setScore(50.0);
                anomaly.addRelatedLog(entry);
                
                // Ne pas spammer - vérifier si déjà reporté récemment
                if (!isDuplicateAnomaly(anomaly)) {
                    reportAnomaly(anomaly);
                }
            }
        }
    }

    /**
     * Détecte une dégradation de performance
     */
    private void detectPerformanceDegradation(LogEntry entry) {
        if (entry.getResponseTime() != null && entry.getResponseTime() > 10000) {
            Anomaly anomaly = new Anomaly(AnomalyType.PERFORMANCE_DEGRADATION,
                String.format("Severe performance degradation: response time %d ms", 
                    entry.getResponseTime()));
            anomaly.setSeverity(AnomalySeverity.HIGH);
            anomaly.setScore(entry.getResponseTime() / 100.0);
            anomaly.addRelatedLog(entry);
            
            reportAnomaly(anomaly);
        }
    }

    /**
     * Calcule un score d'anomalie
     */
    private double calculateScore(int actual, int threshold) {
        return Math.min(100.0, (actual * 100.0) / threshold);
    }

    /**
     * Vérifie si une anomalie similaire a déjà été reportée récemment
     */
    private boolean isDuplicateAnomaly(Anomaly newAnomaly) {
        Instant cutoff = Instant.now().minus(10, ChronoUnit.MINUTES);
        return detectedAnomalies.stream()
            .anyMatch(a -> a.getType() == newAnomaly.getType() && 
                          a.getDetectedAt().isAfter(cutoff));
    }

    /**
     * Reporte une anomalie
     */
    private void reportAnomaly(Anomaly anomaly) {
        anomaly.setId(UUID.randomUUID().toString());
        detectedAnomalies.add(anomaly);
        logger.warn("Anomaly detected: {}", anomaly);
        
        // Notifier les listeners
        for (Consumer<Anomaly> listener : anomalyListeners) {
            try {
                listener.accept(anomaly);
            } catch (Exception e) {
                logger.error("Error notifying anomaly listener: {}", e.getMessage());
            }
        }
    }

    public void addAnomalyListener(Consumer<Anomaly> listener) {
        anomalyListeners.add(listener);
    }

    public List<Anomaly> getDetectedAnomalies() {
        return new ArrayList<>(detectedAnomalies);
    }

    // Classes internes pour compteurs
    private static class ErrorCounter {
        private final List<Instant> timestamps = new ArrayList<>();
        
        void increment() {
            timestamps.add(Instant.now());
            cleanup();
        }
        
        int getCountInLastMinute() {
            cleanup();
            return timestamps.size();
        }
        
        void cleanup() {
            Instant cutoff = Instant.now().minus(1, ChronoUnit.MINUTES);
            timestamps.removeIf(ts -> ts.isBefore(cutoff));
        }
        
        void reset() {
            timestamps.clear();
        }
    }

    private static class FailedLoginCounter {
        private int count = 0;
        private Instant lastReset = Instant.now();
        
        void increment() {
            if (Instant.now().isAfter(lastReset.plus(5, ChronoUnit.MINUTES))) {
                reset();
            }
            count++;
        }
        
        int getCount() {
            return count;
        }
        
        void reset() {
            count = 0;
            lastReset = Instant.now();
        }
    }
}

