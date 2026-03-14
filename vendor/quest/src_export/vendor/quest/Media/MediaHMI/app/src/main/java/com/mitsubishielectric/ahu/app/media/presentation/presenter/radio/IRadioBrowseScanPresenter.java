/**
 * @file        IRadioBrowseScanPresenter.java
 * @brief       This file contains the MediaBasePresenter methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sridharan N
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link IRadioBrowseScanPresenter}.
 */
public interface IRadioBrowseScanPresenter  extends IMediaBasePresenter {
    /**
     * @brief Method to notify wave band change.
     * @param sourceStateInfo : Object of SourceStateInfo class
     */
    void onWaveBandChanged(SourceStateInfo sourceStateInfo);

    /**
     * @brief Method to set highlighted index of preset.
     * @param index : Current highlighted index.
     */
    void setHighlightedIndex(int index);

    /**
     * @brief Method to notify the current station change
     * @param stationInfo : station info
     */
    void onCurrentStationChanged(StationInfo stationInfo);

    /**
     * @brief Method to notify the request station list
     * @param stationList : station info
     */
    void onNotifyRequestStationList(List<StationInfo> stationList);

    /**
     * @brief Method to notify the scan progress
     * @param progress : status of scan progress
     */
    void onNotifyScanProgress(int progress);

    /**
     * @brief Method to notify the scan complete status
     * @param scanStatus : status of scan completion
     */
    void onNotifyScanComplete(int scanStatus);

    /**
     * @brief Method to notify the request station list complete status
     * @param stationListScanStatus : status of requesting station list completion
     */
    void onNotifyRequestStationListComplete(int stationListScanStatus);

    /**
     * @brief  This method is called request the station list scan.
     * @param  sortMode : Sort mode of station list
     * @return int : request scan station list call status.
     */
    int requestScanStationList(int sortMode);

    /**
     * @brief  This method is called cancel the station list scan request.
     * @return int : cancel request scan station list call status.
     */
    int cancelRequestScanStationList();

    /**
     * @brief  This method is called to tune to a station.
     * @param  stationIdInfo : Instance of StationIdInfo for tuning.
     * @return int : Tune station call status.
     */
    int tuneService(StationIdInfo stationIdInfo);

    /**
     * @brief  Method to request the state of audio ie,Mute On or Mute Off.
     * @return int : Mute state either mute on or mute off.
     */
    int requestRadioMuteState();

    /**
     * @brief Method to changing the audio mute state.
     * @param state : Mute state either mute on or mute off.
     */
    void changeRadioMute(int state);

    /**
     * @brief This callback is notified when the station list request is completed.
     * @param result : station list request result.
     * @param listSize : station list size.
     */
    void onRequestScanStationListComplete(int result, int listSize);

    /**
     * @brief This callback is notified when the visible stationList is updated.
     * @param listSize : new station list size.
     */
    void onUpdateStationList(int listSize);

    /**
     * @brief  This method is called to request the station list.
     * @param  band : Band name.
     * @param  index : Start index of the list item
     * @param  size : Total list item count required
     * @param  sortMode : Sort mode of station list
     */
    void requestGetStationList(int band, int index, int size, int sortMode);

    /**
     * @brief Method to set the lowest preset index status.
     * @param presetButtonPressStatus : Variable to set preset browse list press status.
     */
    void setLowestIndexPreset(boolean presetButtonPressStatus);

    /**
     * @brief Method to set status while item select from browse.
     * @param stationSelectStatus : status of browse select.
     */
    void setStationSelectFromBrowse(boolean stationSelectStatus);

    /**
     * @brief  Get preset list from service.
     * @return List : preset info list.
     */
    List<PresetInfo> getPresetList();

    /**
     * @brief Method is used to cancel radio station scan.
     */
    void onRequestScanStationListCancel();

    /**
     * @brief Method to set the source which is selected.
     * @param source : Source of the selected item in preset/favorite.
     */
    void setSelectedSource(int source);

    /**
     * @brief Method to filter station list.
     * @param bandDab  : Radio band.
     * @return int     : Response value.
     */
    int clearFilteredStationList(int bandDab);

    /**
     * @brief Method  called for getting updated station list.
     */
    void onRefreshListButtonPressed();

    /**
     * @brief  Method to get the reception status.
     * @return int : Status of the reception.
     */
    int getReceptionStatus();
}
