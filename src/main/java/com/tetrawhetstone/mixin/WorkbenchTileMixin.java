package com.tetrawhetstone.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.tetrawhetstone.WhetstoneCraftHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import se.mickelus.tetra.blocks.workbench.WorkbenchTile;
import se.mickelus.tetra.module.schematic.UpgradeSchematic;

/**
 * 注入 Tetra 加工台合成方法，在打磨与损伤结算完毕后触发磨刀石逻辑，替代旧版 tetra_addition 事件依赖。
 */
@Mixin(value = WorkbenchTile.class, remap = false)
public abstract class WorkbenchTileMixin {
    @Shadow
    private UpgradeSchematic currentSchematic;

    @Shadow
    private String currentSlot;

    @Inject(
            method = "craft",
            at = @At(
                    value = "INVOKE",
                    target = "Lse/mickelus/tetra/module/schematic/UpgradeSchematic;getExperienceCost(Lnet/minecraft/world/item/ItemStack;[Lnet/minecraft/world/item/ItemStack;Ljava/lang/String;)I"
            )
    )
    private void tetrawhetstone$afterCraftApplied(Player player, CallbackInfo ci, @Local(ordinal = 1) ItemStack upgradedStack) {
        WhetstoneCraftHandler.onWorkbenchCraft(player, upgradedStack, this.currentSchematic, this.currentSlot);
    }
}
