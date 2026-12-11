package com.homework.tetris;

// Класс хранит игровое поле, фигуру, счёт и правила игры.
public class GameModel {

    public static final int ROWS = 20;
    public static final int COLS = 10;

    // Ноль означает пустую клетку, остальные числа — цвет фигуры.
    public int[][] board = new int[ROWS][COLS];

    public Piece currentPiece;

    public int score = 0;
    public int clearedLines = 0;

    public boolean gameOver = false;

    // Создаём новую партию.
    public void reset() {
        board = new int[ROWS][COLS];
        score = 0;
        clearedLines = 0;
        gameOver = false;

        // Создаём первую фигуру.
        createNewPiece();
    }

    // Создаём следующую фигуру.
    private void createNewPiece() {
        currentPiece = new Piece();

        // Если новая фигура не помещается, игра заканчивается.
        if (!canMove(currentPiece.x, currentPiece.y,
                currentPiece.getShape())) {
            gameOver = true;
        }
    }

    // Проверяем, можно ли поставить фигуру в указанное место.
    private boolean canMove(int newX, int newY, int[][] shape) {
        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < shape[row].length; col++) {

                if (shape[row][col] == 0) {
                    continue;
                }

                int boardX = newX + col;
                int boardY = newY + row;

                // Проверяем границы поля.
                if (boardX < 0 || boardX >= COLS || boardY >= ROWS) {
                    return false;
                }

                // Проверяем занятые клетки.
                if (boardY >= 0 && board[boardY][boardX] != 0) {
                    return false;
                }
            }
        }

        return true;
    }

    // Перемещение влево или вправо.
    public void move(int direction) {
        if (gameOver) {
            return;
        }

        if (canMove(currentPiece.x + direction,
                currentPiece.y, currentPiece.getShape())) {
            currentPiece.x += direction;
        }
    }

    // Поворот фигуры. Если места нет, возвращаем старую форму.
    public void rotate() {
        if (gameOver) {
            return;
        }

        int[][] oldShape = copyShape(currentPiece.getShape());

        currentPiece.rotate();

        if (!canMove(currentPiece.x, currentPiece.y,
                currentPiece.getShape())) {
            currentPiece.setShape(oldShape);
        }
    }

    // Один шаг падения фигуры.
    public void dropOneStep() {
        if (gameOver) {
            return;
        }

        if (canMove(currentPiece.x, currentPiece.y + 1,
                currentPiece.getShape())) {
            currentPiece.y++;
        } else {
            // Если ниже двигаться нельзя, закрепляем фигуру.
            lockPiece();
            clearFullLines();
            createNewPiece();
        }
    }

    // Быстрое падение вниз до первого препятствия.
    public void moveDown() {
        if (gameOver) {
            return;
        }

        dropOneStep();
    }

    // Закрепляем текущую фигуру на игровом поле.
    private void lockPiece() {
        int[][] shape = currentPiece.getShape();

        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < shape[row].length; col++) {
                if (shape[row][col] == 1) {
                    int boardX = currentPiece.x + col;
                    int boardY = currentPiece.y + row;

                    if (boardY >= 0 && boardY < ROWS &&
                            boardX >= 0 && boardX < COLS) {
                        board[boardY][boardX] = currentPiece.color;
                    }
                }
            }
        }
    }

    // Удаляем все заполненные линии.
    private void clearFullLines() {
        int removed = 0;

        // Проверяем поле снизу вверх.
        for (int row = ROWS - 1; row >= 0; row--) {
            boolean full = true;

            for (int col = 0; col < COLS; col++) {
                if (board[row][col] == 0) {
                    full = false;
                    break;
                }
            }

            if (full) {
                removed++;

                // Сдвигаем все строки выше на одну клетку вниз.
                for (int moveRow = row; moveRow > 0; moveRow--) {
                    for (int col = 0; col < COLS; col++) {
                        board[moveRow][col] = board[moveRow - 1][col];
                    }
                }

                // Самая верхняя строка становится пустой.
                for (int col = 0; col < COLS; col++) {
                    board[0][col] = 0;
                }

                // Проверяем эту же строку ещё раз после сдвига.
                row++;
            }
        }

        // За каждую линию начисляется 100 очков.
        score += removed * 100;
        clearedLines += removed;
    }

    // Делаем копию формы, чтобы можно было отменить поворот.
    private int[][] copyShape(int[][] shape) {
        int[][] copy = new int[shape.length][shape[0].length];

        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < shape[row].length; col++) {
                copy[row][col] = shape[row][col];
            }
        }

        return copy;
    }
}
