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

package dev.terminalmc.commandkeys.api;

import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

/**
 * Function that returns information on an update to a source's state. Inputs are compared via
 * equality, so use one instance per input
 */
@FunctionalInterface
public interface MacroInput {

    /**
     * Check if this input is pressed
     *
     * @return If the input is pressed/down
     */
    boolean isDown();

    /**
     * Create a display name for this button to be shown on rate limit errors. This is a complete
     * noun phrase like "controller button B"
     */
    default @NotNull Component displayName() {
        return Component.literal("?");
    }
}
