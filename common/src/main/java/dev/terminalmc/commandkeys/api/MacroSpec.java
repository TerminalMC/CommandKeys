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
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;
import java.util.Objects;

/**
 * A specification for a generic command macro
 *
 * @param chatMessages   The messages sent to the chat from the macro.
 *                       <p>
 *                       These are normalized by
 *                       <ul>
 *                       <li>Trimming whitespace in a manner similar to vanilla</li>
 *
 *                       <li>Dropping blank messages outside {@link SendMode#CYCLE} and
 *                       {@link SendMode#TYPE}</li>
 *                       </ul>
 *                       </p>
 * @param sendMode       The mode in which this message is sent
 * @param activationType The type of interaction that triggers this macro
 * @param spaceTicks     The amount of ticks between sending messages (only affects SEND and
 *                       REPEAT)
 * @param maxRepeats     The max amount of times continually triggering an input will repeat (0
 *                       means unlimited, only affects REPEAT)
 */
public record MacroSpec(
        @NotNull @Unmodifiable List<@NotNull OutgoingMessage> chatMessages,
        @NotNull SendMode sendMode,
        @NotNull ActivationType activationType,
        int spaceTicks,
        int maxRepeats
) {

    /**
     * The possible modes of how the chat message should be sent
     * <ul>
     * <li>{@link SendMode#SEND} inserts the chat messages and sends them, a non-zero
     * {@link MacroSpec#spaceTicks()} spreads out the commands (overriding the message's
     * {@link OutgoingMessage#delayTicks()})</li>
     *
     * <li>{@link SendMode#TYPE} types out the first message but does not send it.
     * Ignores delayTicks.</li>
     *
     * <li>{@link SendMode#EDIT} sends the first message, replacing instances of the {@code %edit%}
     * placeholder with input from the player and ignoring delayTicks.</li>
     *
     * <li>{@link SendMode#CYCLE} cycles between a list of chat messages one at a time
     * (grouping can be achieved by separating commands with {@code ,,})</li>
     *
     * <li>{@link SendMode#REPEAT} repeats the chat messages up to {@link MacroSpec#maxRepeats()}
     * (0 means unlimited) times spaced out by {@link MacroSpec#spaceTicks()}</li>
     *
     * <li>{@link SendMode#RANDOM} randomly runs one command from its commands list</li>
     * </ul>
     */
    public enum SendMode {
        SEND,
        TYPE,
        EDIT,
        CYCLE,
        RANDOM,
        REPEAT
    }

    /**
     * The type of activation to use. Vanilla only triggers once per press through the API, as there
     * is no vanilla key repeating to fall back on.
     * <ul>
     * <li>{@link ActivationType#HOLD} keeps the macro triggered for as long as it is pressed.</li>
     *
     * <li>{@link ActivationType#VANILLA} replicates the vanilla behavior of releasing immediately
     * after a press</li>
     *
     * <li>{@link ActivationType#RELEASE} runs on control release, behaves like
     * {@link ActivationType#VANILLA} otherwise</li>
     * </ul>
     */
    public enum ActivationType {
        HOLD,
        VANILLA,
        RELEASE
    }

    public MacroSpec {
        chatMessages = List.copyOf(chatMessages);
        Objects.requireNonNull(sendMode);
        Objects.requireNonNull(activationType);
        if (chatMessages.isEmpty()) {
            throw new IllegalArgumentException(
                    "there must be at least one chat message associated with a command"
            );
        }
        if (spaceTicks < 0) {
            throw new IllegalArgumentException("spaceTicks must not be negative");
        }
        if (maxRepeats < 0) {
            throw new IllegalArgumentException("maxRepeats must not be negative");
        }
    }

    public MacroSpec(
            @NotNull List<@NotNull OutgoingMessage> chatMessages,
            @NotNull SendMode sendMode,
            @NotNull ActivationType activationType,
            int spaceTicks
    ) {
        this(chatMessages, sendMode, activationType, spaceTicks, 0);
    }

    public MacroSpec(
            @NotNull List<@NotNull OutgoingMessage> chatMessages,
            @NotNull SendMode sendMode,
            @NotNull ActivationType activationType
    ) {
        this(chatMessages, sendMode, activationType, 0, 0);
    }
}
