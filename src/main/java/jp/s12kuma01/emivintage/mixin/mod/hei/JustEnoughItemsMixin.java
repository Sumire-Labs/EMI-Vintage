package jp.s12kuma01.emivintage.mixin.mod.hei;

import jp.s12kuma01.emivintage.EmiVintage;
import mezz.jei.JustEnoughItems;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * MOD-phase smoke test: only applied when HadEnoughItems (modid {@code jei}) is
 * present (gated by {@link jp.s12kuma01.emivintage.ModMixinConfigPlugin}).
 * Targets HEI's main mod class with {@code remap = false} (HEI is not a vanilla class).
 */
@Mixin(value = JustEnoughItems.class, remap = false)
public class JustEnoughItemsMixin {
    @Inject(method = "preInit", at = @At("HEAD"))
    public void emivintage$onHeiPreInit(FMLPreInitializationEvent event, CallbackInfo ci) {
        EmiVintage.LOGGER.info("[EMI Vintage] HEI detected — JustEnoughItemsMixin applied (MOD phase OK)");
    }
}
