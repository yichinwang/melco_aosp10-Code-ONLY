/**
 * @file       ITbmFotaCpuComServiceListener.java
 * @brief      ITbmFotaCpuComServiceListener notifies the values received from CpuComService.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sreejith S
 */

package com.mitsubishielectric.ahu.appservice.tbmfotaservice.cpucom;

/**
 * @brief Interface implementation for notify status of tbm.
 */
public interface ITbmFotaCpuComServiceListener {
    /**
     * @brief Interface to notify data.* @param updateStatusOfTbm : Kind TBM update status data
     * @param updateStatusOfTbm - TBM notification status
     */
    void notifyTbmData(int updateStatusOfTbm);
}
