package dev.emi.emi.screen;

import java.util.List;
import java.util.Set;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

import dev.emi.emi.api.stack.EmiIngredient;
import shim.net.minecraft.client.gui.DrawContext;
import shim.net.minecraft.client.render.VertexConsumerProvider;

/**
 * v1 NON-BATCHED reimplementation. EMI's real StackBatcher bakes item rendering into per-RenderLayer
 * {@code VertexBuffer}s (1.15+ pipeline) for the sidebar grids. 1.12.2 is immediate-mode, so this
 * renders each stack directly ({@code useBatchedRenderer=false} semantics): {@link #render} delegates to
 * {@code stack.render(...)} and {@link #draw} is a no-op. {@link ClaimedCollection} keeps the same
 * claim/unclaim pooling surface EmiScreenManager uses, just without the buffer leak it works around.
 *
 * <p>The {@link Batchable} contract is kept for {@code ItemEmiStack} (it reports unbatchable on 1.12.2).
 * GL-bound; visual needs runClient.
 */
public class StackBatcher {

	public interface Batchable {
		boolean isSideLit();

		boolean isUnbatchable();

		void setUnbatchable();

		void renderForBatch(VertexConsumerProvider vcp, DrawContext draw, int x, int y, int z, float delta);
	}

	private int x;
	private int y;
	private int z;

	public static boolean isEnabled() {
		// Batched rendering is disabled on the 1.12.2 backport (immediate-mode path).
		return false;
	}

	public boolean isPopulated() {
		return false;
	}

	/** Batched-path marker; no-op in the non-batched reimplementation. */
	public void repopulate() {
	}

	public void begin(int x, int y, int z) {
		this.x = x;
		this.y = y;
		this.z = z;
	}

	public void render(EmiIngredient stack, DrawContext draw, int x, int y, float delta) {
		render(stack, draw, x, y, delta, -1 ^ EmiIngredient.RENDER_AMOUNT);
	}

	public void render(EmiIngredient stack, DrawContext draw, int x, int y, float delta, int flags) {
		stack.render(draw, x, y, delta, flags);
	}

	/** Batched flush; nothing to draw in immediate mode. */
	public void draw() {
	}

	// EMI pools batchers to avoid a vanilla BufferBuilder leak; the pool is kept (cheap) even though
	// the batchers themselves no longer hold buffers.
	public static class ClaimedCollection {
		private final Set<StackBatcher> claimed = Sets.newHashSet();
		private final List<StackBatcher> unclaimed = Lists.newArrayList();

		public StackBatcher claim() {
			synchronized (this) {
				StackBatcher batcher;
				if (unclaimed.isEmpty()) {
					batcher = new StackBatcher();
				} else {
					batcher = unclaimed.remove(unclaimed.size() - 1);
				}
				claimed.add(batcher);
				return batcher;
			}
		}

		public void unclaim(StackBatcher batcher) {
			synchronized (this) {
				claimed.remove(batcher);
				unclaimed.add(batcher);
			}
		}

		public void unclaimAll() {
			synchronized (this) {
				unclaimed.addAll(claimed);
				claimed.clear();
			}
		}
	}
}
