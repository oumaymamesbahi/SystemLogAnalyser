package com.loganalyzer.analysis;

import com.loganalyzer.model.LogEntry;
import com.loganalyzer.model.LogPattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Analyseur de patterns récurrents dans les logs
 */
public class PatternAnalyzer {
    private static final Logger logger = LoggerFactory.getLogger(PatternAnalyzer.class);
    
    private static final int MIN_OCCURRENCES = 3;  // Minimum pour considérer un pattern
    
    private final Map<String, LogPattern> patterns;
    private final Map<String, List<Instant>> patternTimestamps;

    public PatternAnalyzer() {
        this.patterns = new ConcurrentHashMap<>();
        this.patternTimestamps = new ConcurrentHashMap<>();
    }

    /**
     * Analyse une entrée de log pour détecter des patterns
     */
    public void analyze(LogEntry entry) {
        if (entry == null || entry.getMessage() == null) return;
        
        // Extraire le pattern du message (normaliser les valeurs variables)
        String pattern = extractPattern(entry.getMessage());
        
        // Mettre à jour le pattern
        LogPattern logPattern = patterns.computeIfAbsent(pattern, k -> {
            LogPattern p = new LogPattern(pattern);
            p.setLogSource(entry.getLogSource());
            p.setLevel(entry.getLevel());
            p.setCategory(entry.getCategory());
            p.setFirstSeen(entry.getTimestamp());
            return p;
        });
        
        logPattern.incrementOccurrence();
        logPattern.setLastSeen(entry.getTimestamp());
        logPattern.addExample(entry.getMessage());
        
        // Enregistrer le timestamp pour calcul de fréquence
        List<Instant> timestamps = patternTimestamps.computeIfAbsent(pattern, k -> new ArrayList<>());
        timestamps.add(entry.getTimestamp());
        
        // Calculer la fréquence
        updateFrequency(logPattern, timestamps);
        
        // Détecter si le pattern est récurrent ou périodique
        detectRecurrence(logPattern, timestamps);
    }

    /**
     * Extrait un pattern normalisé du message
     * Remplace les nombres, IPs, UUIDs, etc. par des placeholders
     */
    private String extractPattern(String message) {
        String pattern = message;
        
        // Remplacer les nombres
        pattern = pattern.replaceAll("\\b\\d+\\b", "<NUM>");
        
        // Remplacer les IPs
        pattern = pattern.replaceAll("\\b(?:\\d{1,3}\\.){3}\\d{1,3}\\b", "<IP>");
        
        // Remplacer les UUIDs
        pattern = pattern.replaceAll("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}", "<UUID>");
        
        // Remplacer les chemins de fichiers
        pattern = pattern.replaceAll("[A-Za-z]:\\\\[^\\s]+", "<PATH>");
        pattern = pattern.replaceAll("/[^\\s]+", "<PATH>");
        
        // Remplacer les timestamps
        pattern = pattern.replaceAll("\\d{4}-\\d{2}-\\d{2}[T\\s]\\d{2}:\\d{2}:\\d{2}", "<TIMESTAMP>");
        
        // Remplacer les emails
        pattern = pattern.replaceAll("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}", "<EMAIL>");
        
        return pattern;
    }

    /**
     * Met à jour la fréquence d'un pattern
     */
    private void updateFrequency(LogPattern pattern, List<Instant> timestamps) {
        if (timestamps.size() < 2) return;
        
        // Nettoyer les vieux timestamps (garder dernière heure)
        Instant cutoff = Instant.now().minus(Duration.ofHours(1));
        timestamps.removeIf(ts -> ts.isBefore(cutoff));
        
        if (timestamps.isEmpty()) return;
        
        // Calculer la fréquence (occurrences par minute)
        Instant first = timestamps.get(0);
        Instant last = timestamps.get(timestamps.size() - 1);
        long minutes = Duration.between(first, last).toMinutes();
        
        if (minutes > 0) {
            double frequency = (double) timestamps.size() / minutes;
            pattern.setFrequency(frequency);
        }
    }

    /**
     * Détecte si un pattern est récurrent ou périodique
     */
    private void detectRecurrence(LogPattern pattern, List<Instant> timestamps) {
        if (timestamps.size() < MIN_OCCURRENCES) return;
        
        pattern.setRecurring(true);
        
        // Calculer le temps moyen entre occurrences
        if (timestamps.size() >= 2) {
            List<Long> intervals = new ArrayList<>();
            for (int i = 1; i < timestamps.size(); i++) {
                long interval = Duration.between(timestamps.get(i - 1), timestamps.get(i)).getSeconds();
                intervals.add(interval);
            }
            
            double avgInterval = intervals.stream().mapToLong(Long::longValue).average().orElse(0);
            pattern.setAverageTimeBetweenOccurrences(avgInterval);
            
            // Détecter si périodique (variance faible)
            if (intervals.size() >= 3) {
                double variance = calculateVariance(intervals, avgInterval);
                // Si variance < 20% de la moyenne, considérer comme périodique
                pattern.setPeriodic(variance < (avgInterval * 0.2));
            }
        }
    }

    /**
     * Calcule la variance
     */
    private double calculateVariance(List<Long> values, double mean) {
        double sumSquaredDiff = values.stream()
            .mapToDouble(v -> Math.pow(v - mean, 2))
            .sum();
        return Math.sqrt(sumSquaredDiff / values.size());
    }

    /**
     * Récupère tous les patterns détectés
     */
    public List<LogPattern> getDetectedPatterns() {
        return new ArrayList<>(patterns.values());
    }

    /**
     * Récupère les patterns les plus fréquents
     */
    public List<LogPattern> getTopPatterns(int limit) {
        return patterns.values().stream()
            .filter(p -> p.getOccurrenceCount() >= MIN_OCCURRENCES)
            .sorted((p1, p2) -> Long.compare(p2.getOccurrenceCount(), p1.getOccurrenceCount()))
            .limit(limit)
            .toList();
    }

    /**
     * Récupère les patterns périodiques
     */
    public List<LogPattern> getPeriodicPatterns() {
        return patterns.values().stream()
            .filter(LogPattern::isPeriodic)
            .toList();
    }
}

