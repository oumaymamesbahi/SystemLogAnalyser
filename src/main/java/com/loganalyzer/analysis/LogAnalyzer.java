package com.loganalyzer.analysis;

import com.loganalyzer.model.Anomaly;
import com.loganalyzer.model.LogEntry;
import com.loganalyzer.model.LogPattern;
import com.loganalyzer.model.LogStatistics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Analyseur principal qui coordonne toutes les analyses
 */
public class LogAnalyzer {
    private static final Logger logger = LoggerFactory.getLogger(LogAnalyzer.class);

    private final AnomalyDetector anomalyDetector;
    private final PatternAnalyzer patternAnalyzer;
    private final StatisticsEngine statisticsEngine;
    private final SecurityAnalyzer securityAnalyzer;

    private final List<Consumer<Anomaly>> anomalyListeners;
    private final List<Consumer<LogStatistics>> statisticsListeners;

    public LogAnalyzer() {
        this.anomalyDetector = new AnomalyDetector();
        this.patternAnalyzer = new PatternAnalyzer();
        this.statisticsEngine = new StatisticsEngine();
        this.securityAnalyzer = new SecurityAnalyzer();

        this.anomalyListeners = new CopyOnWriteArrayList<>();
        this.statisticsListeners = new CopyOnWriteArrayList<>();

        // Connecter les détecteurs d'anomalies aux listeners
        anomalyDetector.addAnomalyListener(this::notifyAnomalyListeners);
        securityAnalyzer.addAnomalyListener(this::notifyAnomalyListeners);

        logger.info("LogAnalyzer initialized");
    }

    /**
     * Analyse une entrée de log
     */
    public void analyze(LogEntry entry) {
        if (entry == null) return;

        try {
            // Mise à jour des statistiques
            statisticsEngine.process(entry);

            // Détection d'anomalies
            anomalyDetector.analyze(entry);

            // Analyse de patterns
            patternAnalyzer.analyze(entry);

            // Analyse de sécurité
            securityAnalyzer.analyze(entry);

        // Notifier les listeners de statistiques
        notifyStatisticsListeners();

        } catch (Exception e) {
            logger.error("Error analyzing log entry: {}", e.getMessage(), e);
        }
    }

    /**
     * Récupère les statistiques actuelles
     */
    public LogStatistics getCurrentStatistics() {
        return statisticsEngine.getCurrentStatistics();
    }

    /**
     * Récupère toutes les anomalies détectées
     */
    public List<Anomaly> getDetectedAnomalies() {
        List<Anomaly> allAnomalies = new ArrayList<>();
        allAnomalies.addAll(anomalyDetector.getDetectedAnomalies());
        allAnomalies.addAll(securityAnalyzer.getDetectedAnomalies());
        return allAnomalies;
    }

    /**
     * Récupère les patterns détectés
     */
    public List<LogPattern> getDetectedPatterns() {
        return patternAnalyzer.getDetectedPatterns();
    }

    /**
     * Ajoute un listener pour les anomalies
     */
    public void addAnomalyListener(Consumer<Anomaly> listener) {
        anomalyListeners.add(listener);
    }

    /**
     * Ajoute un listener pour les statistiques
     */
    public void addStatisticsListener(Consumer<LogStatistics> listener) {
        statisticsListeners.add(listener);
    }

    /**
     * Notifie tous les listeners d'anomalie
     */
    private void notifyAnomalyListeners(Anomaly anomaly) {
        for (Consumer<Anomaly> listener : anomalyListeners) {
            try {
                listener.accept(anomaly);
            } catch (Exception e) {
                logger.error("Error notifying anomaly listener: {}", e.getMessage(), e);
            }
        }
    }

    /**
     * Notifie tous les listeners de statistiques
     */
    private void notifyStatisticsListeners() {
        LogStatistics stats = getCurrentStatistics();
        for (Consumer<LogStatistics> listener : statisticsListeners) {
            try {
                listener.accept(stats);
            } catch (Exception e) {
                logger.error("Error notifying statistics listener: {}", e.getMessage(), e);
            }
        }
    }


    /**
     * Réinitialise les statistiques
     */
    public void resetStatistics() {
        statisticsEngine.reset();
        logger.info("Statistics reset");
    }

    /**
     * Obtient un résumé de l'analyse
     */
    public String getSummary() {
        LogStatistics stats = getCurrentStatistics();
        List<Anomaly> anomalies = getDetectedAnomalies();
        List<LogPattern> patterns = getDetectedPatterns();

        return String.format(
            "Analysis Summary:\n" +
            "  Total Logs: %d\n" +
            "  Errors: %d\n" +
            "  Warnings: %d\n" +
            "  Anomalies Detected: %d\n" +
            "  Patterns Found: %d\n" +
            "  Security Events: %d",
            stats.getTotalLogs().get(),
            stats.getCount(com.loganalyzer.model.LogLevel.ERROR),
            stats.getCount(com.loganalyzer.model.LogLevel.WARN),
            anomalies.size(),
            patterns.size(),
            stats.getSecurityEvents().get()
        );
    }
}

