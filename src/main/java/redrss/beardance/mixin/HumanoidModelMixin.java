package redrss.beardance.mixin;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import redrss.beardance.BearDance;

// HumanoidModel, а не PlayerModel: так вместе с игроком танцует и его броня.
@Mixin(HumanoidModel.class)
public class HumanoidModelMixin {
	/** Длина цикла (левая + правая нога) в тиках: 1.15 с, как в видео. */
	private static final float CYCLE = 23.0F;

	@Inject(
			method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V",
			at = @At("TAIL"))
	private void beardance$dance(HumanoidRenderState state, CallbackInfo ci) {
		if (!(state instanceof AvatarRenderState avatar) || !BearDance.isDancing(avatar.id)) {
			return;
		}
		HumanoidModel<?> model = (HumanoidModel<?>) (Object) this;

		float phase = BearDance.danceTime(state.ageInTicks) / CYCLE * Mth.TWO_PI;
		float swing = Mth.sin(phase);
		float bounce = Math.abs(swing);
		float armBob = Mth.sin(phase * 2.0F) * 0.12F;

		// лапы вытянуты перед собой
		model.rightArm.xRot = -1.40F + armBob;
		model.leftArm.xRot = -1.40F + armBob;
		model.rightArm.yRot = -0.10F;
		model.leftArm.yRot = 0.10F;
		model.rightArm.zRot = 0.05F;
		model.leftArm.zRot = -0.05F;

		// ноги по очереди выбрасываются вперёд
		model.rightLeg.xRot = -Math.max(0.0F, swing) * 0.95F;
		model.leftLeg.xRot = -Math.max(0.0F, -swing) * 0.95F;
		model.rightLeg.yRot = 0.0F;
		model.leftLeg.yRot = 0.0F;

		// довольная морда задрана вверх и чуть покачивается
		model.head.xRot = -0.25F + bounce * 0.10F;
		model.head.yRot = 0.0F;
		model.head.zRot = swing * 0.08F;

		// подпрыгивание всего тела (в модели ось Y смотрит вниз)
		model.root().y -= bounce * 1.2F;
	}
}
