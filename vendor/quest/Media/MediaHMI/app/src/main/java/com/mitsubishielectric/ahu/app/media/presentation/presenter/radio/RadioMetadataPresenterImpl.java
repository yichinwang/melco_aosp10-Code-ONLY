/**
 * @file        RadioMetadataPresenterImpl.java
 * @brief       This file contains the metadata presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Lasitha M
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio;

import com.mitsubishielectric.ahu.app.media.domain.model.radio.IRadioMetadataModel;

import com.mitsubishielectric.ahu.app.media.domain.model.radio.RadioMetadataModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioMetadataView;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Implementation of radio metadata Presenter class.
 *        This class contain implementation for radio meta Data presenter class.
 */
public class RadioMetadataPresenterImpl extends MediaBasePresenterImpl
        implements IRadioMetadataPresenter {

    /**
     * variable store object of IRadioMetadataView.
     */
    IRadioMetadataView mRadioMetadataView;

    /**
     * variable store object of IRadioMetadataModel.
     */
    private IRadioMetadataModel mRadioMetadataModel;

    /**
     * @brief RadioMetadataPresenterImpl constructor.
     * @param radioMetadataView : object of IRadioMetadataView.
     */
    public RadioMetadataPresenterImpl(IRadioMetadataView radioMetadataView) {
        mRadioMetadataView = radioMetadataView;
        mRadioMetadataModel = new RadioMetadataModelImpl(this);
        // Initialize media base presenter class
        initBasePresenter(mRadioMetadataView, mRadioMetadataModel);
    }

    /**
     * @brief  Method to get current radio station info.
     * @return StationInfo : StationInfo object.
     */
    @Override
    public StationInfo getCurrentStationInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioMetadataModel.getCurrentStationInfo();
    }

    /**
     * @brief  Method to get current radio meta data.
     * @return MetaInfo : MetaInfo object.
     */
    @Override
    public MetaInfo getCurrentMetadata() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioMetadataModel.getCurrentMetadata();
    }

    /**
     * @brief Callback method to notify radio metadata.
     * @param metadataInfo : metadata info.
     */
    @Override
    public void onMetaDataChanged(MetaInfo metadataInfo) {
        TraceLog.entryLog();
        mRadioMetadataView.onMetaDataChanged(metadataInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to notify radio station change.
     * @param stationInfo : Object of StationInfo class.
     */
    @Override
    public void onCurrentStationChanged(StationInfo stationInfo) {
        TraceLog.entryLog();
        mRadioMetadataView.onCurrentStationChanged(stationInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify tune scan continue for fast seek.
     * @param stationInfo : object of StationInfo class.
     */
    @Override
    public void onTuneScanContinue(StationInfo stationInfo) {
        TraceLog.entryLog();
        mRadioMetadataView.onTuneScanContinue(stationInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify tune complete.
     * @param stationInfo : object of StationInfo class.
     */
    @Override
    public void onTuneComplete(StationInfo stationInfo) {
        TraceLog.entryLog();
        mRadioMetadataView.onTuneComplete(stationInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is notified when seek is completed or cancelled.
     * @param stationInfo : object of StationInfo class.
     */
    @Override
    public void onTuneScanComplete(StationInfo stationInfo) {
        TraceLog.entryLog();
        mRadioMetadataView.onTuneScanComplete(stationInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when seek is completed or cancelled.
     * @param result : seek status success or cancelled.
     * @param stationInfo : object of StationInfo
     */
    @Override
    public void onSeekComplete(int result, StationInfo stationInfo) {
        mRadioMetadataView.onSeekComplete(result, stationInfo);
    }

    /**
     * @brief  Method to get the fast seek progress.
     * @return boolean : status of the fast seek.
     */
    @Override
    public boolean getFastSeekProgress() {
        return mRadioMetadataModel.getFastSeekProgress();
    }

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the seek.
     */
    @Override
    public boolean getSeekProgress() {
        return mRadioMetadataModel.getSeekProgress();
    }

    /**
     * @brief This method is notified failed station from service.
     * @param statinInfoObj : Object of StationInfo class.
     */
    @Override
    public void onFailedServiceFollowing(StationInfo statinInfoObj) {
        TraceLog.entryLog();
        mRadioMetadataView.onFailedServiceFollowing(statinInfoObj);
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when station logo changed.
     * @param stationInfo : Current station information
     */
    @Override
    public void onStationLogoChanged(StationInfo stationInfo) {
        TraceLog.entryLog();
        mRadioMetadataView.onStationLogoChanged(stationInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when album art changed.
     * @param metaInfo : Current metadata information
     */
    @Override
    public void onAlbumArtChanged(MetaInfo metaInfo) {
        TraceLog.entryLog();
        mRadioMetadataView.onAlbumArtChanged(metaInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified in response of requestAlbumArt api.
     * @param tunerResult : Tuner result value
     * @param metaInfo    : Current metadata information
     */
    @Override
    public void onRequestAlbumArt(int tunerResult, MetaInfo metaInfo) {
        TraceLog.entryLog();
        mRadioMetadataView.onRequestAlbumArt(tunerResult, metaInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get the announcement type.
     * @return List : Returns the list of announcement types.
     */
    @Override
    public List<AnnouncementSettingInfo> getAnnouncementType() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioMetadataModel.getAnnouncementType();
    }

    /**
     * @brief  Method used for getting the market area.
     * @return int: Returns the area of market.
     */
    @Override
    public int getMarketArea() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioMetadataModel.getMarketArea();
    }

    /**
     * @brief  Get the preset list from service.
     * @return List : preset info list.
     */
    @Override
    public List<PresetInfo> getPresetList() {
        return this.mRadioMetadataModel.getPresetList();
    }

    /**
     * @brief  Method to get the reception status.
     * @return int : Status of the reception.
     */
    @Override
    public int getReceptionStatus() {
        return mRadioMetadataModel.getReceptionStatus();
    }

    /**
     * @brief Method used to get linking data to fm/am
     * @return list : linking data.
     */
    public List<String> getRadioLinkingData() {
        return mRadioMetadataModel.getRadioLinkingData();
    }

    /**
     * @brief Method used to set linking data to fm/am.
     * @param radioLinkingData : Linking data
     */
    @Override
    public void setRadioLinkingData(List<String> radioLinkingData) {
        mRadioMetadataModel.setRadioLinkingData(radioLinkingData);
    }

    /**
     * @brief This method is used to update TA icon.
     * @param taStatus : Status of TA.
     */
    @Override
    public void onUpdateTaIcon(boolean taStatus) {
        TraceLog.entryLog();
        mRadioMetadataView.onUpdateTaIcon(taStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the tuned preset station name.
     * @return String : Returns station name of tuned preset.
     */
    @Override
    public String getTunedPresetStationName() {
        return mRadioMetadataModel.getTunedPresetStationName();
    }

    /**
     * @brief  Method to get the tuned preset station short name.
     * @return String : Returns station short name of tuned preset.
     */
    @Override
    public String getTunedPresetStationShortName() {
        return mRadioMetadataModel.getTunedPresetStationShortName();
    }

    /**
     * @brief  Method to get status of station tuned.
     * @return boolean : Station tuned status.
     */
    @Override
    public boolean getStationTunedStatus() {
        return mRadioMetadataModel.getStationTunedStatus();
    }

    /**
     * @brief  Method to set status of station tuned.
     * @param  stationTunedStatus : Station tuned status.
     */
    @Override
    public void setStationTunedStatus(boolean stationTunedStatus) {
        mRadioMetadataModel.setStationTunedStatus(stationTunedStatus);
    }

    /**
     * @brief  Method to request AlbumArt.
     * @param  albumArtId : AlbumArt id.
     */
    @Override
    public void requestAlbumArt(int albumArtId) {
        mRadioMetadataModel.requestAlbumArt(albumArtId);
    }

    /**
     * @brief  Method to get alternative stations for the current broadcasting station
     * @return MetaInfo: Returns the alternative metaInfo for the current broadcasting station.
     */
    @Override
    public MetaInfo getLinkMetadataInfo() {
        return mRadioMetadataModel.getLinkMetadataInfo();
    }

    /**
     * @brief This method is called to get the current station EPG info
     * @return List : EPG info
     */
    @Override
    public List<EpgInfo> getCurrentStationEpgList() {
        return mRadioMetadataModel.getCurrentStationEpgList();
    }

    /**
     * @brief This callback is notified when EPG change updated.
     * @param reason : Reason for EPG update
     * @param serviceId : Station id of notified EPG
     * @param epgs : Updated EPG list
     */
    @Override
    public void onCurrentEpgChanged(int reason, StationIdInfo serviceId, List<EpgInfo> epgs) {
        TraceLog.entryLog();
        mRadioMetadataView.onCurrentEpgChanged(reason, serviceId, epgs);
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is to notified when time format changed.
     * @param timeFormat : updated time format.
     */
    @Override
    public void onTimeFormatChanged(int timeFormat) {
        TraceLog.entryLog();
        mRadioMetadataView.onTimeFormatChanged(timeFormat);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the current time format.
     * @return int : current time format.
     */
    @Override
    public int getCurrentTimeFormat() {
        return mRadioMetadataModel.getCurrentTimeFormat();
    }

    /**
     * @brief  Alternative Frequency.HMI acquires Alternative Frequency setting.
     * @return int : Returns an integer value realted to AF setting(ON/OFF).
     */
    @Override
    public int getAfStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioMetadataModel.getAfStatus();
    }

    @Override
    public void notifyAfStatusChange(int afStatus) {
        TraceLog.entryLog();
        mRadioMetadataView.onUpdateAfStatusIcon(afStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the Slideshow setting value
     * @return int : Returns an integer value related to SlideShow setting(ON/OFF).
     */
    @Override
    public int getDisplayImageType() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioMetadataModel.getDisplayImageType();
    }

    /**
     * @param type : Display type of Slideshow
     * @brief This callback is notified when Slide Show settings get changed.
     */
    @Override
    public void onDisplayImageTypeChanged(int type) {
        TraceLog.entryLog();
        mRadioMetadataView.onDisplayImageTypeChanged(type);
        TraceLog.exitLog();
    }


}
