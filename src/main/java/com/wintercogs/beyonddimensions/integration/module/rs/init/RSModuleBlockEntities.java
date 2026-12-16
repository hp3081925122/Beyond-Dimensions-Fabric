package com.wintercogs.beyonddimensions.integration.module.rs.init;

import com.wintercogs.beyonddimensions.api.ids.BDConstants;
import com.wintercogs.beyonddimensions.fabric.BDHolder;
import com.wintercogs.beyonddimensions.integration.module.rs.block.entity.RSNetPathwayBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Refined Storage 2 联动方块实体类型注册表。
 */
public final class RSModuleBlockEntities
{
    public static final BDHolder<BlockEntityType<RSNetPathwayBlockEntity>> RS_NET_PATHWAY_BLOCK_ENTITY = register(
            "rs_net_pathway_block_entity",
            FabricBlockEntityTypeBuilder.create(
                    RSNetPathwayBlockEntity::new,
                    RSModuleBlocks.RS_NET_PATHWAY.get()
            ).build()
    );

    private RSModuleBlockEntities()
    {
    }

    private static <T extends BlockEntityType<?>> BDHolder<T> register(String name, T type)
    {
        Identifier id = Identifier.fromNamespaceAndPath(BDConstants.MODID, name);
        T registered = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id, type);
        return new BDHolder<>(id, registered);
    }

    public static void register()
    {
        // 触发静态注册
    }
}
