package com.example.examplemod;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import org.jspecify.annotations.Nullable;

public class KfpGeneratorBlockEntity extends BlockEntity implements MenuProvider, ContainerData {
    public static final int CAPACITY = 100_000;
    public static final int PRODUCTION_PER_TICK = 40;
    public static final int TICKS_PER_DURABILITY = 20;

    private final ItemStacksResourceHandler items = new ItemStacksResourceHandler(1) {
        @Override
        public boolean isValid(int index, ItemResource resource) {
            return !resource.isEmpty() && resource.is(HoloMod.NUOSAGI.get());
        }

        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) {
            setChanged();
        }
    };
    private final SimpleEnergyHandler energy = new SimpleEnergyHandler(CAPACITY, 0, CAPACITY) {
        @Override
        protected void onEnergyChanged(int previousAmount) {
            setChanged();
        }
    };
    private int durabilityTimer;
    private boolean active;

    public KfpGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(HoloMod.KFP_GENERATOR_BLOCK_ENTITY.get(), pos, state);
    }

    public static void serverTick(
            ServerLevel level, BlockPos pos, BlockState state, KfpGeneratorBlockEntity generator) {
        boolean wasActive = generator.active;
        ItemStack fuel = generator.getFuel();
        boolean hasFuel = !fuel.isEmpty() && fuel.is(HoloMod.NUOSAGI.get()) && fuel.getDamageValue() < fuel.getMaxDamage();
        boolean hasCapacity = generator.energy.getAmountAsInt() < CAPACITY;

        generator.active = hasFuel && hasCapacity;
        if (generator.active) {
            generator.energy.set(Math.min(CAPACITY, generator.energy.getAmountAsInt() + PRODUCTION_PER_TICK));
            if (++generator.durabilityTimer >= TICKS_PER_DURABILITY) {
                generator.durabilityTimer = 0;
                fuel.setDamageValue(fuel.getDamageValue() + 1);
                if (fuel.getDamageValue() >= fuel.getMaxDamage()) {
                    generator.items.set(0, ItemResource.EMPTY, 0);
                } else {
                    generator.items.set(0, ItemResource.of(fuel), fuel.getCount());
                }
            }
        } else {
            generator.durabilityTimer = 0;
        }

        if (generator.active != wasActive) {
            level.setBlock(pos, state.setValue(KfpGeneratorBlock.LIT, generator.active), Block.UPDATE_ALL);
            generator.setChanged();
        }
    }

    public ItemStacksResourceHandler getItemHandler() {
        return items;
    }

    public SimpleEnergyHandler getEnergyHandler() {
        return energy;
    }

    public ItemStack getFuel() {
        return items.copyToList().getFirst();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.holomod.kfp_generator");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new KfpGeneratorMenu(containerId, inventory, items, this, this);
    }

    @Override
    public int get(int index) {
        return index == 0 ? energy.getAmountAsInt() : active ? 1 : 0;
    }

    @Override
    public void set(int index, int value) {
        if (index == 0) {
            energy.set(Math.clamp(value, 0, CAPACITY));
        } else if (index == 1) {
            active = value != 0;
        }
    }

    @Override
    public int getCount() {
        return 2;
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null) {
            Containers.dropContents(level, pos, items.copyToList());
        }
        super.preRemoveSideEffects(pos, state);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        items.serialize(output.child("fuel"));
        energy.serialize(output.child("storage"));
        output.putInt("DurabilityTimer", durabilityTimer);
        output.putBoolean("Active", active);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items.deserialize(input.childOrEmpty("fuel"));
        energy.deserialize(input.childOrEmpty("storage"));
        durabilityTimer = input.getIntOr("DurabilityTimer", 0);
        active = input.getBooleanOr("Active", false);
    }
}
