/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol;

/**
 * Interface is used to receive notification when Abnormal Display Temperature (DISP_OFF) status
 * changes and black screen is required to be displayed/removed
 */
public interface IAbnormalDisplayStatusListener {

    /**
     * method to be called when Abnormal Display Temperature (DISP_OFF) status changes
     *
     * @param abnormalStatus - turn black screen ON if true, remove restriction if false
     */
    void onAbnormalDisplayStatusChanged(boolean abnormalStatus);
}
