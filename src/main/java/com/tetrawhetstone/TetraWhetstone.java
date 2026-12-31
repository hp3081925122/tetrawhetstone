package com.tetrawhetstone;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Tetra 磨刀石模组入口，负责注册物品与创造模式标签页。
 */
@Mod(TetraWhetstone.MODID)
public class TetraWhetstone {
    public static final String MODID = "tetrawhetstone";

    // 物品与创造模式标签页注册器
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    // 注册磨刀石与超载磨刀石物品
    public static final DeferredItem<Item> WHETSTONE = ITEMS.registerSimpleItem("whetstone");
    public static final DeferredItem<Item> OVERWHETSTONE = ITEMS.registerSimpleItem("overwhetstone");

    // 注册专属创造模式标签页
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> WHETSTONE_TAB =
            CREATIVE_MODE_TABS.register("whetstone_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.tetrawhetstone.whetstone_tab"))
                    .withTabsBefore(CreativeModeTabs.COMBAT)
                    .icon(() -> WHETSTONE.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(WHETSTONE.get());
                        output.accept(OVERWHETSTONE.get());
                    })
                    .build());

    public TetraWhetstone(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
        modEventBus.addListener(this::addCreative);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(WHETSTONE.get());
        }
    }
}
