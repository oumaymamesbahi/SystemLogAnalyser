package com.loganalyzer.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Modèle représentant une anomalie détectée dans les logs
 */
public class Anomaly {
    private String id;
    private AnomalyType type;
    private AnomalySeverity severity;
    private Instant detectedAt;
    private String description;
    private String source;
    
    // Logs associés à l'anomalie
    private List<LogEntry> relatedLogs;
    
    // Métriques
    private double score;           // Score d'anomalie (0-100)
    private long occurrenceCount;   // Nombre d'occurrences
    private Instant firstOccurrence;
    private Instant lastOccurrence;
    
    // Contexte
    private String affectedUser;
    private String affectedIp;
    private String affectedResource;
    
    // État
    private boolean acknowledged;
    private boolean resolved;
    private String resolution;

    public Anomaly() {
        this.relatedLogs = new ArrayList<>();
        this.detectedAt = Instant.now();
        this.acknowledged = false;
        this.resolved = false;
    }

    public Anomaly(AnomalyType type, String description) {
        this();
        this.type = type;
        this.description = description;
    }

    // Getters et Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public AnomalyType getType() { return type; }
    public void setType(AnomalyType type) { this.type = type; }

    public AnomalySeverity getSeverity() { return severity; }
    public void setSeverity(AnomalySeverity severity) { this.severity = severity; }

    public Instant getDetectedAt() { return detectedAt; }
    public void setDetectedAt(Instant detectedAt) { this.detectedAt = detectedAt; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public List<LogEntry> getRelatedLogs() { return relatedLogs; }
    public void setRelatedLogs(List<LogEntry> relatedLogs) { this.relatedLogs = relatedLogs; }
    public void addRelatedLog(LogEntry log) { this.relatedLogs.add(log); }

    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }

    public long getOccurrenceCount() { return occurrenceCount; }
    public void setOccurrenceCount(long occurrenceCount) { this.occurrenceCount = occurrenceCount; }

    public Instant getFirstOccurrence() { return firstOccurrence; }
    public void setFirstOccurrence(Instant firstOccurrence) { this.firstOccurrence = firstOccurrence; }

    public Instant getLastOccurrence() { return lastOccurrence; }
    public void setLastOccurrence(Instant lastOccurrence) { this.lastOccurrence = lastOccurrence; }

    public String getAffectedUser() { return affectedUser; }
    public void setAffectedUser(String affectedUser) { this.affectedUser = affectedUser; }

    public String getAffectedIp() { return affectedIp; }
    public void setAffectedIp(String affectedIp) { this.affectedIp = affectedIp; }

    public String getAffectedResource() { return affectedResource; }
    public void setAffectedResource(String affectedResource) { this.affectedResource = affectedResource; }

    public boolean isAcknowledged() { return acknowledged; }
    public void setAcknowledged(boolean acknowledged) { this.acknowledged = acknowledged; }

    public boolean isResolved() { return resolved; }
    public void setResolved(boolean resolved) { this.resolved = resolved; }

    public String getResolution() { return resolution; }
    public void setResolution(String resolution) { this.resolution = resolution; }

    @Override
    public String toString() {
        return String.format("Anomaly{type=%s, severity=%s, score=%.2f, description='%s'}", 
            type, severity, score, description);
    }

    /**
     * Types d'anomalies détectables
     */
    public enum AnomalyType {
        SPIKE_IN_ERRORS,           // Pic d'erreurs
        REPEATED_FAILURES,         // Échecs répétés
        UNUSUAL_ACTIVITY,          // Activité inhabituelle
        SECURITY_THREAT,           // Menace de sécurité
        PERFORMANCE_DEGRADATION,   // Dégradation de performance
        BRUTE_FORCE_ATTACK,        // Attaque par force brute
        UNAUTHORIZED_ACCESS,       // Accès non autorisé
        DATA_LEAK,                 // Fuite de données potentielle
        SYSTEM_FAILURE,            // Défaillance système
        CONFIGURATION_ERROR        // Erreur de configuration
    }

    /**
     * Niveaux de sévérité des anomalies
     */
    public enum AnomalySeverity {
        LOW,
        MEDIUM,
        HIGH,
        CRITICAL
    }
}

