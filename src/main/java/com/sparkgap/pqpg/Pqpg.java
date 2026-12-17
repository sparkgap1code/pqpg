package com.sparkgap.pqpg;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.minecraft.world.item.BlockItem;

@Mod(Pqpg.MOD_ID)
public class Pqpg {
    public static final String MOD_ID = "pqpg";
    public static final Map<UUID, BlockPos> ORBITAL_TARGETS =
            new ConcurrentHashMap<>();

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(MOD_ID);
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENU_TYPES =
            DeferredRegister.create(Registries.MENU, MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OrbitalTargetBlockEntity>>
            ORBITAL_TARGET_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("orbital_target_terminal",
                    () -> BlockEntityType.Builder
                            .of(OrbitalTargetBlockEntity::new,
                                    ORBITAL_TARGET_TERMINAL.get())
                            .build(null));
    public static final DeferredHolder<MenuType<?>, MenuType<OrbitalTargetMenu>>
            ORBITAL_TARGET_MENU =
            MENU_TYPES.register("orbital_target_terminal",
                    () -> IMenuTypeExtension.create(OrbitalTargetMenu::new));

    public static final DeferredItem<Item> SERAPH_RAILCASTER =
            ITEMS.register("seraph_railcaster", () -> new GocWeaponItem(
                    8.0F, 12, 8, GocEffect.BOLT));
    public static final DeferredItem<Item> PALADIN_BLADE =
            ITEMS.register("paladin_blade", () -> new GocWeaponItem(
                    10.0F, 8, 3, GocEffect.GLOW));
    public static final DeferredItem<Item> THYRSUS_SPEAR =
            ITEMS.register("thyrsus_spear", () -> new GocWeaponItem(
                    9.0F, 10, 5, GocEffect.SLOW));
    public static final DeferredItem<Item> NULLFIRE_CARBINE =
            ITEMS.register("nullfire_carbine", () -> new GocWeaponItem(
                    7.0F, 12, 7, GocEffect.NULL));
    public static final DeferredItem<Item> REALITY_ANCHOR =
            ITEMS.register("reality_anchor", () -> new GocWeaponItem(
                    6.0F, 18, 6, GocEffect.RESIST));
    public static final DeferredItem<Item> EMANATION_SUPPRESSOR =
            ITEMS.register("emanation_suppressor", () -> new GocWeaponItem(
                    7.0F, 14, 6, GocEffect.WEAKNESS));
    public static final DeferredItem<Item> MALLEUS_HAMMER =
            ITEMS.register("malleus_hammer", () -> new GocWeaponItem(
                    12.0F, 16, 4, GocEffect.SLOW));
    public static final DeferredItem<Item> SENTINEL_ARC =
            ITEMS.register("sentinel_arc_projector", () -> new GocWeaponItem(
                    8.0F, 14, 6, GocEffect.CHAIN));
    public static final DeferredItem<Item> HUSH_CROSS =
            ITEMS.register("hushcross_bolt_thrower", () -> new GocWeaponItem(
                    7.5F, 10, 8, GocEffect.BLIND));
    public static final DeferredItem<Item> THAUMIEL_GAUNTLET =
            ITEMS.register("thaumiel_containment_gauntlet", () -> new GocWeaponItem(
                    6.0F, 18, 4, GocEffect.RESIST));
    public static final DeferredItem<Item> DECOMMISSIONER =
            ITEMS.register("decommissioner", () -> new GocWeaponItem(
                    11.0F, 20, 5, GocEffect.NULL));
    public static final DeferredItem<Item> VEIL_CLAVER =
            ITEMS.register("veil_claver", () -> new GocWeaponItem(
                    9.5F, 12, 4, GocEffect.GLOW));
    public static final DeferredItem<Item> MK7_BLACK_SUIT =
            ITEMS.register("mk7_black_suit", () -> new GocEquipmentItem(
                    GocEquipmentEffect.ARMOR));
    public static final DeferredItem<Item> MK4_GREY_SUIT =
            ITEMS.register("mk4_grey_suit", () -> new GocEquipmentItem(
                    GocEquipmentEffect.CAMOUFLAGE));
    public static final DeferredItem<Item> MK2_WHITE_SUIT =
            ITEMS.register("mk2_white_suit", () -> new GocEquipmentItem(
                    GocEquipmentEffect.INVISIBILITY));
    public static final DeferredItem<Item> MK3_ORANGE_SUIT =
            ITEMS.register("mk3_orange_suit", () -> new GocEquipmentItem(
                    GocEquipmentEffect.FIRE_RESIST));
    public static final DeferredItem<Item> MK4_BLUE_SUIT =
            ITEMS.register("mk4_blue_suit", () -> new GocEquipmentItem(
                    GocEquipmentEffect.WATER));
    public static final DeferredItem<Item> VERITAS =
            ITEMS.register("veritas", () -> new GocEquipmentItem(
                    GocEquipmentEffect.DETECTION));
    public static final DeferredItem<Item> OCULUS =
            ITEMS.register("oculus", () -> new GocEquipmentItem(
                    GocEquipmentEffect.NIGHT_VISION));
    public static final DeferredItem<Item> BANSHEE =
            ITEMS.register("banshee", () -> new GocEquipmentItem(
                    GocEquipmentEffect.PANIC));
    public static final DeferredItem<Item> ROOMSWEEPER =
            ITEMS.register("roomsweeper", () -> new GocWeaponItem(
                    14.0F, 24, 5, GocEffect.CHAIN));
    public static final DeferredItem<Item> FIRESTORM =
            ITEMS.register("firestorm", () -> new GocWeaponItem(
                    13.0F, 24, 6, GocEffect.SLOW));
    public static final DeferredItem<Item> INERTIAL_NULLIFIER =
            ITEMS.register("inertial_nullifier", () -> new GocEquipmentItem(
                    GocEquipmentEffect.NULL_GRAVITY));
    public static final DeferredItem<Item> RAM_AIR_PARACHUTE =
            ITEMS.register("ram_air_parachute", () -> new GocEquipmentItem(
                    GocEquipmentEffect.SLOW_FALL));
    public static final DeferredItem<Item> ORBITAL_STRIKE =
            ITEMS.register("goc_orbital_strike", () -> new OrbitalStrikeItem());
    public static final DeferredItem<Item> PLASMA_BEAM =
            ITEMS.register("nuclear_plasma_beam", () -> new PlasmaBeamItem());
    public static final DeferredBlock<Block> ORBITAL_TARGET_TERMINAL =
            BLOCKS.register("orbital_target_terminal",
                    () -> new OrbitalTargetTerminalBlock(
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.METAL)
                                    .strength(3.5F)
                                    .requiresCorrectToolForDrops()));
    public static final DeferredItem<BlockItem> ORBITAL_TARGET_TERMINAL_ITEM =
            ITEMS.registerSimpleBlockItem("orbital_target_terminal",
                    ORBITAL_TARGET_TERMINAL);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> GOC_TAB =
            CREATIVE_TABS.register("goc_arsenal", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.pqpg.goc_arsenal"))
                    .withTabsBefore(CreativeModeTabs.COMBAT)
                    .icon(() -> SERAPH_RAILCASTER.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(SERAPH_RAILCASTER.get());
                        output.accept(PALADIN_BLADE.get());
                        output.accept(THYRSUS_SPEAR.get());
                        output.accept(NULLFIRE_CARBINE.get());
                        output.accept(REALITY_ANCHOR.get());
                        output.accept(EMANATION_SUPPRESSOR.get());
                        output.accept(MALLEUS_HAMMER.get());
                        output.accept(SENTINEL_ARC.get());
                        output.accept(HUSH_CROSS.get());
                        output.accept(THAUMIEL_GAUNTLET.get());
                        output.accept(DECOMMISSIONER.get());
                        output.accept(VEIL_CLAVER.get());
                        output.accept(MK7_BLACK_SUIT.get());
                        output.accept(MK4_GREY_SUIT.get());
                        output.accept(MK2_WHITE_SUIT.get());
                        output.accept(MK3_ORANGE_SUIT.get());
                        output.accept(MK4_BLUE_SUIT.get());
                        output.accept(VERITAS.get());
                        output.accept(OCULUS.get());
                        output.accept(BANSHEE.get());
                        output.accept(ROOMSWEEPER.get());
                        output.accept(FIRESTORM.get());
                        output.accept(INERTIAL_NULLIFIER.get());
                        output.accept(RAM_AIR_PARACHUTE.get());
                        output.accept(ORBITAL_STRIKE.get());
                        output.accept(PLASMA_BEAM.get());
                        output.accept(ORBITAL_TARGET_TERMINAL_ITEM.get());
                    })
                    .build());

    public Pqpg(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        MENU_TYPES.register(modEventBus);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            modEventBus.addListener(PqpgClient::registerScreens);
        }
    }

    enum GocEffect {
        BOLT, GLOW, SLOW, NULL, RESIST, WEAKNESS, CHAIN, BLIND
    }

    enum GocEquipmentEffect {
        ARMOR, CAMOUFLAGE, INVISIBILITY, FIRE_RESIST, WATER,
        DETECTION, NIGHT_VISION, PANIC, NULL_GRAVITY, SLOW_FALL
    }

    public static void performOrbitalStrike(Level level, BlockPos targetPos) {
        Vec3 target = Vec3.atCenterOf(targetPos);
        level.sendParticles(ParticleTypes.FLASH,
                target.x, target.y + 1.0, target.z,
                1, 0.0, 0.0, 0.0, 0.0);

        BlockPos center = targetPos;
        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-32, -32, -32),
                center.offset(32, 32, 32))) {
            if (pos.distSqr(center) <= 1024.0
                    && !level.getBlockState(pos).isAir()
                    && !level.getBlockState(pos).is(Blocks.BEDROCK)) {
                level.removeBlock(pos, false);
            }
        }

        for (LivingEntity entity : level.getEntitiesOfClass(
                LivingEntity.class,
                net.minecraft.world.phys.AABB.ofSize(target, 64.0, 64.0, 64.0),
                LivingEntity::isAlive)) {
            entity.hurt(level.damageSources().magic(), 24.0F);
            entity.addEffect(new MobEffectInstance(
                    MobEffects.MOVEMENT_SLOWDOWN, 160, 3));
            level.sendParticles(ParticleTypes.EXPLOSION,
                    entity.getX(), entity.getY() + 1.0, entity.getZ(),
                    4, 0.4, 0.4, 0.4, 0.02);
        }
    }

    public static class GocEquipmentItem extends Item {
        private final GocEquipmentEffect effect;

        public GocEquipmentItem(GocEquipmentEffect effect) {
            super(new Properties().stacksTo(1).durability(512));
            this.effect = effect;
        }

        @Override
        public InteractionResultHolder<ItemStack> use(
                Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (player.getCooldowns().isOnCooldown(stack)) {
                return InteractionResultHolder.pass(stack);
            }

            if (!level.isClientSide()) {
                switch (effect) {
                    case ARMOR -> player.addEffect(new MobEffectInstance(
                            MobEffects.DAMAGE_RESISTANCE, 300, 1));
                    case CAMOUFLAGE -> player.addEffect(new MobEffectInstance(
                            MobEffects.INVISIBILITY, 160, 0));
                    case INVISIBILITY -> player.addEffect(new MobEffectInstance(
                            MobEffects.INVISIBILITY, 300, 1));
                    case FIRE_RESIST -> player.addEffect(new MobEffectInstance(
                            MobEffects.FIRE_RESISTANCE, 300, 0));
                    case WATER -> player.addEffect(new MobEffectInstance(
                            MobEffects.WATER_BREATHING, 300, 0));
                    case DETECTION -> player.addEffect(new MobEffectInstance(
                            MobEffects.GLOWING, 200, 0));
                    case NIGHT_VISION -> player.addEffect(new MobEffectInstance(
                            MobEffects.NIGHT_VISION, 300, 0));
                    case PANIC -> {
                        for (LivingEntity target : level.getEntitiesOfClass(
                                LivingEntity.class,
                                player.getBoundingBox().inflate(12),
                                entity -> entity != player)) {
                            target.addEffect(new MobEffectInstance(
                                    MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
                        }
                    }
                    case NULL_GRAVITY -> player.addEffect(new MobEffectInstance(
                            MobEffects.LEVITATION, 100, 0));
                    case SLOW_FALL -> player.addEffect(new MobEffectInstance(
                            MobEffects.SLOW_FALLING, 300, 0));
                }

                stack.hurtAndBreak(1, player, player.getEquipmentSlotForItem(stack));
            }

            player.getCooldowns().addCooldown(stack, 300);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
    }

    public static class GocWeaponItem extends Item {
        private final float damage;
        private final int cooldownTicks;
        private final double radius;
        private final GocEffect effect;

        public GocWeaponItem(float damage, int cooldownTicks,
                             double radius, GocEffect effect) {
            super(new Properties().stacksTo(1).durability(512));
            this.damage = damage;
            this.cooldownTicks = cooldownTicks;
            this.radius = radius;
            this.effect = effect;
        }

        @Override
        public InteractionResultHolder<ItemStack> use(
                Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (player.getCooldowns().isOnCooldown(stack)) {
                return InteractionResultHolder.pass(stack);
            }

            if (!level.isClientSide()) {
                List<LivingEntity> targets = level.getEntitiesOfClass(
                        LivingEntity.class,
                        player.getBoundingBox().inflate(radius),
                        entity -> entity != player && entity.isAlive());

                for (LivingEntity target : targets) {
                    target.hurt(level.damageSources().magic(), damage);
                    applyEffect(target);

                    level.sendParticles(ParticleTypes.END_ROD,
                            target.getX(), target.getY() + target.getBbHeight() * 0.5,
                            target.getZ(), 8, 0.25, 0.25, 0.25, 0.02);
                }

                stack.hurtAndBreak(1, player, player.getEquipmentSlotForItem(stack));
            }

            player.getCooldowns().addCooldown(stack, cooldownTicks);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        private void applyEffect(LivingEntity target) {
            switch (effect) {
                case GLOW -> target.addEffect(new MobEffectInstance(
                        MobEffects.GLOWING, 100, 0));
                case SLOW -> target.addEffect(new MobEffectInstance(
                        MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
                case NULL -> target.addEffect(new MobEffectInstance(
                        MobEffects.WEAKNESS, 120, 1));
                case RESIST -> target.addEffect(new MobEffectInstance(
                        MobEffects.DAMAGE_RESISTANCE, 100, 1));
                case WEAKNESS -> target.addEffect(new MobEffectInstance(
                        MobEffects.WEAKNESS, 140, 2));
                case CHAIN -> target.addEffect(new MobEffectInstance(
                        MobEffects.MOVEMENT_SLOWDOWN, 80, 3));
                case BLIND -> target.addEffect(new MobEffectInstance(
                        MobEffects.BLINDNESS, 80, 0));
                case BOLT -> target.addEffect(new MobEffectInstance(
                        MobEffects.GLOWING, 60, 0));
            }
        }
    }

    public static class OrbitalTargetTerminalBlock extends Block {
        public OrbitalTargetTerminalBlock(Properties properties) {
            super(properties);
        }

        @Override
        public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(
                BlockPos pos, BlockState state) {
            return new OrbitalTargetBlockEntity(pos, state);
        }

        @Override
        public <T extends net.minecraft.world.level.block.entity.BlockEntity>
        BlockEntityTicker<T> getTicker(
                Level level, BlockState state,
                BlockEntityType<T> type) {
            return level.isClientSide() ? null : (tickLevel, pos, blockState, blockEntity) -> {
                if (blockEntity instanceof OrbitalTargetBlockEntity terminal) {
                    terminal.serverTick();
                }
            };
        }

        @Override
        public InteractionResult use(
                BlockState state, Level level, BlockPos pos,
                Player player, InteractionHand hand, BlockHitResult hit) {
            if (!level.isClientSide()) {
                if (level.getBlockEntity(pos) instanceof OrbitalTargetBlockEntity blockEntity) {
                    if (blockEntity.data.get(0) == 0
                            && blockEntity.data.get(1) == 0
                            && blockEntity.data.get(2) == 0) {
                        blockEntity.setTarget(pos.getX(), pos.getY(), pos.getZ());
                    }
                    player.openMenu(blockEntity, pos);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
    }

    public static class OrbitalStrikeItem extends Item {
        public OrbitalStrikeItem() {
            super(new Properties().stacksTo(1).durability(128));
        }

        @Override
        public InteractionResultHolder<ItemStack> use(
                Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (player.getCooldowns().isOnCooldown(stack)) {
                return InteractionResultHolder.pass(stack);
            }

            if (!level.isClientSide()) {
                Vec3 eye = player.getEyePosition();
                Vec3 end = eye.add(player.getViewVector(1.0F).scale(48.0));
                BlockPos lockedTarget = ORBITAL_TARGETS.get(player.getUUID());
                Vec3 target;
                if (lockedTarget != null) {
                    target = Vec3.atCenterOf(lockedTarget);
                } else {
                    HitResult hit = level.clip(new ClipContext(
                            eye, end,
                            ClipContext.Block.COLLIDER,
                            ClipContext.Fluid.NONE,
                            player));
                    target = hit.getLocation();
                }

                level.sendParticles(ParticleTypes.FLASH,
                        target.x, target.y + 1.0, target.z,
                        1, 0.0, 0.0, 0.0, 0.0);

                BlockPos center = BlockPos.containing(target);
                for (BlockPos pos : BlockPos.betweenClosed(
                        center.offset(-32, -32, -32),
                        center.offset(32, 32, 32))) {
                    if (pos.distSqr(center) <= 1024.0
                            && !level.getBlockState(pos).isAir()
                            && !level.getBlockState(pos).is(Blocks.BEDROCK)) {
                        level.removeBlock(pos, false);
                    }
                }

                for (LivingEntity entity : level.getEntitiesOfClass(
                        LivingEntity.class,
                        net.minecraft.world.phys.AABB.ofSize(target, 64.0, 64.0, 64.0),
                        entity -> entity != player && entity.isAlive())) {
                    entity.hurt(level.damageSources().magic(), 24.0F);
                    entity.addEffect(new MobEffectInstance(
                            MobEffects.MOVEMENT_SLOWDOWN, 160, 3));
                    level.sendParticles(ParticleTypes.EXPLOSION,
                            entity.getX(), entity.getY() + 1.0, entity.getZ(),
                            4, 0.4, 0.4, 0.4, 0.02);
                }

                stack.hurtAndBreak(1, player, player.getEquipmentSlotForItem(stack));
            }

            player.getCooldowns().addCooldown(stack, 400);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
    }

    public static class PlasmaBeamItem extends Item {
        public PlasmaBeamItem() {
            super(new Properties().stacksTo(1).durability(256));
        }

        @Override
        public InteractionResultHolder<ItemStack> use(
                Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (player.getCooldowns().isOnCooldown(stack)) {
                return InteractionResultHolder.pass(stack);
            }

            if (!level.isClientSide()) {
                Vec3 start = player.getEyePosition();
                Vec3 direction = player.getViewVector(1.0F).normalize();

                java.util.Set<LivingEntity> hitEntities = new java.util.HashSet<>();
                for (double distance = 1.0; distance <= 36.0; distance += 0.5) {
                    Vec3 point = start.add(direction.scale(distance));

                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                            point.x, point.y, point.z,
                            1, 0.03, 0.03, 0.03, 0.0);

                    BlockPos pos = BlockPos.containing(point);
                    if (!level.getBlockState(pos).isAir()
                            && !level.getBlockState(pos).is(Blocks.BEDROCK)) {
                        level.removeBlock(pos, false);
                    }

                    for (LivingEntity entity : level.getEntitiesOfClass(
                            LivingEntity.class,
                            net.minecraft.world.phys.AABB.ofSize(point, 1.5, 1.5, 1.5),
                            entity -> entity != player && entity.isAlive())) {
                        hitEntities.add(entity);
                    }
                }

                for (LivingEntity entity : hitEntities) {
                    entity.hurt(level.damageSources().magic(), 18.0F);
                    entity.setSecondsOnFire(6);
                    entity.addEffect(new MobEffectInstance(
                            MobEffects.MOVEMENT_SLOWDOWN, 100, 1));

                    BlockPos beamCenter = entity.blockPosition();
                    level.sendParticles(ParticleTypes.EXPLOSION_EMITTER,
                            entity.getX(), entity.getY() + 1.0, entity.getZ(),
                            2, 0.0, 0.0, 0.0, 0.0);

                    for (BlockPos pos : BlockPos.betweenClosed(
                            beamCenter.offset(-10, -6, -10),
                            beamCenter.offset(10, 6, 10))) {
                        if (pos.distSqr(beamCenter) <= 100.0
                                && !level.getBlockState(pos).isAir()
                                && !level.getBlockState(pos).is(Blocks.BEDROCK)) {
                            level.removeBlock(pos, false);
                        }
                    }

                    for (LivingEntity splashTarget : level.getEntitiesOfClass(
                            LivingEntity.class,
                            net.minecraft.world.phys.AABB.ofSize(
                                    entity.position(), 24.0, 24.0, 24.0),
                            target -> target != player
                                    && target != entity
                                    && target.isAlive())) {
                        splashTarget.hurt(level.damageSources().magic(), 10.0F);
                        splashTarget.setSecondsOnFire(3);
                    }
                }

                stack.hurtAndBreak(1, player, player.getEquipmentSlotForItem(stack));
            }

            player.getCooldowns().addCooldown(stack, 240);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
    }
}
