package com.loganalyzer.model;

/**
 * Énumération des niveaux de log standardisés
 */
public enum LogLevel {
    UNKNOWN(0, "unknown"),
    DEBUG(1, "debug"),
    INFO(2, "info"),
    WARN(3, "warn"),
    ERROR(4, "error"),
    FATAL(5, "fatal");

    private final int severity;
    private final String name;

    LogLevel(int severity, String name) {
        this.severity = severity;
        this.name = name;
    }

    public int getSeverity() {
        return severity;
    }

    public String getName() {
        return name;
    }

    /**
     * Convertit une chaîne en LogLevel
     */
    public static LogLevel fromString(String level) {
        if (level == null) {
            return UNKNOWN;
        }
        
        String normalized = level.toLowerCase().trim();
        
        switch (normalized) {
            case "debug":
            case "trace":
            case "verbose":
                return DEBUG;
            case "info":
            case "information":
                return INFO;
            case "warn":
            case "warning":
                return WARN;
            case "error":
            case "err":
            case "critical":
                return ERROR;
            case "fatal":
            case "emergency":
            case "alert":
                return FATAL;
            default:
                return UNKNOWN;
        }
    }

    @Override
    public String toString() {
        return name;
    }
}

