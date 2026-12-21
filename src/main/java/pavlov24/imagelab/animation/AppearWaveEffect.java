package pavlov24.imagelab.animation;

import pavlov24.imagelab.model.ImageData;
import pavlov24.imagelab.model.SliderSpec;
import pavlov24.imagelab.transform.ImageMatrices;

import java.awt.*;
import java.util.List;
import java.util.Map;

import static pavlov24.imagelab.animation.AnimationEffectSupport.clamp01;
import static pavlov24.imagelab.transform.ImageMatrices.clamp;


/** Постепенно проявляет изображение слева направо мягкой движущейся волной. */
public final class AppearWaveEffect implements AnimationEffect {
    // Длительность использует планировщик в UI, а мягкость задаёт ширину переходной полосы.
    private static final List<SliderSpec> PARAMETERS = List.of(
            new SliderSpec("duration", "Длительность (с)", 1, 8, 0.5, 3),
            new SliderSpec("softness", "Мягкость границы", 0.01, 0.5, 0.01, 0.08));

    @Override public String id() { return "appear-wave"; }
    @Override public String title() { return "Появление волной"; }
    @Override public AnimationKind kind() { return AnimationKind.APPEAR; }
    @Override public List<SliderSpec> parameters() { return PARAMETERS; }

    @Override public ImageData render(ImageData source, double progress, Map<String, Double> parameters) {
        // TODO: постройте коэффициент видимости для каждого пикселя по progress и softness,
        // примените его к исходному цвету и верните новый кадр.
        double softness = parameters.get("softness") * 500;
        // Пиксель линии прогресса при появлении
        int progressPixel = (int) (progress * source.width());
        ImageData frame = ImageData.createRgb(source.width(), source.height());
        for (int y = 0; y < source.height(); y++) {
            for (int x = 0; x < source.width(); x++) {
                double alpha = clamp01((double)(x - progressPixel) / softness);
                Color original = new Color(source.argbAt(x, y));
                Color alphaColor = new Color(
                        mix(original.getRed(), 0, alpha),
                        mix(original.getGreen(), 0, alpha),
                        mix(original.getBlue(), 0, alpha)
                );

                frame.setArgb(x, y, alphaColor.getRGB());
            }
        }
        return frame;
    }

    private int mix(int original, int gradient, double amount) {
        return clamp((int) Math.round(original * (1 - amount) + gradient * amount));
    }
}
