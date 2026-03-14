/**
 * @file        ISiriusxmArtistSongNotificationPresenter.java
 * @brief       This file contains the SiriusxmArtistSongNotificationPresenter interface methods.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;

import java.util.List;

/**
 * @brief This interface is for
 *          {@link SiriusxmArtistSongNotificationPresenterImpl}
 */
public interface ISiriusxmArtistSongNotificationPresenter extends IMediaBasePresenter {

    /**
     * @brief  Method to get artist and song alerts list.
     * @return List : List of artist and songs.
     */
    List<ArtistSongAlertInfo> getArtistAndSongAlerts();

    /**
     * @brief  This method will remove the alert at the specified index.
     * @param  index : Integer value for identifying alert index.
     * @return int  : Status of the api call will be returned.
     */
    int removeArtistAndSongAlert(int index);

    /**
     * @brief  This method will disable or enable the alert at the specified index.
     * @param  disableOrEnable : Int constant for point the operation enable or disable.
     * @param  index           : Integer value for identifying alert index.
     * @return int             : Status of the api call will be returned.
     */
    int enableOrDisableArtistAndSongAlert(int disableOrEnable, int index);

    /**
     * @brief  Method to get ParkingStatus
     */
    int  getParkingStatus(int judgementType);

    /**
     * @brief Method to set siriusxm notification status and send event.
     */
    void setSiriusxmNotificationStatus();
}
