// Written for Industrial Nexus (2026-12).
/*
 * This file is part of Titanium
 * Copyright (C) 2026, Horizon Studio <contact@hrznstudio.com>.
 *
 * This code is licensed under GNU Lesser General Public License v3.0, the full license text can be found in LICENSE.txt
 */

package com.hrznstudio.titanium.api.client;

import org.lwjgl.sdl.SDLMouse;

import java.nio.FloatBuffer;

/**
 * Minecraft counts the mouse buttons from 1 (left, middle, right) since it uses SDL. Screen addons, and the buttons that they send
 * to the server, keep the numbers that they always had: 0 left, 1 right, 2 middle.
 */
public final class ScreenMouse {
    private ScreenMouse() {
    }

    public static boolean isLeftPressed() {
        return (SDLMouse.SDL_GetMouseState((FloatBuffer) null, null) & SDLMouse.SDL_BUTTON_LMASK) != 0;
    }

    public static int toAddon(int button) {
        return button == 1 ? 0 : button == 3 ? 1 : button == 2 ? 2 : button - 1;
    }

    public static int toMinecraft(int button) {
        return button == 0 ? 1 : button == 1 ? 3 : button == 2 ? 2 : button + 1;
    }
}
