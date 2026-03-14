/**
 * @file       DialEventHandler.java
 * @brief      Handles phone dial events from external apps
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Joshua Gomez
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.content.Context;
import android.net.Uri;
import android.telecom.PhoneAccount;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * Handles phone dial events from external apps
 */
public class DialEventHandler {

    /**
     * Instance of {@link LogUtility}
     */
    private LogUtility mLogUtility;

    /**
     * Context of app
     */
    private Context mContext;

    /**
     * @brief Initialises context and log object
     * @param context : Context of app
     */
    public DialEventHandler(Context context) {
        mContext = context;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);
    }

    /**
     * @brief Handle received dial event. Initiate dialling and bring up HMI based on current device status
     * @params uri : Uri object containing event data
     */
    public void handleEvent(Uri uri) {
        if (mContext != null && uri != null) {
            mLogUtility.info(PhoneServiceLogIds.DEH_HANDLE_EVENT_URI, uri.toString());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "DEH: uri = " + uri);
            if (PhoneAccount.SCHEME_TEL.equals(uri.getScheme())) {
                PhoneServiceManager psManager = PhoneServiceManager.getInstance(mContext);
                // Check for active call status before initiating dialling
                if (psManager != null && psManager.isDialFeatureAvailable()) {
                    String deviceId = PhoneServiceConstants.EMPTY_STRING;
                    String phoneNumber = uri.getSchemeSpecificPart();
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "DEH: phoneNumber = " + phoneNumber);
                    mLogUtility.info(PhoneServiceLogIds.DEH_HANDLE_EVENT_DATA, phoneNumber);

                    boolean isCarPlayActive = psManager.isCarPlayProjectionActive();
                    boolean isAndroidAutoActive = psManager.isAndroidAutoProjectionActive();
                    boolean isCarLifeActive = psManager.isCarLifeProjectionActive();
                    boolean isHfpActive = !psManager.getConnectedDeviceList(DeviceConstants.PROFILE_HFP).isEmpty();
                    boolean isEcallActive = psManager.isEcallInProgress();

                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "DEH:"
                            + " isCarPlayActive=" + isCarPlayActive
                            + ", isAndroidAutoActive=" + isAndroidAutoActive
                            + ", isCarLifeActive=" + isCarLifeActive
                            + ", isHfpActive=" + isHfpActive
                            + ", isEcallActive=" + isEcallActive);
                    mLogUtility.info(PhoneServiceLogIds.DEH_HANDLE_EVENT_PARAMS, new Integer[] {
                        isCarPlayActive ? PhoneServiceConstants.TRUE : PhoneServiceConstants.FALSE,
                        isAndroidAutoActive ? PhoneServiceConstants.TRUE : PhoneServiceConstants.FALSE,
                        isCarLifeActive ? PhoneServiceConstants.TRUE : PhoneServiceConstants.FALSE,
                        isHfpActive ? PhoneServiceConstants.TRUE : PhoneServiceConstants.FALSE,
                        isEcallActive ? PhoneServiceConstants.TRUE : PhoneServiceConstants.FALSE});

                    if (isEcallActive) {
                        // e-call via tbm is active. ignore dial event.
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "DEH: e-call via tbm. ignore dial event");
                    } else if (isCarPlayActive) {
                        // car play is active. ignore dial event.
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "DEH: cp active. dial to dmm");
                        psManager.dialToDmm(phoneNumber);
                    } else if (isAndroidAutoActive || isCarLifeActive) {
                        // android auto or car life is active. initiate dialing. do not launch hmi
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "DEH: aa or cl active. dialed.");
                        psManager.dial(phoneNumber, deviceId);
                    } else if (isHfpActive) {
                        // hfp connected (or e-call via bt). initiate dialing. launch hmi and show dialing screen.
                        psManager.dial(phoneNumber, deviceId);
                        psManager.showPhoneHmiScreen(PhoneServiceConstants.INVALID_VALUE,
                                PhoneServiceConstants.SCREEN_ID_CALL_IN_PROGRESS,
                                PhoneServiceConstants.EXTRA_PHONE_SERVICE);
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "DEH: hfp active. dialed. hmi launch");
                    } else {
                        psManager.showNoPhoneConnectedPopup(true);
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "DEH: hfp/projection not active. "
                                + "launch hmi and show no phone connected popup");
                    }
                } else {
                    // psm is null or dial feature is not available
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "PSM is null or dial not available");
                    mLogUtility.warn(PhoneServiceLogIds.DEH_PSM_NULL_OR_DIAL_NOT_AVAILABLE);
                }
            } else {
                // event not related to telephone
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "event not related to telephone");
                mLogUtility.warn(PhoneServiceLogIds.DEH_EVENT_NOT_TELEPHONE);
            }
        } else {
            // uri null
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "uri is null");
            mLogUtility.warn(PhoneServiceLogIds.DEH_URI_NULL);
        }
    }

}
