package snow;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import java.util.function.BooleanSupplier;

public class MenuScreen extends Screen {
    public MenuScreen() { super(Text.literal("Snow Visual")); }

    @Override protected void init() {
        toggle(0, "Картинка при убийстве", () -> SnowVisual.image, () -> SnowVisual.image ^= true);
        toggle(1, "Звонок", () -> SnowVisual.sound, () -> SnowVisual.sound ^= true);
        toggle(2, "Эффекты", () -> SnowVisual.effects, () -> SnowVisual.effects ^= true);
        toggle(3, "HUD", () -> SnowVisual.hud, () -> SnowVisual.hud ^= true);
        toggle(4, "Target HUD", () -> SnowVisual.targetHud, () -> SnowVisual.targetHud ^= true);
        addDrawableChild(ButtonWidget.builder(themeLabel(), b -> {
            Theme.current = (Theme.current + 1) % Theme.NAMES.length;
            Theme.save();
            b.setMessage(themeLabel());
        }).dimensions(width / 2 - 100, 170, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Проверить картинку"), b -> {
            close();
            SnowVisual.celebrate();
        }).dimensions(width / 2 - 100, 194, 200, 20).build());
    }

    private void toggle(int i, String name, BooleanSupplier on, Runnable flip) {
        addDrawableChild(ButtonWidget.builder(label(name, on), b -> {
            flip.run();
            Theme.save();
            b.setMessage(label(name, on));
        }).dimensions(width / 2 - 100, 50 + i * 24, 200, 20).build());
    }

    private Text themeLabel() {
        return Text.literal("Тема: " + Theme.NAMES[Theme.current]);
    }

    private Text label(String name, BooleanSupplier on) {
        return Text.literal(name + (on.getAsBoolean() ? ": вкл" : ": выкл"));
    }

    @Override public void render(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(width / 2 - 115, 22, width / 2 + 115, 222, Theme.bg(0xD0));
        ctx.fill(width / 2 - 115, 22, width / 2 + 115, 24, Theme.accent());
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 32, Theme.accent());
        super.render(ctx, mx, my, delta);
    }

    @Override public boolean shouldPause() { return false; }
}
