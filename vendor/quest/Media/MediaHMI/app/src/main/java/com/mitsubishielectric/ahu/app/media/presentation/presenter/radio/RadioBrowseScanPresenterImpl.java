/**
 * @file        RadioBrowseScanPresenterImpl.java
 * @brief       This file contains the radio browse scan
 *                  presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sridharan N
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio;

import com.mitsubishielectric.ahu.app.media.domain.model.radio.IRadioBrowseScanModel;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.RadioBrowseScanModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioBrowseScanView;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;


/**
 * @brief Implementation of RadioBrowseScanPresenterImpl class.
 *        This class contain implementation for radio browse scan presenter.
 */
public class RadioBrowseScanPresenterImpl extends MediaBasePresenterImpl
        implements IRadioBrowseScanPresenter {

    /**
     * variable to store object of IRadioBrowseScanView.
     */
    private IRadioBrowseScanView mIradioBrowseScanView;

    /**
     * variable to store object of IRadioBrowseScanModel.
     */
    private IRadioBrowseScanModel mIradioBrowseScanModel;

    /**
     * @brief RadioBrowseScanPresenterImpl constructor
     * @param radioBrowseScanView : object of IRadioBrowseScanView
     */
    public RadioBrowseScanPresenterImpl(IRadioBrowseScanView radioBrowseScanView) {
        TraceLog.entryLog();
        mIradioBrowseScanView = radioBrowseScanView;
        mIradioBrowseScanModel = new RadioBrowseScanModelImpl(this);
        initBasePresenter(mIradioBrowseScanView, mIradioBrowseScanModel);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called request the station list scan.
     * @param  sortMode : Sort mode of station list
     * @return int : returns the requestScanStationList call status.
     */
    @Override
    public int requestScanStationList(int sortMode) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIradioBrowseScanModel.requestScanStationList(sortMode);
    }

    /**
     * @brief  This method is called cancel the station list scan request.
     * @return int : returns the cancelRequestScanStationList call status.
     */
    @Override
    public int cancelRequestScanStationList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIradioBrowseScanModel.cancelRequestScanStationList();

    }

    /**
     * @brief Method id used to notify radio scan complete.
     * @param scanStatus : scan complete status.
     */
    @Override
    public void onNotifyScanComplete(int scanStatus) {
        TraceLog.entryLog();
        mIradioBrowseScanView.onNotifyScanComplete(scanStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify radio station list request.
     * @param stationList : station info list.
     */
    @Override
    public void onNotifyRequestStationList(List<StationInfo> stationList) {
        TraceLog.entryLog();
        mIradioBrowseScanView.onNotifyRequestStationList(stationList);
        TraceLog.exitLog();
    }

    /**
     * @brief Method id used to notify radio scan progress.
     * @param progress : scan progress.
     */
    @Override
    public void onNotifyScanProgress(int progress) {
        TraceLog.entryLog();
        mIradioBrowseScanView.onNotifyScanProgress(progress);
        TraceLog.exitLog();
    }

    /**
     * @brief Method id used to notify radio scan station list complete.
     * @param stationListScanStatus : scan status.
     */
    @Override
    public void onNotifyRequestStationListComplete(int stationListScanStatus) {
        TraceLog.entryLog();
        mIradioBrowseScanView.onNotifyRequestStationListComplete(stationListScanStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to tune to a station.
     * @param  stationIdInfo : Instance of StationIdInfo for tuning.
     * @return int : Returns the tune station call status.
     */
    @Override
    public int tuneService(StationIdInfo stationIdInfo) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIradioBrowseScanModel.tuneService(stationIdInfo);
    }

    /**
     * @brief Method to set the lowest preset index status.
     * @param presetButtonPressStatus : Variable to set preset browse list press status.
     */
    @Override
    public void setLowestIndexPreset(boolean presetButtonPressStatus) {
        TraceLog.entryLog();
        mIradioBrowseScanModel.setLowestIndexPreset(presetButtonPressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set status while item select from browse.
     * @param stationSelectStatus : status of browse select.
     */
    @Override
    public void setStationSelectFromBrowse(boolean stationSelectStatus) {
        TraceLog.entryLog();
        mIradioBrowseScanModel.setStationSelectFromBrowse(stationSelectStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to request the state of audio ie,Mute On or Mute Off.
     * @return int : Mute state either mute on or mute off.
     */
    @Override
    public int requestRadioMuteState() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIradioBrowseScanModel.requestRadioMuteState();
    }

    /**
     * @brief Method to changing the audio mute state.
     * @param state : Mute state either mute on or mute off.
     */
    @Override
    public void changeRadioMute(int state) {
        TraceLog.entryLog();
        mIradioBrowseScanModel.changeRadioMute(state);
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when the station list request is completed.
     * @param result : station list request result.
     * @param listSize : station list size.
     */
    @Override
    public void onRequestScanStationListComplete(int result, int listSize) {
        TraceLog.entryLog();
        mIradioBrowseScanView.onRequestScanStationListComplete(result, listSize);
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when the visible stationList is updated.
     * @param listSize : new station list size.
     */
    @Override
    public void onUpdateStationList(int listSize) {
        TraceLog.entryLog();
        mIradioBrowseScanView.onUpdateStationList(listSize);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to request the station list.
     * @param  band : Band name.
     * @param  index : Start index of the list item
     * @param  size  : Total list item count required
     * @param  sortMode : Sort mode of station list
     */
    @Override
    public void requestGetStationList(int band, int index, int size, int sortMode) {
        TraceLog.entryLog();
        mIradioBrowseScanModel.requestGetStationList(band, index, size, sortMode);
        TraceLog.exitLog();
    }

    /**
     * @brief To notify station change.
     * @param stationInfo : object of StationInfo class.
     */
    @Override
    public void onCurrentStationChanged(StationInfo stationInfo) {
        TraceLog.entryLog();
        mIradioBrowseScanView.onCurrentStationChanged(stationInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify Radio wave band change status.
     * @param sourceStateInfo : object of SourceStateInfo.
     */
    @Override
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        mIradioBrowseScanView.onWaveBandChanged(sourceStateInfo);
        TraceLog.exitLog();
    }


    /**
     * @brief Method to set highlighted index of preset.
     * @param index : Current highlighted index.
     */
    @Override
    public void setHighlightedIndex(int index) {
        // Handle highlight index setting
    }

    /**
     * @brief  Get the preset list from service.
     * @return List : preset info list.
     */
    @Override
    public List<PresetInfo> getPresetList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return this.mIradioBrowseScanModel.getPresetList();
    }

    /**
     * @brief Method is used to cancel radio scan.
     */
    @Override
    public void onRequestScanStationListCancel() {
        TraceLog.entryLog();
        mIradioBrowseScanView.onRequestScanStationListCancel();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the source which is selected.
     * @param source : Source of the selected item in preset/favorite.
     */
    @Override
    public void setSelectedSource(int source) {
        TraceLog.entryLog();
        mIradioBrowseScanModel.setSelectedSource(source);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to filter station list.
     * @param bandDab  : Radio band.
     * @return int     : Response value.
     * */
    @Override
    public int clearFilteredStationList(int bandDab) {
        TraceLog.entryLog();
        int response = mIradioBrowseScanModel.clearFilteredStationList(bandDab);
        TraceLog.exitLog();
        return response;
    }

    /**
     * @brief Method  called for getting updated station list.
     */
    public void onRefreshListButtonPressed() {
        TraceLog.entryLog();
        mIradioBrowseScanModel.onRefreshListButtonPressed();
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the reception status.
     * @return int : Status of the reception.
     */
    @Override
    public int getReceptionStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIradioBrowseScanModel.getReceptionStatus();
    }
}
