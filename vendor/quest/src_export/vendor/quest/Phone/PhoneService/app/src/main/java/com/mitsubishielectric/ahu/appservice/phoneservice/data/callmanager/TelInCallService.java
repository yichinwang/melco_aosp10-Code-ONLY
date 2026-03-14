/**
 * @file        TelInCallService.java
 * @brief       Extended class of InCallService. This service will be started when a
 *              call has been initiated in the connected device
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Tony
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager;

import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import android.telecom.Call;
import android.telecom.CallAudioState;
import android.telecom.InCallService;
import android.util.Log;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Extended class of InCallService. This service will be started when a
 *        call has been initiated in the connected device
 */
public class TelInCallService extends InCallService {

    /**
     * Intent name for binding TelInCallService
     */
    public static final String ACTION_LOCAL_BIND = "local_bind";

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Instance of TelInCallServiceCallback to notify the call events
     */
    private TelInCallServiceCallback mCallback;

    /**
     *  @brief Constructor for the class
     */
    public TelInCallService() {
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);
    }

    /**
     * @brief This method returns the binder object for TelInCallService
     * @param intent : intent with bind request.
     * @return service object.
     */
    @Override
    public IBinder onBind(@NonNull Intent intent) {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_INTENT_ACTION, intent.getAction());
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, intent.getAction());
        TraceLog.exitLog();
        return ACTION_LOCAL_BIND.equals(intent.getAction())
                ? new LocalBinder()
                : super.onBind(intent);
    }

    /**
     * @brief This method is invoked when service unbind occurs
     * @param intent : intent with unbind request.
     * @return True if unbind otherwise false
     */
    @Override
    public boolean onUnbind(@NonNull Intent intent) {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneServiceLogIds.PS_TCS_ON_UNBIND_INTENT_ACTION, intent.getAction());
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, intent.getAction());
        TraceLog.exitLog();
        return super.onUnbind(intent);
    }

    /**
     * @brief Called when the audio state changes.
     * @param audioState : The new CallAudioState.
     */
    @Override
    public void onCallAudioStateChanged(CallAudioState audioState) {
        super.onCallAudioStateChanged(audioState);
        TraceLog.entryLog();
        mLogerInstance.info(PhoneServiceLogIds.PS_TCS_ON_CALL_AUDIO_STATE_CHANGED_AUDIO_STATE, "audioState",
                "audioState " + audioState);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "audioState " + audioState);
        TraceLog.exitLog();
    }

    /**
     * @brief Called to bring the in-call screen to the foreground.
     * @param showDialpad : If true, put up the dialpad when the screen is shown.
     */
    @Override
    public void onBringToForeground(boolean showDialpad) {
        super.onBringToForeground(showDialpad);
        TraceLog.entryLog();
        mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_SHOW_DIAL_PAD,
                "showDialpad" + showDialpad);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "showDialpad" + showDialpad);
        TraceLog.exitLog();
    }

    /**
     * @brief Called when a Call has been added to this in-call session.
     * @param call : A newly added Call.
     */
    @Override
    public void onCallAdded(Call call) {
        super.onCallAdded(call);
        TraceLog.entryLog();
        mLogerInstance.info(PhoneServiceLogIds.PS_TCS_ON_CALL_ADDED_EMPTY_STRING,
                "TelInCallService onCallAdded empty String",
                "TelInCallService onCallAdded empty String");
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "");
        if (mCallback != null) {
            mCallback.onCallAdded(call);
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CALLBACK_IS_NULL,
                    "TellinCallService onCallAdded mCallback is null",
                    "TellinCallService onCallAdded  mCallback is null");
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mCallback is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Called when a Call has been removed from this in-call session.
     * @param call : A newly removed Call.
     */
    @Override
    public void onCallRemoved(Call call) {
        super.onCallRemoved(call);
        TraceLog.entryLog();
        mLogerInstance.info(PhoneServiceLogIds.PS_TCS_ON_CALL_REMOVED_EMPTY_STRING);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "");
        if (mCallback != null) {
            mCallback.onCallRemoved(call);
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PS_TCS_ON_CALL_REMOVED_CALLBACK_IS_NULL,
                    "TellinCallService onCallRemoved mCallback is null",
                    "TellinCallService onCallRemoved mCallback is null");
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mCallback is null");
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Called when the ability to add more calls changes.
     * @param canAddCall : Indicates whether an additional call can be added.
     */
    @Override
    public void onCanAddCallChanged(boolean canAddCall) {
        TraceLog.entryLog();
        super.onCanAddCallChanged(canAddCall);
        TraceLog.exitLog();
    }

    /**
     * @brief Called to silence the ringer if a ringing call exists.
     */
    @Override
    public void onSilenceRinger() {
        TraceLog.entryLog();
        super.onSilenceRinger();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to register the TelInCallServiceCallback implemented class
     * @param callback : Instance of TelInCallServiceCallback implemented class
     */
    public void registerCallback(TelInCallServiceCallback callback) {
        TraceLog.entryLog();
        mCallback = callback;
        TraceLog.exitLog();
    }

    /**
     * @brief Function to unregister the TelInCallServiceCallback implemented class
     */
    public void unregisterCallback() {
        TraceLog.entryLog();
        mCallback = null;
        TraceLog.exitLog();
    }

    /**
     * @brief Class to implement the Binder to perform local binding to InCallService
     */
    class LocalBinder extends Binder {
        TelInCallService getService() {
            TraceLog.entryLog();
            TraceLog.exitLog();
            return TelInCallService.this;
        }
    }

    /**
     * @brief This interface contains the methods to notify call updated events
     */
    public interface TelInCallServiceCallback {

        /**
         * @brief This function is invoked when a new call is added
         * @param call : A newly added Call.
         */
        void onCallAdded(Call call);

        /**
         * @brief This function is invoked when a call is removed
         * @param  call : Removed call
         */
        void onCallRemoved(Call call);
    }
}
