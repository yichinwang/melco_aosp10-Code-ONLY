/**
 * @file      SiriusxmServiceInterface.java
 * @brief     This is the stub implementation for ISiriusxmServiceInterface. Media HMI calls the
 *            SiriusxmService interface through this class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Archana
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.stub;

import android.net.Uri;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmDiagnosticInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmExternalInputKeyCallback;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmFirmwareUpdateInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceCallback;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LiveProgress;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Stub implementation class for ISiriusxmServiceInterface.aidl.
 *        Media HMI calls the Siriusxm Service API through this class.
 */
public class SiriusxmServiceInterface extends ISiriusxmServiceInterface.Stub {

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of SiriusxmServiceManager.
     */
    private final SiriusxmServiceManager mSiriusxmServiceManager;

    /**
     * Member variable for keeping the instance of ExternalInputKeyServiceManager
     */
    private final ExternalInputKeyServiceManager mExternalInputKeyServiceManager;

    /**
     *@brief This is the default constructor for SiriusxmServiceInterface.
     */
    public SiriusxmServiceInterface() {
        mSiriusxmServiceManager = SiriusxmServiceManager.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        mExternalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();
    }

    /**
     * @brief     This method is called to register the callback listener.
     * @param     siriusxmCallback : Instance of ISiriusxmServiceCallback.
     * @exception RemoteException  : Throws when binder remote-invocation fails.
     */
    @Override
    public void addTunerCallback(ISiriusxmServiceCallback siriusxmCallback) throws RemoteException {
        TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "siriusxmCallback: " + siriusxmCallback);
        mLogUtility.info(SiriusServiceLogIds.SERVICE_INTERFACE_ADD_TUNER_CB);
        mSiriusxmServiceManager.registerAsyncCallBack(siriusxmCallback);
    }

    /**
     * @brief     This method is called to unregister the callback listener.
     * @param     siriusxmCallback : Instance of ISiriusxmServiceCallback.
     * @exception RemoteException  : Throws when binder remote-invocation fails.
     */
    @Override
    public void removeTunerCallback(ISiriusxmServiceCallback siriusxmCallback) throws RemoteException {
        TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "siriusxmCallback: " + siriusxmCallback);
        mLogUtility.info(SiriusServiceLogIds.SERVICE_INTERFACE_REMOVE_TUNER_CB);
        mSiriusxmServiceManager.unregisterAsyncCallBack(siriusxmCallback);
    }

    /**
     * @brief  This method is called for tune the channel.
     * @param  number          : Which channel we want tune.
     * @return int             : Status of tune status.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int tuneChannel(long number) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSiriusxmServiceManager.tuneChannel(number, true);
    }

    /**
     * @brief  This method is called for getting the current channel details.
     * @return ChannelInfo     : Current channel info.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public ChannelInfo getCurrentChannelInfo() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSiriusxmServiceManager.getCurrentChannelInfo();
    }

    /**
     * @brief  This method called for getting category list.
     * @param  superCategoryName   : Super category name to be passed to get the sub category list.
     * @throws RemoteException     : Remote Exception
     */
    @Override
    public void getFilteredCategoryList(String superCategoryName) throws RemoteException {
        mSiriusxmServiceManager.getFilteredCategoryList(superCategoryName);
    }

    /**
     * @brief  This method called for getting channel list.
     * @param  superCategoryName  : Super category name to be passed to get the category list
     * @param  categoryName       : Category name to be passed to get the channel list
     * @throws RemoteException    : Remote Exception
     */
    @Override
    public void getFilteredChannelList(String superCategoryName,
                                                    String categoryName) throws RemoteException {
        mSiriusxmServiceManager.getFilteredChannelList(superCategoryName, categoryName);
    }

    /**
     * @brief  This method is called for getting the live sports channels list.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public void getLiveSportsChannelList() throws RemoteException {
        TraceLog.entryLog();
        mSiriusxmServiceManager.getLiveSportsChannelList();
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called getting the For you List.
     */
    @Override
    public void getForYouList() throws RemoteException {
        TraceLog.entryLog();
        mSiriusxmServiceManager.getForYouList();
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called for getting the current metadata details.
     * @return MetadataInfo    : Current metadata.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public MetadataInfo getCurrentMetaData() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSiriusxmServiceManager.getCurrentMetaData();
    }

    /**
     * @brief     This method is called for getting the super category list.
     * @exception RemoteException     : remote exception.
     */
    @Override
    public void getSuperCategoryList() throws RemoteException {
        mSiriusxmServiceManager.getSuperCategoryList();
        // Calling for keeping list of sports pxp category logos.
        mSiriusxmServiceManager.getCategoryLogoListForLeague();
    }

    /**
     * @brief  This method is called for getting the channels list.
     * @return List<ChannelInfo/> : returns list of channels.
     * @throws RemoteException    : Thrown when Binder remote-invocation fails.
     */
    @Override
    public List<ChannelInfo> getChannelList() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSiriusxmServiceManager.getChannelList();
    }

    /**
     * @brief  This method is called for requesting play state change.
     * @param  playState       : Play state PlayState.PLAY, PlayState.PAUSE.
     * @return status          : Int success or failure
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int requestPlayState(int playState) throws RemoteException {
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_REQUEST_PLAY_STATE, playState);
        return mSiriusxmServiceManager.requestPlayState(playState, true);
    }

    /**
     * @brief  This method is called for requesting time shift change.
     * @param  timeShift       : Time shift TimeShift.LIVE, TimeShift.FORWARD, TimeShift.BACKWARD.
     * @return status          : Int success or failure.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int requestTimeShift(int timeShift) throws RemoteException {
        return mSiriusxmServiceManager.requestTimeShift(timeShift);
    }

    /**
     * @brief  This method is used to get the channel logo at the given index.
     * @param  channelNumber   : The channel number.
     * @return Uri             : Uri path of the logo file.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public Uri getChannelLogo(long channelNumber) throws RemoteException {
        return mSiriusxmServiceManager.getChannelLogo(channelNumber);
    }

    /**
     * @brief  This method called for getting list of artist and song alert.
     * @return List<ArtistSongAlertInfo/> : List of artist and song info object.
     * @throws RemoteException            : Thrown when Binder remote-invocation fails.
     */
    @Override
    public List<ArtistSongAlertInfo> getArtistAndSongAlerts() throws RemoteException {
        return mSiriusxmServiceManager.getArtistAndSongAlerts();
    }

    /**
     * @brief  This method called for getting current artist and song alert details.
     * @return ArtistSongAlertInfo : Object cotaining the current artist and song alert detail.
     * @throws RemoteException     : Thrown when Binder remote-invocation fails.
     */
    @Override
    public ArtistSongAlertInfo getCurrentArtistAndSongAlertDetails() throws RemoteException {
        return mSiriusxmServiceManager.getCurrentArtistAndSongAlertDetails();
    }

    /**
     * @brief  This method called for adding the artist to alerts.
     * @param  addOrRemove     : Which operation to perform AddRemoveAlert.ADD, AddRemoveAlert.REMOVE.
     * @return Int             : Status of the api call.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int addArtistAlert(int addOrRemove) throws RemoteException {
        return mSiriusxmServiceManager.addArtistAlert(addOrRemove);
    }

    /**
     * @brief  This method called for adding song to alerts.
     * @param  addOrRemove     : Which operation to perform AddRemoveAlert.ADD, AddRemoveAlert.REMOVE.
     * @return Int             : Status of the api call.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int addSongAlert(int addOrRemove) throws RemoteException {
        return mSiriusxmServiceManager.addSongAlert(addOrRemove);
    }

    /**
     * @brief  This method will remove the alert at the specified index.
     * @param  index           : Integer value for identifying alert index.
     * @return int             : Status of the api call will be returned.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int removeArtistAndSongAlert(int index) throws RemoteException {
        return mSiriusxmServiceManager.removeArtistAndSongAlert(index);
    }

    /**
     * @brief  This method will disable or enable the alert at the specified index.
     * @param  disableOrEnable : Int constant for point the operation enable or disable.
     * @param  index           : Integer value for identifying alert index.
     * @return int             : Status of the api call will be returned.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int enableOrDisableArtistAndSongAlert(int disableOrEnable, int index) throws RemoteException {
        return mSiriusxmServiceManager.enableOrDisableArtistAndSongAlert(disableOrEnable, index);
    }

    /**
     * @brief  This method will disable or enable the all alert.
     * @param  disableOrEnable : Int constant for point the operation enable or disable.
     * @return int             : Status of the api call will be returned.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int enableArtistAndSongAlertAll(int disableOrEnable) throws RemoteException {
        return mSiriusxmServiceManager.enableArtistAndSongAlertAll(disableOrEnable);
    }

    /**
     * @brief  This method is used to get the channel logo uri at the specified index.
     * @param  type            : The type of image to be displayed(SiriusxmConstants.ImageType).
     * @param  channelNumber   : The channel number.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public Uri getImageUriString(int type, long channelNumber) throws RemoteException {
        return mSiriusxmServiceManager.getImageUriString(type, channelNumber);
    }

    /**
     * @brief  This method is called to get service state.
     * @return int             : The state of the service.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int getServiceState() throws RemoteException {
        return mSiriusxmServiceManager.getServiceState();
    }

    /**
     * @brief  This method is called to clear the temp image file saved for browse feature.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public void clearCachedBrowseImages() throws RemoteException {
        mSiriusxmServiceManager.clearCachedBrowseImages();
    }

    /**
     * @brief  This method can be used to get meta data depending on the channel number.
     * @param  channelNumber    : Channel number.
     * @param  needAsyncMetadataUpdate : To be set if client needs async updates.
     * @return MetaData         : The entered channel metadata.
     * @throws RemoteException  : Thrown when Binder remote-invocation fails.
     */
    @Override
    public MetaData getMetaDataByChannelNumber(int channelNumber, boolean needAsyncMetadataUpdate)
            throws RemoteException {
        return mSiriusxmServiceManager.getMetaDataByChannelNumber(channelNumber, needAsyncMetadataUpdate);
    }

    /**
     * @brief  This method can be used to get diag interface object.
     * @return ISiriusxmDiagInterface : The diag interface class object.
     * @throws RemoteException        : Thrown when Binder remote-invocation fails.
     */
    @Override
    public ISiriusxmDiagnosticInterface getSiriusxmDiagnosticInterface() throws RemoteException {
        return new ServiceDiagInterface();
    }

    /**
     * @brief  This method is called to get value of audio available boolean.
     * @return AudioAvailable  : Boolean status audio available or not.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public boolean getAudioAvailableStatus() throws RemoteException {
        return SiriusxmCommonInfo.getInstance().isAudioAvailable();
    }

    /**
     * @brief  This method is called to get current play state saved in common info.
     * @return PlayState       : The current play state integer.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int getCurrentPlayState() throws RemoteException {
        return SiriusxmCommonInfo.getInstance().getPlayState();
    }

    /**
     * @brief  This method will call the api get the related channel list.
     * @return int             : Api call status success or fail.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int getRelatedChannelList() throws RemoteException {
        return mSiriusxmServiceManager.getRelatedChannelList();
    }

    /**
     * @brief  This method will call the api get image state.
     * @return int             : Api call status success or fail.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int getImageTaskState(int type) throws RemoteException {
        return mSiriusxmServiceManager.getImageTaskState(type);
    }

    /**
     * @brief  This method will return the total artist and alert list count.
     * @return Integer : The total count of artist and song alert if apis failed it will
     *                   return -1.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int getCurrentArtistSongAlertCount() throws RemoteException {
        return mSiriusxmServiceManager.getCurrentArtistSongAlertCount();
    }

    /**
     * @brief  This method is called to store the current channel as preset.
     * @param  presetIndex : preset number to which the frequency is stored.
     * @param  presetType : Type of preset Channel,Away/Home team.
     * @return int : returns the storePreset call status.
     */
    @Override
    public int storePreset(int presetIndex, int presetType) throws RemoteException {
        return mSiriusxmServiceManager.storePreset(presetIndex, presetType);
    }

    /**
     * @brief     This method is called to delete the preset.
     * @param     presetIndex : deleted preset number.
     * @return    int : returns the deletePreset call status.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int deletePreset(int presetIndex) throws RemoteException {
        return mSiriusxmServiceManager.deletePreset(presetIndex);
    }

    /**
     * @brief     This method is called to get the preset list.
     * @return    List : returns the preset list.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public List<SiriusxmPresetInfo> getPresetList() throws RemoteException {
        return mSiriusxmServiceManager.getPresetList();
    }

    /**
     * @brief     This method is called for getting the preset list based on visible item count.
     * @param     visibleItemsCount : Preset list visible item count.
     * @return    List : returns preset list.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public List<SiriusxmPresetInfo> getPresetListVisibleItems(int visibleItemsCount) throws RemoteException {
        return mSiriusxmServiceManager.getPresetListVisibleItems(visibleItemsCount);
    }

    /**
     * @brief  Method for get Active Phone.
     * @return String : Device Address.
     */
    @Override
    public String getActivePhone() throws RemoteException {
        return mSiriusxmServiceManager.getActivePhone();
    }

    /**
     * @brief To start dialing a number.
     * @param number :  Number to be dialed.
     * @param deviceId :  Device address à deviceData.getDeviceId().
     */
    @Override
    public void dial(String number, String deviceId) throws RemoteException {
        mSiriusxmServiceManager.dial(number, deviceId);
    }

    /**
     * @brief This method returns the call is active or not.
     * @return boolean : call active or not (True/ false).
     */
    @Override
    public boolean isActiveCallAvailable() throws RemoteException {
        return mSiriusxmServiceManager.isActiveCallAvailable();
    }

    /**
     * @brief  This method is called for switching source in MediaService.
     * @param  source : Media Source.
     * @return int : ChangeSource call status.
     */
    @Override
    public int changeSource(int source) {
        return mSiriusxmServiceManager.changeSource(source);
    }

    /**
     * @brief  Method to set the audio pause/resume status.
     * @param  audioState : Audio state pause or resume.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void setAudioState(int audioState) {
        mSiriusxmServiceManager.setAudioState(audioState);
    }

    /**
     * @brief  This method used for setting playing preset index.
     * @param  index : index of playing preset item.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void setCurrentHighlightedIndex(int index) throws RemoteException {
        TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "index: " + index);
        mSiriusxmServiceManager.setMixedPresetIndex(index);
    }

    /**
     * @brief  This method is called to register the callback listener.
     * @param  keyCallback : instance of ISiriusxmExternalInputKeyCallback.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void addExternalInputKeyCallback(ISiriusxmExternalInputKeyCallback keyCallback) throws RemoteException {
        TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "keyCallback: " + keyCallback);
        mExternalInputKeyServiceManager.registerAsyncExternalInputKeyCallBack(keyCallback);

    }

    /**
     * @brief  This method is called to register the callback listener.
     * @param  keyCallback : instance of ISiriusxmExternalInputKeyCallback.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void removeExternalInputKeyCallback(ISiriusxmExternalInputKeyCallback keyCallback) throws RemoteException {
        TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "keyCallback: " + keyCallback);
        mExternalInputKeyServiceManager.unregisterAsyncExternalInputKeyCallBack(keyCallback);
    }

    /**
     * @brief  This method is called to get the subscription status.
     * @return Integer : The subscription status will be returned.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int getSubscriptionStatus() throws RemoteException {
        return mSiriusxmServiceManager.getSubscriptionStatus();
    }

    /**
     * @brief  This method is called to get currently free to air period state or not.
     * @return Boolean : Currently in free to air period state or not.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public boolean getFreeToAirPeriodState() throws RemoteException {
        return mSiriusxmServiceManager.getFreeToAirPeriodState();
    }

    /**
     * @brief  This method is called to get trial days remaining.
     * @return Integer : The trail days remaining.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int getTrialDaysRemaining() throws RemoteException {
        return mSiriusxmServiceManager.getTrialDaysRemaining();
    }

    /**
     * @brief  This method is called to get is free to air channel outside subscription package.
     * @return Boolean : Is there any free to air channel outside subscription package.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public boolean getIsSubscribedChannelFta() throws RemoteException {
        return mSiriusxmServiceManager.getIsSubscribedChannelFta();
    }

    /**
     * @brief  This method is called to is radio active or not.
     * @return Boolean : Is radio active or not.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public boolean getRadioActive() throws RemoteException {
        return mSiriusxmServiceManager.getRadioActive();
    }

    /**
     * @brief  This method is called to get block explicit is enabled or not.
     * @return Integer : The api status success or failure.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int getBlockExplicit() throws RemoteException {
        return mSiriusxmServiceManager.getBlockExplicit();
    }

    /**
     * @brief  This method is called to set block explicit is enabled or not.
     * @param  familySafeEnable : Boolean block explicit is to be enabled to disabled.
     * @return Integer : The api status success or failure.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int setBlockExplicit(boolean familySafeEnable) throws RemoteException {
        return mSiriusxmServiceManager.setBlockExplicit(familySafeEnable);
    }

    /**
     * @brief  This method is called to get the tune start flag.
     * @return Integer : The api status success or failure.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int getTuneStart() throws RemoteException {
        return mSiriusxmServiceManager.getTuneStart();
    }

    /**
     * @brief  This method is called to set the tune start flag.
     * @param  tuneStartEnable : Boolean tune start is to be enabled to disabled.
     * @return Integer : The api status success or failure.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int setTuneStart(boolean tuneStartEnable) throws RemoteException {
        return mSiriusxmServiceManager.setTuneStart(tuneStartEnable);
    }

    /**
     * @brief This method is called to get the radio id.
     * @return radioId : The result of the api.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    public String getRadioId() throws RemoteException {
        return mSiriusxmServiceManager.getRadioId();
    }

    /**
     * @brief This method is called to get support contact number.
     * @return Integer : The api status success or failure.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    public int getContactPhoneNumber() throws RemoteException {
        return mSiriusxmServiceManager.getContactPhoneNumber();
    }

    /**
     * @brief  This method is used to get all sports team alert details.
     * @return Integer : Status of the api call will be returned.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int getAllSportTeamAlerts() throws RemoteException {
        return mSiriusxmServiceManager.getAllSportTeamAlerts();
    }

    /**
     * @brief  This method is used to get all sports league list.
     * @return Integer : Status of the api call will be returned.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int getAllSportsLeague() throws RemoteException {
        return mSiriusxmServiceManager.getAllSportsLeague();
    }

    /**
     * @brief  This method is used to get sports team against league id.
     * @param  leagueId : Integer league id.
     * @return Integer  : Status of the api call will be returned.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int getSportTeamForLeague(int leagueId) throws RemoteException {
        return mSiriusxmServiceManager.getSportTeamForLeague(leagueId);
    }

    /**
     * @brief  This method will fetch and notify now playing sports alert team.
     * @return int : Status of the api call will be returned.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int getCurrentSportsAlertDetails() throws RemoteException {
        return mSiriusxmServiceManager.getCurrentSportsAlertDetails();
    }

    /**
     * @brief  This method is called to add sport team to alerts.
     * @param  teamId           : Team id of the sports team.
     * @param  leagueId         : League id of the sports team.
     * @param  position         : Selected position.
     * @throws RemoteException  : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int addSportsTeamAlert(int teamId, int leagueId, int position) throws RemoteException {
        return mSiriusxmServiceManager.addSportsTeamAlert(teamId, leagueId, position);
    }

    /**
     * @brief  This method is called to remove sport team from alerts.
     * @param  teamId           : Team id of the sports team.
     * @param  leagueId         : League id of the sports team.
     * @param  position         : Selected position.
     * @return Integer          : Status of the api call will be returned.
     * @throws RemoteException  : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int removeSportsTeamAlert(int teamId, int leagueId, int position) throws RemoteException {
        return mSiriusxmServiceManager.removeSportsTeamAlert(teamId, leagueId, position);
    }

    /**
     * @brief  This method is used to toggle notification alerts.
     * @param  teamId   : Integer team id.
     * @param  leagueId : Integer league id.
     * @return Integer  : Status of the api call will be returned.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int toggleSportsTeamAlert(int teamId, int leagueId) throws RemoteException {
        return mSiriusxmServiceManager.toggleSportsTeamAlert(teamId, leagueId);
    }

    /**
     * @brief  This method is used to handle the dynamic user button action in the notification.
     * @param  notificationAction : The notification action performed.
     * @param  queueId : Variable to store the queue id.
     * @return Integer : Status of the api call will be returned.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int setUserMessageEventFeedback(int notificationAction, int queueId) throws RemoteException {
        return mSiriusxmServiceManager.userMessageEventFeedback(notificationAction, queueId);
    }


    /**
     * @brief  This method is used to handle the dynamic user button action of notification in notification center.
     * @param  notificationAction : The notification action performed.
     * @param  guId : Variable to store the guid.
     * @return Integer : Status of the api call will be returned.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int setUserMessageEventFeedbackWithGuId(int notificationAction, String guId) throws RemoteException {
        return mSiriusxmServiceManager.userMessageEventFeedback(notificationAction, guId);
    }

    /**
     * @brief  This method is used to remove inbox messages.
     * @param  guId : Variable to store the guid.
     * @return Integer : Status of the api call will be returned.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int removeInboxMessage(String guId) throws RemoteException {
        return mSiriusxmServiceManager.removeInboxMessage(guId);
    }

    /**
     * @brief  This method will disable or enable the all sports team alert.
     * @param  disableOrEnable : Int constant for point the operation enable or disable.
     * @return int             : Status of the api call will be returned.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int enableAllSportsTeamAlert(int disableOrEnable) throws RemoteException {
        return mSiriusxmServiceManager.enableAllSportsTeamAlert(disableOrEnable);
    }

    /**
     * @brief  This method will disable or enable all notification.
     * @param  disableOrEnable : Int constant for operation enable or disable.
     * @return int             : Status of the api call will be returned.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int setAllNotifications(int disableOrEnable) throws RemoteException {
        return mSiriusxmServiceManager.setAllNotifications(disableOrEnable);
    }

    /**
     * @brief  This method is called to get status disabled or enabled all notification.
     * @return int             : Status of the api call will be returned.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int getAllNotificationStatus() throws RemoteException {
        return mSiriusxmServiceManager.getAllNotificationStatus();
    }

    /**
     * @brief  This method is used to get and notify artist and song alert enabled status.
     * @return int             : Status of the api call will be returned.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int getAllArtistAndSongAlertStatus() throws RemoteException {
        return mSiriusxmServiceManager.getAllArtistAndSongAlertStatus();
    }

    /**
     * @brief  This method is used to get and notify sports team alert enabled status.
     * @return int             : Status of the api call will be returned.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int getAllSportsTeamAlertStatus() throws RemoteException {
        return mSiriusxmServiceManager.getAllSportsTeamAlertStatus();
    }

    /**
     * @brief  This method is called to get signal availability which will be
     *         update on the basis signal state change event.
     * @return Boolean : Signal available or not.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public boolean getCurrentSignalAvailability() throws RemoteException {
        return mSiriusxmServiceManager.getCurrentSignalAvailability();
    }

    /**
     * @brief  This method is called to get channel availability.
     * @param  channelNumber : Channel number for checking availability.
     * @return Boolean : Channel available or not.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public boolean getChannelAvailability(long channelNumber) throws RemoteException {
        return mSiriusxmServiceManager.getChannelAvailability(channelNumber);
    }

    /**
     * @brief  This method is used to get siriusxm preset info.
     * @return int             : Status of the api call will be returned.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int getSiriusxmPreset() throws RemoteException {
        return mSiriusxmServiceManager.getSiriusxmPreset();
    }

    /**
     * @brief  This method is used for tune preset.
     * @param  presetIndex      : The preset index.
     * @return int              : Status of the api call will be returned.
     * @throws RemoteException  : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int tunePreset(int presetIndex) throws RemoteException {
        return mSiriusxmServiceManager.tunePreset(presetIndex, true);
    }

    /**
     * @brief  This method is to cancel the tune timer.
     * @throws RemoteException  : Thrown when Binder remote-invocation fails.
     */
    @Override
    public void cancelTimerTracker() throws RemoteException {
        mSiriusxmServiceManager.cancelTimerTracker();
    }

    /**
     * @brief  This method is used to set the current user notification visible.
     * @param queueId : Variable to store the queue id.
     * @return Integer : Status of the api call will be returned.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int setCurrentMessageEventVisible(int queueId) throws RemoteException {
        return mSiriusxmServiceManager.setCurrentMessageEventVisible(queueId);
    }

    /**
     * @brief  This method is called to add sport team to alerts.
     * @param  teamId   : Team id of the sports team.
     * @param  leagueId : League id of the sports team.
     * @param  state    : Notification disable or enable state.
     * @return Integer  : Status of the api call will be returned.
     */
    @Override
    public int addSportsTeamAlertState(int teamId, int leagueId, boolean state) {
        return mSiriusxmServiceManager.addSportsTeamAlertState(teamId, leagueId, state);
    }

    /**
     * @brief  This method is called to tune channel with direction of knob.
     * @param  direction : HardKeyDirection next or previous.
     * @return int       : Api call status success or fail.
     */
    @Override
    public int tuneChannelWithDirection(int direction) throws RemoteException {
        return mSiriusxmServiceManager.tuneChannelWithDirection(direction);
    }

    /**
     * @brief  This method is called to tune channel with direction of knob.
     * @param  direction : HardKeyDirection next or previous.
     * @param  step      : Step size.
     * @return int       : Api call status success or fail.
     */
    @Override
    public int tuneChannelWithStep(int direction, int step) throws RemoteException {
        return mSiriusxmServiceManager.tuneChannelWithStep(direction, step);
    }

    /**
     * @brief  This method is called to get support web address.
     * @return int : The api status success or failure.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int getSupportWebAddress() throws RemoteException {
        return mSiriusxmServiceManager.getSupportWebAddress();
    }

    /**
     * @brief  Method is called for playing confirmation tone.
     * @param  toneType : Type of tone to be played.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void playConfirmationTone(int toneType) throws RemoteException {
        mSiriusxmServiceManager.playConfirmationTone(toneType);
    }

    /**
     * @brief  Method is called for playing sound effect.
     * @param  toneType : Type of tone to be played.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void playSoundEffect(int toneType) throws RemoteException {
        mSiriusxmServiceManager.playSoundEffect(toneType);
    }

    /**
     * @brief  Method is called for playing Alert tone.
     * @param  toneType : Type of tone to be played.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void playAlert(int toneType) throws RemoteException {
        mSiriusxmServiceManager.playAlert(toneType);
    }

    /**
     * @brief  This method is called to get the current live progress.
     * @return LiveProgress : The saved current live progress
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public LiveProgress getCurrentLiveProgress() throws RemoteException {
        return mSiriusxmServiceManager.getCurrentLiveProgress();
    }

    /**
     * @brief  This method is called swtich broadcast between home and away team.
     * @param  broadCastTeam : Which team broadcast to be tuned.
     * @return int           : The status of the api call.
     */
    @Override
    public int tuneToTeamBroadcast(int broadCastTeam) throws RemoteException {
        return mSiriusxmServiceManager.tuneToTeamBroadcast(broadCastTeam);
    }

    /**
     * @brief  This method is used to get channel name and number for now playing
     *         loading screen.
     * @return ChannelData : Pojo class which contains name and number of channel.
     */
    @Override
    public ChannelData getLoadingStateInfo() throws RemoteException {
        return SiriusxmCommonInfo.getInstance().getLoadingStateInfo();
    }

    /**
     * @brief  This method is called for getting all channels list.
     * @return List : List of channel.
     */
    @Override
    public List<ChannelInfo> getAllChannelList() throws RemoteException {
        return mSiriusxmServiceManager.getAllChannelList();
    }

    /**
     * @brief This method is used to stop direct tune live update of meta data.
     *        The meta data update will get started after calling api "getMetaDataByChannelNumber".
     */
    @Override
    public void stopDirectTuneLiveUpdate() throws RemoteException {
        mSiriusxmServiceManager.stopDirectTuneLiveUpdate();
    }

    /**
     * @brief This method is called to get currently tuned channel index in Linear Tuner.
     * @return int : Return Channel index value.
     */
    @Override
    public int getCurrentUpdatedChannelIndex() throws RemoteException {
        return mSiriusxmServiceManager.getCurrentUpdatedChannelIndex();
    }

    /**
     * @brief This method is used to get the updated siriusxm preset list.
     */
    @Override
    public void getSiriusPresetList() throws RemoteException {
        mSiriusxmServiceManager.getSiriusPresetList();
    }

    /**
     * @brief  This method is used to get the fallback status.
     * @return Array of integers : Array for storing fallback status.
     */
    @Override
    public int[] getFallBackStatus() {
        return mSiriusxmServiceManager.getFallBackStatus();
    }

    /**
     * @brief This method is called to tune channel with direction of knob.
     * @param direction  : Direction next or previous.
     * @return int       : Api call status success or fail.
     */
    @Override
    public int tuneToNextOrPreviousChannel(int direction) throws RemoteException {
        return mSiriusxmServiceManager.tuneChannelWithDirection(direction);
    }

    /**
     * @brief This method is used to set the replay toggle state.
     * @param state : State of the replay button.ie ON/OFF.
     */
    @Override
    public void setReplayToggleState(boolean state) throws RemoteException {
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Replay state to set : " + state);
        mSiriusxmServiceManager.setReplayToggleState(state);
    }

    /**
     * @brief This method is used to get the replay toggle state.
     * @return boolean : State of the replay button.ie ON/OFF.
     */
    @Override
    public boolean getReplayToggleState() throws RemoteException {
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Replay state received : "
                + mSiriusxmServiceManager.getReplayToggleState());
        return mSiriusxmServiceManager.getReplayToggleState();
    }

    /**
     * @brief  This method is used to get live sports contextual banner list.
     * @return List : Sports contextual banner list.
     */
    @Override
    public List<ChannelInfo> getSportsBannerList() throws RemoteException {
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getSportsBannerList : called");
        return SiriusxmCommonInfo.getInstance().getSportsBannerList();
    }

    /**
     * @brief  This method is used to get the sound state.
     * @return boolean : SoundState is true or false.
     */
    @Override
    public boolean getSoundState() throws RemoteException {
        boolean soundStateAvailability = SiriusxmCommonInfo.getInstance().getSoundState();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "SoundState is : " + soundStateAvailability);
        return soundStateAvailability;
    }

    /**
     * @brief This method is called to get siriusxm Firmware update interface
     * @return Instance of ISiriusxmFirmwareUpdateInterface.
     * @throws RemoteException : When remote is not alive.
     */
    @Override
    public ISiriusxmFirmwareUpdateInterface getSiriusxmFirmwareInterface() throws RemoteException {
        return new FirmwareUpdateInterface();
    }

    /**
     * @brief  This method is used to get start up status.
     * @return boolean : Start up status.
     */
    @Override
    public boolean getStartUpStatus() throws RemoteException {
        return SiriusxmCommonInfo.getInstance().getStartUpStatus();
    }

    /**
     * @brief  This method is called for getting the current channel details.
     *         This is to get channel info from all channel list.
     *         (To avoid chIndex mismatch from mature/non mature channel list) .
     * @return ChannelInfo     : Current channel info.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public ChannelInfo getChannelInfoForDirectTune() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSiriusxmServiceManager.getChannelInfoForDirectTune();
    }

    /**
     * @brief This method is called for setting the channel tuned status.
     * @param isChannelTuned : The channel tuned status.
     */
    @Override
    public void setChannelTunedStatus(boolean isChannelTuned) {
        SiriusxmCommonInfo.getInstance().setChannelTunedStatus(isChannelTuned);
    }

    /**
     * @brief This method is called for getting the channel tuned status.
     * @return boolean : The channel tuned status.
     */
    @Override
    public boolean getChannelTunedStatus() {
        return SiriusxmCommonInfo.getInstance().getChannelTunedStatus();
    }

    /**
     * @brief This method is called for setting the Ignition lock status.
     * @param lockStatus : Ignition lock status.
     */
    @Override
    public boolean setIGNstatus(boolean lockStatus) {
        return SiriusxmCommonInfo.getInstance().setIgnitionLockStatus(lockStatus);
    }

    /**
     * @brief This method is called for getting the Ignition lock status.
     * @return boolean : Ignition lock status.
     */
    @Override
    public boolean getIGNstatus() {
        return SiriusxmCommonInfo.getInstance().getIgnitionLockStatus();
    }

    /**
     * @brief  This method is called to tune to next channel with step.
     * @param direction : This value determines whether to tune to prev/next
     * @param step : This value determines the steps
     */
    public void tuneLeftRight(int direction, int step) {
        mSiriusxmServiceManager.tuneChannelWithStepBackground(direction, step);
    }

    /**
     * @brief  This method is called to fetch the onAppStop status.
     */
    public boolean getAppStopStatus() {
        return SiriusxmCommonInfo.getInstance().isOnAppStop();
    }

    /**
     * @brief  This method is used to set the seek status.
     * @param isSeeking : Seeking status.
     */
    public void setSeekEnabled(boolean isSeeking) {
        SiriusxmCommonInfo.getInstance().setSeekEnabled(isSeeking);
    }

    /**
     * @brief  This method is called to check whether seek enabled or not
     */
    public boolean isSeekEnabled() {
        return SiriusxmCommonInfo.getInstance().isSeekEnabled();
    }

}