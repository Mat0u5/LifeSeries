package net.mat0u5.lifeseries.client.particle;

import net.mat0u5.lifeseries.client.render.ClientRenderer;
import net.mat0u5.lifeseries.utils.other.IdentifierHelper;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;

//? if <= 1.21.6 {
/*import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
*///?} else {
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.util.RandomSource;
//?}

//? if <= 1.21.6 {
/*public class SecondWindSteamParticle extends TextureSheetParticle {
*///?} else {
public class SecondWindSteamParticle extends SingleQuadParticle {
//?}
    private static final int SPRITES = 8;
    private static final int CURVE_TICKS = 7;

    private final TextureAtlasSprite[] sprites;
    private final double spreadX;
    private final double spreadZ;
    private final double height;

    private SecondWindSteamParticle(ClientLevel level, double x, double y, double z, double spreadX, double height, double spreadZ, TextureAtlasSprite[] sprites) {
        //? if <= 1.21.6 {
        /*super(level, x, y, z);
        this.setSprite(sprites[0]);
        *///?} else {
        super(level, x, y, z, sprites[0]);
        //?}
        this.sprites = sprites;
        this.spreadX = spreadX;
        this.spreadZ = spreadZ;
        this.height = height;
        this.hasPhysics = false;
        this.gravity = 0.0F;
        this.friction = 0.75F;
        this.quadSize = 0.1F * (random.nextFloat() * random.nextFloat() * 4.0F + 2.0F);
        this.lifetime = CURVE_TICKS + 8 + random.nextInt(6);
        float brightness = 0.7F + random.nextFloat() * 0.3F;
        this.setColor(brightness, brightness, brightness);
    }

    @Override
    public void tick() {
        if (age < CURVE_TICKS) {
            double from = Math.PI / 2 * age / CURVE_TICKS;
            double to = Math.PI / 2 * (age + 1) / CURVE_TICKS;
            double side = Math.cos(from) - Math.cos(to);
            this.xd = spreadX * side;
            this.yd = height * (Math.sin(from) - Math.sin(to));
            this.zd = spreadZ * side;
        }
        else {
            this.yd += 0.025;
        }
        super.tick();
        this.setSprite(sprites[Math.min(age * SPRITES / lifetime, SPRITES - 1)]);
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

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        //? if <= 1.21.6 {
        /*@Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
        *///?} else {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xd, double yd, double zd, RandomSource random) {
        //?}
            TextureAtlasSprite[] sprites = new TextureAtlasSprite[SPRITES];
            for (int i = 0; i < SPRITES; i++) {
                sprites[i] = ClientRenderer.getParticleSprite(IdentifierHelper.of("minecraft", "generic_" + (SPRITES - 1 - i)));
                if (ClientRenderer.isMissing(sprites[i])) return null;
            }
            return new SecondWindSteamParticle(level, x, y, z, xd, yd, zd, sprites);
        }
    }
}
