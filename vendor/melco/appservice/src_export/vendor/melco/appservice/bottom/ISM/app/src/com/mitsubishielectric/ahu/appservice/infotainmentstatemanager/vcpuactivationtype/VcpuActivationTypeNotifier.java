/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VATN_NOTIF_LISTENER_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import java.util.ArrayList;
import java.util.List;

public final class VcpuActivationTypeNotifier implements IVcpuActivationTypeNotifier {
    private final List<IVcpuActivationTypeListener> mListeners;

    public VcpuActivationTypeNotifier(List<IVcpuActivationTypeListener> listeners) {
        mListeners = new ArrayList<>(listeners);
        if (listeners.contains(null)) {
            throw new IllegalArgumentException(
                    "VcpuActivationTypeNotifier: " + "list of listeners contains null");
        }
    }

    @Override
    public void notifyVcpuActivationType(EVcpuActivationType vcpuActivationType) {
        for (IVcpuActivationTypeListener listener : mListeners) {
            try {
                listener.onVcpuActivationTypeChanged(vcpuActivationType);
            } catch (RuntimeException e) {
                logException(VATN_NOTIF_LISTENER_FAIL, e);
            }
        }
    }
}
