/**
 * @file      RadioAnnouncementHandler.java
 * @brief     Class for communicating with the Media HMI.
 *            Provides the radio image info update events.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Zubair KK
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data;

import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;

/**
 * @brief Handler class for notifying radio image info update aidl broadcast from to Media HMI.
 *        This will avoid concurrent notification.
 */
public class RadioImageInfoHandler extends Handler {

    /**
     * Member variable for keeping the instance of RadioServiceManager.
     */
    private final WeakReference<RadioServiceManager> mRadioServiceInstance;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief This is the default constructor for RadioAnnouncementHandler.
     */
    RadioImageInfoHandler(RadioServiceManager radioServiceManager) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
        mRadioServiceInstance = new WeakReference<>(radioServiceManager);
    }

    /**
     * @brief     This method is called when the sendMessage() method of handler is called.
     * @param     msg : Instance of Message, which contains the information passed
     *            through the callback.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     * @exception IllegalStateException : Throws when this method is not in an appropriate
     *            state for the requested operation.
     */
    @Override
    public void handleMessage(Message msg) {
        super.handleMessage(msg);
        TraceLog.entryLog();
        RadioServiceManager radioServiceManager = mRadioServiceInstance.get();
        if (radioServiceManager != null) {
            int broadcastCount = radioServiceManager.beginImageInfoBroadcast();

            for (int index = RadioConstants.ZERO_VALUE; index < broadcastCount; index++) {
                try {
                    switch (msg.what) {
                        case RadioConstants.AIDL_NOTIFY_STATION_LOGO_CHANGED:
                            mLogUtility.info(RadioServiceDabLogIds
                                    .RADIO_SRV_HANDLER_NOTIFY_STATION_LOGO_CHANGED);
                            TraceLog.log(Log.INFO, RadioConstants.TAG, "onStationLogoChanged");
                            radioServiceManager.getRadioDeviceImageInfoList().getBroadcastItem(index)
                                    .onStationLogoChanged((StationInfo) msg.obj);
                            break;

                        case RadioConstants.AIDL_NOTIFY_ALBUM_ART_CHANGED:
                            mLogUtility.info(RadioServiceDabLogIds
                                    .RADIO_SRV_HANDLER_NOTIFY_ALBUM_ART_CHANGED);
                            TraceLog.log(Log.INFO, RadioConstants.TAG, "onAlbumArtChanged");
                            radioServiceManager.getRadioDeviceImageInfoList().getBroadcastItem(index)
                                    .onAlbumArtChanged((MetaInfo) msg.obj);
                            break;

                        case RadioConstants.AIDL_NOTIFY_REQUEST_ALBUM_ART:
                            mLogUtility.info(RadioServiceDabLogIds
                                    .RADIO_SRV_HANDLER_NOTIFY_REQUEST_ALBUM_ART);
                            TraceLog.log(Log.INFO, RadioConstants.TAG, "onRequestAlbumArt");
                            radioServiceManager.getRadioDeviceImageInfoList().getBroadcastItem(index)
                                    .onRequestAlbumArt(msg.arg1, (MetaInfo) msg.obj);
                            break;

                        case RadioConstants.AIDL_NOTIFY_SLIDE_SHOW_STATUS_CHANGE:
                            mLogUtility.info(RadioServiceDabLogIds
                                    .RADIO_IMAGE_INFO_HANDLER_NOTIFY_SLIDE_SHOW_SETTINGS_TYPE);
                            TraceLog.log(Log.INFO, RadioConstants.TAG, "ImageInfoHandler"
                                    + " onDisplayImageTypeChanged");
                            radioServiceManager.getRadioDeviceImageInfoList().getBroadcastItem(index)
                                    .onDisplayImageTypeChanged((int) msg.obj);
                            break;

                        default:
                            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG,
                                    "HandleMessage: message not recognised");

                            break;
                    }

                } catch (RemoteException e) {
                    TraceLog.exceptionLog("RemoteException: ", e);
                } catch (IllegalStateException e) {
                    TraceLog.exceptionLog("IllegalStateException: ", e);
                }
            }
            radioServiceManager.finishImageInfoBroadcast();
        }
        TraceLog.exitLog();
    }
}
