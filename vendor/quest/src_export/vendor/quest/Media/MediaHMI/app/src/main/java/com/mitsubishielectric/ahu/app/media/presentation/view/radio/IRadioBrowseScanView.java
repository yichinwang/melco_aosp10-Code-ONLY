/**
 * @file        IRadioBrowseScanView.java
 * @brief       This file contains the radio browse scan view interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sridharan N
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio;

import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link IRadioBrowseScanView}.
 */
public interface IRadioBrowseScanView extends IMediaBaseView {

    /**
     * @brief Method to notify wave band change.
     * @param sourceStateInfo : Object of SourceStateInfo class
     */
    default void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
    }

    /**
     * @brief Method to notify the current station change
     * @param stationInfo : Object of StationInfo
     */
    default void onCurrentStationChanged(StationInfo stationInfo) {
    }

    /**
     * @brief Method to notify the request station list
     * @param stationList : Object of StationInfo
     */
    default void onNotifyRequestStationList(List<StationInfo> stationList) {
    }

    /**
     * @brief Method to notify the scan progress
     * @param progress : status of scan progress
     */
    default void onNotifyScanProgress(int progress) {
    }

    /**
     * @brief Method to notify the scan complete status
     * @param scanStatus : status of scan completion
     */
    default void onNotifyScanComplete(int scanStatus) {
    }

    /**
     * @brief Method to notify the request station list complete status
     * @param stationListScanStatus : status of station list completion
     */
    default void onNotifyRequestStationListComplete(int stationListScanStatus) {
    }

    /**
     * @brief This callback is notified when the station list request is completed.
     * @param result : station list request result.
     * @param listSize : station list size.
     */
    default void onRequestScanStationListComplete(int result, int listSize) {
    }

    /**
     * @brief This callback is notified when the visible stationList is updated.
     * @param listSize : new station list size.
     */
    default void onUpdateStationList(int listSize) {
    }

    /**
     * @brief Method is used cancel radio station scan.
     */
    default void onRequestScanStationListCancel() {
    }
}
