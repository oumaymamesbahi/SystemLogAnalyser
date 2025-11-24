package com.loganalyzer.model;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Modèle pour les statistiques agrégées des logs
 */
public class LogStatistics {
    private Instant startTime;
    private Instant endTime;
    private String timeWindow;  // "1min", "5min", "1hour", "1day"
    
    // Compteurs par niveau
    private Map<LogLevel, AtomicLong> countByLevel;
    
    // Compteurs par source
    private Map<String, AtomicLong> countBySource;
    
    // Compteurs par catégorie
    private Map<String, AtomicLong> countByCategory;
    
    // Top erreurs (message -> count)
    private Map<String, AtomicLong> topErrors;
    
    // Top utilisateurs actifs
    private Map<String, AtomicLong> topUsers;
    
    // Top IP addresses
    private Map<String, AtomicLong> topIpAddresses;
    
    // Statistiques de performance
    private AtomicLong totalResponseTime;
    private AtomicLong responseTimeCount;
    private Long minResponseTime;
    private Long maxResponseTime;
    
    // Compteurs de sécurité
    private AtomicLong failedLoginAttempts;
    private AtomicLong securityEvents;
    private AtomicLong accessDeniedEvents;
    
    // Total
    private AtomicLong totalLogs;

    public LogStatistics(String timeWindow) {
        this.timeWindow = timeWindow;
        this.startTime = Instant.now();
        this.countByLevel = new ConcurrentHashMap<>();
        this.countBySource = new ConcurrentHashMap<>();
        this.countByCategory = new ConcurrentHashMap<>();
        this.topErrors = new ConcurrentHashMap<>();
        this.topUsers = new ConcurrentHashMap<>();
        this.topIpAddresses = new ConcurrentHashMap<>();
        this.totalResponseTime = new AtomicLong(0);
        this.responseTimeCount = new AtomicLong(0);
        this.failedLoginAttempts = new AtomicLong(0);
        this.securityEvents = new AtomicLong(0);
        this.accessDeniedEvents = new AtomicLong(0);
        this.totalLogs = new AtomicLong(0);
        
        // Initialiser les compteurs par niveau
        for (LogLevel level : LogLevel.values()) {
            countByLevel.put(level, new AtomicLong(0));
        }
    }

    public void incrementLevel(LogLevel level) {
        countByLevel.computeIfAbsent(level, k -> new AtomicLong(0)).incrementAndGet();
    }

    public void incrementSource(String source) {
        countBySource.computeIfAbsent(source, k -> new AtomicLong(0)).incrementAndGet();
    }

    public void incrementCategory(String category) {
        countByCategory.computeIfAbsent(category, k -> new AtomicLong(0)).incrementAndGet();
    }

    public void addError(String errorMessage) {
        topErrors.computeIfAbsent(errorMessage, k -> new AtomicLong(0)).incrementAndGet();
    }

    public void addUser(String username) {
        if (username != null && !username.isEmpty()) {
            topUsers.computeIfAbsent(username, k -> new AtomicLong(0)).incrementAndGet();
        }
    }

    public void addIpAddress(String ip) {
        if (ip != null && !ip.isEmpty()) {
            topIpAddresses.computeIfAbsent(ip, k -> new AtomicLong(0)).incrementAndGet();
        }
    }

    public void addResponseTime(long responseTime) {
        totalResponseTime.addAndGet(responseTime);
        responseTimeCount.incrementAndGet();
        
        if (minResponseTime == null || responseTime < minResponseTime) {
            minResponseTime = responseTime;
        }
        if (maxResponseTime == null || responseTime > maxResponseTime) {
            maxResponseTime = responseTime;
        }
    }

    public double getAverageResponseTime() {
        long count = responseTimeCount.get();
        return count > 0 ? (double) totalResponseTime.get() / count : 0.0;
    }

    public void incrementTotal() {
        totalLogs.incrementAndGet();
    }

    // Getters
    public Instant getStartTime() { return startTime; }
    public Instant getEndTime() { return endTime; }
    public void setEndTime(Instant endTime) { this.endTime = endTime; }
    
    public String getTimeWindow() { return timeWindow; }
    public Map<LogLevel, AtomicLong> getCountByLevel() { return countByLevel; }
    public Map<String, AtomicLong> getCountBySource() { return countBySource; }
    public Map<String, AtomicLong> getCountByCategory() { return countByCategory; }
    public Map<String, AtomicLong> getTopErrors() { return topErrors; }
    public Map<String, AtomicLong> getTopUsers() { return topUsers; }
    public Map<String, AtomicLong> getTopIpAddresses() { return topIpAddresses; }
    
    public Long getMinResponseTime() { return minResponseTime; }
    public Long getMaxResponseTime() { return maxResponseTime; }
    
    public AtomicLong getFailedLoginAttempts() { return failedLoginAttempts; }
    public AtomicLong getSecurityEvents() { return securityEvents; }
    public AtomicLong getAccessDeniedEvents() { return accessDeniedEvents; }
    public AtomicLong getTotalLogs() { return totalLogs; }

    public long getCount(LogLevel level) {
        return countByLevel.getOrDefault(level, new AtomicLong(0)).get();
    }

    @Override
    public String toString() {
        return String.format("LogStatistics{window=%s, total=%d, errors=%d, warnings=%d}", 
            timeWindow, totalLogs.get(), getCount(LogLevel.ERROR), getCount(LogLevel.WARN));
    }
}

