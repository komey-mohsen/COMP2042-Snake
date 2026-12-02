package com.comp2042;

import java.awt.Point;

/**
 * Describes a logical board and its display scale.
 * @param columns Number of columns
 * @param rows Number of rows
 * @param cellSize Side length of a cell in pixels
 */
public record BoardLayout(int columns, int rows, double cellSize) {
    /**
     * Creates a layout with positive dimensions and a finite cell scale.
     * @param columns board columns
     * @param rows board rows
     * @param cellSize cell side length in pixels
     * @throws IllegalArgumentException if a dimension or cell scale is invalid
     */
    public BoardLayout {
        if (columns <= 0 || rows <= 0 || !Double.isFinite(cellSize) || cellSize <= 0) {
            throw new IllegalArgumentException("Board dimensions and cell size must be positive and finite");
        }
    }

    /**
     * Fits square cells into the available viewport.
     * @param availableWidth Available width in pixels
     * @param availableHeight Available height in pixels
     * @return Board layout at the fitted scale
     */
    public BoardLayout fitted(double availableWidth, double availableHeight) {
        if (!Double.isFinite(availableWidth) || !Double.isFinite(availableHeight)
                || availableWidth <= 0 || availableHeight <= 0) {
            throw new IllegalArgumentException("Available play area must be positive and finite");
        }
        return new BoardLayout(columns, rows, Math.min(availableWidth / columns, availableHeight / rows));
    }

    /**
     * Returns the displayed board width.
     * @return Width in pixels
     */
    public double width() { return columns * cellSize; }
    /**
     * Returns the displayed board height.
     * @return Height in pixels
     */
    public double height() { return rows * cellSize; }

    /**
     * Maps a board coordinate to canvas bounds.
     * @param position Logical cell coordinate
     * @return Pixel bounds for the given cell
     */
    public Cell bounds(Point position) {
        return new Cell(position.x * cellSize, position.y * cellSize, cellSize);
    }

    /**
     * Describes the square occupied by a board cell.
     * @param x Left pixel coordinate
     * @param y Top pixel coordinate
     * @param size Side length in pixels
     */
    public record Cell(double x, double y, double size) { }
}
