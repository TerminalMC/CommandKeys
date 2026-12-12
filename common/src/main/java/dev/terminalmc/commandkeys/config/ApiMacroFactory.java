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

package dev.terminalmc.commandkeys.config;

import dev.terminalmc.commandkeys.api.MacroHandle;
import dev.terminalmc.commandkeys.api.MacroInput;
import dev.terminalmc.commandkeys.api.MacroSpec;
import dev.terminalmc.commandkeys.config.Macro.ConflictStrategy;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Objects;
import java.util.stream.Collectors;

@Internal
public final class ApiMacroFactory {

    static final class ApiMacroHandle implements MacroHandle {

        private final Macro macro;

        ApiMacroHandle(Macro macro) {
            this.macro = macro;
        }

        @Override
        public void tick() {
            macro.tick();
        }

        @Override
        public boolean trigger(@NotNull MacroInput input, @NotNull CycleDirection cycleDirection) {
            return macro.trigger(input, cycleDirection);
        }

        @Override
        public void deactivate() {
            macro.deactivateAndCancel();
        }

        @Override
        public boolean isActive() {
            return macro.isActive();
        }
    }

    @Contract("_ -> new")
    public static @NotNull MacroHandle create(@NotNull MacroSpec spec) {
        return new ApiMacroHandle(ApiMacroFactory.createMacro(spec));
    }

    @Contract("_ -> new")
    static @NotNull Macro createMacro(@NotNull MacroSpec spec) {
        Objects.requireNonNull(spec);

        Macro macro = new Macro(
                Macro.addToHistoryDefault,
                Macro.showHudMessageDefault,
                Macro.resumeRepeatingDefault,
                true,
                ConflictStrategy.SUBMIT,
                Macro.SendMode.of(spec.sendMode()),
                Macro.ActivationType.of(spec.activationType()),
                spec.spaceTicks(),
                spec.maxRepeats(),
                Macro.cycleIndexDefault,
                Macro.nameDefault,
                Macro.mcActivatorKeyDefault,
                new Keybind(),
                new Keybind(),
                spec.chatMessages().stream()
                        .map(m -> new Message(m.text(), m.delayTicks()))
                        .collect(Collectors.toCollection(ArrayList::new))

        ).validate();

        macro.useRatelimitStatus = true;
        macro.addToHistoryStatus = macro.addToHistory;
        macro.showHudMessageStatus = macro.showHudMessage;
        macro.resumeRepeatingStatus = macro.resumeRepeating;

        return macro;
    }

    private ApiMacroFactory() {
    }
}

