package shim.net.minecraft.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.texture.TextureManager;

import shim.net.minecraft.client.font.TextRenderer;
import shim.net.minecraft.client.render.RenderTickCounter;
import shim.net.minecraft.client.render.item.ItemRenderer;

/**
 * Backport shim for {@code net.minecraft.client.MinecraftClient}, wrapping 1.12.2's {@code Minecraft}.
 *
 * <p>EMI reads {@code world}/{@code player}/{@code currentScreen}/{@code textRenderer} as <em>fields</em>
 * (modern MinecraftClient exposes them as public fields) and caches the {@code getInstance()} result in
 * static fields (e.g. {@code EmiScreenManager.client}, {@code EmiApi.client}). On modern MC that is safe
 * because {@code getInstance()} returns the one live singleton whose fields the game mutates in place.
 *
 * <p>This shim must preserve that invariant: a single shared instance whose fields are a LIVE VIEW of
 * {@code Minecraft.getMinecraft()}, re-synced via {@link #refresh()}. An earlier version returned a fresh
 * <em>frozen</em> snapshot per call, which froze {@code currentScreen}/{@code player} at first class-load
 * (world load, no GUI open) and silently killed every overlay hover/click read. {@link #refresh()} is
 * called once per frame and on each overlay input from the mixins, so cached references stay current.
 */
public class MinecraftClient {
    public static final boolean IS_SYSTEM_MAC =
            shim.net.minecraft.util.Util.getOperatingSystem() == shim.net.minecraft.util.Util.OperatingSystem.OSX;

    private static final MinecraftClient INSTANCE = new MinecraftClient();

    public WorldClient world;
    public EntityPlayerSP player;
    public GuiScreen currentScreen;
    public TextRenderer textRenderer;

    private MinecraftClient() {
        sync();
    }

    /** Re-sync the live-view fields to the current {@code Minecraft} state and return the shared instance. */
    public static MinecraftClient refresh() {
        INSTANCE.sync();
        return INSTANCE;
    }

    private void sync() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null) {
            return;
        }
        this.world = mc.world;
        this.player = mc.player;
        this.currentScreen = mc.currentScreen;
        // fontRenderer is a stable singleton; wrap it once (it may be null very early at class-load).
        if (this.textRenderer == null && mc.fontRenderer != null) {
            this.textRenderer = new TextRenderer(mc.fontRenderer);
        }
    }

    public static MinecraftClient getInstance() {
        return refresh();
    }

    /** The underlying 1.12.2 client. */
    public Minecraft raw() {
        return Minecraft.getMinecraft();
    }

    public ItemRenderer getItemRenderer() {
        return new ItemRenderer(Minecraft.getMinecraft().getRenderItem());
    }

    public RenderTickCounter getRenderTickCounter() {
        return new RenderTickCounter();
    }

    public TextureManager getTextureManager() {
        return Minecraft.getMinecraft().getTextureManager();
    }

    public shim.net.minecraft.client.sound.SoundManager getSoundManager() {
        return new shim.net.minecraft.client.sound.SoundManager();
    }

    public shim.net.minecraft.client.util.Window getWindow() {
        return new shim.net.minecraft.client.util.Window();
    }

    public boolean isOnThread() {
        return Minecraft.getMinecraft().isCallingFromMinecraftThread();
    }

    public void setScreen(GuiScreen screen) {
        Minecraft.getMinecraft().displayGuiScreen(screen);
    }
}
