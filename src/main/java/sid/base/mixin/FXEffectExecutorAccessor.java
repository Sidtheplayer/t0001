package sid.base.mixin;


import com.lowdragmc.photon.client.fx.FXEffectExecutor;
import com.lowdragmc.photon.client.fx.FXRuntime;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(FXEffectExecutor.class)
public interface FXEffectExecutorAccessor {

    @Accessor("runtime")
    FXRuntime t0001$getRuntime();

}
