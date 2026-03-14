/**
 * @file      RadioImageInfoListener.java
 * @brief     This class contains radio image info listener implementation.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Arjun M R
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.radio;

import static com.mitsubishielectric.ahu.app.media.domain.hmidata.media.IMediaServiceRequests.TAG;

import android.os.Bundle;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventHandler;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioImageInfoCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Implementation for RadioImageInfoListener class.
 *        RadioImageInfoListener contains implementations for listening the image info from RadioService
 */
public class RadioImageInfoListener extends IRadioImageInfoCallback.Stub {

    /**
     * Variable to store object of ServiceEventHandler.
     */
    private ServiceEventHandler mServiceEventHandler;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief RadioImageInfoListener constructor.
     * @param serviceEventHandler : Object of ServiceEventHandler.
     */
    public RadioImageInfoListener(ServiceEventHandler serviceEventHandler) {
        mServiceEventHandler = serviceEventHandler;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }


    /**
     * @brief     This callback is notified when station logo changed.
     * @param     stationInfo : Current station information.
     * @exception RemoteException : remote exception.
     */
    @Override
    public void onStationLogoChanged(StationInfo stationInfo) throws RemoteException {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_LOGO_CHANGE, stationInfo);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief     This callback is notified when album art changed.
     * @param     metaInfo : Current metadata information.
     * @exception RemoteException : remote exception.
     */
    @Override
    public void onAlbumArtChanged(MetaInfo metaInfo) throws RemoteException {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_ALBUM_ART_CHANGE, metaInfo);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief     This callback is notified in response of requestAlbumArt api.
     * @param     tunerResult : Tuner result value.
     * @param     metaInfo : Current metadata information.
     * @exception RemoteException : remote exception.
     */
    @Override
    public void onRequestAlbumArt(int tunerResult, MetaInfo metaInfo) throws RemoteException {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt(MediaConstants.BUNDLE_TUNER_RESULT, tunerResult);
        bundle.putParcelable(MediaConstants.BUNDLE_META_INFO, metaInfo);
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_REQUEST_ALBUM_ART,
                bundle);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when Slide Show settings get changed.
     * @param type : Display type of Slideshow
     */
    @Override
    public void onDisplayImageTypeChanged(int type) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "RadioImageListener onDisplayImageTypeChanged" + type);
        mLogUtility.info(MediaHmiLogIds.RADIO_IMAGE_INFO_LISTENER_SLIDE_SHOW_SETTINGS_TYPE, type);
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SLIDE_SHOW_DISPLAY_TYPE, type);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief  Function to get the listener object.
     * @return IRadioImageInfoCallback : current instance of IRadioImageInfoCallback.
     */
    public IRadioImageInfoCallback getRadioImageInfoCallback() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return this;
    }
}
