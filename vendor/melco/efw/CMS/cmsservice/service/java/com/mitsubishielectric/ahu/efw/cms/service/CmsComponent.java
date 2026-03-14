/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.service;

import android.support.annotation.NonNull;

/** Common interface of ConnectionManager's component. */
public interface CmsComponent {
    /** Prepares component for work on application start. */
    default void onAppStart() {}

    /** Prepares component for shutdown on application stop. */
    default void onAppStop() {}

    /** Prepares component for work on application resume. */
    default void onAppResume() {}

    /** Prepares component for shutdown on application restart. */
    default void onAppRestart() {}

    /**
     * Registers listeners of system intents. Avoid using a lot of BroadcastReceivers in
     * ConnectionManager.
     */
    default void onRegisterEventListener(@NonNull IEventReceiver r) {}

    /**
     * Interface if local BroadcastReceiver for system intents. List of intent actions are strictly
     * defined.
     */
    interface IEventReceiver {

        /** Registers required listener for handling incoming intents. */
        void registerListener(@NonNull EventListener l);
    }
}
