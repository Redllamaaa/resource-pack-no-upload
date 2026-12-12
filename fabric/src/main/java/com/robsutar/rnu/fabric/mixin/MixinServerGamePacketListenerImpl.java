package com.robsutar.rnu.fabric.mixin;

import com.robsutar.rnu.InitializeHook;
import com.robsutar.rnu.ResourcePackNoUpload;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// handleResourcePackResponse lives in the common (game + configuration) listener since 1.20.2.
@Mixin(ServerCommonPacketListenerImpl.class)
public class MixinServerGamePacketListenerImpl {
    @Inject(method = "handleResourcePackResponse", at = @At("HEAD"))
    private void onHandleResourcePackResponse(ServerboundResourcePackPacket packet, CallbackInfo ci) {
        ResourcePackNoUpload rnu = InitializeHook.instance().rnu();
        if (rnu == null) return;
        // The configuration phase has no player yet; only the play phase matters here.
        if ((Object) this instanceof ServerGamePacketListenerImpl game) {
            rnu.listener().onPlayerResourcePackStatus(game.player, packet.action());
        }
    }
}
