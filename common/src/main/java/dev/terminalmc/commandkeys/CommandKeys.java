/*
 * Copyright 2026 TerminalMC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package dev.terminalmc.commandkeys;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.datafixers.util.Pair;
import dev.terminalmc.commandkeys.api.*;
import dev.terminalmc.commandkeys.config.Config;
import dev.terminalmc.commandkeys.config.Keybind;
import dev.terminalmc.commandkeys.config.Macro;
import dev.terminalmc.commandkeys.config.Profile;
import dev.terminalmc.commandkeys.gui.screen.EditScreen;
import dev.terminalmc.commandkeys.gui.screen.MainOptionScreen;
import dev.terminalmc.commandkeys.mixin.accessor.ChatScreenAccessor;
import dev.terminalmc.commandkeys.util.Logging;
import dev.terminalmc.commandkeys.util.PlaceholderUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringUtil;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

import static dev.terminalmc.commandkeys.util.Localization.localized;
import static dev.terminalmc.commandkeys.util.Localization.translationKey;

public class CommandKeys {

    public static final String MOD_ID = "commandkeys";
    public static final String MOD_NAME = "CommandKeys";
    public static final Logger LOG = Logging.getLogger(MOD_ID);
    public static final Component PREFIX = Component.empty()
            .append(Component.literal("[").withStyle(ChatFormatting.DARK_GRAY))
            .append(Component.literal(MOD_NAME).withStyle(ChatFormatting.DARK_AQUA))
            .append(Component.literal("] ").withStyle(ChatFormatting.DARK_GRAY))
            .withStyle(ChatFormatting.GRAY);
    public static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
    public static final KeyMapping CONFIG_KEY = new KeyMapping(
            translationKey("key", "main.edit"),
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_K,
            CATEGORY
    );
    public static final List<KeyMapping> KEYBINDS = new ArrayList<>();

    public static boolean hasResetConfig = false;
    public static String lastConnection = "";
    public static @Nullable MacroInput ratelimitedKey = null;

    private static final List<TickCounter> rateLimiter = new ArrayList<>();

    private static class TickCounter {

        int time = 0;

        int tick() {
            return time++;
        }
    }

    public static void init() {
        Config.getAndSave();
    }

    public static Collection<KeyMapping> getKeybinds() {
        KEYBINDS.add(CONFIG_KEY);
        int macroKeyCount = Config.get().getMacroMcKeyCount();
        for (int i = 1; i <= macroKeyCount; i++) {
            KEYBINDS.add(new KeyMapping(
                    translationKey("key", String.format("main.macro.%02d", i)),
                    InputConstants.Type.KEYBOARD,
                    InputConstants.UNKNOWN.getValue(),
                    CATEGORY
            ));
        }
        return KEYBINDS;
    }

    public static void afterClientTick(Minecraft mc) {
        // Open config screen via keybind
        while (CONFIG_KEY.consumeClick()) {
            mc.gui.setScreen(new MainOptionScreen(mc.gui.screen(), true));
        }

        // Tick ratelimiter
        rateLimiter.removeIf((tc) -> tc.tick() > Config.get().getRatelimitTicks());

        // Tick macros
        if (mc.player != null && mc.level != null && !mc.isPaused()) {
            Config.get().activeProfile().getMacros().forEach(Macro::tick);
            // Note: If multiple macros are triggered in the same tick, the
            // message order will be based on their list positions, not the
            // order in which they were triggered.
        }

        // Config reset warning toast
        if (hasResetConfig && mc.gui.screen() instanceof TitleScreen) {
            hasResetConfig = false;
            mc.gui.toastManager().addToast(new SystemToast(
                    new SystemToast.SystemToastId(15000L),
                    localized("toast", "reset.title"),
                    localized(
                            "toast",
                            "reset.message",
                            Component.literal(Config.UNREADABLE_FILE_NAME)
                                    .withStyle(ChatFormatting.GOLD)
                    )
            ));
        }

        for (int i = 1; i < KEYBINDS.size(); i++) {
            while (KEYBINDS.get(i).consumeClick()) {
                for (Macro m : profile().getMacros()) {
                    if (m.mcActivatorKey == i) {
                        m.trigger(m.getKeybind(), false);
                    }
                }
            }
        }
    }

    @SuppressWarnings("unused")
    public static void onConfigSaved(Config config) {
        // Cache update event (not currently used)
    }

    public static Profile profile() {
        return Config.get().activeProfile();
    }

    public static Screen getConfigScreen(Screen lastScreen) {
        return new MainOptionScreen(lastScreen, inGame());
    }

    public static boolean inGame() {
        LocalPlayer player = Minecraft.getInstance().player;
        return (player != null && player.connection.getConnection().isConnected());
    }

    public static boolean inSingleplayer() {
        return Minecraft.getInstance().getSingleplayerServer() != null;
    }

    public static boolean canTrigger(@NotNull MacroInput ratelimitSrc, boolean sendMessage) {
        if ((!inSingleplayer() || Config.get().ratelimitSp) && rateLimiter.size() >= Config.get()
                .getRatelimitCount()) {
            if (sendMessage && !Objects.equals(ratelimitedKey, ratelimitSrc)) {
                String template = ratelimitSrc instanceof Keybind
                        ? "blocked.ratelimit"
                        : "blocked.ratelimit.input";

                Minecraft.getInstance().gui.hud.getChat()
                        .addClientSystemMessage(PREFIX.copy().append(localized(
                        "message",
                        template,
                        ratelimitSrc.displayName().copy().withStyle(ChatFormatting.GRAY),
                        Component.literal(String.valueOf(Config.get().getRatelimitCount()))
                                .withStyle(ChatFormatting.GRAY),
                        Component.literal(String.valueOf(Config.get().getRatelimitTicks()))
                                .withStyle(ChatFormatting.GRAY)
                ).withStyle(ChatFormatting.RED)));
                ratelimitedKey = ratelimitSrc;
            }
            if (Config.getAndSave().ratelimitStrict)
                rateLimiter.add(new TickCounter());
            return false;
        }
        rateLimiter.add(new TickCounter());
        return true;
    }

    public static void send(String message, boolean addToHistory, boolean showHudMsg) {
        send(message, false, false, addToHistory, showHudMsg);
    }

    public static void type(String message) {
        send(message, true, false, false, false);
    }

    public static void edit(String message) {
        send(message, false, true, false, false);
    }

    public static void send(
            String message,
            boolean type,
            boolean edit,
            boolean addToHistory,
            boolean showHudMsg
    ) {
        ratelimitedKey = null;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null)
            return;
        if (!mc.player.connection.isAcceptingMessages())
            return;
        Pair<String, Integer> result = PlaceholderUtil.replace(message);
        message = result.getFirst();
        int faults = result.getSecond();
        if (faults == 0) {
            if (edit) {
                String finalMessage = message;
                mc.gui.setScreen(new EditScreen((str) -> send(
                        type,
                        finalMessage.replaceAll("%edit%", str),
                        addToHistory,
                        showHudMsg
                )));
            } else {
                send(type, message, addToHistory, showHudMsg);
            }
        } else {
            MutableComponent msg = PREFIX.copy();
            msg.append(localized(
                    "message",
                    "placeholderFault",
                    Component.literal(message).withStyle(ChatFormatting.GRAY)
            ).withStyle(ChatFormatting.RED));
            mc.gui.hud.getChat().addClientSystemMessage(msg);
        }
    }

    private static void send(
            boolean type,
            String message,
            boolean addToHistory,
            boolean showHudMsg
    ) {
        message = StringUtil.filterText(message);
        Minecraft mc = Minecraft.getInstance();
        if (type) {
            ChatScreen screen = new ChatScreen(message, false);
            mc.gui.setScreen(screen);
            int index = message.indexOf("%edit%");
            if (index != -1) {
                EditBox input = ((ChatScreenAccessor) screen).commandkeys$getInput();
                if (input != null) {
                    input.moveCursorTo(index + "%edit%".length(), false);
                    input.moveCursorTo(index, true);
                }
            }
        } else if (message.length() > Config.get().getLengthLimitLength()) {
            MutableComponent msg = PREFIX.copy();
            msg.append(localized(
                    "message",
                    "blocked.lengthlimit",
                    Component.literal(String.valueOf(message.length()))
                            .withStyle(ChatFormatting.GRAY),
                    Component.literal(String.valueOf(Config.get().getLengthLimitLength()))
                            .withStyle(ChatFormatting.GRAY)
            ).withStyle(ChatFormatting.RED));
            mc.gui.hud.getChat().addClientSystemMessage(msg);
        } else {
            // new ChatScreen("").handleChatInput(message, addToHistory)
            // could be slightly better for compat but costs performance.
            if (message.startsWith("/")) {
                mc.player.connection.sendCommand(message.substring(1));
            } else {
                mc.player.connection.sendChat(message);
            }
            if (addToHistory)
                mc.gui.hud.getChat().addRecentChat(message);
            if (showHudMsg)
                mc.gui.hud.setOverlayMessage(
                        Component.literal(message)
                                .withStyle(ChatFormatting.GRAY), false
                );
        }
    }
}
