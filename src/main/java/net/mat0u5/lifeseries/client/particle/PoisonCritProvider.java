package net.mat0u5.lifeseries.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;

//? if >= 1.21.9
import net.minecraft.util.RandomSource;

// Vanilla crit praticle but dark green
public class PoisonCritProvider implements ParticleProvider<SimpleParticleType> {
    @Override
    //? if <= 1.21.6 {
    /*public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
    *///?} else {
    public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xd, double yd, double zd, RandomSource random) {
    //?}
        Particle crit = Minecraft.getInstance().particleEngine.createParticle(ParticleTypes.CRIT, x, y, z, xd, yd, zd);
        if (crit instanceof SingleQuadParticle coloured) {
            coloured.setColor(0.05F, 0.45F, 0.1F);
        }
        return null;
    }
}
