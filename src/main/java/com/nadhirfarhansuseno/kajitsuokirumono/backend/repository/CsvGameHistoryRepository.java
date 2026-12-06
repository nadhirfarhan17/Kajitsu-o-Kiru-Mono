package com.nadhirfarhansuseno.kajitsuokirumono.backend.repository;

import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.GameResult;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class CsvGameHistoryRepository implements GameHistoryRepository {

    public static final int MAX_ENTRIES = 200;

    private final Path file;

    public CsvGameHistoryRepository(Path file) {
        this.file = file;
    }

    @Override
    public synchronized void append(GameResult result) {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());

            String line = result.getScore() + ","
                    + result.getCoinsEarned() + ","
                    + result.getDuration() + ","
                    + result.getDate() + System.lineSeparator();

            Files.writeString(
                    file,
                    line,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );

            trimIfNeeded();

        } catch (IOException e) {
            System.err.println("Gagal menyimpan riwayat permainan: " + e.getMessage());
        }
    }

    @Override
    public synchronized List<GameResult> loadAll() {
        List<GameResult> results = new ArrayList<>();

        if (!Files.isRegularFile(file)) {
            return results;
        }

        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                GameResult result = parse(line);

                if (result != null) {
                    results.add(result);
                }
            }
        } catch (IOException e) {
            System.err.println("Riwayat permainan tidak terbaca: " + e.getMessage());
        }

        return results;
    }

    private void trimIfNeeded() throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);

        if (lines.size() <= MAX_ENTRIES) {
            return;
        }

        List<String> kept = lines.subList(lines.size() - MAX_ENTRIES, lines.size());
        Files.write(file, kept, StandardCharsets.UTF_8);
    }

    private static GameResult parse(String line) {
        String[] parts = line.trim().split(",");

        if (parts.length != 4) {
            return null;
        }

        try {
            return new GameResult(
                    Integer.parseInt(parts[0]),
                    Integer.parseInt(parts[1]),
                    Long.parseLong(parts[2]),
                    LocalDateTime.parse(parts[3])
            );
        } catch (NumberFormatException | DateTimeParseException e) {
            return null;
        }
    }
}
