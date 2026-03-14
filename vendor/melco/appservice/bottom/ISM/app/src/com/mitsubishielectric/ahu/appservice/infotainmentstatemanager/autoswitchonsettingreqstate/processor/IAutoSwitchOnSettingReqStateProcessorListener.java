/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.autoswitchonsettingreqstate.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAutoSwitchOnMode;

public interface IAutoSwitchOnSettingReqStateProcessorListener {

    /**
     * Notifies listeners about AutoSwitchOnSettingReq state change
     *
     * @param eAutoSwitchOnMode state that changed to
     */
    void onAutoSwitchOnSettingReqStateChanged(EAutoSwitchOnMode eAutoSwitchOnMode);
}
