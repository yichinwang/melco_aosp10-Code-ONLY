/**
 * @file       ICpuComBinderReceiver.java
 * @brief      Interface to notify that CpuComService Binder is received.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom;

/**
 * @brief Interface to notify that CpuComService Binder is received.
 */
public interface ICpuComBinderReceiver {

    /**
     * @brief Interface to notify CpuComService Binder is received.
     */
    void onCpuComServiceBinderReceived();

    /**
     * @brief Method to register for CpuComService Binder notification.
     */
    void registerCpuComBinderReceiver();
}
