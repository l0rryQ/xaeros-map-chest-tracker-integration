package fewwan.xaerosmapchesttrackerintegration.mixin.client;

import com.mojang.blaze3d.Blaze3D;
import fewwan.xaerosmapchesttrackerintegration.util.ModCheckUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.net.URI;
import java.net.URISyntaxException;

@Mixin(TitleScreen.class)
public class MixinTitleScreen extends Screen {

    protected MixinTitleScreen(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("RETURN"))
    public void NoMinimapFoundScreen(CallbackInfo ci) {
        if (ModCheckUtils.isXaeroMinimapModLoaded()) return;

        Minecraft.getInstance().setScreenAndShow(new ConfirmScreen(
                confirmed -> {
                    if (confirmed) {
                        try {
                            Blaze3D.openUri(new URI("https://www.curseforge.com/minecraft/mc-mods/xaeros-minimap"));
                        } catch (URISyntaxException e) {
                            throw new RuntimeException(e);
                        }
                    } else {
                        Minecraft.getInstance().stop();
                    }
                },
                Component.translatable("xaeros-map-chest-tracker-integration.noMinimapFound.title").withStyle(ChatFormatting.RED),
                Component.translatable("xaeros-map-chest-tracker-integration.noMinimapFound.message"),
                Component.translatable("xaeros-map-chest-tracker-integration.noMinimapFound.yesText"),
                Component.translatable("xaeros-map-chest-tracker-integration.noMinimapFound.noText")
        ));
    }
}
