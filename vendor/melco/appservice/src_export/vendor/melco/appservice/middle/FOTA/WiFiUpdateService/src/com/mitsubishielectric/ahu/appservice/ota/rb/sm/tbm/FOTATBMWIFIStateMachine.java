/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.ota.common.UpdateType;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;

/**
 * Provides FOTA update service State Machine implementation responsible for all stages of the wireless
 * MCPU and VCPU updates using combined modules of TBM and WIFI
 */
public class FOTATBMWIFIStateMachine extends FOTAStateMachine {
    private static final String TAG = FOTATBMWIFIStateMachine.class.getSimpleName();

    public FOTATBMWIFIStateMachine(Context c) {

        super(TAG, UpdateType.TYPE_TBM_WIFI, c);
        // Initial state of the state machine after power on
        addPersistableState(new IdleState(this, getFacade()));
        // HW sync state
        addPersistableState(new EcuHWSyncState(this, getFacade()));
        // DM session started
        addPersistableState(new DMStartedState(this, getFacade()));
        addPersistableState(new WiFiConnectionPendingState(this, getFacade()));
        addPersistableState(new TBMConnectionPendingState(this, getFacade()));
        // DD session started
        addPersistableState(new DDStartedViaWifiState(this, getFacade()));
        addPersistableState(new DDStartedViaTBMState(this, getFacade()));
        // DP session started
        addPersistableState(new DPDownloadingViaWifiState(this, getFacade()));
        addPersistableState(new DPDownloadingViaTBMState(this, getFacade()));
        // DP downloaded
        addPersistableState(new DPDownloadedState(this, getFacade()));
        // Postpone installation when ignition, door, etc.
        addPersistableState(new PostponedState(this, getFacade()));
        // Forced Installation update
        addPersistableState(new ForcedInstallState(this, getFacade()));
        // Pending installation state until receiving response from user
        // about installation acceptance, cancellation, or rescheduling
        addPersistableState(new InstallationPendingState(this, getFacade()));
        addPersistableState(new InstallationRescheduledState(this, getFacade()));
        // Package unpacking state
        addPersistableState(new UnpackingState(this, getFacade()));
        addPersistableState(new InstallingMCPUFWState(this, getFacade()));
        addPersistableState(new InstallingSXMState(this, getFacade()));
        addPersistableState(new InstallingEthernetEndpointState(this, getFacade()));
        addPersistableState(new InstallingVCPUFWState(this, getFacade()));
        // Rollback state for Unpack operation failure
        addPersistableState(new RollBackUnpackState(this, getFacade()));
        // Rollback state for MCPU operation failure
        addPersistableState(new RollBackMCPUState(this, getFacade()));
        // Rollback state for SXM operation failure
        addPersistableState(new RollBackSXMState(this, getFacade()));
        addPersistableState(new RollBackEthernetEndpointState(this, getFacade()));
        // Rollback state for VCPU operation failure
        addPersistableState(new RollBackVCPUState(this, getFacade()));
        addPersistableState(new ConsistencyCheckState(this, getFacade()));
        addPersistableState(new UpdateFinishedState(this, getFacade()));
        // Whats new processing state in case of silent update
        addPersistableState(new WhatsNewProcessingState(this, getFacade()));
        addPersistableState(new ResettingStateMachine(this, getFacade()));

        setInitialState(getFacade().getPrefsPersister().restoreOrDefault(getState(IdleState.class)));
    }
}
