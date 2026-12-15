package com.aizistral.enigmaticlegacy.proxy;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.client.EnigmaticClientHelper;
import com.aizistral.enigmaticlegacy.client.Quote;
import com.aizistral.enigmaticlegacy.client.QuoteHandler;
import com.aizistral.enigmaticlegacy.client.fx.PermanentItemPickupParticle;
import com.aizistral.enigmaticlegacy.client.renderers.EndAnchorRenderer;
import com.aizistral.enigmaticlegacy.client.renderers.EnigmaticElytraLayer;
import com.aizistral.enigmaticlegacy.client.renderers.PermanentItemRenderer;
import com.aizistral.enigmaticlegacy.client.renderers.UltimateWitherSkullRenderer;
import com.aizistral.enigmaticlegacy.gui.PermadeathScreen;
import com.aizistral.enigmaticlegacy.gui.containers.LoreInscriberScreen;
import com.aizistral.enigmaticlegacy.handlers.EnigmaticClientEventHandler;
import com.aizistral.enigmaticlegacy.handlers.EnigmaticEventHandler;
import com.aizistral.enigmaticlegacy.handlers.EnigmaticUpdateHandler;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.PatchouliHelper;
import com.aizistral.enigmaticlegacy.items.AstralBreaker;
import com.aizistral.enigmaticlegacy.objects.RevelationTomeToast;
import com.aizistral.enigmaticlegacy.objects.SlotUnlockedToast;
import com.aizistral.enigmaticlegacy.objects.TransientPlayerData;
import com.aizistral.enigmaticlegacy.registries.EnigmaticEntities;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.aizistral.enigmaticlegacy.registries.EnigmaticMenus;
import com.aizistral.enigmaticlegacy.registries.EnigmaticTiles;
import com.aizistral.etherium.client.ShieldAuraLayer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import vazkii.patchouli.client.base.PersistentData;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * 1.21.1 Fabric 客户端代理实现：承接全部渲染器、颜色处理器、粒子/语音/界面回调与客户端瞬态玩家状态。
 */
@Environment(EnvType.CLIENT)
public class ClientProxy extends CommonProxy {
    private static final Random RANDOM = new Random();
    protected final Map<Player, TransientPlayerData> clientTransientPlayerData;
    protected final List<InfinitumCounterEntry> theInfinitumHoldTicks;

    public ClientProxy() {
        super();
        this.clientTransientPlayerData = new WeakHashMap<>();
        this.theInfinitumHoldTicks = new ArrayList<>();
    }

    /**
     * 在客户端初始化入口注册方块实体渲染器、实体渲染器、盔甲渲染层、鞘翅/护盾层、物品颜色与容器界面。
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void initClientSetup() {
        EnigmaticClientHelper.registerItemVariants();

        MenuScreens.register(EnigmaticMenus.LORE_INSCRIBER_CONTAINER, LoreInscriberScreen::new);
        BlockEntityRenderers.register(EnigmaticTiles.END_ANCHOR, EndAnchorRenderer::new);

        this.initEntityRendering();
        this.registerPotionColors();

        // 以太盔甲遵循上游 unseen_armor 隐形视觉设定（低血量由 ShieldAuraLayer 绘制能量护罩）
        ArmorRenderer.register((matrices, vertexConsumers, stack, entity, slot, light, contextModel) -> {
        }, EnigmaticItems.ETHERIUM_HELMET, EnigmaticItems.ETHERIUM_CHESTPLATE,
                EnigmaticItems.ETHERIUM_LEGGINGS, EnigmaticItems.ETHERIUM_BOOTS);

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register(
                (entityType, entityRenderer, registrationHelper, context) -> {
                    if (entityRenderer instanceof PlayerRenderer playerRenderer) {
                        registrationHelper.register(new EnigmaticElytraLayer<>(playerRenderer, context.getModelSet()));
                        registrationHelper.register(new ShieldAuraLayer(playerRenderer, context.getModelSet()));
                    } else if (entityType == EntityType.ARMOR_STAND && entityRenderer instanceof LivingEntityRenderer livingRenderer) {
                        registrationHelper.register(new EnigmaticElytraLayer(livingRenderer, context.getModelSet()));
                    }
                });
    }

    @Override
    public void initEntityRendering() {
        EntityRendererRegistry.register(EnigmaticEntities.PERMANENT_ITEM_ENTITY,
                ctx -> new PermanentItemRenderer(ctx, Minecraft.getInstance().getItemRenderer()));
        EntityRendererRegistry.register(EnigmaticEntities.ENIGMATIC_POTION, ThrownItemRenderer::new);
        EntityRendererRegistry.register(EnigmaticEntities.ULTIMATE_WITHER_SKULL, UltimateWitherSkullRenderer::new);
    }

    private void registerPotionColors() {
        ColorProviderRegistry.ITEM.register((stack, tintIndex) -> {
            if (tintIndex > 0) {
                return -1;
            }
            if (com.aizistral.enigmaticlegacy.helpers.PotionHelper.isAdvancedPotion(stack)) {
                return FastColor.ARGB32.opaque(com.aizistral.enigmaticlegacy.helpers.PotionHelper.getColor(stack));
            }
            return FastColor.ARGB32.opaque(stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getColor());
        }, EnigmaticItems.ULTIMATE_POTION, EnigmaticItems.ULTIMATE_POTION_SPLASH,
                EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticItems.COMMON_POTION,
                EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticItems.COMMON_POTION_LINGERING);

        // 无限之书动态开合角标模型属性
        net.minecraft.client.renderer.item.ItemProperties.register(
                EnigmaticItems.THE_INFINITUM,
                EnigmaticLegacy.id("the_infinitum_open"),
                (stack, world, entity, seed) -> {
                    if (entity instanceof Player player) {
                        for (InfinitumCounterEntry entry : this.theInfinitumHoldTicks) {
                            if (entry.getPlayer() == player && entry.getStack() == stack) {
                                return entry.animValue;
                            }
                        }

                        ItemStack mainhand = player.getMainHandItem();
                        ItemStack offhand = player.getOffhandItem();
                        if ((mainhand == stack || offhand == stack) && SuperpositionHandler.isTheWorthyOne(player)) {
                            this.theInfinitumHoldTicks.add(new InfinitumCounterEntry(player, stack));
                        }
                    }
                    return 0F;
                });
    }

    @Override
    public void displayPermadeathScreen() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            boolean local = mc.isLocalServer();
            mc.level.disconnect();

            if (local) {
                mc.disconnect(new GenericMessageScreen(Component.translatable("menu.savingLevel")));
            } else {
                mc.disconnect();
            }
        }

        PermadeathScreen permadeath = new PermadeathScreen(
                new SelectWorldScreen(new TitleScreen()),
                Component.translatable("gui.enigmaticlegacy.permadeathTitle"),
                Component.translatable("message.enigmaticlegacy.permadeath")
        );
        PermadeathScreen.active = permadeath;
        mc.setScreen(permadeath);
    }

    @Override
    public void clearTransientData() {
        super.clearTransientData();
        this.clientTransientPlayerData.clear();
        this.theInfinitumHoldTicks.clear();
        EnigmaticClientEventHandler.SCHEDULED_TOASTS.clear();
    }

    @Override
    public Map<Player, TransientPlayerData> getTransientPlayerData(boolean clientOnly) {
        return clientOnly ? this.clientTransientPlayerData : this.commonTransientPlayerData;
    }

    @Override
    public void displayReviveAnimation(int entityID, int reviveType) {
        Player player = this.getClientPlayer();
        if (player == null) {
            return;
        }
        Entity entity = player.level().getEntity(entityID);

        if (entity != null) {
            Item item = reviveType == 0 ? EnigmaticItems.COSMIC_SCROLL : EnigmaticItems.THE_CUBE;
            Minecraft.getInstance().particleEngine.createTrackingEmitter(entity, ParticleTypes.TOTEM_OF_UNDYING, 30);

            int amount = 50;
            for (int counter = 0; counter <= amount; counter++) {
                player.level().addParticle(
                        ParticleTypes.FLAME,
                        true,
                        entity.getX() + (Math.random() - 0.5),
                        entity.getY() + (entity.getBbHeight() / 2) + (Math.random() - 0.5),
                        entity.getZ() + (Math.random() - 0.5),
                        (Math.random() - 0.5D) * 0.2,
                        (Math.random() - 0.5D) * 0.2,
                        (Math.random() - 0.5D) * 0.2
                );
            }

            player.level().playLocalSound(entity.getX(), entity.getY(), entity.getZ(),
                    SoundEvents.TOTEM_USE, entity.getSoundSource(), 1.0F, 1.0F, false);

            if (entity == player) {
                ItemStack stack = SuperpositionHandler.getCurioStack(player, item);
                if (stack == null) {
                    stack = new ItemStack(item, 1);
                }
                Minecraft.getInstance().gameRenderer.displayItemActivation(stack);
            }
        }
    }

    @Override
    public void handleItemPickup(int pickuperId, int itemId) {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) {
                return;
            }
            Entity pickuper = mc.level.getEntity(pickuperId);
            Entity entity = mc.level.getEntity(itemId);
            if (pickuper == null || entity == null) {
                return;
            }

            mc.particleEngine.add(new PermanentItemPickupParticle(
                    mc.getEntityRenderDispatcher(), mc.renderBuffers(), mc.level, entity, pickuper));
            mc.level.playLocalSound(pickuper.getX(), pickuper.getY(), pickuper.getZ(),
                    SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F,
                    (RANDOM.nextFloat() - RANDOM.nextFloat()) * 1.4F + 2.0F, false);
        } catch (Throwable ex) {
            EnigmaticLegacy.LOGGER.catching(new Exception("Unknown error when rendering permanent item pickup", ex));
        }
    }

    @Override
    public void updateInfinitumCounters() {
        for (InfinitumCounterEntry entry : new ArrayList<>(this.theInfinitumHoldTicks)) {
            if (entry.getPlayer() == null || entry.getStack() == null) {
                this.theInfinitumHoldTicks.remove(entry);
                continue;
            }

            ItemStack stack = entry.getStack();
            Player player = entry.getPlayer();
            ItemStack mainhand = player.getMainHandItem();
            ItemStack offhand = player.getOffhandItem();

            if ((mainhand == stack || offhand == stack) && SuperpositionHandler.isTheWorthyOne(player)) {
                if (entry.counter > 5) {
                    entry.animValue = 1F;
                } else if (entry.counter == 5) {
                    entry.animValue = 0.5F;
                } else {
                    entry.animValue = 0F;
                }
                entry.counter++;
                continue;
            }

            if (entry.counter <= 0) {
                this.theInfinitumHoldTicks.remove(entry);
            } else {
                if (entry.counter > 5) {
                    entry.counter = 5;
                }
                if (entry.counter > 1) {
                    entry.animValue = 1F;
                } else if (entry.counter == 1) {
                    entry.animValue = 0.5F;
                } else {
                    entry.animValue = 0F;
                }
                entry.counter--;
            }
        }
    }

    @Override
    public void onPlayerTickClient(Player player) {
        if (player == Minecraft.getInstance().player) {
            QuoteHandler.INSTANCE.onPlayerTick(player);
            EnigmaticItems.ENIGMATIC_ELYTRA.onPlayerTickClient(player);

            if (EnigmaticEventHandler.scheduledCubeRevive > 0
                    && !(Minecraft.getInstance().screen instanceof ReceivingLevelScreen)) {
                EnigmaticEventHandler.scheduledCubeRevive--;
                if (EnigmaticEventHandler.scheduledCubeRevive == 0) {
                    this.displayReviveAnimation(player.getId(), 1);
                    EnigmaticEventHandler.scheduledCubeRevive = -1;
                }
            }
        }
    }

    @Override
    public Level getCentralWorld() {
        return Minecraft.getInstance().level;
    }

    @Override
    public UseAnim getVisualBlockAction() {
        return UseAnim.BLOCK;
    }

    @Override
    public Player getPlayer(UUID playerID) {
        if (Minecraft.getInstance().level != null) {
            return Minecraft.getInstance().level.getPlayerByUUID(playerID);
        }
        return null;
    }

    @Override
    public void pushRevelationToast(ItemStack renderedStack, int xp, int knowledge) {
        ToastComponent gui = Minecraft.getInstance().getToasts();
        gui.addToast(new RevelationTomeToast(renderedStack, xp, knowledge));
    }

    @Override
    public void pushSlotUnlockedToast(String slotType) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        ItemStack stack;
        if ("ring".equals(slotType)) {
            stack = new ItemStack(EnigmaticItems.IRON_RING);
        } else if ("scroll".equals(slotType)) {
            stack = new ItemStack(EnigmaticItems.THICC_SCROLL);
        } else if ("spellstone".equals(slotType)) {
            stack = new ItemStack(EnigmaticItems.VOID_PEARL);
        } else {
            stack = new ItemStack(EnigmaticItems.IRON_RING);
        }

        Toast toast = new SlotUnlockedToast(stack, slotType);
        EnigmaticClientEventHandler.SCHEDULED_TOASTS.add(toast);
        EnigmaticEventHandler.DEFERRED_TOASTS.put(player, 5);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void spawnBonemealParticles(Level world, BlockPos pos, int data) {
        if (data == 0) {
            data = 15;
        }

        BlockState blockState = world.getBlockState(pos);
        if (!blockState.isAir()) {
            double spread = 0.5D;
            double height;
            if (blockState.is(Blocks.WATER)) {
                data *= 3;
                height = 1.0D;
                spread = 3.0D;
            } else if (blockState.isSolidRender(world, pos)) {
                pos = pos.above();
                data *= 3;
                spread = 3.0D;
                height = 1.0D;
            } else {
                height = blockState.getShape(world, pos).max(Direction.Axis.Y);
            }

            world.addParticle(ParticleTypes.HAPPY_VILLAGER,
                    pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 0.0D, 0.0D, 0.0D);

            for (int i = 0; i < data; ++i) {
                double dx = RANDOM.nextGaussian() * 0.02D;
                double dy = RANDOM.nextGaussian() * 0.02D;
                double dz = RANDOM.nextGaussian() * 0.02D;
                double base = 0.5D - spread;
                double px = pos.getX() + base + RANDOM.nextDouble() * spread * 2.0D;
                double py = pos.getY() + RANDOM.nextDouble() * height;
                double pz = pos.getZ() + base + RANDOM.nextDouble() * spread * 2.0D;

                world.addParticle(ParticleTypes.HAPPY_VILLAGER, px, py, pz, dx, dy, dz);
            }
        }
    }

    @Override
    public Player getClientPlayer() {
        return Minecraft.getInstance().player;
    }

    @Override
    public String getClientUsername() {
        return Minecraft.getInstance().getUser().getName();
    }

    @Override
    public void playQuote(Quote quote, int delayTicks) {
        QuoteHandler.INSTANCE.playQuote(quote, delayTicks);
    }

    @Override
    public void markPatchouliEntry(ResourceLocation id, boolean read) {
        if (read) {
            PatchouliHelper.markEntryRead(id);
        } else {
            PatchouliHelper.markEntryUnread(id);
        }
    }

    @Override
    public void forcePatchouliBookScale() {
        if (PersistentData.data != null) {
            PersistentData.data.bookGuiScale = 4;
        }
    }

    @Override
    public void showUpdateNotification(Player player) {
        EnigmaticUpdateHandler.handleShowup(player);
    }

    @Override
    public void spawnFlameParticlesClient(double x, double y, double z, int num, boolean check) {
        if (!AstralBreaker.flameParticlesToggle.getValue()) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }

        int amount = num;
        float modifier = 1.0F;
        if (check) {
            ParticleStatus status = Minecraft.getInstance().options.particles().get();
            if (status == ParticleStatus.MINIMAL) {
                modifier = 0.10F;
            } else if (status == ParticleStatus.DECREASED) {
                modifier = 0.25F;
            } else {
                modifier = 0.35F;
            }
        }
        amount *= modifier;

        for (int counter = 0; counter <= amount; counter++) {
            player.level().addParticle(
                    ParticleTypes.FLAME,
                    true,
                    x + (Math.random() - 0.5),
                    y + (Math.random() - 0.5),
                    z + (Math.random() - 0.5),
                    (Math.random() - 0.5D) * 0.1D,
                    (Math.random() - 0.5D) * 0.1D,
                    (Math.random() - 0.5D) * 0.1D
            );
        }
    }

    @Override
    public void spawnPortalParticlesClient(double x, double y, double z, int num, double rangeModifier, boolean check) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        int amount = check ? (int) (num * getClientParticleMultiplier()) : num;

        for (int counter = 0; counter <= amount; counter++) {
            player.level().addParticle(
                    ParticleTypes.PORTAL,
                    true,
                    x,
                    y,
                    z,
                    ((Math.random() - 0.5D) * 2.0D) * rangeModifier,
                    ((Math.random() - 0.5D) * 2.0D) * rangeModifier,
                    ((Math.random() - 0.5D) * 2.0D) * rangeModifier
            );
        }
    }

    @Override
    public void spawnRecallParticlesClient(double x, double y, double z, int num, boolean check) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        int amount = check ? (int) (num * getClientParticleMultiplier()) : num;

        for (int counter = 0; counter <= amount; counter++) {
            player.level().addParticle(
                    ParticleTypes.DRAGON_BREATH,
                    true,
                    x,
                    y,
                    z,
                    (Math.random() - 0.5D) * 0.2D,
                    (Math.random() - 0.5D) * 0.2D,
                    (Math.random() - 0.5D) * 0.2D
            );
        }
    }

    @Override
    public void spawnWitherParticlesClient(double x, double y, double z, int num, boolean check, int mode) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        int amount = check ? (int) (num * getClientParticleMultiplier()) : num;

        if (mode == 0) {
            for (int counter = 0; counter <= amount; counter++) {
                player.level().addParticle(
                        ParticleTypes.LARGE_SMOKE,
                        true,
                        x,
                        y,
                        z,
                        (Math.random() - 0.5D) * 0.2D,
                        (Math.random() - 0.5D) * 0.2D,
                        (Math.random() - 0.5D) * 0.2D
                );
            }
        } else if (mode == 1) {
            for (int counter = 0; counter <= amount; counter++) {
                player.level().addParticle(
                        ParticleTypes.LARGE_SMOKE,
                        true,
                        x + (Math.random() - 0.5D),
                        y,
                        z + (Math.random() - 0.5D),
                        0.0D,
                        0.0D,
                        0.0D
                );
            }
        }
    }

    @Override
    public void spawnGenericParticleClient(double x, double y, double z, int num, boolean check, int effectOrdinal) {
        Player player = this.getClientPlayer();
        if (player == null) {
            return;
        }
        // 序号 1 对应 GUARDIAN_CURSE 守卫者诅咒反制粒子
        if (effectOrdinal == 1) {
            double dist = 0.05;
            double distHearts = 0.5;

            for (int counter = 0; counter < 4; counter++) {
                player.level().addParticle(
                        ParticleTypes.ANGRY_VILLAGER,
                        true,
                        x + SuperpositionHandler.getRandomNegative() * distHearts,
                        y + SuperpositionHandler.getRandomNegative() * distHearts,
                        z + SuperpositionHandler.getRandomNegative() * distHearts,
                        SuperpositionHandler.getRandomNegative() * 1.05,
                        SuperpositionHandler.getRandomNegative() * 1.05,
                        SuperpositionHandler.getRandomNegative() * 1.05
                );
            }

            int amount = check ? (int) (12 * getClientParticleMultiplier()) : 12;
            for (int counter = 0; counter < amount; counter++) {
                player.level().addParticle(
                        ParticleTypes.LARGE_SMOKE,
                        true,
                        x,
                        y,
                        z,
                        SuperpositionHandler.getRandomNegative() * dist,
                        SuperpositionHandler.getRandomNegative() * dist,
                        SuperpositionHandler.getRandomNegative() * dist
                );
            }
        }
    }

    @Override
    public void lookAtClient(double px, double py, double pz) {
        LocalPlayer me = Minecraft.getInstance().player;
        if (me == null) {
            return;
        }
        double dirx = me.getX() - px;
        double diry = me.getY() - py;
        double dirz = me.getZ() - pz;

        double len = Math.sqrt(dirx * dirx + diry * diry + dirz * dirz);
        if (len == 0.0D) {
            return;
        }

        dirx /= len;
        diry /= len;
        dirz /= len;

        double pitch = Math.asin(diry) * 180.0 / Math.PI;
        double yaw = Math.atan2(dirz, dirx) * 180.0 / Math.PI + 90F;

        me.setXRot((float) pitch);
        me.setYRot((float) yaw);
    }

    @Override
    public void forceArrowRotationsClient(int entityID, float rotationYaw, float rotationPitch,
                                          double motionX, double motionY, double motionZ,
                                          double posX, double posY, double posZ) {
        ClientLevel world = Minecraft.getInstance().level;
        if (world == null) {
            return;
        }
        Entity arrow = world.getEntity(entityID);
        if (arrow != null) {
            arrow.addTag("enigmaticlegacy.redirected");
            arrow.moveTo(posX, posY, posZ);
            arrow.setDeltaMovement(motionX, motionY, motionZ);
            arrow.setYRot(rotationYaw);
            arrow.yRotO = rotationYaw;
            arrow.setXRot(rotationPitch);
            arrow.xRotO = rotationPitch;
        }
    }

    private static float getClientParticleMultiplier() {
        ParticleStatus status = Minecraft.getInstance().options.particles().get();
        if (status == ParticleStatus.MINIMAL) {
            return 0.35F;
        } else if (status == ParticleStatus.DECREASED) {
            return 0.65F;
        } else {
            return 1.0F;
        }
    }

    private static class InfinitumCounterEntry {
        private final WeakReference<ItemStack> stack;
        private final WeakReference<Player> player;
        private int counter = 0;
        private float animValue = 0F;

        InfinitumCounterEntry(Player player, ItemStack stack) {
            this.player = new WeakReference<>(player);
            this.stack = new WeakReference<>(stack);
        }

        Player getPlayer() {
            return this.player.get();
        }

        ItemStack getStack() {
            return this.stack.get();
        }
    }
}
