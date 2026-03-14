/**
 * @file        PhoneCallbackManagerModel.java
 * @brief       Model class to Manage phone callback
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Karthika K S
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.util.Log;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.app.phone.PhoneShortcutManager;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @brief Class used for managing phone callbacks.
 */
public class PhoneCallbackManagerModel implements IRegisterObserver {

    /**
     * Repeating message used in trace log
     */
    private static final String LOG_MSG_INVALID_VALUE = "Invalid value:";

    /**
     * PhoneCallbackManagerModel instance
     */
    private static PhoneCallbackManagerModel sInstance;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Array list variable for getting list of pairing observer
     */
    private final CopyOnWriteArrayList<IPairingStatusObserver> mPairingStatusObserver
            = new CopyOnWriteArrayList<>();

    /**
     * Array list variable for getting list of device status observer.
     */
    private final CopyOnWriteArrayList<IDeviceDataStatusObserver> mDeviceDataStatusObserver =
            new CopyOnWriteArrayList<>();

    /**
     * Array list variable for getting list of call status observer
     */
    private final CopyOnWriteArrayList<ICallStatusObserver> mCallStatusObserver
            = new CopyOnWriteArrayList<>();

    /**
     * Array list variable for getting list of global DND status observer
     */
    private final CopyOnWriteArrayList<IDndStatusObserver> mDndStatusObserver
            = new CopyOnWriteArrayList<>();

    /**
     * Array list variable for getting list of global DND On Per Device status observer
     */
    private final CopyOnWriteArrayList<IGlobalDndOnPerDeviceObserver> mGlobalDndOnPerDeviceObserver
            = new CopyOnWriteArrayList<>();

    /**
     * Array list variable for getting list of multi phone support status observer
     */
    private final CopyOnWriteArrayList<IMultiPhoneStatusObserver> mMultiPhoneStatusObserver
            = new CopyOnWriteArrayList<>();

    /**
     * Array list variable for getting list of favorite devices observer
     */
    private final CopyOnWriteArrayList<IFavoriteStatusObserver> mFavoriteStatusObserver
            = new CopyOnWriteArrayList<>();

    /**
     * Array list variable for getting list of sorted devices observer
     */
    private final CopyOnWriteArrayList<ISortedDeviceStatusObserver> mSortedDevicesListStatusObserver
            = new CopyOnWriteArrayList<>();
    /**
     * Array list variable for getting list of VR status observer
     */
    private final CopyOnWriteArrayList<IVrStatusObserver> mVrStatusObserver
            = new CopyOnWriteArrayList<>();

    /**
     * Array list variable for getting list of service bind status observer
     */
    private final CopyOnWriteArrayList<IPhoneModel.IInitializeFinished> mInitServiceObserver =
            new CopyOnWriteArrayList<>();

    /**
     * Array list variable for getting list of contacts status observer.
     */
    private final CopyOnWriteArrayList<IContactsDataObserver> mContactsObserver =
            new CopyOnWriteArrayList<>();

    /**
     * Array list variable for getting list of recents status observer.
     */
    private final CopyOnWriteArrayList<IRecentsDataObserver> mRecentsObserver =
            new CopyOnWriteArrayList<>();

    /**
     * Array list variable for getting list of Favorites status observer.
     */
    private final CopyOnWriteArrayList<IFavoritesChangeObserver> mFavoriteContactsObserver =
            new CopyOnWriteArrayList<>();

    /**
     * Array list variable for getting list of favorite devices observer
     */
    private final CopyOnWriteArrayList<IProjectionStatusObserver> mProjectionStatusObserver
            = new CopyOnWriteArrayList<>();

    /**
     * Array list variable for getting projection screen showing observer
     */
    private final CopyOnWriteArrayList<IProjectionScreenShowingObserver> mProjectionScreenObserver
            = new CopyOnWriteArrayList<>();


    /**
     * Array list variable for getting list of DdStatus observer
     */
    private final CopyOnWriteArrayList<IDdStatusObserver> mDdStatusObserver
            = new CopyOnWriteArrayList<>();

    /**
     * Array list variable for getting list of hard controls observer.
     */
    private final CopyOnWriteArrayList<IHardControlsObserver> mHardControlsObserver
            = new CopyOnWriteArrayList<>();

    /**
     * Array list variable for getting list of personal account observer
     */
    private final CopyOnWriteArrayList<IPersonalAccountObserver> mPersonalActObserver
            = new CopyOnWriteArrayList<>();

    /**
     * Array list variable for getting list of personal account observer
     */
    private final CopyOnWriteArrayList<IAddDeviceButtonStatusObserver> mAddDeviceButtonStatusObserver
            = new CopyOnWriteArrayList<>();

    /**
     * Array list variable for getting list of missed call alert observer
     */
    private final CopyOnWriteArrayList<IMissedCallAlertObserver> mMissedCallAlertObserver
            = new CopyOnWriteArrayList<>();

    /**
     * Array list variable for getting list of Service life cycle status
     */
    private final CopyOnWriteArrayList<IServiceLifeCycleStatusObserver> mServiceLifeCycleStatusObserver
            = new CopyOnWriteArrayList<>();

    /**
     * Array list variable for getting cp widget data change observer
     */
    private final CopyOnWriteArrayList<ICpWidgetDataChangeObserver> mCpDataChangeStatusObserver
            = new CopyOnWriteArrayList<>();

    /**
     * Array list variable for getting list of market type changes observer.
     */
    private final CopyOnWriteArrayList<IMarketTypeChangeObserver> mMarketTypeChangesObserver
            = new CopyOnWriteArrayList<>();

    /**
     * @brief Constructor of the class to initialise some values if needed.
     */
    private PhoneCallbackManagerModel() {
        // Required empty constructor
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
    }

    /**
     * @brief The function is to register the observer.
     * @param type : Type of pairing status
     * @param statusObserver : Phone observer object
     */
    @Override
    public void registerObserver(int type, IPhoneBaseObserver statusObserver) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "type " + type);
        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_REGISTER_OBSERVER_TYPE, type);
        switch (type) {
            case PhoneHmiConstants.TYPE_PAIRING_STATUS_OBSERVER:
                mPairingStatusObserver.add((IPairingStatusObserver) statusObserver);
                break;

            case PhoneHmiConstants.TYPE_DEVICE_DATA_STATUS_CHANGE:
                mDeviceDataStatusObserver.add((IDeviceDataStatusObserver) statusObserver);
                break;

            case PhoneHmiConstants.TYPE_CALL_STATUS_OBSERVER:
                mCallStatusObserver.add((ICallStatusObserver) statusObserver);
                break;

            case PhoneHmiConstants.TYPE_GLOBAL_DND_STATUS:
                mDndStatusObserver.add((IDndStatusObserver) statusObserver);
                break;

            case PhoneHmiConstants.TYPE_SERVICE_BIND_STATUS:
                mInitServiceObserver.add((IPhoneModel.IInitializeFinished) statusObserver);
                break;

            case PhoneHmiConstants.TYPE_FAVORITE_DEVICE_LIST_CHANGED:
                mFavoriteStatusObserver.add((IFavoriteStatusObserver) statusObserver);
                break;

            case PhoneHmiConstants.TYPE_SORTED_DEVICE_LIST_CHANGED:
                mSortedDevicesListStatusObserver.add((ISortedDeviceStatusObserver) statusObserver);
                break;

            case PhoneHmiConstants.TYPE_MULTI_PHONE_SUPPORT_STATUS:
                mMultiPhoneStatusObserver.add((IMultiPhoneStatusObserver) statusObserver);
                break;

            case PhoneHmiConstants.TYPE_CONTACTS_DATA_CHANGED:
                mContactsObserver.add((IContactsDataObserver) statusObserver);
                break;

            case PhoneHmiConstants.TYPE_RECENTS_DATA_CHANGED:
                mRecentsObserver.add((IRecentsDataObserver) statusObserver);
                break;

            case PhoneHmiConstants.TYPE_VOICE_RECOGNITION_STATUS_CHANGE:
                mVrStatusObserver.add((IVrStatusObserver) statusObserver);
                break;

            case PhoneHmiConstants.TYPE_SERVICE_FAVORITES_CHANGED:
                mFavoriteContactsObserver.add((IFavoritesChangeObserver) statusObserver);
                break;

            case PhoneHmiConstants.TYPE_PROJECTION_STATUS_OBSERVER:
                mProjectionStatusObserver.add((IProjectionStatusObserver) statusObserver);
                break;

            case PhoneHmiConstants.TYPE_DD_STATUS_CHANGE:
                mDdStatusObserver.add((IDdStatusObserver) statusObserver);
                break;

            case PhoneHmiConstants.TYPE_TUNE_KNOB_SCROLL:
                mHardControlsObserver.add((IHardControlsObserver) statusObserver);
                break;

            case PhoneHmiConstants.TYPE_PERSONAL_ACCOUNT_CHANGE:
                mPersonalActObserver.add((IPersonalAccountObserver) statusObserver);
                break;

            case PhoneHmiConstants.TYPE_ADD_DEVICE_BUTTON_STATE_CHANGED:
                mAddDeviceButtonStatusObserver.add((IAddDeviceButtonStatusObserver) statusObserver);
                break;

            case PhoneHmiConstants.TYPE_MISSED_CALL_COUNT_CHANGED:
                mMissedCallAlertObserver.add((IMissedCallAlertObserver) statusObserver);
                break;

            case PhoneHmiConstants.TYPE_ON_APP_STOP_STATUS:
                mServiceLifeCycleStatusObserver.add((IServiceLifeCycleStatusObserver) statusObserver);
                break;

            case PhoneHmiConstants.TYPE_PROJECTION_SCREEN_SHOWING:
            case PhoneHmiConstants.TYPE_CL_CONNECTING_SHOWING:
                mProjectionScreenObserver.add((IProjectionScreenShowingObserver) statusObserver);
                break;

            case PhoneHmiConstants.TYPE_CP_RECENTS_CHANGED:
            case PhoneHmiConstants.TYPE_CP_FAVORITE_CHANGED:
                mCpDataChangeStatusObserver.add((ICpWidgetDataChangeObserver) statusObserver);
                break;

            case PhoneHmiConstants.TYPE_MARKET_TYPE_CHANGED:
                mMarketTypeChangesObserver.add((IMarketTypeChangeObserver) statusObserver);
                break;

            case PhoneHmiConstants.TYPE_GLOBAL_DND_UPON_PER_DEVICE:
                mGlobalDndOnPerDeviceObserver.add((IGlobalDndOnPerDeviceObserver) statusObserver);
                break;

            default:
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_INVALID_VALUE + type);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_REGISTER_OBSERVER_INVALID,
                        "registerObserver.type");
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is to remove the observer.
     * @param type : Type of pairing status
     * @param statusObserver : Phone observer object
     */
    @Override
    public void unRegisterObserver(int type, IPhoneBaseObserver statusObserver) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "type " + type);
        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_UNREGISTER_OBSERVER_TYPE, type);
        switch (type) {
            case PhoneHmiConstants.TYPE_PAIRING_STATUS_OBSERVER:
                mPairingStatusObserver.remove(statusObserver);
                break;

            case PhoneHmiConstants.TYPE_DEVICE_DATA_STATUS_CHANGE:
                mDeviceDataStatusObserver.remove(statusObserver);
                break;

            case PhoneHmiConstants.TYPE_CALL_STATUS_OBSERVER:
                mCallStatusObserver.remove(statusObserver);
                break;

            case PhoneHmiConstants.TYPE_GLOBAL_DND_STATUS:
                mDndStatusObserver.remove(statusObserver);
                break;

            case PhoneHmiConstants.TYPE_SERVICE_BIND_STATUS:
                mInitServiceObserver.remove(statusObserver);
                break;
            case PhoneHmiConstants.TYPE_SERVICE_FAVORITES_CHANGED:
                mFavoriteContactsObserver.remove(statusObserver);
                break;

            case PhoneHmiConstants.TYPE_FAVORITE_DEVICE_LIST_CHANGED:
                mFavoriteStatusObserver.remove(statusObserver);
                break;

            case PhoneHmiConstants.TYPE_SORTED_DEVICE_LIST_CHANGED:
                mSortedDevicesListStatusObserver.remove(statusObserver);
                break;

            case PhoneHmiConstants.TYPE_MULTI_PHONE_SUPPORT_STATUS:
                mMultiPhoneStatusObserver.remove(statusObserver);
                break;

            case PhoneHmiConstants.TYPE_CONTACTS_DATA_CHANGED:
                mContactsObserver.remove(statusObserver);
                break;

            case PhoneHmiConstants.TYPE_RECENTS_DATA_CHANGED:
                mRecentsObserver.remove(statusObserver);
                break;

            case PhoneHmiConstants.TYPE_MISSED_CALL_COUNT_CHANGED:
                mMissedCallAlertObserver.remove(statusObserver);
                break;

            case PhoneHmiConstants.TYPE_VOICE_RECOGNITION_STATUS_CHANGE:
                mVrStatusObserver.remove(statusObserver);
                break;

            case PhoneHmiConstants.TYPE_PROJECTION_STATUS_OBSERVER:
                mProjectionStatusObserver.remove(statusObserver);
                break;

            case PhoneHmiConstants.TYPE_DD_STATUS_CHANGE:
                mDdStatusObserver.remove(statusObserver);
                break;

            case PhoneHmiConstants.TYPE_TUNE_KNOB_SCROLL:
                mHardControlsObserver.remove(statusObserver);
                break;

            case PhoneHmiConstants.TYPE_PERSONAL_ACCOUNT_CHANGE:
                mPersonalActObserver.remove(statusObserver);
                break;

            case PhoneHmiConstants.TYPE_ADD_DEVICE_BUTTON_STATE_CHANGED:
                mAddDeviceButtonStatusObserver.remove(statusObserver);
                break;

            case PhoneHmiConstants.TYPE_ON_APP_STOP_STATUS:
                mServiceLifeCycleStatusObserver.remove(statusObserver);
                break;

            case PhoneHmiConstants.TYPE_PROJECTION_SCREEN_SHOWING:
            case PhoneHmiConstants.TYPE_CL_CONNECTING_SHOWING:
                mProjectionScreenObserver.remove(statusObserver);
                break;

            case PhoneHmiConstants.TYPE_CP_RECENTS_CHANGED:
            case PhoneHmiConstants.TYPE_CP_FAVORITE_CHANGED:
                mCpDataChangeStatusObserver.remove(statusObserver);
                break;

            case PhoneHmiConstants.TYPE_MARKET_TYPE_CHANGED:
                mMarketTypeChangesObserver.remove(statusObserver);
                break;

            case PhoneHmiConstants.TYPE_GLOBAL_DND_UPON_PER_DEVICE:
                mGlobalDndOnPerDeviceObserver.remove(statusObserver);
                break;

            default:
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_INVALID_VALUE + type);
                mLogUtility.warn(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_UNREGISTER_OBSERVER_INVALID,
                        "unRegisterObserver.type");
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To get the instance of PhoneCallbackManagerModel.
     * @return PhoneCallbackManagerModel : Instance of PhoneCallbackManagerModel.
     */
    public static synchronized PhoneCallbackManagerModel getInstance() {
        if (sInstance == null) {
            sInstance = new PhoneCallbackManagerModel();
        }
        return sInstance;
    }

    /**
     * @brief The function is to notify different types of status to the corresponding observers.
     * @param type : Type of status
     * @param hashMap : Collection of object contains status
     */
    public void notifyStatus(int type, HashMap hashMap) {
        TraceLog.entryLog();
        if (!hashMap.isEmpty()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "type = " + type + ", hashmap = " + hashMap.toString());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "type :" + type);
            mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_NOTIFY_STATUS_TYPE, type);
            mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_NOTIFY_STATUS_TYPE_HASHMAP, hashMap.toString());
            switch (type) {
                case PhoneHmiConstants.TYPE_PAIRING_STATUS:
                    // Update pairing status to presenter
                    notifyPairingStatus(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_PAIRING_SSP_CODE:
                    //Update SSP pairing request to presenter
                    notifySspPairingRequest(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_DEVICE_DATA_STATUS_CHANGE:
                    //Updates the device data status changes.
                    notifyDeviceDataStatusChange(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_CALL_STATUS:
                    //Update call status to presenter
                    notifyCallStatus(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_CALL_DURATION:
                    //Update call duration to presenter
                    notifyCallDuration(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_CALL_MUTE_STATUS:
                    //Update call mute to presenter
                    notifyCallMuteStatusChange(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_CALL_TRANSFER_STATUS:
                    //Update call transfer status change to presenter
                    notifyCallTransferStatusChange(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_SERVICE_BIND_STATUS:
                    //Update service status change to presenter
                    notifyBindStatus();
                    break;

                case PhoneHmiConstants.TYPE_PAIRED_DEVICE_LIST_CHANGED:
                    //Update paired device status changes.
                    notifyPairedDeviceListChanged();
                    break;

                case PhoneHmiConstants.TYPE_GLOBAL_DND_STATUS:
                    //Update global DND status change to presenter
                    notifyGlobalDndStatusChange(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_FAVORITE_DEVICE_LIST_CHANGED:
                    //Update favorite device list change to presenter
                    notifyFavoriteDeviceListChange(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_SORTED_DEVICE_LIST_CHANGED:
                    //Update sorted device list change to presenter
                    notifySortedDeviceListChange(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_MULTI_PHONE_SUPPORT_STATUS:
                    //Update multi phone support status to presenter
                    notifyMultiPhoneSupportChanged(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_CONTACTS_DATA_CHANGED:
                    notifyContactsListChanged(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_RECENTS_DATA_CHANGED:
                    notifyRecentsListChanged(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_ACTIVE_PHONE_CHANGED:
                    notifyActivePhoneChanged(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_VOICE_RECOGNITION_STATUS_CHANGE:
                    voiceRecognitionStatusChanged(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_PROFILE_CONNECTION_STATUS_CHANGE:
                    notifyProfileConnectionStatusChange(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_SUPPORTED_PROFILES_LIST_CHANGED:
                    notifySupportedProfileListChange(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_PROJECTION_USB_ATTACHED:
                    notifyUsbDeviceAttached(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_PROJECTION_USB_DETACHED:
                    notifyUsbDeviceDetached(hashMap);
                    break;
                case PhoneHmiConstants.TYPE_SERVICE_FAVORITES_CHANGED:
                    notifyFavoriteContactsListChanged(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_SEARCH_FINISHED:
                    notifySearchFinished(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_DEVICE_DETAILS_CHANGE:
                    notifyAudioGatewayStateChanged(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_DD_STATUS_CHANGE:
                    notifyERestrictionStateChanged(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_FINISHED_BLUETOOTH_DEVICE_SEARCH:
                    notifyBluetoothDiscoveryFinished(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_FOUND_BLUETOOTH_DEVICE_SEARCH:
                    notifyBluetoothDiscoveryFound(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_KNOB_SCROLL_LEFT:
                    onTuneKnobScrollLeft(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_KNOB_SCROLL_RIGHT:
                    onTuneKnobScrollRight(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_PERSONAL_ACCOUNT_CHANGE:
                    notifyPersonalAccountChange(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_KNOB_BROWSE_ENTER:
                    onTuneKnobBrowseEnter(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_BT_DEVICE_CAPABILITY_CHANGED:
                    onBtDeviceCapabilitiesChanged(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_ZERO_RECENT_LIST:
                    notifyZeroRecentList(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_PHONE_EMERGENCY_NUMBER:
                    notifyEmergencyNumbers(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_DELETE_DEVICE:
                    notifyDeviceDelete(hashMap);
                    break;
                case PhoneHmiConstants.TYPE_ADD_DEVICE_BUTTON_STATE_CHANGED:
                    notifyAddDeviceButtonStateChanged(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_ON_APP_STOP_STATUS:
                    notifyOnAppStopStatus(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_PROJECTION_SCREEN_SHOWING:
                    notifyProjectionScreenShowing(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_TOP_ACTIVITY_PACKAGE_NAME:
                    notifyPackageNameOnTopActivityChange(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_MISSED_CALL_MESSAGE_STATUS:
                    notifyMissedCallsMessageStatus(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_DEVICE_MANAGER_TBM_CALL_STATUS:
                    notifyTbmCallStatusChanged(hashMap);
                    break;
                case PhoneHmiConstants.TYPE_MARKET_STATUS_CHANGE:
                    notifyMarketTypeChanged(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_CP_RECENTS_CHANGED:
                    notifyCpRecentListChanged();
                    break;
                case PhoneHmiConstants.TYPE_CP_FAVORITE_CHANGED:
                    notifyCpFavoriteListChanged();
                    break;

                case PhoneHmiConstants.TYPE_SERVICE_REBIND_COMPLETE:
                    rebindSuccess(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_CL_CONNECTING_SHOWING:
                    notifyCarLifeConnectingScreenShowing(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_SCREEN_OFF_STATUS_CHANGE:
                    notifyScreenOffStatusChanged(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_POWER_STATUS_CHANGED:
                    notifyPowerStatusChange(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_HU_NAME:
                    notifyHeadUnitName(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_MENUBAR_HIGHLIGHT_PACKAGE:
                    notifyMenuBarHighlight(hashMap);
                    break;

                case PhoneHmiConstants.TYPE_GLOBAL_DND_UPON_PER_DEVICE:
                    notifyGlobalDndUponPerDeviceChange();
                    break;

                default:
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                            LOG_MSG_INVALID_VALUE + type);
                    break;
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "hashMap value is null");
            mLogUtility.warn(PhoneHmiLogIds.PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_STATUS_HASH_MAP_VALUE_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to set Global DND status upon per device dnd changes
     */
    private void notifyGlobalDndUponPerDeviceChange() {
        TraceLog.entryLog();
        for (IGlobalDndOnPerDeviceObserver globalDndOnPerDeviceObserver : mGlobalDndOnPerDeviceObserver) {
            globalDndOnPerDeviceObserver.notifyGlobalDndUponPerDeviceChange();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to set highlight to Menubar icon and launch DM
     * @param hashMap : contains the package name
     */
    private void notifyMenuBarHighlight(HashMap hashMap) {
        TraceLog.entryLog();
        for (IDeviceDataStatusObserver deviceDataStatusObserver : mDeviceDataStatusObserver) {
            if (hashMap != null && deviceDataStatusObserver != null) {
                String packageName = (String) hashMap.get(PhoneHmiConstants.KEY_MENUBAR_HIGHLIGHT_PACKAGE_NAME);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "PCMM_notifyMenubarHighlight: " + packageName);
                deviceDataStatusObserver.notifyMenuBarHighlight(packageName);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify when Tbm call state changes via Device Manager service.
     * @param hashMap : collection to store the TBM Call data.
     */
    private void notifyTbmCallStatusChanged(HashMap hashMap) {
        for (IDeviceDataStatusObserver deviceDataStatusObserver : mDeviceDataStatusObserver) {
            if (hashMap != null && deviceDataStatusObserver != null) {
                int eCallStatus = (int) hashMap.get(PhoneHmiConstants.KEY_E_CALL_DATA);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PCM  notifyTbmCallStatusChanged :: "
                        +  eCallStatus);
                mLogUtility.info(PhoneHmiLogIds.PCM_NOTIFY_TBM_CALL_STATUS_CHANGED, eCallStatus);
                deviceDataStatusObserver.notifyTbmCallStateChanged(eCallStatus);
            }
        }
    }


    /**
     * @brief Method used to notify when market type changed.
     * @param hashMap : collection to store the market value.
     */
    private void notifyMarketTypeChanged(HashMap hashMap) {
        TraceLog.entryLog();
        for (IMarketTypeChangeObserver marketTypeChangeObserver : mMarketTypeChangesObserver) {
            int marketType = (int) hashMap.get(PhoneHmiConstants.KEY_MARKET_TYPE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "notifyMarketTypeChanged:Contacts  "
                    + marketType);
            marketTypeChangeObserver.notifyMarketTypeChanged(marketType);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify screen off status changed.
     * @param hashMap : contains screen off status.
     */
    private void notifyScreenOffStatusChanged(HashMap hashMap) {
        TraceLog.entryLog();
        int screenOffStatus = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
        for (IDeviceDataStatusObserver deviceDataStatusObserver : mDeviceDataStatusObserver) {
            screenOffStatus = (int) hashMap.get(PhoneHmiConstants.KEY_SCREEN_OFF_STATUS);
            deviceDataStatusObserver.notifyScreenOffStatusChanged(screenOffStatus);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "notifyScreenOffStatusChanged:  "
                + screenOffStatus);
        mLogUtility.info(PhoneHmiLogIds.PCMM_NOTIFY_SCREEN_OFF_STATUS_CHANGED, screenOffStatus);
        TraceLog.exitLog();
    }


    /**
     * @brief Method used to notify when missed call notification settings is changed in system
     *        settings
     * @param hashMap : collection to store the device id of deleted device.
     */
    private void notifyMissedCallsMessageStatus(HashMap hashMap) {
        TraceLog.entryLog();
        for (IDndStatusObserver dndStatusObserver : mDndStatusObserver) {
            boolean missedCallStatus = (boolean) hashMap.get(PhoneHmiConstants.KEY_MISSED_CALL_STATUS);
            mLogUtility.info(PhoneHmiLogIds
                    .PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_MISSED_CALL_NOTIFICATION_STATUS, missedCallStatus);
            dndStatusObserver.notifyMissedCallsMessageStatus(missedCallStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify HMI when ever projection screen showing.
     * @param hashMap : Contains data associated with the notification
     */
    private void notifyProjectionScreenShowing(HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mProjectionScreenObserver.size() : "
                + mProjectionScreenObserver.size());
        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_MODEL_NOTIFY_PRJN_SCRN_SHOWING_OBSRVR_SIZE,
                mProjectionScreenObserver.size());
        boolean isShowing = (boolean) hashMap.get(PhoneHmiConstants.KEY_IS_PROJECTION_SHOWING);
        for (IProjectionScreenShowingObserver projectionScreenShowingObserver : mProjectionScreenObserver) {
            if (projectionScreenShowingObserver != null) {
                projectionScreenShowingObserver.onProjectionScreenShowing(isShowing);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to send package name to HMI when top activity is changed
     * @param hashMap : Contains package name
     */
    private void notifyPackageNameOnTopActivityChange(HashMap hashMap) {
        TraceLog.entryLog();
        if (hashMap != null && hashMap.get(PhoneHmiConstants.KEY_TOP_ACTIVITY_PACKAGE_NAME) != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "notifyPackageNameOnTopActivityChange packagename & hashMap are not null");
            String packagename = (String) hashMap.get(PhoneHmiConstants.KEY_TOP_ACTIVITY_PACKAGE_NAME);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mProjection_ScreenObserver.size() : "
                    + mProjectionScreenObserver.size());
            mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_MODEL_NOTIFY_PRJN_SCRN_SHOWING_OBSRVR_SIZE,
                    mProjectionScreenObserver.size());
            for (IDeviceDataStatusObserver deviceDataStatusObserver : mDeviceDataStatusObserver) {
                if (deviceDataStatusObserver != null) {
                    deviceDataStatusObserver.packageNameOnTopActivityChanged(packagename);
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "notifyPackageNameOnTopActivityChange: packagename or hashMap is null");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method used to notify when the carlife connecting screen showing.
     * @param hashMap : Contains data associated with the notification
     */
    private void notifyCarLifeConnectingScreenShowing(HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mProjectionScreenObserver.size() : "
                + mProjectionScreenObserver.size());
        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_MODEL_NOTIFY_PRJN_SCRN_SHOWING_OBSRVR_SIZE,
                mProjectionScreenObserver.size());
        boolean isShowing = (boolean) hashMap.get(PhoneHmiConstants.KEY_IS_CL_CONNECTING_SHOWING);
        for (IProjectionScreenShowingObserver projectionScreenShowingObserver : mProjectionScreenObserver) {
            if (projectionScreenShowingObserver != null) {
                projectionScreenShowingObserver.onCarLifeConnectingScreenShowing(isShowing);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify when device is deleted from HU.
     * @param hashMap : collection to store the device id of deleted device.
     */
    private void notifyDeviceDelete(HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "PhoneCalllbackManagerModel_notifyDeviceDelete()_mDeviceDataStatusObserver.size() : "
                        + mDeviceDataStatusObserver.size()
                        + "mDeviceDataStatusObserver : " + mDeviceDataStatusObserver);
        mLogUtility.info(PhoneHmiLogIds
                        .PHONE_CALLBACK_MANAGER_MODEL_NOTIFY_DEVICE_DATA_DEVICEDATA_STATUS_OBSERVER_SIZE,
                mDeviceDataStatusObserver.size());
        for (IDeviceDataStatusObserver deviceDataStatusObserver : mDeviceDataStatusObserver) {
            PhoneData phoneData = (PhoneData) hashMap.get(PhoneHmiConstants.KEY_DELETED_DEVICE_DETAILS);
            if (phoneData != null) {
                deviceDataStatusObserver.onDeviceDeletion(phoneData.getDeviceId(), phoneData.getLeastUsedDevice(),
                        phoneData.getDeviceData());
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Phone Data is null!!");
                mLogUtility.warn(PhoneHmiLogIds.PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_DEVICE_DELETE_PHONE_DATA_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update emergency/tow numbers.
     * @param hashMap : Collection of object contains emergency number.
     */
    private void notifyEmergencyNumbers(HashMap hashMap) {
        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_MODEL_NOTIFY_EMERGENCEY_NUMBERS_ENTRY);
        TraceLog.entryLog();
        if (hashMap != null && hashMap.get(PhoneHmiConstants.KEY_EMERGENCY_AND_TOW) != null) {
            List<String> emergencyNumber = (List<String>) hashMap.get(PhoneHmiConstants.KEY_EMERGENCY_AND_TOW);
            for (IContactsDataObserver contactsDataObserver : mContactsObserver) {
                if (emergencyNumber != null) {
                    contactsDataObserver.notifyEmergencyNumberChanged(emergencyNumber);
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                            "PhoneCallbackManagerModel_notifyEmergencyNumbers()_phoneData is null");
                    mLogUtility.warn(PhoneHmiLogIds
                            .PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_EMERGENCY_NUMBERS_PHONE_DATA_NULL);
                }
            }
            for (IRecentsDataObserver recentsDataObserver : mRecentsObserver) {
                //For updating EmergencyNumbers in RecentsModel
                if (emergencyNumber != null) {
                    recentsDataObserver.notifyEmergencyNumberChanged(emergencyNumber);
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                            "PhoneCallbackManagerModel_notifyEmergencyNumbers()_recentData is null");
                    mLogUtility.warn(PhoneHmiLogIds
                            .PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_EMERGENCY_NUMBERS_RECENT_DATA_NULL);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update pairing status to model.
     * @param hashMap : Collection of object contains pairing status.
     */
    private void notifyPairingStatus(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "PhoneCallbackManagerModel_notifyPairingStatus()_mPairingStatusObserverSize : "
                        + mPairingStatusObserver.size()
                        + "mPairingStatusObserver : " + mPairingStatusObserver);
        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_NOTIFY_PAIRING_STATUS, mPairingStatusObserver.size());
        for (IPairingStatusObserver pairingStatusObserver : mPairingStatusObserver) {
            PhoneData phoneData = (PhoneData) hashMap.get(PhoneHmiConstants.KEY_PAIRING_DATA);
            if (phoneData != null) {
                pairingStatusObserver.onPairingStatusChanged(
                        phoneData.getDeviceConnectionStatus(), phoneData.getDeviceData(),
                        false);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "PhoneCallbackManagerModel_notifyPairingStatus()_phoneData is null");
                mLogUtility.warn(PhoneHmiLogIds
                        .PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_PAIRING_STATUS_PHONE_DATA_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update SSP pairing request to model.
     * @param hashMap : Collection of object contains SSP pair-code.
     */
    private void notifySspPairingRequest(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "PhoneCallbackManagerModel_notifySspPairingRequest()_mPairingStatusObserver.size() : "
                        + mPairingStatusObserver.size()
                        + "mPairingStatusObserver : " + mPairingStatusObserver);
        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_NOTIFY_SSPPAIRING_REQUEST,
                mPairingStatusObserver.size());
        for (IPairingStatusObserver pairingStatusObserver : mPairingStatusObserver) {
            PhoneData phoneData = (PhoneData) hashMap.get(PhoneHmiConstants.KEY_CODE);
            if (phoneData != null) {
                pairingStatusObserver.onSspPairRequest(phoneData.getPairRequestCode(),
                        phoneData.getDeviceData());
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "PhoneCallbackManagerModel_notifySspPairingRequest()_phoneData is null");
                mLogUtility.warn(PhoneHmiLogIds
                        .PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_SS_PAIRING_STATUS_PHONE_DATA_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update call status changes to model.
     * @param hashMap : collection of object contains current call data
     */
    private void rebindSuccess(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        Integer boundService = (Integer) hashMap.get(PhoneHmiConstants.KEY_SERVICE_UNBIND_DATA);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "boundService: " + boundService);
        mLogUtility.info(PhoneHmiLogIds.PCBMM_REBIND_SUCCESS_VALUE, boundService);

        if (boundService == PhoneHmiConstants.SERVICE_BIND_PHONE) {
            for (ICallStatusObserver callStatusObserver : mCallStatusObserver) {
                callStatusObserver.rebindSuccessPhoneService();
            }
        }
        if (boundService == PhoneHmiConstants.SERVICE_BIND_DEVICE_MANAGER) {
            for (IDeviceDataStatusObserver deviceDataStatusObserver : mDeviceDataStatusObserver) {
                deviceDataStatusObserver.rebindSuccessDeviceManager();
            }
        }
        notifyRebindStatus();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update call status changes to model.
     * @param hashMap : collection of object contains current call data
     */
    private void notifyCallStatus(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "PhoneCallbackManagerModel_notifyCallStatus()_mCallStatusObserver.size() : "
                        + mCallStatusObserver.size()
                        + "mCallStatusObserver = " + mCallStatusObserver);

        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_NOTIFY_CALL_STATUS, mCallStatusObserver.size());
        for (ICallStatusObserver callStatusObserver : mCallStatusObserver) {
            List<CallData> callDataList =
                    (List<CallData>) hashMap.get(PhoneHmiConstants.KEY_CALL_STATUS_DATA);
            if (callDataList != null) {
                callStatusObserver.callStatusChanged(callDataList);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "callDataList is null");
                mLogUtility.warn(PhoneHmiLogIds
                        .PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_CALL_STATUS_CALL_DATA_LIST_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify call status when AA got disconnected.
     * @param callDataList : Contains the call detail list
     */
    public void notifyCallStatusForce(List<CallData> callDataList) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PH_DDM_NOTIFY_CALL_STATUS_FORCE);
        if (callDataList != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callDataList : "
                    + callDataList);
            for (ICallStatusObserver callStatusObserver : mCallStatusObserver) {
                callStatusObserver.callStatusChanged(callDataList);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "callDataList is null");
            mLogUtility.warn(PhoneHmiLogIds
                    .PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_CALL_STATUS_CALL_DATA_LIST_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     *  @brief Method used to update call duration to model.
     * @param hashMap : collection of object contains current call duration
     */
    private void notifyCallDuration(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "PhoneCallbackManagerModel_notifyCallDuration()_mCallStatusObserver.size() = "
                        + mCallStatusObserver.size()
                        + "mCallStatusObserver is : " + mCallStatusObserver);

        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_NOTIFY_CALL_DURATION, mCallStatusObserver.size());
        for (ICallStatusObserver callStatusObserver : mCallStatusObserver) {
            PhoneData phoneData = (PhoneData) hashMap
                    .get(PhoneHmiConstants.KEY_CALL_DURATION_DATA);
            if (phoneData != null) {
                callStatusObserver.callDurationChanged(phoneData.getCallId(),
                        phoneData.getCallDuration());
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "callDataDuration is null");
                mLogUtility.warn(PhoneHmiLogIds
                        .PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_CALL_DURATION_PHONE_DATA_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update call mute status to model.
     * @param hashMap : Collection of object contains call mute status
     */
    private void notifyCallMuteStatusChange(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "PhoneCallbackManagerModel_notifyCallMuteStatusChange()_mCallStatusObserver.size() : "
                        + mCallStatusObserver.size()
                        + "mCallStatusObserver : " + mCallStatusObserver);
        int micMuteStatus = (Integer) hashMap.get(PhoneHmiConstants.KEY_CALL_MUTE_DATA);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "Mic Mute status" + micMuteStatus);
        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_NOTIFY_CALL_MUTE_STATUS_CHANGE,
                new Integer[]{mCallStatusObserver.size(), micMuteStatus});
        for (ICallStatusObserver callStatusObserver : mCallStatusObserver) {
            callStatusObserver.callMuteStatusChanged(micMuteStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update connection status to model.
     * @param hashMap : Collection of object contains connection status
     */
    private void notifyDeviceDataStatusChange(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "PhoneCalllbackManagerModel_notifyDeviceDataStatusChange()_mDeviceDataStatusObserver.size() : "
                        + mDeviceDataStatusObserver.size()
                        + "mDeviceDataStatusObserver : " + mDeviceDataStatusObserver);
        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_NOTIFY_DEVICE_DATA_STATUS_CHANGE,
                mDeviceDataStatusObserver.size());
        DeviceData deviceData = (DeviceData) hashMap.get(PhoneHmiConstants.KEY_DEVICE_DATA);
        for (IDeviceDataStatusObserver deviceDataStatusObserver : mDeviceDataStatusObserver) {
            if (deviceData != null) {
                deviceDataStatusObserver.onDeviceDataStatusChanged(deviceData);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "PhoneCallbackManagerModel_notifyDeviceDataStatusChange()_DeviceData is null!!");
                mLogUtility.warn(PhoneHmiLogIds
                        .PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_DEVICE_DATA_STATUS_DEVICE_DATA_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update call transfer status change to model.
     * @param hashMap : Collection of object contains call transfer status
     */
    private void notifyCallTransferStatusChange(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "PhoneCallbackManagerModel_notifyCallTransferStatusChange()_mCallStatusObserver.size() : "
                        + mCallStatusObserver.size()
                        + "mCallStatusObserver : " + mCallStatusObserver);
        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_NOTIFY_CALL_TRANSFER_STATUS_CHANGE,
                mCallStatusObserver.size());
        for (ICallStatusObserver callStatusObserver : mCallStatusObserver) {
            PhoneData phoneData = (PhoneData) hashMap.get(
                    PhoneHmiConstants.KEY_CALL_TRANSFER_DATA);
            if (phoneData != null) {
                callStatusObserver.callAudioTransferStatusChanged(phoneData.getDeviceId(),
                        phoneData.getAudioState());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify service bind status.
     */
    private void notifyRebindStatus() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mInitServiceObserver.size() : " + mInitServiceObserver.size()
                        + "mInitServiceObserver : " + mInitServiceObserver);

        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_NOTIFY_BIND_STATUS, mInitServiceObserver.size());
        for (IPhoneModel.IInitializeFinished bindSuccessObserver : mInitServiceObserver) {
            bindSuccessObserver.onRebindSuccess();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify service bind status.
     */
    private void notifyBindStatus() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mInitServiceObserver.size() : " + mInitServiceObserver.size()
                        + "mInitServiceObserver : " + mInitServiceObserver);

        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_NOTIFY_BIND_STATUS, mInitServiceObserver.size());
        for (IPhoneModel.IInitializeFinished bindSuccessObserver : mInitServiceObserver) {
            bindSuccessObserver.onBindSuccess();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify paired device details change.
     */
    private void notifyPairedDeviceListChanged() {
        TraceLog.entryLog();
        //while paired list changed inform the phoneshortcut manager to update existing shortcuts.
        PhoneShortcutManager.getInstance().onPairedListChanged();
        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                "PhoneCallbackManagerModel_notifyPairedDeviceListChanged()_mPairingStatusObserver.size() = "
                        + mPairingStatusObserver.size()
                        + "mPairingStatusObserver : " + mPairingStatusObserver);
        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_PAIRED_DEVICE_LIST_CHANGED,
                mPairingStatusObserver.size());
        for (IPairingStatusObserver pairingStatusObserver : mPairingStatusObserver) {
            pairingStatusObserver.onPairedDeviceListChanged();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify Bluetooth Discovery Finished.
     * @param hashMap : Collection of object contains found device list.
     */
    private void notifyBluetoothDiscoveryFinished(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "PhoneCallbackManagerModel_notifyBluetoothDiscoveryFinished()_mPairingStatusObserver.size() is: "
                        + mPairingStatusObserver.size()
                        + "mPairingStatusObserver : " + mPairingStatusObserver);
        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_BLUETOOTH_DISCOVERY,
                mPairingStatusObserver.size());
        List<DeviceData> deviceDataList = (List<DeviceData>) hashMap
                .get(PhoneHmiConstants.KEY_FOUND_DEVICE_LIST);
        for (IPairingStatusObserver pairingStatusObserver : mPairingStatusObserver) {
            pairingStatusObserver.onBluetoothDiscoveryFinished(deviceDataList);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify Bluetooth device found.
     * @param hashMap : Collection of object contains found device list.
     */
    private void notifyBluetoothDiscoveryFound(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "PhoneCallbackManagerModel_notifyBluetoothDiscoveryFound()_mPairingStatusObserver.size() is= "
                        + mPairingStatusObserver.size()
                        + "mPairingStatusObserver : " + mPairingStatusObserver);
        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_BLUETOOTH_DISCOVERY,
                mPairingStatusObserver.size());
        List<DeviceData> deviceDataList = (List<DeviceData>) hashMap
                .get(PhoneHmiConstants.KEY_FOUND_DEVICE_LIST);
        for (IPairingStatusObserver pairingStatusObserver : mPairingStatusObserver) {
            pairingStatusObserver.onBluetoothDeviceFound(deviceDataList);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update global DND status change to model.
     * @param hashMap : Collection of object contains global DND status
     */
    private void notifyGlobalDndStatusChange(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mDndStatusObserver.size() : " + mDndStatusObserver.size()
                        + "mDndStatusObserver : " + mDndStatusObserver);

        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_GLOBAL_DND_STATUS_CHANGE, mDndStatusObserver.size());
        for (IDndStatusObserver dndStatusObserver : mDndStatusObserver) {
            PhoneData phoneData = (PhoneData) hashMap.get(PhoneHmiConstants.KEY_GLOBAL_DND_STATUS);
            if (phoneData != null) {
                dndStatusObserver.onGlobalDndStatusChange(phoneData.getGlobalDndStatus());
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "PhoneCallbackManagerModel_notifyGlobalDndStatusChange()_phoneData is null");
                mLogUtility.warn(PhoneHmiLogIds
                        .PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_GOBAL_DND_STATUS_CHANGED_PHONE_DATA_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update multi phone support status change to model.
     * @param hashMap : Collection of object contains multi phone support status
     */
    private void notifyMultiPhoneSupportChanged(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mMultiPhoneStatusObserver.size() : " + mMultiPhoneStatusObserver.size()
                        + "mMultiPhoneStatusObserver : " + mMultiPhoneStatusObserver);

        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_MULTIPHONE_SUPPORT_CHANGED,
                mMultiPhoneStatusObserver.size());
        for (IMultiPhoneStatusObserver multiPhoneStatusObserver : mMultiPhoneStatusObserver) {
            PhoneData phoneData = (PhoneData) hashMap.get(PhoneHmiConstants
                    .KEY_MULTI_PHONE_SUPPORT_STATUS);
            if (phoneData != null) {
                boolean status = phoneData.getMultiPhoneStatus();
                multiPhoneStatusObserver
                        .onMultiPhoneStatusChanged(status);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "PhoneCallbackManagerModel_notifyMultiPhoneSupprtChanged()_phoneData is null");
                mLogUtility.warn(PhoneHmiLogIds
                        .PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_MULTIPHONE_SUPPORT_CHANGED_PHONE_DATA_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update Audio gateway status change to model.
     * @param hashMap : Collection of object contains multi phone support status
     */
    private void notifyAudioGatewayStateChanged(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "PhoneCalllbackManagerModel_notifyAudioGateawayStateChanged()_mDeviceDataStatusObserver.size() : "
                        + mDeviceDataStatusObserver.size()
                        + "mDeviceDataStatusObserver : " + mDeviceDataStatusObserver);

        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_AUDIO_GATEWAY_STATE_CHANGED,
                mDeviceDataStatusObserver.size());
        DeviceData deviceData = (DeviceData) hashMap.get(PhoneHmiConstants.KEY_DEVICE_DETAILS);
        for (IDeviceDataStatusObserver deviceDataStatusObserver : mDeviceDataStatusObserver) {
            if (deviceData != null) {
                deviceDataStatusObserver.onAudioGatewayStateChanged(deviceData);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "PhoneCallbackManagerModel_notifyAudioGatewayStateChanged()_DeviceData is null!!");
                mLogUtility.warn(PhoneHmiLogIds
                        .PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_AUDIO_GATE_WAY_DEVICE_DATA_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update Active phone change.
     * @param hashMap : Object contains active phone device id.
     */
    private void notifyActivePhoneChanged(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "PhoneCalllbackManagerModel_notifyActivePhoneChanged()_mDeviceDataStatusObserver.size() : "
                        + mDeviceDataStatusObserver.size()
                        + "mDeviceDataStatusObserver : " + mDeviceDataStatusObserver);

        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_ACTIVE_PHONE_CHANGED, mDeviceDataStatusObserver.size());
        for (IDeviceDataStatusObserver deviceDataStatusObserver : mDeviceDataStatusObserver) {
            String deviceId = (String) hashMap.get(PhoneHmiConstants.KEY_DEVICE_ID);
            if (deviceId != null && deviceDataStatusObserver != null) {
                deviceDataStatusObserver.onActivePhoneChanged(deviceId);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Device Id is null!!");
                mLogUtility.warn(PhoneHmiLogIds
                        .PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_ACTIVE_PHONE_CHANGED_DEVICE_ID_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update favorite device list change to model.
     * @param hashMap : Collection of object contains favorite devices list
     */
    private void notifyFavoriteDeviceListChange(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mFavoriteStatusObserver.size() : " + mFavoriteStatusObserver.size()
                        + "mFavoriteStatusObserver : " + mFavoriteStatusObserver);

        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_FAVORITE_DEVICELIST_CHANGE,
                mFavoriteStatusObserver.size());
        for (IFavoriteStatusObserver favoriteStatusObserver : mFavoriteStatusObserver) {
            List<String> devicesList
                    = (List<String>) hashMap.get(PhoneHmiConstants.KEY_FAVORITE_DEVICE_LIST);
            if (devicesList != null) {
                favoriteStatusObserver.onFavoriteDeviceListChange(devicesList);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "devicesList is null");
                mLogUtility.warn(PhoneHmiLogIds
                        .PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_FAV_DEVICE_LIST_CHANGE_DEVICE_LIST_IS_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update sorted device list change to model.
     * @param hashMap : Collection of object contains sorted device list
     */
    private void notifySortedDeviceListChange(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mSortedDevicesListStatusObserver.size() : " + mSortedDevicesListStatusObserver.size()
                        + "mSortedDevicesListStatusObserver : " + mSortedDevicesListStatusObserver);

        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_SORTED_DEVICELIST_CHANGE,
                mSortedDevicesListStatusObserver.size());
        for (ISortedDeviceStatusObserver sortedDeviceStatusObserver
                : mSortedDevicesListStatusObserver) {
            List<String> devicesList
                    = (List<String>) hashMap.get(PhoneHmiConstants.KEY_SORTED_DEVICE_LIST);
            if (devicesList != null) {
                sortedDeviceStatusObserver.onSortedDeviceListChange(devicesList);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "devicesList is null");
                mLogUtility.warn(PhoneHmiLogIds
                        .PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_SORTED_DEVICE_LIST_CHANGE_DEVICE_LIST_IS_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying contacts list changed.
     * @param hashMap : Collection of object contains contacts list size and device id.
     */
    private void notifyContactsListChanged(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mContactsObserver.size() : " + mContactsObserver.size()
                        + "mContactsObserver : " + mContactsObserver);

        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_CONTACTS_LIST_CHANGE,
                mContactsObserver.size());
        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_CONTACTS_LIST_CHANGE_STRING,
                mContactsObserver.toString());
        for (IContactsDataObserver contactsDataObserver : mContactsObserver) {
            PhoneData phoneData = (PhoneData) hashMap.get(PhoneHmiConstants.KEY_CONTACTS_DATA);
            if (phoneData != null && contactsDataObserver != null) {
                contactsDataObserver.notifyContactsListChanged(phoneData.getDeviceId(),
                        phoneData.getContactsListSize());
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "PhoneCallbackManagerModel_notifyContactsListChanged()_phoneData is null");
                mLogUtility.warn(PhoneHmiLogIds
                        .PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_CONTACTS_LIST_CHANGED_PHONE_DATA_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying recents status changed.
     * @param hashMap : Collection of object contains recents list size and device id.
     */
    private void notifyRecentsListChanged(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mRecentsObserver.size() : " + mRecentsObserver.size()
                        + "mRecentsObserver : " + mRecentsObserver);

        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_RECENTS_LIST_CHANGE, mRecentsObserver.size());

        for (IRecentsDataObserver recentsDataObserver : mRecentsObserver) {
            PhoneData phoneData = (PhoneData) hashMap.get(PhoneHmiConstants.KEY_RECENTS_DATA);
            if (phoneData != null) {
                recentsDataObserver.notifyRecentsListChanged(phoneData.getDeviceId(),
                        phoneData.getRecentsListSize());
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "PhoneCallbackManagerModel_notifyRecentsListChanged()_phoneData is null");
                mLogUtility.warn(PhoneHmiLogIds
                        .PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_RECENT_LIST_CHANGED_PHONE_DATA_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify onAppStop status to HMI
     * @param hashMap : Which holds the status of onAppStop
     */
    private void notifyOnAppStopStatus(HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "notifyOnAppStopStatus");
        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_NOTIFY_ON_APP_STOP_STATUS,
                "notifyOnAppStopStatus");
        if (hashMap != null) {
            for (IServiceLifeCycleStatusObserver serviceLifeCycleStatusObserver : mServiceLifeCycleStatusObserver) {
                boolean stopStatus = (Boolean) hashMap.get(PhoneHmiConstants.KEY_ON_APP_STOP_STATUS);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onAppStop status: "
                        + stopStatus);
                serviceLifeCycleStatusObserver.onAppStopStatus(stopStatus);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "PhoneCallbackManagerModel_notifyOnAppStopStatus()_hashMap is null");
            mLogUtility.warn(PhoneHmiLogIds
                    .PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_ON_APP_STOP_STATUS_HASH_MAP_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method received when Voice Recognition status is changed
     * @param hashMap : Collection of object contains VR status
     */
    private void voiceRecognitionStatusChanged(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mVrStatusObserver.size() : " + mVrStatusObserver.size()
                        + "mVrStatusObserver : " + mVrStatusObserver);

        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_VOICE_RECOGNITION_STATUS_CHANGE,
                mVrStatusObserver.size());

        Integer vrStatus = (Integer) hashMap.get(PhoneHmiConstants.KEY_VOICE_RECOGNITION_STATUS);
        for (IVrStatusObserver vrStatusObserver : mVrStatusObserver) {
            if (vrStatus != null) {
                vrStatusObserver.voiceRecognitionStatusChanged(vrStatus);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "VR status is null");
                mLogUtility.warn(PhoneHmiLogIds
                        .PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_VOICE_REC_STATUS_CHANGED_VR_STATUS_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify "Add device" button state change
     * @param hashMap : HashMap which holds the value of "Add device" button state.
     */
    private void notifyAddDeviceButtonStateChanged(HashMap hashMap) {
        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_MODEL_NOTIFY_ADD_DEVICE_BUTTON_STATE_CHANGED_ENTRY);
        TraceLog.entryLog();
        if (hashMap != null) {
            for (IAddDeviceButtonStatusObserver iAddDeviceButtonStatusObserver : mAddDeviceButtonStatusObserver) {
                boolean enableStatus = (Boolean) hashMap.get(PhoneHmiConstants.KEY_ADD_DEVICE_BUTTON_STATE);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "AddDevice button state: "
                        + enableStatus);
                iAddDeviceButtonStatusObserver.onAddDeviceButtonStateChanged(enableStatus);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "PhoneCallbackManagerModel_notifyAddDeviceButtonStateChanged()_hashMap is null");
            mLogUtility.warn(PhoneHmiLogIds
                    .PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_ADD_DEVICE_BTN_STATE_CHANGED_HASH_MAP_NULL);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method used to update profile connection status change to model.
     * @param hashMap : Collection of object contains profile connection status and type of device
     */
    private void notifyProfileConnectionStatusChange(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "PhoneCalllbackManagerModel_notifyProfileConnectionStatusChange()_mDeviceDataStatusObserver.size():"
                        + mDeviceDataStatusObserver.size()
                        + "mDeviceDataStatusObserver:" + mDeviceDataStatusObserver);

        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_PROFILE_CONNECTION_STATUS_CHANGE,
                mDeviceDataStatusObserver.size());
        PhoneData phoneData = (PhoneData)
                hashMap.get(PhoneHmiConstants.KEY_PROFILE_CONNECTION_STATUS_CHANGED);
        if (phoneData != null) {
            mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_PROFILE_CONNECTION_STATUS_CHANGE_PHONEDATA,
                    new Integer[]{phoneData.getProfileType(), phoneData.getProfileStatus()});
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "phoneData.getProfileType() : "
                    + phoneData.getProfileType()
                    + "  PhoneData.getProfileStatus() : " + phoneData.getProfileStatus());
        }
        for (IDeviceDataStatusObserver deviceDataStatusObserver : mDeviceDataStatusObserver) {
            if (phoneData != null) {
                if (deviceDataStatusObserver != null) {
                    switch (phoneData.getProfileType()) {
                        case PhoneHmiConstants.KEY_HFP_PROFILE:
                            deviceDataStatusObserver.onHfpConnectionStatusChanged(phoneData
                                    .getDeviceId(), phoneData.getProfileStatus());

                            break;

                        case PhoneHmiConstants.KEY_PBAP_PROFILE:
                            deviceDataStatusObserver.onPbapConnectionStatusChanged(phoneData
                                    .getDeviceId(), phoneData.getProfileStatus());
                            break;

                        case PhoneHmiConstants.KEY_A2DP_PROFILE:
                            deviceDataStatusObserver.onA2dpConnectionStatusChanged(phoneData
                                    .getDeviceId(), phoneData.getProfileStatus());
                            break;

                        case PhoneHmiConstants.KEY_AVRCP_PROFILE:
                            deviceDataStatusObserver.onAvrcpConnectionStatusChanged(phoneData
                                    .getDeviceId(), phoneData.getProfileStatus());
                            break;

                        case PhoneHmiConstants.KEY_CAR_PLAY_PROFILE:
                        case PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE:
                        case PhoneHmiConstants.KEY_CAR_LIFE_PROFILE:
                            deviceDataStatusObserver.onProjectionConnectionStatusChanged(
                                    phoneData.getDeviceId(), phoneData.getProfileStatus(),
                                            phoneData.getProfileType());
                            break;

                        default:
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "unhandled profile type"
                                    + " : " + phoneData.getProfileType());

                            mLogUtility.info(PhoneHmiLogIds
                                    .PHONE_CALLBACK_MANAGER_UNHANDLED_PROFILE_TYPE, phoneData
                                    .getProfileType());

                            break;
                    }
                } else  {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                            "deviceDataStatusObserver null");
                    mLogUtility.warn(PhoneHmiLogIds
                            .PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_PROFILE_CONNECTION_STATUS_CHANGED_OBSERVER_NULL);
                }

            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "phoneData is null!!");
                mLogUtility.warn(PhoneHmiLogIds
                        .PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_PROFILE_CONNECTION_STATUS_CHANGED_PHONE_DATA_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify the supported profile list changed information to model.
     * @param hashMap : Collection of object contains supported profiles list information.
     */
    private void notifySupportedProfileListChange(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "PhoneCalllbackManagerModel_notifySupportedProfileListChange()_mDeviceDataStatusObserver.size() : "
                        + mDeviceDataStatusObserver.size()
                        + "mDeviceDataStatusObserver :  " + mDeviceDataStatusObserver);

        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_SUPPORTED_PROFILE_LIST_CHANGE,
                mDeviceDataStatusObserver.size());

        for (IDeviceDataStatusObserver deviceDataStatusObserver : mDeviceDataStatusObserver) {
            DeviceData deviceData = (DeviceData) hashMap.get(PhoneHmiConstants.KEY_DEVICE_DATA);
            if (deviceData != null) {
                deviceDataStatusObserver.onSupportedProfileListChanged(deviceData);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "PhoneCallbackManagerModel_notifySupportedProfileListChange()_DeviceData is null!!");
                mLogUtility.warn(PhoneHmiLogIds
                        .PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_SUPPORTED_PROFILE_LIST_CHANGED_DEVICE_DATA_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify the USB device attached information to model.
     * @param hashMap : Collection of object contains attached device information.
     */
    private void notifyUsbDeviceAttached(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mProjectionStatusObserver.size() : " + mProjectionStatusObserver.size()
                        + "mProjectionStatusObserver : " + mProjectionStatusObserver);

        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_USB_DEVICE_ATTACHED, mProjectionStatusObserver.size());

        for (IProjectionStatusObserver projectionStatusObserver : mProjectionStatusObserver) {
            DeviceData deviceData = (DeviceData) hashMap.get(PhoneHmiConstants.KEY_DEVICE_DATA);
            if (deviceData != null) {
                projectionStatusObserver.onUsbDeviceAttached(deviceData);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "PhoneCallbackManagerModel_notifyUsbDeviceAttached()_DeviceData is null!!");
                mLogUtility.warn(PhoneHmiLogIds
                        .PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_USB_DEVICE_ATTACHED_DEVICE_DATA_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify the USB device detached information to model.
     * @param hashMap : Collection of object contains attached device information.
     */
    private void notifyUsbDeviceDetached(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mProjectionStatusObserver.size() : " + mProjectionStatusObserver.size()
                        + "mProjectionStatusObserver : " + mProjectionStatusObserver);

        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_USB_DEVICE_DETACHED, mProjectionStatusObserver.size());

        for (IProjectionStatusObserver projectionStatusObserver : mProjectionStatusObserver) {
            DeviceData deviceData = (DeviceData) hashMap.get(PhoneHmiConstants.KEY_DEVICE_DATA);
            if (deviceData != null) {
                projectionStatusObserver.onUsbDeviceDetached(deviceData);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "PhoneCallbackManagerModel_notifyUsbDeviceDetached()_DeviceData is null!!");
                mLogUtility.warn(PhoneHmiLogIds
                        .PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_USB_DEVICE_DETTACHED_DEVICE_DATA_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update changes in favorite contacts .
     * @param hashMap : HashMap containing list of Favorite contacts.
     */
    private void notifyFavoriteContactsListChanged(HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mFavoriteContactsObserver.size() : " + mFavoriteContactsObserver.size()
                        + "mFavoriteContactsObserver : " + mFavoriteContactsObserver);

        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_FAVORITE_CONTACTS_LIST_CHANGED,
                mFavoriteContactsObserver.size());

        if (hashMap != null) {
            ArrayList<FavoriteContactData> favoritesList = (ArrayList<FavoriteContactData>)
                        hashMap.get(PhoneHmiConstants.KEY_FAVORITE_LIST_DATA);
            String deviceId = (String) hashMap.get(PhoneHmiConstants.KEY_DEVICE_ID);
            if (favoritesList != null) {
                for (IFavoritesChangeObserver favoritesChangeObserver : mFavoriteContactsObserver) {
                    favoritesChangeObserver.onFavoritesContactsChanged(deviceId, favoritesList);
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "PhoneCallbackManagerModel_notifyFavoriteContactsListChanged()_hashMap is null");
            mLogUtility.warn(PhoneHmiLogIds
                    .PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_FAV_CONTACT_LIST_CHANGED_HASH_MAP_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notifying search finished status.
     * @param hashMap : HashMap containing search result
     */
    private void notifySearchFinished(HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mContactsObserver.size() : " + mContactsObserver.size()
                        + "mContactsObserver : " + mContactsObserver);

        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_SEARCH_FINISHED, mContactsObserver.size());

        for (IContactsDataObserver contactsDataObserver : mContactsObserver) {
            PhoneData phoneData = (PhoneData) hashMap.get(PhoneHmiConstants.KEY_SEARCH_DATA);
            if (phoneData != null) {
                contactsDataObserver.notifySearchFinished(phoneData.getDeviceId(),
                        phoneData.getSearchText(), phoneData.getSearchResultCount(),
                        phoneData.getSearchType());
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "PhoneCallbackManagerModel_notifySearchFinished()_phoneData is null");
                mLogUtility.warn(PhoneHmiLogIds
                        .PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_SEARCH_FINISHED_PHONE_DATA_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update ERestriction State Change to model.
     * @param hashMap : Collection of object contains multi phone support status
     */
    private void notifyERestrictionStateChanged(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mDdStatusObserver.size() : " + mDdStatusObserver.size()
                        + "mDdStatusObserver : " + mDdStatusObserver);

        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_ERESTRICTION_STATE_CHANGED, mDdStatusObserver.size());

        int judgementType = (int) hashMap.get(PhoneHmiConstants.KEY_DD_TYPE);
        int restrictionState = (int) hashMap.get(PhoneHmiConstants.KEY_DD_STATUS);
        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Restriction type : "
                + judgementType + " state " + restrictionState);

        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_ERESTRICTION_STATE_CHANGED_PARAMS,
                new Integer[]{judgementType, restrictionState}, "Restriction type : "
                        + judgementType + " state " + restrictionState);
        for (IDdStatusObserver ddStatusObserver : mDdStatusObserver) {
            ddStatusObserver.onDdStateChanged(judgementType, restrictionState);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method received when tune knob browse enter is pressed.
     * @param hashMap : Collection of object containing browse enter status.
     */
    private void onTuneKnobBrowseEnter(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "PhoneCallbackManagerModel_onTuneKnobBrowseEnter()_mHardControlsObserver.size() : "
                        + mHardControlsObserver.size()
                        + "mHardControlsObserver : " + mHardControlsObserver);

        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_TUNE_KNOB_BROWSE_ENTER, mHardControlsObserver.size());

        for (IHardControlsObserver hardControlsObserver : mHardControlsObserver) {
            boolean isEnter = (boolean) hashMap.get(PhoneHmiConstants.KEY_KNOB_BROWSE_ENTER);
            if (isEnter) {
                hardControlsObserver.onBrowseEnter();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method received when tune knob is scrolled right.
     * @param hashMap : Collection of object contains scroll step size.
     */
    private void onTuneKnobScrollRight(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "PhoneCallbackManagerModel_onTuneKnobScrollRight()_mHardControlsObserver.size() = "
                        + mHardControlsObserver.size()
                        + "mHardControlsObserver = " + mHardControlsObserver);

        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_TUNE_KNOB_BROWSE_RIGHT, mHardControlsObserver.size());

        for (IHardControlsObserver hardControlsObserver : mHardControlsObserver) {
            int stepSize = (int) hashMap.get(PhoneHmiConstants.KEY_KNOB_SCROLL_RIGHT);
            hardControlsObserver.onScrollRight(stepSize);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method triggered when user profile get changed.
     * @param hashMap : Collection of object contains scroll step size.
     */
    private void notifyPersonalAccountChange(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mPersonalActObserver.size() : " + mPersonalActObserver.size()
                        + "mPersonalActObserver : " + mPersonalActObserver);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "length : "
                + mPersonalActObserver);

        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_PERSONAL_ACCOUNT_CHANGE, mPersonalActObserver.size());
        int updateStatus = (int) hashMap.get(PhoneHmiConstants.KEY_PERSONAL_ACT_UPDATE_STATUS);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "updateStatus : "
                + updateStatus);
        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_PERSONAL_ACCOUNT_CHANGE_STATUS, updateStatus,
                "updateStatus : " + updateStatus);
        for (IPersonalAccountObserver personalActStatusObserver : mPersonalActObserver) {
            personalActStatusObserver.onPersonalAccountStatusChanged(updateStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method received when tune knob is scrolled left.
     * @param hashMap : Collection of object contains scroll step size.
     */
    private void onTuneKnobScrollLeft(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "PhoneCallbackManagerModel_onTuneKnobScrollLeft()_mHardControlsObserver.size() is: "
                        + mHardControlsObserver.size()
                        + "mHardControlsObserver is: " + mHardControlsObserver);

        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_TUNE_KNOB_BROWSE_LEFT, mHardControlsObserver.size());

        for (IHardControlsObserver hardControlsObserver : mHardControlsObserver) {
            int stepSize = (int) hashMap.get(PhoneHmiConstants.KEY_KNOB_SCROLL_LEFT);
            hardControlsObserver.onScrollLeft(stepSize);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying recent list count as zero.
     * @param hashMap : Collection of object contains device id.
     */
    private void notifyZeroRecentList(@NonNull HashMap hashMap) {
        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_MODEL_NOTIFY_ZERO_RECENT_LIST_ENTRY);
        TraceLog.entryLog();
        for (IRecentsDataObserver recentsDataObserver : mRecentsObserver) {
            String deviceId = (String) hashMap.get(PhoneHmiConstants.KEY_DEVICE_ID);
            recentsDataObserver.notifyZeroRecentList(deviceId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify bluetooth capabilities change.
     * @param hashMap : HashMap holds device information
     */
    private void onBtDeviceCapabilitiesChanged(HashMap hashMap) {
        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_MODEL_ON_BT_DEVICE_CAPABILITIES_CHANGED_ENTRY);
        TraceLog.entryLog();
        if (hashMap != null) {
            for (IDeviceDataStatusObserver iDeviceDataStatusObserver : mDeviceDataStatusObserver) {
                String deviceId = (String) hashMap.get(PhoneHmiConstants.KEY_DEVICE_ID);
                if (deviceId != null) {
                    iDeviceDataStatusObserver.onBtDeviceCapabilitiesChanged(deviceId);
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                            "PhoneCallbackManagerModel_onBtDeviceCapabilities()_deviceId is null");
                    mLogUtility.warn(PhoneHmiLogIds
                            .PHONE_CALL_BACK_MNGER_MODEL_ON_BT_DEVICE_CAPABILITIES_DEVICE_ID_NULL);
                }
            }

        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "PhoneCallbackManagerModel_onBtDeviceCapabilitiesChanged()_hashMap is null");
            mLogUtility.warn(PhoneHmiLogIds
                    .PHONE_CALL_BACK_MNGER_MODEL_ON_BT_DEVICE_CAPABILITIES_HASH_MAP_IS_NULL);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify missed call count on dnd mode.
     * @param count : represents the missed call count.
     * @param deviceId : represents the device id.
     */
    public void notifyMissedCallCounterChanged(int count, String deviceId) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_MODEL_NOTIFY_MISSED_CALL_COUNTER_ENTRY);
        for (IMissedCallAlertObserver missedCallAlertObserver: mMissedCallAlertObserver) {
            if (deviceId != null && missedCallAlertObserver != null) {
                missedCallAlertObserver.notifyMissedCallCounterChanged(count, deviceId);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "PhoneCallbackManagerModel_notifyMissedCallCounterChanged()_deviceId is null");
                mLogUtility.warn(PhoneHmiLogIds
                        .PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_MISSED_CALL_COUNTER_CHANGED_DEVICE_ID_IS_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify the device dnd status.
     * @param dndStatus : represents the dnd status.
     * @param deviceId : represents the device id.
     */
    public void notifyDndStatusChanged(boolean dndStatus, String deviceId) {

        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_MODEL_DDSTATUS_CHANGED,
                mMissedCallAlertObserver.size());

        for (IMissedCallAlertObserver missedCallAlertObserver: mMissedCallAlertObserver) {
            if (deviceId != null  && missedCallAlertObserver != null) {
                missedCallAlertObserver.notifyDndStatusChanged(dndStatus, deviceId);
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "notifyDndStatusChanged");
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "PhoneCallbackManagerModel_notifyDndStatusChanged()_deviceId is null");
                mLogUtility.warn(PhoneHmiLogIds
                        .PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_DND_STATUS_CHANGED_DEVICE_ID_IS_NULL);
            }
        }
    }

    /**
     * @brief This method invoked when recent list change received from Phone service.
     */
    private void notifyCpRecentListChanged() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PCMM recent mcpDataChangeStatusObserver");
        mLogUtility.info(PhoneHmiLogIds.PCM_NOTIFY_CP_RECENT_CHANGED);
        for (ICpWidgetDataChangeObserver cpWidgetDataChangeObserver : mCpDataChangeStatusObserver) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "PCMM fav mCpDataChangeStatusObserver-" + mCpDataChangeStatusObserver);
            if (cpWidgetDataChangeObserver != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "PCMM notifyCpRecentListChanged");
                cpWidgetDataChangeObserver.notifyCpRecentListChanged();
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "PCMM recent mCpDataChangeStatusObserver: null");
            }

        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when favorite list change received from Phone service.
     */
    private void notifyCpFavoriteListChanged() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PCMM fav mCpDataChangeStatusObserver-:");
        mLogUtility.info(PhoneHmiLogIds.PCM_NOTIFY_CP_FAVORITE_CHANGED);
        for (ICpWidgetDataChangeObserver cpWidgetDataChangeObserver : mCpDataChangeStatusObserver) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "PCMM fav mCpDataChangeStatusobserver" + mCpDataChangeStatusObserver);
            if (cpWidgetDataChangeObserver != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PCMM notifyCpFavoriteListChanged");
                cpWidgetDataChangeObserver.notifyCpFavoriteListChanged();
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "PCMM fav mcpDataChangeStatusObserver null");
            }

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notify power status change.
     * @param hashMap : Hashmap which contains the changed power status.
     */
    private void notifyPowerStatusChange(@NonNull HashMap hashMap) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_CALLBACK_MANAGER_MODEL_NOTIFY_POWER_STATUS);
        for (IDeviceDataStatusObserver deviceDataStatusObserver : mDeviceDataStatusObserver) {
            Integer powerState = (Integer) hashMap.get(PhoneHmiConstants.KEY_POWER_STATE);
            deviceDataStatusObserver.onPowerStatusChanged(powerState);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify HeadUnit Name
     * @param hashMap : Collection of object contains the HeadUnit Name
     */
    private void notifyHeadUnitName(HashMap hashMap) {
        TraceLog.entryLog();
        if (hashMap != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "NHUN_mDeviceDataStatusObserver_Size: " + mDeviceDataStatusObserver.size());
            mLogUtility.info(PhoneHmiLogIds.PCMM_HEADUNIT_NAME_OBSERVER_SIZE,
                    mDeviceDataStatusObserver.size());
            for (IDeviceDataStatusObserver deviceDataStatusObserver : mDeviceDataStatusObserver) {
                String huName = (String) hashMap.get(PhoneHmiConstants.KEY_HU_NAME);
                deviceDataStatusObserver.notifyHeadUnitName(huName);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "HashMap is null:");
            mLogUtility.warn(PhoneHmiLogIds.DSEH_HU_NAME_HASHMAP_NULL);
        }
        TraceLog.exitLog();
    }
}
