package com.homework.tetris;

import java.util.Random;

// Класс одной фигуры Тетриса.
public class Piece {

    // Форма фигуры хранится в виде таблицы из нулей и единиц.
    // Единица означает занятую клетку.
    private int[][] shape;

    // Цвет фигуры задаётся номером.
    public int color;

    // Положение фигуры на игровом поле.
    public int x;
    public int y;

    // Все семь фигур из задания.
    private static final int[][][] SHAPES = {
            // I
            {
                    {1, 1, 1, 1}
            },
            // O
            {
                    {1, 1},
                    {1, 1}
            },
            // T
            {
                    {0, 1, 0},
                    {1, 1, 1}
            },
            // S
            {
                    {0, 1, 1},
                    {1, 1, 0}
            },
            // Z
            {
                    {1, 1, 0},
                    {0, 1, 1}
            },
            // J
            {
                    {1, 0, 0},
                    {1, 1, 1}
            },
            // L
            {
                    {0, 0, 1},
                    {1, 1, 1}
            }
    };

    public Piece() {
        // Выбираем случайную фигуру.
        Random random = new Random();
        int number = random.nextInt(SHAPES.length);

        shape = copyShape(SHAPES[number]);
        color = number + 1;

        // Ставим фигуру сверху по центру.
        x = 3;
        y = 0;
    }

    // Возвращаем копию таблицы фигуры.
    private int[][] copyShape(int[][] original) {
        int[][] copy = new int[original.length][original[0].length];

        for (int row = 0; row < original.length; row++) {
            for (int col = 0; col < original[row].length; col++) {
                copy[row][col] = original[row][col];
            }
        }

        return copy;
    }

    public int[][] getShape() {
        return shape;
    }

    // Устанавливаем прежнюю форму, если поворот невозможен.
    public void setShape(int[][] newShape) {
        shape = newShape;
    }

    // Поворачиваем фигуру на 90 градусов по часовой стрелке.
    public void rotate() {
        int rows = shape.length;
        int cols = shape[0].length;

        int[][] rotated = new int[cols][rows];

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                rotated[col][rows - 1 - row] = shape[row][col];
            }
        }

        shape = rotated;
    }
}
