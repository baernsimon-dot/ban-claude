package dev.bantracker.mixin;

import dev.bantracker.BanParser;
import dev.bantracker.BanStore;
import dev.bantracker.BanTracker;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.network.DisconnectionInfo;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DisconnectedScreen.class)
public abstract class DisconnectedScreenMixin {
    @Shadow @Final private DisconnectionInfo info;
    @Unique private boolean bantracker$handled = false;

    @Inject(method = "init", at = @At("TAIL"))
    private void bantracker$detectBan(CallbackInfo ci) {
        if (bantracker$handled) return;
        bantracker$handled = true;

        String address = BanTracker.lastAddress;
        if (address == null) return;

        String title = ((Screen) (Object) this).getTitle().getString();
        String reason = info.reason().getString();
        Long expires = BanParser.parse(title + "\n" + reason);
        if (expires != null) {
            BanStore.put(address, expires);
        }
    }
}
