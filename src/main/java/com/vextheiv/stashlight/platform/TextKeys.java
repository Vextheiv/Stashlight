package com.vextheiv.stashlight.platform;

import com.mojang.blaze3d.platform.InputConstants;

final class TextKeys {
    private TextKeys() {}

    static boolean contains(int code) {
        return code >= InputConstants.KEY_A && code <= InputConstants.KEY_0
            || code >= InputConstants.KEY_SPACE && code <= InputConstants.KEY_SLASH;
    }
}
