package utils;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

public class LogAggregator {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    private final List<LogEntry> logs = new ArrayList<>();

    private static class LogEntry {
        LocalDateTime timestamp;
        String level;
        String message;

        LogEntry(LocalDateTime timestamp, String level, String message) {
            this.timestamp = timestamp;
            this.level = level;
            this.message = message;
        }

        @Override
        public String toString() {
            return String.format("%s|%s|%s", timestamp.format(FORMATTER), level, message);
        }
    }

    // Add log from string
    public void addLog(String logEntryStr) {
        try {
            String[] parts = logEntryStr.split("\\|", 3);
            if (parts.length != 3) return; // ignore malformed

            LocalDateTime timestamp = LocalDateTime.parse(parts[0], FORMATTER);
            String level = parts[1].toUpperCase();
            String message = parts[2];

            if (!Set.of("INFO", "DEBUG", "WARN", "ERROR").contains(level)) return;

            LogEntry log = new LogEntry(timestamp, level, message);
            logs.add(log);
            System.out.println(log); // live console output
        } catch (DateTimeParseException e) {
            // ignore malformed timestamp
        }
    }

    // Add log from components (timestamp, level, message)
    public void addLog(LocalDateTime timestamp, String level, String message) {
        String logEntryStr = String.format("%s|%s|%s",
                timestamp.format(FORMATTER),
                level.toUpperCase(),
                message);
        addLog(logEntryStr);
    }

    // Count logs by level
    public Map<String, Integer> getLogCountByLevel() {
        Map<String, Integer> map = new HashMap<>();
        for (LogEntry log : logs) {
            map.put(log.level, map.getOrDefault(log.level, 0) + 1);
        }
        return map;
    }

    // Get messages after a timestamp string
    public List<String> getMessagesAfter(String timestampStr) {
        List<String> result = new ArrayList<>();
        LocalDateTime ts;
        try {
            ts = LocalDateTime.parse(timestampStr, FORMATTER);
        } catch (DateTimeParseException e) {
            return result;
        }

        for (LogEntry log : logs) {
            if (log.timestamp.isAfter(ts)) {
                result.add(log.message);
            }
        }
        return result;
    }

    // Print summary
    public void printSummary() {
        System.out.println("\n===== TEST RUN SUMMARY =====");
        Map<String, Integer> counts = getLogCountByLevel();
        for (String level : List.of("INFO", "WARN", "ERROR", "DEBUG")) {
            if (counts.containsKey(level)) {
                System.out.println(level + " : " + counts.get(level));
            }
        }
    }

    // Export logs to CSV
    public void exportToCSV(String filePath) {
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write("Timestamp,Level,Message\n");
            for (LogEntry log : logs) {
                writer.write(String.format("\"%s\",\"%s\",\"%s\"\n",
                        log.timestamp.format(FORMATTER),
                        log.level,
                        log.message.replace("\"", "\"\""))); // escape quotes
            }
            System.out.println("Logs exported to CSV: " + filePath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
