package com.thewitherite.client;

import com.thewitherite.WitheriteMod;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Registers the extra Christmas-textured models and wraps the regular ones in
 * a {@link HolidayBakedModel} that switches at render time.
 */
@Mod.EventBusSubscriber(modid = WitheriteMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientModelEvents {
    /** Blocks (and their block items) that receive a Christmas texture. */
    public static final List<String> BLOCKS = List.of(
            "witherite_block", "stormite_block", "witherite_ore");

    /** Items that receive a Christmas texture. */
    public static final List<String> ITEMS = List.of(
            "witherite", "stormite", "witherite_ingot", "debris_key",
            "witherite_sword", "witherite_pickaxe", "witherite_axe", "witherite_shovel", "witherite_hoe",
            "witherite_helmet", "witherite_chestplate", "witherite_leggings", "witherite_boots",
            "stormbreaker", "witherite_apple", "star_of_witherite");

    private ClientModelEvents() {
    }

    @SubscribeEvent
    public static void registerAdditional(ModelEvent.RegisterAdditional event) {
        for (String block : BLOCKS) {
            event.register(new ResourceLocation(WitheriteMod.MOD_ID, "christmas/block/" + block));
            event.register(new ResourceLocation(WitheriteMod.MOD_ID, "christmas/item/" + block));
        }
        for (String item : ITEMS) {
            event.register(new ResourceLocation(WitheriteMod.MOD_ID, "christmas/item/" + item));
        }
    }

    @SubscribeEvent
    public static void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<ResourceLocation, BakedModel> models = event.getModels();
        IdentityHashMap<BakedModel, BakedModel> swaps = new IdentityHashMap<>();

        for (String block : BLOCKS) {
            pair(models, swaps, "block/" + block, "christmas/block/" + block);
            pair(models, swaps, "item/" + block, "christmas/item/" + block);
        }
        for (String item : ITEMS) {
            pair(models, swaps, "item/" + item, "christmas/item/" + item);
        }
        if (swaps.isEmpty()) {
            return;
        }
        IdentityHashMap<BakedModel, BakedModel> wrappers = new IdentityHashMap<>();
        for (Map.Entry<ResourceLocation, BakedModel> entry : models.entrySet()) {
            BakedModel holiday = swaps.get(entry.getValue());
            if (holiday != null) {
                BakedModel regular = entry.getValue();
                BakedModel wrapper = wrappers.computeIfAbsent(regular, key -> new HolidayBakedModel(key, holiday));
                entry.setValue(wrapper);
            }
        }
    }

    private static void pair(Map<ResourceLocation, BakedModel> models, IdentityHashMap<BakedModel, BakedModel> swaps,
                             String basePath, String holidayPath) {
        BakedModel regular = models.get(new ResourceLocation(WitheriteMod.MOD_ID, basePath));
        BakedModel holiday = models.get(new ResourceLocation(WitheriteMod.MOD_ID, holidayPath));
        if (regular != null && holiday != null) {
            swaps.put(regular, holiday);
        }
    }
}
