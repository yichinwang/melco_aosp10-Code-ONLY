/**
 * @file IPersonalAccountCpuComServiceListener.java
 * @brief This IPersonalAccountCpuComServiceListener class is notifies driver and passenger responses.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Jesto.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm;

public interface IPersonalAccountCpuComServiceListener {

    void notifyDriverRecallResponse(int pos);

    void notifyDriverActionResponse(byte[] data);

    void notifyPassengerActionResponse(byte[] data);

    void processTimeHandlerForClearPersonalData(int carModel, int requestType);

    void notifyRestoreDefaultSettingResponse(int cardModel);

    void notifyRestoreDefaultSettingResponseWl();

    void notifyBatteryRemovalStatus(byte batteryStatus);

    void clearRestoreClearPersonalDataFlag();

    void notifyTelematicErrorStatus(int requestType, int carModel);

    void notifyClearRestoreNonReceptionStatus(int carModel);
}
