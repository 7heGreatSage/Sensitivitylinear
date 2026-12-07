package com.directionalsens.gui;

import com.directionalsens.config.DirectionalSensConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;

import java.util.Locale;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

public class DirectionalSensScreen extends Screen {
    private final Screen parent;
    private final DirectionalSensConfig config = DirectionalSensConfig.get();

    private SensSlider horizontalSlider;
    private SensSlider diagonalSlider;
    private SensSlider verticalSlider;
    private ButtonWidget toggleButton;

    private int presetIndex = 0;
    private static final String[] PRESET_NAMES = {
            "Custom",
            "Diagonal > Vertical",
            "Anti-Overflick",
            "Diagonal Boost"
    };
    private static final double[][] PRESET_VALUES = {
            {1.00, 1.00, 1.00},
            {1.00, 0.95, 0.85},
            {1.00, 0.88, 0.78},
            {1.00, 1.12, 0.90}
    };

    public DirectionalSensScreen(Screen parent) {
        super(Text.translatable("screen.directionalsens.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int sliderWidth = 220;
        int sliderX = centerX - sliderWidth / 2;
        int topY = 44;
        int rowStep = 26;

        this.toggleButton = this.addDrawableChild(ButtonWidget.builder(
                getToggleText(),
                button -> {
                    config.enabled = !config.enabled;
                    button.setMessage(getToggleText());
                    DirectionalSensConfig.save();
                })
                .dimensions(sliderX, topY, sliderWidth, 20)
                .build());

        this.horizontalSlider = this.addDrawableChild(new SensSlider(
                sliderX, topY + rowStep, sliderWidth, 20,
                "screen.directionalsens.horizontal",
                () -> config.horizontalSens,
                v -> {
                    config.horizontalSens = v;
                    DirectionalSensConfig.save();
                }
        ));

        this.diagonalSlider = this.addDrawableChild(new SensSlider(
                sliderX, topY + rowStep * 2, sliderWidth, 20,
                "screen.directionalsens.diagonal",
                () -> config.diagonalSens,
                v -> {
                    config.diagonalSens = v;
                    DirectionalSensConfig.save();
                }
        ));

        this.verticalSlider = this.addDrawableChild(new SensSlider(
                sliderX, topY + rowStep * 3, sliderWidth, 20,
                "screen.directionalsens.vertical",
                () -> config.verticalSens,
                v -> {
                    config.verticalSens = v;
                    DirectionalSensConfig.save();
                }
        ));

        int halfWidth = (sliderWidth - 6) / 2;
        int actionY = topY + rowStep * 4 + 4;

        this.addDrawableChild(ButtonWidget.builder(
                Text.translatable("screen.directionalsens.preset", PRESET_NAMES[presetIndex]),
                button -> {
                    presetIndex = (presetIndex + 1) % PRESET_NAMES.length;
                    if (presetIndex > 0) {
                        double[] vals = PRESET_VALUES[presetIndex];
                        config.enabled = true;
                        config.horizontalSens = vals[0];
                        config.diagonalSens = vals[1];
                        config.verticalSens = vals[2];
                        DirectionalSensConfig.save();
                        syncWidgets();
                    }
                    button.setMessage(Text.translatable("screen.directionalsens.preset", PRESET_NAMES[presetIndex]));
                })
                .dimensions(sliderX, actionY, halfWidth, 20)
                .build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.translatable("screen.directionalsens.reset"),
                button -> {
                    config.resetDefaults();
                    DirectionalSensConfig.save();
                    presetIndex = 0;
                    syncWidgets();
                })
                .dimensions(sliderX + halfWidth + 6, actionY, halfWidth, 20)
                .build());

        this.addDrawableChild(ButtonWidget.builder(
                ScreenTexts.DONE,
                button -> this.close())
                .dimensions(centerX - 100, this.height - 28, 200, 20)
                .build());
    }

    private void syncWidgets() {
        if (toggleButton != null) toggleButton.setMessage(getToggleText());
        if (horizontalSlider != null) horizontalSlider.syncFromConfig();
        if (diagonalSlider != null) diagonalSlider.syncFromConfig();
        if (verticalSlider != null) verticalSlider.syncFromConfig();
    }

    private Text getToggleText() {
        return Text.translatable("screen.directionalsens.enabled", config.enabled ? "ON" : "OFF");
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 18, 0xFFFFFFFF);
        renderPolarPreview(context);
    }

    /**
     * Draws a compact 0-90 degree polar sensitivity curve below the controls
     * so players can visually verify how sensitivity scales from Horizontal to Vertical.
     */
    private void renderPolarPreview(DrawContext context) {
        int boxWidth = 220;
        int boxHeight = 64;
        int boxX = (this.width - boxWidth) / 2;
        int boxY = 182;

        if (boxY + boxHeight > this.height - 34) {
            return;
        }

        // Background & border
        context.fill(boxX, boxY, boxX + boxWidth, boxY + boxHeight, 0x80101018);
        context.fill(boxX, boxY, boxX + boxWidth, boxY + 1, 0xFF4A5568);
        context.fill(boxX, boxY + boxHeight - 1, boxX + boxWidth, boxY + boxHeight, 0xFF4A5568);

        // 1.00x baseline
        int graphLeft = boxX + 10;
        int graphRight = boxX + boxWidth - 10;
        int graphTop = boxY + 14;
        int graphBottom = boxY + boxHeight - 14;
        int graphW = graphRight - graphLeft;
        int graphH = graphBottom - graphTop;

        double maxPlot = Math.max(1.5, Math.max(config.horizontalSens, Math.max(config.diagonalSens, config.verticalSens)) + 0.1);
        int baselineY = graphBottom - (int) Math.round((1.0 / maxPlot) * graphH);
        context.fill(graphLeft, baselineY, graphRight, baselineY + 1, 0x66FFFFFF);

        // Plot smooth curve from 0 deg (Horizontal) to 90 deg (Vertical)
        int samples = 44;
        for (int i = 0; i <= samples; i++) {
            double t = (double) i / samples;
            double angle = t * (Math.PI * 0.5);
            double mult = config.getMultiplierForAngle(angle);
            int px = graphLeft + (int) Math.round(t * graphW);
            int py = graphBottom - (int) Math.round(Math.min(1.0, mult / maxPlot) * graphH);
            int color = config.enabled ? 0xFF4FD1C5 : 0xFF718096;
            context.fill(px - 1, py - 1, px + 2, py + 2, color);
        }

        context.drawTextWithShadow(this.textRenderer, Text.literal("0° H"), graphLeft, boxY + boxHeight - 11, 0xFFA0AEC0);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("45° D"), this.width / 2, boxY + boxHeight - 11, 0xFFA0AEC0);
        context.drawTextWithShadow(this.textRenderer, Text.literal("90° V"), graphRight - 26, boxY + boxHeight - 11, 0xFFA0AEC0);
    }

    @Override
    public void close() {
        DirectionalSensConfig.save();
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }

    private static class SensSlider extends SliderWidget {
        private final String translationKey;
        private final DoubleSupplier getter;
        private final DoubleConsumer setter;

        public SensSlider(int x, int y, int width, int height, String translationKey,
                          DoubleSupplier getter, DoubleConsumer setter) {
            super(x, y, width, height, Text.empty(), toSliderValue(getter.getAsDouble()));
            this.translationKey = translationKey;
            this.getter = getter;
            this.setter = setter;
            updateMessage();
        }

        public void syncFromConfig() {
            this.value = toSliderValue(getter.getAsDouble());
            updateMessage();
        }

        private static double toSliderValue(double sens) {
            return (sens - DirectionalSensConfig.MIN_SENS)
                    / (DirectionalSensConfig.MAX_SENS - DirectionalSensConfig.MIN_SENS);
        }

        private double fromSliderValue() {
            double raw = DirectionalSensConfig.MIN_SENS
                    + this.value * (DirectionalSensConfig.MAX_SENS - DirectionalSensConfig.MIN_SENS);
            return Math.round(raw * 100.0) / 100.0;
        }

        @Override
        protected void updateMessage() {
            double current = fromSliderValue();
            this.setMessage(Text.translatable(translationKey, String.format(Locale.ROOT, "%.2f", current)));
        }

        @Override
        protected void applyValue() {
            setter.accept(fromSliderValue());
        }
    }
}
