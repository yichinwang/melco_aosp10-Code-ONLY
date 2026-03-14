/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.genresolver;

import android.annotation.NonNull;

import com.mitsubishielectric.ahu.lib.utillib.genresolver.EGeneration;

public interface IGenResolver {

    /**
     * Provides the current Generation.
     * In case of impossibility to detect the Generation - the default value should be returned.
     */
    @NonNull public EGeneration getGeneration();

    public interface IGenSwitchCallback {
        /**
         * Notification about Generation switching in case of detection in the system.
         * The notification is optional (will appear only in case of real Generation
         * switch detection).
         */
        void onGenSwitch(@NonNull EGeneration gen);
    }
}

