package io.github.hajdragon.mjolnir.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.hajdragon.mjolnir.ThrownMjolnir;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ThrownItemRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Matrix4f;

public class ThrownMjolnirRenderer extends EntityRenderer<ThrownMjolnir, ThrownMjolnirRenderer.State> {
	private static final float SPIN_DEGREES_PER_TICK = 40.0F;

	private final ItemModelResolver itemModelResolver;

	public ThrownMjolnirRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.itemModelResolver = context.getItemModelResolver();
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(ThrownMjolnir entity, State state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.yRot = entity.getYRot(partialTicks);
		this.itemModelResolver.updateForNonLiving(state.item, entity.getItem(), ItemDisplayContext.NONE, entity);
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
		poseStack.pushPose();
		poseStack.translate(0.0F, state.boundingBoxHeight / 2.0F, 0.0F);
		// The model's head lies along X: point it along the flight path, then tumble end over end.
		// mulPose(Matrix4fc) exists in both 26.2 and 26.3; the quaternion overloads do not.
		poseStack.mulPose(new Matrix4f()
				.rotationY((state.yRot - 90.0F) * Mth.DEG_TO_RAD)
				.rotateZ(-state.ageInTicks * SPIN_DEGREES_PER_TICK * Mth.DEG_TO_RAD));
		state.item.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
		poseStack.popPose();
		super.submit(state, poseStack, submitNodeCollector, camera);
	}

	public static class State extends ThrownItemRenderState {
		float yRot;
	}
}
