package shim.net.minecraft.client.render.model;

import java.util.List;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.util.EnumFacing;

/**
 * Backport shim for {@code net.minecraft.client.render.model.BakedModel}, wrapping 1.12.2's
 * {@code IBakedModel}. The modern flags EMI checks for batching — {@code isSideLit}, {@code hasDepth},
 * {@code isBuiltin} — don't exist on 1.12.2's interface; they are approximated from {@code isGui3d}/
 * {@code isBuiltInRenderer} (a gui3d model is the one that renders with depth + side lighting).
 */
public class BakedModel {
    private final IBakedModel raw;

    public BakedModel(IBakedModel raw) {
        this.raw = raw;
    }

    public IBakedModel raw() {
        return raw;
    }

    public List<BakedQuad> getQuads(IBlockState state, EnumFacing face, long seed) {
        return raw.getQuads(state, face, seed);
    }

    public boolean isSideLit() {
        return raw.isGui3d();
    }

    public boolean hasDepth() {
        return raw.isGui3d();
    }

    public boolean isBuiltin() {
        return raw.isBuiltInRenderer();
    }

    public boolean isGui3d() {
        return raw.isGui3d();
    }
}
