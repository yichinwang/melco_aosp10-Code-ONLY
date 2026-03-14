/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.subscriptions.errorstatus;

import com.mitsubishielectric.ahu.appservice.tbm.EBUBFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;

/**
 * IErrorStatusInfo interface provide API for getting current error status of TBM components
 */
public interface IErrorStatusInfo {

    /**
     * Return current fail status of Wifi.
     * @return enum {@link com.mitsubishielectric.ahu.appservice.tbm.EFailStatus}
     */
    EFailStatus getWiFiFailSts();

    /**
     * Return current fail status of GPS.
     * @return enum {@link com.mitsubishielectric.ahu.appservice.tbm.EFailStatus}
     */
    EFailStatus getGPSFailSts();

    /**
     * Return current fail status of emergency call.
     * @return enum {@link com.mitsubishielectric.ahu.appservice.tbm.EFailStatus}
     */
    EFailStatus getEcallFailSts();

    /**
     * Return current fail status of system.
     * @return enum {@link com.mitsubishielectric.ahu.appservice.tbm.EFailStatus}
     */
    EFailStatus getSystemFailSts();

    /**
     * Return current fail status of BUB.
     * @return enum {@link com.mitsubishielectric.ahu.appservice.tbm.EBUBFailStatus}
     */
    EBUBFailStatus getBUBFailSts();
}
