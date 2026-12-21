package pavlov24.imagelab.transform;

import pavlov24.imagelab.model.ImageData;

import java.awt.Color;
import java.util.Map;

import static pavlov24.imagelab.transform.ImageMatrices.toArgb;
import static pavlov24.imagelab.transform.ImageMatrices.toRgb;

/** Пример творческого эффекта: смешивает исходные цвета с оттенком сепии. */
public final class SepiaTransform extends AbstractImageTransform {
    public SepiaTransform() {
        super("creative", "Творческий эффект",
                "Сепия как смешивание RGB-каналов. Ползунок задаёт долю эффекта.",
                slider("amount", "Интенсивность сепии", 0, 1, 0.01, 1));
    }

    @Override public ImageData apply(ImageData source, Map<String, Double> parameters) {
        // TODO: вычислите яркость каждого пикселя, получите оттенок сепии и смешайте его
        // с исходными RGB-каналами по параметру amount (0 — исходник, 1 — полная сепия).

        // Получаем сепию (просто изменение цвета по формуле для RGB (в зависимости от типа сепии)
        ImageData sepiaImage = toImage(toSepia(source));
        ImageData mixed = ImageData.createRgb(source.width(), source.height());
        for (int x = 0; x < source.width(); x++) {
            for (int y = 0; y < source.height(); y++) {
                Color original = new Color(source.argbAt(x, y));
                Color sepied = new Color(sepiaImage.argbAt(x, y));
                int red = mix(original.getRed(), sepied.getRed(), parameters.get("amount"));
                int green = mix(original.getGreen(), sepied.getGreen(), parameters.get("amount"));
                int blue = mix(original.getBlue(), sepied.getBlue(), parameters.get("amount"));
                mixed.setArgb(x, y, new Color(red, green, blue).getRGB());
            }
        }
        return mixed;
    }

    private double[][] toSepia(ImageData image) {
        double[][] matrix = new double[image.height()][image.width()];
        for (int y = 0; y < image.height(); y++) {
            for (int x = 0; x < image.width(); x++) {
                Color pixel = new Color(image.argbAt(x, y));
                matrix[y][x] = 0.299 * pixel.getRed() + 0.587 * pixel.getGreen() + 0.114 * pixel.getBlue();
            }
        }
        return matrix;
    }

    private ImageData toImage(double[][] matrix) {
        ImageData image = ImageMatrices.newRgbImage(matrix[0].length, matrix.length);
        for (int y = 0; y < matrix.length; y++) {
            for (int x = 0; x < matrix[0].length; x++) {
                int value = ImageMatrices.clamp((int) Math.round(matrix[y][x]));
                image.setArgb(x, y, new Color(value, value, value).getRGB());
            }
        }
        return image;
    }

    private int mix(int original, int sepia, double amount) {
        return ImageMatrices.clamp((int) Math.round(original * (1 - amount) + sepia * amount));
    }
}
