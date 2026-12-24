package net.mat0u5.lifeseries.registries;

import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.utils.other.IdentifierHelper;
import net.mat0u5.matlib.events.common.CommonRegistryEvents;
import net.mat0u5.matlib.registries.util.IdentifiedParticle;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ShriekParticleOption;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

import java.util.List;

public class ParticleRegistry {
    public static final SimpleParticleType TRIVIA_SPIRIT = new SimpleParticleType(false) {};
    public static final SimpleParticleType IN_BETWEEN_BACKGROUND = new SimpleParticleType(false) {};
    public static final SimpleParticleType IN_BETWEEN_BACKGROUND_TRIVIA = new SimpleParticleType(false) {};
    public static final SimpleParticleType IN_BETWEEN_RING_ACCENT = new SimpleParticleType(false) {};
    public static final SimpleParticleType IN_BETWEEN_PATH = new SimpleParticleType(false) {};
    public static final SimpleParticleType IN_BETWEEN_PATH_SMALL = new SimpleParticleType(false) {};
    public static final SimpleParticleType POISON_CRIT = new SimpleParticleType(false) {};
    public static final SimpleParticleType SECOND_WIND_STEAM = new SimpleParticleType(false) {};

    public static void registerParticles() {
        CommonRegistryEvents.PARTICLE.register(() -> List.of(
                new IdentifiedParticle(TRIVIA_SPIRIT, IdentifierHelper.lifeseries("trivia_spirit")),
                new IdentifiedParticle(IN_BETWEEN_BACKGROUND, IdentifierHelper.lifeseries("in_between_background")),
                new IdentifiedParticle(IN_BETWEEN_BACKGROUND_TRIVIA, IdentifierHelper.lifeseries("in_between_background_trivia")),
                new IdentifiedParticle(IN_BETWEEN_RING_ACCENT, IdentifierHelper.lifeseries("in_between_ring_accent")),
                new IdentifiedParticle(IN_BETWEEN_PATH, IdentifierHelper.lifeseries("in_between_path")),
                new IdentifiedParticle(IN_BETWEEN_PATH_SMALL, IdentifierHelper.lifeseries("in_between_path_small")),
                new IdentifiedParticle(POISON_CRIT, IdentifierHelper.lifeseries("poison_crit")),
                new IdentifiedParticle(SECOND_WIND_STEAM, IdentifierHelper.lifeseries("second_wind_steam"))
        ));
    }

    /*
        Encode and decode the particle to a shriek particle.. very hacky way to fix an issue with particle ids being mismatched on client-server without fabric api to fix it.
     */
    public static ParticleOptions toPacket(ParticleOptions particle) {
        Identifier id = BuiltInRegistries.PARTICLE_TYPE.getKey(particle.getType());
        if (id == null || !id.getNamespace().equals(LifeSeries.MOD_ID)) return particle;
        return new ShriekParticleOption(id.hashCode());
    }

    public static ParticleOptions fromPacket(ParticleOptions particle) {
        if (!(particle instanceof ShriekParticleOption shriek)) return particle;
        for (ParticleType<?> type : BuiltInRegistries.PARTICLE_TYPE) {
            if (type instanceof SimpleParticleType simple && BuiltInRegistries.PARTICLE_TYPE.getKey(type).hashCode() == shriek.getDelay()) {
                return simple;
            }
        }
        return particle;
    }
}
