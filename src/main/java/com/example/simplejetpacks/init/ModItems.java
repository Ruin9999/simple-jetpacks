package com.example.simplejetpacks.init;

import com.example.simplejetpacks.SimpleJetpacks;
import com.example.simplejetpacks.item.JetpackItem;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.equipment.ArmorMaterial;
import net.minecraft.item.equipment.EquipmentAssetKeys;
import net.minecraft.item.equipment.EquipmentType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

import java.util.Map;

public class ModItems {
    private static final ArmorMaterial JETPACK_MATERIAL = new ArmorMaterial(
            0, // durabilityMultiplier — unused; maxDamage is set directly in Settings
            Map.of(
                    EquipmentType.HELMET, 0,
                    EquipmentType.CHESTPLATE, 4,
                    EquipmentType.LEGGINGS, 0,
                    EquipmentType.BOOTS, 0,
                    EquipmentType.BODY, 0
            ),
            15, // enchantability
            SoundEvents.ITEM_ARMOR_EQUIP_IRON,
            0.0f,  // toughness
            0.0f,  // knockback resistance
            ItemTags.REPAIRS_IRON_ARMOR,
            EquipmentAssetKeys.IRON // uses iron armor appearance when worn
    );

    public static JetpackItem JETPACK;

    public static void initialize() {
        RegistryKey<Item> key = RegistryKey.of(
                RegistryKeys.ITEM,
                Identifier.of(SimpleJetpacks.MOD_ID, "jetpack")
        );

        JETPACK = Registry.register(
                Registries.ITEM,
                key,
                new JetpackItem(new Item.Settings()
                        .armor(JETPACK_MATERIAL, EquipmentType.CHESTPLATE)
                        .maxDamage(2000)
                        .registryKey(key)
                )
        );

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS_AND_UTILITIES).register(entries ->
                entries.add(JETPACK)
        );
    }
}
