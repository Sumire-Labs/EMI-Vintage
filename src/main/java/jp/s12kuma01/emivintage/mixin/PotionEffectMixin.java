package jp.s12kuma01.emivintage.mixin;

import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Companion to {@link ItemStackMixin} for {@code PotionEffectTransformer} (a
 * {@code FieldRedirectTransformer} on {@code PotionEffect}, field type {@code Potion},
 * bypass {@code getPotionRaw}). The Cleanroom dev jar is missing {@code getPotionRaw()},
 * so the transformer would redirect {@code getPotion()}'s own field read into a
 * {@code getPotion()} call. Re-introduce the raw accessor and route the getter through it.
 */
@Mixin(PotionEffect.class)
public abstract class PotionEffectMixin {
    @Shadow
    @Final
    private Potion potion;

    public Potion getPotionRaw() {
        return this.potion;
    }

    @Overwrite
    public Potion getPotion() {
        return this.getPotionRaw();
    }
}
