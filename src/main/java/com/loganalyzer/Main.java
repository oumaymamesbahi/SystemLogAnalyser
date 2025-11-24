package com.loganalyzer;

import com.loganalyzer.analysis.LogAnalyzer;
import com.loganalyzer.kafka.LogConsumer;
import com.loganalyzer.model.Anomaly;
import com.loganalyzer.model.LogEntry;
import com.loganalyzer.model.LogPattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Point d'entrée principal du système d'analyse intelligente de logs
 */
public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);
    private static final String KAFKA_BOOTSTRAP_SERVERS = "localhost:9093";
    private static final String CONSUMER_GROUP_ID = "log-analyzer-group";
    private static final String KAFKA_TOPIC = "enriched-logs";

    public static void main(String[] args) {
        logger.info("╔════════════════════════════════════════════════════════════╗");
        logger.info("║   Système d'Analyse Intelligente de Logs - DÉMARRAGE      ║");
        logger.info("╚════════════════════════════════════════════════════════════╝");

        // Créer l'analyseur principal
        LogAnalyzer analyzer = new LogAnalyzer();

        // Ajouter un listener pour les anomalies détectées
        analyzer.addAnomalyListener(anomaly -> {
            System.out.println("\n" + "=".repeat(70));
            System.out.println("🚨 ANOMALIE DÉTECTÉE !");
            System.out.println("=".repeat(70));
            System.out.println("Type        : " + anomaly.getType());
            System.out.println("Sévérité    : " + anomaly.getSeverity());
            System.out.println("Score       : " + String.format("%.2f", anomaly.getScore()));
            System.out.println("Description : " + anomaly.getDescription());
            if (anomaly.getAffectedUser() != null) {
                System.out.println("Utilisateur : " + anomaly.getAffectedUser());
            }
            if (anomaly.getAffectedIp() != null) {
                System.out.println("IP          : " + anomaly.getAffectedIp());
            }
            System.out.println("Détectée à  : " + anomaly.getDetectedAt());
            System.out.println("=".repeat(70) + "\n");
        });

        // Créer le consumer Kafka
        LogConsumer consumer = new LogConsumer(
            KAFKA_BOOTSTRAP_SERVERS,
            CONSUMER_GROUP_ID,
            KAFKA_TOPIC,
            logEntry -> processLogEntry(analyzer, logEntry)
        );

        // Démarrer la consommation
        consumer.start();
        logger.info("✅ Consumer Kafka démarré - Topic: {}", KAFKA_TOPIC);
        logger.info("📊 Analyse en cours... (Ctrl+C pour arrêter)");

        // Thread pour afficher les statistiques périodiquement
        Thread statsThread = new Thread(() -> {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    Thread.sleep(30000); // Toutes les 30 secondes
                    displayPeriodicStats(analyzer);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        statsThread.setDaemon(true);
        statsThread.start();

        // Hook pour arrêt propre
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            logger.info("\n🛑 Arrêt du système...");
            consumer.stop();
            displayFinalSummary(analyzer);
            logger.info("✅ Système arrêté proprement.");
        }));

        // Garder le programme en vie
        try {
            Thread.currentThread().join();
        } catch (InterruptedException e) {
            logger.error("Main thread interrupted", e);
        }
    }

    /**
     * Traite une entrée de log
     */
    private static void processLogEntry(LogAnalyzer analyzer, LogEntry entry) {
        // Analyser le log
        analyzer.analyze(entry);

        // Afficher un résumé tous les 100 logs
        long totalLogs = analyzer.getCurrentStatistics().getTotalLogs().get();
        if (totalLogs % 100 == 0) {
            System.out.println(String.format("\n📈 %d logs traités...", totalLogs));
        }

        // Logger les logs critiques
        if (entry.getSeverity() >= 4) {
            logger.warn("⚠️  Log critique: [{}] {} - {}",
                entry.getLevel(), entry.getLogSource(), entry.getMessage());
        }
    }

    /**
     * Affiche les statistiques périodiques
     */
    private static void displayPeriodicStats(LogAnalyzer analyzer) {
        System.out.println("\n" + "═".repeat(70));
        System.out.println("📊 STATISTIQUES PÉRIODIQUES");
        System.out.println("═".repeat(70));
        System.out.println(analyzer.getSummary());

        // Top 5 patterns
        List<LogPattern> topPatterns = analyzer.getDetectedPatterns().stream()
            .sorted((p1, p2) -> Long.compare(p2.getOccurrenceCount(), p1.getOccurrenceCount()))
            .limit(5)
            .toList();

        if (!topPatterns.isEmpty()) {
            System.out.println("\n🔍 Top 5 Patterns:");
            for (int i = 0; i < topPatterns.size(); i++) {
                LogPattern p = topPatterns.get(i);
                System.out.println(String.format("  %d. [%d occurrences] %s",
                    i + 1, p.getOccurrenceCount(),
                    p.getPattern().substring(0, Math.min(60, p.getPattern().length()))));
            }
        }
        System.out.println("═".repeat(70) + "\n");
    }

    /**
     * Affiche le résumé final
     */
    private static void displayFinalSummary(LogAnalyzer analyzer) {
        System.out.println("\n" + "╔".repeat(70));
        System.out.println("║ RÉSUMÉ FINAL DE L'ANALYSE");
        System.out.println("╚".repeat(70));

        System.out.println(analyzer.getSummary());

        // Anomalies détectées
        List<Anomaly> anomalies = analyzer.getDetectedAnomalies();
        System.out.println("\n🚨 Anomalies détectées: " + anomalies.size());
        if (!anomalies.isEmpty()) {
            System.out.println("\nDétails des anomalies:");
            for (int i = 0; i < Math.min(10, anomalies.size()); i++) {
                Anomaly a = anomalies.get(i);
                System.out.println(String.format("  %d. [%s] %s (Score: %.2f)",
                    i + 1, a.getSeverity(), a.getDescription(), a.getScore()));
            }
            if (anomalies.size() > 10) {
                System.out.println(String.format("  ... et %d autres anomalies", anomalies.size() - 10));
            }
        }

        // Patterns détectés
        List<LogPattern> patterns = analyzer.getDetectedPatterns();
        System.out.println("\n🔍 Patterns détectés: " + patterns.size());

        System.out.println("\n" + "═".repeat(70));
        System.out.println("Merci d'avoir utilisé le Système d'Analyse Intelligente de Logs !");
        System.out.println("═".repeat(70) + "\n");
    }
}
