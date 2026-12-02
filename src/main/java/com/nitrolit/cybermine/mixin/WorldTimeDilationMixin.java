package com.nitrolit.cybermine.mixin;

import com.nitrolit.cybermine.time.TimeDilationState;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(World.class)
public abstract class WorldTimeDilationMixin {
    // Forge 1.12.2 runtime uses the stable SRG name; remap=false avoids requiring
    // the Mixin AP to infer MCP mappings from the legacy ForgeGradle setup.
    @Inject(method = "func_72866_a", at = @At("HEAD"), cancellable = true, remap = false)
    private void cybermine$slowNonPlayerEntities(Entity entity, boolean forceUpdate, CallbackInfo callback) {
        if (entity != null && TimeDilationState.shouldSkip(entity)) {
            callback.cancel();
        }
    }
}
