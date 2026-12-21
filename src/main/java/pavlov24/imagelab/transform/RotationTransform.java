package pavlov24.imagelab.transform;

import pavlov24.imagelab.model.ImageData;

import java.util.Map;

import static pavlov24.imagelab.transform.ImageMatrices.bilinear;
import static pavlov24.imagelab.transform.ImageMatrices.transpose;
import static pavlov24.imagelab.transform.MatrixOperations.multiply;

/** Поворачивает изображение вокруг центра обратным преобразованием координат. */
public final class RotationTransform extends AbstractImageTransform {
    public RotationTransform() {
        super("rotation", "Поворот",
                "Обратное преобразование координат вокруг центра; билинейная интерполяция заполняет промежуточные позиции.",
                slider("angle", "Угол поворота", -180, 180, 1, 0));
    }

    @Override public ImageData apply(ImageData source, Map<String, Double> parameters) {
        // DONE: прочитайте угол из parameters, для каждого выходного пикселя вычислите
        // исходные координаты обратной матрицей поворота и возьмите цвет с интерполяцией.

        // По формуле A^(-1) * X' = X
        // где A - матрица поворота, для обратной берётся транспонирование (в силу ортогональности).
        double f = Math.toRadians(parameters.get("angle"));
        double[][] a = new double[][] {
                new double[] {Math.cos(f), Math.sin(f)},
                new double[] {(-Math.sin(f)), Math.cos(f)},
        };
        double[][] aRev = transpose(a);

        // Новое повёрнутое изображение:
        ImageData rotated = ImageData.createRgb(source.width(), source.height());
        // Для каждой координаты (x', y') вычисляем исходные (x, y)
        double xCenter = source.width() / 2.0;
        double yCenter = source.height() / 2.0;
        for (int y = 0; y < source.height(); y++) {
            for (int x = 0; x < source.width(); x++) {
                // Получаем координату относительно центра изображения
                // То есть поворачиваем относительно центра
                double xc = x - xCenter;
                double yc = y - yCenter;
                double[][] coords = new double[][] {
                        new double[] {xc},
                        new double[] {yc}
                };
                // Относительно центра получаем координаты исходного пикселя
                double[][] original = multiply(aRev, coords);
                // плюс обратное центрирование исходных координат
                double originalX = original[0][0] + xCenter;
                double originalY = original[1][0] + yCenter;
                // Билинейной интерполяцией получаем цвет
                int argb = bilinear(source, originalX, originalY);
                // Присваиваем цвет новой координате (x', y')
                rotated.setArgb(x, y, argb);
            }
        }

        return rotated;
    }
}
