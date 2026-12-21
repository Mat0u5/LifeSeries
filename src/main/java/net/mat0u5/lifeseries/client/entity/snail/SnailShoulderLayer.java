package net.mat0u5.lifeseries.client.entity.snail;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mat0u5.lifeseries.client.features.abilities.SnailProtectClient;
import net.mat0u5.lifeseries.client.render.ClientRenderer;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

//? if <= 1.21.9 {
/*import net.minecraft.client.model.PlayerModel;
*///?} else {
import net.minecraft.client.model.player.PlayerModel;
//?}
//? if <= 1.21 {
/*import net.mat0u5.lifeseries.entity.snail.Snail;
import net.minecraft.client.player.AbstractClientPlayer;
*///?} else {
import net.mat0u5.matlib.client.utils.interfaces.IEntityRenderState;
//?}
//? if <= 1.21.6 {
/*import net.minecraft.client.renderer.MultiBufferSource;
*///?} else {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
//?}
//? if >= 1.21.2 && <= 1.21.6
//import net.minecraft.client.renderer.entity.state.PlayerRenderState;

//? if <= 1.21 {
/*public class SnailShoulderLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
	private final SnailModel<Snail> model;

	public SnailShoulderLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> renderer, EntityModelSet modelSet) {
		super(renderer);
		model = new SnailModel<>(modelSet.bakeLayer(SnailModel.SNAIL));
		model.hideFlyingParts(true, true);
	}

	@Override
	public void render(PoseStack poseStack, MultiBufferSource buffer, int light, AbstractClientPlayer player, float limbSwing, float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch) {
*///?} else {
//? if <= 1.21.6 {
/*public class SnailShoulderLayer extends RenderLayer<PlayerRenderState, PlayerModel> {
*///?} else {
public class SnailShoulderLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
//?}
	private static final SnailRenderState SNAIL_STATE = new SnailRenderState();

	private final SnailModel model;

	//? if <= 1.21.6 {
	/*public SnailShoulderLayer(RenderLayerParent<PlayerRenderState, PlayerModel> renderer, EntityModelSet modelSet) {
	*///?} else {
	public SnailShoulderLayer(RenderLayerParent<AvatarRenderState, PlayerModel> renderer, EntityModelSet modelSet) {
	//?}
		super(renderer);
		model = new SnailModel(modelSet.bakeLayer(SnailModel.SNAIL));
	}

	@Override
	//? if <= 1.21.6 {
	/*public void render(PoseStack poseStack, MultiBufferSource buffer, int light, PlayerRenderState state, float yRot, float xRot) {
	*///?} else {
	public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, AvatarRenderState state, float yRot, float xRot) {
	//?}
		if (!(state instanceof IEntityRenderState accessor) || !(accessor.ml$getEntity() instanceof Player player)) return;
//?}
		SnailProtectClient.ShoulderSnail snail = SnailProtectClient.getShoulderSnail(player);
		if (snail == null) return;

		float size = SnailProtectClient.SNAIL_SHOULDER_SIZE * snail.calculateGrowthPercentage();
		ItemStack chestItem = player.getItemBySlot(EquipmentSlot.CHEST);
		boolean noArmor = chestItem.isEmpty() || chestItem.is(Items.ELYTRA) || ClientRenderer.shouldHideEquipmentClient(player, EquipmentSlot.CHEST, chestItem);
		float yOffset = noArmor ? 0 : 1; // In pixels

		poseStack.pushPose();
		//? if >= 1.21.2
		getParentModel().root().translateAndRotate(poseStack);
		getParentModel().body.translateAndRotate(poseStack);
		poseStack.translate(0.4F, -yOffset / 16, 0.05F);
		poseStack.scale(size, size, size);
		poseStack.translate(0, -1.5F, 0);

		RenderType renderType = model.renderType(snail.texture());
		//? if <= 1.20.5 {
		/*model.renderToBuffer(poseStack, buffer.getBuffer(renderType), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
		*///?} else if <= 1.21 {
		/*model.renderToBuffer(poseStack, buffer.getBuffer(renderType), light, OverlayTexture.NO_OVERLAY);
		*///?} else if <= 1.21.6 {
		/*model.setupAnim(SNAIL_STATE);
		model.renderToBuffer(poseStack, buffer.getBuffer(renderType), light, OverlayTexture.NO_OVERLAY);
		*///?} else if <= 26.2 {
		/*collector.submitModel(model, SNAIL_STATE, poseStack, renderType, light, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
		*///?} else {
		collector.submitModel(model, SNAIL_STATE, poseStack, renderType, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
		//?}
		poseStack.popPose();
	}
}
