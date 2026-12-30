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

import dev.terminalmc.commandkeys.config.ApiMacroFactory;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.ApiStatus.Experimental;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * Core class for the CommandKeys API
 */
@Experimental
public final class CommandKeysApi {

    /**
     * The major API version, can have breaking changes
     */
    public static final int API_VERSION_MAJOR = 0;

    /**
     * The minor API version, can have only minor additions (so nothing breaking)
     */
    public static final int API_VERSION_MINOR = 1;

    /**
     * Create a macro of a non-keyboard type
     * <p>
     * Client thread only
     */
    @Contract("_ -> new")
    public static @NotNull MacroHandle createMacro(@NotNull MacroSpec spec) {
        if (!Minecraft.getInstance().isSameThread()) {
            throw new IllegalStateException("CommandKeysApi must be called on the client thread");
        }
        Objects.requireNonNull(spec);

        return ApiMacroFactory.create(spec);
    }

    private CommandKeysApi() {
    }
}
