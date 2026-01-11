package com.SXD.sxd_random_blocks;

import com.SXD.sxd_random_blocks.init.ModBlocks;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;

@Mod(SXD_Random_Blocks.MOD_ID)
public class SXD_Random_Blocks
{
    public static final String MOD_ID = "sxd_random_blocks";
    public static final Logger LOGGER = LogUtils.getLogger(); // 修改为 public

    // 创建创造模式标签注册器
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    // 注册随机方块创造模式标签
    public static final RegistryObject<CreativeModeTab> RANDOM_BLOCKS_TAB = CREATIVE_MODE_TABS.register("random_blocks_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.sxd_random_blocks.random_blocks")) // 标签名称
                    .icon(() -> new ItemStack(ModBlocks.TOP_RANDOM_BLOCK_ITEM.get())) // 使用顶级随机方块作为图标
                    .displayItems((parameters, output) -> {
                        // 添加所有随机方块到分类
                        output.accept(ModBlocks.LOW_RANDOM_BLOCK_ITEM.get());
                        output.accept(ModBlocks.MEDIUM_RANDOM_BLOCK_ITEM.get());
                        output.accept(ModBlocks.HIGH_RANDOM_BLOCK_ITEM.get());
                        output.accept(ModBlocks.TOP_RANDOM_BLOCK_ITEM.get());
                        output.accept(ModBlocks.ULTIMATE_RANDOM_BLOCK_ITEM.get());
                    })
                    .build());

    public SXD_Random_Blocks(FMLJavaModLoadingContext context)
    {
        IEventBus modEventBus = context.getModEventBus();

        // 注册方块和物品
        ModBlocks.register(modEventBus);

        // 注册创造模式标签
        CREATIVE_MODE_TABS.register(modEventBus);

        // 注册通用设置方法
        modEventBus.addListener(this::commonSetup);

        // 注册到游戏事件总线
        MinecraftForge.EVENT_BUS.register(this);

        // 注意：我们不再添加 addCreative 监听器，因为我们有自己的分类
        // 如果需要，可以取消注释以下行
        // modEventBus.addListener(this::addCreative);

        // 如果需要配置功能，可以取消注释以下行
        // context.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(final FMLCommonSetupEvent event)
    {
        // 通用设置代码
        LOGGER.info("SXD Random Blocks 模组初始化完成！");

        // 如果保留Config功能，可以取消注释以下代码
        // if (Config.logDirtBlock)
        //     LOGGER.info("DIRT BLOCK >> {}", ForgeRegistries.BLOCKS.getKey(Blocks.DIRT));
        // LOGGER.info(Config.magicNumberIntroduction + Config.magicNumber);
        // Config.items.forEach((item) -> LOGGER.info("ITEM >> {}", item.toString()));
    }

    // 如果需要将方块添加到其他原版分类，可以保留此方法
    // 但现在我们有自己的分类，所以注释掉
    /*
    // 将方块添加到创造模式物品栏（如果需要添加到原版分类）
    private void addCreative(BuildCreativeModeTabContentsEvent event)
    {
        // 如果需要将方块添加到建筑方块标签页，取消注释以下代码
        // if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
        //     event.accept(ModBlocks.LOW_RANDOM_BLOCK_ITEM);
        //     event.accept(ModBlocks.MEDIUM_RANDOM_BLOCK_ITEM);
        //     event.accept(ModBlocks.HIGH_RANDOM_BLOCK_ITEM);
        //     event.accept(ModBlocks.TOP_RANDOM_BLOCK_ITEM);
        //     event.accept(ModBlocks.ULTIMATE_RANDOM_BLOCK_ITEM);
        // }
    }
    */

    // 服务器启动时执行
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event)
    {
        LOGGER.info("SXD Random Blocks 模组已加载到服务器！");
    }

    // 客户端事件订阅者
    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents
    {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event)
        {
            LOGGER.info("SXD Random Blocks 客户端设置完成！");
            LOGGER.info("玩家名称 >> {}", Minecraft.getInstance().getUser().getName());
        }
    }
}