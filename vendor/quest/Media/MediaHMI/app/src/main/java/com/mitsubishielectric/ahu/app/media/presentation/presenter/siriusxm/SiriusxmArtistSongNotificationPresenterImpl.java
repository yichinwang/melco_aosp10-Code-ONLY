/**
 * @file        SiriusxmArtistSongNotificationPresenterImpl.java
 * @brief       Presenter class which passes artist/song information.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.ISiriusxmArtistSongNotificationModel;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.SiriusxmArtistSongNotificationModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmArtistSongNotificationView;

import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Implementation of SiriusxmArtistSongNotificationPresenterImpl class.
 *        This class contain implementation for siriusxm artist/song notification presenter class.
 */
public class SiriusxmArtistSongNotificationPresenterImpl extends MediaBasePresenterImpl implements
        ISiriusxmArtistSongNotificationPresenter {
    /**
     * Variable to store ISiriusxmArtistSongNotificationView.
     */
    private ISiriusxmArtistSongNotificationView mSiriusxmArtistSongNotificationView;

    /**
     * Variable to store ISiriusxmArtistSongNotificationModel.
     */
    private ISiriusxmArtistSongNotificationModel mSiriusxmArtistSongNotificationModel;

    /**
     * @brief Constructor of SiriusxmArtistSongNotificationPresenterImpl class.
     * @param siriusxmArtistSongNotificationView : Object of ISiriusxmArtistSongNotificationView.
     */
    public SiriusxmArtistSongNotificationPresenterImpl(ISiriusxmArtistSongNotificationView
                                                               siriusxmArtistSongNotificationView) {
        mSiriusxmArtistSongNotificationView = siriusxmArtistSongNotificationView;
        mSiriusxmArtistSongNotificationModel = new SiriusxmArtistSongNotificationModelImpl(this);
        initBasePresenter(mSiriusxmArtistSongNotificationView, mSiriusxmArtistSongNotificationModel);
    }

    /**
     * @brief  Method to get artist and song alerts list.
     * @return List : List of artist and songs.
     */
    @Override
    public List<ArtistSongAlertInfo> getArtistAndSongAlerts() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSiriusxmArtistSongNotificationModel.getArtistAndSongAlerts();
    }

    /**
     * @brief  This method will remove the alert at the specified index.
     * @param  index : Integer value for identifying alert index.
     * @return int  : Status of the api call will be returned.
     */
    public int removeArtistAndSongAlert(int index) {
        return mSiriusxmArtistSongNotificationModel.removeArtistAndSongAlert(index);
    }

    /**
     * @brief  This method will disable or enable the alert at the specified index.
     * @param  disableOrEnable : Int constant for point the operation enable or disable.
     * @param  index           : Integer value for identifying alert index.
     * @return int             : Status of the api call will be returned.
     */
    public int enableOrDisableArtistAndSongAlert(int disableOrEnable, int index) {
        return mSiriusxmArtistSongNotificationModel.enableOrDisableArtistAndSongAlert(disableOrEnable, index);
    }

    /**
     * @brief Method to get parking  status.
     * @param judgementType : judgement type
     */
    public int getParkingStatus(int judgementType) {
        return mSiriusxmArtistSongNotificationModel.getParkingStatus(judgementType);
    }

    /**
     * @brief Method to set siriusxm notification status and send event.
     */
    public void setSiriusxmNotificationStatus() {
        TraceLog.entryLog();
        mSiriusxmArtistSongNotificationModel.setSiriusxmNotificationStatus();
        TraceLog.exitLog();
    }
}
