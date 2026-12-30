package net.mat0u5.lifeseries.client.particle;

import net.mat0u5.lifeseries.client.render.ClientRenderer;
import net.mat0u5.lifeseries.utils.other.IdentifierHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.phys.Vec3;

//? if <= 1.21.6 {
/*import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
*///?} else {
import net.minecraft.client.particle.SingleQuadParticle;
//?}

//? if <= 1.21.6 {
/*public class SummonPetalParticle extends TextureSheetParticle {
*///?} else {
public class SummonPetalParticle extends SingleQuadParticle {
//?}
	private static final int SPRITES = 12;
	private static final double SPIN = 0.6;
	private static final double PULL = 0.004;

	private final Vec3 center;
	private final double fallSpeed;
	private final float rollSpeed;

	private SummonPetalParticle(ClientLevel level, Vec3 center, double x, double y, double z, double fallSpeed, int lifetime, TextureAtlasSprite sprite) {
		//? if <= 1.21.6 {
		/*super(level, x, y, z);
		this.setSprite(sprite);
		*///?} else {
		super(level, x, y, z, sprite);
		//?}
		this.center = center;
		this.fallSpeed = fallSpeed * (0.7 + random.nextFloat() * 0.6);
		this.rollSpeed = (random.nextFloat() - 0.5F) * 0.3F;
		this.lifetime = lifetime;
		this.gravity = 0;
		this.quadSize = random.nextBoolean() ? 0.05F : 0.075F;
		this.setSize(quadSize, quadSize);
	}

	public static void spawn(ClientLevel level, Vec3 center, double distance, double height, double fallSpeed, int lifetime) {
		TextureAtlasSprite sprite = ClientRenderer.getParticleSprite(IdentifierHelper.of("minecraft", "cherry_" + (int) (Math.random() * SPRITES)));
		if (ClientRenderer.isMissing(sprite)) return;
		double angle = Math.random() * Math.PI * 2;
		Minecraft.getInstance().particleEngine.add(new SummonPetalParticle(level, center, center.x + Math.cos(angle) * distance, center.y + height, center.z + Math.sin(angle) * distance, fallSpeed, lifetime, sprite));
	}

	@Override
	public void tick() {
		double dx = x - center.x;
		double dz = z - center.z;
		double distanceSq = dx * dx + dz * dz;
		double angle = SPIN / (1 + distanceSq);
		double scale = distanceSq > 1 ? 1 - PULL : 1;
		this.xd = (dx * Math.cos(angle) - dz * Math.sin(angle)) * scale - dx;
		this.zd = (dx * Math.sin(angle) + dz * Math.cos(angle)) * scale - dz;
		this.yd = -fallSpeed;
		this.oRoll = roll;
		this.roll += rollSpeed;
		super.tick();
		if (onGround) remove();
	}

	//? if <= 1.21.6 {
	/*@Override
	public ParticleRenderType getRenderType() {
		return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
	}
	*///?} else {
	@Override
	public SingleQuadParticle.Layer getLayer() {
		return SingleQuadParticle.Layer.OPAQUE;
	}
	//?}
}
