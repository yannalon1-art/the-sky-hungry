package com.theskyhungry.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

public final class AshParticle extends TextureSheetParticle {
    private final SpriteSet sprites;
    private AshParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd, SpriteSet sprites) {
        super(level, x, y, z, xd, yd, zd);
        this.sprites = sprites; setSpriteFromAge(sprites);
        this.xd = xd; this.yd = yd; this.zd = zd;
        this.gravity = -0.015F; this.lifetime = 100; this.quadSize = 0.09F;
        this.alpha = 0.8F; this.rCol = 0.16F; this.gCol = 0.14F; this.bCol = 0.14F;
    }
    @Override public void tick() {
        super.tick(); this.yd += 0.002D; this.xd *= 0.98D; this.zd *= 0.98D;
        this.alpha = Math.max(0.0F, 0.8F * (1.0F - (float) age / lifetime)); setSpriteFromAge(sprites);
    }
    @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }
    public static final class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        public Provider(SpriteSet sprites) { this.sprites = sprites; }
        @Override public AshParticle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
            return new AshParticle(level, x, y, z, xd, yd, zd, sprites);
        }
    }
}
