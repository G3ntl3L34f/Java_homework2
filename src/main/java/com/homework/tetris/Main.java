package com.homework.tetris;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.media.AudioClip;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

// Главный класс: окно, управление, игровой цикл и отрисовка.
public class Main extends Application {

    private static final int CELL_SIZE = 30;

    private final GameModel game = new GameModel();

    private Canvas canvas;
    private GraphicsContext gc;

    private boolean started = false;
    private boolean paused = false;
    private boolean downPressed = false;

    // Не даём записать одну партию несколько раз.
    private boolean resultSaved = false;
    private boolean soundPlayed = false;

    private String message = "";
    private AudioClip endSound;

    // Время последнего автоматического падения.
    private long lastDropTime = 0;

    // Интервал падения фигуры.
    private long dropInterval = 500_000_000L;

    @Override
    public void start(Stage stage) {
        canvas = new Canvas(600, 650);
        gc = canvas.getGraphicsContext2D();

        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root);

        // Обработка нажатий клавиш.
        scene.setOnKeyPressed(event -> {
            KeyCode key = event.getCode();

            if (key == KeyCode.ENTER) {
                if (!started || game.gameOver) {
                    newGame();
                }
                return;
            }

            // Клавиша P работает и для включения, и для выключения паузы.
            if (key == KeyCode.P && started && !game.gameOver) {
                paused = !paused;
                downPressed = false;
                return;
            }

            if (key == KeyCode.ESCAPE) {
                stage.close();
                return;
            }

            if (!started || game.gameOver || paused) {
                return;
            }

            if (key == KeyCode.LEFT) {
                game.move(-1);
            } else if (key == KeyCode.RIGHT) {
                game.move(1);
            } else if (key == KeyCode.UP) {
                game.rotate();
            } else if (key == KeyCode.DOWN) {
                downPressed = true;
                game.moveDown();
            }
        });

        // Когда клавиша вниз отпущена, падение снова обычное.
        scene.setOnKeyReleased(event -> {
            if (event.getCode() == KeyCode.DOWN) {
                downPressed = false;
            }
        });

        // Загружаем звуковой файл из ресурсов.
        try {
            URL soundUrl = getClass().getResource("/end.wav");
            if (soundUrl != null) {
                endSound = new AudioClip(soundUrl.toExternalForm());
            }
        } catch (Exception e) {
            endSound = null;
        }

        stage.setTitle("Тетрис");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

        // AnimationTimer обновляет игру без блокировки окна.
        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (started && !paused && !game.gameOver) {
                    long interval = downPressed ? 70_000_000L : dropInterval;

                    if (now - lastDropTime >= interval) {
                        game.dropOneStep();
                        lastDropTime = now;
                    }

                    checkGameEnd();
                }

                draw();
            }
        };

        timer.start();
        draw();
    }

    // Начало новой партии.
    private void newGame() {
        game.reset();

        started = true;
        paused = false;
        downPressed = false;

        resultSaved = false;
        soundPlayed = false;
        message = "";

        lastDropTime = 0;
    }

    // Сохраняем результат и запускаем звук только один раз.
    private void checkGameEnd() {
        if (!game.gameOver) {
            return;
        }

        if (!resultSaved) {
            try {
                ResultStorage.save(game.score);
                message = "Результат сохранён в results.txt";
            } catch (IOException e) {
                message = "Не удалось сохранить results.txt";
            }

            resultSaved = true;
        }

        if (!soundPlayed) {
            if (endSound != null) {
                endSound.play();
            } else {
                message += " | Звук недоступен";
            }

            soundPlayed = true;
        }
    }

    // Отрисовка всего экрана.
    private void draw() {
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        if (!started) {
            drawStartScreen();
            return;
        }

        // Показываем счёт и число удалённых линий.
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", 18));
        gc.fillText("Счёт: " + game.score, 350, 60);
        gc.fillText("Линии: " + game.clearedLines, 350, 95);

        // Рисуем игровое поле.
        drawBoard();

        // Рисуем текущую падающую фигуру.
        if (!game.gameOver) {
            drawCurrentPiece();
        }

        if (paused) {
            drawMessage("ПАУЗА", "Нажмите P, чтобы продолжить");
        }

        if (game.gameOver) {
            drawMessage("ИГРА ОКОНЧЕНА",
                    "Счёт: " + game.score + " | ENTER — новая игра");

            gc.setFill(Color.LIGHTGRAY);
            gc.setFont(Font.font("Arial", 13));
            gc.fillText(message, 320, 420);
        }
    }

    // Рисуем поле и уже закреплённые клетки.
    private void drawBoard() {
        int startX = 20;
        int startY = 20;

        for (int row = 0; row < GameModel.ROWS; row++) {
            for (int col = 0; col < GameModel.COLS; col++) {
                int color = game.board[row][col];

                if (color != 0) {
                    gc.setFill(getColor(color));
                    gc.fillRect(startX + col * CELL_SIZE,
                            startY + row * CELL_SIZE,
                            CELL_SIZE - 1, CELL_SIZE - 1);
                }

                // Тонкая сетка клеток.
                gc.setStroke(Color.DARKGRAY);
                gc.strokeRect(startX + col * CELL_SIZE,
                        startY + row * CELL_SIZE,
                        CELL_SIZE, CELL_SIZE);
            }
        }
    }

    // Рисуем фигуру, которая сейчас падает.
    private void drawCurrentPiece() {
        Piece piece = game.currentPiece;
        int[][] shape = piece.getShape();

        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < shape[row].length; col++) {
                if (shape[row][col] == 1) {
                    gc.setFill(getColor(piece.color));
                    gc.fillRect(20 + (piece.x + col) * CELL_SIZE,
                            20 + (piece.y + row) * CELL_SIZE,
                            CELL_SIZE - 1, CELL_SIZE - 1);
                }
            }
        }
    }

    // Выбираем цвет по номеру фигуры.
    private Color getColor(int number) {
        switch (number) {
            case 1: return Color.CYAN;
            case 2: return Color.YELLOW;
            case 3: return Color.PURPLE;
            case 4: return Color.LIMEGREEN;
            case 5: return Color.RED;
            case 6: return Color.BLUE;
            case 7: return Color.ORANGE;
            default: return Color.WHITE;
        }
    }

    // Стартовый экран и правила.
    private void drawStartScreen() {
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", 36));
        gc.fillText("ТЕТРИС", 220, 130);

        gc.setFont(Font.font("Arial", 19));
        gc.fillText("Собирайте заполненные горизонтальные линии.", 65, 220);
        gc.fillText("Стрелки влево и вправо — перемещение", 105, 280);
        gc.fillText("Стрелка вниз — ускорить падение", 130, 320);
        gc.fillText("Стрелка вверх — повернуть фигуру", 130, 360);
        gc.fillText("P — пауза", 245, 400);
        gc.fillText("За каждую удалённую линию начисляется 100 очков.", 55, 455);

        gc.setFill(Color.YELLOW);
        gc.fillText("Нажмите ENTER, чтобы начать игру", 105, 540);
    }

    // Затемнение и сообщение поверх игрового поля.
    private void drawMessage(String title, String subtitle) {
        gc.setFill(Color.color(0, 0, 0, 0.8));
        gc.fillRect(25, 230, 550, 150);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", 30));
        gc.fillText(title, 125, 290);

        gc.setFont(Font.font("Arial", 16));
        gc.fillText(subtitle, 75, 335);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
