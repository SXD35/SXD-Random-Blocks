package com.SXD.sxd_random_blocks.init;

import com.SXD.sxd_random_blocks.SXD_Random_Blocks;
import com.SXD.sxd_random_blocks.block.AdvancedRandomBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    // 创建方块注册器
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, SXD_Random_Blocks.MOD_ID);

    // 创建物品注册器
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, SXD_Random_Blocks.MOD_ID);

    // 注册五种随机方块 - 使用高级版本的AdvancedRandomBlock
    public static final RegistryObject<Block> LOW_RANDOM_BLOCK = BLOCKS.register("low_random_block",
            () -> createAdvancedRandomBlock(1, 1)); // 最多1个物品，1种类型

    public static final RegistryObject<Block> MEDIUM_RANDOM_BLOCK = BLOCKS.register("medium_random_block",
            () -> createAdvancedRandomBlock(10, 10)); // 最多10个物品，最多10种类型

    public static final RegistryObject<Block> HIGH_RANDOM_BLOCK = BLOCKS.register("high_random_block",
            () -> createAdvancedRandomBlock(30, 30)); // 最多30个物品，最多30种类型

    public static final RegistryObject<Block> TOP_RANDOM_BLOCK = BLOCKS.register("top_random_block",
            () -> createAdvancedRandomBlock(64, 64)); // 最多64个物品，最多64种类型

    public static final RegistryObject<Block> ULTIMATE_RANDOM_BLOCK = BLOCKS.register("ultimate_random_block",
            () -> createAdvancedRandomBlock(128, 128)); // 最多128个物品，最多128种类型

    // 注册对应的方块物品
    public static final RegistryObject<Item> LOW_RANDOM_BLOCK_ITEM = ITEMS.register("low_random_block",
            () -> new BlockItem(LOW_RANDOM_BLOCK.get(), new Item.Properties()));

    public static final RegistryObject<Item> MEDIUM_RANDOM_BLOCK_ITEM = ITEMS.register("medium_random_block",
            () -> new BlockItem(MEDIUM_RANDOM_BLOCK.get(), new Item.Properties()));

    public static final RegistryObject<Item> HIGH_RANDOM_BLOCK_ITEM = ITEMS.register("high_random_block",
            () -> new BlockItem(HIGH_RANDOM_BLOCK.get(), new Item.Properties()));

    public static final RegistryObject<Item> TOP_RANDOM_BLOCK_ITEM = ITEMS.register("top_random_block",
            () -> new BlockItem(TOP_RANDOM_BLOCK.get(), new Item.Properties()));

    public static final RegistryObject<Item> ULTIMATE_RANDOM_BLOCK_ITEM = ITEMS.register("ultimate_random_block",
            () -> new BlockItem(ULTIMATE_RANDOM_BLOCK.get(), new Item.Properties()));

    // 注册方法，在主类中调用
    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
        ITEMS.register(eventBus);
    }

    // 创建高级随机方块的方法
    private static AdvancedRandomBlock createAdvancedRandomBlock(int maxItems, int maxTypes) {
        return new AdvancedRandomBlock(
                BlockBehaviour.Properties.of()
                        .strength(0.6f)          // 硬度0.6（与草方块相同）
                        .explosionResistance(3600000.0f) // 极高的爆炸抗性（不会被爆炸破坏）
                        .sound(Blocks.GRASS_BLOCK.defaultBlockState().getSoundType()) // 草方块声音
                        .destroyTime(0.6f),      // 破坏时间
                maxItems,
                maxTypes
        );
    }
}