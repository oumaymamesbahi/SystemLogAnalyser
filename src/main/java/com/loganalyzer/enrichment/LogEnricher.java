package com.loganalyzer.enrichment;

import com.loganalyzer.model.LogEntry;
import com.loganalyzer.model.LogLevel;

/**
 * Enrichisseur de logs - ajoute des métadonnées et du contexte supplémentaire
 */
public class LogEnricher {

    /**
     * Enrichit une entrée de log avec des métadonnées supplémentaires
     */
    public void enrich(LogEntry entry) {
        if (entry == null) return;
        
        // Enrichissement basé sur le niveau
        enrichByLevel(entry);
        
        // Enrichissement basé sur la catégorie
        enrichByCategory(entry);
        
        // Enrichissement de sécurité
        enrichSecurity(entry);
        
        // Enrichissement de performance
        enrichPerformance(entry);
        
        // Détection de patterns critiques
        detectCriticalPatterns(entry);
    }

    /**
     * Enrichissement basé sur le niveau de log
     */
    private void enrichByLevel(LogEntry entry) {
        if (entry.getLevel() == null) return;
        
        switch (entry.getLevel()) {
            case ERROR:
            case FATAL:
                entry.addTag("requires_attention");
                entry.addField("priority", "high");
                break;
            case WARN:
                entry.addField("priority", "medium");
                break;
            case INFO:
                entry.addField("priority", "low");
                break;
            default:
                entry.addField("priority", "normal");
        }
    }

    /**
     * Enrichissement basé sur la catégorie
     */
    private void enrichByCategory(LogEntry entry) {
        String category = entry.getCategory();
        if (category == null) return;
        
        switch (category) {
            case "security_threat":
                entry.addTag("security_critical");
                entry.addField("requires_investigation", true);
                entry.addField("alert_team", "security");
                break;
                
            case "performance":
                entry.addField("alert_team", "operations");
                if (entry.getResponseTime() != null && entry.getResponseTime() > 5000) {
                    entry.addTag("slow_response");
                }
                break;
                
            case "authentication":
                entry.addField("alert_team", "security");
                if (entry.getAction() != null && entry.getAction().equals("failed")) {
                    entry.addTag("auth_failure");
                }
                break;
                
            case "access_control":
                entry.addField("alert_team", "security");
                break;
                
            case "system_error":
                entry.addField("alert_team", "operations");
                entry.addTag("system_issue");
                break;
                
            case "database":
                entry.addField("alert_team", "database");
                break;
        }
    }

    /**
     * Enrichissement de sécurité
     */
    private void enrichSecurity(LogEntry entry) {
        String message = entry.getMessage();
        if (message == null) return;
        
        String lowerMsg = message.toLowerCase();
        
        // Détection d'attaques potentielles
        if (lowerMsg.contains("sql injection") || lowerMsg.contains("' or '1'='1")) {
            entry.addTag("sql_injection_attempt");
            entry.setSecurityEvent(true);
            entry.addField("threat_level", "critical");
        }
        
        if (lowerMsg.contains("xss") || lowerMsg.contains("<script>")) {
            entry.addTag("xss_attempt");
            entry.setSecurityEvent(true);
            entry.addField("threat_level", "high");
        }
        
        if (lowerMsg.contains("brute force") || lowerMsg.contains("multiple failed")) {
            entry.addTag("brute_force_attempt");
            entry.setSecurityEvent(true);
            entry.addField("threat_level", "high");
        }
        
        // Détection d'accès non autorisé
        if (lowerMsg.contains("unauthorized") || lowerMsg.contains("forbidden") || 
            lowerMsg.contains("access denied")) {
            entry.addTag("unauthorized_access");
            entry.addField("threat_level", "medium");
        }
    }

    /**
     * Enrichissement de performance
     */
    private void enrichPerformance(LogEntry entry) {
        Long responseTime = entry.getResponseTime();
        if (responseTime == null) return;
        
        // Catégorisation de la performance
        if (responseTime < 100) {
            entry.addField("performance_category", "excellent");
        } else if (responseTime < 500) {
            entry.addField("performance_category", "good");
        } else if (responseTime < 1000) {
            entry.addField("performance_category", "acceptable");
        } else if (responseTime < 5000) {
            entry.addField("performance_category", "slow");
            entry.addTag("performance_issue");
        } else {
            entry.addField("performance_category", "critical");
            entry.addTag("performance_critical");
        }
    }

    /**
     * Détection de patterns critiques dans le message
     */
    private void detectCriticalPatterns(LogEntry entry) {
        String message = entry.getMessage();
        if (message == null) return;
        
        String lowerMsg = message.toLowerCase();
        
        // Patterns critiques
        String[] criticalPatterns = {
            "out of memory", "memory leak", "stack overflow",
            "deadlock", "timeout", "connection refused",
            "database down", "service unavailable", "crash",
            "fatal error", "critical failure", "emergency"
        };
        
        for (String pattern : criticalPatterns) {
            if (lowerMsg.contains(pattern)) {
                entry.addTag("critical_pattern_detected");
                entry.addField("detected_pattern", pattern);
                entry.addField("requires_immediate_action", true);
                break;
            }
        }
    }
}

