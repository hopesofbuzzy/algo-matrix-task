package pavlov24.imagelab.transform;

import pavlov24.imagelab.model.ImageData;

import java.awt.Color;
import java.util.Arrays;
import java.util.Map;

import static pavlov24.imagelab.transform.ImageMatrices.transpose;

/**
 * Реализует размытие по рамке. Демонстрирует сепарабельное размытие двумя матричными произведениями.
 */
public final class MatrixBlurTransform extends AbstractImageTransform {
    public MatrixBlurTransform() {
        super("matrix", "Умножение матриц",
                "Серое изображение A размывается как C = Hy · A · Hxᵀ. Наивный и блочный алгоритмы дают одинаковый результат.",
                slider("radius", "Радиус усреднения", 1, 4, 1, 1),
                slider("algorithm", "Алгоритм: 0 — обычный, 1 — блочный", 0, 1, 1, 0));
    }

    @Override public ImageData apply(ImageData source, Map<String, Double> parameters) {
        // DONE: переведите RGB в матрицу яркости A, постройте Hy и Hx по radius,
        // вычислите C = Hy · A · Hxᵀ выбранным алгоритмом и верните серое изображение.
        // Параметр algorithm: 0 — обычное умножение, 1 — блочное.

        // Матрица яркости
        double[][] grayMatrix = toGrayMatrix(source);

        int r = (int) Math.floor(parameters.get("radius"));
        boolean blocked = parameters.get("algorithm") == 1.0;

        // Фильтр строк
        double[][] hY = calcFilter(source.height(), r);
        // Фильтр столбцов
        double[][] hX = calcFilter(source.width(), r);

        // Применяем фильтры
        grayMatrix = multiply(hY, grayMatrix, blocked);
        grayMatrix = multiply(grayMatrix, transpose(hX), blocked);
        ImageData blurImage = toGrayImage(grayMatrix);
        return blurImage;
    }

    /**
     * Считает фильтр изображения по строкам или столбцам.
     * @param filterSize размер матрицы фильтра
     * @param r радиус ядра
     * @return
     */
    private static double[][] calcFilter(int filterSize, int r) {
        double[][] filter = new double[filterSize][filterSize];
        for (int i = 0; i < filterSize; i++) {
            for (int j = 0; j < filterSize; j++) {
                if (Math.abs(i - j) <= r) {
                    // Количество элементов ядра в строке
                    int n = r * 2 + 1;
                    if (i < r) n -= r - i;
                    if ((filterSize - 1 - i) < r) n -= r - (filterSize - 1 - i);
                    filter[i][j] = 1.0 / (double)(n);
                }
            }
        }
        return filter;
    }

    /** Выбирает публичную реализацию умножения, соответствующую режиму вкладки. */
    private double[][] multiply(double[][] left, double[][] right, boolean blocked) {
        // blocked - алгоритм Штрассена из лекции.
        if (blocked) return MatrixOperations.multiplyBlocked(left, right, 32);
        return MatrixOperations.multiply(left, right);
    }

    /** Переводит RGB-пиксели в матрицу яркости по стандартным весам каналов. */
    private double[][] toGrayMatrix(ImageData image) {
        double[][] matrix = new double[image.height()][image.width()];
        for (int y = 0; y < image.height(); y++) {
            for (int x = 0; x < image.width(); x++) {
                Color pixel = new Color(image.argbAt(x, y));
                matrix[y][x] = 0.299 * pixel.getRed() + 0.587 * pixel.getGreen() + 0.114 * pixel.getBlue();
            }
        }
        return matrix;
    }

    /** Преобразует числовую матрицу яркости обратно в RGB-картинку с одинаковыми каналами. */
    private ImageData toGrayImage(double[][] matrix) {
        ImageData image = ImageMatrices.newRgbImage(matrix[0].length, matrix.length);
        for (int y = 0; y < matrix.length; y++) {
            for (int x = 0; x < matrix[0].length; x++) {
                int value = ImageMatrices.clamp((int) Math.round(matrix[y][x]));
                image.setArgb(x, y, new Color(value, value, value).getRGB());
            }
        }
        return image;
    }
}
