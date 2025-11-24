package com.loganalyzer.model;

import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Modèle représentant une entrée de log enrichie
 * Correspond aux logs traités par Logstash
 */
public class LogEntry {
    // Champs de base
    private String id;
    private Instant timestamp;
    private String rawMessage;
    private String message;

    // Métadonnées de source
    private String logSource;      // application, web_server, database, system, security, errors
    private String logType;        // custom, access, db_log, windows_event, audit, error_log
    private String hostname;

    // Niveau et sévérité
    private LogLevel level;
    private int severity;          // 0=unknown, 1=debug, 2=info, 3=warn, 4=error, 5=fatal

    // Informations extraites
    private Integer userId;
    private String username;
    private String sessionId;
    private String ipAddress;

    // Enrichissement
    private String entity;         // user, group
    private String role;           // admin, superuser
    private String action;         // login, logout, failed, denied
    private String category;       // security_threat, performance, authentication, etc.

    // Web server specific
    private String httpMethod;
    private String requestPath;
    private Integer responseCode;
    private Long responseTime;
    private String userAgent;

    // Database specific
    private String queryType;
    private Long queryDuration;

    // Sécurité
    private boolean securityEvent;
    private String eventId;

    // Tags et flags
    private Set<String> tags;
    private Map<String, Object> additionalFields;

    // Timestamps de traitement
    private Instant processingTimestamp;
    private Instant ingestionTimestamp;

    public LogEntry() {
        this.tags = new HashSet<>();
        this.additionalFields = new HashMap<>();
        this.ingestionTimestamp = Instant.now();
    }

    // Getters et Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }

    public String getRawMessage() { return rawMessage; }
    public void setRawMessage(String rawMessage) { this.rawMessage = rawMessage; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getLogSource() { return logSource; }
    public void setLogSource(String logSource) { this.logSource = logSource; }

    public String getLogType() { return logType; }
    public void setLogType(String logType) { this.logType = logType; }

    public String getHostname() { return hostname; }
    public void setHostname(String hostname) { this.hostname = hostname; }

    public LogLevel getLevel() { return level; }
    public void setLevel(LogLevel level) { this.level = level; }

    public int getSeverity() { return severity; }
    public void setSeverity(int severity) { this.severity = severity; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }

    public String getEntity() { return entity; }
    public void setEntity(String entity) { this.entity = entity; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getHttpMethod() { return httpMethod; }
    public void setHttpMethod(String httpMethod) { this.httpMethod = httpMethod; }

    public String getRequestPath() { return requestPath; }
    public void setRequestPath(String requestPath) { this.requestPath = requestPath; }

    public Integer getResponseCode() { return responseCode; }
    public void setResponseCode(Integer responseCode) { this.responseCode = responseCode; }

    public Long getResponseTime() { return responseTime; }
    public void setResponseTime(Long responseTime) { this.responseTime = responseTime; }

    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }

    public String getQueryType() { return queryType; }
    public void setQueryType(String queryType) { this.queryType = queryType; }

    public Long getQueryDuration() { return queryDuration; }
    public void setQueryDuration(Long queryDuration) { this.queryDuration = queryDuration; }

    public boolean isSecurityEvent() { return securityEvent; }
    public void setSecurityEvent(boolean securityEvent) { this.securityEvent = securityEvent; }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public Set<String> getTags() { return tags; }
    public void setTags(Set<String> tags) { this.tags = tags; }
    public void addTag(String tag) { this.tags.add(tag); }

    public Map<String, Object> getAdditionalFields() { return additionalFields; }
    public void setAdditionalFields(Map<String, Object> additionalFields) {
        this.additionalFields = additionalFields;
    }
    public void addField(String key, Object value) {
        this.additionalFields.put(key, value);
    }

    public Instant getProcessingTimestamp() { return processingTimestamp; }
    public void setProcessingTimestamp(Instant processingTimestamp) {
        this.processingTimestamp = processingTimestamp;
    }

    public Instant getIngestionTimestamp() { return ingestionTimestamp; }
    public void setIngestionTimestamp(Instant ingestionTimestamp) {
        this.ingestionTimestamp = ingestionTimestamp;
    }

    @Override
    public String toString() {
        return String.format("LogEntry{timestamp=%s, level=%s, source=%s, message='%s'}",
            timestamp, level, logSource, message);
    }
}
