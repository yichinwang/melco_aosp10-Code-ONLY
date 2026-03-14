/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.support.systemui;

/**
 * Created by Artur Menchenko (artur.menchenko@globallogic.com)
 */

public final class FullscreenSupport {

    /**
     * Flag to use as argument for setSystemUiVisibility()
     * When used with View.SYSTEM_UI_FLAG_IMMERSIVE or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
     * neither Navigation Bar nor Status Bar can be retrieved using swipe gesture.
     *
     * Disables immersive mode popup.
     */
    public static final int MEAA_BARS_LOCK_FULLSCREEN = Constants.MEAA_BARS_LOCK_FULLSCREEN;

}