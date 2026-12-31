package com.tetrawhetstone;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.module.ItemModule;
import se.mickelus.tetra.module.ItemModuleMajor;
import se.mickelus.tetra.module.schematic.UpgradeSchematic;

/**
 * 处理磨刀石与超载磨刀石在 Tetra 加工台中的稳固升级、即时打磨与溢出打磨逻辑。
 */
public final class WhetstoneCraftHandler {
    private static final String KEY_HP_SETTLED = "shared/hpsettled";
    private static final String KEY_WHETSTONE = "shared/whetstone";
    private static final String KEY_OVER_HP_SETTLED = "shared/overhpsettled";
    private static final String KEY_OVER_WHETSTONE = "shared/overwhetstone";
    private static final String IMPROVEMENT_SETTLED = "settled";
    private static final String IMPROVEMENT_WHETSTONE = "whetstone";
    private static final String TAG_OVER_HONE = "over_hone";

    private WhetstoneCraftHandler() {
    }

    /**
     * 在 Tetra 加工台完成模块改造与原版打磨状态结算后执行磨刀石附加效果。
     */
    public static void onWorkbenchCraft(Player player, ItemStack upgradedStack, UpgradeSchematic currentSchematic, String currentSlot) {
        if (upgradedStack == null || upgradedStack.isEmpty() || currentSchematic == null) {
            return;
        }
        if (!(upgradedStack.getItem() instanceof IModularItem modularItem)) {
            return;
        }

        String schematicKey = currentSchematic.getKey();
        boolean modified = false;

        ItemModule module = currentSlot != null ? modularItem.getModuleFromSlot(upgradedStack, currentSlot) : null;
        if (module instanceof ItemModuleMajor majorModule) {
            // 1. 普通稳固原理图：稳固等级 <= 0 时提升至 1 级，否则在服务端返还 3 个磨刀石
            if (KEY_HP_SETTLED.equals(schematicKey)) {
                int settledLevel = majorModule.getImprovementLevel(upgradedStack, IMPROVEMENT_SETTLED);
                if (settledLevel <= 0) {
                    ItemModuleMajor.addImprovement(upgradedStack, currentSlot, IMPROVEMENT_SETTLED, 1);
                    modified = true;
                } else {
                    refundItem(player, new ItemStack(TetraWhetstone.WHETSTONE.get(), 3));
                }
            }

            // 2. 普通磨刀原理图：直接将打磨进度置 0（同步置为可打磨状态）
            if (KEY_WHETSTONE.equals(schematicKey)) {
                modularItem.setHoningProgress(upgradedStack, 0);
                modified = true;
            }

            // 3. 超载稳固原理图：稳固等级 <= 1 时提升至 2 级，否则在服务端返还 2 个超载磨刀石
            if (KEY_OVER_HP_SETTLED.equals(schematicKey)) {
                int settledLevel = majorModule.getImprovementLevel(upgradedStack, IMPROVEMENT_SETTLED);
                if (settledLevel <= 1) {
                    ItemModuleMajor.addImprovement(upgradedStack, currentSlot, IMPROVEMENT_SETTLED, 2);
                    modified = true;
                } else {
                    refundItem(player, new ItemStack(TetraWhetstone.OVERWHETSTONE.get(), 2));
                }
            }

            // 4. 超载磨刀原理图：立即置为可打磨，并写入 9 次溢出打磨计数
            if (KEY_OVER_WHETSTONE.equals(schematicKey)) {
                modularItem.setHoningProgress(upgradedStack, 0);
                setOverHone(upgradedStack, 9);
                modified = true;
            }

            // 5. 移除占位改造 whetstone
            if (majorModule.getImprovementLevel(upgradedStack, IMPROVEMENT_WHETSTONE) >= 0) {
                ItemModuleMajor.removeImprovement(upgradedStack, currentSlot, IMPROVEMENT_WHETSTONE);
                modified = true;
            }
        }

        // 6. 溢出打磨结算：若当前物品在本次工艺后不再可打磨且仍有剩余溢出次数，立即再次重置为可打磨并扣减 1 次
        int overHone = getOverHone(upgradedStack);
        if (!IModularItem.isHoneable(upgradedStack) && overHone > 0) {
            modularItem.setHoningProgress(upgradedStack, 0);
            setOverHone(upgradedStack, overHone - 1);
            modified = true;
        }

        if (modified) {
            IModularItem.updateIdentifier(upgradedStack);
        }
    }

    private static void refundItem(Player player, ItemStack refundStack) {
        if (player == null || player.level().isClientSide) {
            return;
        }
        if (!player.getInventory().add(refundStack)) {
            player.drop(refundStack, false);
        }
    }

    private static int getOverHone(ItemStack stack) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null || customData.isEmpty()) {
            return 0;
        }
        return customData.copyTag().getInt(TAG_OVER_HONE);
    }

    private static void setOverHone(ItemStack stack, int value) {
        if (value > 0) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(TAG_OVER_HONE, value));
        } else {
            CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
            if (customData != null && !customData.isEmpty()) {
                CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(TAG_OVER_HONE));
                CustomData after = stack.get(DataComponents.CUSTOM_DATA);
                if (after != null && after.isEmpty()) {
                    stack.remove(DataComponents.CUSTOM_DATA);
                }
            }
        }
    }
}
