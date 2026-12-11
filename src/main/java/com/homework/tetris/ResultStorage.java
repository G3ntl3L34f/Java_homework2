package com.homework.tetris;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Класс отвечает только за запись результата в файл.
public class ResultStorage {

    public static void save(int score) throws IOException {
        String date = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
        );

        // true — добавляем новую строку, не удаляя старые результаты.
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter("results.txt", true))) {

            writer.write(date + " Score: " + score
                    + " Game: Tetris Result: GameOver");
            writer.newLine();
        }
    }
}
