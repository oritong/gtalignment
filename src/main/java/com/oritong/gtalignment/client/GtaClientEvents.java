package com.oritong.gtalignment.client;

import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IUIMachine;
import com.lowdragmc.lowdraglib.gui.modular.ModularUIGuiContainer;
import com.oritong.chocomocha_core.api.client.ClientHelper;
import com.oritong.gtalignment.GtAlignmentMod;
import com.oritong.gtalignment.client.ui.MachineRateLimitOverlay;
import com.oritong.gtalignment.client.ui.OpeningSuspensionScreen;
import com.oritong.gtalignment.item.GtaItems;
import com.oritong.gtalignment.network.MachineGuiOpenedPacket;
import com.oritong.gtalignment.network.RequestCancelModalPacket;
import com.oritong.gtalignment.network.RequestSenateHearingPacket;
import com.oritong.gtalignment.senate.SenateSecurityManager;
import com.oritong.gtalignment.time.SanFranciscoTimeState;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GtAlignmentMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class GtaClientEvents {
    private GtaClientEvents() {
    }

    @SubscribeEvent
    public static void onClientLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        ClientHelper.execute(GtaClientState::onClientJoinedWorld);
    }

    @SubscribeEvent
    public static void onClientLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        GtaClientState.resetSession();
        GtaClientQuotaState.reset();
        GtaClientSenateState.clear();
        GtaClientDegradeState.clear();
        SanFranciscoTimeState.setClientInverted(false);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }

        GtaClientState.tickLanguagePoll();

        if (mc.screen == null && GtaClientState.consumePendingOpeningPopup()) {
            OpeningSuspensionScreen.open();
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getLevel().isClientSide() || event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }
        boolean sneaking = mc.options.keyShift.isDown()
            || mc.player.isShiftKeyDown()
            || mc.player.isCrouching()
            || mc.player.isSecondaryUseActive();
        if (!sneaking) {
            return;
        }
        ItemStack held = mc.player.getMainHandItem();
        if (!held.isEmpty() && (held.is(GtaItems.fingerprintProbe())
            || held.is(GtaItems.senateApprovalStamp())
            || ToolHelper.is(held, GTToolType.WRENCH))) {
            return;
        }
        BlockPos pos = event.getPos();
        MetaMachine machine = MetaMachine.getMachine(mc.level, pos);
        if (SenateSecurityManager.requiresApproval(machine) && !GtaClientSenateState.isApproved(pos)) {
            GtAlignmentMod.network().sendToServer(new RequestSenateHearingPacket(pos));
            event.setUseBlock(Event.Result.DENY);
            event.setUseItem(Event.Result.DENY);
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
            return;
        }
        if (SenateSecurityManager.isControlledHatch(machine) && GtaClientDegradeState.isExposed(pos)) {
            GtAlignmentMod.network().sendToServer(new RequestCancelModalPacket(pos));
            event.setUseBlock(Event.Result.DENY);
            event.setUseItem(Event.Result.DENY);
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onScreenOpening(ScreenEvent.Opening event) {
        if (event.getNewScreen() == null || event.getNewScreen() == event.getCurrentScreen()) {
            return;
        }
        if (!(event.getNewScreen() instanceof ModularUIGuiContainer guiContainer)) {
            return;
        }
        if (!isGtMachineScreen(guiContainer)) {
            return;
        }
        // Always notify server: server enforces UTC+8 check for Module 1 and 429 retry risk for Module 3.
        if (ClientHelper.player().isPresent()) {
            GtAlignmentMod.network().sendToServer(new MachineGuiOpenedPacket());
        }
    }

    @SubscribeEvent
    public static void onScreenRenderPost(ScreenEvent.Render.Post event) {
        if (event.getScreen() instanceof ModularUIGuiContainer guiContainer && isGtMachineScreen(guiContainer)) {
            MachineRateLimitOverlay.render(event.getGuiGraphics(), guiContainer, event.getMouseX(), event.getMouseY());
        }
    }

    @SubscribeEvent
    public static void onScreenMouseClicked(ScreenEvent.MouseButtonPressed.Pre event) {
        if (event.getButton() == 0
            && event.getScreen() instanceof ModularUIGuiContainer guiContainer
            && isGtMachineScreen(guiContainer)) {
            if (MachineRateLimitOverlay.handleClick(guiContainer, event.getMouseX(), event.getMouseY())) {
                event.setCanceled(true);
            }
        }
    }

    public static boolean isGtMachineScreen(ModularUIGuiContainer guiContainer) {
        if (guiContainer.modularUI == null || guiContainer.modularUI.holder == null) {
            return false;
        }
        Object holder = guiContainer.modularUI.holder;
        return holder instanceof MetaMachine
            || holder instanceof IUIMachine
            || holder instanceof MetaMachineBlockEntity;
    }
}
