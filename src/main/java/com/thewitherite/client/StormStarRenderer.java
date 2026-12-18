package com.thewitherite.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.thewitherite.entity.StormStarSymbiontEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import nonamecrackers2.witherstormmod.client.init.WitherStormModRenderers;

/**
 * Draws the Storm Star Symbiont's stages, all with CWSM's own art:
 * <ol>
 *     <li><b>Disguise</b> - the body of a Wither Storm segment, half-sunken
 *         into the ground like a piece of debris.</li>
 *     <li><b>Symbiont</b> - CWSM's Withered Symbiont model, scaled up to boss
 *         size.</li>
 * </ol>
 *
 * <p>After the symbiont shell is broken the boss retreats, turns invisible and
 * summons its Withered Symbiont minions, so this renderer has nothing left to
 * draw in that stage (and the death stage that follows).</p>
 *
 * <p>CWSM's renderers cannot be reused directly because they cast to
 * {@code WitherStormEntity}; this renderer bakes the same registered model
 * layers and renders the raw parts with a minimal idle animation.</p>
 */
public class StormStarRenderer extends EntityRenderer<StormStarSymbiontEntity> {
    private static final ResourceLocation SEGMENT_TEXTURE =
            new ResourceLocation("witherstormmod", "textures/entity/wither_storm/wither_storm.png");
    private static final ResourceLocation SYMBIONT_TEXTURE =
            new ResourceLocation("witherstormmod", "textures/entity/withered_symbiont/withered_symbiont.png");
    private static final ResourceLocation SYMBIONT_EYES =
            new ResourceLocation("witherstormmod", "textures/entity/withered_symbiont/withered_symbiont_emissive.png");

    /** CWSM draws the segment mass at ten times its model size; we shrink it back down. */
    private static final float SEGMENT_SCALE = 1.6F;
    /** CWSM draws the symbiont at 1.8x; the boss is much larger. */
    private static final float SYMBIONT_SCALE = 3.0F;

    private final ModelPart segmentBody;
    private final ModelPart symbiontRoot;
    private final ModelPart symbiontHead;
    private final ModelPart symbiontRightArm;
    private final ModelPart symbiontLeftArm;
    private final ModelPart symbiontTentacle1;
    private final ModelPart symbiontTentacle2;
    private final ModelPart symbiontTentacle3;

    public StormStarRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 2.0F;

        ModelPart segment = context.bakeLayer(WitherStormModRenderers.WITHER_STORM_SEGMENT);
        this.segmentBody = segment.getChild("mass");

        this.symbiontRoot = context.bakeLayer(WitherStormModRenderers.WITHERED_SYMBIONT);
        this.symbiontHead = this.symbiontRoot.getChild("head");
        // HumanoidModel's "hat" is a root-level sibling of the head, not a child
        // of it; CWSM hides it the same way (HumanoidModel.hat.visible = false).
        if (this.symbiontRoot.hasChild("hat")) {
            this.symbiontRoot.getChild("hat").visible = false;
        }
        this.symbiontRightArm = this.symbiontRoot.getChild("right_arm");
        this.symbiontLeftArm = this.symbiontRoot.getChild("left_arm");
        ModelPart body = this.symbiontRoot.getChild("body");
        this.symbiontTentacle1 = body.getChild("tentacle");
        this.symbiontTentacle2 = body.getChild("tentacle2");
        this.symbiontTentacle3 = body.getChild("tentacle3");
    }

    @Override
    public void render(StormStarSymbiontEntity entity, float entityYaw, float partialTicks,
                       PoseStack pose, MultiBufferSource buffer, int packedLight) {
        // The storm stage is an invisible shell around the real storm entity.
        if (entity.isInvisible()) {
            return;
        }
        int stage = entity.isDisguised() ? 0 : entity.getRenderPhase();
        if (stage >= 3) {
            return;
        }
        ModelPart model = stage == 0 ? this.segmentBody : this.symbiontRoot;
        ResourceLocation texture = stage == 0 ? SEGMENT_TEXTURE : SYMBIONT_TEXTURE;
        float time = entity.tickCount + partialTicks;

        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
        pose.scale(-1.0F, -1.0F, 1.0F);

        if (stage == 0) {
            // A half-sunken chunk of storm matter: about a block above ground,
            // the rest buried like wreckage.
            pose.scale(SEGMENT_SCALE, SEGMENT_SCALE, SEGMENT_SCALE);
            pose.translate(0.0D, 0.30D, 0.0D);
            this.segmentBody.yRot = Mth.sin(time * 0.03F) * 0.06F;
        } else {
            // The withered symbiont, scaled up to boss size. CWSM's order is
            // scale first, then move the feet down to the entity origin.
            pose.scale(SYMBIONT_SCALE, SYMBIONT_SCALE, SYMBIONT_SCALE);
            pose.translate(0.0D, -1.501D, 0.0D);
            this.symbiontHead.yRot = Mth.sin(time * 0.03F) * 0.25F;
            this.symbiontHead.xRot = Mth.sin(time * 0.05F) * 0.08F;
            this.symbiontRightArm.xRot = -0.35F + Mth.sin(time * 0.05F) * 0.12F;
            this.symbiontRightArm.zRot = 0.12F;
            this.symbiontLeftArm.xRot = -0.35F - Mth.sin(time * 0.05F) * 0.12F;
            this.symbiontLeftArm.zRot = -0.12F;
            // The three tentacles hang from the torso; give them a slow, uneven sway.
            this.symbiontTentacle1.yRot = Mth.sin(time * 0.06F) * 0.35F;
            this.symbiontTentacle1.xRot = 0.15F + Mth.cos(time * 0.04F) * 0.12F;
            this.symbiontTentacle2.yRot = Mth.sin(time * 0.05F + 2.1F) * 0.4F;
            this.symbiontTentacle2.xRot = 0.1F + Mth.cos(time * 0.055F + 1.3F) * 0.15F;
            this.symbiontTentacle3.yRot = Mth.sin(time * 0.07F + 4.2F) * 0.3F;
            this.symbiontTentacle3.xRot = 0.2F + Mth.cos(time * 0.045F + 3.7F) * 0.1F;
        }

        var consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(texture));
        float hurt = entity.hurtTime > 0 || entity.deathTime > 0 ? 0.65F : 1.0F;
        model.render(pose, consumer, packedLight, OverlayTexture.NO_OVERLAY,
                hurt, hurt, hurt, 1.0F);
        if (stage != 0) {
            // CWSM's glowing eyes layer, same model and UVs.
            model.render(pose, buffer.getBuffer(RenderType.eyes(SYMBIONT_EYES)),
                    packedLight, OverlayTexture.NO_OVERLAY);
        }
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(StormStarSymbiontEntity entity) {
        int stage = entity.isDisguised() ? 0 : entity.getRenderPhase();
        return stage == 0 ? SEGMENT_TEXTURE : SYMBIONT_TEXTURE;
    }
}
