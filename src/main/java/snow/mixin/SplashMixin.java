package snow.mixin;

import net.minecraft.client.gui.DrawContext;
import snow.Theme;
import net.minecraft.client.gui.screen.SplashOverlay;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SplashOverlay.class)
public class SplashMixin {
    @Shadow private float progress;

    @Inject(method = "render", at = @At("TAIL"))
    private void snow(DrawContext ctx, int mx, int my, float delta, CallbackInfo ci) {
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        ctx.fill(0, 0, w, h, Theme.bg(0xFF));
        long t = System.currentTimeMillis();
        for (int i = 0; i < 100; i++) {
            int x = (i * 97) % w, y = (int) ((i * 53 + t / (15 + i % 20)) % h);
            ctx.fill(x, y, x + 2, y + 2, 0xFFDDF4FF);
        }
        // буквы SNOW из блоков: шрифт при первом запуске ещё не загружен
        String[] rows = {"111 1001 0110 10001", "100 1101 1001 10001", "111 1011 1001 10101",
                         "001 1001 1001 11011", "111 1001 0110 10001"};
        for (int r = 0; r < 5; r++)
            for (int c = 0; c < rows[r].length(); c++)
                if (rows[r].charAt(c) == '1') {
                    int x = w / 2 - 76 + c * 8, y = h / 2 - 40 + r * 8;
                    ctx.fill(x, y, x + 7, y + 7, Theme.accent());
                }
        ctx.fill(w / 2 - 100, h / 2 + 20, w / 2 + 100, h / 2 + 26, 0xFF1D3A5F);
        ctx.fill(w / 2 - 100, h / 2 + 20, w / 2 - 100 + (int) (200 * progress), h / 2 + 26, 0xFFFFFFFF);
    }
}
