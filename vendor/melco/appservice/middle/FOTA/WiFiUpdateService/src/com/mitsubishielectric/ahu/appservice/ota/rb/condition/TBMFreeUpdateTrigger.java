/*
 * COPYRIGHT (C) 2019, 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.condition;

import com.mitsubishielectric.ahu.appservice.ota.common.persist.PersistentStore;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeDatabase;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;

import static com.mitsubishielectric.ahu.appservice.ota.rb.condition.UpdatePriority.CRITICAL;
import static com.mitsubishielectric.ahu.appservice.ota.rb.condition.UpdatePriority.UNKNOWN;

/**
 * Class is responsible to check conditions required in order to trigger update flow
 * for the TBM free HU hardware
 */
public class TBMFreeUpdateTrigger {
    private FOTAStateMachine mFOTAStateMachine;
    private IgnOnCounter mIgnOnCounter;
    private TBMFreeDaysCounter mDaysCounter;
    private PersistentStore mPersistentStore;
    private EngModeDatabase mEngModeDatabase;
    private static final String UPDATE_AVAILABLE_KEY = "update_available_key";
    private static final String UPDATE_PRIORITY_KEY = "update_priority_key";

    public TBMFreeUpdateTrigger(FOTAStateMachine sm, PersistentStore ps, EngModeDatabase engModeDatabase) {
        mFOTAStateMachine = sm;
        mIgnOnCounter = new IgnOnCounter(ps);
        mDaysCounter = new TBMFreeDaysCounter(ps);
        mEngModeDatabase = engModeDatabase;
        mPersistentStore = ps;
    }

    /**
     * Trigger update flow if conditions are met.
     *
     * The conditions are:
     *   • If the system already knows a critical update is available: trigger on each boot up
     *   • If the system is not aware of an available update: trigger update each 360 key cycles
     *   • If the system already knows an update is available: trigger update each 60 key cycles
     *   • If the system is not aware of an available update: trigger update each 180 days
     *   • If the system already knows an update is available: trigger update each 30 days
     */
    public void triggerUpdateIfNeeded() {
        if (!mEngModeDatabase.getConditionCheck()) {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.TBM_FREE_TRIGGER_REASON, "Disabled condition check");
            triggerUpdateInternal();
        } else if (getUpdatePriority() == CRITICAL) {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.TBM_FREE_TRIGGER_REASON, "Update is CRITICAL");
            triggerUpdateInternal();
        } else if (mIgnOnCounter.isMaxIgnOnEventsReached(isUpdateAvailableOnServer())) {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.TBM_FREE_TRIGGER_REASON, "Max Ignition ON events reached");
            triggerUpdateInternal();
        } else if (mDaysCounter.isTimePassed(isUpdateAvailableOnServer())) {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.TBM_FREE_TRIGGER_REASON, "Max days counter over");
            triggerUpdateInternal();
        } else {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.TBM_FREE_TRIGGER_REASON, "Conditions were not meet");
        }
    }

    private void triggerUpdateInternal() {
        mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_TBM_FREE_UPDATE_TRIGGER);
    }

    /**
     * Reset all dependent conditions to initial values
     */
    public void resetUpdateTrigger() {
        mIgnOnCounter.resetCount();
        mDaysCounter.stopClock();
        setUpdateAvailableOnServer(false);
        setUpdatePriority(UNKNOWN);
    }

    /**
     * Save update available flag in the persistent store
     *
     * @param updateAvailable <code>true</code> if update available on server
     * <code>false</code> otherwise
     */
    public void setUpdateAvailableOnServer(boolean updateAvailable) {
        mPersistentStore.writeBoolean(UPDATE_AVAILABLE_KEY, updateAvailable);
    }

    /**
     * Is update available on server, saved in the persistent store
     */
    public boolean isUpdateAvailableOnServer() {
        return mPersistentStore.readBoolean(UPDATE_AVAILABLE_KEY, false);
    }

    /**
     * Getter for {@link UpdatePriority} value in persistent store
     *
     * @return {@link UpdatePriority} value, default is <code>UNKNOWN</code>
     */
    public UpdatePriority getUpdatePriority() {
        return UpdatePriority.valueOf(mPersistentStore.readString(UPDATE_PRIORITY_KEY, UNKNOWN.name()));
    }

    /**
     * Setter for {@link UpdatePriority} value from persistent store
     *
     * @param priority is a update download/install priority
     */
    public void setUpdatePriority(UpdatePriority priority) {
        mPersistentStore.writeString(UPDATE_PRIORITY_KEY, priority.name());
    }
}