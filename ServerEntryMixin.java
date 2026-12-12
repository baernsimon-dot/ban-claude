package dev.bantracker.mixin;

import dev.bantracker.BanStore;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerServerListWidget;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiplayerServerListWidget.ServerEntry.class)
public abstract class ServerEntryMixin {
    @Shadow @Final private ServerInfo server;

    @Shadow public abstract int getContentX();
    @Shadow public abstract int getContentY();
    @Shadow public abstract int getContentWidth();
    @Shadow public abstract int getContentHeight();

    @Inject(method = "renderContent", at = @At("TAIL"))
    private void bantracker$drawBan(DrawContext ctx, int mouseX, int mouseY, boolean hovered, float delta, CallbackInfo ci) {
        BanStore.Entry ban = BanStore.get(server.address);
        if (ban == null) return;

        int x = getContentX(), y = getContentY(), w = getContentWidth(), h = getContentHeight();
        int red = 0xFFFF3333;

        // roter Schleier + Rahmen
        ctx.fill(x, y, x + w, y + h, 0x55FF0000);
        ctx.fill(x - 1, y - 1, x + w + 1, y, red);
        ctx.fill(x - 1, y + h, x + w + 1, y + h + 1, red);
        ctx.fill(x - 1, y - 1, x, y + h + 1, red);
        ctx.fill(x + w, y - 1, x + w + 1, y + h + 1, red);

        // Text unten rechts
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        Text text = Text.literal(BanStore.describe(ban));
        int tw = tr.getWidth(text);
        int right = x + w - 4;
        int tx = right - tw;
        int ty = y + h - 12;
        ctx.fill(tx - 15, ty - 2, right + 2, ty + 10, 0xCC000000);
        ctx.drawTextWithShadow(tr, text, tx, ty, 0xFFFF5555);

        drawLock(ctx, tx - 12, ty - 1);
    }

    /** Kleines Schloss (9x10 px) aus Rechtecken. */
    private static void drawLock(DrawContext c, int lx, int ly) {
        int white = 0xFFFFFFFF, dark = 0xFF550000;
        c.fill(lx + 2, ly, lx + 7, ly + 1, white);          // Bügel oben
        c.fill(lx + 2, ly + 1, lx + 3, ly + 4, white);      // Bügel links
        c.fill(lx + 6, ly + 1, lx + 7, ly + 4, white);      // Bügel rechts
        c.fill(lx, ly + 4, lx + 9, ly + 10, white);         // Körper
        c.fill(lx + 4, ly + 6, lx + 5, ly + 8, dark);       // Schlüsselloch
    }
}
