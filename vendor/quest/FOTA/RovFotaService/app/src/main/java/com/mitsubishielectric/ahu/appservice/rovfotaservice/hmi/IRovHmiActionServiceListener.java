/**
 * @file IRovHmiServiceListener.java
 * @brief IRovHmiServiceListener notifies the values received from hmi
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Ebin Joy
 */

package com.mitsubishielectric.ahu.appservice.rovfotaservice.hmi;

import com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom.AbstractCommand;

/**
 * @brief Interface implementation for IRovHmiServiceListener.
 */
public interface IRovHmiActionServiceListener {
    /**
     * @brief Method to send command to RovFotaCpuComManager on Hmi action.
     */
    void onHmiActionSendCommand(AbstractCommand command);

    /**
     * @brief Method to send EFotaUpdateState to Tbm Fota Service.
     */
    void onRovStatusChangeNotifyArbiter();

    /**
     * @brief Method to send even on complete message from HMI.
     */
    void onUpdateCompleteReceivedFromHmiAction();

    /**
     * @brief Method to send ota unlock status to ISM.
     */
    void onHmiScheduleActionOtaLockStateUnlockRequest();
}
