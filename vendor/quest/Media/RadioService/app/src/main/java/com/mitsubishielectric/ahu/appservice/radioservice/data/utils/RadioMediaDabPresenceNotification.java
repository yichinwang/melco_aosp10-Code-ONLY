/* @file      RadioMediaDiagNotifications.java
        * @brief     This is the intermediate class between Handler and other classes which notifies
 *            callback to the media service when diag mode makes changes
         * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
        *            ALL RIGHTS RESERVED
        * @author    Althaf Ahammed
        */

package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import android.os.Handler;

import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class RadioMediaDabPresenceNotification implements IRadioMediaDabPresenceNotification {

    /**
     * Member variable for keeping the instances of RadioMediaDiagHandler.
     */
    private Handler mRadioMediaDabPresenceHandler;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    public RadioMediaDabPresenceNotification(Handler engModeHandler) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
        mRadioMediaDabPresenceHandler = engModeHandler;
    }

    /**
     * @brief This function is to notify Dab presence to MediaService.
     * @param hasDabPresence : boolean to indicate Dab presence.
     */
    @Override
    public void onDabPresenceChange(boolean hasDabPresence) {
        TraceLog.entryLog();
        if (mRadioMediaDabPresenceHandler != null) {
            mLogUtility.info(RadioServiceLogIds.RADIO_MEDIA_DAB_ON_DAB_PRESENCE, hasDabPresence);
            mRadioMediaDabPresenceHandler.sendMessage(
                    mRadioMediaDabPresenceHandler.obtainMessage(
                            RadioConstants.RadioMediaDiagAidlNotification.NOTIFY_DAB_PRESENCE, hasDabPresence));
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mRadioMediaDabPresenceHandler");
        }
        TraceLog.exitLog();
    }
}
