package com.modderg.tameablebeasts.client.particles.custom;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class CitrineParticles extends TextureSheetParticle {
  protected CitrineParticles(
      ClientLevel level,
      double xCord,
      double YCord,
      double ZCord,
      SpriteSet spriteSet,
      double xd,
      double yd,
      double zd) {
    super(level, xCord, YCord, ZCord, xd, yd, zd);
    this.friction = 0.8F;
    this.xd = xd;
    this.yd = yd;
    this.zd = zd;
    this.quadSize *= 0.25F;
    this.lifetime = 20;
    this.setSpriteFromAge(spriteSet);
    this.rCol = 1.0F;
    this.gCol = 1.0F;
    this.bCol = 1.0F;
  }

  public void tick() {
    super.tick();
  }

  public ParticleRenderType getRenderType() {
    return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
  }

  public void render(VertexConsumer p_107678_, Camera p_107679_, float p_107680_) {
    super.render(p_107678_, p_107679_, p_107680_);
  }

  protected int getLightColor(float p_107249_) {
    return 15728880;
  }

  @OnlyIn(Dist.CLIENT)
  public static class Provider implements ParticleProvider<SimpleParticleType> {
    private final SpriteSet sprites;

    public Provider(SpriteSet spriteSet) {
      this.sprites = spriteSet;
    }

    public Particle createParticle(
        SimpleParticleType particleType,
        ClientLevel level,
        double x,
        double y,
        double z,
        double dx,
        double dy,
        double dz) {
      return new CitrineParticles(level, x, y, z, this.sprites, dx, dy, dz);
    }
  }
}
