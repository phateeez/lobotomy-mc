package net.phatetics.lobotomy.item;

import java.util.function.Function;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.phatetics.lobotomy.LobotomyCraft;

public class ModItem {

    // ไอเทมแรกของคุณ: เปลี่ยน "test_item" เป็นชื่อที่ต้องการ (ตัวพิมพ์เล็ก ใช้ _ แทนช่องว่าง)
    public static final Item TEST_ITEM = register("test_item", Item::new, new Item.Properties());

    private static <T extends Item> T register(String name, Function<Item.Properties, T> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(LobotomyCraft.MOD_ID, name));
        T item = factory.apply(properties.setId(key));
        Registry.register(BuiltInRegistries.ITEM, key, item);
        return item;
    }

    public static void registerItem() {
        // ใส่ไอเทมลงแท็บ Ingredients ในโหมด Creative
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS)
                .register(tab -> tab.accept(TEST_ITEM));
    }
}