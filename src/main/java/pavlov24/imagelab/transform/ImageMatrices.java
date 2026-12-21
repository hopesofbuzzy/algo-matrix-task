package pavlov24.imagelab.transform;

import pavlov24.imagelab.model.ImageData;

import java.awt.Color;

/** Вспомогательные операции над изображениями и матрицами, общие для преобразований. */
public final class ImageMatrices {
    private ImageMatrices() {}

    static ImageData newRgbImage(int width, int height) { return ImageData.createRgb(width, height); }

    /** Ограничивает цветовой канал допустимым диапазоном 0…255. */
    public static int clamp(int value) { return Math.max(0, Math.min(255, value)); }

    static int clampIndex(int index, int size) { return Math.max(0, Math.min(size - 1, index)); }

    /** Строит матрицу усреднения: строка задаёт веса пикселей в окне вокруг текущей координаты. */
    static double[][] averagingMatrix(int size, int radius) {
        double[][] matrix = new double[size][size];
        for (int row = 0; row < size; row++) {
            int from = Math.max(0, row - radius);
            int to = Math.min(size - 1, row + radius);
            for (int column = from; column <= to; column++) matrix[row][column] = 1.0 / (to - from + 1);
        }
        return matrix;
    }

    /** Меняет местами строки и столбцы матрицы: T[j][i] = A[i][j]. */
    static double[][] transpose(double[][] matrix) {
        double[][] result = new double[matrix[0].length][matrix.length];
        for (int row = 0; row < matrix.length; row++) {
            for (int column = 0; column < matrix[0].length; column++) result[column][row] = matrix[row][column];
        }
        return result;
    }

    /** Находит цвет дробной координаты как взвешенную сумму четырёх ближайших пикселей. */
    static int bilinear(ImageData source, double x, double y) {
        if (x < 0 || y < 0 || x > source.width() - 1 || y > source.height() - 1) return Color.BLACK.getRGB();
        int x0 = (int) x;
        int y0 = (int) y;
        int x1 = Math.min(x0 + 1, source.width() - 1);
        int y1 = Math.min(y0 + 1, source.height() - 1);
        double fx = x - x0;
        double fy = y - y0;
        Color topLeft = new Color(source.argbAt(x0, y0));
        Color topRight = new Color(source.argbAt(x1, y0));
        Color bottomLeft = new Color(source.argbAt(x0, y1));
        Color bottomRight = new Color(source.argbAt(x1, y1));
        int red = interpolate(topLeft.getRed(), topRight.getRed(), bottomLeft.getRed(), bottomRight.getRed(), fx, fy);
        int green = interpolate(topLeft.getGreen(), topRight.getGreen(), bottomLeft.getGreen(), bottomRight.getGreen(), fx, fy);
        int blue = interpolate(topLeft.getBlue(), topRight.getBlue(), bottomLeft.getBlue(), bottomRight.getBlue(), fx, fy);
        return new Color(red, green, blue).getRGB();
    }

    /**
     * Переводит массив RGB в число ARGB.
     * @param rgbArray
     * @return
     */
    static int toArgb(int[] rgbArray) {
        if (rgbArray.length != 3) {
            throw new IllegalArgumentException("rgbArray должен содержать 3 элемента.");
        }
        return (rgbArray[0] << 16) | (rgbArray[1] << 8) | rgbArray[2];
    }

    static int[] toRgb(int argb) {
        return new int[] {
                (argb >>> 16) & 0XFF,
                (argb >>> 8) & 0XFF,
                argb & 0XFF
        };
    }

    private static int interpolate(int topLeft, int topRight, int bottomLeft, int bottomRight, double x, double y) {
        double top = topLeft * (1 - x) + topRight * x;
        double bottom = bottomLeft * (1 - x) + bottomRight * x;
        return clamp((int) Math.round(top * (1 - y) + bottom * y));
    }
}
