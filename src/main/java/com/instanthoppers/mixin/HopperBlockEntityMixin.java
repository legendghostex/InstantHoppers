package com.instanthoppers.mixin;

import com.instanthoppers.config.ConfigManager;
import net.minecraft.block.entity.HopperBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Minimal-invasive change: every transfer cooldown that vanilla sets (8, or 7 for
 * hopper-to-hopper) passes through setTransferCooldown. We only rewrite its argument.
 * All inventory, redstone and fullness logic stays vanilla.
 */
@Mixin(HopperBlockEntity.class)
public abstract class HopperBlockEntityMixin {
    @ModifyVariable(method = "setTransferCooldown", at = @At("HEAD"), argsOnly = true)
    private int instanthoppers$adjustCooldown(int original) {
        return ConfigManager.adjustCooldown(original);
    }
}
