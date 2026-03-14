/**
 * @file      SiriusxmArtistSongNotificationModelImpl.java
 * @brief     Model class for getting channel info for siriusxm artist/song notification fragment.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventHandler;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmArtistSongNotificationPresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Implementation of SiriusxmArtistSongNotificationModelImpl class.
 *        This class contains the implementation for siriusxm artist/song notification model class.
 */
public class SiriusxmArtistSongNotificationModelImpl extends MediaBaseModelImpl implements
        ISiriusxmArtistSongNotificationModel {

    /**
     * Variable to store ISiriusxmArtistSongNotificationPresenter.
     */
    ISiriusxmArtistSongNotificationPresenter mSiriusxmArtistSongNotificationPresenter;

    /**
     * Variable to store object of ServiceEventHandler.
     */
    ServiceEventHandler mServiceEventHandler;

    /**
     * @brief Constructor of SiriusxmArtistSongNotificationModelImpl class.
     * @param siriusxmArtistSongNotificationPresenter : Object of ISiriusxmArtistSongNotificationPresenter.
     */
    public SiriusxmArtistSongNotificationModelImpl(ISiriusxmArtistSongNotificationPresenter
                                                           siriusxmArtistSongNotificationPresenter) {
        mSiriusxmArtistSongNotificationPresenter = siriusxmArtistSongNotificationPresenter;
        initBaseModel(mSiriusxmArtistSongNotificationPresenter);
        mServiceEventHandler = ServiceInterfaceManager.getInstance().getServiceHandler();
    }

    /**
     * @brief  Method to get artist and song alerts list.
     * @return List : List of artist and songs.
     */
    @Override
    public List<ArtistSongAlertInfo> getArtistAndSongAlerts() {
        TraceLog.entryLog();
        List<ArtistSongAlertInfo> artistSongAlertInfoList;
        artistSongAlertInfoList = getSiriusxmHmiServiceInterface().getArtistAndSongAlerts();
        TraceLog.exitLog();
        return artistSongAlertInfoList;
    }

    /**
     * @brief  This method will remove the alert at the specified index.
     * @param  index : Integer value for identifying alert index.
     * @return int  : Status of the api call will be returned.
     */
    public int removeArtistAndSongAlert(int index) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getSiriusxmHmiServiceInterface().removeArtistAndSongAlert(index);
    }

    /**
     * @brief  This method will disable or enable the alert at the specified index.
     * @param  disableOrEnable : Int constant for point the operation enable or disable.
     * @param  index           : Integer value for identifying alert index.
     * @return int             : Status of the api call will be returned.
     */
    public int enableOrDisableArtistAndSongAlert(int disableOrEnable, int index) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getSiriusxmHmiServiceInterface().enableOrDisableArtistAndSongAlert(
                disableOrEnable, index);
    }

    /**
     * @brief Method to get parking  status.
     * @param judgementType : judgement type
     */
    public int getParkingStatus(int judgementType) {
        return getMediaHmiServiceInterface().getParkingStatus(judgementType);
    }

    /**
     * @brief Method to set siriusxm notification status and send event.
     */
    @Override
    public void setSiriusxmNotificationStatus() {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_SXM_MANAGE_NOTIFICATION);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.log(Log.INFO, TAG, "Sent HMI_REQUEST_SXM_MANAGE_NOTIFICATION");
        TraceLog.entryLog();
    }
}
