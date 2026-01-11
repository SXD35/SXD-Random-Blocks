package com.SXD.sxd_random_blocks.block;

import com.SXD.sxd_random_blocks.SXD_Random_Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;
import java.util.stream.Collectors;

public class AdvancedRandomBlock extends Block {
    private final int maxItems;
    private final int maxTypes;

    // 缓存物品列表，避免每次重新获取
    private static List<Item> ALL_ITEMS_CACHE = null;

    // 需要过滤的物品列表（这些不应该掉落）
    private static final List<String> FILTERED_ITEM_PATTERNS = Arrays.asList(
            "air", "command_block", "barrier", "bedrock", "structure_void",
            "jigsaw", "light", "debug_stick", "knowledge_book", "spawn_egg"
    );

    public AdvancedRandomBlock(Properties properties, int maxItems, int maxTypes) {
        super(properties);
        this.maxItems = maxItems;
        this.maxTypes = maxTypes;
    }

    // 初始化物品列表
    private static void initItemsCache() {
        if (ALL_ITEMS_CACHE == null) {
            ALL_ITEMS_CACHE = ForgeRegistries.ITEMS.getValues().stream()
                    .filter(item -> {
                        String itemName = item.toString().toLowerCase();
                        // 过滤掉不需要的物品
                        for (String pattern : FILTERED_ITEM_PATTERNS) {
                            if (itemName.contains(pattern)) {
                                return false;
                            }
                        }
                        // 过滤掉不可堆叠的物品（如工具、盔甲等）
                        return item.getMaxStackSize() > 0;
                    })
                    .collect(Collectors.toList());

            SXD_Random_Blocks.LOGGER.info("Loaded {} items for random drops", ALL_ITEMS_CACHE.size());
        }
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        super.playerWillDestroy(level, pos, state, player);

        // 只有在服务端才生成掉落物
        if (!level.isClientSide) {
            ServerLevel serverLevel = (ServerLevel) level;

            // 初始化物品缓存
            initItemsCache();

            if (ALL_ITEMS_CACHE.isEmpty()) {
                SXD_Random_Blocks.LOGGER.warn("No items available for random drops!");
                return;
            }

            // 生成随机掉落物
            generateAdvancedRandomDrops(serverLevel, pos, player);
        }
    }

    private void generateAdvancedRandomDrops(ServerLevel level, BlockPos pos, Player player) {
        RandomSource random = level.getRandom(); // 使用 RandomSource

        // 计算实际掉落的物品数量
        int actualItemsToDrop = calculateActualDropCount(random);

        // 计算实际类型数量（最多为实际物品数量或最大类型数）
        int actualTypesToDrop = Math.min(maxTypes, Math.min(actualItemsToDrop, random.nextInt(maxTypes) + 1));

        // 如果物品库不足，调整类型数量
        if (ALL_ITEMS_CACHE.size() < actualTypesToDrop) {
            actualTypesToDrop = ALL_ITEMS_CACHE.size();
            actualItemsToDrop = Math.min(actualItemsToDrop, actualTypesToDrop);
        }

        // 随机选择不同类型的物品
        Set<Item> selectedItems = new HashSet<>();
        while (selectedItems.size() < actualTypesToDrop) {
            Item randomItem = ALL_ITEMS_CACHE.get(random.nextInt(ALL_ITEMS_CACHE.size()));
            selectedItems.add(randomItem);
        }

        List<Item> selectedItemsList = new ArrayList<>(selectedItems);

        // 分配物品数量给每种类型
        Map<Item, Integer> itemDistribution = distributeItems(random, selectedItemsList, actualItemsToDrop);

        // 生成掉落物实体
        int totalDropped = 0;
        for (Map.Entry<Item, Integer> entry : itemDistribution.entrySet()) {
            Item item = entry.getKey();
            int count = entry.getValue();

            if (count <= 0) continue;

            totalDropped += count;

            // 根据物品的最大堆叠数分割堆叠
            int maxStackSize = item.getMaxStackSize();
            int remaining = count;

            while (remaining > 0) {
                int stackSize = Math.min(remaining, maxStackSize);
                ItemStack itemStack = new ItemStack(item, stackSize);

                // 生成掉落位置（在方块周围随机分布）
                double offsetX = 0.5 + (random.nextDouble() - 0.5) * 0.8;
                double offsetY = 0.5 + random.nextDouble() * 0.8;
                double offsetZ = 0.5 + (random.nextDouble() - 0.5) * 0.8;

                // 创建掉落物实体
                ItemEntity itemEntity = new ItemEntity(
                        level,
                        pos.getX() + offsetX,
                        pos.getY() + offsetY,
                        pos.getZ() + offsetZ,
                        itemStack
                );

                // 添加随机速度（使掉落物散开）
                itemEntity.setDeltaMovement(
                        (random.nextDouble() - 0.5) * 0.15,
                        random.nextDouble() * 0.2 + 0.1,
                        (random.nextDouble() - 0.5) * 0.15
                );

                // 设置拾取延迟（避免立即被拾取）
                itemEntity.setPickUpDelay(10);

                // 添加到世界
                level.addFreshEntity(itemEntity);

                remaining -= stackSize;
            }
        }

        SXD_Random_Blocks.LOGGER.debug("Generated {} random items of {} types",
                totalDropped, actualTypesToDrop);
    }

    private int calculateActualDropCount(RandomSource random) {
        // 根据方块等级计算掉落数量
        if (maxItems <= 1) {
            return 1; // 低级：总是1个
        } else if (maxItems <= 10) {
            // 中级：1-10个，但倾向于接近10个
            return Math.max(1, maxItems - random.nextInt(3));
        } else if (maxItems <= 30) {
            // 高级：20-30个
            return 20 + random.nextInt(maxItems - 19);
        } else if (maxItems <= 64) {
            // 顶级：30-64个
            return 30 + random.nextInt(maxItems - 29);
        } else {
            // 终极：64-128个
            return 64 + random.nextInt(maxItems - 63);
        }
    }

    private Map<Item, Integer> distributeItems(RandomSource random, List<Item> items, int totalCount) {
        Map<Item, Integer> distribution = new HashMap<>();

        // 如果只有一个物品，全部给它
        if (items.size() == 1) {
            distribution.put(items.get(0), totalCount);
            return distribution;
        }

        // 确保每种类型至少获得1个
        for (Item item : items) {
            distribution.put(item, 1);
        }
        totalCount -= items.size();

        // 如果还有剩余数量，随机分配
        if (totalCount > 0) {
            // 创建一个权重列表，使某些物品更可能获得更多数量
            List<Integer> weights = new ArrayList<>();
            for (int i = 0; i < items.size(); i++) {
                weights.add(random.nextInt(5) + 1); // 1-5的随机权重
            }

            // 根据权重分配剩余物品
            int totalWeight = weights.stream().mapToInt(Integer::intValue).sum();

            for (int i = 0; i < totalCount; i++) {
                int randomValue = random.nextInt(totalWeight);
                int cumulativeWeight = 0;

                for (int j = 0; j < items.size(); j++) {
                    cumulativeWeight += weights.get(j);
                    if (randomValue < cumulativeWeight) {
                        Item selectedItem = items.get(j);
                        distribution.put(selectedItem, distribution.get(selectedItem) + 1);
                        break;
                    }
                }
            }
        }

        return distribution;
    }

    @Override
    public void spawnAfterBreak(BlockState state, ServerLevel level, BlockPos pos, ItemStack stack, boolean dropExperience) {
        // 覆盖这个方法以防止默认的掉落
        // 我们已经在 playerWillDestroy 中处理了所有掉落
    }
}