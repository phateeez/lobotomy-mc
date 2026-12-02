package net.phatetics.lobotomy.item;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.phatetics.lobotomy.LobotomyCraft;
import net.phatetics.lobotomy.block.ModBlock;

public class ModItem {

    // ไอเทมนี้วางเป็น TEST_BLOCK ได้
    public static final Item TEST_ITEM = register(
            "test_item",
            properties -> new BlockItem(ModBlock.TEST_BLOCK, properties),
            new Item.Properties()
    );

    private static <T extends Item> T register(String name, Function<Item.Properties, T> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(LobotomyCraft.MOD_ID, name));
        T item = factory.apply(properties.setId(key));
        Registry.register(BuiltInRegistries.ITEM, key, item);
        return item;
    }

    public static void registerItem() {
        // ไม่ต้องใส่แท็บ Creative ที่นี่แล้ว เพราะ ModBlock ใส่ให้แล้วในแท็บ Building Blocks
    }
}