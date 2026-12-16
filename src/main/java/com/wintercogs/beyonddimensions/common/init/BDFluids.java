package com.wintercogs.beyonddimensions.common.init;

import com.wintercogs.beyonddimensions.api.ids.BDConstants;
import com.wintercogs.beyonddimensions.common.fluid.XpFluid;
import com.wintercogs.beyonddimensions.fabric.BDHolder;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributeHandler;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * 流体注册表（Fabric 原生注册 + FluidVariantAttributes + 客户端半透明渲染注册）。
 */
public class BDFluids
{
    public static final List<FluidEntry> ALL = new ArrayList<>();

    public static final FluidEntry XP_FLUID = registerFluid(
            "xp_fluid",
            0xFFFFFFFF,
            10,
            XpFluid.Source::new,
            XpFluid.Flowing::new
    );

    public static <S extends FlowingFluid, F extends FlowingFluid> FluidEntry registerFluid(
            String name,
            int argbTint,
            int lightLevel,
            Supplier<S> sourceCtor,
            Supplier<F> flowingCtor
    )
    {
        Identifier sourceId = Identifier.fromNamespaceAndPath(BDConstants.MODID, name);
        Identifier flowingId = Identifier.fromNamespaceAndPath(BDConstants.MODID, "flowing_" + name);
        Identifier bucketId = Identifier.fromNamespaceAndPath(BDConstants.MODID, name + "_bucket");

        S sourceObj = Registry.register(BuiltInRegistries.FLUID, sourceId, sourceCtor.get());
        F flowingObj = Registry.register(BuiltInRegistries.FLUID, flowingId, flowingCtor.get());

        ResourceKey<net.minecraft.world.level.block.Block> blockKey = ResourceKey.create(Registries.BLOCK, sourceId);
        ResourceKey<Item> bucketKey = ResourceKey.create(Registries.ITEM, bucketId);
        LiquidBlock blockObj = Registry.register(
                BuiltInRegistries.BLOCK,
                blockKey,
                new LiquidBlock(sourceObj, BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).setId(blockKey).lightLevel(s -> lightLevel))
        );
        Item bucketObj = Registry.register(
                BuiltInRegistries.ITEM,
                bucketKey,
                new BucketItem(sourceObj, new Item.Properties().setId(bucketKey).craftRemainder(Items.BUCKET).stacksTo(1))
        );

        FluidVariantAttributeHandler attrHandler = new FluidVariantAttributeHandler()
        {
            @Override
            public Component getName(FluidVariant fluidVariant)
            {
                return Component.translatable("fluid_type." + BDConstants.MODID + "." + name);
            }

            @Override
            public int getViscosity(FluidVariant variant, net.minecraft.world.level.Level world)
            {
                return 1500;
            }
        };
        FluidVariantAttributes.register(sourceObj, attrHandler);
        FluidVariantAttributes.register(flowingObj, attrHandler);

        FluidEntry entry = new FluidEntry(
                name,
                new BDHolder<>(sourceId, sourceObj),
                new BDHolder<>(flowingId, flowingObj),
                new BDHolder.BlockHolder<>(sourceId, blockObj),
                new BDHolder.ItemHolder<>(bucketId, bucketObj),
                argbTint
        );
        ALL.add(entry);
        return entry;
    }

    public static void register()
    {
        // 触发静态初始化
    }

    /**
     * 仅在客户端入口调用：通过独立静态内部类注册流体贴图与半透明渲染层，避免专用服务端加载客户端类。
     */
    public static void registerClient()
    {
        ClientFluidRenderer.register();
    }

    private static final class ClientFluidRenderer
    {
        private static void register()
        {
            for (FluidEntry e : ALL)
            {
                Identifier still = Identifier.fromNamespaceAndPath(BDConstants.MODID, "block/" + e.name() + "_still");
                Identifier flow = Identifier.fromNamespaceAndPath(BDConstants.MODID, "block/" + e.name() + "_flow");
                net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry.register(
                        e.source().get(),
                        e.flowing().get(),
                        new net.minecraft.client.renderer.block.FluidModel.Unbaked(
                                new net.minecraft.client.resources.model.sprite.Material(still),
                                new net.minecraft.client.resources.model.sprite.Material(flow),
                                null,
                                null
                        )
                );
            }
        }
    }

    public record FluidEntry(
            String name,
            BDHolder<? extends FlowingFluid> source,
            BDHolder<? extends FlowingFluid> flowing,
            BDHolder.BlockHolder<LiquidBlock> block,
            BDHolder.ItemHolder<Item> bucket,
            int argbTint
    )
    {
    }
}
