/**
 * @file        PersonalAccountITimer.java
 * @brief       This PersonalAccountITimer class is act as a Interface for PA Service and Vcpu.
 *              It act as timer function.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Jesto.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm;

public interface PersonalAccountITimer {
    void startTimers(int currentAccountMemorySeatPosition);

    void startTimersForClearPersonalData(int currentAccountMemorySeatPosition);

    void notifyClearPersonalData(int carModel, int requestType);

    void resetMemorySeatValue();
}
