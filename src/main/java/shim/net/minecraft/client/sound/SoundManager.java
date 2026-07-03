package shim.net.minecraft.client.sound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;

/**
 * Backport shim for {@code net.minecraft.client.sound.SoundManager}. EMI calls {@code play(sound)};
 * maps to 1.12.2's {@code SoundHandler.playSound}.
 */
public class SoundManager {
    public void play(ISound sound) {
        Minecraft.getMinecraft().getSoundHandler().playSound(sound);
    }
}
