package cl.bernimod.client;

import cl.bernimod.BerniMod;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

public class JugadorRenderer<T extends Mob> extends HumanoidMobRenderer<T, PlayerModel<T>> {
    private final ResourceLocation textura;

    public JugadorRenderer(EntityRendererProvider.Context ctx, String nombre) {
        this(ctx, ctx.bakeLayer(ModelLayers.PLAYER), nombre);
    }

    public JugadorRenderer(EntityRendererProvider.Context ctx, ModelPart modelo, String nombre) {
        super(ctx, new PlayerModel<>(modelo, false), 0.5f);
        textura = BerniMod.id("textures/entity/" + nombre + ".png");
        addLayer(new HumanoidArmorLayer<>(this,
                new HumanoidArmorModel<T>(ctx.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                new HumanoidArmorModel<T>(ctx.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)),
                ctx.getModelManager()));
    }

    @Override
    public ResourceLocation getTextureLocation(T entidad) {
        return textura;
    }
}
