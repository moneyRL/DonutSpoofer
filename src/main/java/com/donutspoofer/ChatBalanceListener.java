/*
 * Decompiled with https://jar.tools
 */
package com.donutspoofer;

import java.util.regex.Pattern;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;

public final class ChatBalanceListener {
    private static final Pattern PAID_YOU_PATTERN = Pattern.compile("(?i)^[\\w.]{2,20}\\s+paid\\s+you\\s+\\$\\s*([0-9.,]+\\s*[KMBT]?)$");
    private static final Pattern FOR_AMOUNT_PATTERN = Pattern.compile("(?i)\\bfor\\s+\\$\\s*([0-9.,]+\\s*[KMBT]?)");

    private ChatBalanceListener() {
    }

    public static void register() {
        ClientReceiveMessageEvents.ALLOW_GAME.register(ChatBalanceListener::lambda$register$0);
    }
}
