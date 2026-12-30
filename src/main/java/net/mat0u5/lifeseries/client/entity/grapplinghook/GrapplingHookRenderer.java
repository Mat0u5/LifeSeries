package net.mat0u5.lifeseries.client.entity.grapplinghook;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.mat0u5.lifeseries.entity.grapplinghook.GrapplingHook;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

//? if <= 1.21.6 {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
*///?}
//? if >= 1.21.2
import net.minecraft.client.renderer.entity.state.ThrownItemRenderState;
//? if >= 1.21.9 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
//?}
//? if = 1.21.9
//import net.minecraft.client.renderer.rendertype.RenderType;
//? if >= 1.21.11
import net.minecraft.client.renderer.rendertype.RenderTypes;

// Very similar to vanilla FishingHookRenderer
public class GrapplingHookRenderer extends ThrownItemRenderer<GrapplingHook> {
	private static final double VIEW_BOBBING_SCALE = 960.0;

	public GrapplingHookRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	//? if <= 1.21 {
	/*@Override
	public void render(GrapplingHook entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int light) {
		super.render(entity, yaw, partialTicks, poseStack, buffers, light);
		Vec3 lineOriginOffset = getLineOriginOffset(entity, partialTicks);
		if (lineOriginOffset == null) return;
		renderLine(poseStack, buffers, lineOriginOffset);
	}
	*///?} else {
	public static class GrapplingHookRenderState extends ThrownItemRenderState {
		@Nullable
		public Vec3 lineOriginOffset;
	}

	@Override
	public GrapplingHookRenderState createRenderState() {
		return new GrapplingHookRenderState();
	}

	@Override
	public void extractRenderState(GrapplingHook entity, ThrownItemRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		if (state instanceof GrapplingHookRenderState hookState) {
			hookState.lineOriginOffset = getLineOriginOffset(entity, partialTicks);
		}
	}

	@Override
	protected boolean affectedByCulling(GrapplingHook entity) {
		return false;
	}
	//?}

	//? if >= 1.21.2 && <= 1.21.6 {
	/*@Override
	public void render(ThrownItemRenderState state, PoseStack poseStack, MultiBufferSource buffers, int light) {
		super.render(state, poseStack, buffers, light);
		if (!(state instanceof GrapplingHookRenderState hookState) || hookState.lineOriginOffset == null) return;
		renderLine(poseStack, buffers, hookState.lineOriginOffset);
	}
	*///?} else if >= 1.21.9 {
	@Override
	public void submit(ThrownItemRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
		super.submit(state, poseStack, submitNodeCollector, camera);
		if (!(state instanceof GrapplingHookRenderState hookState) || hookState.lineOriginOffset == null) return;
		submitLine(poseStack, submitNodeCollector, hookState.lineOriginOffset);
	}
	//?}

	//? if <= 1.21.6 {
	/*public static void renderLine(PoseStack poseStack, MultiBufferSource buffers, Vec3 lineOriginOffset) {
		float xa = (float) lineOriginOffset.x;
		float ya = (float) lineOriginOffset.y;
		float za = (float) lineOriginOffset.z;
		VertexConsumer buffer = buffers.getBuffer(RenderType.lineStrip());
		PoseStack.Pose pose = poseStack.last();
		int steps = 16;
		for (int i = 0; i <= steps; i++) {
			stringVertex(xa, ya, za, buffer, pose, fraction(i, steps), fraction(i + 1, steps), 1);
		}
	}
	*///?} else {
	public static void submitLine(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, Vec3 lineOriginOffset) {
		float xa = (float) lineOriginOffset.x;
		float ya = (float) lineOriginOffset.y;
		float za = (float) lineOriginOffset.z;
		//? if <= 1.21.9 {
		/*float width = 1;
		submitNodeCollector.submitCustomGeometry(poseStack, RenderType.lines(), (pose, buffer) -> {
		*///?} else if <= 1.21.11 {
		/*float width = Minecraft.getInstance().getWindow().getAppropriateLineWidth();
		submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.lines(), (pose, buffer) -> {
		*///?} else if <= 26.1 {
		/*float width = Minecraft.getInstance().gameRenderer.getGameRenderState().windowRenderState.appropriateLineWidth;
		submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.lines(), (pose, buffer) -> {
		*///?} else {
		float width = Minecraft.getInstance().gameRenderer.gameRenderState().windowRenderState.appropriateLineWidth;
		submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.lines(), (pose, buffer) -> {
		//?}
			int steps = 16;
			for (int i = 0; i < steps; i++) {
				float a0 = fraction(i, steps);
				float a1 = fraction(i + 1, steps);
				stringVertex(xa, ya, za, buffer, pose, a0, a1, width);
				stringVertex(xa, ya, za, buffer, pose, a1, a0, width);
			}
		});
	}
	//?}

	@Nullable
	private Vec3 getLineOriginOffset(GrapplingHook entity, float partialTicks) {
		Player owner = entity.getPlayerOwner();
		if (owner == null) return null;
		return getLineOriginOffset(owner, getHoldingArm(owner), entity.getPosition(partialTicks), partialTicks);
	}

	public static Vec3 getLineOriginOffset(Player owner, HumanoidArm arm, Vec3 linePos, float partialTicks) {
		//? if <= 26.2 {
		/*float swing = owner.getAttackAnim(partialTicks);
		*///?} else {
		float swing = owner.getSwingAnimation(partialTicks);
		//?}
		float swing2 = Mth.sin(Mth.sqrt(swing) * (float) Math.PI);
		Vec3 playerPos = getPlayerHandPos(owner, arm, swing2, partialTicks);
		return playerPos.subtract(linePos.add(0.0, 0.25, 0.0));
	}

	public static HumanoidArm getHoldingArm(Player owner) {
		return owner.getMainHandItem().getItem() instanceof CrossbowItem ? owner.getMainArm() : owner.getMainArm().getOpposite();
	}

	private static Vec3 getPlayerHandPos(Player owner, HumanoidArm arm, float swing, float partialTicks) {
		EntityRenderDispatcher entityRenderDispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
		int invert = arm == HumanoidArm.RIGHT ? 1 : -1;
		if (entityRenderDispatcher.options.getCameraType().isFirstPerson() && owner == Minecraft.getInstance().player) {
			float fov = entityRenderDispatcher.options.fov().get().intValue();
			double viewBobbingScale = VIEW_BOBBING_SCALE / fov;
			//? if <= 1.21.11 {
			/*Vec3 viewVec = entityRenderDispatcher.camera.getNearPlane()
			*///?} else {
			Vec3 viewVec = entityRenderDispatcher.camera.getNearPlane(fov)
			//?}
					.getPointOnPlane(invert * 0.525F, -0.1F)
					.scale(viewBobbingScale)
					.yRot(swing * 0.5F)
					.xRot(-swing * 0.7F);
			return owner.getEyePosition(partialTicks).add(viewVec);
		}
		float ownerYRot = Mth.lerp(partialTicks, owner.yBodyRotO, owner.yBodyRot) * (float) (Math.PI / 180.0);
		double sin = Mth.sin(ownerYRot);
		double cos = Mth.cos(ownerYRot);
		float playerScale = owner.getScale();
		double rightOffset = invert * 0.35 * playerScale;
		double forwardOffset = 0.8 * playerScale;
		float yOffset = owner.isCrouching() ? -0.1875F : 0.0F;
		return owner.getEyePosition(partialTicks)
				.add(-cos * rightOffset - sin * forwardOffset, yOffset - 0.45 * playerScale, -sin * rightOffset + cos * forwardOffset);
	}

	private static float fraction(int i, int steps) {
		return (float) i / steps;
	}

	private static void stringVertex(float xa, float ya, float za, VertexConsumer stringBuffer, PoseStack.Pose stringPose, float aa, float nexta, float width) {
		float x = xa * aa;
		float y = ya * (aa * aa + aa) * 0.5F + 0.25F;
		float z = za * aa;
		float nx = xa * nexta - x;
		float ny = ya * (nexta * nexta + nexta) * 0.5F + 0.25F - y;
		float nz = za * nexta - z;
		float length = Mth.sqrt(nx * nx + ny * ny + nz * nz);
		nx /= length;
		ny /= length;
		nz /= length;
		//? if <= 1.20.3 {
		/*stringBuffer.vertex(stringPose.pose(), x, y, z).color(0, 0, 0, 255).normal(stringPose.normal(), nx, ny, nz).endVertex();
		*///?} else if <= 1.20.5 {
		/*stringBuffer.vertex(stringPose, x, y, z).color(0, 0, 0, 255).normal(stringPose, nx, ny, nz).endVertex();
		*///?} else if <= 1.21.9 {
		/*stringBuffer.addVertex(stringPose, x, y, z).setColor(-16777216).setNormal(stringPose, nx, ny, nz);
		*///?} else {
		stringBuffer.addVertex(stringPose, x, y, z).setColor(-16777216).setNormal(stringPose, nx, ny, nz).setLineWidth(width);
		//?}
	}
}
