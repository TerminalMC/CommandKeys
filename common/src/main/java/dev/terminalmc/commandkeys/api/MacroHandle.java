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

import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

/**
 * A handle to a command macro
 */
@NonExtendable
public interface MacroHandle {

    /**
     * Direction in which a cycle message can move in
     */
    enum CycleDirection {
        NEXT,
        PREVIOUS
    }

    /**
     * Called every client tick while the handle is in use.
     */
    void tick();

    /**
     * Called when a {@link MacroInput} is used
     *
     * @param input          The input button in question
     * @param cycleDirection The direction in which to move CYCLE inputs (ignored on other types)
     * @return If the trigger was rate limited
     */
    boolean trigger(@NotNull MacroInput input, @NotNull CycleDirection cycleDirection);

    /**
     * Called when a {@link MacroInput} is used
     *
     * @param input The input button in question
     * @return If the trigger was rate limited
     */
    default boolean trigger(@NotNull MacroInput input) {
        return trigger(input, CycleDirection.NEXT);
    }

    /**
     * Deactivate this macro, discarding pending messages
     */
    void deactivate();

    /**
     * Check if a macro is in its active state
     *
     * @return if a macro is currently active
     */
    @Contract(pure = true)
    boolean isActive();
}
