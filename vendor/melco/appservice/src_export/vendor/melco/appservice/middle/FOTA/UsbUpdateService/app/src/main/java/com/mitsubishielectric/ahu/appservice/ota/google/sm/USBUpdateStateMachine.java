/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.ota.common.vps.VpsManagerListener;
import com.mitsubishielectric.ahu.appservice.ota.google.status.IUpdateStatusSetter;

public class USBUpdateStateMachine extends USBAbstractSM {
    private static final String TAG = USBUpdateStateMachine.class.getSimpleName();

    public USBUpdateStateMachine(String machineName, Context context, VpsManagerListener vpsManagerListener,
                                 IUpdateStatusSetter updateStatusSetter) {
        super(machineName, context, vpsManagerListener, updateStatusSetter);
        addState(new IdleState(this, getFacade()));
        addState(new WhatsNewState(this, getFacade()));
        addState(new UnpackingState(this, getFacade()));
        addState(new UserInteractionState(this, getFacade()));
        addState(new UpdateFileCopyState(this, getFacade()));
        addState(new InstallationMCPUState(this, getFacade()));
        addState(new InstallationSXMState(this, getFacade()));
        addState(new InstallationEthernetEndpointState(this, getFacade()));
        addState(new InstallationVCPUState(this, getFacade()));
        addState(new UpdateFinishedState(this, getFacade()));
        addState(new ConsistencyCheckState(this, getFacade()));
        addState(new ConsistencyCheckFailedState(this, getFacade()));

        // Initial state of the state machine after power on
        if (getFacade().getWhatsNew().read() == null) {
            setInitialState(getState(IdleState.class));
        } else {
            setInitialState(getState(ConsistencyCheckState.class));
        }
    }
}
