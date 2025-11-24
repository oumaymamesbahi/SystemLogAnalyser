package com.loganalyzer.parser;

import com.loganalyzer.model.LogEntry;
import com.loganalyzer.model.LogLevel;
import org.json.JSONObject;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.UUID;

/**
 * Parser intelligent pour convertir les logs JSON enrichis (de Logstash) en objets LogEntry
 */
public class LogParser {

    /**
     * Parse un message JSON provenant de Kafka (enrichi par Logstash)
     */
    public LogEntry parseFromJson(String jsonString) {
        try {
            // DEBUG: Afficher le JSON reçu
            System.out.println("DEBUG - JSON reçu: " + jsonString);
            
            JSONObject json = new JSONObject(jsonString);
            LogEntry entry = new LogEntry();

            // ID unique
            entry.setId(UUID.randomUUID().toString());
            
            // DEBUG: Afficher les champs disponibles
            System.out.println("DEBUG - Champs JSON: " + json.keySet());

            // Timestamp
            if (json.has("@timestamp")) {
                entry.setTimestamp(parseTimestamp(json.getString("@timestamp")));
            }

            // Messages
            if (json.has("raw_message")) {
                entry.setRawMessage(json.getString("raw_message"));
            }
            if (json.has("msg")) {
                entry.setMessage(json.getString("msg"));
            } else if (json.has("message")) {
                entry.setMessage(json.getString("message"));
            }

            // Source et type
            if (json.has("log_source")) {
                entry.setLogSource(json.getString("log_source"));
            }
            if (json.has("log_type")) {
                entry.setLogType(json.getString("log_type"));
            }

            // Hostname
            if (json.has("hostname")) {
                entry.setHostname(json.getString("hostname"));
            } else if (json.has("host") && json.get("host") instanceof JSONObject) {
                JSONObject host = json.getJSONObject("host");
                if (host.has("name")) {
                    entry.setHostname(host.getString("name"));
                }
            }

            // Niveau et sévérité
            if (json.has("level")) {
                String levelStr = json.getString("level");
                entry.setLevel(LogLevel.fromString(levelStr));
            }
            if (json.has("severity")) {
                entry.setSeverity(json.getInt("severity"));
            } else if (entry.getLevel() != null) {
                entry.setSeverity(entry.getLevel().getSeverity());
            }

            // Identifiants utilisateur
            if (json.has("user_id")) {
                entry.setUserId(json.getInt("user_id"));
            }
            if (json.has("username")) {
                entry.setUsername(json.getString("username"));
            }
            if (json.has("session_id")) {
                entry.setSessionId(json.getString("session_id"));
            }
            if (json.has("ip_address")) {
                entry.setIpAddress(json.getString("ip_address"));
            }

            // Enrichissement
            if (json.has("entity")) {
                entry.setEntity(json.getString("entity"));
            }
            if (json.has("role")) {
                entry.setRole(json.getString("role"));
            }
            if (json.has("action")) {
                entry.setAction(json.getString("action"));
            }
            if (json.has("category")) {
                entry.setCategory(json.getString("category"));
            }

            // Web server fields
            if (json.has("http_method")) {
                entry.setHttpMethod(json.getString("http_method"));
            }
            if (json.has("request")) {
                entry.setRequestPath(json.getString("request"));
            }
            if (json.has("response_code")) {
                entry.setResponseCode(json.getInt("response_code"));
            }
            if (json.has("time_taken")) {
                entry.setResponseTime(json.getLong("time_taken"));
            }
            if (json.has("user_agent")) {
                entry.setUserAgent(json.getString("user_agent"));
            }

            // Database fields
            if (json.has("query_type")) {
                entry.setQueryType(json.getString("query_type"));
            }
            if (json.has("query_duration")) {
                entry.setQueryDuration(json.getLong("query_duration"));
            }

            // Security
            if (json.has("security_event")) {
                entry.setSecurityEvent(json.getBoolean("security_event"));
            }
            if (json.has("event_id")) {
                entry.setEventId(json.getString("event_id"));
            }

            // Tags
            if (json.has("tags")) {
                org.json.JSONArray tagsArray = json.getJSONArray("tags");
                for (int i = 0; i < tagsArray.length(); i++) {
                    entry.addTag(tagsArray.getString(i));
                }
            }

            // Processing timestamp
            if (json.has("processing_timestamp")) {
                entry.setProcessingTimestamp(parseTimestamp(json.getString("processing_timestamp")));
            }

            return entry;

        } catch (Exception e) {
            System.err.println("Error parsing log JSON: " + e.getMessage());
            return createErrorEntry(jsonString, e);
        }
    }

    /**
     * Parse un timestamp ISO8601
     */
    private Instant parseTimestamp(String timestamp) {
        try {
            return Instant.parse(timestamp);
        } catch (DateTimeParseException e) {
            // Fallback: essayer d'autres formats
            try {
                return Instant.from(DateTimeFormatter.ISO_DATE_TIME.parse(timestamp));
            } catch (Exception ex) {
                return Instant.now();
            }
        }
    }

    /**
     * Crée une entrée d'erreur en cas d'échec de parsing
     */
    private LogEntry createErrorEntry(String originalMessage, Exception error) {
        LogEntry entry = new LogEntry();
        entry.setId(UUID.randomUUID().toString());
        entry.setTimestamp(Instant.now());
        entry.setRawMessage(originalMessage);
        entry.setMessage("Failed to parse log: " + error.getMessage());
        entry.setLevel(LogLevel.ERROR);
        entry.setSeverity(4);
        entry.setLogSource("parser");
        entry.setCategory("parsing_error");
        entry.addTag("parse_failed");
        return entry;
    }
}

