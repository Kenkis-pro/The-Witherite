package com.thewitherite.client;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import com.mojang.blaze3d.vertex.PoseStack;

import java.util.List;

/**
 * Wraps a baked model together with its Christmas-textured twin. Which model
 * is used is decided at render time from {@link ClientHoliday}, so toggling
 * Christmas mode swaps textures instantly without reloading resources.
 */
public final class HolidayBakedModel implements BakedModel {
    private final BakedModel regular;
    private final BakedModel holiday;

    public HolidayBakedModel(BakedModel regular, BakedModel holiday) {
        this.regular = regular;
        this.holiday = holiday;
    }

    private BakedModel delegate() {
        return ClientHoliday.isActive() ? this.holiday : this.regular;
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand) {
        return this.delegate().getQuads(state, side, rand);
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand, ModelData data, RenderType renderType) {
        return this.delegate().getQuads(state, side, rand, data, renderType);
    }

    @Override
    public boolean useAmbientOcclusion() {
        return this.delegate().useAmbientOcclusion();
    }

    @Override
    public boolean useAmbientOcclusion(BlockState state) {
        return this.delegate().useAmbientOcclusion(state);
    }

    @Override
    public boolean useAmbientOcclusion(BlockState state, RenderType renderType) {
        return this.delegate().useAmbientOcclusion(state, renderType);
    }

    @Override
    public boolean isGui3d() {
        return this.delegate().isGui3d();
    }

    @Override
    public boolean usesBlockLight() {
        return this.delegate().usesBlockLight();
    }

    @Override
    public boolean isCustomRenderer() {
        return this.delegate().isCustomRenderer();
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return this.delegate().getParticleIcon();
    }

    @Override
    public TextureAtlasSprite getParticleIcon(ModelData data) {
        return this.delegate().getParticleIcon(data);
    }

    @Override
    public ItemTransforms getTransforms() {
        return this.delegate().getTransforms();
    }

    @Override
    public ItemOverrides getOverrides() {
        return this.delegate().getOverrides();
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        return this.delegate().getModelData(level, pos, state, data);
    }

    @Override
    public BakedModel applyTransform(ItemDisplayContext context, PoseStack poseStack, boolean applyLeftHandTransform) {
        this.delegate().applyTransform(context, poseStack, applyLeftHandTransform);
        return this;
    }

    @Override
    public List<RenderType> getRenderTypes(ItemStack itemStack, boolean fabulous) {
        return this.delegate().getRenderTypes(itemStack, fabulous);
    }

    @Override
    public List<BakedModel> getRenderPasses(ItemStack itemStack, boolean fabulous) {
        return this.delegate().getRenderPasses(itemStack, fabulous);
    }
}
