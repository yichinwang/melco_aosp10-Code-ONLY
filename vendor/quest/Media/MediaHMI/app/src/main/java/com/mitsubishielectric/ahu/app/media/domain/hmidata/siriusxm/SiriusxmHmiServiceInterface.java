/**
 * @file       SiriusxmHmiServiceInterface.java
 * @brief      This file contains the siriusxm service interface method implementation.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Archana
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm;

import android.net.Uri;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventHandler;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LiveProgress;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmChannelContent;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation for SiriusxmHmiServiceInterface class.
 *        This class is used as the interface between Siriusxm service and Siriusxm HMI.
 */
public class SiriusxmHmiServiceInterface {

    /**
     * Static final string variable to store Siriusxm tag.
     */
    private static final String TAG = SiriusXmConstants.XM_TAG;

    /**
     * Variable to store confirmationTone Exception.
     */
    private static final String CONFIRMATION_TONE_EXCEPTION = "confirmationTone Exception: ";

    /**
     * Variable to store getPresetList Exception.
     */
    private static final String GET_PRESET_LIST_EXCEPTION = "getPresetList Exception: ";

    /**
     * Variable to store setAllNotification Error.
     */
    private static final String SET_ALL_NOTIFICATION_ERROR = "Error setAllNotifications : ";

    /**
     * Static final string variable to store Siriusxm error message.
     */
    private static final String SXM_SERVICE_INTERFACE_ERROR = "SiriusxmServiceInterface is null";

    /**
     * Variable to store object of ISiriusxmServiceInterface.
     */
    private ISiriusxmServiceInterface mSiriusxmServiceInterface;

    /**
     * Variable to store object of SiriusxmHmiData.
     */
    private SiriusxmHmiData mSiriusxmHmiData;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * This flag is used to identify delay between TuneRequestEvent and NowPlayUpdateEvent.
     * With this value, we call getCurrentUpdatedChannelIndex() API in TuneControlFragment.
     */
    private boolean mIsNowPlayUpdateReceived = false;

    /**
     * @brief SiriusxmHmiServiceInterface constructor.
     * @param siriusxmHmiData : Object of SiriusxmHmiData.
     */
    public SiriusxmHmiServiceInterface(SiriusxmHmiData siriusxmHmiData) {
        mSiriusxmHmiData = siriusxmHmiData;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method to initialize SiriusxmHmiServiceInterface Object.
     * @param siriusxmServiceInterface : Object of ISiriusxmServiceInterface.
     */
    public void initialize(ISiriusxmServiceInterface siriusxmServiceInterface) {
        mSiriusxmServiceInterface = siriusxmServiceInterface;
    }

    /**
     * @brief     Method to store preset on preset button long press.
     * @param     presetIndex : Preset number to which the frequency is stored.
     * @param     channelContent : SiriusChannelContent object.
     * @return    int : Store preset call status.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public int storePreset(int presetIndex, SiriusxmChannelContent channelContent) {
        TraceLog.entryLog();
        int storeStatus = 0;
        try {
            if (mSiriusxmServiceInterface != null) {
                int presetContentType = channelContent.getContentType();
                if (presetContentType == SiriusxmConstants.ChannelType.LIVE) {
                    storeStatus = mSiriusxmServiceInterface.storePreset(presetIndex,
                            SiriusxmConstants.VehicleFavType.CHANNEL);
                } else if (presetContentType == SiriusxmConstants.ChannelType.SPORTS) {
                    int selectedType = channelContent.getSelectedCategory();
                    storeStatus = mSiriusxmServiceInterface.storePreset(presetIndex, selectedType);
                } else {
                    TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "PresentContentType other than Live and Sports");
                }
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "storePreset()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("storePreset Exception : ", e);
        }
        TraceLog.exitLog();
        return storeStatus;
    }

    /**
     * @brief     Method to get preset list info.
     * @return    List<PresetInfo/> : Return List of type PresetInfo.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public List<SiriusxmPresetInfo> getPresetList() {
        TraceLog.entryLog();
        List<SiriusxmPresetInfo> siriusxmPresetInfo = null;

        try {
            if (mSiriusxmServiceInterface != null) {
                siriusxmPresetInfo = mSiriusxmServiceInterface.getPresetList();

            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getPresetList()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(GET_PRESET_LIST_EXCEPTION, e);
        }

        TraceLog.exitLog();
        return siriusxmPresetInfo;
    }

    /**
     * @brief  Method to get preset list based on visible item count.
     * @param  visibleItemCount : Preset items visible count.
     * @return List <PresetInfo/> : return List of type PresetInfo.
     * @throws RemoteException : remote exception.
     */
    public List<SiriusxmPresetInfo> getPresetListVisibleItems(int visibleItemCount) {
        TraceLog.entryLog();
        List<SiriusxmPresetInfo> siriusxmPresetInfo = new ArrayList<>();
        try {
            if (mSiriusxmServiceInterface != null) {
                siriusxmPresetInfo = mSiriusxmServiceInterface
                        .getPresetListVisibleItems(visibleItemCount);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getPresetListVisibleItems()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(GET_PRESET_LIST_EXCEPTION, e);
        }
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "presetInfoList size : "
                + siriusxmPresetInfo.size());
        TraceLog.exitLog();
        return siriusxmPresetInfo;
    }

    /**
     * @brief  Method to siriusxm seek station to NEXT/PREV.
     * @param  direction : Seek direction.
     * @param  mode : Seek mode, whether the seeking performed through the station frequencies or
     *         program type.
     * @throws RemoteException : Remote exception.
     */
    public void seek(int direction, int mode) {
        TraceLog.entryLog();
        try {
            if (mSiriusxmServiceInterface != null) {
                mSiriusxmServiceInterface.requestTimeShift(direction);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "seek()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("seek : ", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get siriusxm channel information.
     * @return ChannelInfo : Object of ChannelInfo class.
     */
    public ChannelInfo getCurrentChannelInfo() {
        TraceLog.log(Log.INFO, TAG, "getCurrentChannelInfo is called");
        ChannelInfo channelInfo = null;
        try {
            if (mSiriusxmServiceInterface != null) {
                channelInfo = mSiriusxmServiceInterface.getCurrentChannelInfo();
                TraceLog.log(Log.INFO, TAG, "channelInfo ->" + channelInfo);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getCurrentChannelInfo()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getCurrentChannelInfo : ", e);
        }
        return channelInfo;
    }

    /**
     * @brief  Method to get siriusxm now playing channel metadata information.
     * @return MetadataInfo : Object of MetadataInfo class.
     */
    public MetadataInfo getCurrentMetaData() {
        TraceLog.log(Log.INFO, TAG, "getCurrentMetaData is called");
        MetadataInfo metadataInfo = null;
        try {
            if (mSiriusxmServiceInterface != null) {
                metadataInfo = mSiriusxmServiceInterface.getCurrentMetaData();
                TraceLog.log(Log.INFO, TAG, "metadataInfo ->" + metadataInfo);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getCurrentMetaData()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getCurrentMetaData : ", e);
        }
        return metadataInfo;
    }

    /**
     * @brief  Method to get siriusxm channel metadata information.
     * @param channelNumber : Channel number.
     * @param needAsyncMetadataUpdate : Boolean value for dynamic update of channel.
     * @return MetaData : Object of MetaData class.
     */
    public MetaData getMetaDataByChannelNumber(long channelNumber, boolean needAsyncMetadataUpdate) {
        TraceLog.log(Log.INFO, TAG, "getMetaData is called");
        MetaData metadataInfo = null;
        try {
            if (mSiriusxmServiceInterface != null) {
                metadataInfo = mSiriusxmServiceInterface
                        .getMetaDataByChannelNumber((int) channelNumber, needAsyncMetadataUpdate);
                TraceLog.log(Log.INFO, TAG, "metadataInfo ->" + metadataInfo);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getMetaDataByChannelNumber()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getMetaData : ", e);
        }
        return metadataInfo;
    }

    /**
     * @brief  This method is used to get the image uri for specified channel.
     * @param  type : The type of image to be displayed (SiriusxmConstants.ImageType).
     * @param  channelNumber : The channel number.
     * @return Uri: Image Uri of the specified channel.
     * @throws RemoteException : Remote exception.
     */
    public Uri getImageUriString(int type, long channelNumber) {
        TraceLog.entryLog();
        Uri imageUri = null;
        try {
            if (mSiriusxmServiceInterface != null) {
                imageUri = mSiriusxmServiceInterface.getImageUriString(type, channelNumber);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getImageUriString()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getImageUriString : ", e);
        }
        TraceLog.exitLog();
        return imageUri;
    }

    /**
     * @brief  This method is used to get the image uri for specified category.
     * @param  type : The type of image to be displayed (SiriusxmConstants.ImageType).
     * @param  superCategoryName : The channel number.
     * @return Uri: Image Uri of the specified category.
     * @throws RemoteException : Remote exception.
     */
    public Uri getImageUriCategoryString(int type, String superCategoryName) {
        TraceLog.entryLog();
        Uri imageUri = null;
        /**  try {
         if (mSiriusxmServiceInterface != null) {
         imageUri = mSiriusxmServiceInterface.getCategoryImageUri(type, superCategoryName);
         } else {
         TraceLog.log(Log.ERROR, TAG, SXM_SERVICE_INTERFACE_ERROR);
         }
         } catch (RemoteException e) {
         TraceLog.exceptionLog("getImageUriString : ", e);
         }*/
        TraceLog.exitLog();
        return imageUri;
    }

    /**
     * @brief Method to get super category list.
     * @return List<CategoryInfo/>  : Object of SuperCategoryInfo class.
     */
    public List<CategoryInfo> getSuperCategoryList() {
        List<CategoryInfo> superCategoryInfo = new ArrayList<>();
        if (mSiriusxmServiceInterface != null) {
            superCategoryInfo = mSiriusxmHmiData.getSuperCategoryInfoList();
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getSuperCategoryList()");
        }
        return superCategoryInfo;
    }

    /**
     * @brief Method to return the service state.
     * @return int : Service state.
     */
    public int getServiceState() {
        TraceLog.entryLog();
        int serviceState = 0;
        if (mSiriusxmServiceInterface != null) {
            try {
                serviceState = mSiriusxmServiceInterface.getServiceState();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getServiceState : ", e);
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getServiceState()");
        }
        TraceLog.exitLog();
        return serviceState;
    }

    /**
     * @brief Method to get channel list.
     * @param superCategoryName : Super Category name to be passed to service
     */
    public void getFilteredCategoryList(String superCategoryName) {
        TraceLog.entryLog();
        if (mSiriusxmServiceInterface != null) {
            try {
                mSiriusxmServiceInterface.getFilteredCategoryList(superCategoryName);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getCategoryList : ", e);
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getFilteredCategoryList()");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get channel list.
     * @param superCategoryName : Super Category name to be passed to service
     * @param categoryName : Category name to be passed to service
     */
    public void getFilteredChannelList(String superCategoryName, String categoryName) {
        try {
            if (mSiriusxmServiceInterface != null) {
                mSiriusxmServiceInterface.getFilteredChannelList(superCategoryName, categoryName);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getFilteredChannelList()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getChannelList : ", e);
        }
    }

    /**
     * @brief  Method to tune channel.
     * @param  channelNumber : Channel number.
     * @return status : Tune channel status.
     */
    public int tuneChannel(long channelNumber) {
        TraceLog.entryLog();
        int status = 0;
        try {
            if (mSiriusxmServiceInterface != null) {
                TraceLog.log(Log.INFO, TAG, "sirius-hmi-inter tuneChannel");
                sendTuneRequest();
                status = mSiriusxmServiceInterface.tuneChannel(channelNumber);
                mSiriusxmHmiData.setPlaybackPressed(false);
                ServiceInterfaceManager.getInstance().getRadioHmiData().setPresetButtonPressStatus(false);
                ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface()
                        .setPresetButtonPressStatus(false);
                ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface()
                        .setHardKeyPressStatus(false);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "tuneChannel()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("tuneChannel : ", e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This method is used to acknowledge tune channel is called.
     */
    private void sendTuneRequest() {
        setChannelTunedStatus(true);
        ServiceEventHandler serviceEventHandler = ServiceInterfaceManager.getInstance().getServiceHandler();
        Message msg = serviceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_CALLED);
        serviceEventHandler.sendMessage(msg);
    }

    /**
     * @brief  Method to check whether siriusxm service is bound to Hmi.
     * @return boolean : Service bound status.
     */
    public boolean isSiriusServiceBound() {
        return mSiriusxmServiceInterface != null;
    }

    /**
     * @brief Method to initialise Siriusxm Sports live category list.
     */
    public void initializeLiveSportsInfoList() {
        TraceLog.entryLog();
        if (mSiriusxmServiceInterface != null) {
            try {
                mSiriusxmServiceInterface.getLiveSportsChannelList();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("initialize LiveSportsInfo List Fail: ", e);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "initializeLiveSportsInfoList()");
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "initializeLiveSportsInfoList()");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief     This method is called to play confirmation tone.
     * @param     toneType : Type of tone to be played.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public void playConfirmationTone(int toneType) {
        TraceLog.entryLog();
        try {
            if (mSiriusxmServiceInterface != null) {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "PlayConfirmation");
                mSiriusxmServiceInterface.playConfirmationTone(toneType);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "playConfirmationTone()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(CONFIRMATION_TONE_EXCEPTION, e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief     This method is called to play alert tone.
     * @param     toneType : Type of tone to be played.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public void playAlert(int toneType) {
        TraceLog.entryLog();
        try {
            if (mSiriusxmServiceInterface != null) {
                mSiriusxmServiceInterface.playAlert(toneType);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "playAlert()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(CONFIRMATION_TONE_EXCEPTION, e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief     This method is called to play sound effects.
     * @param     toneType : Type of tone to be played.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public void playSoundEffect(int toneType) {
        TraceLog.entryLog();
        try {
            if (mSiriusxmServiceInterface != null) {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "PlaySoundEffect");
                mSiriusxmServiceInterface.playSoundEffect(toneType);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "playSoundEffect()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(CONFIRMATION_TONE_EXCEPTION, e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Ignition status
     * @param lockStatus : Ignition lock status
     * @return status : Ignition status
     */
    public boolean setIgnstatus(boolean lockStatus) {
        boolean status = false;
        try {
            if (mSiriusxmServiceInterface != null) {
                status = mSiriusxmServiceInterface.setIGNstatus(lockStatus);
            }
        } catch (RemoteException e) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "set Ignition status");
        }
        return status;
    }

    /**
     * @brief Method to get Ignition status
     */
    public boolean getIgnstatus() {
        boolean status = false;
        try {
            if (mSiriusxmServiceInterface != null) {
                status = mSiriusxmServiceInterface.getIGNstatus();
            }
        } catch (RemoteException e) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "get Ignition status");
        }
        return status;
    }

    /**
     * @brief     Method to initialize Siriusxm channel list.
     * @exception RemoteException : Remote exception from the siriusxm service.
     */
    public void intializeChannelInfoList() {
        TraceLog.entryLog();
        try {
            if (mSiriusxmServiceInterface != null && mSiriusxmHmiData != null) {
                List<ChannelInfo> allChannelList = mSiriusxmServiceInterface.getAllChannelList();
                List<ChannelInfo> channelList = mSiriusxmServiceInterface.getChannelList();
                mSiriusxmHmiData.setChannelList(allChannelList);
                mSiriusxmHmiData.setFilteredChannelList(channelList);
                if (allChannelList != null && !allChannelList.isEmpty() && channelList != null
                        && !channelList.isEmpty()) {
                    TraceLog.log(Log.INFO, TAG, "allChannelList" + allChannelList.size()
                            + "channelList" + channelList.size());
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "intializeChannelInfoList : ChannelList null");
                }
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR,
                        "intializeChannelInfoList()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("initializeChannelInfoList : ", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get siriusxm current channel artist and song alert information.
     * @return ArtistSongAlertInfo : Object of ArtistSongAlertInfo class.
     */
    public ArtistSongAlertInfo getCurrentArtistAndSongAlertDetails() {
        TraceLog.entryLog();
        ArtistSongAlertInfo artistSongAlertInfo = null;
        try {
            if (mSiriusxmServiceInterface != null) {
                artistSongAlertInfo = mSiriusxmServiceInterface.getCurrentArtistAndSongAlertDetails();
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR,
                        "getCurrentArtistAndSongAlertDetails()");
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("getCurrentArtistAndSongAlertDetails : ", exception);
        }
        TraceLog.exitLog();
        return artistSongAlertInfo;
    }

    /**
     * @brief  Method to add/remove siriusxm song alert.
     * @param  addOrRemove : Which operation to perform AddRemoveAlert.ADD, AddRemoveAlert.REMOVE.
     * @return int : Status of the api call.
     */
    public int addSongAlert(int addOrRemove) {
        TraceLog.entryLog();
        int status = 0;
        try {
            if (mSiriusxmServiceInterface != null) {
                status = mSiriusxmServiceInterface.addSongAlert(addOrRemove);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "addSongAlert()");
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("addSongAlert : ", exception);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method to add/remove siriusxm artist alert.
     * @param  addOrRemove : Which operation to perform AddRemoveAlert.ADD, AddRemoveAlert.REMOVE.
     * @return int : Status of the api call.
     */
    public int addArtistAlert(int addOrRemove) {
        TraceLog.entryLog();
        int status = 0;
        try {
            if (mSiriusxmServiceInterface != null) {
                status = mSiriusxmServiceInterface.addArtistAlert(addOrRemove);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "addArtistAlert()");
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("addArtistAlert : ", exception);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to initialise Siriusxm category list.
     * @param superCategoryInfoList : Object of category info list.
     */
    public void initializeCategory(List<CategoryInfo> superCategoryInfoList) {
        if (mSiriusxmServiceInterface != null && mSiriusxmHmiData != null) {
            try {
                for (CategoryInfo categoryInfo : superCategoryInfoList) {
                    int index = superCategoryInfoList.indexOf(categoryInfo);
                    mSiriusxmServiceInterface.getFilteredCategoryList(superCategoryInfoList.get(index).getName());
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("initializeCategory : ", e);
            }
        }
    }

    /**
     * @brief   Method to initialise Siriusxm Super category list.
     */
    public void initializeSuperCategoryInfoList() {
        TraceLog.entryLog();
        if (mSiriusxmServiceInterface != null && mSiriusxmHmiData != null) {
            try {
                mLogUtility.info(SiriusxmHmiLogIds
                        .SXM_BROWSE_CATEGORY_PRESENTER_GET_FILTERED_CATEGORY_LIST_CATEGORY_NAME,
                        "Fetch Super Category");
                mSiriusxmServiceInterface.getSuperCategoryList();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("initializeSuperCategoryInfoList : ", e);
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "initializeSuperCategoryInfoList()");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to get the artist and song alerts list.
     * @return List : List of type ArtistSongAlertInfo.
     */
    public List<ArtistSongAlertInfo> getArtistAndSongAlerts() {
        List<ArtistSongAlertInfo> artistSongAlertInfoList = new ArrayList<>();
        try {
            if (mSiriusxmServiceInterface != null) {
                artistSongAlertInfoList = mSiriusxmServiceInterface.getArtistAndSongAlerts();
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getArtistAndSongAlerts : ", e);
        }
        return artistSongAlertInfoList;
    }

    /**
     * @brief  This method will remove the alert at the specified index.
     * @param  index : Integer value for identifying alert index.
     * @return int  : Status of the api call will be returned.
     */
    public int removeArtistAndSongAlert(int index) {
        int status = MediaConstants.INVALID_POSITION;
        try {
            if (mSiriusxmServiceInterface != null) {
                status = mSiriusxmServiceInterface.removeArtistAndSongAlert(index);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("removeArtistAndSongAlert : ", e);
        }
        return status;
    }

    /**
     * @brief  This method will disable or enable the alert at the specified index.
     * @param  disableOrEnable : Int constant for point the operation enable or disable.
     * @param  index           : Integer value for identifying alert index.
     * @return int             : Status of the api call will be returned.
     */
    public int enableOrDisableArtistAndSongAlert(int disableOrEnable, int index) {
        int status = MediaConstants.INVALID_POSITION;
        try {
            if (mSiriusxmServiceInterface != null) {
                status = mSiriusxmServiceInterface.enableOrDisableArtistAndSongAlert(
                        disableOrEnable, index);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("enableOrDisableArtistAndSongAlert : ", e);
        }
        return status;
    }


    /**
     * @brief  This method will disable or enable the all alert.
     * @param  enableStatus : Int constant for point the operation enable or disable.
     * @return int : Status of the api call will be returned.
     */
    public int enableSportsAlert(int enableStatus) {
        TraceLog.entryLog();
        int status = MediaConstants.INVALID_POSITION;
        try {
            if (mSiriusxmServiceInterface != null) {
                status = mSiriusxmServiceInterface.enableAllSportsTeamAlert(enableStatus);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("enableSportsAlert: ", e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method to get all sports team alerts.
     * @return int : Api call status.
     */
    public int getSportsAlerts() {
        TraceLog.entryLog();
        int status = MediaConstants.INVALID_POSITION;
        try {
            if (mSiriusxmServiceInterface != null) {
                status = mSiriusxmServiceInterface.getAllSportTeamAlerts();
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getSportsAlerts: ", e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method to enable notifications for sports teams.
     * @param  teamId : Team id.
     * @param  leagueId : Id of league.
     * @return int : Status of api call.
     */
    public int enableOrDisableTeamSportsAlerts(int teamId, int leagueId) {
        TraceLog.entryLog();
        int status = MediaConstants.INVALID_POSITION;
        try {
            if (mSiriusxmServiceInterface != null) {
                status = mSiriusxmServiceInterface.toggleSportsTeamAlert(teamId, leagueId);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("enableOrDisableTeamSportsAlerts : ", e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method to get sports league team list.
     * @param  leagueId : Sports team league id.
     * @return int : Status of api call.
     */
    public int getSportsLeagueTeamList(int leagueId) {
        TraceLog.entryLog();
        int status = MediaConstants.INVALID_POSITION;
        try {
            if (mSiriusxmServiceInterface != null) {
                status = mSiriusxmServiceInterface.getSportTeamForLeague(leagueId);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getSportsLeagueTeamList : ", e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method for  adding new team to alert list.
     * @param  sportsTeamAlertInfo : team info.
     * @param  position : Selected item position.
     * @return int : Status of api call.
     */
    public int addNewSportsTeamAlerts(SportsTeamAlertInfo sportsTeamAlertInfo, int position) {
        TraceLog.entryLog();
        int status = MediaConstants.INVALID_POSITION;
        try {
            if (mSiriusxmServiceInterface != null) {
                status = mSiriusxmServiceInterface.addSportsTeamAlert(sportsTeamAlertInfo.getTeamId(),
                        sportsTeamAlertInfo.getLeagueId(), position);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("addNewSportsTeamAlerts: ", e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method to get sports league list.
     * @return int : Status of api call.
     */
    public int getSportsLeagueList() {
        TraceLog.entryLog();
        int status = MediaConstants.INVALID_POSITION;
        try {
            if (mSiriusxmServiceInterface != null) {
                status = mSiriusxmServiceInterface.getAllSportsLeague();
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getSportsLeagueList : ", e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method will disable or enable the all alert.
     * @param  disableOrEnable : Int constant for point the operation enable or disable.
     * @return int             : Status of the api call will be returned.
     */
    public int enableArtistAndSongAlertAll(int disableOrEnable) {
        int status = MediaConstants.INVALID_POSITION;
        try {
            if (mSiriusxmServiceInterface != null) {
                status = mSiriusxmServiceInterface.enableArtistAndSongAlertAll(disableOrEnable);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("enableArtistAndSongAlertAll : ", e);
        }
        return status;
    }

    /**
     * @brief  This method will call the api get the related channel list.
     * @return int : Api call status success or fail.
     */
    public int getRelatedChannelList() {
        int status = MediaConstants.INVALID_POSITION;
        try {
            if (mSiriusxmServiceInterface != null) {
                status = mSiriusxmServiceInterface.getRelatedChannelList();
                mLogUtility.info(SiriusxmHmiLogIds.SXM_RELATED_LIST_API_STATUS, status);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getRelatedChannelList : ", e);
        }
        return status;
    }

    /**
     * @brief  Method to get current count of artist and song alert.
     * @return int : current artist and song alert count.
     */
    public int getCurrentArtistSongAlertCount() {
        TraceLog.entryLog();
        int status = MediaConstants.INVALID_POSITION;
        try {
            if (mSiriusxmServiceInterface != null) {
                status = mSiriusxmServiceInterface.getCurrentArtistSongAlertCount();
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getCurrentArtistSongAlertCount()");
            }
        } catch (RemoteException e) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR,
                    "getCurrentArtistSongAlertCount exception");
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief   Method to initialise Siriusxm for you list.
     */
    public void getForYouList() {
        TraceLog.entryLog();
        try {
            if (mSiriusxmServiceInterface != null && mSiriusxmHmiData != null) {
                mSiriusxmServiceInterface.getForYouList();
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getForYouList()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("Error for you List : ", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for request play state change.
     * @param  playState : Integer which should be PlayState.PLAY, PlayState.PAUSE.
     */
    public int requestPlayState(int playState) {
        TraceLog.entryLog();
        int status = 0;
        try {
            if (mSiriusxmServiceInterface != null && mSiriusxmHmiData != null) {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAY_BACK_CONTROL_FRAGMENT_CLICK_NOT_HANDLED,
                        "SxmHmiServiceInterface :request play state api called.");
                status = mSiriusxmServiceInterface.requestPlayState(playState);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "requestPlayState()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("requestPlayState : ", e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method is called to get the subscription status.
     * @return int : The subscription status will be returned.
     */
    public int getSubscriptionStatus() {
        TraceLog.entryLog();
        int status = MediaConstants.CONST_ZERO;
        try {
            if (mSiriusxmServiceInterface != null && mSiriusxmHmiData != null) {
                if (mSiriusxmServiceInterface.getServiceState() == SiriusxmConstants.ServiceState.READY) {
                    mSiriusxmHmiData.setServiceState(mSiriusxmServiceInterface.getServiceState());
                    status = mSiriusxmServiceInterface.getSubscriptionStatus();
                    mSiriusxmHmiData.setSubscriptionStatus(status);
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_SETTINGS_SUBSCRIPTION_STATUS,
                            "getSubscriptionStatus:" + status);
                    TraceLog.log(Log.INFO, TAG, "Subscription status is : " + status);
                }
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getSubscriptionStatus()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getSubscriptionStatus : ", e);
        }
        TraceLog.exitLog();
        return status;
    }


    /**
     * @brief  Method to get siriusxm current sports alert details information.
     * @return int : get current sports alert details value.
     */
    public int getCurrentSportsAlertDetails() {
        TraceLog.entryLog();
        int status = -1;
        try {
            if (mSiriusxmServiceInterface != null) {
                status = mSiriusxmServiceInterface.getCurrentSportsAlertDetails();
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getCurrentSportsAlertDetails()");
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("getCurrentArtistAndSongAlertDetails : ", exception);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to add sports team alert.
     * @param teamId   : Sports team id.
     * @param leagueId : Sports team leagueId.
     * @param position : Selected position.
     * @return int     : Status of the api call.
     */
    public int addSportsTeamAlert(int teamId, int leagueId, int position) {
        TraceLog.entryLog();
        int status = MediaConstants.INVALID_POSITION;
        try {
            if (mSiriusxmServiceInterface != null) {
                status = mSiriusxmServiceInterface.addSportsTeamAlert(teamId, leagueId, position);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "addSportsTeamAlert()");
            }
        } catch (RemoteException e) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "addSportsTeamAlert");
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method to remove sports team alert.
     * @param  teamId   : Sports team id.
     * @param  leagueId : Sports team leagueId.
     * @param  position : Selected position
     * @return int     : Status of the api call.
     */
    public int removeSportsTeamAlert(int teamId, int leagueId, int position) {
        TraceLog.entryLog();
        int status = MediaConstants.INVALID_POSITION;
        try {
            if (mSiriusxmServiceInterface != null) {
                status = mSiriusxmServiceInterface.removeSportsTeamAlert(teamId, leagueId, position);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "removeSportsTeamAlert()");
            }
        } catch (RemoteException e) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "removeSportsTeamAlert() Exception");
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method is called to set the tune start value.
     * @param  tuneStartEnable : True to enable, false to disable.
     * @return int : Status of the api call.
     */
    public int setTuneStart(boolean tuneStartEnable) {
        TraceLog.entryLog();
        int status = MediaConstants.CONST_ZERO;
        try {
            if (mSiriusxmServiceInterface != null && mSiriusxmHmiData != null) {
                status = mSiriusxmServiceInterface.setTuneStart(tuneStartEnable);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "setTuneStart()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("setTuneStart : ", e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method is called to get the current tune start status.
     * @return int : Api call status.
     */
    public int getTuneStart() {
        TraceLog.entryLog();
        int status = MediaConstants.CONST_ZERO;
        if (mSiriusxmServiceInterface != null && mSiriusxmHmiData != null) {
            try {
                status = mSiriusxmServiceInterface.getTuneStart();
            } catch (RemoteException e) {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getTuneStart()");
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getTuneStart()");
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method is called to set the block explicit status.
     * @param  tuneStartStatus : True to enable, false to disable.
     * @return int : Api call status.
     */
    public int setBlockExplicit(boolean tuneStartStatus) {
        TraceLog.entryLog();
        int status = MediaConstants.CONST_ZERO;
        if (mSiriusxmServiceInterface != null && mSiriusxmHmiData != null) {
            try {
                status = mSiriusxmServiceInterface.setBlockExplicit(tuneStartStatus);
            } catch (RemoteException e) {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "setBlockExplicit()");
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "setBlockExplicit()");
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method is called to get the current block explicit status.
     * @return int : Api call status.
     */
    public int getBlockExplicit() {
        TraceLog.entryLog();
        int status = MediaConstants.CONST_ZERO;
        try {
            if (mSiriusxmServiceInterface != null && mSiriusxmHmiData != null) {
                status = mSiriusxmServiceInterface.getBlockExplicit();
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getBlockExplicit()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getBlockExplicit : ", e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method is called to get current play state saved in common info.
     * @return PlayState : The current play state integer.
     */
    public int getCurrentPlayState() {
        TraceLog.entryLog();
        int status = 0;
        try {
            if (mSiriusxmServiceInterface != null && mSiriusxmHmiData != null) {
                status = mSiriusxmServiceInterface.getCurrentPlayState();
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getCurrentPlayState()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getCurrentPlayState : ", e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method is called to get the contact number.
     * @return int : The api call status will be returned.
     */
    public int showSubscriptionModal() {
        TraceLog.entryLog();
        int status = MediaConstants.CONST_ZERO;
        try {
            if (mSiriusxmServiceInterface != null && mSiriusxmHmiData != null && mSiriusxmServiceInterface
                    .getServiceState() == SiriusxmConstants.ServiceState.READY) {
                mSiriusxmHmiData.setPopupModalType(SiriusXmConstants.SiriusxmPopupModalType.POPUP_TYPE_SUBSCRIBE);
                status = mSiriusxmServiceInterface.getContactPhoneNumber();
                TraceLog.log(Log.INFO, TAG, "getContactPhoneNumber api status" + status);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "showSubscriptionModal()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("showSubscriptionModal : ", e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method is called to get the Radio id.
     * @return String : The radio id be returned.
     */
    public String getRadioId() {
        TraceLog.entryLog();
        String radioId = "";
        try {
            if (mSiriusxmServiceInterface != null && mSiriusxmHmiData != null) {
                radioId = mSiriusxmServiceInterface.getRadioId();
                TraceLog.log(Log.INFO, TAG, "Radio id is " + radioId);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getRadioId()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getRadioId : ", e);
        }
        TraceLog.exitLog();
        return radioId;
    }

    /**
     * @brief  This method is called to show the upsell modal popup.
     * @return int : The api call status will be returned.
     */
    public int showUpsellModal() {
        TraceLog.entryLog();
        int status = SiriusXmConstants.CONST_ZERO;
        try {
            if (mSiriusxmServiceInterface != null && mSiriusxmHmiData != null  && mSiriusxmServiceInterface
                    .getServiceState() == SiriusxmConstants.ServiceState.READY) {
                mSiriusxmHmiData.setPopupModalType(SiriusXmConstants.SiriusxmPopupModalType.POPUP_TYPE_UPSELL);
                status = mSiriusxmServiceInterface.getContactPhoneNumber();
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "showUpsellModal()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("showUpsellModal : ", e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method used to set message event feed back.
     * @param notificationAction : Variable to store notification action.
     * @param queueId : Variable to store the queue id.
     */
    public void setUserMessageEventFeedback(int notificationAction, int queueId) {
        TraceLog.entryLog();
        try {
            if (mSiriusxmServiceInterface != null && mSiriusxmHmiData != null) {
                TraceLog.log(MediaConstants.TAG, "hmiserviceinterface setUserMessageEventFeedback QueueId" + queueId);
                mSiriusxmServiceInterface.setUserMessageEventFeedback(notificationAction, queueId);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "setUserMessageEventFeedback()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("Error setUserMessageEventFeedback : ", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to get channel availability.
     * @param  channelNumber : Channel number for checking availability.
     * @return Boolean : Channel available or not.
     */
    public boolean getChannelAvailabilability(long channelNumber) {
        TraceLog.entryLog();
        boolean status = false;
        try {
            if (mSiriusxmServiceInterface != null && mSiriusxmHmiData != null) {
                status = mSiriusxmServiceInterface.getChannelAvailability(channelNumber);
                TraceLog.log(Log.INFO, TAG, "getChannelAvailability status for channel number "
                        + channelNumber + " is " + status);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getChannelAvailabilability()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("Error getChannelAvailabilability : ", e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method used to enable all notifications.
     * @param disableOrEnable : Variable to store notification action.
     */
    public void setAllNotifications(int disableOrEnable) {
        TraceLog.entryLog();
        try {
            if (mSiriusxmServiceInterface != null && mSiriusxmHmiData != null) {
                mSiriusxmServiceInterface.setAllNotifications(disableOrEnable);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "setAllNotifications()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(SET_ALL_NOTIFICATION_ERROR, e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used to get all notifications.
     * @return int : Status of the notification.
     */
    public int getAllNotifications() {
        TraceLog.entryLog();
        int status = MediaConstants.CONST_ZERO;
        try {
            if (mSiriusxmServiceInterface != null && mSiriusxmHmiData != null) {
                status = mSiriusxmServiceInterface.getAllNotificationStatus();
                mLogUtility.info(SiriusxmHmiLogIds.SXM_GET_ALL_NOTIFICATIONS_STATUS);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getAllNotifications()");
            }
        } catch (RemoteException e) {
            mLogUtility.warn(SiriusxmHmiLogIds.SXM_GET_ALL_NOTIFICATION_EXCEPTION, e.getMessage());
            TraceLog.exceptionLog(SET_ALL_NOTIFICATION_ERROR, e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method used to get contact phone number.
     * @return int : Status of the event.
     */
    public int getContactPhoneNumber() {
        TraceLog.entryLog();
        int status = MediaConstants.CONST_ZERO;
        try {
            if (mSiriusxmServiceInterface != null && mSiriusxmHmiData != null && mSiriusxmServiceInterface
                    .getServiceState() == SiriusxmConstants.ServiceState.READY) {
                mSiriusxmHmiData.setPopupModalType(MediaConstants.INVALID_POSITION);
                status = mSiriusxmServiceInterface.getContactPhoneNumber();
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getContactPhoneNumber()");
            }
        } catch (RemoteException e) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_GET_CONTACT_PHONE_NUMBER_EXCEPTION);
            TraceLog.exceptionLog(SET_ALL_NOTIFICATION_ERROR, e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method used to get the Artist notification status.
     * @return int : Status of the api call.
     */
    public int getAllArtistAndSongAlertStatus() {
        TraceLog.entryLog();
        int status = MediaConstants.CONST_ZERO;
        try {
            if (mSiriusxmServiceInterface != null && mSiriusxmHmiData != null) {
                status = mSiriusxmServiceInterface.getAllArtistAndSongAlertStatus();
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getAllArtistAndSongAlertStatus()");
            }
        } catch (RemoteException e) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_GET_ARTIST_AND_SONG_ALERT_STATUS_EXCEPTION);
            TraceLog.exceptionLog(SET_ALL_NOTIFICATION_ERROR, e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method used to get the Sports notification status.
     * @return int : Status of the api call.
     */
    public int getAllSportsTeamAlertStatus() {
        TraceLog.entryLog();
        int status = MediaConstants.CONST_ZERO;
        try {
            if (mSiriusxmServiceInterface != null && mSiriusxmHmiData != null) {
                status = mSiriusxmServiceInterface.getAllSportsTeamAlertStatus();
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getAllSportsTeamAlertStatus()");
            }
        } catch (RemoteException e) {
            mLogUtility.warn(SiriusxmHmiLogIds.SXM_GET_ALL_SPORT_ALERT_TEAM_STATUS);
            TraceLog.exceptionLog(SET_ALL_NOTIFICATION_ERROR, e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method used to get the Sports notification status.
     * @return int : Status of the api call.
     */
    public int getSupportWebAddress() {
        TraceLog.entryLog();
        int status = MediaConstants.CONST_ZERO;
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method for get Active Phone.
     * @return String : Device Address.
     */
    public String getActivePhone() {
        TraceLog.entryLog();
        String deviceId = "";
        try {
            if (mSiriusxmServiceInterface != null && mSiriusxmHmiData != null) {
                deviceId = mSiriusxmServiceInterface.getActivePhone();
                mLogUtility.info(SiriusxmHmiLogIds
                                .SXM_FULLSCREEN_NOTIFICATIONS_ON_RECEIVE_ISPHONECONNECTED,
                        "getActivePhone:" + deviceId);
                TraceLog.log(Log.INFO, TAG, "DeviceId is : " + deviceId);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getActivePhone()");
            }
        } catch (RemoteException e) {
            mLogUtility.warn(SiriusxmHmiLogIds.SXM_GET_ACTIVE_PHONE_EXCEPTION, e.getMessage());
            TraceLog.exceptionLog("Error getActivePhone : ", e);
        }
        TraceLog.exitLog();
        return deviceId;
    }

    /**
     * @brief To start dialing a number.
     * @param number :  Number to be dialed.
     * @param deviceId :  Device address à deviceData.getDeviceId().
     */
    public void dial(String number, String deviceId) {
        TraceLog.entryLog();
        try {
            if (mSiriusxmServiceInterface != null && mSiriusxmHmiData != null) {
                mSiriusxmServiceInterface.dial(number, deviceId);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "dial()");
            }
        } catch (RemoteException e) {
            mLogUtility.warn(SiriusxmHmiLogIds.SXM_DIAL_EXCEPTION, e.getMessage());
            TraceLog.exceptionLog("Error dial : ", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method returns the call is active or not.
     * @return boolean : call active or not (True/ false).
     */
    public boolean isActiveCallAvailable() {
        TraceLog.entryLog();
        boolean status = false;
        try {
            if (mSiriusxmServiceInterface != null && mSiriusxmHmiData != null) {
                status = mSiriusxmServiceInterface.isActiveCallAvailable();
                mLogUtility.info(SiriusxmHmiLogIds.SXM_FULLSCREEN_NOTIFICATIONS_ON_RECEIVE_ISPHONECONNECTED,
                        "isActiveCallAvailable:" + status);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR,
                        "isActiveCallAvailable()");
            }
        } catch (RemoteException e) {
            mLogUtility.warn(SiriusxmHmiLogIds.SXM_IS_ACTIVE_CALL_AVAILABLE_EXCEPTION, e.getMessage());
            TraceLog.exceptionLog("Error isActiveCallAvailable : ", e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to call setCurrentMessageEventVisible Api after displaying the popup.
     * @param queueId : Variable to store the queue id.
     * @return int : Status of setCurrentMessageEventVisible Api call.
     */
    public int setCurrentMessageEventVisible(int queueId) {
        TraceLog.entryLog();
        int status = MediaConstants.ITEM_INVALID;
        try {
            if (mSiriusxmServiceInterface != null && mSiriusxmHmiData != null) {
                TraceLog.log(MediaConstants.TAG, "hmiserviceinterface setCurrentMessageEventVisible QueueId" + queueId);
                status = mSiriusxmServiceInterface.setCurrentMessageEventVisible(queueId);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "setCurrentMessageEventVisible()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("Error getAllArtistAndSongAlertStatus : ", e);
        }
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "setCurrentMessageEventVisible Api status" + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method to tune channel.
     * @param  presetKey : Siriusxm Preset key.
     * @return int : Tune status.
     */
    public int tunePresetWithKey(int presetKey) {
        TraceLog.entryLog();
        int status = 0;
        try {
            if (mSiriusxmServiceInterface != null) {
                sendTuneRequest();
                status = mSiriusxmServiceInterface.tunePreset(presetKey);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("tuneChannel : ", e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method is to cancel the tune timer.
     */
    public void cancelTimeTracker() throws RemoteException {
        TraceLog.entryLog();
        try {
            if (mSiriusxmServiceInterface != null) {
                mSiriusxmServiceInterface.cancelTimerTracker();
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("cancelTimeTracker : ", e);
        }
    }

    /**
     * @brief  Method to get Siriusxm preset list.
     */
    public void getSiriusxmPreset() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SIRIUS_SERVICE_INTERFACE_GET_SIRIUS_XM_PRESET);
        try {
            if (mSiriusxmServiceInterface != null) {
                mSiriusxmServiceInterface.getSiriusxmPreset();
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getSiriusxmPreset()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(GET_PRESET_LIST_EXCEPTION, e);
            mLogUtility.info(SiriusxmHmiLogIds.SIRIUS_SERVICE_INTERFACE_GET_SIRIUS_XM_PRESET_EXCEPTION, e.getMessage());
        }
    }

    /**
     * @brief     This method is called to delete the preset.
     * @param     presetIndex : deleted preset info based on index.
     * @return    int : delete preset call status.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public int deletePreset(int presetIndex) {
        TraceLog.entryLog();
        int presetDeleteStatus = 0;
        try {
            if (mSiriusxmServiceInterface != null) {
                presetDeleteStatus = mSiriusxmServiceInterface.deletePreset(presetIndex);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "deletePreset()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("deletePreset Exception: ", e);
        }
        TraceLog.exitLog();
        return presetDeleteStatus;
    }

    /**
     * @brief This method is used for setting playing preset index.
     * @param index : Index of playing preset item.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    public void setCurrentHighlightedIndex(int index) {
        try {
            if (mSiriusxmServiceInterface != null) {
                mSiriusxmServiceInterface.setCurrentHighlightedIndex(index);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "setCurrentHighlightedIndex()");
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("setCurrentHighlightedIndex Exception:  ", exception);
        }
    }

    /**
     * @brief  This method is called to add sport team to alerts.
     * @param  teamId   : Team id of the sports team.
     * @param  leagueId : League id of the sports team.
     * @param  state    : Notification disable or enable state.
     * @return Integer  : Status of the api call will be returned.
     */
    public int addSportsTeamAlertState(int teamId, int leagueId, boolean state) {
        TraceLog.entryLog();
        int status = MediaConstants.CONST_ZERO;
        try {
            if (mSiriusxmServiceInterface != null) {
                status = mSiriusxmServiceInterface.addSportsTeamAlertState(teamId, leagueId, state);
                TraceLog.log(Log.INFO, TAG, "addSportsTeamAlertState api result : " + status);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "addSportsTeamAlertState()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("addSportsTeamAlertState Exception: ", e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method is called to get the current live progress.
     * @return LiveProgress : The saved current live progress.
     */
    public LiveProgress getCurrentLiveProgress() {
        TraceLog.entryLog();
        LiveProgress liveProgress = null;
        try {
            if (mSiriusxmServiceInterface != null) {
                liveProgress = mSiriusxmServiceInterface.getCurrentLiveProgress();
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getCurrentLiveProgress()");
            }
        } catch (RemoteException e) {
            mLogUtility.warn(SiriusxmHmiLogIds.SXM_GETCURRENT_LIVE_PROGRESS_EXCEPTION, e.getMessage());
            TraceLog.exceptionLog("getCurrentLiveProgress Exception: ", e);
        }
        TraceLog.exitLog();
        return liveProgress;
    }

    /**
     * @brief  This method is called switch broadcast between home and away team.
     * @param  broadCastTeam : Which team broadcast to be tuned. Constants - BroadCast[AWAY,HOME].
     * @return int           : The status of the api call.
     */
    public int tuneToTeamBroadcast(int broadCastTeam) {
        TraceLog.entryLog();
        int status = MediaConstants.CONST_ZERO;
        try {
            if (mSiriusxmServiceInterface != null) {
                status = mSiriusxmServiceInterface.tuneToTeamBroadcast(broadCastTeam);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "tuneToTeamBroadcast()");
            }
        } catch (RemoteException e) {
            mLogUtility.warn(SiriusxmHmiLogIds.SXM_TUNE_TO_BROADCAST_EXCEPTION, e.getMessage());
            TraceLog.exceptionLog("tuneToTeamBroadcast Exception: ", e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method is used to get channel name and number for now playing
     *         loading screen.
     * @return ChannelData : Pojo class which contains name and number of channel.
     */
    public ChannelData getLoadingStateInfo() {
        TraceLog.entryLog();
        ChannelData channelData = null;
        try {
            if (mSiriusxmServiceInterface != null) {
                channelData = mSiriusxmServiceInterface.getLoadingStateInfo();
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getLoadingStateInfo()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getLoadingStateInfo Exception: ", e);
        }
        TraceLog.exitLog();
        return channelData;
    }

    /**
     * @brief This method to stop listening metadata change in direct tune.
     */
    public void stopDirectTuneLiveUpdate() {
        TraceLog.entryLog();
        try {
            if (mSiriusxmServiceInterface != null) {
                mSiriusxmServiceInterface.stopDirectTuneLiveUpdate();
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "stopDirectTuneLiveUpdate()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("stopDirectTuneLiveUpdate Exception: ", e);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief This method to tune next or previous SXM channel.
     * @param direction : Next =1 or previous =2  channel.
     */
    public void tuneToNextOrPreviousChannel(int direction) {
        TraceLog.entryLog();
        try {
            if (mSiriusxmServiceInterface != null) {
                sendTuneRequest();
                mSiriusxmServiceInterface.tuneToNextOrPreviousChannel(direction);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "tuneToNextOrPreviousChannel()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("tuneToNextOrPreviousChannel Exception: ", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to tune channel with direction of knob.
     * @param  direction : HardKeyDirection next or previous.
     * @param  step      : Step size.
     * @return int       : Api call status success or fail.
     */
    public int tuneChannelWithStep(int direction, int step) {
        int status = MediaConstants.CONST_ZERO;
        TraceLog.entryLog();
        try {
            if (mSiriusxmServiceInterface != null) {
                sendTuneRequest();
                status = mSiriusxmServiceInterface.tuneChannelWithStep(direction, step);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "tuneChannelWithStep()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("tuneChannelWithStep Exception: ", e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This method is called to get channel index change if channel index = -1
     *        in Linear Tuner. -1 Occurs in case if channel list is null and not updated.
     * @return int : Return channel index.
     */
    public int getCurrentChannelIndex() {
        int channelIndex = 0;
        TraceLog.entryLog();
        try {
            if (mSiriusxmServiceInterface != null) {
                channelIndex = mSiriusxmServiceInterface.getCurrentUpdatedChannelIndex();
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getCurrentChannelIndex()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getCurrentChannelIndex Exception: ", e);
        }
        TraceLog.exitLog();
        return channelIndex;
    }

    /**
     * @brief This method is to set flag value to identify delay between TuneRequestEvent and NowPlayUpdateEvent.
     * @param nowPlayUpdateReceiveFlag : Flag to set whether event triggered or not.
     */
    public void setNowPlayUpdateReceiveFlag(boolean nowPlayUpdateReceiveFlag) {
        mIsNowPlayUpdateReceived = nowPlayUpdateReceiveFlag;
    }

    /**
     * @brief This method is to get flag value to identify delay between TuneRequestEvent and NowPlayUpdateEvent.
     * @return boolean : Returns Flag to check if event triggered or not.
     */
    public boolean getNowPlayUpdateReceiveFlag() {
        return mIsNowPlayUpdateReceived;
    }

    /**
     * @brief This method is used to fetch the new list from siriusxm service.
     */
    public void getSiriusPresetList() {
        TraceLog.entryLog();
        try {
            if (mSiriusxmServiceInterface != null) {
                mSiriusxmServiceInterface.getSiriusPresetList();
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getSiriusPresetList()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getSiriusPresetList Exception: ", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to get the fallback status.
     * @return Array of integers : Array for storing fallback status.
     */
    public int[] getFallBackStatus() {
        int[] fallBack  = new int[MediaConstants.CONST_FIVE];
        try {
            if (mSiriusxmServiceInterface != null) {
                fallBack = mSiriusxmServiceInterface.getFallBackStatus();
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getFallBackStatus()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getFallBackStatus Exception: ", e);
        }
        return fallBack;
    }

    /**
     * @brief This method is used to set the replay toggle state.
     * @param state : State of the replay button.ie ON/OFF.
     */
    public void setReplayToggleState(boolean state) {
        TraceLog.entryLog();
        try {
            if (mSiriusxmServiceInterface != null) {
                mSiriusxmServiceInterface.setReplayToggleState(state);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "setReplayToggleState()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("setReplayToggleState Exception: ", e);
        }
    }

    /**
     * @brief  This method is used to get the replay toggle state.
     * @return boolean : State of the replay button.ie ON/OFF.
     */
    public boolean getReplayToggleState() {
        boolean status = false;
        try {
            if (mSiriusxmServiceInterface != null) {
                status = mSiriusxmServiceInterface.getReplayToggleState();
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getReplayToggleState()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getReplayToggleState Exception: ", e);
        }
        return status;
    }

    /**
     * @brief  Method to get updated live sports channel banner list.
     * @return List : Live sports channel list with contextual banner.
     */
    public List<ChannelInfo> getSportsBannerList() {
        List<ChannelInfo> channelInfoBannerList = new ArrayList<>();
        try {
            if (mSiriusxmServiceInterface != null) {
                channelInfoBannerList = mSiriusxmServiceInterface.getSportsBannerList();
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getSportsBannerList : ", e);
        }
        return channelInfoBannerList;
    }

    /**
     * @brief Method to get the sound state of the event.
     * @return boolean : Availability of the sound.
     */
    public boolean getSoundState() {
        boolean soundState = false;
        try {
            if (mSiriusxmServiceInterface != null) {
                soundState = mSiriusxmServiceInterface.getSoundState();
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getSoundState : ", e);
        }
        return soundState;
    }

    /**
     * @brief  This method is used to handle the dynamic user button action in the notification.
     * @param  notificationAction : The notification action performed.
     * @param  guid : Variable to store the guid.
     */
    public void setUserMessageEventFeedbackWithGuId(int notificationAction, String guid) {
        try {
            if (mSiriusxmServiceInterface != null) {
                mSiriusxmServiceInterface
                        .setUserMessageEventFeedbackWithGuId(notificationAction, guid);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("setUserMessageEventFeedbackWithGuId : ", e);
        }
    }

    /**
     * @brief  This method is used to remove inbox messages.
     * @param  guid : Variable to store the guid.
     */
    public void removeInboxMessage(String guid) {
        try {
            if (mSiriusxmServiceInterface != null) {
                mSiriusxmServiceInterface.removeInboxMessage(guid);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("removeInboxMessage : ", e);
        }
    }

    /**
     * @brief  This method is used to get signal during start up.
     * @return boolean : Start up status.
     */
    public boolean getStartUpStatus() {
        boolean startUpStatus = false;
        try {
            if (mSiriusxmServiceInterface != null) {
                startUpStatus = mSiriusxmServiceInterface.getStartUpStatus();
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getStartUpStatus : ", e);
        }
        return startUpStatus;
    }

    /**
     * @brief  Method to get siriusxm channel information.
     *         This is to get channel info from all channel list.
     *         (To avoid chIndex mismatch from mature/non mature channel list) .
     * @return ChannelInfo : Object of ChannelInfo class.
     */
    public ChannelInfo getChannelInfoForDirectTune() {
        TraceLog.log(Log.INFO, TAG, "getCurrentPlayingChannelInfo is called");
        ChannelInfo channelInfo = null;
        try {
            if (mSiriusxmServiceInterface != null) {
                channelInfo = mSiriusxmServiceInterface.getChannelInfoForDirectTune();
                TraceLog.log(Log.INFO, TAG, "channelInfo ->" + channelInfo);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getChannelInfoForDirectTune()");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getCurrentPlayingChannelInfo : ", e);
        }
        return channelInfo;
    }

    /**
     * @brief Method to set the channel tuned status.
     * @param isChannelTuned : Channel tuned or not.
     */
    public void setChannelTunedStatus(boolean isChannelTuned) {
        try {
            if (mSiriusxmServiceInterface != null) {
                mSiriusxmServiceInterface.setChannelTunedStatus(isChannelTuned);
                TraceLog.log(Log.INFO, TAG, "setChannelTunedStatus ->" + isChannelTuned);
            } else {
                TraceLog.log(Log.INFO, TAG, SXM_SERVICE_INTERFACE_ERROR);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getCurrentPlayingChannelInfo : ", e);
        }
    }

    /**
     * @brief Method to get the channel tuned status.
     * @return boolean : True if channel tuning is done.
     */
    public boolean getChannelTunedStatus() {
        boolean isTuned = false;
        try {
            if (mSiriusxmServiceInterface != null) {
                isTuned = mSiriusxmServiceInterface.getChannelTunedStatus();
                TraceLog.log(Log.INFO, TAG, "getChannelTunedStatus ->" + isTuned);
            } else {
                TraceLog.log(Log.INFO, TAG, SXM_SERVICE_INTERFACE_ERROR);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getCurrentPlayingChannelInfo : ", e);
        }
        return isTuned;
    }

    /**
     * @brief  This method is called to tune to next channel with step.
     * @param direction : This value determines whether to tune to prev/next
     * @param step : This value determines the steps
     */
    public void tuneLeftRight(int direction, int step) {
        if (mSiriusxmServiceInterface != null) {
            try {
                mSiriusxmServiceInterface.tuneLeftRight(direction, step);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("tuneLeftRight Fail: ", e);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "tuneLeftRight()");
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "tuneLeftRight()");
        }
    }

    /**
     * @brief  This method is called to fetch the onAppStop status.
     */
    public boolean getAppStopStatus() {
        boolean onAppStopStatus = false;
        if (mSiriusxmServiceInterface != null) {
            try {
                onAppStopStatus = mSiriusxmServiceInterface.getAppStopStatus();
                mLogUtility.info(SiriusxmHmiLogIds.NO_POPUP_AVAILABLE_ON_APP_STOP, "onAppStop"
                        + onAppStopStatus);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getAppStopStatus Fail: ", e);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getAppStopStatus()");
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "getAppStopStatus()");
        }
        return onAppStopStatus;
    }

    /**
     * @brief This method is used to set the seek status.
     * @param isSeeking : Seeking status.
     */
    public void setSeekEnabled(boolean isSeeking) {
        if (mSiriusxmServiceInterface != null) {
            try {
                mSiriusxmServiceInterface.setSeekEnabled(isSeeking);
            } catch (RemoteException e) {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR, "setSeekEnabled()");
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR,
                    "setSeekEnabled(): mSiriusxmServiceInterface is null");
        }
    }

    /**
     * @brief  This method is called to check whether seek enabled or not
     */
    public boolean isSeekEnabled() {
        boolean isSeeking = false;
        if (mSiriusxmServiceInterface != null) {
            try {
                isSeeking = mSiriusxmServiceInterface.isSeekEnabled();
            } catch (RemoteException e) {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR,
                        "isSeekEnabled(): seek not enabled");
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_INTERFACE_ERROR,
                    "isSeekEnabled(): mSiriusxmServiceInterface");
        }
        return isSeeking;
    }
}