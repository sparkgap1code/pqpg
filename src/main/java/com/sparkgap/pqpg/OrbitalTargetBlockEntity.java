package com.sparkgap.pqpg;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class OrbitalTargetBlockEntity extends BlockEntity implements MenuProvider {
    private int targetX;
    private int targetY;
    private int targetZ;
    private int countdown = -1;

    public OrbitalTargetBlockEntity(BlockPos pos, BlockState state) {
        super(Pqpg.ORBITAL_TARGET_BLOCK_ENTITY.get(), pos, state);
    }

    public final ContainerData data = new SimpleContainerData(5) {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> targetX;
                case 1 -> targetY;
                case 2 -> targetZ;
                case 3 -> countdown;
                case 4 -> countdown >= 0 ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> targetX = value;
                case 1 -> targetY = value;
                case 2 -> targetZ = value;
                case 3 -> countdown = value;
            }
            setChanged();
        }

        @Override
        public int getCount() {
            return 5;
        }
    };

    public void serverTick() {
        if (level == null || level.isClientSide() || countdown < 0) {
            return;
        }

        if (countdown == 0) {
            Pqpg.performOrbitalStrike(level, new BlockPos(targetX, targetY, targetZ));
            countdown = -1;
            setChanged();
            return;
        }

        countdown--;
        setChanged();
    }

    public void setTarget(int x, int y, int z) {
        targetX = x;
        targetY = y;
        targetZ = z;
        setChanged();
    }

    public void adjustTarget(int axis, int amount) {
        switch (axis) {
            case 0 -> targetX += amount;
            case 1 -> targetY += amount;
            case 2 -> targetZ += amount;
        }
        setChanged();
    }

    public void armStrike() {
        if (countdown < 0) {
            countdown = 100;
            setChanged();
        }
    }

    public void cancelStrike() {
        countdown = -1;
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("TargetX", targetX);
        tag.putInt("TargetY", targetY);
        tag.putInt("TargetZ", targetZ);
        tag.putInt("Countdown", countdown);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        targetX = tag.getInt("TargetX");
        targetY = tag.getInt("TargetY");
        targetZ = tag.getInt("TargetZ");
        countdown = tag.getInt("Countdown");
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.pqpg.orbital_target_terminal");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId,
                                            Inventory inventory,
                                            Player player) {
        return new OrbitalTargetMenu(containerId, inventory, this);
    }
}
