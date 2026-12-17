package com.sparkgap.pqpg;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class OrbitalTargetMenu extends AbstractContainerMenu {
    private final ContainerData data;
    private final Level level;
    private final BlockPos blockPos;

    public OrbitalTargetMenu(int containerId, Inventory inventory,
                             OrbitalTargetBlockEntity blockEntity) {
        super(Pqpg.ORBITAL_TARGET_MENU.get(), containerId);
        this.data = blockEntity.data;
        this.level = inventory.player.level();
        this.blockPos = blockEntity.getBlockPos();
        addDataSlots(data);
        addPlayerInventory(inventory);
        addPlayerHotbar(inventory);
    }

    public OrbitalTargetMenu(int containerId, Inventory inventory,
                             FriendlyByteBuf extraData) {
        super(Pqpg.ORBITAL_TARGET_MENU.get(), containerId);
        this.blockPos = extraData.readBlockPos();
        this.level = inventory.player.level();
        this.data = new SimpleContainerData(5);
        addDataSlots(data);
        addPlayerInventory(inventory);
        addPlayerHotbar(inventory);
    }

    private void addPlayerInventory(Inventory inventory) {
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new net.minecraft.world.inventory.Slot(
                        inventory,
                        column + row * 9 + 9,
                        8 + column * 18,
                        84 + row * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory inventory) {
        for (int column = 0; column < 9; column++) {
            addSlot(new net.minecraft.world.inventory.Slot(
                    inventory, column, 8 + column * 18, 142));
        }
    }

    public int getTargetX() {
        return data.get(0);
    }

    public int getTargetY() {
        return data.get(1);
    }

    public int getTargetZ() {
        return data.get(2);
    }

    public int getCountdown() {
        return data.get(3);
    }

    public boolean isArmed() {
        return data.get(4) == 1;
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (!level.isClientSide()) {
            OrbitalTargetBlockEntity blockEntity =
                    level.getBlockEntity(blockPos) instanceof OrbitalTargetBlockEntity terminal
                            ? terminal : null;
            if (blockEntity == null) {
                return false;
            }

            switch (buttonId) {
                case 0 -> blockEntity.adjustTarget(0, -1);
                case 1 -> blockEntity.adjustTarget(0, 1);
                case 2 -> blockEntity.adjustTarget(1, -1);
                case 3 -> blockEntity.adjustTarget(1, 1);
                case 4 -> blockEntity.adjustTarget(2, -1);
                case 5 -> blockEntity.adjustTarget(2, 1);
                case 6 -> blockEntity.armStrike();
                case 7 -> blockEntity.cancelStrike();
                default -> {
                    return false;
                }
            }
            blockEntity.setChanged();
        }
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return ContainerLevelAccess.create(level, blockPos).evaluate(
                (currentLevel, pos) -> currentLevel.getBlockState(pos).getBlock()
                        instanceof OrbitalTargetTerminalBlock
                        && player.distanceToSqr(
                        pos.getX() + 0.5,
                        pos.getY() + 0.5,
                        pos.getZ() + 0.5) <= 64.0,
                true);
    }
}
