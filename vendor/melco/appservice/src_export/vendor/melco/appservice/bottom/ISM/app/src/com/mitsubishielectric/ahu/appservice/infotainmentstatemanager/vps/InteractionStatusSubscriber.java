/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.CpuCommandHandler;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.ICpuNotificationReceiver;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** This class provides subscription to Interaction status notifications (8580h) in CpuComm */
public final class InteractionStatusSubscriber
        implements IInteractionStatusSubscriber, IVehiclePowerServiceStateListener {
    private static final int INTERACTION_SUBSCRIPTION_COMMAND = 0x8580;
    private static final int INTERACTION_REQUEST_COMMAND = 0;

    private final ICpuComSender mCpuComSender;
    private final ICpuCommandFactory mCpuCommandFactory;
    private final CpuCommandHandler mCommandHandler;
    private final List<ICpuNotificationReceiver> mListeners;

    public InteractionStatusSubscriber(
            ICpuComSender cpuComSender,
            ICpuCommandFactory cpuCommandFactory,
            CpuCommandHandler commandHandler,
            List<ICpuNotificationReceiver> listeners) {
        mCpuCommandFactory =
                Objects.requireNonNull(
                        cpuCommandFactory, "InteractionRequestSender: cpuComFactory is null");
        mCpuComSender =
                Objects.requireNonNull(
                        cpuComSender, "InteractionRequestSender: cpuComSender is null");
        mCommandHandler =
                Objects.requireNonNull(
                        commandHandler, "InteractionRequestSender: commandHandler is null");
        mListeners = new ArrayList<>(listeners);
        if (mListeners.contains(null)) {
            throw new IllegalArgumentException(
                    "InteractionRequestSender: " + "list of listeners contains null");
        }
    }

    @Override
    public void subscribeInteractionStatusNotification() {
        registerInteractionStatusReceivers();
        mCpuComSender.sendCommand(mCpuCommandFactory.createInteractionRequestCommand());
    }

    private void registerInteractionStatusReceivers() {
        for (ICpuNotificationReceiver listener : mListeners) {
            mCommandHandler.registerReceiver(
                    INTERACTION_SUBSCRIPTION_COMMAND, INTERACTION_REQUEST_COMMAND, listener);
        }
    }

    @Override
    public void onAppStart() {
        subscribeInteractionStatusNotification();
    }

    @Override
    public void onAppRestart() {}

    @Override
    public void onAppStop() {}

    @Override
    public void onAppResume() {}
}
