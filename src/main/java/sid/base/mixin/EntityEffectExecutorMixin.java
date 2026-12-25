package sid.base.mixin;

import com.lowdragmc.photon.Photon;
import com.lowdragmc.photon.client.fx.EntityEffectExecutor;
import com.lowdragmc.photon.client.fx.FXRuntime;
import com.lowdragmc.photon.client.gameobject.IFXObject;
import com.lowdragmc.photon.client.gameobject.emitter.data.model.IDynamicMesh;
import com.lowdragmc.photon.client.gameobject.emitter.data.model.ObjModelSource;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.Mesh;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.MeshData;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleEmitter;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleRendererSetting;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sid.base.client.photon.data.model.LivingEpicFightDynamicMesh;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.client.events.engine.RenderEngine;
import yesman.epicfight.client.renderer.patched.entity.PatchedEntityRenderer;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

@SuppressWarnings({"unchecked", "rawtypes"})
@Mixin(value = EntityEffectExecutor.class, remap = false)
public class EntityEffectExecutorMixin {

    @Shadow @Final public Entity entity;

    @Unique public PatchedEntityRenderer t0001neoforged$patchedEntityRenderer;
    @Unique public AssetAccessor t0001neoforged$meshAccessor;
    @Unique public boolean t0001neoforged$hasNoEntityPatch = false;

    @Inject(method = "updateFXObjectTick", at = @At("TAIL"))
    public void sid$BindEntityPatchTOEfMeshSource(IFXObject fxObject, CallbackInfo ci) {
        t0001neoforged$setEmitterModel(fxObject);
        t0001neoforged$setEmitterShape(fxObject);
    }

    @Unique
    public void t0001neoforged$setEmitterModel(IFXObject fxObject) {
        FXRuntime runtime = ((FXEffectExecutorAccessor) this).t0001$getRuntime();
        if (runtime == null) return;

        if (!(fxObject instanceof ParticleEmitter emitter)) return;

        var values = emitter.runtime();

        if (values.renderer.renderMode.get() != ParticleRendererSetting.Mode.Model) return;

        if (!(values.renderer.getModelSource() instanceof LivingEpicFightDynamicMesh dynamicMesh)) return;

        LivingEntityPatch<?> entityPatch = EpicFightCapabilities.getEntityPatch(entity, LivingEntityPatch.class);
        if (entityPatch == null) {
            if (!t0001neoforged$hasNoEntityPatch) {
                values.renderer.model.set(new MeshData(new ObjModelSource(Photon.id("models/missing.obj"))));
                t0001neoforged$hasNoEntityPatch = true;
            }
            return;
        }
        t0001neoforged$hasNoEntityPatch = false;

        if (t0001neoforged$patchedEntityRenderer == null) {
            t0001neoforged$patchedEntityRenderer = RenderEngine.getInstance().getEntityRenderer(entityPatch.getOriginal());
        }
        if (t0001neoforged$meshAccessor == null) {
            t0001neoforged$meshAccessor = t0001neoforged$patchedEntityRenderer.getMeshProvider(entityPatch);
        }

        dynamicMesh.bind(entityPatch, t0001neoforged$meshAccessor);
    }

    @Unique
    public void t0001neoforged$setEmitterShape(IFXObject fxObject) {
        FXRuntime runtime = ((FXEffectExecutorAccessor) this).t0001$getRuntime();
        if (runtime == null) return;

        if (!(fxObject instanceof ParticleEmitter emitter)) return;

        var values = emitter.runtime();

        if (!(values.config.shape.getShape() instanceof IDynamicMesh iDynamicMesh)) return;

        if (!(iDynamicMesh instanceof LivingEpicFightDynamicMesh dynamicMesh)) return;

        LivingEntityPatch<?> entityPatch = EpicFightCapabilities.getEntityPatch(entity, LivingEntityPatch.class);
        if (entityPatch == null) {
            if (!t0001neoforged$hasNoEntityPatch) {
                Mesh fallback = new Mesh();
                fallback.setMeshData(new MeshData(new ObjModelSource(Photon.id("models/missing.obj"))));
                values.config.shape.setShape(fallback);
                t0001neoforged$hasNoEntityPatch = true;
            }
            return;
        }
        t0001neoforged$hasNoEntityPatch = false;

        if (t0001neoforged$patchedEntityRenderer == null) {
            t0001neoforged$patchedEntityRenderer = RenderEngine.getInstance().getEntityRenderer(entityPatch.getOriginal());
        }
        if (t0001neoforged$meshAccessor == null) {
            t0001neoforged$meshAccessor = t0001neoforged$patchedEntityRenderer.getMeshProvider(entityPatch);
        }

        dynamicMesh.bind(entityPatch, t0001neoforged$meshAccessor);
    }

}