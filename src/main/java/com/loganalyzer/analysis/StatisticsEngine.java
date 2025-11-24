package com.loganalyzer.analysis;

import com.loganalyzer.model.LogEntry;
import com.loganalyzer.model.LogLevel;
import com.loganalyzer.model.LogStatistics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;

/**
 * Moteur de calcul de statistiques sur les logs
 */
public class StatisticsEngine {
    private static final Logger logger = LoggerFactory.getLogger(StatisticsEngine.class);
    
    private LogStatistics currentStats;
    private Instant windowStart;

    public StatisticsEngine() {
        this.currentStats = new LogStatistics("realtime");
        this.windowStart = Instant.now();
    }

    /**
     * Traite une entrée de log et met à jour les statistiques
     */
    public void process(LogEntry entry) {
        if (entry == null) return;
        
        // Incrémenter le total
        currentStats.incrementTotal();
        
        // Statistiques par niveau
        if (entry.getLevel() != null) {
            currentStats.incrementLevel(entry.getLevel());
        }
        
        // Statistiques par source
        if (entry.getLogSource() != null) {
            currentStats.incrementSource(entry.getLogSource());
        }
        
        // Statistiques par catégorie
        if (entry.getCategory() != null) {
            currentStats.incrementCategory(entry.getCategory());
        }
        
        // Top erreurs
        if (entry.getLevel() == LogLevel.ERROR || entry.getLevel() == LogLevel.FATAL) {
            if (entry.getMessage() != null) {
                currentStats.addError(entry.getMessage());
            }
        }
        
        // Top utilisateurs
        if (entry.getUsername() != null) {
            currentStats.addUser(entry.getUsername());
        }
        
        // Top IPs
        if (entry.getIpAddress() != null) {
            currentStats.addIpAddress(entry.getIpAddress());
        }
        
        // Statistiques de performance
        if (entry.getResponseTime() != null) {
            currentStats.addResponseTime(entry.getResponseTime());
        }
        
        // Statistiques de sécurité
        if (entry.getTags().contains("failed_login")) {
            currentStats.getFailedLoginAttempts().incrementAndGet();
        }
        
        if (entry.isSecurityEvent() || entry.getTags().contains("security_event")) {
            currentStats.getSecurityEvents().incrementAndGet();
        }
        
        if (entry.getTags().contains("unauthorized_access") || 
            (entry.getAction() != null && entry.getAction().equals("denied"))) {
            currentStats.getAccessDeniedEvents().incrementAndGet();
        }
    }

    /**
     * Récupère les statistiques actuelles
     */
    public LogStatistics getCurrentStatistics() {
        currentStats.setEndTime(Instant.now());
        return currentStats;
    }

    /**
     * Réinitialise les statistiques
     */
    public void reset() {
        this.currentStats = new LogStatistics("realtime");
        this.windowStart = Instant.now();
        logger.info("Statistics reset");
    }

    /**
     * Récupère un résumé textuel des statistiques
     */
    public String getSummary() {
        LogStatistics stats = getCurrentStatistics();
        
        StringBuilder sb = new StringBuilder();
        sb.append("=== LOG STATISTICS ===\n");
        sb.append(String.format("Total Logs: %d\n", stats.getTotalLogs().get()));
        sb.append(String.format("Time Window: %s to %s\n", stats.getStartTime(), stats.getEndTime()));
        sb.append("\n--- By Level ---\n");
        for (LogLevel level : LogLevel.values()) {
            long count = stats.getCount(level);
            if (count > 0) {
                sb.append(String.format("  %s: %d\n", level, count));
            }
        }
        
        sb.append("\n--- By Source ---\n");
        stats.getCountBySource().forEach((source, count) -> 
            sb.append(String.format("  %s: %d\n", source, count.get()))
        );
        
        sb.append("\n--- Security ---\n");
        sb.append(String.format("  Failed Logins: %d\n", stats.getFailedLoginAttempts().get()));
        sb.append(String.format("  Security Events: %d\n", stats.getSecurityEvents().get()));
        sb.append(String.format("  Access Denied: %d\n", stats.getAccessDeniedEvents().get()));
        
        if (stats.getMinResponseTime() != null) {
            sb.append("\n--- Performance ---\n");
            sb.append(String.format("  Avg Response Time: %.2f ms\n", stats.getAverageResponseTime()));
            sb.append(String.format("  Min Response Time: %d ms\n", stats.getMinResponseTime()));
            sb.append(String.format("  Max Response Time: %d ms\n", stats.getMaxResponseTime()));
        }
        
        return sb.toString();
    }
}

