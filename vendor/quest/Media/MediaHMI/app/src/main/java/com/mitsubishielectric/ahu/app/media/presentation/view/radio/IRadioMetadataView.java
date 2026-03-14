/**
 * @file        IRadioMetadataView.java
 * @brief       This file contains the radio metadata view interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Lasitha M
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio;

import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;

import java.util.List;


/**
 * @brief This interface is for
 *        {@link RadioMetadataFragment}.
 */
public interface IRadioMetadataView extends IMediaBaseView {

    /**
     * @brief Method  used to notify radio station change.
     * @param stationInfo : Object of StationInfo class.
     */
    default void onCurrentStationChanged(StationInfo stationInfo) {
        //default method  used to notify radio station change.

    }

    /**
     * @brief Method to load metadata.
     * @param metadataInfo : Object of MetaInfo class.
     */
    default void onMetaDataChanged(MetaInfo metadataInfo) {
        //default method to load metadata.

    }

    /**
     * @brief This method is notified when seek is completed or cancelled.
     * @param stationInfo : Object of StationInfo class
     */
    default void onTuneScanComplete(StationInfo stationInfo) {
        //default method notified when seek is completed or cancelled.
    }

    /**
     * @brief This method is notified failed station from service.
     * @param statinInfoObj : Object of StationInfo class.
     */
    default void onFailedServiceFollowing(StationInfo statinInfoObj) {
        //default method notified when notified failed station from service.
    }

    /**
     * @brief This callback is notified when station logo changed.
     * @param stationInfo : Current station information
     */
    default void onStationLogoChanged(StationInfo stationInfo) {
        //default method notified when station logo changed.
    }

    /**
     * @brief This callback is notified when album art changed.
     * @param metaInfo : Current metadata information
     */
    default void onAlbumArtChanged(MetaInfo metaInfo) {
        //default method notified when album art changed.
    }

    /**
     * @brief This callback is notified in response of requestAlbumArt api.
     * @param tunerResult : Tuner result value
     * @param metaInfo    : Current metadata information
     */
    default void onRequestAlbumArt(int tunerResult, MetaInfo metaInfo) {
        //default method notified in response of requestAlbumArt api.
    }

    /**
     * @brief This method is used to update TA icon.
     * @param taStatus : Status of TA.
     */
    default void onUpdateTaIcon(boolean taStatus) {
        //default method notified in response of onUpdateTaIcon api.
    }

    /**
     * @brief This callback is notified when EPG change updated.
     * @param reason : Reason for EPG update
     * @param serviceId : Station id of notified EPG
     * @param epgs : Updated EPG list
     */
    default void onCurrentEpgChanged(int reason, StationIdInfo serviceId, List<EpgInfo> epgs) {
        //default method notified in response of onCurrentEpgChanged api.
    }

    /**
     * @brief This method is to notify time format change.
     * @param timeFormat : updated time format.
     */
    default void onTimeFormatChanged(int timeFormat) {
        //default method notified in response of onTimeFormatChanged api.
    }

    /**
     * @brief This method is used to update AF icon.
     * @param afStatus : Status of AF
     */
    default void onUpdateAfStatusIcon(int afStatus) {
        //default method notified in response of AF status change api.
    }


    /**
     * @brief This callback is notified when Slide Show settings get changed.
     * @param type : Display type of Slideshow
     */
    default void onDisplayImageTypeChanged(int type) {
        //default method notified in response of Slide Show settings change.
    }
}
