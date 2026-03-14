/**
 * @file      RadioMediaDiagNotifications.java
 * @brief     This is the intermediate class between Handler and other classes which notifies
 *            callback to the media service when diag mode makes changes
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import android.os.Handler;

import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceDabLogIds;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class RadioMediaDiagNotifications implements IRadioMediaDiagNotifications {

    /**
     * Member variable for keeping the instances of RadioMediaDiagHandler.
     */
    private Handler mRadioMediaDiagHandler;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief  This is the default constructor for RadioDiagEngModeNotifications.
     * @param  engModeHandler : Instance of RadioServiceHandler.
     */
    public RadioMediaDiagNotifications(Handler engModeHandler) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
        mRadioMediaDiagHandler = engModeHandler;
    }

    /**
     * @brief This function is notified when band change is called from diag service to radio service.
     * @param band : radio band.
     */
    @Override
    public void onDiagBandChange(int band) {
        TraceLog.entryLog();
        if (mRadioMediaDiagHandler != null) {
            mLogUtility.info(RadioServiceDabLogIds.BAND_CHANGE_TO_DIAG, band);
            mRadioMediaDiagHandler.sendMessage(
                    mRadioMediaDiagHandler.obtainMessage(
                            RadioConstants.RadioMediaDiagAidlNotification.NOTIFY_BAND_CHANGE, band));
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mRadioMediaDiagHandler");
        }
        TraceLog.exitLog();
    }

}
