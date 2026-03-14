/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.statemachine;

import android.support.annotation.Nullable;

/** States that can be used in state transition table */
public enum TransitionState {
    DISCONNECTED_ALL,
    CONNECTED_USB,
    STARTED_IPOD,
    STARTED_MTP,
    STARTED_BT_PHONE,
    STARTED_BT_PHONE_WITH_USB,
    STARTED_BT_PHONE_WITH_IPOD,
    STARTED_BT_PHONE_WITH_MTP,
    STARTED_BT_AUDIO,
    STARTED_BT_AUDIO_WITH_USB,
    STARTED_BT_AUDIO_WITH_IPOD,
    STARTED_BT_AUDIO_WITH_MTP,
    STARTED_BT_PHONE_AUDIO,
    STARTED_BT_PHONE_AUDIO_WITH_USB,
    STARTED_BT_PHONE_AUDIO_WITH_IPOD,
    STARTED_BT_PHONE_AUDIO_WITH_MTP,
    STARTED_CARPLAY,
    STARTED_WIFI_CARPLAY,
    STARTED_WIFI_CARPLAY_WITH_USB,
    STARTED_ANDROID_AUTO,
    STARTED_CARLIFE,
    STARTED_WIFI5_CARPLAY,
    STARTED_WIFI5_CARPLAY_WITH_USB,
    STARTED_WIFI5_ANDROID_AUTO,
    STARTED_WIFI5_ANDROID_AUTO_WITH_USB;

    /**
     * Find state by name. Method wraps standard {@link #valueOf(String)}and handle possible
     * exception.
     *
     * @param state is a String representation of TansitionState enum value.
     * @return found value or <code>null</code> if there is no TransitionState enum value for passed
     *     string.
     */
    @Nullable
    public static TransitionState findStateByName(@Nullable String state) {
        TransitionState result = null;
        if (state != null) {
            try {
                result = valueOf(state);
            } catch (IllegalArgumentException e) {
                // result is already null
            }
        }
        return result;
    }

    /**
     * Find appropriate TransitionState by ordinal. Encapsulate bounds checks and make this call
     * safe for any incoming parameters.
     *
     * @param state is an ordinal of TransitionState value.
     * @return found value or <code>null</code> if state is out of the bounds of {@link
     *     TransitionState#values()}
     */
    @Nullable
    public static TransitionState findStateByOrdinal(int state) {
        TransitionState result = null;
        if (state > -1 && state < TransitionState.values().length) {
            result = TransitionState.values()[state];
        }
        return result;
    }
}
