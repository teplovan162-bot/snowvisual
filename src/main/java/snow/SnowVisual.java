package snow;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import java.util.*;

public class SnowVisual implements ClientModInitializer {
    public static boolean image = true, sound = true, effects = true, hud = true, targetHud = true;
    private static final Identifier PIC = Identifier.of("snowvisual", "textures/kill.png");
    private static final SoundEvent RING = SoundEvent.of(Identifier.of("snowvisual", "ring"));
    private final Map<PlayerEntity, Long> hits = new HashMap<>();
    private static long shown;
    private static PlayerEntity target;
    private static long targetTime;

    @Override public void onInitializeClient() {
        Theme.load();
        KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding("Snow Visual menu",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.MISC));
        AttackEntityCallback.EVENT.register((p, world, hand, e, hit) -> {
            if (world.isClient() && e instanceof PlayerEntity victim) {
                hits.put(victim, System.currentTimeMillis());
                target = victim;
                targetTime = System.currentTimeMillis();
            }
            return ActionResult.PASS;
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.wasPressed()) mc.setScreen(new MenuScreen());
            if (mc.world == null) { hits.clear(); target = null; return; }
            long now = System.currentTimeMillis();
            hits.entrySet().removeIf(en -> {
                if (now - en.getValue() > 5000) return true;
                if (en.getKey().isDead() || en.getKey().getHealth() <= 0) { celebrate(); return true; }
                return false;
            });
        });
        HudElementRegistry.addLast(Identifier.of("snowvisual", "hud"), (ctx, tick) -> draw(ctx));
    }

    public static void celebrate() {
        shown = System.currentTimeMillis();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (sound && mc.player != null) mc.player.playSound(RING, 1f, 1f);
    }

    private static void draw(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        if (hud && mc.player != null) {
            ctx.fill(4, 4, 150, 30, Theme.bg(0x90));
            ctx.drawTextWithShadow(mc.textRenderer, "Snow Visual | FPS " + mc.getCurrentFps(), 8, 8, Theme.accent());
            ctx.drawTextWithShadow(mc.textRenderer, "XYZ " + mc.player.getBlockPos().toShortString(), 8, 19, 0xFFFFFFFF);
        }
        if (targetHud && target != null && System.currentTimeMillis() - targetTime < 3000) {
            int x = w / 2 + 20, y = h / 2 + 20;
            ctx.fill(x, y, x + 110, y + 30, Theme.bg(0xA0));
            ctx.drawTextWithShadow(mc.textRenderer, target.getName(), x + 5, y + 5, 0xFFFFFFFF);
            float hp = Math.min(1f, target.getHealth() / target.getMaxHealth());
            ctx.fill(x + 5, y + 19, x + 5 + (int) (100 * hp), y + 24, Theme.accent());
        }
        long t = System.currentTimeMillis() - shown;
        if (!image || t > 2500) return;
        if (effects) {
            for (int i = 0; i < 90; i++) {   // конфетти и снег
                Random r = new Random(i);
                double a = r.nextDouble() * 6.283, s = 40 + r.nextInt(180), sec = t / 1000.0;
                int x = (int) (w / 2 + Math.cos(a) * s * sec);
                int y = (int) (h / 2 + Math.sin(a) * s * sec + 60 * sec * sec);
                int c = new int[]{0xFFFF4D6D, 0xFFFFD23F, Theme.accent(), 0xFFFFFFFF}[i % 4];
                ctx.fill(x, y, x + 3, y + 3, c);
            }
        }
        float pop = effects ? (float) (1 - Math.exp(-t / 90.0) * Math.cos(t / 60.0)) : 1f;
        float angle = effects ? (float) (Math.sin(t / 70.0) * 0.15 * Math.exp(-t / 900.0)) : 0f;
        int size = Math.min(w, h) / 2;
        int alpha = (int) (255 * Math.min(1f, (2500 - t) / 400f));
        var m = ctx.getMatrices();
        m.pushMatrix();
        m.translate(w / 2f, h / 2f);
        m.rotate(angle);
        m.scale(Math.max(0.01f, pop), Math.max(0.01f, pop));
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, PIC, -size / 2, -size / 2, 0, 0,
                size, size, size, size, (alpha << 24) | 0xFFFFFF);
        m.popMatrix();
    }
}
