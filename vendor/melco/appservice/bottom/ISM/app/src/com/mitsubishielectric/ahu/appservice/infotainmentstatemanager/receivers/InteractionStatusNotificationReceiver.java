/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.IInteractionStatusNotificationListener;
import java.util.Objects;

/**
 * Calls corresponding processor when receiving 'Interaction status notification (8580h)' command
 * from V-CPU
 */
public final class InteractionStatusNotificationReceiver extends AbstractNotificationReceiver {
    private final IInteractionStatusNotificationListener mInteractionStatusNotificationListener;

    public InteractionStatusNotificationReceiver(
            IInteractionStatusNotificationListener interactionStatusNotificationListener) {
        mInteractionStatusNotificationListener =
                Objects.requireNonNull(
                        interactionStatusNotificationListener,
                        "ISM. InteractionStatusNotificationListener argument is null");
    }

    @Override
    protected void notifyProcessor(byte[] data) {
        mInteractionStatusNotificationListener.onInteractionStatusNotification();
    }
}
