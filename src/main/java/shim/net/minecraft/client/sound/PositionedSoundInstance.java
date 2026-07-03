package shim.net.minecraft.client.sound;

import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.SoundEvent;

/**
 * Backport shim for {@code net.minecraft.client.sound.PositionedSoundInstance}. EMI uses
 * {@code PositionedSoundInstance.master(event, pitch)} for UI clicks; maps to 1.12.2's
 * {@code PositionedSoundRecord.getMasterRecord}.
 */
public final class PositionedSoundInstance {
    private PositionedSoundInstance() {}

    public static ISound master(SoundEvent event, float pitch) {
        return PositionedSoundRecord.getMasterRecord(event, pitch);
    }
}
