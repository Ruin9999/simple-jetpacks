package com.example.simplejetpacks.item;

import net.minecraft.item.Item;

/**
 * The Jetpack item. Equips to the chestplate slot via Item.Settings.armor().
 * Flight logic lives in SimpleJetpacks.tickJetpack.
 */
public class JetpackItem extends Item {
    public JetpackItem(Settings settings) {
        super(settings);
    }
}
