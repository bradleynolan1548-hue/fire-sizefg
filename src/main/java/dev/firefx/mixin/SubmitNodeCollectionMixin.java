package dev.firefx.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.firefx.FireFxClient;
import dev.firefx.FireFxConfig;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Every burning entity's flame goes through submitFlame. The pose is at the entity's feet,
 * so scaling it here grows/shrinks the fire around the feet.
 */
@Mixin(SubmitNodeCollection.class)
public class SubmitNodeCollectionMixin {

	@WrapMethod(method = "submitFlame")
	private void firefx$scaleFlame(PoseStack poseStack, EntityRenderState state, Quaternionf rotation,
								   Operation<Void> original) {
		FireFxConfig c = FireFxConfig.get();
		if (!c.enabled) {
			original.call(poseStack, state, rotation);
			return;
		}

		boolean self = FireFxClient.isSelf(state);
		if (self ? c.hideSelf : c.hideOthers) {
			return;
		}

		float w = self ? c.selfWidth : c.othersWidth;
		float h = self ? c.selfHeight : c.othersHeight;
		float y = self ? c.selfOffsetY : c.othersOffsetY;

		if (w == 1.0f && h == 1.0f && y == 0.0f) {
			original.call(poseStack, state, rotation);
			return;
		}

		poseStack.pushPose();
		poseStack.translate(0.0f, y, 0.0f);
		poseStack.scale(w, h, w);
		original.call(poseStack, state, rotation);
		poseStack.popPose();
	}
}
