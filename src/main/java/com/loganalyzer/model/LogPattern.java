package com.loganalyzer.model;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Modèle représentant un pattern récurrent détecté dans les logs
 */
public class LogPattern {
    private String id;
    private String pattern;
    private String description;
    private long occurrenceCount;
    private Instant firstSeen;
    private Instant lastSeen;
    
    // Fréquence
    private double frequency;  // occurrences par minute
    private String timeWindow;
    
    // Contexte
    private String logSource;
    private LogLevel level;
    private String category;
    
    // Exemples
    private Map<String, Integer> exampleMessages;  // message -> count
    
    // Statistiques
    private double averageTimeBetweenOccurrences;  // en secondes
    private boolean isRecurring;
    private boolean isPeriodic;

    public LogPattern() {
        this.exampleMessages = new HashMap<>();
        this.firstSeen = Instant.now();
        this.lastSeen = Instant.now();
    }

    public LogPattern(String pattern) {
        this();
        this.pattern = pattern;
    }

    // Getters et Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPattern() { return pattern; }
    public void setPattern(String pattern) { this.pattern = pattern; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public long getOccurrenceCount() { return occurrenceCount; }
    public void setOccurrenceCount(long occurrenceCount) { this.occurrenceCount = occurrenceCount; }
    public void incrementOccurrence() { this.occurrenceCount++; }

    public Instant getFirstSeen() { return firstSeen; }
    public void setFirstSeen(Instant firstSeen) { this.firstSeen = firstSeen; }

    public Instant getLastSeen() { return lastSeen; }
    public void setLastSeen(Instant lastSeen) { this.lastSeen = lastSeen; }

    public double getFrequency() { return frequency; }
    public void setFrequency(double frequency) { this.frequency = frequency; }

    public String getTimeWindow() { return timeWindow; }
    public void setTimeWindow(String timeWindow) { this.timeWindow = timeWindow; }

    public String getLogSource() { return logSource; }
    public void setLogSource(String logSource) { this.logSource = logSource; }

    public LogLevel getLevel() { return level; }
    public void setLevel(LogLevel level) { this.level = level; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Map<String, Integer> getExampleMessages() { return exampleMessages; }
    public void setExampleMessages(Map<String, Integer> exampleMessages) { 
        this.exampleMessages = exampleMessages; 
    }
    public void addExample(String message) {
        exampleMessages.put(message, exampleMessages.getOrDefault(message, 0) + 1);
    }

    public double getAverageTimeBetweenOccurrences() { return averageTimeBetweenOccurrences; }
    public void setAverageTimeBetweenOccurrences(double averageTimeBetweenOccurrences) { 
        this.averageTimeBetweenOccurrences = averageTimeBetweenOccurrences; 
    }

    public boolean isRecurring() { return isRecurring; }
    public void setRecurring(boolean recurring) { isRecurring = recurring; }

    public boolean isPeriodic() { return isPeriodic; }
    public void setPeriodic(boolean periodic) { isPeriodic = periodic; }

    @Override
    public String toString() {
        return String.format("LogPattern{pattern='%s', count=%d, frequency=%.2f/min}", 
            pattern, occurrenceCount, frequency);
    }
}

