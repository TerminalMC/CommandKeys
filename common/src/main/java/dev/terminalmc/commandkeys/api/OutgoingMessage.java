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

import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * A message sent by Command Keys to the chat.
 *
 * @param text       The text of the message, begin with / to send a command. For
 *                   {@link MacroSpec.SendMode#CYCLE}, delimit groups of commands with {@code ,,}
 * @param delayTicks How long it should take to send a message. This delay follows the following
 *                   rules:
 *                   <ul>
 *                   <li>Starts from when the macro is triggered on
 *                   {@link MacroSpec.SendMode#RANDOM} and {@link MacroSpec.SendMode#CYCLE}</li>
 *
 *                   <li>Builds cumulatively per message on {@link MacroSpec.SendMode#SEND}
 *                   (if {@code spaceTicks} is zero) and {@link MacroSpec.SendMode#REPEAT}</li>
 *
 *                   <li>Otherwise, it is ignored</li>
 *                   </ul>
 */
public record OutgoingMessage(@NotNull String text, int delayTicks) {

    public OutgoingMessage {
        Objects.requireNonNull(text);
        if (delayTicks < 0)
            throw new IllegalArgumentException("Delay ticks must be greater than or equal to 0");
    }
}
