package com.donutspoofer;

import com.donutspoofer.ui.ClickGuiIntegration;
import com.donutspoofer.ui.DiscordRpcManager;
import com.donutspoofer.ui.PhantomConfig;
import com.donutspoofer.ui.PhantomVisuals;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class SpooferClientMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ConfigManager.load();
        PhantomConfig.load();
        ElytraTooltipHandler.register();
        ClickGuiIntegration.register();
        PhantomVisuals.register();
        DiscordRpcManager.init();

        KeyBinding openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.donutspoofer.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_LEFT_ALT,
                KeyBinding.Category.MISC
        ));

        ClientSendMessageEvents.ALLOW_COMMAND.register(command -> {
            String cmd = command.trim().toLowerCase();
            if ((SpooferConfig.enabled || SpooferConfig.fakePay)
                    && (cmd.equals("money") || cmd.equals("bal") || cmd.equals("balance"))) {
                FakePayManager.showMoneyBalance();
                return false;
            }
            return true;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new SpooferScreen());
            }
            FakeNametagManager.tick(client);
            FakeElytraManager.tick(client);
            FakePayManager.tick(client);
        });
    }
}
