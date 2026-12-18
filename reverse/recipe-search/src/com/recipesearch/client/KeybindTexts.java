/*
 * Decompiled with CFR 0.152.
 */
package com.recipesearch.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;

public final class KeybindTexts {
    private KeybindTexts() {
    }

    public static Component of(KeyMapping mapping) {
        if (mapping == null) {
            return Component.literal((String)"?");
        }
        InputConstants.Key key = KeyMappingHelper.getBoundKeyOf((KeyMapping)mapping);
        if (key.getType() == InputConstants.Type.KEYSYM) {
            int code = key.getValue();
            if (code >= 65 && code <= 90) {
                char letter = (char)(65 + (code - 65));
                return Component.literal((String)String.valueOf(letter));
            }
            if (code >= 48 && code <= 57) {
                char digit = (char)(48 + (code - 48));
                return Component.literal((String)String.valueOf(digit));
            }
            return switch (code) {
                case 344 -> Component.literal((String)"Right Shift");
                case 340 -> Component.literal((String)"Left Shift");
                case 345 -> Component.literal((String)"Right Ctrl");
                case 341 -> Component.literal((String)"Left Ctrl");
                case 346 -> Component.literal((String)"Right Alt");
                case 342 -> Component.literal((String)"Left Alt");
                case 32 -> Component.literal((String)"Space");
                case 257 -> Component.literal((String)"Enter");
                case 259 -> Component.literal((String)"Backspace");
                case 258 -> Component.literal((String)"Tab");
                case 256 -> Component.literal((String)"Esc");
                default -> mapping.getTranslatedKeyMessage();
            };
        }
        return mapping.getTranslatedKeyMessage();
    }
}

