package com.loganalyzer.kafka;

import com.loganalyzer.enrichment.LogEnricher;
import com.loganalyzer.model.LogEntry;
import com.loganalyzer.parser.LogParser;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.Collections;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * Consumer Kafka pour consommer les logs enrichis depuis Logstash
 */
public class LogConsumer {
    private static final Logger logger = LoggerFactory.getLogger(LogConsumer.class);

    private final KafkaConsumer<String, String> consumer;
    private final LogParser parser;
    private final LogEnricher enricher;
    private final AtomicBoolean running;
    private final Consumer<LogEntry> logEntryHandler;

    private Thread consumerThread;

    /**
     * Constructeur
     * @param bootstrapServers Adresse des serveurs Kafka (ex: "localhost:9092")
     * @param groupId ID du groupe de consommateurs
     * @param topic Topic Kafka à consommer
     * @param logEntryHandler Handler appelé pour chaque log parsé
     */
    public LogConsumer(String bootstrapServers, String groupId, String topic,
                       Consumer<LogEntry> logEntryHandler) {
        this.parser = new LogParser();
        this.enricher = new LogEnricher();
        this.running = new AtomicBoolean(false);
        this.logEntryHandler = logEntryHandler;

        // Configuration Kafka Consumer
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "latest");
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "true");
        props.put(ConsumerConfig.AUTO_COMMIT_INTERVAL_MS_CONFIG, "1000");
        props.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, "100");

        this.consumer = new KafkaConsumer<>(props);
        this.consumer.subscribe(Collections.singletonList(topic));

        logger.info("LogConsumer initialized for topic: {}", topic);
    }

    /**
     * Démarre la consommation des logs en arrière-plan
     */
    public void start() {
        if (running.get()) {
            logger.warn("Consumer is already running");
            return;
        }

        running.set(true);
        consumerThread = new Thread(this::consume, "LogConsumer-Thread");
        consumerThread.start();
        logger.info("LogConsumer started");
    }

    /**
     * Boucle de consommation principale
     */
    private void consume() {
        try {
            while (running.get()) {
                ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(1000));

                for (ConsumerRecord<String, String> record : records) {
                    try {
                        processRecord(record);
                    } catch (Exception e) {
                        logger.error("Error processing record from partition {} offset {}: {}",
                            record.partition(), record.offset(), e.getMessage(), e);
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Fatal error in consumer loop: {}", e.getMessage(), e);
        } finally {
            consumer.close();
            logger.info("LogConsumer stopped");
        }
    }

    /**
     * Traite un enregistrement Kafka
     */
    private void processRecord(ConsumerRecord<String, String> record) {
        String jsonValue = record.value();

        // Parser le JSON en LogEntry
        LogEntry logEntry = parser.parseFromJson(jsonValue);

        // Enrichissement supplémentaire côté Java
        enricher.enrich(logEntry);

        // Appeler le handler
        if (logEntryHandler != null) {
            logEntryHandler.accept(logEntry);
        }

        logger.debug("Processed log: {}", logEntry);
    }

    /**
     * Arrête la consommation
     */
    public void stop() {
        logger.info("Stopping LogConsumer...");
        running.set(false);

        if (consumerThread != null) {
            try {
                consumerThread.join(5000);
            } catch (InterruptedException e) {
                logger.warn("Interrupted while waiting for consumer thread to stop");
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Vérifie si le consumer est en cours d'exécution
     */
    public boolean isRunning() {
        return running.get();
    }
}

