/**
 * @file        NormalRvcBroadcastReceiver.java
 * @brief       NormalRvcBroadcastReceiver is used to handle action from service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Revathy S Surendran
 */

package com.mitsubishielectric.ahu.app.normalrvc;

import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.TAG;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NORMALRVC_BROADCAST_RECEIVER_ON_RECEIVE;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ACTION_CAMERA_NOT_IN_POSITION_POPUP;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ACTION_CAMERA_REMOVE_POPUP;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ACTION_SHOW_TRAILER_SVC_POPUP;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.util.Log;

import com.mitsubishielectric.ahu.app.normalrvc.presentation.view.CameraRvcPopupView;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief NormalRvcBroadcastReceiver is used to handle action from service.
 */
public class NormalRvcBroadcastReceiver extends BroadcastReceiver {

    /**
     * Instance of log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RVC_HMI_FUNCTION_ID);
    /**
     * Instance of CameraRvc PopupView
     */
    private CameraRvcPopupView mCameraRvcPopup;
    /**
     * Instance of Handler
     */
    private Handler mPopupHandler = new Handler();

    /**
     * @brief Method used to handle receiving events from service.
     * @param context : Instance of Context.
     * @param intent : Instance of Intent.
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        TraceLog.entryLog();
        if (context != null && intent != null) {
            if (intent.getAction() != null) {
                TraceLog.log(Log.INFO, TAG, "Inside NormalRvcBroadcastReceiver: onReceive"
                        + intent.getAction());
                mLogUtility.info(NORMALRVC_BROADCAST_RECEIVER_ON_RECEIVE, intent.getAction());
            }
            mCameraRvcPopup = new CameraRvcPopupView(context.getApplicationContext());
            if (intent.getAction() != null && intent.getAction().equals(ACTION_CAMERA_NOT_IN_POSITION_POPUP)) {
                TraceLog.log(Log.INFO, TAG, "mCameraRvcPopup: " + mCameraRvcPopup);
                TraceLog.log(Log.INFO, TAG, "onReceive:ACTION_CAMERA_NOT_IN_POSITION_POPUP");
                mPopupHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        mCameraRvcPopup.showPopup(NormalRvcAppServiceConstants.IPopupType.RVC_POPUP);
                    }
                });
            } else if (intent.getAction() != null && intent.getAction().equals(ACTION_CAMERA_REMOVE_POPUP)) {
                mCameraRvcPopup.dismissPopup();
                TraceLog.log(Log.INFO, TAG, "removed Camera popup");
            } else if (intent.getAction() != null && intent.getAction().equals(ACTION_SHOW_TRAILER_SVC_POPUP)) {
                mCameraRvcPopup.showPopup(NormalRvcAppServiceConstants.IPopupType.TRAILER_SVC_POPUP);
            } else {
                TraceLog.log(Log.INFO, TAG, "onReceive:NOT_HANDLED");
            }
        }
        TraceLog.exitLog();
    }
}
