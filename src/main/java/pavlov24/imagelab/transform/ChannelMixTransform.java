package pavlov24.imagelab.transform;

import pavlov24.imagelab.model.ImageData;

import java.awt.Color;
import java.util.Map;

import static pavlov24.imagelab.transform.ImageMatrices.*;

/** Независимо регулирует интенсивность красного, зелёного и синего каналов. */
public final class ChannelMixTransform extends AbstractImageTransform {
    public ChannelMixTransform() {
        super("channels", "Цветовые каналы",
                "Ползунки задают интенсивность каждого RGB-канала. В положении 100% изображение сохраняет исходные цвета.",
                slider("r", "Красный канал (%)", 0, 100, 1, 100),
                slider("g", "Зелёный канал (%)", 0, 100, 1, 100),
                slider("b", "Синий канал (%)", 0, 100, 1, 100));
    }

    /** Применяет формулы R'=rR, G'=gG, B'=bB к каждому пикселю изображения. */
    @Override public ImageData apply(ImageData source, Map<String, Double> parameters) {
        // DONE: обработайте каждый пиксель. Значения r, g и b заданы в процентах (0–100).
        ImageData copy = ImageData.createRgb(source.width(), source.height());
        for (int y = 0; y < source.height(); y++) {
            for (int x = 0; x < source.width(); x++) {
                // Умножьте соответствующий канал на его коэффициент, ограничьте диапазоном 0–255,
                int[] rgb = toRgb(source.argbAt(x, y));
                rgb[0] = clamp((int)(parameters.get("r") * 0.01 * rgb[0]));
                rgb[1] = clamp((int)(parameters.get("g") * 0.01 * rgb[1]));
                rgb[2] = clamp((int)(parameters.get("b") * 0.01 * rgb[2]));
                // запишите пиксели в новое ImageData и верните результат.
                copy.setArgb(x, y, toArgb(rgb));
            }
        }
        return copy;
    }
}
