/**
 * @file      DeviceDetailsPresenter.java
 * @brief     Presenter class which passes device details
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Karthika K S
 */

package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.RemoteException;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.phone.IConfigurationChangedListener;
import com.mitsubishielectric.ahu.app.phone.PhoneMainActivity;
import com.mitsubishielectric.ahu.app.phone.PhoneMenuBarSupport;
import com.mitsubishielectric.ahu.app.phone.common.HistoricalData;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.DeviceDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.IDeviceDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.IDeviceProfileDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.IFavoriteStatusChange;
import com.mitsubishielectric.ahu.app.phone.domain.model.IPhoneBookModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.IPhoneModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.IRecentsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.ListData;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBookModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.RecentsModel;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.DecideConnectionTypeHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.DeleteDataPopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.DisableChargeOnlyModePopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.DownloadDataPopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.NoPhoneConnectedPopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.ProjectionConnectionErrorPopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.ProjectionSwitchConnectionPopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.ReplaceConnectedDeviceHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.StartProjectionPopupHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.view.DeviceListFragment.IDeviceListViewListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.DeviceSettingsFragment;
import com.mitsubishielectric.ahu.app.phone.presentation.view.DndSettingsListFragment;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IBtStatusListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IConnectionStatusListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDeviceDetailsView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IFavoriteDeviceDetailsView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IProfileDetailsView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.ITopActivityChangeListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @brief This class is a presenter class used to pass device details to views.
 */
public class  DeviceDetailsPresenter implements IDeviceDetailsPresenter,
        IDeviceDetailsModel.IConnectionChange, IFavoriteStatusChange, IDeviceProfileDetailsModel,
        ExtPopupNotificationListener, IDeviceDetailsModel.IPersonalActStatusChange,
        ProjectionSwitchConnectionPopupHandler.ProjectionSwitchInterface,
        IDeviceDetailsModel.IActivePhoneChange {

    /**
     * Repeating message in tracelog
     */
    private static final String LOG_MSG_DEVICE_DETAILS_VIEW_IS_NULL = "DeviceDetailsView is null";
    private static final String LOG_MSG_INVALID_VALUE = "Invalid value:";
    private static final String LOG_MSG_DEVICE_DATA_NULL = "deviceData is null";
    private static final String LOG_MSG_TIMER_NULL = "mEndlessProgressTimeHandler or mPairingRunnable is null";
    private static final String LOG_MSG_DEVICE_DETAILS_MODEL_NULL = "mDeviceDetailsModel is null";
    private static final String LOG_MSG_IS_PAIRING = "isPairing : ";
    private static final String LOG_MSG_DEVICES_NULL = "devices is null";
    private static final String LOG_MSG_A2DP_SUPPPORTED = "A2DP supported";
    private static final String LOG_MSG_DEVICE_ID = "deviceId : ";
    private static final String LOG_MSG_DEVICE_SETTINGS_VIEW_IS_NULL = "IDeviceSettingsView is null!";

    /**
     * Variable to denote phone broadcast action.
     */
    private static final String PHONE_BROADCAST_ACTION = "com.mitsubishielectric.ahu.app.phone";

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
    /**
     * DeviceDetailsPresenter instance
     */
    private static IDeviceDetailsPresenter sInstance;

    /**
     * DeviceDetailsModel instance
     */
    private final IDeviceDetailsModel mDeviceDetailsModel;

    /**
     * Instance of IBtStatusListener.
     */
    private  IBtStatusListener mBtStatusListener;

    /**
     * Stores the SSP pair code.
     */
    private int mSspPairCode;

    /**
     * Stores the Timer started status.
     */
    private boolean mIsTimerStarted = false;

    /**
     * Variable for ScreenId.
     */
    private int mScreenId = PhoneHmiConstants.INVALID_TYPE;

    /**
     * Stores the Timer complete status.
     */
    private boolean mIsTimerComplete = false;

    /**
     * boolean variable to SWE event status
     */
    private boolean mIsSweEvent = false;

    /**
     * Stores the pairing success status.
     */
    private boolean mIsPairingSuccess = false;

    /**
     * Stores the received status of supported profiles list .
     */
    private boolean mIsSupportedProfilesReceived;

    /**
     * Variable that holds the Max. Paired device popup show status
     */
    private boolean mMaxPairStatus = false;

    /**
     * Variable that holds the Max. Paired device newly added deviceId
     */
    private String mNewDeviceId;

    /**
     * Variable that holds the Max. Paired device wired/wireless details
     */
    private boolean mIsWired;

    /**
     * Time handler for pairing progress
     */
    private Handler mProgressTimeHandler;

    /**
     * Time handler for pairing progress
     */
    private Handler mEndlessProgressTimeHandler;

    /**
     * Runnable instance to implement the progress complete using handler
     */
    private Runnable mRunnable;

    /**
     * Instance of DeviceData
     */
    private DeviceData mDeviceDataForProjectionSwitchPopup;

    /**
     * Runnable instance to implement the pairing progress handler
     */
    private Runnable mPairingRunnable;

    /**
     * Stores the pairing progress status.
     */
    private boolean mPairingProgressCompleteStatus;

    /**
     * List of IDeviceDetailsView
     */
    private final CopyOnWriteArrayList<IDeviceDetailsView> mDeviceDetailsView;

    /**
     * List of IFavoriteDeviceDetailsView
     */
    private final List<IFavoriteDeviceDetailsView> mFavoriteDeviceDetailsView;

    /**
     * List of IProfileDetailsView
     */
    private final List<IProfileDetailsView> mProfileDetailsView;

    /**
     * List of IConnectionStatusListener.
     */
    private CopyOnWriteArrayList<IConnectionStatusListener> mConnectionStatusListener;

    /**
     * Variable for keeping receipt id of currenly showing popup
     */
    private int mReceiptId;

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Variable to check popup is active or not
     */
    private boolean mIsPopupActive = false;

    /**
     * PhoneBookModel instance
     */
    private final IPhoneBookModel mPhoneBookModel;

    /**
     * RecenetsModel instance
     */
    private final IRecentsModel mRecentsModel;

    /**
     * Instance of IDeviceListViewListener.
     */
    private IDeviceListViewListener mDeviceListViewListener = null;
    /**
     * DeviceSettingsFragment instance
     */
    private DeviceSettingsFragment mDeviceSettingsInstance;

    /**
     * DndSettingsListFragment instance
     */
    private DndSettingsListFragment mDndSettingsInstance;

    /**
     * variable to denote DeviceListFragment show status
     */
    private boolean mIsDeviceListShowing = false;

    /**
     * Variable to denote Pairing progress status.
     */
    private boolean mPairingProgressShowStatus;

    /**
     * Stores the start projection popup show status.
     */
    private boolean mIsStartProjectionNeedToShow = true;

    /**
     * DriverDistractionPresenter instance.
     */
    private IDriverDistractionPresenter mDriverDistractionPresenter;

    /**
     * Instance of ProjectionSwitchConnectionPopupHandler.
     */
    private ProjectionSwitchConnectionPopupHandler mProjectionSwitchConnectionHandler;

    /**
     * Variable for keeping receipt number of Start Projection popup
     */
    private int mReceiptNumber;

    /**
     * Set store device id of download data popup show status.
     */
    private Set<String> mDownloadDataPopupShowStatus = new HashSet<>();

    /**
     * Variable to check whether reset auto-connection is required or not
     */
    private boolean mResetAutoConnection = false;

    /**
     * Variable to keep module switch package
     */
    private String mModuleSwitchPackage = null;

    /**
     * Variable to keep last package name of top activity
     */
    private String mLastPackageNameOfTopActivity = null;

    /**
     * Variable used to get top activity.
     */
    private String mTopActivity = PhoneHmiConstants.EMPTY_SPACE;

    /**
     * List of ITopActivityChangeListener
     */
    private final CopyOnWriteArrayList<ITopActivityChangeListener> mTopActivityChangeListener;

    /**
     * List of IConfigurationChangedListener
     */
    private final CopyOnWriteArrayList<IConfigurationChangedListener> mConfigurationChangedListeners;

    /**
     * @brief Constructor used to set deviceDetails presenter object.
     */
    private DeviceDetailsPresenter() {
        mDeviceDetailsView = new CopyOnWriteArrayList<>();
        mFavoriteDeviceDetailsView = new ArrayList<>();
        mProfileDetailsView = new ArrayList<>();
        mTopActivityChangeListener = new CopyOnWriteArrayList<>();
        mConnectionStatusListener = new CopyOnWriteArrayList<>();
        mDeviceDetailsModel = DeviceDetailsModel.getInstance();
        setListener();
        mPhoneBookModel = PhoneBookModel.getInstance();
        mRecentsModel = RecentsModel.getInstance(mContext);
        mConfigurationChangedListeners = new CopyOnWriteArrayList<>();

        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
    }

    /**
     * @brief Method used to set listener.
     */
    private void setListener() {
        TraceLog.entryLog();
        mDeviceDetailsModel.setConnectionChangeListener(this);
        mDeviceDetailsModel.setActivePhoneChangeListener(this);
        mDeviceDetailsModel.addFavoriteDeviceChangedListener(this);
        mDeviceDetailsModel.addProfileStatusChangedListener(this);
        mDeviceDetailsModel.setPersonalActStatusChangeListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief  To get the instance of DeviceDetailsPresenter.
     * @return IDeviceDetailsPresenter : DeviceDetailsPresenter instance.
     */
    public static synchronized IDeviceDetailsPresenter getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new DeviceDetailsPresenter();
        } else {
            //do nothing
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method used to check the device connection status.
     * @return status : False if any device is in connecting or disconnecting state else returns
     *         true.
     */
    @Override
    public boolean isNotIntermediateConnectionStatusForAnyDevice() {
        TraceLog.entryLog();
        boolean status = mDeviceDetailsModel.isNotIntermediateConnectionStatusForAnyDevice();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Profile status" + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief The function is to add the view.
     * @param deviceDetailsView : Devices details view class reference with device details
     *                            interface.
     */
    @Override
    public void addView(IDeviceDetailsView deviceDetailsView) {
        TraceLog.entryLog();
        /* Fix for CACDF-111986 */
        if (deviceDetailsView != null && !mDeviceDetailsView.contains(deviceDetailsView)) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, deviceDetailsView.toString());
            sLogUtility.info(PhoneHmiLogIds.PH_DDP_ADD_VIEW, deviceDetailsView.toString());
            mDeviceDetailsView.add(deviceDetailsView); /* Fix for CACDF-111986 */
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_VIEW_IS_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DDP_AV_DVC_DETAILS_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is to add the favorite interface view.
     * @param favoriteDeviceDetailsView : Devices details view class reference
     *                                   with device favorite interface
     */
    @Override
    public void addFavoriteDeviceView(IFavoriteDeviceDetailsView favoriteDeviceDetailsView) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_ADD_FAV_DEVICE_VIEW);
        if (favoriteDeviceDetailsView != null) {
            mFavoriteDeviceDetailsView.add(favoriteDeviceDetailsView);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_VIEW_IS_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DDP_AFDV_DVC_DETAILS_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is to add the view.
     * @param profileDetailsView : Profile details view class reference
     */
    @Override
    public void addProfileDeviceView(IProfileDetailsView profileDetailsView) {
        TraceLog.entryLog();
        /* Fix for 111986 */
        if (profileDetailsView != null && !mProfileDetailsView.contains(profileDetailsView)) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, profileDetailsView.toString());
            sLogUtility.info(PhoneHmiLogIds.PH_DDP_ADD_PROFILE_DEVICE_VIEW,
                    profileDetailsView.toString()); /* Fix for 111986 */
            mProfileDetailsView.add(profileDetailsView);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Profile details is null");
            sLogUtility.warn(PhoneHmiLogIds.DDP_APDV_PROFILE_DETAILS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is to remove the view.
     * @param profileDetailsView : Profile details view class reference
     */
    @Override
    public void removeProfileDeviceView(IProfileDetailsView profileDetailsView) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_REMOVE_PROFILE_DEVICE_VIEW);
        if (profileDetailsView != null) {
            mProfileDetailsView.remove(profileDetailsView);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Profile details is null");
            sLogUtility.warn(PhoneHmiLogIds.DDP_RPDV_PROFILE_DETAILS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is to remove the view.
     * @param deviceDetailsView : Device details view class interface object to be removed.
     */
    @Override
    public void removeView(IDeviceDetailsView deviceDetailsView) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_REMOVE_VIEW);
        if (deviceDetailsView != null) {
            mDeviceDetailsView.remove(deviceDetailsView);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_VIEW_IS_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DDP_RV_DVC_DETAILS_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is to remove the favorite device interface view.
     * @param favoriteDeviceDetailsView : Favorite device view class interface object to be removed.
     */
    @Override
    public void removeFavoriteDeviceView(IFavoriteDeviceDetailsView favoriteDeviceDetailsView) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_REMOVE_FAV_DEVICE_VIEW);
        if (favoriteDeviceDetailsView != null) {
            mFavoriteDeviceDetailsView.remove(favoriteDeviceDetailsView);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_VIEW_IS_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DDP_RFDV_DVC_DETAILS_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to get paired device list.
     * @return List&lt;DeviceData&gt; : Returns the paired device list.
     */
    @Override
    public List<DeviceData> getPairedDeviceList() {
        return mDeviceDetailsModel.getPairedDeviceList();
    }

    /**
     * @brief Overridden function used to switch to device discovery mode screen.
     */
    @Override
    public void startDiscoveryMode() {
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_START_DISCOVERY_MODE);
        mDeviceDetailsModel.startDiscoveryMode();
    }

    /**
     * @brief Overridden function used start device search
     */
    @Override
    public void startDeviceSearch(Context context) {
        TraceLog.entryLog();
        mDeviceDetailsModel.startDeviceSearch();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "startDeviceSearch");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to create bond to the device.
     * @param deviceId : Device id of the device
     */
    @Override
    public void createBond(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(PhoneHmiConstants.TAG, "deviceId - " + deviceId);
        mDeviceDetailsModel.createBond(deviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for show popup For Disable COM
     * @param context : Instance of DeviceData.
     * @param deviceData : Instance of DeviceData.
     * @param functionType : Represents function type.
     */
    @Override
    public void showPopupForDisableCom(Context context, DeviceData deviceData, int functionType) {
        TraceLog.entryLog();
        mContext = context;
        DisableChargeOnlyModePopupHandler disableChargeOnlyModePopupHandler =
                new DisableChargeOnlyModePopupHandler(context,
                this, deviceData, functionType);
        mReceiptId = disableChargeOnlyModePopupHandler.showPopup(null);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "DisableCOM popup: Receipt No - " + mReceiptId);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_SHOW_POPUP_DISABLE_COM_RECEIPT_ID,
                mReceiptId, "DisableCOM popup: Receipt No -" + mReceiptId);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used cancel discovery
     */
    @Override
    public void cancelDiscovery() {
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_CANCEL_DISCOVERY);
        mDeviceDetailsModel.cancelDiscovery(true);
    }

    /**
     * @brief Function used to close current popup
     */
    @Override
    public void closeCurrentPopup() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function to switch to device manager home screen after pairing
     *        success or failure
     * @param requestAutoConnection : boolean to request autoconnection
     */
    @Override
    public void stopDiscoveryMode(boolean requestAutoConnection) {
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_STOP_DISCOVERY, requestAutoConnection);
        mDeviceDetailsModel.stopDiscoveryMode(requestAutoConnection);
    }

    /**
     * @brief Overridden function used to enable the discovery mode of device.
     */
    @Override
    public void enableDiscoveryMode() {
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_ENABLE_DISCOVERY_MODE);
        mDeviceDetailsModel.enableDiscoveryMode();
    }

    /**
     * @brief Overridden function used to disable the discovery mode of device.
     * @param requestAutoConnection : boolean to request autoconnection
     */
    @Override
    public void disableDiscoveryMode(boolean requestAutoConnection) {
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_DISABLE_DISCOVERY_MODE, requestAutoConnection);
        mDeviceDetailsModel.disableDiscoveryMode(requestAutoConnection);
    }

    /**
     * @brief Overridden function used to add listener from connected device.
     */
    @Override
    public void addListener() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_ADD_LISTENER);
        mDeviceDetailsModel.addListener();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to remove listener from connected device.
     */
    @Override
    public void removeListener() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_REMOVE_LISTENER);
        mDeviceDetailsModel.removeListener();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to send SSP pairing request accept status.
     */
    @Override
    public void pairingSspAccept() {
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_PAIRING_SSP_ACCEPT);
        mDeviceDetailsModel.pairingSspAccept();
    }

    /**
     * @brief Overridden function used to resetBindRequest status.
     */
    @Override
    public void resetBindRequestStatus() {
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_RESET_BIND_REQUEST_STATUS);
        mDeviceDetailsModel.resetBindRequestStatus();
    }

    /**
     * @brief Overridden function used to send SSP pairing request reject status.
     */
    @Override
    public void pairingSspReject() {
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_PAIRING_SSP_REJECT);
        mDeviceDetailsModel.pairingSspReject();
    }

    /**
     * @brief Overridden method used to notify pairing success status.
     */
    @Override
    public void paringSuccess() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_PAIRING_SUCCESS);
        onChangeScreen(PhoneHmiConstants.SCREEN_ID_DEFAULT_KEYPAD_TAB);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method used to change setting screen.
     */
    @Override
    public void changeScreen(int screenId) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_CHANGE_SCREEN, screenId);
        onChangeScreen(screenId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set Active phone.
     * @param deviceId : Device Address.
     */
    @Override
    public void setActivePhone(String deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_SET_ACTIVE_PHONE, deviceId);
        mDeviceDetailsModel.setActivePhone(deviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get Active phone.
     * @return string : Device Address.
     */
    public String getActivePhone() {
        TraceLog.entryLog();
        String deviceId = mDeviceDetailsModel.getActivePhone();
        TraceLog.exitLog();
        return deviceId;
    }

    /**
     * @brief Function used to get TBM Ecall status.
     * @return int : TBM call status
     */
    @Override
    public int getTbmCallStatus() {
        return mDeviceDetailsModel.getTbmCallStatus();
    }

    /**
     * @brief Function used to get TBM Ecall type.
     * @return int : TBM call type
     */
    @Override
    public int getTbmCallType() {
        return mDeviceDetailsModel.getTbmCallType();
    }

    /**
     * @brief Method used to set Start Projection need to show status.
     * @param isStartProjectionNeedToShow : Contains the Start Projection need to show status.
     */
    @Override
    public void setStartProjectionNeedToShowStatus(boolean isStartProjectionNeedToShow) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_SET_START_PROJECTION_POPUP_STATUS,
                isStartProjectionNeedToShow);
        mIsStartProjectionNeedToShow = isStartProjectionNeedToShow;
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get Start Projection need to show status.
     * @return boolean : Contains the Start Projection need to show status.
     */
    public boolean getStartProjectionNeedToShowStatus() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_GET_START_PROJECTION_POPUP_STATUS,
                mIsStartProjectionNeedToShow);
        TraceLog.exitLog();
        return mIsStartProjectionNeedToShow;
    }

    /**
     * @brief This method is used get the connection status of device.
     * @param deviceId : Device id of connected device.
     * @return DeviceData : Device details
     */
    @Override
    public DeviceData getDeviceConnectionStatus(String deviceId) {
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_GET_DEVICE_CONNECTION_STATUS, deviceId);
        TraceLog.entryLog();
        DeviceData deviceData = mDeviceDetailsModel.getDeviceConnectionStatus(deviceId);
        TraceLog.exitLog();
        return deviceData;
    }

    /**
     * @brief This method is used get the connected device in sorted order.
     * @param profileType : Type of connected profile
     * @return List&lt;String&gt; : Sorted device list
     */
    @Override
    public List<String> getSortedConnectedDevices(int profileType) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_GET_SORTED_CONNECTED_PROFILE, profileType);
        TraceLog.exitLog();
        return mDeviceDetailsModel.getSortedConnectedDevices(profileType);
    }

    /**
     * @brief This method is used get the paired devices list.
     * @return Map&lt;String, DeviceData&gt; : Contains the paired devices map.
     */
    @NonNull
    @Override
    public Map<String, DeviceData> getPairedDevicesListMap() {
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_GET_PAIRED_DEVICE_LIST_MAP);
        return mDeviceDetailsModel.getPairedDevicesListMap();
    }

    /**
     * @brief Function used to notify the screen change status.
     * @param screenId : Fragment screen Id
     */
    private void onChangeScreen(int screenId) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_ON_CHANGE_SCREEN, screenId);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onChangeScreen screenId = [" + screenId + "]");
        if (screenId == PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE) {
            mDeviceDetailsModel.setDevicePairStatus(false);
        }
        Iterator<IDeviceDetailsView> iterator = mDeviceDetailsView.iterator();
        while (iterator.hasNext()) {
            IDeviceDetailsView deviceDetailsView = iterator.next();
            if (deviceDetailsView != null) {
                deviceDetailsView.onChangeScreen(screenId);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.DDP_OCS_DVC_DETAILS_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to notifyStatus screen change to favorite page.
     */
    @Override
    public void makePhoneAsFavoriteScreen() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.DDP_MAKE_PHONE_AS_FAVORITE);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "makePhoneAsFavoriteScreen");
        onChangeScreen(PhoneHmiConstants.SCREEN_ID_MAKE_PHONE_AS_FAVORITE_PAGE);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to notify current state value.
     * @param currentState : To identify the current state is ssp pairing cancel or not
     */
    @Override
    public void setCurrentState(boolean currentState) {
        mDeviceDetailsModel.setCurrentState(currentState);
    }


    /**
     * @brief Method used to keep the lastviewed screen id.
     * @param lastViewedScreenId : Lastviewed screen id.
     */
    @Override
    public void setLastViewedScreen(int lastViewedScreenId) {
        mDeviceDetailsModel.setLastViewedScreen(lastViewedScreenId);
    }

    /**
     * @brief Method used to get the lastviewed screen id.
     * @return int : return lastviewed screen id.
     */
    @Override
    public int getLastViewedScreen() {
        return mDeviceDetailsModel.getLastViewedScreen();
    }

    /**
     * @brief Overridden function used to get head unit device Name.
     * @return String : Head unit device name.
     */
    @Override
    public String getHeadUnitDeviceName() {
        return mDeviceDetailsModel.getHeadUnitDeviceName();
    }

    /**
     * @brief Overridden function used to get the SSP pair code.
     * @return int SSP pair code.
     */
    @Override
    public int getSspPairCode() {
        return mSspPairCode;
    }

    /**
     * @brief Overridden function used to stop pairing of device.
     * @param requestAutoConnection : boolean to request autoconnection
     */
    @Override
    public void stopPairing(boolean requestAutoConnection) {
        //CACADF-66160 : if user cancel pairing, then pairing progress should be cleared.
        mPairingProgressShowStatus = false;
        mPairingProgressCompleteStatus = true;
        mDeviceDetailsModel.stopPairing(requestAutoConnection);
    }

    /**
     * @brief Overridden function used to get the paired device name.
     * @return String : paired device name.
     */
    @Override
    public String getPairedDeviceName() {
        return mDeviceDetailsModel.getPairedDeviceName();
    }

    /**
     * @brief Overridden function used to get the current paired device details.
     * @return DeviceData : paired device data.
     */
    @Override
    public DeviceData getCurrentPairedDeviceData() {
        return mDeviceDetailsModel.getCurrentPairedDeviceData();
    }

    /**
     * @brief Overridden function used to notify DeviceDetailsFragment on discovery mode changes.
     *        If device discovery mode enabled then screen switch to Discovery Page.
     *        If device discovery mode not enabled and paired phone list is available then switch to add
     *        device Page.
     *        Otherwise screen switch to No Phone Paired Page.
     * @param discoveryStatus : Device discovery status.
     */
    @Override
    public void onDiscoveryModeChanged(boolean discoveryStatus) {
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_ON_DISCOVERY_MODE_CHANGED, discoveryStatus);
        if (discoveryStatus) {
            onChangeScreen(PhoneHmiConstants.SCREEN_ID_DISCOVERY_PAGE);
        } else if (mDeviceDetailsModel != null && mDeviceDetailsModel
                .getPairedDeviceList() != null) {
            onChangeScreen(PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE);
        } else {
            onChangeScreen(PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE);
        }
    }

    /**
     * @brief Overridden function used to notify DeviceDetailsFragment on pairing status update.
     * @param status : Device pairing status.
     */
    @Override
    public void onPairingStatusChanged(int status) {
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_ON_PAIRING_STATUS_CHANGED, status);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onPairingStatusChanged_status : "
                + status);

        switch (status) {
            case PhoneConstants.IN_PROGRESS:
                setStartProjectionNeedToShowStatus(false);
                switchToPairingProgressScreen();
                mDeviceDetailsModel.setDevicePairStatus(true);
                mPairingProgressShowStatus = true;
                break;

            case PhoneConstants.FAILURE:
                setStartProjectionNeedToShowStatus(true);
                mDeviceDetailsModel.setDevicePairStatus(false);
                switchToPairingFailureScreen();
                mPairingProgressShowStatus = false;
                break;

            case PhoneConstants.SUCCESS:
                mDeviceDetailsModel.setDevicePairStatus(false);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mPairingProgressShowStatus : "
                        + mPairingProgressShowStatus);
                sLogUtility.info(PhoneHmiLogIds.PH_DDP_ON_PAIRING_STATUS_CHANGED_PAIRING_PROGRESS_STATUS,
                        mPairingProgressShowStatus);
                if (mPairingProgressShowStatus) {
                    mIsPairingSuccess = true;
                    onPairingSuccess();
                }
                mPairingProgressShowStatus = false;
                break;

            default:
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_INVALID_VALUE + status);
                sLogUtility.warn(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_ON_PAIRING_STATUS_CHANGED_INVALID_STATUS,
                        "invalid Status");
                break;
        }
    }

    /**
     * @brief Method to Check whether favourite screen needs to be displayed based on the favorite device count and
     *        supporting projection list of current paired device.
     * @param isFromProjectionEnablePopupOk : true if it is called from Projection enable popup OK button click
     */
    @Override
    public void handleMakeFavouriteScreen(boolean isFromProjectionEnablePopupOk) {
        TraceLog.entryLog();
        int favoriteDeviceCount = mDeviceDetailsModel.getFavoriteDeviceCount();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "favourite count = " + favoriteDeviceCount
                + " isFromProjectionEnablePopupOk " + isFromProjectionEnablePopupOk);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_HANDLE_MAKE_FAVOURITE_SCREEN_DEVICE_COUNT,
                new Integer[]{favoriteDeviceCount, isFromProjectionEnablePopupOk
                        ? PhoneHmiConstants.CONSTANT_ONE : PhoneHmiConstants.CONSTANT_ZERO});
        if (favoriteDeviceCount == PhoneHmiConstants.LIST_SIZE_ZERO) {
            // no favourite. make connected phone fav 1
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "no favourite. make connected phone fav 1");
            makeFavourite(PhoneHmiConstants.FAVOURITE_DEVICE_ONE, isFromProjectionEnablePopupOk);
        } else if (isFromProjectionEnablePopupOk
                && favoriteDeviceCount == PhoneHmiConstants.FAVOURITE_DEVICE_ONE) {
            // If Projection enable popup "OK" button clicked and favourite device count is 1
            // then make device as Favourite 2 without showing 'Make Favorite' popup
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "handleMakeFavouriteScreen fav count is 1");
            makeFavourite(PhoneHmiConstants.FAVOURITE_DEVICE_TWO, isFromProjectionEnablePopupOk);
        } else if (!isFromProjectionEnablePopupOk) {
            // Show 'Make Favorite' popup only if Projection enable popup "OK" button not clicked
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "handleMakeFavouriteScreen show fav popup");
            makePhoneAsFavoriteScreen();
        } else {
            // Do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to switch to pairing progress screen.
     */
    private void switchToPairingProgressScreen() {
        TraceLog.entryLog();
        mIsPairingSuccess = false;
        mIsSupportedProfilesReceived = false;
        mPairingProgressCompleteStatus = false;
        onChangeScreen(PhoneHmiConstants.SCREEN_ID_PAIRING_PROGRESS_PAGE);

        mEndlessProgressTimeHandler = new Handler();
        mPairingRunnable = new EndLessPairingTimeOut();
        mEndlessProgressTimeHandler.postDelayed(mPairingRunnable,
                PhoneHmiConstants.ENDLESS_PAIRING_TIMEOUT);

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to switch to pairing success screen.
     */
    private void onPairingSuccess() {
        TraceLog.entryLog();
        mPairingProgressCompleteStatus = true;
        if (mEndlessProgressTimeHandler != null && mPairingRunnable != null) {
            mEndlessProgressTimeHandler.removeCallbacks(mPairingRunnable);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_TIMER_NULL);
            sLogUtility.warn(PhoneHmiLogIds
                    .DDP_OPS_MENDLESS_PRGRSS_TIME_HNDLR_OR_MPAIRING_RNNBL_NULL);
        }

        //CACDF-13299 to refresh the paired device list.
        updateDeviceList();
        // Variable mIsPairing used to identify whether supportedProfileChanged is received
        // from pairing progress or not.
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mIsPairingSuccess : " + mIsPairingSuccess
                        + "  mIsSupportedProfilesReceived : " + mIsSupportedProfilesReceived
                        + " mIsTimerStarted : " + mIsTimerStarted);


        sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_ON_PAIRING_SUCCESS_IS_PAIRING_SUCCESS,
                mIsPairingSuccess, " mIsPairingSuccess" + mIsPairingSuccess);



        sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_ON_PAIRING_SUCCESS_IS_TIMER_STARTED,
                mIsTimerStarted, " mIsTimerStarted" + mIsTimerStarted);


        if (mIsPairingSuccess && !mIsTimerStarted) {
            mIsTimerStarted = true;
            mIsTimerComplete = false;
            mProgressTimeHandler = new Handler();
            mRunnable = new PairingProgressTimeOut();
            mProgressTimeHandler.postDelayed(mRunnable, PhoneHmiConstants.PAIRING_PROGRESS_TIMEOUT);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mIsPairingSuccess : " + mIsPairingSuccess
                        + "  mIsSupportedProfilesReceived : " + mIsSupportedProfilesReceived
                        + " mIsTimerComplete : " + mIsTimerComplete);

        sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_ON_PAIRING_SUCCESS_IS_TIMER_COMPLETED,
                mIsTimerComplete, " mIsTimerComplete" + mIsTimerComplete);
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_ON_PAIRING_SUCCESS_IS_SUPPORTING_PROFILE_RECEIVED,
                mIsSupportedProfilesReceived);

        if (mIsPairingSuccess && (mIsSupportedProfilesReceived || mIsTimerComplete)) {
            // Reset all variables
            mIsTimerStarted = false;
            mIsTimerComplete = false;
            mIsPairingSuccess = false;
            mIsSupportedProfilesReceived = false;
            //CACDF-81737 : Pairing progress variable reset when pairing success is shown
            mDeviceDetailsModel.resetPairingProgressStatus();

            //FRCR-855 BTP01.1 : If device support projection show DecideConnectionType(PU0473)
            //popup first otherwise show Make favourite (PU0630) popup
            decideConnectionType();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Current current screen to success screen
     */
    @Override
    public void handleSuccessScreen() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.DDP_HANDLE_SUCCESS_SCREEN);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "handleSuccessScreen");
        onChangeScreen(PhoneHmiConstants.SCREEN_ID_PAIRING_COMPLETED_PAGE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to show confirmation popup screen.
     * @param context : Context of using class.
     * @param popupId : Represents the popup id.
     * @param deviceData : Contains the deviceData of selected or paired device.
     */
    @Override
    public void showConfirmationPopup(Context context, int popupId, DeviceData deviceData) {
        TraceLog.entryLog();
        mContext = context;
        String deviceId = PhoneHmiConstants.STRING_EMPTY;
        if (deviceData != null) {
            if (deviceData.getDeviceId() != null && !deviceData.getDeviceId().isEmpty()) {
                deviceId = deviceData.getDeviceId();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "popupId" + popupId + "_deviceId_" + deviceId);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "devicedata : " + deviceData.toString());
                sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_SHOW_CONFIRMATION_POPUP_DEVICE_DATA,
                        deviceData.toString());
                sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_SHOW_CONFIRMATION_POPUP_POPUP_ID,
                        popupId, " popupId" + popupId);
                switch (popupId) {
                    case PhoneHmiConstants.SCREEN_ID_DOWNLOAD_DATA:
                        if (mDeviceDetailsModel.getMarketArea() == PhoneHmiConstants.MARKET_TYPE_EMEA) {
                            if (checkProfileIsConnected(deviceId, PhoneHmiConstants.KEY_HFP_PROFILE)) {
                                showDownloadDataPopup(deviceId);
                            } else {
                                // HFP profile is not connected yet so not required to show the download data popup.
                                // So we store the deviceId and show the download data popup when HFP is connected.
                                mDownloadDataPopupShowStatus.add(deviceId);
                                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " HFP is not connected for"
                                        + deviceId);
                                sLogUtility.warn(PhoneHmiLogIds.PH_DDP_DOWNLOAD_DATA_HFP_NOT_CONNECTED, deviceId);
                            }
                        }
                        break;

                    case PhoneHmiConstants.SCREEN_ID_DELETE_PHONE_DATA:
                        if (mPhoneBookModel.getMarketArea() == PhoneHmiConstants.MARKET_TYPE_EMEA) {
                            DeleteDataPopupHandler deleteDataPopupHandler = new DeleteDataPopupHandler(mContext, this,
                                    deviceId);
                            mReceiptId = deleteDataPopupHandler.showPopup(null);
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    "Delete data popup: Receipt No - " + mReceiptId);
                            sLogUtility.info(PhoneHmiLogIds
                                            .DEVICE_DETAILS_PRESENTER_SHOW_CONFIRMATION_POPUP_DELETE_DATA_RECEIPT_ID,
                                    mReceiptId, "Delete data popup: Receipt No - " + mReceiptId);
                        }
                        break;
                    default:
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Invalid popup id" + popupId);
                        sLogUtility.info(PhoneHmiLogIds
                                        .DEVICE_DETAILS_PRESENTER_SHOW_CONFIRMATION_POPUP_INVALID_POPUP_ID,
                                popupId, "Invalid popup id" + popupId);
                        break;
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId is null or empty" + deviceId);
                sLogUtility.info(PhoneHmiLogIds
                        .DEVICE_DETAILS_PRESENTER_SHOW_CONFIRMATION_POPUP_DEVICE_ID_IS_NULL_OR_EMPTY, deviceId);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData is null");
            sLogUtility.info(PhoneHmiLogIds
                            .DEVICE_DETAILS_PRESENTER_SHOW_CONFIRMATION_POPUP_DEVICE_DATA_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show Download data popup
     */
    private void showDownloadDataPopup(String deviceId) {
        TraceLog.entryLog();
        mDownloadDataPopupShowStatus.remove(deviceId);
        DownloadDataPopupHandler downloadDataPopupHandler = new DownloadDataPopupHandler(mContext, this,
                deviceId);
        mReceiptId = downloadDataPopupHandler.showPopup(null);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "Download data popup: Receipt No - " + mReceiptId);
        sLogUtility.info(PhoneHmiLogIds
                        .DEVICE_DETAILS_PRESENTER_SHOW_CONFIRMATION_POPUP_DOWNLOAD_DATA_RECEIPT_ID,
                mReceiptId, "Download data popup: Receipt No - " + mReceiptId);
        TraceLog.exitLog();

    }

    /**
     * @brief Method to check profile connection status.
     * @param deviceId : deviceId of the bluetooth device.
     * @return boolean : true if connected.
     */
    @Override
    public boolean checkProfileIsConnected(String deviceId, int profile) {
        TraceLog.exitLog();
        boolean connectionStatus = false;
        if (mDeviceDetailsModel != null && deviceId != null) {
            DeviceData deviceData = mDeviceDetailsModel.getDeviceDataFromDeviceId(deviceId);
            if (deviceData != null && deviceData.getProfileMap().get(profile)
                    == PhoneHmiConstants.PROFILE_CONNECTED) {
                connectionStatus = true;
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectionStatus "
                + connectionStatus + " Profile " + profile);
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_PROFILE_CONNECTED_STATUS_PROFILE,
                new Integer[] {connectionStatus ? PhoneHmiConstants.CONSTANT_ONE :
                        PhoneHmiConstants.CONSTANT_ZERO, profile});
        TraceLog.exitLog();
        return connectionStatus;

    }

    /**
     * @brief Method is used get device name.
     * @param deviceId : device id of the phone.
     * @return String : returns device name.
     */
    @Override
    public String getPhoneName(String deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_GET_PHONE_NAME, deviceId);
        String deviceName = PhoneHmiConstants.CONST_BLUETOOTH_DEFAULT_NAME;
        if (deviceId != null && !deviceId.isEmpty()) {
            List<DeviceData> deviceList = getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE);
            if (deviceList != null && !deviceList.isEmpty()) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceList size:"
                        + deviceList.size());
                sLogUtility.info(PhoneHmiLogIds
                                .DEVICE_DETAILS_PRESENTER_GET_PHONE_NAME_DEVICE_LIST_SIZE,
                        deviceList.size(), "DeviceList size:" + deviceList.size());
                for (DeviceData deviceData : deviceList) {
                    if (deviceData.getDeviceId() != null && !deviceData.getDeviceId().isEmpty()) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "deviceData.getDeviceID() :" + deviceData.getDeviceId());
                        sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_GET_PHONE_NAME_DEVICE_ID,
                                deviceData.getDeviceId(),
                                "deviceData.getDeviceID() :" + deviceData.getDeviceId());

                        if (deviceData.getDeviceId().equals(deviceId)) {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, deviceData.getDeviceName());
                            deviceName = deviceData.getDeviceName();
                            break;
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData.is null");
                        sLogUtility.warn(PhoneHmiLogIds.DDP_GPN_DVC_DATA_NULL);
                    }
                }
            }
        }

        TraceLog.exitLog();
        return deviceName;
    }

    /**
     * @brief Method used to get "Add device" button state.
     * @return boolean : if button state is true then enable "Add device" button otherwise disable.
     */
    @Override
    public boolean getAddDeviceButtonState() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mDeviceDetailsModel.getAddDeviceButtonState();
    }

    /**
     * @brief Function used to switch to pairing failure screen.
     */
    private void switchToPairingFailureScreen() {
        TraceLog.entryLog();
        mPairingProgressCompleteStatus = true;
        if (mEndlessProgressTimeHandler != null && mPairingRunnable != null) {
            mEndlessProgressTimeHandler.removeCallbacks(mPairingRunnable);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_TIMER_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DDP_STPFS_MENDLESS_PRGRSS_TIME_HNDLR_OR_MPAIRING_RNNBL_NULL);
        }
        onChangeScreen(PhoneHmiConstants.SCREEN_ID_PAIRING_FAILURE_PAGE);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to update the SSP pairing request screen.
     * @param pairCode : SSP pair-code from service.
     */
    @Override
    public void onSspPairRequest(int pairCode) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "pairCode:" + pairCode);
        sLogUtility.info(PhoneHmiLogIds
                        .DEVICE_DETAILS_PRESENTER_ON_SSP_PAIRING_REQUEST_PAIR_CODE,
                pairCode, "pairCode" + pairCode);
        mSspPairCode = pairCode;
        stopDiscoveryMode(false);
        onChangeScreen(PhoneHmiConstants.SCREEN_ID_SSP_PAIRING);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get connected devices.
     * @param profile : The profile for which connected devices to be obtained.
     * @return List&lt;DeviceData&gt; : Return connected device list.
     */
    @Override
    public List<DeviceData> getConnectedDevices(int profile) {
        TraceLog.entryLog();
        List<DeviceData> deviceList = null;
        if (mDeviceDetailsModel != null) {
            deviceList = mDeviceDetailsModel.getConnectedDevices(profile);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_MODEL_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DDP_GCD_MDVC_DETAILS_MODEL_NULL);
        }
        TraceLog.exitLog();
        return deviceList;
    }

    /**
     * @brief Method to get connected devices from service.
     * @param profile : The profile for which connected devices to be obtained.
     * @return List&lt;DeviceData&gt; : Return connected device list.
     */
    @Override
    public List<DeviceData> getConnectedDevicesFromService(int profile) {
        return mDeviceDetailsModel.getConnectedDevicesFromService(profile);
    }


    /**
     * @brief Method used to get the carlife supported devices
     * @return List : carlife devices
     */
    @Override
    public List<DeviceData> getCarLifeSupportedDevices() {
        return mDeviceDetailsModel.getCarLifeSupportedDevices();
    }

    /**
     * @brief Method to get connected enabled devices.
     * @param profile : The profile for which connected devices to be obtained.
     * @return List&lt;DeviceData&gt; : Return connected device list.
     */
    @Override
    public List<DeviceData> getConnectedEnabledDevices(int profile) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_GET_CONNECTED_ENABLED_DEVICES, profile);
        List<DeviceData> deviceList = null;
        if (mDeviceDetailsModel != null) {
            deviceList = mDeviceDetailsModel.getConnectedEnabledDevices(profile);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_MODEL_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DDP_GCED_MDVC_DETAILS_MODEL_NULL);
        }
        TraceLog.exitLog();
        return deviceList;
    }

    /**
     * @brief Function used to get the favorite device list Ids.
     * @return List&lt;String&gt; : Returns the device id of favorite devices.
     */
    @Override
    public List<String> getFavoriteDeviceListIds() {
        TraceLog.entryLog();
        List<String> favoriteDeviceList = null;
        if (mDeviceDetailsModel != null) {
            favoriteDeviceList = mDeviceDetailsModel.getFavoriteDeviceListIds();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_MODEL_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DDP_GFDLI_MDVC_DETAILS_MODEL_NULL);
        }
        TraceLog.exitLog();
        return favoriteDeviceList;
    }

    /**
     * @brief Method used to set paired device data.
     * @param pairedDeviceData : Paired device details.
     */
    @Override
    public void setPairedDeviceData(DeviceData pairedDeviceData) {
        TraceLog.entryLog();
        mDeviceDetailsModel.setPairedDeviceData(pairedDeviceData);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to set the favorite device.
     * @param favoriteIndex : Contains the favorite index.
     * @param deviceId : Contains the deviceId.
     */
    @Override
    public void setFavoriteDevice(int favoriteIndex, String deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_SET_FAV_DEVICE_INDEX, favoriteIndex);
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_SET_FAV_DEVICE_ID, deviceId);

        if (mDeviceDetailsModel != null) {
            mDeviceDetailsModel.setFavoriteDevice(favoriteIndex, deviceId);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_MODEL_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DDP_SFD_MDVC_DETAILS_MODEL_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function returns the number of favorite device Ids.
     * @return int : Return the number of favorite devices.
     */
    @Override
    public int getFavoriteDeviceCount() {
        TraceLog.entryLog();
        int favoriteDeviceCount = PhoneHmiConstants.FavoriteDeviceIndexIndices.FAVORITE_INDEX_INVALID;
        List<String> favoriteDeviceList = getFavoriteDeviceListIds();
        if (favoriteDeviceList != null) {
            favoriteDeviceCount = favoriteDeviceList.size();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "favoriteDeviceList is null");
            sLogUtility.warn(PhoneHmiLogIds.DDP_GFDC_FVRT_DVC_LIST_NULL);
        }

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "favoriteDevicesCount "
                + favoriteDeviceCount);
        sLogUtility.info(PhoneHmiLogIds
                        .DEVICE_DETAILS_PRESENTER_GET_FAVOURITE_DEVICE_COUNT,
                favoriteDeviceCount, "favoriteDeviceCount" + favoriteDeviceCount);
        TraceLog.exitLog();
        return favoriteDeviceCount;
    }

    /**
     * @brief Function used to replace the connected device.
     * @param deviceIdToDisconnect : Contains the deviceId which is to be disconnected.
     * @param deviceIdToConnect : Contains the deviceId which is to be connected.
     * @param profile : The profile for which connected devices to be obtained.
     */
    @Override
    public void replaceConnectedDevice(String deviceIdToDisconnect,
                              String deviceIdToConnect, int profile) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_REPLACE_CONNECTED_DEVICE_PROFILE, profile);
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_REPLACE_CONNECTED_DEVICE_TO_CONNECT, deviceIdToConnect);
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_REPLACE_CONNECTED_DEVICE_TO_DISCONNECT, deviceIdToDisconnect);


        if (mDeviceDetailsModel != null) {
            mDeviceDetailsModel.replaceConnectedDevice(deviceIdToDisconnect, deviceIdToConnect,
                    profile);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_MODEL_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DDP_RCD_MDVC_DETAILS_MODEL_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to check whether the replace device connection needed or directly
     *        connect
     * @param deviceData : Contains the device details
     * @param isPairing : Used to identify the pairing scenario
     * @param screenId : The screenId from where the request for connection is received.
     * @param isUserInteracted : Contains the user interacted information.
     */
    @Override
    public void decideConnectionProcess(@Nullable DeviceData deviceData, boolean isPairing,
                                        int screenId, boolean isUserInteracted) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_DECIDE_CONNECTION_PROGRESS_IS_USER_INTERACTED,
                new Integer[] {isUserInteracted ? PhoneHmiConstants.CONSTANT_ONE : PhoneHmiConstants.CONSTANT_ZERO,
                    isPairing ? PhoneHmiConstants.CONSTANT_ONE : PhoneHmiConstants.CONSTANT_ZERO, screenId});
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_IS_PAIRING + isPairing
                + " isUserInteracted : " + isUserInteracted + " screenId : " + screenId);
        if (deviceData != null) {
            sLogUtility.info(PhoneHmiLogIds.PH_DDP_DECIDE_CONNECTION_PROGRESS_DEVICE_DATA, deviceData.getDeviceId());
            setPairingStatus(isPairing);
            setDeviceDataToConnect(deviceData);
            setConnectionRequestedScreenId(screenId);
            int connectedDeviceCount = getDevicesCountExcludeDeviceData(PhoneHmiConstants.KEY_HFP_PROFILE,
                    deviceData);

            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectedDeviceCount : "
                    + connectedDeviceCount);
            sLogUtility.info(PhoneHmiLogIds
                            .DEVICE_DETAILS_PRESENTER_DECIDE_CONNECTION_PROCESS_CONNECTED_DEVICE_COUNT,
                    connectedDeviceCount, "connectedDeviceCount" + connectedDeviceCount);
            boolean isCarlifeProjectionActive = ProjectionDetailsPresenter.getInstance()
                    .isCarlifeProjectionActive();
            sLogUtility.info(PhoneHmiLogIds
                    .DDP_IS_CL_PRJN_ACTIVE, isCarlifeProjectionActive);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isCarlifeProjectionActive :: "
                    + isCarlifeProjectionActive);
            // CACDF-108282: Since AA switch popup is removed from pairing sequence, No need for checking active
            // projection here
            if (mDeviceDetailsModel.getMultiPhoneSupport()
                    && connectedDeviceCount >= PhoneHmiConstants.CONNECTED_DEVICE_COUNT_TWO) {
                if (isUserInteracted || !isPairing) {
                    if  (isPairing) {
                        onChangeScreen(PhoneHmiConstants.SCREEN_ID_REPLACE_ONE_DEVICE_WHILE_PAIRING);
                    } else {
                        onChangeScreen(PhoneHmiConstants.SCREEN_ID_REPLACE_TWO_DEVICES);
                    }
                } else {
                    deviceConnectionStatusChange(deviceData.getDeviceId(),
                            PhoneHmiConstants.FUNCTION_PHONE,
                            PhoneHmiConstants.FUNCTION_STATE_DISCONNECT, false);
                    displayForceDisconnect(deviceData.getDeviceId());
                    showDownloadPopUp(isPairing);
                    changeScreen(screenId);
                }

            } else {
                if (connectedDeviceCount == PhoneHmiConstants.CONNECTED_DEVICE_COUNT_ZERO) {
                    connectFirstDevice(deviceData, isPairing);
                } else {
                    connectSecondDevice(deviceData, isPairing, isUserInteracted);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            LOG_MSG_INVALID_VALUE + connectedDeviceCount);
                    sLogUtility.info(PhoneHmiLogIds
                                    .DEVICE_DETAILS_PRESENTER_DECIDE_CONNECTION_PROCESS_CONNECTED_DEVICE_COUNT_INVALID,
                            connectedDeviceCount, "Invalid value: " + connectedDeviceCount);
                }
            }

        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DATA_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DDP_DCP_DVC_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for add or remove user connected devices
     * @param deviceId : represents device id
     * @param status : represents status
     */
    @Override
    public void userConnectedDevices(String deviceId, boolean status) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_USER_CONNECTED_DEVICES_ID, deviceId);
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_USER_CONNECTED_DEVICES_STATUS, status);
        mDeviceDetailsModel.userConnectedDevices(deviceId, status);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to handle on click event of profile connection option.
     * @param listData : Contains the selected list item details.
     * @param deviceData : Contains the device details
     * @param screenId : The screenId from where the request for connection is received.
     */
    @Override
    public void handleProfileConnectionOnClick(@NonNull ListData listData,
                                               @NonNull DeviceData deviceData, int screenId) {
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_PROFILE_CONNECTION_ONCLICK_SCREEN, screenId);
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_PROFILE_CONNECTION_ONCLICK_DEVICE_DATA, deviceData.toString());

        TraceLog.entryLog();
        HashMap<Integer, Boolean> profileEnableStatus = deviceData.getProfileEnableStatus();

        if (profileEnableStatus.containsKey(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE)
                && profileEnableStatus.get(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE)) {
            userConnectedDevices(deviceData.getDeviceId(), true);
            checkForSwitchConnPopupForSettingsConnectionClick(deviceData,
                    PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE, PhoneHmiConstants.INVALID_TYPE);
        } else if (profileEnableStatus.containsKey(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE)
                && profileEnableStatus.get(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE)) {
            checkForSwitchConnPopupForSettingsConnectionClick(deviceData,
                    PhoneHmiConstants.KEY_CAR_PLAY_PROFILE, PhoneHmiConstants.INVALID_TYPE);
        }  else {
            if (profileEnableStatus.containsKey(PhoneHmiConstants.KEY_HFP_PROFILE)
                    && profileEnableStatus.get(PhoneHmiConstants.KEY_HFP_PROFILE)) {

                checkForSwitchConnPopupForSettingsConnectionClick(deviceData,
                        PhoneHmiConstants.KEY_HFP_PROFILE, screenId);
            } else {
                //CACDF-31105 - A2DP always getting connected but HFP does not.
                if (profileEnableStatus.containsKey(PhoneHmiConstants.KEY_A2DP_PROFILE)
                        && profileEnableStatus.get(PhoneHmiConstants.KEY_A2DP_PROFILE)) {
                    //CACPG-9119 : BTSA should be requested directly if BTSA is the only enabled profile.
                    //during this scenario, no need to switch connection popup
                    checkForSwitchConnPopupForSettingsConnectionClick(deviceData,
                            PhoneHmiConstants.KEY_A2DP_PROFILE, screenId);
                }
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to keep the previousViewed screen id.
     * @param previousViewedScreenId : previousViewed screen id.
     */
    @Override
    public void setPreviousViewedScreen(int previousViewedScreenId) {
        mDeviceDetailsModel.setPreviousState(previousViewedScreenId);
    }

    /**
     * @brief Method used to get the previousViewed screen id.
     * @return int : return previousViewed screen id.
     */
    @Override
    public int getPreviousViewedScreen() {
        return mDeviceDetailsModel.getPreviousState();
    }

    /**
     * @brief This function returns the number of connected devices excludes from currently
     *        selected or paired device.
     * @param profile : The profile for which connected devices to be obtained.
     * @param deviceData : Contains the deviceData of selected or paired device.
     * @return int: Return the count of connected devices excluding the currently selected or
     *              paired device.
     */
    @Override
    public int getDevicesCountExcludeDeviceData(int profile, @NonNull DeviceData deviceData) {
        TraceLog.entryLog();
        int connectedDeviceCount = 0;
        List<DeviceData> devices = getConnectedDevices(profile);
        if (devices != null) {
            connectedDeviceCount = devices.size();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICES_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DDP_GDCEDD_DVCS_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectedDeviceCount before : "
                + connectedDeviceCount);

        if (connectedDeviceCount > PhoneHmiConstants.CONNECTED_DEVICE_COUNT_ZERO) {
            for (DeviceData connectedDeviceData : devices) {
                if (connectedDeviceData != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectedDeviceData Name : "
                            + connectedDeviceData.getDeviceName());
                    sLogUtility.info(PhoneHmiLogIds
                             .DEVICE_DETAILS_PRESENTER_GET_DEVICE_COUNT_EXCLUDE_DEVICE_DATA_CONNECTED_DEVICE_DATA_NAME,
                            connectedDeviceData.getDeviceName());
                    sLogUtility.info(PhoneHmiLogIds
                                    .DEVICE_DETAILS_PRESENTER_GET_DEVICE_COUNT_EXCLUDE_DEVICE_DATA_DEVICE_DATA_NAME,
                            deviceData.getDeviceName());
                    if (connectedDeviceData.getDeviceId().equals(deviceData.getDeviceId())) {
                        connectedDeviceCount--;
                        break;
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectedDeviceData is null");
                    sLogUtility.warn(PhoneHmiLogIds.DDP_GDCEDD_CNCTD_DVC_DATA_NULL);
                }
            }
        }

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectedDeviceCount after : "
                + connectedDeviceCount);
        sLogUtility.info(PhoneHmiLogIds
                 .DEVICE_DETAILS_PRESENTER_GET_DEVICE_COUNT_EXCLUDE_DEVICE_DATA_CONNECTED_DEVICE_COUNT_AFTER,
                connectedDeviceCount, "connectedDeviceCount after:" + connectedDeviceCount);
        TraceLog.exitLog();
        return connectedDeviceCount;
    }

    /**
     * @brief This function returns the number of connected devices excludes from currently
     *        selected or paired device.
     * @param profile : The profile for which connected devices to be obtained.
     * @param deviceData : Contains the deviceData of selected or paired device.
     * @return List&lt;String&gt; : Return the count of connected devices excluding the currently selected or
     *              paired device.
     */
    @Override
    public List<String> getDevicesListExcludeDeviceData(int profile, @NonNull DeviceData deviceData) {
        TraceLog.entryLog();
        int connectedDeviceCount = 0;
        List<DeviceData> devices = getConnectedDevices(profile);
        List<String> connectedDevices = new ArrayList<>();
        if (devices != null) {
            connectedDeviceCount = devices.size();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICES_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DDP_GDLEDD_DVCS_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectedDeviceCount before : "
                + connectedDeviceCount);

        if (connectedDeviceCount > PhoneHmiConstants.CONNECTED_DEVICE_COUNT_ZERO) {
            for (DeviceData connectedDeviceData : devices) {
                if (connectedDeviceData != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectedDeviceData Name : "
                            + connectedDeviceData.getDeviceName());
                    sLogUtility.info(PhoneHmiLogIds.DDP_GDL_EXCLUDE_DEVICE_DATA_CONNECTED_DEVICE_DATA_NAME,
                            connectedDeviceData.getDeviceName(),
                            "connectedDeviceData Name :" + connectedDeviceData.getDeviceName());
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData Name : "
                            + deviceData.getDeviceName());
                    sLogUtility.info(PhoneHmiLogIds
                                    .DEVICE_DETAILS_PRESENTER_GET_DEVICE_LIST_EXCLUDE_DEVICE_DATA_DEVICE_DATA_NAME,
                            deviceData.getDeviceName(),
                            "deviceData Name :" + deviceData.getDeviceName());
                    if (!connectedDeviceData.getDeviceId().equals(deviceData.getDeviceId())) {
                        connectedDevices.add(connectedDeviceData.getDeviceId());
                    } else {
                        // Do nothing
                    }

                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectedDeviceData is null");
                    sLogUtility.warn(PhoneHmiLogIds.DDP_GDLEDD_CNCTD_DVC_DATA_NULL);
                }
            }
        }

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectedDeviceCount after : "
                + connectedDeviceCount);
        sLogUtility.info(PhoneHmiLogIds
                        .DEVICE_DETAILS_PRESENTER_GET_DEVICE_LIST_EXCLUDE_DEVICE_DATA_CONNECTED_DEVICE_COUNT_AFTER,
                connectedDeviceCount, "connectedDevices.size():" + connectedDevices.size());
        TraceLog.exitLog();
        return connectedDevices;
    }

    /**
     * @brief Function used to connect the first device.
     * @param deviceData : Contains the device details
     * @param isPairing : Used to identify the pairing scenario
     */
    private void connectFirstDevice(@NonNull DeviceData deviceData, boolean isPairing) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_IS_PAIRING + isPairing);

        if (isPairing) {
            //Already new paired device is connected(AutoConnected).
            // But disconnected by the device managed as per new implementation
            //[CACDF-6310],[CACDF-4709],[CACDF-4703]
            if (getProfileSupportingStatus(deviceData, DeviceConstants.PROFILE_HFP)) {
                TraceLog.log(PhoneHmiConstants.TAG, "HFP supported");
                changeFunctionIconState(deviceData.getDeviceId(), PhoneHmiConstants.FUNCTION_PHONE,
                        PhoneHmiConstants.FUNCTION_STATE_CONNECT);
            } else {
                TraceLog.log(PhoneHmiConstants.TAG, "HFP not supported");
            }
            int connectedDeviceCount = getConnectedDeviceCount(DeviceConstants.PROFILE_A2DP);
            boolean isMediaSupported = getProfileSupportingStatus(deviceData, DeviceConstants.PROFILE_A2DP);
            if (connectedDeviceCount == PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                //if no media profile is connected, then A2DP should also connected while pairing.
                if (isMediaSupported) {
                    TraceLog.log(PhoneHmiConstants.TAG, LOG_MSG_A2DP_SUPPPORTED);
                    changeFunctionIconState(deviceData.getDeviceId(), PhoneHmiConstants.FUNCTION_MEDIA,
                            PhoneHmiConstants.FUNCTION_STATE_CONNECT);
                } else {
                    TraceLog.log(PhoneHmiConstants.TAG, "A2DP not supported");
                }

            } else if (connectedDeviceCount == PhoneHmiConstants.DEFAULT_INDEX_ONE) {
                //if connected A2DP device is the same device of currently paired device.
                // Then it should be connected.
                List<DeviceData> connectedDeviceList = getConnectedDevices(DeviceConstants.PROFILE_A2DP);
                for (DeviceData connectedDevice : connectedDeviceList) {
                    if (connectedDevice != null && connectedDevice.getDeviceId() != null) {
                        if (connectedDevice.getDeviceId().equals(deviceData.getDeviceId())) {
                            if (isMediaSupported) {
                                TraceLog.log(PhoneHmiConstants.TAG, LOG_MSG_A2DP_SUPPPORTED);
                                changeFunctionIconState(deviceData.getDeviceId(), PhoneHmiConstants.FUNCTION_MEDIA,
                                        PhoneHmiConstants.FUNCTION_STATE_CONNECT);
                            } else {
                                TraceLog.log(PhoneHmiConstants.TAG, "A2DP not supported");
                            }
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectedDevice is null or empty");
                        sLogUtility.warn(PhoneHmiLogIds.DDP_CFD_CNCTD_DVC_NULL_EMPTY);
                    }

                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectedDeviceCount is not one");
            }
            showDownloadPopUp(isPairing);
            onChangeScreen(getConnectionRequestedScreenId());
        } else {
            changeFunctionIconState(deviceData.getDeviceId(), PhoneHmiConstants.FUNCTION_PHONE,
                    PhoneHmiConstants.FUNCTION_STATE_CONNECT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to connect the second device.
     * @param deviceData : Contains the device details
     * @param isPairing : Used to identify the pairing scenario
     * @param isUserInteracted : Contains the user interaction details.
     */
    private void connectSecondDevice(@NonNull DeviceData deviceData, boolean isPairing,
                                     boolean isUserInteracted) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_IS_PAIRING + isPairing);
        boolean isMultiPhoneSupport = getMultiPhoneSupport();
        if (isMultiPhoneSupport) {
            if (!isPairing) {
                changeFunctionIconState(deviceData.getDeviceId(), PhoneHmiConstants.FUNCTION_PHONE,
                        PhoneHmiConstants.FUNCTION_STATE_CONNECT);
            } else {
                //Already new paired device is connected(AutoConnected).
                // But disconnected by the device managed as per new implementation
                //[CACDF-6310],[CACDF-4709],[CACDF-4703]
                if (getProfileSupportingStatus(deviceData, DeviceConstants.PROFILE_HFP)) {
                    TraceLog.log(PhoneHmiConstants.TAG, "HFP supported");
                    changeFunctionIconState(deviceData.getDeviceId(), PhoneHmiConstants.FUNCTION_PHONE,
                            PhoneHmiConstants.FUNCTION_STATE_CONNECT);
                } else {
                    TraceLog.log(PhoneHmiConstants.TAG, "HFP not supported");
                }
                int connectedDeviceCount = getConnectedDeviceCount(DeviceConstants.PROFILE_A2DP);
                boolean isMediaSupported = getProfileSupportingStatus(deviceData, DeviceConstants.PROFILE_A2DP);
                if (connectedDeviceCount == PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                    //if no media profile is connected, then A2DP should also connected while pairing.
                    if (isMediaSupported) {
                        TraceLog.log(PhoneHmiConstants.TAG, LOG_MSG_A2DP_SUPPPORTED);
                        changeFunctionIconState(deviceData.getDeviceId(), PhoneHmiConstants.FUNCTION_MEDIA,
                                PhoneHmiConstants.FUNCTION_STATE_CONNECT);
                    } else {
                        TraceLog.log(PhoneHmiConstants.TAG, "A2DP not supported");
                    }
                } else if (connectedDeviceCount == PhoneHmiConstants.DEFAULT_INDEX_ONE) {
                    //if connected A2DP device is the same device of currently paired device.
                    // Then it should be connected.
                    List<DeviceData> connectedDeviceList = getConnectedDevices(DeviceConstants.PROFILE_A2DP);
                    for (DeviceData connectedDevice : connectedDeviceList) {
                        if (connectedDevice != null && connectedDevice.getDeviceId() != null) {
                            if (connectedDevice.getDeviceId().equals(deviceData.getDeviceId())) {
                                if (isMediaSupported) {
                                    TraceLog.log(PhoneHmiConstants.TAG, LOG_MSG_A2DP_SUPPPORTED);
                                    changeFunctionIconState(deviceData.getDeviceId(), PhoneHmiConstants.FUNCTION_MEDIA,
                                            PhoneHmiConstants.FUNCTION_STATE_CONNECT);
                                } else {
                                    TraceLog.log(PhoneHmiConstants.TAG, "A2DP not supported");
                                }
                            }
                        } else {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectedDevice is null or empty");
                            sLogUtility.warn(PhoneHmiLogIds.DDP_CSD_CNCTD_DVC_NULL_EMPTY);
                        }

                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectedDeviceCount is not one");
                }
                if (isUserInteracted) {
                    onChangeScreen(PhoneHmiConstants.SCREEN_ID_CONNECTED_AS_SECOND_PHONE);
                } else {
                    showDownloadPopUp(isPairing);
                    onChangeScreen(getConnectionRequestedScreenId());
                }
            }
        } else {
            List<String> connectedDevices = getDevicesListExcludeDeviceData(
                    PhoneHmiConstants.KEY_HFP_PROFILE, deviceData);
            if (connectedDevices != null && !connectedDevices.isEmpty()) {
                if (connectedDevices.size() == PhoneHmiConstants.CONNECTED_DEVICE_ONE) {
                    String deviceId = connectedDevices.get(PhoneHmiConstants.DEVICE_INDEX_ZERO);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_ID + deviceId);
                    sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_CONNECT_SECOND_DEVICE_CONNECTED_DEVICE,
                            deviceId, "deviceId:" + deviceId);
                    replaceConnectedDevice(deviceId, deviceData.getDeviceId(),
                            PhoneHmiConstants.KEY_HFP_PROFILE);
                } else {
                    for (String deviceId : connectedDevices) {
                        replaceConnectedDevice(deviceId, deviceData.getDeviceId(),
                                PhoneHmiConstants.KEY_HFP_PROFILE);
                    }
                }
                userConnectedDevices(deviceData.getDeviceId(), true);
                showDownloadPopUp(isPairing);
                changeScreen(getConnectionRequestedScreenId());
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectedDevices is null or empty");
                sLogUtility.warn(PhoneHmiLogIds.DDP_CSD_CNCTD_DVCS_NULL_EMPTY);
            }

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to decide the favorite screen.
     * @param deviceData : Contains the device details
     */
    @Override
    public void decideFavorite(DeviceData deviceData) {
        TraceLog.entryLog();
        if (deviceData != null) {
            int favoriteDeviceCount = getFavoriteDeviceCount();
            sLogUtility.info(PhoneHmiLogIds.PH_DDP_DECIDE_FAVORITE_DEVICE_COUNT, favoriteDeviceCount);
            switch (favoriteDeviceCount) {
                case PhoneHmiConstants.FavoriteDeviceCountIndices.FAVORITE_COUNT_ZERO:
                    setFavoriteDevice(PhoneHmiConstants.FavoriteDeviceIndexIndices.FAVORITE_INDEX_ONE,
                            deviceData.getDeviceId());
                    decideConnectionType();
                    break;

                case PhoneHmiConstants.FavoriteDeviceCountIndices.FAVORITE_COUNT_ONE:
                    onChangeScreen(PhoneHmiConstants.SCREEN_ID_REPLACE_ONE_FAVORITE);
                    break;

                case PhoneHmiConstants.FavoriteDeviceCountIndices.FAVORITE_COUNT_TWO:
                    onChangeScreen(PhoneHmiConstants.SCREEN_ID_REPLACE_TWO_FAVORITES);
                    break;

                default:
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_INVALID_VALUE
                            + favoriteDeviceCount);
                    sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_DECIDE_FAVOURITE_INVALID_VALUE,
                            favoriteDeviceCount);
                    break;
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DATA_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DDP_DF_DVC_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get the pairing status.
     * @param isPairing : Represents the pairing status.
     */
    @Override
    public void setPairingStatus(boolean isPairing) {
        TraceLog.entryLog();
        if (mDeviceDetailsModel != null) {
            mDeviceDetailsModel.setPairingStatus(isPairing);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_MODEL_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DDP_SPS_MDVC_DETAILS_MODEL_NULL);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Function used to get the popup Display status of Device Discovery Popup.
     * @return boolean : Return the popup Display status.
     */
    @Override
    public boolean getDisplayStatus() {
        return mDeviceDetailsModel.getDisplayStatus();
    }


    /**
     * @brief Overridden function used to register tune knob according to the screen displayed.
     * @param registerTuneKnob : tune knob subscription status
     */
    @Override
    public void registerForTuneKnobEvents(boolean registerTuneKnob) {
        TraceLog.entryLog();
        mDeviceDetailsModel.registerForTuneKnobEvents(registerTuneKnob);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to register tune knob according to the screen displayed.
     * @param topActivity : topActivity
     */
    @Override
    public void registerForTuneKnob(String topActivity) {
        TraceLog.entryLog();
        if (getPairedDeviceList().size() > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DDP register Entry" + topActivity);
            if (topActivity.equals(PhoneHmiConstants.PHONE_PACKAGE) && mDeviceDetailsModel.isPhoneScreenShowing()) {
                boolean registerTuneKnob = PhoneFragmentPresenter.getInstance().getLastViewedTab()
                        != PhoneUtilities.getVariantSpecificKeypadTabId(PhoneMainActivity.getAppContext());
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DDP registerForTuneKnob");
                registerForTuneKnobEvents(registerTuneKnob);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DDP Else case");
                sLogUtility.info(PhoneHmiLogIds.DDP_TOP_ACTIVITY_IS_NOT_PHONE, topActivity);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set phone screen showing status.
     * @param status : showing status.
     */
    @Override
    public void setPhoneScreenShowing(boolean status) {
        TraceLog.entryLog();
        mDeviceDetailsModel.setPhoneScreenShowing(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check whether the phone module is showing or not.
     * @return boolean : Status for showing the screen.
     */
    @Override
    public boolean isPhoneScreenShowing() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mDeviceDetailsModel.isPhoneScreenShowing();
    }


    /**
     * @brief Method to get vehicle model
     * @return int : Vehicle model will be returned.
     */
    @Override
    public int getVehicleModel() {
        TraceLog.entryLog();
        int vehicleModel = mDeviceDetailsModel.getVehicleModel();
        TraceLog.exitLog();
        return vehicleModel;
    }

    /**
     * @brief Method to get vehicle variant
     * @return int : Returns value Nafta/Non-Nafta
     */
    @Override
    public int getVehicleVariant() {
        TraceLog.entryLog();
        int vehicleModel = mDeviceDetailsModel.getVehicleVariant();
        TraceLog.exitLog();
        return vehicleModel;
    }


    /**
     * @brief Function used to set the popup display Status of Device Discovery Popup.
     * @param  status : contains the status of popup displayed.
     */
    @Override
    public void setDisplayStatus(boolean status) {
        if (mDeviceDetailsModel != null) {
            mDeviceDetailsModel.setDisplayStatus(status);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_MODEL_NULL);
            sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_DEVICE_DETAILS_MODEL,
                    "DeviceDetailsPresenter setDisplayStatus mDeviceDetailsModel is null",
                    "DeviceDetailsPresenter setDisplayStatus mDeviceDetailsModel is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get the pairing status.
     * @return boolean : Return the pairing status.
     */
    @Override
    public boolean getPairingStatus() {
        TraceLog.entryLog();
        boolean isPairing = false;
        if (mDeviceDetailsModel != null) {
            isPairing = mDeviceDetailsModel.getPairingStatus();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_MODEL_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DDP_GPS_MDVC_DETAILS_MODEL_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_IS_PAIRING + isPairing);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_GET_PAIRING_STATUS_IS_PAIRING,
                isPairing, "isPairing:" + isPairing);
        TraceLog.exitLog();
        return isPairing;
    }

    /**
     * @brief Function used to set the screen Id of connection requested screen.
     * @param screenId : Contains the screen Id of connection requested screen.
     */
    @Override
    public void setConnectionRequestedScreenId(int screenId) {
        TraceLog.entryLog();
        if (mDeviceDetailsModel != null) {
            mDeviceDetailsModel.setConnectionRequestedScreenId(screenId);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_MODEL_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DDP_SCRSI_MDVC_DETAILS_MODEL_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get the screen Id of connection requested screen.
     * @return int : Return the screen Id of connection requested screen.
     */
    @Override
    public int getConnectionRequestedScreenId() {
        TraceLog.entryLog();
        int screenId = PhoneHmiConstants.INVALID_TYPE;
        if (mDeviceDetailsModel != null) {
            screenId = mDeviceDetailsModel.getConnectionRequestedScreenId();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_MODEL_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DDP_GCRSI_MDVC_DETAILS_MODEL_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screenId : " + screenId);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_GGET_CONNECTION_REQUESTED_SCREEN_ID,
                screenId, "screenId" + screenId);
        TraceLog.exitLog();
        return screenId;
    }

    /**
     * @brief Overridden function used to reset the disconnection requested device Id.
     */
    @Override
    public void resetDisconnectRequestedId() {
        if (mDeviceDetailsModel != null) {
            mDeviceDetailsModel.resetDisconnectRequestedId();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_MODEL_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DDP_RDRI_MDVC_DETAILS_MODEL_NULL);
        }
    }

    /**
     * @brief Function used to set the device data which is to be connected.
     * @param deviceData : Contains the device data which is to be connected.
     */
    @Override
    public void setDeviceDataToConnect(DeviceData deviceData) {
        TraceLog.entryLog();
        if (mDeviceDetailsModel != null) {
            mDeviceDetailsModel.setDeviceDataToConnect(deviceData);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_MODEL_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DDP_SDDTC_MDVC_DETAILS_MODEL_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get the device data which is to be connected.
     * @return boolean : Return the device data which is to be connected.
     */
    @Override
    public DeviceData getDeviceDataToConnect() {
        DeviceData deviceData = null;
        if (mDeviceDetailsModel != null) {
            deviceData = mDeviceDetailsModel.getDeviceDataToConnect();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_MODEL_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DDP_GDDTC_MDVC_DETAILS_MODEL_NULL);
        }
        TraceLog.exitLog();
        return deviceData;
    }

    /**
     * @brief Function used to get the sorted devices list.
     * @return List&lt;String&gt; : Sorted device list.
     */
    @Override
    public List<String> getSortedDeviceList() {
        TraceLog.entryLog();
        List<String> sortedDeviceList = null;
        if (mDeviceDetailsModel != null) {
            sortedDeviceList = mDeviceDetailsModel.getSortedDeviceList();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_MODEL_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DDP_GSDL_MDVC_DETAILS_MODEL_NULL);
        }
        TraceLog.exitLog();
        return sortedDeviceList;
    }

    /**
     * @brief Function used to get the device list.
     * @return List&lt;ListData&gt; : Device list.
     */
    @Override
    public List<ListData> getDevicesList() {
        List<ListData> deviceList = null;
        if (mDeviceDetailsModel != null) {
            deviceList = mDeviceDetailsModel.getDevicesList();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_MODEL_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DDP_GDL_MDVC_DETAILS_MODEL_NULL);
        }
        return deviceList;
    }

    /**
     * @brief This function returns the number of connected devices.
     * @param profile : The profile for which connected devices to be obtained.
     * @return int : Return the number of connected devices.
     */
    @Override
    public int getConnectedDeviceCount(int profile) {
        TraceLog.entryLog();
        int connectedDeviceCount = 0;
        List<DeviceData> devices = getConnectedDevices(profile);
        if (devices != null) {
            connectedDeviceCount = devices.size();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICES_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DDP_GCDC_DEVICES_NULL);
        }

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectedDeviceCount "
                + connectedDeviceCount);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_GET_CONNECTED_DEVICE_COUNT,
                connectedDeviceCount, "connectedDeviceCount " + connectedDeviceCount);
        TraceLog.exitLog();
        return connectedDeviceCount;
    }

    /**
     * @brief This function returns the number of connected enabled devices.
     * @param profile : The profile for which connected devices to be obtained.
     * @return int : Return the number of connected devices.
     */
    @Override
    public int getConnectedEnabledDeviceCount(int profile) {
        TraceLog.entryLog();
        int connectedDeviceCount = PhoneHmiConstants.CONNECTED_DEVICE_COUNT_ZERO;
        List<DeviceData> devices = getConnectedEnabledDevices(profile);
        if (devices != null) {
            connectedDeviceCount = devices.size();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICES_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DDP_GCEDC_DEVICES_NULL);
        }

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectedEnabledDeviceCount "
                + connectedDeviceCount);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_GET_CONNECTED_ENABLED_DEVICE_COUNT,
                connectedDeviceCount);
        TraceLog.exitLog();
        return connectedDeviceCount;
    }

    /**
     * @brief Function used to change the profile state
     *
     * @param deviceId : ID of the device
     * @param functionType : The type of the function Phone/Media/Projection
     * @param state : Status of the profile
     */
    @Override
    public void changeFunctionIconState(String deviceId, int functionType, int state) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_ID + deviceId
                + ", functionType : " + functionType + ", state is: " + state);

        sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_CHANGE_FUNCTION_STATE_DEVICE_ID,
                deviceId, "deviceId: " + deviceId);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_CHANGE_FUNCTION_STATE_VALUE_STATE,
                state);
        if (functionType == PhoneHmiConstants.KEY_HFP_PROFILE
                && mDownloadDataPopupShowStatus.contains(deviceId)
                && state == PhoneHmiConstants.FUNCTION_STATE_CONNECT) {
            mDownloadDataPopupShowStatus.remove(deviceId);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " removed mDownloadDataPopupShowStatus"
                    + deviceId);
            sLogUtility.info(PhoneHmiLogIds.PH_DDP_FUNCTION_ICON_STATE_REMOVED, deviceId);

        }
        int currentConnectionState = mDeviceDetailsModel.getConnectionStatusFromDeviceId(deviceId, functionType);
        if (currentConnectionState != PhoneHmiConstants.INVALID_TYPE) {
            if (currentConnectionState != state) {
                mDeviceDetailsModel.setConnectionRequestedDevice(deviceId, functionType);
            } else {
                //Do Nothing
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Same connection status");
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "invalid connection State");
        }

        mDeviceDetailsModel.changeFunctionIconState(deviceId, functionType, state);
        //CACDF-143034 : Removed userconnecteddevices  parameter false passing to service.
        // This is done to Fix for unwanted display of PU0047 when hfp disconnected
        if (functionType == PhoneHmiConstants.FUNCTION_PHONE && state == PhoneHmiConstants.FUNCTION_STATE_CONNECT) {
            mDeviceDetailsModel.userConnectedDevices(deviceId, true);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Either functionType not phone or state not connect");
            sLogUtility.warn(PhoneHmiLogIds.PH_DDP_EITHER_FUNCTION_NOT_PHONE_OR_STATE_NOT_CONNECT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to forcefully display the icon status as disconnect.
     * @param deviceId : Contains the device Id need to force display as disconnect.
     */
    @Override
    public void displayForceDisconnect(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_ID + deviceId);
        if (deviceId != null) {
            sLogUtility.info(PhoneHmiLogIds.PH_DDP_DISPLAY_FORCE_DISCONNECT_DEVICE_ID, deviceId);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId is null");
            sLogUtility.warn(PhoneHmiLogIds.DDP_DFD_DVC_ID_NULL);
        }
        mDeviceDetailsModel.displayForceDisconnect(deviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to change the profile state
     * @param deviceId : ID of the device
     * @param functionType : The type of the function Phone/Media/Projection
     * @param state : Status of the profile
     * @param isManualChange : Used to identify the connection status whether manual or not
     */
    @Override
    public void deviceConnectionStatusChange(String deviceId, int functionType, int state,
                                             boolean isManualChange) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_ID + deviceId
                + ", functionType : " + functionType + ", state : " + state
                + ", isManualChange : " + isManualChange);
        mDeviceDetailsModel.setConnectionRequestedDevice(deviceId, functionType);

        sLogUtility.info(PhoneHmiLogIds.DDP_DEVICE_CONNECTION_STATUS_CHANGE_DEVICE_ID,
                deviceId, "deviceId: " + deviceId);

        sLogUtility.info(PhoneHmiLogIds.DDP_DEVICE_CONNECTION_STATUS_CHANGE_FUNCTION_TYPE_AND_STATE,
                new Integer[] {isManualChange ? PhoneHmiConstants.CONSTANT_ONE : PhoneHmiConstants.CONSTANT_ZERO,
                    functionType, state});

        mDeviceDetailsModel.deviceConnectionStatusChange(deviceId, functionType, state, isManualChange);
        if (functionType == PhoneHmiConstants.FUNCTION_PHONE && state == PhoneHmiConstants.FUNCTION_STATE_CONNECT) {
            mDeviceDetailsModel.userConnectedDevices(deviceId, true);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DDP Either functionType not phone or state not connect ");
            sLogUtility.info(PhoneHmiLogIds.PH_DDP_DCSC_EITHER_FUNCTION_NOT_PHONE_OR_STATE_NOT_CONNECT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked when status of the device is changed.
     *@param deviceData : Instance of DeviceData.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        Iterator<IDeviceDetailsView> iterator = mDeviceDetailsView.iterator();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "Device Details View Size " + mDeviceDetailsView.size());
        sLogUtility.info(PhoneHmiLogIds.DDP_DEVICE_DETAILS_VIEW_SIZE, mDeviceDetailsView.size());
        if (deviceData != null) {
            String deviceId = deviceData.getDeviceId();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData.getDeviceId() : "
                    + deviceId);
            while (iterator.hasNext()) {
                IDeviceDetailsView deviceDetailsView = iterator.next();
                if (deviceDetailsView != null) {
                    deviceDetailsView.onDeviceDataStatusChanged(deviceData);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceDetailsView or deviceData is null");
                    sLogUtility.warn(PhoneHmiLogIds.DD_STATUS_CHANGED_DEVICE_DATA_NULL);
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "deviceData is null");
            sLogUtility.info(PhoneHmiLogIds.DDP_ON_DEVICEDATA_STATUSCHANGED_DEVICE_DATA_NULL);
        }
        for (IConnectionStatusListener connectionStatusListener : mConnectionStatusListener) {
            if (connectionStatusListener != null) {
                connectionStatusListener.onDeviceDataStatusChanged(deviceData);
            } else {
                sLogUtility.warn(
                        PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_ON_DD_STATUS_CHANGE_CONNECTION_LISTENER_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for handling the supported profile list change event
     *        from service.
     *@param deviceData : Instance of DeviceData.
     */
    @Override
    public void onSupportedProfileListChanged(@NonNull DeviceData deviceData) {
        TraceLog.entryLog();
        mIsSupportedProfilesReceived = true;
        setPairedDeviceData(deviceData);
        if (mIsTimerStarted) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mProgressTimeHandler is running. So stop the timer");
            sLogUtility.info(PhoneHmiLogIds
                    .DEVICE_DETAILS_PRESENTER_ON_SUPPORTED_PROFILE_LIST_CHANGED_IS_TIMER_STARTED);

            if (mProgressTimeHandler != null) {
                mProgressTimeHandler.removeCallbacks(mRunnable);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mProgressTimeHandler is null");
                sLogUtility.info(PhoneHmiLogIds.DDP_ON_SUPPORTED_PROFILE_LIST_CHANGED_TIMER_IS_NULL);
            }
        }
        onPairingSuccess();
        TraceLog.exitLog();
    }

    /**
     * @brief to handle the connected device details events.
     * @param deviceData : instance of DeviceData
     */
    @Override
    public void onAudioGatewayStateChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        Iterator<IDeviceDetailsView> iterator = mDeviceDetailsView.iterator();
        sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_AUDIO_GATEWAY_LIST_SIZE, mDeviceDetailsView.size());
        while (iterator.hasNext()) {
            IDeviceDetailsView deviceDetailsView = iterator.next();
            if (deviceDetailsView != null) {
                deviceDetailsView.onAudioGatewayStateChanged(deviceData);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "IConnectedDeviceDetailsView is null");
                sLogUtility.warn(PhoneHmiLogIds.DDP_OAGSC_IDVC_DETAILS_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for handling the paired device list change event from service.
     *@param deviceDataList : Paired device list.
     */
    @Override
    public void onPairedDeviceListChanged(List<DeviceData> deviceDataList) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.DDP_PAIRED_LIST_CHANGED, deviceDataList.size());
        Iterator<IDeviceDetailsView> iterator = mDeviceDetailsView.iterator();
        while (iterator.hasNext()) {
            IDeviceDetailsView deviceDetailsView = iterator.next();
            if (deviceDetailsView != null) {
                deviceDetailsView.onPairedDeviceListChanged(deviceDataList);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.DDP_OPDLC_DVC_DETAILS_VIEW_NULL);
            }
        }

        // CACDF-58479 - No phone connected screen does not displayed after reboot
        // For 8.4,After IGN,device manager screen may not be loaded.In that case, PhoneHMI
        // should display NoPhoneConnectedPopup
        handleNoPhoneConnectedPopup(deviceDataList);
    }

    /**
     * @brief Method to handle no phone connected popup when device list changes
     * @param deviceDataList : represents the device list.
     */
    private void handleNoPhoneConnectedPopup(List<DeviceData> deviceDataList) {
        int lastViewedScreenId = getLastViewedScreen();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screenId " + lastViewedScreenId);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_FRAGMENT_ON_PAIRED_DEVICE_LIST_CHANGED_LAST_VIEWED_SCREEN_ID,
                lastViewedScreenId);
        //When no devices are paired and during pairing,HMI can  be notified by empty list.
        //To handle this case, we are checking last screen id for showing the popup.
        if (lastViewedScreenId != PhoneHmiConstants.SCREEN_ID_PAIRING_COMPLETED_PAGE
                && lastViewedScreenId != PhoneHmiConstants.SCREEN_ID_PAIRING_PROGRESS_PAGE
                && lastViewedScreenId != PhoneHmiConstants.SCREEN_ID_MAKE_PHONE_AS_FAVORITE_PAGE
                && lastViewedScreenId != PhoneHmiConstants.SCREEN_ID_PAIRING_FAILURE_PAGE
                && lastViewedScreenId != PhoneHmiConstants.SCREEN_ID_SSP_PAIRING) {

            boolean showStatus = PhoneUtilities.getShowStatusOfNoPhoneConnectedScreen();
            if (lastViewedScreenId == PhoneHmiConstants.SCREEN_ID_NO_PHONE_CONNECTED_PAGE
                    && deviceDataList != null && deviceDataList.isEmpty()) {
                // If last viewed screen is no phone connected and paired device list is empty,
                // then no need to changed the screen.
            } else if (!showStatus
                    && getPairedDeviceList() != null
                    && getPairedDeviceList().isEmpty()) {
                // CACDF-66306 : Historical data set to true during Ignition OFF->ON
                showNoPhoneConnectedPopup(true);
            } else {
                onChangeScreen(PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the sorted device list changes.
     * @param sortedDeviceList : Hold the sorted device list.
     */
    @Override
    public void onSortedDeviceListChanged(List<String> sortedDeviceList) {
        TraceLog.entryLog();
        Iterator<IDeviceDetailsView> iterator = mDeviceDetailsView.iterator();
        while (iterator.hasNext()) {
            IDeviceDetailsView deviceDetailsView = iterator.next();
            if (deviceDetailsView != null) {
                deviceDetailsView.onSortedDeviceListChanged(sortedDeviceList);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.DDP_OSDLC_DVC_DETAILS_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for handling the multi phone support status from service.
     * @param status : Multi phone support status.
     */
    @Override
    public void onMultiPhoneStatusChanged(boolean status) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_MULTI_PHONE_STATUS_CHANGED, status);
        Iterator<IDeviceDetailsView> iterator = mDeviceDetailsView.iterator();
        while (iterator.hasNext()) {
            IDeviceDetailsView deviceDetailsView = iterator.next();
            if (deviceDetailsView != null) {
                deviceDetailsView.onMultiPhoneStatusChanged(status);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_SETTINGS_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.DDP_OMPSC_IDVC_SETTINGS_VIEW_NULL);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief : This method is used for getting bluetooth discovery finished status from service
     * @param deviceDataList : List of found device list.
     */
    @Override
    public void onBluetoothDiscoveryFinished(List<DeviceData> deviceDataList) {
        TraceLog.entryLog();
        Iterator<IDeviceDetailsView> iterator = mDeviceDetailsView.iterator();
        while (iterator.hasNext()) {
            IDeviceDetailsView deviceDetailsView = iterator.next();
            if (deviceDetailsView != null) {
                deviceDetailsView.onBluetoothDiscoveryFinished(deviceDataList);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_SETTINGS_VIEW_IS_NULL);
            }
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Method to notify found device list to view
     * @param foundDeviceList : List of device found
     */
    @Override
    public void onBluetoothDeviceFound(List<DeviceData> foundDeviceList) {
        TraceLog.entryLog();
        Iterator<IDeviceDetailsView> iterator = mDeviceDetailsView.iterator();
        while (iterator.hasNext()) {
            IDeviceDetailsView deviceDetailsView = iterator.next();
            if (deviceDetailsView != null) {
                deviceDetailsView.onBluetoothDeviceFound(foundDeviceList);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_SETTINGS_VIEW_IS_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used notify bluetooth device capabilities updated
     * @param deviceId : Device MAC address.
     * @param profile : Projection profile
     */
    @Override
    public void showProjectionEnablePopup(String deviceId, int profile) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_SHOW_PROJECTION_ENABLE_POPUP, deviceId);
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_SHOW_PROJECTION_ENABLE_POPUP_PROFILE, profile);
        if (deviceId != null) {
            Map<String, DeviceData> pairedDevicesListMap = getPairedDevicesListMap();
            DeviceData deviceData = pairedDevicesListMap.get(deviceId);
            IPhoneModel phoneModel = PhoneBaseModel.getInstance();
            if (deviceData != null) {
                Context context = PhoneMainActivity.getAppContext();
                if (context == null) {
                    context = phoneModel.getContext();
                }
                mContext = context;
                //CACDF-13299 to refresh the paired device list.
                updateDeviceList();
                Intent intent = prepareProjectionBundle(deviceData, profile);
                Bundle bundle = intent.getExtras();
                if (bundle != null) {
                    if (bundle.containsKey(DeviceConstants.BUNDLE_POPUP_TYPE)) {
                        if (context != null && !isStartProjectionPopupShowing(bundle)) {
                            if (cancelAndShowStartProjectionPopup()) {
                                context.sendBroadcast(intent);
                            } else {
                                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "start projection popup not called");
                                sLogUtility.warn(PhoneHmiLogIds.PH_DDP_SHOW_PROJECTION_ENABLE_POPUP_NOT_STARTED);
                            }
                        } else {
                            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Context is null");
                        }
                    } else {
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "bundle is null");
                    }
                } else {
                    sLogUtility.warn(PhoneHmiLogIds.PH_DDP_SHOW_PROJECTION_ENABLE_POPUP_NO_BUNDLE_KEY);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "bundle does not have key");
                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.DDP_SPEP_ONBT_DVC_CAPBLTS_UPDTD_DVC_DATA_NULL);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DATA_NULL);
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.DDP_SPEP_ONBT_DVC_CAPBLTS_UPDTD_DVC_ID_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying tbm call state change.
     * @param eCallStatus : Represents the E call status.
     */
    @Override
    public void notifyTbmCallStateChanged(int eCallStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "NOTIFY TBM CALL STATUS ::  "
                + eCallStatus);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_NOTIFY_TBM_CALL_STATUS,
                eCallStatus);
        Iterator<IDeviceDetailsView> iterator = mDeviceDetailsView.iterator();
        while (iterator.hasNext()) {
            IDeviceDetailsView deviceDetailsView = iterator.next();
            if (deviceDetailsView != null) {
                deviceDetailsView.notifyTbmCallStateChanged(eCallStatus);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceDetailsView is null");
                sLogUtility.warn(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_UPDATE_LIST_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update device list.
     */
    @Override
    public void updateDeviceList() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceDetailsView "
                + mDeviceDetailsView);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_UPDATE_LIST_VIEW,
                "deviceDetailsView" + mDeviceDetailsView);
        Iterator<IDeviceDetailsView> iterator = mDeviceDetailsView.iterator();
        while (iterator.hasNext()) {
            IDeviceDetailsView deviceDetailsView = iterator.next();
            if (deviceDetailsView != null) {
                deviceDetailsView.updateListItems();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_UPDATE_LIST_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to change "Add Device" button state
     * @param enableStatus : If button state is true then enable "Add device" button otherwise disable.
     */
    @Override
    public void onAddDeviceButtonStateChanged(boolean enableStatus) {
        TraceLog.entryLog();
        Iterator<IDeviceDetailsView> iterator = mDeviceDetailsView.iterator();
        while (iterator.hasNext()) {
            IDeviceDetailsView deviceDetailsView = iterator.next();
            if (deviceDetailsView != null) {
                deviceDetailsView.onAddDeviceButtonStateChanged(enableStatus);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_SETTINGS_VIEW_IS_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to set reset auto connection value.
     * @param resetAutoConnection : represents reset auto connection
     */
    @Override
    public void setResetAutoConnection(boolean resetAutoConnection) {
        sLogUtility.info(PhoneHmiLogIds.DDP_SET_RESET_AUTO_CONNECTION, resetAutoConnection);
        mResetAutoConnection = resetAutoConnection;
    }

    /**
     * @brief This method is used to set reset auto connection value.
     * @return boolean : returns true, if  reset auto connection required
     */
    @Override
    public boolean getResetAutoConnection() {
        boolean isResetAutoConnectionNeeded = false;
        // fix for CACDF-70913
        // if last active package is phone/SOS/Assist Call,
        // then no need to perform reset auto-connection
        // reset auto-connection should be performed, when user performs module switch to phone.
        if (mResetAutoConnection && mModuleSwitchPackage != null) {
            isResetAutoConnectionNeeded = true;
        }
        sLogUtility.info(PhoneHmiLogIds.DDP_GET_RESET_AUTO_CONNECTION, isResetAutoConnectionNeeded);
        return isResetAutoConnectionNeeded;
    }

    /**
     * @brief Overridden function to No phone connected popup display status.
     * @return boolean : true if No phone connected popup displayed else false
     */
    @Override
    public boolean getNoPhoneConnectedStatus() {
        return mDeviceDetailsModel.getNoPhoneConnectedStatus();
    }

    /**
     * @brief This method is used to set the display status of Siri Not Available popup
     * @param siriStatus : represents the siri popup display status
     */
    @Override
    public void setSiriNotAvailableStatus(boolean siriStatus) {
        mDeviceDetailsModel.setSiriNotAvailableStatus(siriStatus);
    }

    /**
     * @brief Overridden function to get the display status of Siri Not Available popup
     * @return boolean : true if Siri not available popup displayed else false
     */
    @Override
    public boolean getSiriNotAvailableStatus() {
        return mDeviceDetailsModel.getSiriNotAvailableStatus();
    }

    /**
     * @brief Method to cancel all pairing popups.
     */
    @Override
    public void cancelAllPairingPopups() {
        TraceLog.entryLog();
        // Fix for CACDF-92722
        // Handled for 8.4 type.For 7", this is handled in CallDeviceCommonBaseFragment
        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            PopupServicePresenter.getInstance(mContext).cancelAllPairingPopups();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to stop active projection after pairing complete and user interaction
     */
    @Override
    public void stopProjectionOnPairingComplete() {
        TraceLog.entryLog();
        DeviceData deviceData = getCurrentPairedDeviceData();
        //FRRM-19225 : user performs pairing and if AA active in other device
        // when pairing complete, stop active AA
        if (deviceData != null) {
            int connectionStatusForAndroidAuto = deviceData.getProfileMap().get(PhoneHmiConstants
                    .KEY_ANDROID_AUTO_PROFILE);
            boolean isCarLifeActive = ProjectionDetailsPresenter.getInstance().isCarlifeProjectionActive();
            sLogUtility.info(PhoneHmiLogIds.DDP_STOP_ACTIVE_AA,
                    new Integer[]{connectionStatusForAndroidAuto, isCarLifeActive
                            ? PhoneHmiConstants.CONSTANT_ONE : PhoneHmiConstants.CONSTANT_ZERO});
            //check active projection is not carlife and AA is not active in same device
            if (isAnyProjectionActive() && !isCarLifeActive
                    && connectionStatusForAndroidAuto != PhoneHmiConstants.FUNCTION_STATE_CONNECT) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "stopactiveAA");
                ProjectionDetailsPresenter.getInstance().stopActiveProjection();
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "paired DeviceData is null");
            sLogUtility.warn(PhoneHmiLogIds.DDP_STOP_ACTIVE_AA, "paired DeviceData is null");
        }
        TraceLog.exitLog();

    }

    /**
     * @berief Method used to get topActivity
     * @return String : Returns the activity name.
     */
    @Override
    public String getTopActivity() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getTopActivity : "
                + mTopActivity);
        sLogUtility.info(PhoneHmiLogIds.DDP_GTA_PKG_NAME, mTopActivity);
        return mTopActivity;
    }

    /**
     * @berief Method used to get topActivity
     * @param  topActivity : activity name.
     */
    @Override
    public void setTopActivity(String topActivity) {
        TraceLog.entryLog();
        mTopActivity = topActivity;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setTopActivity : "
                + mTopActivity);
        TraceLog.exitLog();
    }

    /**
     * @brief Checks if any projection is active in this device
     * @param deviceId : Id of device
     * @return boolean : true if projection is active
     */
    @Override
    public boolean isProjectionActiveForDevice(int deviceId) {
        return mDeviceDetailsModel.isProjectionActiveForDevice(deviceId);
    }

    /**
     * @brief Method to set SWE event status for PU0065
     * @param swcEventStatus : boolean status,true if event is triggered from SWE key else false
     */
    @Override
    public void setSwcEventStatus(boolean swcEventStatus) {
        mIsSweEvent = swcEventStatus;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DDP setSWCEventStatus : " + mIsSweEvent);
        sLogUtility.info(PhoneHmiLogIds.DDP_SET_SWC_EVENT_STATUS, mIsSweEvent);
    }

    /**
     * @brief Method to get SWE event status for PU0065
     * @return boolean : true if event is triggered from SWE key else false
     */
    @Override
    public boolean getSwcEventStatus() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DDP getSWCEventStatus : " + mIsSweEvent);
        sLogUtility.info(PhoneHmiLogIds.DDP_GET_SWC_EVENT_STATUS, mIsSweEvent);
        return mIsSweEvent;
    }

    /**
     * @brief Method used to set global DND status forcefully to model class.
     * @param status : Represents the global DND status.
     */
    @Override
    public void setGlobalDndForceStatus(boolean status) {
        TraceLog.entryLog();
        mDeviceDetailsModel.setGlobalDndForceStatus(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Returns the global DND status.
     * @return boolean : Returns the global DND status.
     */
    @Override
    public boolean getGlobalDndStatus() {
        return mDeviceDetailsModel.getGlobalDndStatus();
    }

    /**
     * @brief Function used to set Menubar icon highlight and launch DM
     * @param packageName : indicates the package name
     */
    @Override
    public void launchDeviceManager(String packageName) {
        TraceLog.entryLog();
        if (mDeviceDetailsModel != null) {
            sLogUtility.info(PhoneHmiLogIds.DDP_SET_MENUBAR_PCKG_NAME, packageName);
            mDeviceDetailsModel.launchDeviceManager(packageName);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "DDP_SFH_mDeviceDetailsModel is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to set DM Phone bind status
     * @param bindStatus : bind status
     */
    @Override
    public void setDmPhoneBindStatus(boolean bindStatus) {
        TraceLog.entryLog();
        if (mDeviceDetailsModel != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DDP_setDmPhoneBindStatus: "
                    + bindStatus);
            sLogUtility.info(PhoneHmiLogIds.DDP_DMS_CONNECTED, bindStatus);
            mDeviceDetailsModel.setDmPhoneBindStatus(bindStatus);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "DDP_SDPBS_mDeviceDetailsModel is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Add device button enable/disable status.
     * @param enableStatus : enable status of Add device button
     */
    @Override
    public void setAddDeviceButtonState(boolean enableStatus) {
        TraceLog.entryLog();
        mDeviceDetailsModel.setAddDeviceButtonState(enableStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check whether any pairing dialogs are visible or not.
     * @return boolean : Status of pairing sequence dialogs.
     */
    @Override
    public boolean getPairingDialogShowStatus() {
        TraceLog.entryLog();
        boolean pairingDialogShowStatus = false;

        // Check for pairing pop up
        if (mContext != null) {
            pairingDialogShowStatus = PopupServicePresenter.getInstance(mContext).getPairingPopupShowStatus();
        } else {
            sLogUtility.warn(PhoneHmiLogIds.DDP_GPPSS_MCONTEXT_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "getPairingPopupShowStatus mContext is null");
        }

        // Check for inquiry dialog
        if (!pairingDialogShowStatus) {
            pairingDialogShowStatus = isInquiryDialogShowing();
        }

        sLogUtility.info(PhoneHmiLogIds.DDP_GPPSS_DIALOG_SHOW_STATUS, pairingDialogShowStatus);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "getPairingPopupShowStatus : " + pairingDialogShowStatus);
        TraceLog.exitLog();
        return pairingDialogShowStatus;
    }

    /**
     * @brief Method used to set Inquiry dialog shown status.
     * @param status : Inquiry dialog shown status.
     */
    @Override
    public void setInquiryDialogStatus(boolean status) {
        TraceLog.entryLog();
        mDeviceDetailsModel.setInquiryDialogStatus(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get Inquiry dialog shown status.
     * @return Boolean : Inquiry dialog shown status.
     */
    public boolean isInquiryDialogShowing() {
        TraceLog.entryLog();
        boolean inquiryDialogStatus = mDeviceDetailsModel.isInquiryDialogShowing();
        TraceLog.exitLog();
        return inquiryDialogStatus;
    }

    /**
     * @brief Function to notify application stop status to HMI
     * @param stopStatus : Represents the application stop status.
     */
    @Override
    public void notifyOnAppStopStatus(boolean stopStatus) {
        TraceLog.entryLog();
        if (stopStatus) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "AppStop:mMaxPairStatus"
                    + mMaxPairStatus);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "AppStop:mNewDeviceId"
                    + mNewDeviceId);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "AppStop:mIsWired"
                    + mIsWired);
            //fix for CACDF-62588
            //reset mResetAutoConnection value when AppStop status is received.
            setResetAutoConnection(false);
            mModuleSwitchPackage = null;
            mLastPackageNameOfTopActivity = null;
            sLogUtility.info(PhoneHmiLogIds.DDP_ON_APP_STOP_NEW_DEV_ID, mNewDeviceId);
            sLogUtility.info(PhoneHmiLogIds.DDP_ON_APP_STOP_MAX_PAIR_STATUS, new Integer[] {
                mIsWired ? PhoneHmiConstants.CONSTANT_ONE :
                    PhoneHmiConstants.CONSTANT_ZERO, mMaxPairStatus
                    ? PhoneHmiConstants.CONSTANT_ONE : PhoneHmiConstants.CONSTANT_ZERO});
            // If Max. pair popup is shown and Onappstop received in HMI, then newly added device is deleted
            if (mMaxPairStatus) {
                performClickNoMaxPaired(mNewDeviceId, mIsWired);
            }
            //Reset the pairing related timer-supporting profile changed timer(pair success to 10 seconds)
            mIsPairingSuccess = false;
            if (mProgressTimeHandler != null && mRunnable != null) {
                mProgressTimeHandler.removeCallbacks(mRunnable);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "mProgressTimeHandler or mRunnable is null");
                sLogUtility.warn(PhoneHmiLogIds.DDP_NOASS_MPRGRS_TIME_HNDLR_OR_MRNNBLE_NULL);
            }
            //Reset the pairing related timer-endless pairing timer(onProgress to 40 seconds)
            mPairingProgressCompleteStatus = true;
            if (mEndlessProgressTimeHandler != null && mPairingRunnable != null) {
                mEndlessProgressTimeHandler.removeCallbacks(mPairingRunnable);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_TIMER_NULL);
                sLogUtility.warn(PhoneHmiLogIds.DDP_NOASS_MENDLESS_PRGRS_TIME_HNDLR_OR_MPAIRING_RNNBLE_NULL);
            }
            //CACDF-125511 : Device inquiry and pairing popups not closed after IGN ON
            dismissInquiry();
            if (mContext != null) {
                PopupServicePresenter.getInstance(mContext).cancelAllPopups();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to close device inquiry fragment
     */
    private void dismissInquiry() {
        TraceLog.entryLog();
        if (mDeviceDetailsView != null) {
            Iterator<IDeviceDetailsView> iterator = mDeviceDetailsView.iterator();
            while (iterator.hasNext()) {
                IDeviceDetailsView deviceDetailsView = iterator.next();
                if (deviceDetailsView != null) {
                    deviceDetailsView.dismissInquiry();
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_VIEW_IS_NULL);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify btDevice capabilities change
     * @param deviceId : deviceId
     */
    @Override
    public void onBtDeviceCapabilitiesChanged(String deviceId) {
        TraceLog.entryLog();
        //CACDF-86074 : Caret symbol not updated.
        updateMenuBarIcon();
        if (mBtStatusListener != null) {
            mBtStatusListener.onBtDeviceCapabilitiesChanged(deviceId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Show popup to disconnect current projection
     * @param popupOkEventStatus : Next action after OK click in popup
     * @param bundle : bundle with popup data
     */
    @Override
    public void showProjectionDisconnectionPopup(int popupOkEventStatus, @Nullable Bundle bundle) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "showProjectionDisconnectionPopup popupOkEventStatus = ["
                + popupOkEventStatus + "], bundle = [" + bundle + "]");
        sLogUtility.info(PhoneHmiLogIds.DDP_SHOW_PROJECTION_DISCONNECTION_POPUP, popupOkEventStatus);
        String profile = checkActiveProjectionProfile(mContext);
        if (!profile.isEmpty() && !isProjectionSwitchPopupShowing()) {
            mProjectionSwitchConnectionHandler = new ProjectionSwitchConnectionPopupHandler(mContext, this);
            mProjectionSwitchConnectionHandler.setOkEventStatus(popupOkEventStatus);
            if (bundle == null) {
                bundle = new Bundle();
            }
            bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE,
                    PhoneHmiConstants.PhonePopupIds.PROJECTION_SWITCH_CONNECTION_POPUP);
            bundle.putString(PhoneHmiConstants.KEY_BUNDLE_PROJECTION_TYPE, profile);
            mProjectionSwitchConnectionHandler.showPopup(bundle);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "popup not triggered");
            sLogUtility.info(PhoneHmiLogIds.DDP_SHOW_PROJECTION_DISCONNECTION_POPUP_NOT_TRIGGERED);
            // If popup was not shown by any chance, continue pairing without disconnection popup
            if (bundle == null) {
                checkProjectionSupportForPairing();
            }
        }
    }

    /**
     * @brief Method used to check whether same popup is showing from different device.
     * @return boolean : Status of popup showing, false is popup not showing,true otherwise.
     */
    private boolean cancelAndShowStartProjectionPopup() {
        TraceLog.entryLog();
        boolean isPopupDisplayNecessary = false;
        if (StartProjectionPopupHandler.getReceiptInstanceMap().isEmpty()) {
            isPopupDisplayNecessary = true;
        } else if (StartProjectionPopupHandler.getReceiptInstanceMap().size() > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {

            HashMap<Integer, StartProjectionPopupHandler> receiptInstanceMap
                    = StartProjectionPopupHandler.getReceiptInstanceMap();
            Set<Integer> receiptList = receiptInstanceMap.keySet();
            for (Integer receipt : receiptList) {
                try {
                    boolean cancel = PopupManager.getInstance().cancel(receipt, true);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancel popup(" + receipt + ") = "
                            + "" + cancel);
                    sLogUtility.info(PhoneHmiLogIds
                            .PH_DDP_CANCEL_SHOW_START_PROJECTION_POPUP, receipt);
                    sLogUtility.info(PhoneHmiLogIds
                            .PH_DDP_CANCEL_SHOW_START_PROJECTION_POPUP_CANCEL, cancel);

                } catch (RemoteException e) {
                    TraceLog.exceptionLog("RemoteException", e);
                }
                isPopupDisplayNecessary = true;
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "StartProjectionPopupHandler."
                    + "sReceiptInstanceMap.size = 0");
            sLogUtility.info(PhoneHmiLogIds
                    .PH_DDP_CANCEL_SHOW_START_PROJECTION_POPUP_SIZE_ZERO);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "popup showing status:"
                + isPopupDisplayNecessary);
        sLogUtility.info(PhoneHmiLogIds
                .PH_DDP_CANCEL_SHOW_START_PROJECTION_POPUP_SHOWING_STATUS, isPopupDisplayNecessary);
        TraceLog.exitLog();
        return isPopupDisplayNecessary;
    }

    /**
     * @brief Prepare popup for switching projection
     * @param deviceData : Instance of {@link DeviceData}
     * @param profile : Profile type of projection
     */
    private Intent prepareProjectionBundle(DeviceData deviceData, int profile) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_PREPARE_PROJECTION_BUNDLE_PROFILE, profile);
        Intent intent = createExplicitIntent();
        if (deviceData != null) {
            int connectionManagerId = deviceData.getConnectionManagerDevId();
            String message = null;
            if (profile == DeviceConstants.PROFILE_ANDROID_AUTO) {
                message = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                        .DecideConnectionType.ENABLE_ANDROID_AUTO);
            } else if (profile == DeviceConstants.PROFILE_CAR_PLAY) {
                message = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                        .DecideConnectionType.ENABLE_CARPLAY);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Invalid profile = " + profile);
            }
            if (message != null) {
                Bundle bundle = new Bundle();
                bundle.putInt(DeviceConstants.BUNDLE_PROFILE_TYPE, profile);
                bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, connectionManagerId);
                bundle.putParcelable(DeviceConstants.BUNDLE_DEVICE_DATA, deviceData);
                bundle.putString(DeviceConstants.BUNDLE_POPUP_MESSAGE, message);
                intent.putExtra(DeviceConstants.BUNDLE_POPUP_TYPE, DeviceConstants.PopupType.START_PROJECTION_POPUP);
                intent.putExtra(DeviceConstants.EXTRA_POPUP_BUNDLE, bundle);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.DDP_PPB_MESSAGE_NULL);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "message is null");
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.DDP_PPB_DVC_DATA_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DATA_NULL);
        }
        TraceLog.exitLog();
        return intent;
    }

    /**
     * @brief Method to create explicit intent for the given implicit intent.
     * @return Intent : Instance of Intent.
     */
    private Intent createExplicitIntent() {
        TraceLog.entryLog();
        // Retrieve all Receivers that can match the given intent
        Intent intent = new Intent();
        intent.setAction(PHONE_BROADCAST_ACTION);
        PackageManager pm = mContext.getPackageManager();
        List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(intent,
                PhoneHmiConstants.DEFAULT_INDEX_ZERO);
        if (resolveInfoList == null || resolveInfoList.size() != PhoneHmiConstants.DEFAULT_INDEX_ONE) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "No Receivers found");

        } else {
            for (ResolveInfo resolveInfo : resolveInfoList) {
                intent = new Intent();
                ComponentName componentName = new
                        ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                        resolveInfo.activityInfo.name);
                intent.setComponent(componentName);
                intent.setAction(PHONE_BROADCAST_ACTION);
            }
        }
        TraceLog.exitLog();
        return intent;
    }

    /**
     * @brief The function is used to get connected device details.
     * @param deviceId : Device id of connected device.
     * @return DeviceData : Instance of DeviceData mainly contains battery level,signal strength etc.
     */
    @Override
    public DeviceData getConnectedDeviceDetails(String deviceId) {
        return mDeviceDetailsModel.getConnectedDeviceDetails(deviceId);
    }

    /**
     * @brief This method is used get the enable status of device.
     * @param deviceId : Contains the device Id
     * @return boolean : Return the HFP profile's enable status.
     */
    @Override
    public boolean getDeviceHfpEnableStatus(@NonNull String deviceId) {
        return mDeviceDetailsModel.getDeviceHfpEnableStatus(deviceId);
    }

    /**
     * @brief Overridden function used to get the replace requested device Id.
     * @return String: Replace requested device Id
     */
    @Override
    public String getIdRequestedForDisconnect() {
        return mDeviceDetailsModel.getIdRequestedForDisconnect();
    }

    /**
     * @brief Function used to notify the favorite device list changes.
     * @param favoriteDeviceList : Hold the favorite devices list.
     */
    @Override
    public void onFavoriteListChanged(List<String> favoriteDeviceList) {
        TraceLog.entryLog();
        Iterator<IFavoriteDeviceDetailsView> favoriteDeviceIterator = mFavoriteDeviceDetailsView.iterator();
        while (favoriteDeviceIterator.hasNext()) {
            IFavoriteDeviceDetailsView favoriteDeviceDetailsView = favoriteDeviceIterator.next();
            if (favoriteDeviceDetailsView != null) {
                favoriteDeviceDetailsView.onFavoriteDeviceListChanged(favoriteDeviceList);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.DDP_OFLC_DVC_DETAILS_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to get dnd status for a given device.
     * @param deviceId : represents the device id
     * @return boolean : returns dnd status.
     */
    @Override
    public boolean getDndStatus(String deviceId) {
        return mDeviceDetailsModel.getDndStatus(deviceId);
    }

    /**
     * @brief The function is used to set multi phone support status
     */
    @Override
    public void setMultiPhoneSupport(boolean multiPhoneSupport) {
        TraceLog.entryLog();
        mDeviceDetailsModel.setMultiPhoneSupport(multiPhoneSupport);
        TraceLog.exitLog();
    }

    /**
     * @brief The function is used to get multi phone support status
     * @return boolean : status of multi phone support
     */
    @Override
    public boolean getMultiPhoneSupport() {
        TraceLog.entryLog();
        boolean isMultiPhoneSupport = mDeviceDetailsModel.getMultiPhoneSupport();
        TraceLog.exitLog();
        return isMultiPhoneSupport;
    }

    /**
     * @brief Function used to get the supporting profile status of corresponding profile type.
     * @param deviceData : Contains the selected device details.
     * @param profileType : Contains the profile type.
     * @return boolean : Returns the supporting status of corresponding profile type.
     *                  If that profile type supports, then return true.
     *                  Otherwise false.
     */
    @Override
    public boolean getProfileSupportingStatus(@Nullable DeviceData deviceData,
                                              int profileType) {
        TraceLog.entryLog();
        boolean status = mDeviceDetailsModel.getProfileSupportingStatus(
                deviceData, profileType);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Function used to notify the decide profile connection type screen change.
     */
    @Override
    public void decideConnectionType() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.DDP_DECIDE_CONNECTION_TYPE);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "decideConnectionType");
        // Continue pairing without disconnection popup
        checkProjectionSupportForPairing();
        TraceLog.exitLog();
    }

    /**
     * @brief Check if pairing device has projection support. If there is, show popup to enable projection.
     *        Else show 'Make Favorite' popup
     */
    private void checkProjectionSupportForPairing() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "checkProjectionSupportForPairing");
        sLogUtility.info(PhoneHmiLogIds.DDP_CHECK_PROJECTION_SUPPORT_FOR_PAIRING);
        DeviceData deviceData = getCurrentPairedDeviceData();
        if (deviceData != null) {
            List<Integer> supportingProjectionList = ProjectionDetailsPresenter.getInstance()
                    .getSupportingProjection(deviceData);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "supportingProjectionList.size() : "
                    + supportingProjectionList.size());
            sLogUtility.info(
                    PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_DECIDE_CONNECTION_TYPE_SUPPORTING_PROJECTION_LIST_SIZE,
                    supportingProjectionList.size());
            setStartProjectionNeedToShowStatus(true);
            if (supportingProjectionList.isEmpty()) {
                handleMakeFavouriteScreen(false);
            } else {
                onChangeScreen(PhoneHmiConstants.SCREEN_ID_DECIDE_CONNECTION_TYPE);
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.DDP_CHECK_PROJECTION_SUPPORT_FOR_PAIRING_DEVICE_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to add the connection listener.
     * @param connectionListener : View class reference
     */
    @Override
    public void addConnectionListener(IConnectionStatusListener connectionListener) {
        TraceLog.entryLog();
        if (connectionListener != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "phonebook presenter connection listener added");
            sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_PRESENTER_CONNECTION_LISTENER_ADDED);
            mConnectionStatusListener.add(connectionListener);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is used to get the Hfp connection status changed.
     * @param deviceId : Paired device details.
     * @param status : Hfp status.
     */
    @Override
    public void onHfpStatusChanged(String deviceId, int status) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_ON_HFP_STATUS_CHANGED, deviceId);
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_ON_HFP_STATUS_CHANGED_STATUS, status);
        Iterator<IProfileDetailsView> profileDeviceIterator = mProfileDetailsView.iterator();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "Profile Details View " + mProfileDetailsView.toString());
        sLogUtility.info(PhoneHmiLogIds.DDP_PROFILE_DETAILS_VIEW, mProfileDetailsView.toString());

        while (profileDeviceIterator.hasNext()) {
            IProfileDetailsView profileDetailsView = profileDeviceIterator.next();
            if (profileDetailsView != null) {
                profileDetailsView.onHfpStatusChanged(deviceId, status);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.DDP_OHSC_DVC_DETAILS_VIEW_NULL);
            }
        }
        for (IConnectionStatusListener connectionStatusListener : mConnectionStatusListener) {
            if (connectionStatusListener != null) {
                connectionStatusListener.onHfpConnectionStatusChanged(deviceId, status);
            } else {
                sLogUtility.warn(
                        PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_ON_HFP_STATUS_CHANGE_CONNECTION_LISTENER_NULL);
            }
        }
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_HFP_PROFILE_STATUS_CONNECTED_POPUSHOW_STATUS,
                mDownloadDataPopupShowStatus.size());
        if (mDeviceDetailsModel.getMarketArea() == PhoneHmiConstants.MARKET_TYPE_EMEA
                && mDownloadDataPopupShowStatus.contains(deviceId)
                && status == PhoneHmiConstants.PROFILE_CONNECTED) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " HFP is now connected for"
                    + deviceId);
            sLogUtility.info(PhoneHmiLogIds.PH_DDP_HFP_PROFILE_STATUS_CONNECTED, deviceId);
            showDownloadDataPopup(deviceId);
        }
        // Fix for CACDF-62060, When HFP or Projection is connected in background, No Phone
        // connected popup need to be closed.
        if (status == DeviceConstants.ConnectionState.CONNECTED) {
            checkAndDismissNoPhoneConnectedPopup();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is used to dismiss no phone connected popup if HFP is connected.
     */
    private void checkAndDismissNoPhoneConnectedPopup() {
        TraceLog.entryLog();
        //if popup is already showing, then dismiss the popup.
        if (mDeviceDetailsModel != null && mDeviceDetailsModel.getNoPhoneConnectedStatus()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Dismiss No Phone connected popup");
            NoPhoneConnectedPopupHandler.cancelPopup();
        } else {
            sLogUtility.info(PhoneHmiLogIds.PHMI_DDP_HANDLE_NO_PHONE_POP_HFP_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is used to get the A2dp connection status changed.
     * @param deviceId : Paired device details.
     * @param status : A2dp status.
     */
    @Override
    public void onA2dpStatusChanged(String deviceId, int status) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_ON_A2DP_STATUS_CHANGED, deviceId);
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_ON_A2DP_STATUS_CHANGED_STATUS, status);
        Iterator<IProfileDetailsView> profileDeviceIterator = mProfileDetailsView.iterator();
        while (profileDeviceIterator.hasNext()) {
            IProfileDetailsView profileDetailsView = profileDeviceIterator.next();
            if (profileDetailsView != null) {
                profileDetailsView.onA2dpStatusChanged(deviceId, status);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.DDP_OA2SC_IPRFLE_DETAILS_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is used to get the AVRCP connection status changed.
     * @param deviceId : Paired device details.
     * @param status : Avrcp status.
     */
    @Override
    public void onAvrcpStatusChanged(String deviceId, int status) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_ON_AVRCP_STATUS_CHANGED_DEVICE_ID, deviceId);
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_ON_AVRCP_STATUS_CHANGED, status);
        Iterator<IProfileDetailsView> profileDeviceIterator = mProfileDetailsView.iterator();
        while (profileDeviceIterator.hasNext()) {
            IProfileDetailsView profileDetailsView = profileDeviceIterator.next();
            if (profileDetailsView != null) {
                profileDetailsView.onAvrcpStatusChanged(deviceId, status);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.DDP_OASC_IPRFLE_DETAILS_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is used to get the Projection connection status changed.
     * @param deviceId : Paired device details.
     * @param status : Projection status.
     * @param projectionType : type of projection used.
     */
    @Override
    public void onProjectionStatusChanged(String deviceId, int status, int projectionType) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_ON_PROJECTION_STATUS_CHANGED_DEVICE, deviceId);
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_ON_PROJECTION_STATUS_CHANGED,
                new Integer[]{status, projectionType});
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_ID + deviceId
                + " status : " + status + " projectionType : " + projectionType);
        Iterator<IProfileDetailsView> profileDeviceIterator = mProfileDetailsView.iterator();
        while (profileDeviceIterator.hasNext()) {
            IProfileDetailsView profileDetailsView = profileDeviceIterator.next();
            if (profileDetailsView != null) {
                profileDetailsView.onProjectionStatusChanged(deviceId, status, projectionType);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.DDP_OPSC_IPRFLE_DETAILS_VIEW_NULL);
            }
        }

        String pairingProcessingDeviceId = mDeviceDetailsModel.getPairingDeviceId();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mPairingProgressShowStatus : "
                + mPairingProgressShowStatus
                + " pairingProcessingDeviceId : " + pairingProcessingDeviceId);
        if (pairingProcessingDeviceId != null) {
            sLogUtility.info(
                    PhoneHmiLogIds.PH_DDP_ON_PROJECTION_STATUS_CHANGED_DEVICE_PAIRING_DEVICE,
                    pairingProcessingDeviceId);
        }

        if (mPairingProgressShowStatus
                && status == PhoneHmiConstants.ProjectionProfile.STATE_CONNECT
                && projectionType != DeviceConstants.PROFILE_CAR_LIFE
                && pairingProcessingDeviceId != null && deviceId != null
                && !pairingProcessingDeviceId.equals(deviceId)) {
            Context context = PhoneMainActivity.getAppContext();
            if (context != null) {
                mPairingProgressShowStatus = false;
                stopPairing(true);
                cancelBonding();
                PopupServicePresenter.getInstance(context).cancelAllPairingPopups();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "context is null");
                sLogUtility.warn(PhoneHmiLogIds.DDP_OPSC_CONTEXT_NULL);
            }
        } else {
            // CACDF-101597: if projection is active, close instances of DecideConnectionType popup
            if (status == PhoneHmiConstants.ProjectionProfile.STATE_CONNECT
                    && (projectionType == DeviceConstants.PROFILE_CAR_PLAY
                    || projectionType == DeviceConstants.PROFILE_ANDROID_AUTO)) {
                DecideConnectionTypeHandler.cancelAllInstances();
            }
        }
        //CACAQ-6765 - To remove switch connection popup when AA/ CP projection is disconnected
        if ((projectionType == PhoneHmiConstants.KEY_CAR_PLAY_PROFILE || projectionType
                == PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE) && status == PhoneHmiConstants
                .ProjectionProfile.STATE_DISCONNECT && ProjectionSwitchConnectionPopupHandler
                .getReceiptInstanceMap().size() > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            Set<Integer> receiptList = ProjectionSwitchConnectionPopupHandler
                    .getReceiptInstanceMap().keySet();
            for (Integer receipts : receiptList) {
                ProjectionSwitchConnectionPopupHandler popupHandler =
                        ProjectionSwitchConnectionPopupHandler.getReceiptInstanceMap().get(receipts);
                popupHandler.cancelPopup(receipts);
            }
        }

        // Fix for CACDF-62060, When HFP or Projection is connected in background, No Phone
        // connected popup need to be closed.
        if (status == DeviceConstants.ConnectionState.CONNECTED) {
            checkAndDismissNoPhoneConnectedPopup();
        }
        // CACDF-116352: When AndroidAuto becomes active, close projection error popup
        if (projectionType == PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE
                && status == DeviceConstants.ConnectionState.CONNECTED
                && ProjectionConnectionErrorPopupHandler.isShowing()) {
            ProjectionConnectionErrorPopupHandler.cancelPopup();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used set the connection requested device information.
     * @param deviceId : Device Id of connected requested device.
     * @param profileType : Profile type of connected requested device.
     */
    @Override
    public void setConnectionRequestedDevice(@Nullable String deviceId, int profileType) {
        TraceLog.entryLog();
        mDeviceDetailsModel.setConnectionRequestedDevice(deviceId, profileType);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used get the connection requested device information.
     * @return HashMap&lt;Integer, String&gt; : Returns the HashMap of connection requested device.
     */
    @Nullable
    @Override
    public HashMap<Integer, String> getConnectionRequestedDevice() {
        return mDeviceDetailsModel.getConnectionRequestedDevice();
    }

    /**
     * @brief This method is used for setting selected device id.
     * @param deviceId : Represents the device id.
     */
    @Override
    public void setUserSelectedId(String deviceId) {
        TraceLog.entryLog();
        mDeviceDetailsModel.setUserSelectedId(deviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief : onSeekBarProgressChanged
     */
    @Override
    public void onSeekBarProgressChanged(int i, int i1, int i2) {
        // Need to implement
    }

    /**
     * @brief Method will be triggered onStateChanged of popup
     * @param displayStatus :  Popup display status
     * @param textInfo :  Text info of the popup
     * @param receiptNumber : receipt number of the popup
     */
    @Override
    public void onStateChanged(int displayStatus, int textInfo, int receiptNumber) {
        TraceLog.log(PhoneHmiConstants.TAG,
                "displayStatus - " + displayStatus
                        + ", textInfo - " + textInfo
                        + ", receiptNumber - " + receiptNumber);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_ON_STATE_CHANGED_VALUES,
                new Integer[] {displayStatus, textInfo, receiptNumber},
                "onListViewGetView: " + "displayStatus: "
                        + displayStatus + "textInfo" + textInfo + "receiptNumber" + receiptNumber);
        if (mReceiptId == PhoneHmiConstants.INVALID_RECEIPT) {
            mReceiptId = receiptNumber;
        }

        if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            setPopupActiveStatus(false);
            PhoneFragmentPresenter.getInstance().clearPopupId(
                    PhoneHmiConstants.PhonePopupIds.SEARCH_POPUP, mReceiptId);
        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
            ConcurrentHashMap<Integer, Integer> popupList = PhoneFragmentPresenter.getInstance().getPopupList();
            popupList.put(PhoneHmiConstants.PhonePopupIds.SEARCH_POPUP, mReceiptId);
            PhoneFragmentPresenter.getInstance().setPopupList(popupList);
            setPopupActiveStatus(true);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayStatus is " + displayStatus);
        }


    }

    /**
     * @brief Method used for getting the market Type.
     * @return int : Returns the type of market.
     */
    @Override
    public int getMarketArea() {
        TraceLog.entryLog();
        int marketType = mDeviceDetailsModel.getMarketArea();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "marketType: "
                + marketType);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_GET_MARKET_AREA_MARKET_TYPE, marketType,
                "marketType: " + marketType);
        TraceLog.exitLog();
        return marketType;
    }

    /**
     * @brief Method to cancel bonding
     */
    @Override
    public void cancelBonding() {
        mDeviceDetailsModel.cancelBonding();
        mDeviceDetailsModel.setDevicePairStatus(false);
    }

    /**
     * @brief Method to get Projection status.
     * @return boolean : returns Projection status.
     */
    @Override
    public boolean isAnyProjectionActive() {
        return mDeviceDetailsModel.isAnyProjectionActive();
    }

    /**
     * @brief Method to check if any AA/CP is in connected or connecting state.
     * @return boolean : returns projection status.
     */
    @Override
    public boolean isAnyAaCpActiveOrConnecting() {
        return mDeviceDetailsModel.isAnyAaCpActiveOrConnecting();
    }

    /**
     * @brief Method to get carlife Projection status.
     * @return boolean : returns Projection status.
     */
    @Override
    public boolean isCarlifeProjectionActive() {
        return mDeviceDetailsModel.isCarlifeProjectionActive();
    }


    /**
     * @brief Method used to set device previous connection status.
     * @param connectionStatus : device previous connection status
     */
    @Override
    public void setDevicePreviousConnectionStatus(boolean connectionStatus) {
        mDeviceDetailsModel.setDevicePreviousConnectionStatus(connectionStatus);
    }

    /**
     * @brief Method used to get device previous connection status
     * @return boolean : device connection status.
     */
    @Override
    public boolean getDevicePreviousConnectionStatus() {
        return mDeviceDetailsModel.getDevicePreviousConnectionStatus();
    }

    /**
     * @brief Method to get is popup is active
     * @return true if popup is showing else false
     */
    @Override
    public boolean getIsPopupActive() {
        return mIsPopupActive;
    }

    /**
     * @brief Method to set popup is active or not
     * @param status : true if popup is showing else false
     */
    private void setPopupActiveStatus(boolean status) {
        mIsPopupActive = status;
    }

    /**
     * @brief Checks if same type of popup is already showing for the same device
     * @param popupBundle : Instance of {@link Bundle}
     * @return boolean : true if same popup is already showing
     */
    private boolean isStartProjectionPopupShowing(Bundle popupBundle) {
        TraceLog.entryLog();
        boolean isSamePopupShowing = false;
        if (popupBundle != null && popupBundle.containsKey(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID)) {
            int connectionManagerId = popupBundle.getInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectionManagerId = ["
                    + connectionManagerId + "]");
            sLogUtility.info(PhoneHmiLogIds.PH_DDP_IS_START_PROJECTION_POPUP_SHOWING, connectionManagerId);

            if (StartProjectionPopupHandler.getReceiptInstanceMap().size()
                    > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                HashMap<Integer, StartProjectionPopupHandler> receiptInstanceMap
                        = StartProjectionPopupHandler.getReceiptInstanceMap();
                Set<Integer> receiptList = receiptInstanceMap.keySet();
                for (Integer receipt : receiptList) {
                    StartProjectionPopupHandler startProjectionPopupHandler
                            = receiptInstanceMap.get(receipt);
                    if (startProjectionPopupHandler != null) {
                        Bundle bundle = startProjectionPopupHandler.getBundle();
                        if (bundle != null && bundle.containsKey(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID)
                                && connectionManagerId == bundle.getInt(
                                DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID)) {
                            isSamePopupShowing = true;
                            break;
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "startProjectionPopupHandler is null");
                        sLogUtility.warn(PhoneHmiLogIds.DDP_ISPPS_STRT_PRJCTN_POPUP_HNDLR_NULL);
                    }
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "StartProjectionPopupHandler."
                        + "sReceiptInstanceMap.size = 0");
                sLogUtility.info(PhoneHmiLogIds.PH_DDP_IS_START_PROJECTION_POPUP_SHOWING_RECEIPT_SIZE_ZERO);

            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "bundle is null or does not "
                    + "contain popup type or connectionManagerId");
            sLogUtility.warn(PhoneHmiLogIds.DDP_ISPPS_BUNDLE_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isStartProjectionPopupShowing = [" + isSamePopupShowing + "]");
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_IS_START_PROJECTION_POPUP_SHOWING_SAME, isSamePopupShowing);

        TraceLog.exitLog();
        return isSamePopupShowing;
    }

    /**
     * @brief Method triggered when user profile changes.
     * @param updateStatus : User profile changes status value.
     */
    @Override
    public void onPersonalAccountStatusChanged(int updateStatus) {
        TraceLog.entryLog();
        Iterator<IDeviceDetailsView> iterator = mDeviceDetailsView.iterator();
        while (iterator.hasNext()) {
            IDeviceDetailsView deviceDetailsView = iterator.next();
            if (deviceDetailsView != null) {
                deviceDetailsView.onPersonalAccountStatusChanged(updateStatus);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.DDP_OPASC_DVC_DETAILS_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Makes the given device favorite
     * @param favouriteIndex : Index of favorite
     * @param isFromProjectionEnablePopupOk : true if it is called from Projection
     *                                    enable popup OK button click
     */
    @Override
    public void makeFavourite(int favouriteIndex, boolean isFromProjectionEnablePopupOk) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "makeFavourite favouriteIndex = [" + favouriteIndex + "]"
                + " isFromProjectionEnablePopupOk " + isFromProjectionEnablePopupOk);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_MAKE_FAVOURITE_FAVOURITE_INDEX,
                new Integer[]{favouriteIndex, isFromProjectionEnablePopupOk
                        ? PhoneHmiConstants.CONSTANT_ONE : PhoneHmiConstants.CONSTANT_ZERO});
        DeviceData deviceData = mDeviceDetailsModel.getCurrentPairedDeviceData();
        if (deviceData != null) {
            String deviceAddress = deviceData.getDeviceId();
            mDeviceDetailsModel.setFavoriteDevice(favouriteIndex, deviceAddress);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, deviceAddress + " set as favourite device");
            sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_MAKE_FAVOURITE_DEVICE_ADDRESS, deviceAddress,
                    "set as favourite device : " + deviceAddress);
            // If makeFavourite is triggered from projection enable popup "OK" button then don't show pairing
            // success screen. Show pairing success screen when makeFavourite triggered from after projection enable
            // popup "Cancel" button or if device doesn't support projection.
            if (!isFromProjectionEnablePopupOk) {
                handleSuccessScreen();
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DATA_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DDP_MF_DVC_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method request to play alert tone based on the tone type.
     */
    @Override
    public void playBonkTone() {
        TraceLog.entryLog();
        mDeviceDetailsModel.playBonkTone();
        TraceLog.exitLog();
    }

    /**
     * @brief This method request to play rejection tone based on the tone type.
     */
    @Override
    public void playRejectionTone() {
        TraceLog.entryLog();
        mDeviceDetailsModel.playRejectionTone();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to change active phone
     * @param deviceId : Value of deviceid
     */
    @Override
    public void onActivePhoneChangeInDisconnection(String deviceId) {
        if (mPhoneBookModel != null) {
            mPhoneBookModel.onActivePhoneChangeInDisconnection(deviceId);
        }
        if (mRecentsModel != null) {
            mRecentsModel.onActivePhoneChangeInDisconnection(deviceId);
        }
    }

    /**
     * @brief Method used to check if switch projection popup need to show if
     * @param deviceData : Instance of Device data.
     */
    private void checkForSwitchConnPopupForSettingsConnectionClick(@NonNull DeviceData deviceData, int currentProfile,
                                                                   int screenId) {
        TraceLog.entryLog();
        mScreenId = screenId;
        int connectionStatusForCarplay = deviceData.getProfileMap().get(PhoneHmiConstants
                .KEY_CAR_PLAY_PROFILE);
        int connectionStatusForAndroidAuto = deviceData.getProfileMap().get(PhoneHmiConstants
                .KEY_ANDROID_AUTO_PROFILE);
        sLogUtility.info(PhoneHmiLogIds.CFSCPFSCC_CONN_STATUS_AA,
                new Integer[]{connectionStatusForCarplay, connectionStatusForAndroidAuto});
        TraceLog.log(PhoneHmiConstants.TAG, "connectionStatusForCarplay "
                + connectionStatusForCarplay + "connectionStatusForAndroidAuto"
                + connectionStatusForAndroidAuto);
        TraceLog.log(PhoneHmiConstants.TAG,
                "checkForSwitchConnPopupForSettingsConnectionClick() called with: "
                        + "deviceData = [" + deviceData + "], currentProfile = [" + currentProfile + "], "
                        + "screenId = [" + screenId + "]" + "isAnyProjectionActive()" + isAnyProjectionActive());
        sLogUtility.info(PhoneHmiLogIds.SWITCH_CON_POPUP_CURR_PROFILE, currentProfile);
        // Check any projection connection is active or not
        if (!isAnyProjectionActive()) {

            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "no projection active");
            if (currentProfile == PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE) {
                ProjectionDetailsPresenter.getInstance().startProjection(deviceData,
                        PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE);
            } else if (currentProfile == PhoneHmiConstants.KEY_CAR_PLAY_PROFILE) {
                ProjectionDetailsPresenter.getInstance().startProjection(deviceData,
                        PhoneHmiConstants.KEY_CAR_PLAY_PROFILE);
            } else if (currentProfile == PhoneHmiConstants.KEY_HFP_PROFILE) {
                decideConnectionProcess(deviceData, false, screenId, true);
                //CACDF-31105 - A2DP always getting connected but HFP does not.
                HashMap<Integer, Boolean> profileEnableStatus = deviceData.getProfileEnableStatus();
                if (profileEnableStatus.containsKey(PhoneHmiConstants.KEY_A2DP_PROFILE)
                        && profileEnableStatus.get(PhoneHmiConstants.KEY_A2DP_PROFILE)) {
                    changeFunctionIconState(deviceData.getDeviceId(), PhoneHmiConstants.FUNCTION_MEDIA,
                            PhoneHmiConstants.FUNCTION_STATE_CONNECT);
                }
            } else if (currentProfile == PhoneHmiConstants.KEY_A2DP_PROFILE) {
                changeFunctionIconState(deviceData.getDeviceId(), PhoneHmiConstants.FUNCTION_MEDIA,
                        PhoneHmiConstants.FUNCTION_STATE_CONNECT);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "currentProfile is " + currentProfile);
            }
        } else {
            mProjectionSwitchConnectionHandler =
                    new ProjectionSwitchConnectionPopupHandler(mContext, this);
            int activeProjection = ProjectionDetailsPresenter.getInstance().getActiveProjectionProfile();
            TraceLog.log(PhoneHmiConstants.TAG, "active projection"
                    + activeProjection);
            sLogUtility.info(PhoneHmiLogIds.CHECK_CONN_POPUP_ACTIVE_PROJ, activeProjection);
            sLogUtility.info(PhoneHmiLogIds.CHECK_CONN_POPUP_ACTIVE_PROJ_DEV_ID, getActiveProjectionDeviceId());
            sLogUtility.info(PhoneHmiLogIds.CHECK_CONN_POPUP_DEV_ID, deviceData.getDeviceId());
            TraceLog.log(PhoneHmiConstants.TAG,
                    "checkForSwitchConnPopupForSettingsConnectionClick() called with: "
                            + "deviceId = [" + deviceData.getDeviceId() + "], "
                            + "projactiveDeviceId = [" + getActiveProjectionDeviceId() + "]");

            if (!getActiveProjectionDeviceId().equals(deviceData.getDeviceId())) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "projection active on different device");
                // CACPG-9119 : When User select BTSA icon of any device other than the device having active projection,
                // It is required to request BTSA connection for that device.
                if (activeProjection == DeviceConstants.PROFILE_CAR_LIFE) {

                    if (currentProfile == PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE
                            || currentProfile == PhoneHmiConstants.KEY_CAR_PLAY_PROFILE) {

                        if (currentProfile == PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE) {
                            mProjectionSwitchConnectionHandler.setOkEventStatus(PhoneHmiConstants
                                    .ProjectionSwitchStatus.SETTINGS_CONNECT_ANDROID_CLICK);
                        } else {
                            mProjectionSwitchConnectionHandler.setOkEventStatus(PhoneHmiConstants
                                    .ProjectionSwitchStatus.SETTINGS_CONNECT_CARPLAY_CLICK);
                        }

                        Bundle bundle = new Bundle();
                        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, PhoneHmiConstants.PhonePopupIds
                                .PROJECTION_SWITCH_CONNECTION_POPUP);
                        String profile = checkActiveProjectionProfile(mContext);
                        if (!profile.equalsIgnoreCase(PhoneHmiConstants.EMPTY_LIST_ITEM_NAME)
                                && !isProjectionSwitchPopupShowing()) {
                            bundle.putString(PhoneHmiConstants.KEY_BUNDLE_PROJECTION_TYPE, profile);
                            mProjectionSwitchConnectionHandler.showPopup(bundle);
                        }
                    } else {
                        if (currentProfile == PhoneHmiConstants.KEY_HFP_PROFILE) {
                            decideConnectionProcess(deviceData, false, screenId, true);
                            //CACDF-31105 - A2DP always getting connected but HFP does not.
                            HashMap<Integer, Boolean> profileEnableStatus = deviceData.getProfileEnableStatus();
                            if (profileEnableStatus.containsKey(PhoneHmiConstants.KEY_A2DP_PROFILE)
                                    && profileEnableStatus.get(PhoneHmiConstants.KEY_A2DP_PROFILE)) {
                                changeFunctionIconState(deviceData.getDeviceId(), PhoneHmiConstants.FUNCTION_MEDIA,
                                        PhoneHmiConstants.FUNCTION_STATE_CONNECT);
                            }
                        } else if (currentProfile == PhoneHmiConstants.KEY_A2DP_PROFILE) {
                            changeFunctionIconState(deviceData.getDeviceId(), PhoneHmiConstants.FUNCTION_MEDIA,
                                    PhoneHmiConstants.FUNCTION_STATE_CONNECT);
                        } else {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "currentProfile is " + currentProfile);
                        }
                    }

                } else {
                    if (currentProfile == PhoneHmiConstants.KEY_A2DP_PROFILE) {

                        //CACAQ-9253 : To Support Projection and BTSA at same time
                        boolean isWirelessCpActiveAndHasWifiMode = ProjectionDetailsPresenter.getInstance()
                                .isWirelessCpWifeModeSupportedDeviceActive();
                        TraceLog.log(PhoneHmiConstants.TAG, "isWirelessCpActiveAndHasWifiMode "
                                + isWirelessCpActiveAndHasWifiMode);
                        sLogUtility.info(PhoneHmiLogIds.PH_DDP_WIRELESS_WIFI_STATUS,
                                isWirelessCpActiveAndHasWifiMode);
                        if (isWirelessCpActiveAndHasWifiMode) {
                            mProjectionSwitchConnectionHandler.setOkEventStatus(PhoneHmiConstants
                                    .ProjectionSwitchStatus.A2DP_CLICK);
                            Bundle bundle = new Bundle();
                            bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, PhoneHmiConstants.PhonePopupIds
                                    .PROJECTION_SWITCH_CONNECTION_POPUP);
                            String profile = checkActiveProjectionProfile(mContext);
                            if (!profile.equalsIgnoreCase(PhoneHmiConstants.EMPTY_LIST_ITEM_NAME)
                                    && !isProjectionSwitchPopupShowing()) {
                                bundle.putString(PhoneHmiConstants.KEY_BUNDLE_PROJECTION_TYPE, profile);
                                mProjectionSwitchConnectionHandler.showPopup(bundle);
                            }
                        } else {
                            changeFunctionIconState(deviceData.getDeviceId(), PhoneHmiConstants.FUNCTION_MEDIA,
                                    PhoneHmiConstants.FUNCTION_STATE_CONNECT);
                        }
                    } else {
                        if (currentProfile == PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE) {
                            mProjectionSwitchConnectionHandler.setOkEventStatus(PhoneHmiConstants
                                    .ProjectionSwitchStatus.SETTINGS_CONNECT_ANDROID_CLICK);
                        } else if (currentProfile == PhoneHmiConstants.KEY_CAR_PLAY_PROFILE) {
                            mProjectionSwitchConnectionHandler.setOkEventStatus(PhoneHmiConstants
                                    .ProjectionSwitchStatus.SETTINGS_CONNECT_CARPLAY_CLICK);
                        } else if (currentProfile == PhoneHmiConstants.KEY_HFP_PROFILE) {
                            mProjectionSwitchConnectionHandler.setOkEventStatus(PhoneHmiConstants
                                    .ProjectionSwitchStatus.HFP_CLICK);
                        } else {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "projection active:"
                                    + currentProfile);
                        }
                        Bundle bundle = new Bundle();
                        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, PhoneHmiConstants.PhonePopupIds
                                .PROJECTION_SWITCH_CONNECTION_POPUP);
                        String profile = checkActiveProjectionProfile(mContext);
                        if (!profile.equalsIgnoreCase(PhoneHmiConstants.EMPTY_LIST_ITEM_NAME)
                                && !isProjectionSwitchPopupShowing()) {
                            bundle.putString(PhoneHmiConstants.KEY_BUNDLE_PROJECTION_TYPE, profile);
                            mProjectionSwitchConnectionHandler.showPopup(bundle);
                        }
                    }
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "projection active on requested device");
                // CACAQ-9119: When User select BTSA icon of any device having active projection (CP/ AA),
                // it is required to request BTSA connection for that device and stop projection profile connection

                if (activeProjection == DeviceConstants.PROFILE_CAR_LIFE) {
                    if (currentProfile == PhoneHmiConstants.KEY_HFP_PROFILE) {
                        HashMap<Integer, Boolean> profileEnableStatus = deviceData.getProfileEnableStatus();
                        if (profileEnableStatus.containsKey(PhoneHmiConstants.KEY_A2DP_PROFILE)
                                && profileEnableStatus.get(PhoneHmiConstants.KEY_A2DP_PROFILE)) {
                            mProjectionSwitchConnectionHandler.setOkEventStatus(PhoneHmiConstants
                                    .ProjectionSwitchStatus.HFP_CLICK);
                            Bundle bundle = new Bundle();
                            bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, PhoneHmiConstants.PhonePopupIds
                                    .PROJECTION_SWITCH_CONNECTION_POPUP);
                            String profile = checkActiveProjectionProfile(mContext);
                            if (!profile.equalsIgnoreCase(PhoneHmiConstants.EMPTY_LIST_ITEM_NAME)
                                    && !isProjectionSwitchPopupShowing()) {
                                bundle.putString(PhoneHmiConstants.KEY_BUNDLE_PROJECTION_TYPE, profile);
                                mProjectionSwitchConnectionHandler.showPopup(bundle);
                            }
                        } else {
                            decideConnectionProcess(deviceData, false, screenId, true);
                        }


                    } else  {
                        if (currentProfile == PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE) {
                            mProjectionSwitchConnectionHandler.setOkEventStatus(PhoneHmiConstants
                                    .ProjectionSwitchStatus.SETTINGS_CONNECT_ANDROID_CLICK);
                        } else if (currentProfile == PhoneHmiConstants.KEY_CAR_PLAY_PROFILE) {
                            mProjectionSwitchConnectionHandler.setOkEventStatus(PhoneHmiConstants
                                    .ProjectionSwitchStatus.SETTINGS_CONNECT_CARPLAY_CLICK);
                        }  else if (currentProfile == PhoneHmiConstants.KEY_A2DP_PROFILE) {
                            mProjectionSwitchConnectionHandler.setOkEventStatus(PhoneHmiConstants
                                    .ProjectionSwitchStatus.A2DP_CLICK);
                        } else {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    "current profile" + currentProfile);
                        }
                        Bundle bundle = new Bundle();
                        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, PhoneHmiConstants.PhonePopupIds
                                .PROJECTION_SWITCH_CONNECTION_POPUP);
                        String profile = checkActiveProjectionProfile(mContext);
                        if (!profile.equalsIgnoreCase(PhoneHmiConstants.EMPTY_LIST_ITEM_NAME)
                                && !isProjectionSwitchPopupShowing()) {
                            bundle.putString(PhoneHmiConstants.KEY_BUNDLE_PROJECTION_TYPE, profile);
                            mProjectionSwitchConnectionHandler.showPopup(bundle);
                        }
                    }
                } else {
                    if (currentProfile == PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE) {
                        ProjectionDetailsPresenter.getInstance().startProjection(deviceData,
                                PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE);
                    } else if (currentProfile == PhoneHmiConstants.KEY_CAR_PLAY_PROFILE) {
                        ProjectionDetailsPresenter.getInstance().startProjection(deviceData,
                                PhoneHmiConstants.KEY_CAR_PLAY_PROFILE);
                    } else if (currentProfile == PhoneHmiConstants.KEY_HFP_PROFILE) {
                        decideConnectionProcess(deviceData, false, screenId, true);
                        //CACDF-31105 - A2DP always getting connected but HFP does not.
                        HashMap<Integer, Boolean> profileEnableStatus = deviceData.getProfileEnableStatus();
                        if (profileEnableStatus.containsKey(PhoneHmiConstants.KEY_A2DP_PROFILE)
                                && profileEnableStatus.get(PhoneHmiConstants.KEY_A2DP_PROFILE)) {
                            changeFunctionIconState(deviceData.getDeviceId(), PhoneHmiConstants.FUNCTION_MEDIA,
                                    PhoneHmiConstants.FUNCTION_STATE_CONNECT);
                        }
                    } else if (currentProfile == PhoneHmiConstants.KEY_A2DP_PROFILE) {
                        changeFunctionIconState(deviceData.getDeviceId(), PhoneHmiConstants.FUNCTION_MEDIA,
                                PhoneHmiConstants.FUNCTION_STATE_CONNECT);
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "currentprofile" + currentProfile);
                    }
                }

            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get active projection device id
     * @return device id of the active projection device will be returned.
     */
    private String getActiveProjectionDeviceId() {
        TraceLog.entryLog();
        String deviceId = PhoneHmiConstants.EMPTY_LIST_ITEM_NAME;
        List<DeviceData> deviceDataListCarplay = getConnectedDevices(PhoneHmiConstants
                .KEY_CAR_PLAY_PROFILE);
        if (deviceDataListCarplay != null && !deviceDataListCarplay.isEmpty()) {
            deviceId = deviceDataListCarplay.get(PhoneHmiConstants.DEVICE_INDEX_ZERO).getDeviceId();
        }

        if (deviceId.equalsIgnoreCase(PhoneHmiConstants.EMPTY_LIST_ITEM_NAME)) {
            List<DeviceData> deviceDataListAndroidAuto = getConnectedDevices(PhoneHmiConstants
                    .KEY_ANDROID_AUTO_PROFILE);
            if (deviceDataListAndroidAuto != null && !deviceDataListAndroidAuto.isEmpty()) {
                deviceId = deviceDataListAndroidAuto
                        .get(PhoneHmiConstants.DEVICE_INDEX_ZERO).getDeviceId();
            }
        }

        //Fix for switch popup not shown for carlife.
        if (deviceId.equalsIgnoreCase(PhoneHmiConstants.EMPTY_LIST_ITEM_NAME)) {
            List<DeviceData> deviceDataListCarlife = getConnectedDevices(PhoneHmiConstants
                    .KEY_CAR_LIFE_PROFILE);
            if (deviceDataListCarlife != null && !deviceDataListCarlife.isEmpty()) {
                deviceId = deviceDataListCarlife
                        .get(PhoneHmiConstants.DEVICE_INDEX_ZERO).getDeviceId();
            }
        }

        //Fix for CACDF-50784
        //In certain cases device id will still be empty at this case we fetch device id from service
        if (deviceId.equals(PhoneHmiConstants.EMPTY_LIST_ITEM_NAME)) {
            deviceId = ProjectionDetailsPresenter.getInstance()
                    .getActiveProjectionDeviceId();
        }

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "getActiveProjectionDeviceId deviceId : " + deviceId);
        TraceLog.exitLog();
        return deviceId;
    }

    /**
     * @brief Method used to get the current profile
     * @return String : Active profile of the projection device.
     * @param context : Instance of Context.
     */
    @Override
    public String checkActiveProjectionProfile(Context context) {
        TraceLog.entryLog();
        String profileValue = PhoneHmiConstants.EMPTY_LIST_ITEM_NAME;
        List<DeviceData> deviceDataListCarplay
                = getConnectedDevices(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE);
        if (deviceDataListCarplay != null && !deviceDataListCarplay.isEmpty()) {
            profileValue = PhoneUtilities.getResourceString(context,
                    PhoneStringConstants.SWITCH_PROJECTION_CONN_CARPLAY);
        }
        if (profileValue.equalsIgnoreCase(PhoneHmiConstants.EMPTY_LIST_ITEM_NAME)) {
            List<DeviceData> deviceDataListAndroidAuto
                    = getConnectedDevices(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE);
            if (deviceDataListAndroidAuto != null && !deviceDataListAndroidAuto.isEmpty()) {
                profileValue = PhoneUtilities.getResourceString(context,
                        PhoneStringConstants.SWITCH_PROJECTION_CONN_ANDROID_AUTO);
            }
        }
        if (profileValue.equalsIgnoreCase(PhoneHmiConstants.EMPTY_LIST_ITEM_NAME)) {
            List<DeviceData> deviceDataListCarLife = getConnectedDevices(PhoneHmiConstants.KEY_CAR_LIFE_PROFILE);
            if (deviceDataListCarLife != null && !deviceDataListCarLife.isEmpty()) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "device DataListCarLife size " + deviceDataListCarLife.size());
                profileValue =  PhoneUtilities.getResourceString(context,
                        PhoneStringConstants.SWITCH_PROJECTION_CONN_CARLIFE);
            }
        }
        /*In some rare case the profile value will be empty in that case it will directly fetch the
          profile value from service in below code snippet
        */
        if (profileValue.equalsIgnoreCase(PhoneHmiConstants.EMPTY_LIST_ITEM_NAME)) {
            int profile = ProjectionDetailsPresenter.getInstance().getActiveProjectionProfile();
            if (profile != PhoneHmiConstants.KEY_PROJECTION_INVALID) {
                if (profile == DeviceConstants.PROFILE_CAR_PLAY) {
                    profileValue = PhoneUtilities.getResourceString(context,
                            PhoneStringConstants.SWITCH_PROJECTION_CONN_CARPLAY);
                } else if (profile == DeviceConstants.PROFILE_ANDROID_AUTO) {
                    profileValue = PhoneUtilities.getResourceString(context,
                            PhoneStringConstants.SWITCH_PROJECTION_CONN_ANDROID_AUTO);
                } else if (profile == DeviceConstants.PROFILE_CAR_LIFE) {
                    profileValue = PhoneUtilities.getResourceString(context,
                            PhoneStringConstants.SWITCH_PROJECTION_CONN_CARLIFE);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "ActiveProjectionProfileValue : " + profileValue);
                }
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "checkActiveProjectionProfile profileValue : " + profileValue);
        sLogUtility.info(PhoneHmiLogIds.ACTIVE_PROJ_PROFILE, profileValue);
        TraceLog.exitLog();
        return profileValue;
    }

    /*
     * @brief Method to set receipt number of pop up.
     */
    @Override
    public void setReceiptNumber(int receipt) {
        mReceiptNumber = receipt;
    }

    /*
     * @brief Method to get receipt number of pop up.
     */
    @Override
    public int getReceiptNumber() {
        return mReceiptNumber;
    }

    /**
     * @brief Method used to get the active device details.
     * @return String : deviceId
     */
    @Override
    public String getActivePhoneData() {
        TraceLog.entryLog();
        String deviceId = PhoneHmiConstants.STRING_EMPTY;
        // get the sorted list of connected devices for setting the tab order
        List<String> deviceDataList = getSortedConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE);
        String activeDeviceIdFromDdp = getActivePhone();
        boolean isMultiPhoneSupportEnabled = getMultiPhoneSupport();
        sLogUtility.info(PhoneHmiLogIds.DDP_ACTIVE_DEVICE_FRM_DDP, activeDeviceIdFromDdp);
        sLogUtility.info(PhoneHmiLogIds.DDP_IS_MULTI_PHONE_ENABLED, isMultiPhoneSupportEnabled);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "DDP :: connected deviceList :: " + deviceDataList);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "DDP :: activeDeviceIdFromDdp :: " + activeDeviceIdFromDdp
                        + "isMultiPhoneSupportEnabled :: " + isMultiPhoneSupportEnabled);
        if (deviceDataList != null && !deviceDataList.isEmpty() && (!isAnyProjectionActive()
                || ProjectionDetailsPresenter.getInstance()
                .getActiveProjectionProfile() == DeviceConstants.PROFILE_CAR_LIFE)) {
            String primaryDeviceId = deviceDataList
                    .get(PhoneHmiConstants.DEFAULT_DEVICE_INDEX);
            sLogUtility.info(PhoneHmiLogIds.DDP_PRIMARY_DEVICE, primaryDeviceId);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DDP :: primaryDeviceId :: " + primaryDeviceId);
            // Check the multiphone support availability status
            if (isMultiPhoneSupportEnabled) {
                if (deviceDataList.size() == PhoneHmiConstants.CONNECTED_DEVICE_ONE) {
                    if (activeDeviceIdFromDdp != null && !activeDeviceIdFromDdp.isEmpty()
                            && activeDeviceIdFromDdp.equals(primaryDeviceId)) {
                        deviceId = primaryDeviceId;
                    } else {
                        sLogUtility.warn(PhoneHmiLogIds.ACTIVE_PHONE_FRM_DDP_NULL);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "DDP :: mActivePhone from DDP is null or not same device");
                    }
                } else if (deviceDataList.size() > PhoneHmiConstants.CONNECTED_DEVICE_ONE) {
                    String secondaryDeviceId = deviceDataList
                            .get(PhoneHmiConstants.DEFAULT_INDEX_ONE);
                    sLogUtility.info(PhoneHmiLogIds.PMBS_SECONDARY_DEVICE, secondaryDeviceId);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "DDP :: primaryDeviceId :: " + primaryDeviceId);

                    if (activeDeviceIdFromDdp != null && !activeDeviceIdFromDdp.isEmpty()) {
                        if (activeDeviceIdFromDdp.equals(primaryDeviceId)) {
                            deviceId = primaryDeviceId;
                        } else if (activeDeviceIdFromDdp.equals(secondaryDeviceId)) {
                            deviceId = secondaryDeviceId;
                        } else {
                            sLogUtility.warn(PhoneHmiLogIds.DDP_NO_ACTIVE_PHONE);
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    "DDP :: No ActivePhone ");
                        }
                    } else {
                        sLogUtility.warn(PhoneHmiLogIds.ACTIVE_PHONE_FRM_DDP_NULL);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "DDP :: mActivePhone from DDP is null");
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "device list size" + deviceDataList.size());
                }
            } else {
                if (activeDeviceIdFromDdp != null && !activeDeviceIdFromDdp.isEmpty()
                        && activeDeviceIdFromDdp.equals(primaryDeviceId)) {
                    deviceId = primaryDeviceId;
                } else {
                    sLogUtility.warn(PhoneHmiLogIds.ACTIVE_PHONE_FRM_DDP_NULL);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "DDP :: mActivePhone from DDP is null or not same device");
                }
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.DDP_NO_PHONE_CONNECTED);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DDP :: No phone connected");
        }

        sLogUtility.info(PhoneHmiLogIds.DDP_ACTIVE_DEVICE, deviceId);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "DDP :: ActiveDeviceId :: " + deviceId);
        TraceLog.exitLog();
        return deviceId;
    }

    /**
     * @brief Invoked when popup show method is invoked to popup service
     * @return  : get siri eyes status where the popup event need to be handled.
     */
    @Override
    public boolean getSiriStatus() {
        return mDeviceDetailsModel.getSiriStatus();
    }

    @Override
    public void callStatusChanged(List<CallData> callDataList) {
        TraceLog.entryLog();
        if (mDeviceDetailsModel != null) {
            mDeviceDetailsModel.callStatusChanged(callDataList);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Invoked when popup show method is invoked to popup service
     * @param status : status where the popup event need to be handled.
     */
    @Override
    public void onProjectionPopupOkEventTriggered(int status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onProjectionPopupOkEventTriggered " + status);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_PROJECTION_OK_EVENT_STATUS, status);
        if (mDeviceDataForProjectionSwitchPopup != null) {
            switch (status) {
                case PhoneHmiConstants.ProjectionSwitchStatus.SETTINGS_CONNECT_ANDROID_CLICK:
                    ProjectionDetailsPresenter.getInstance()
                            .startProjection(mDeviceDataForProjectionSwitchPopup,
                            PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE);

                    mProjectionSwitchConnectionHandler.setOkEventStatus(PhoneHmiConstants
                            .ProjectionSwitchStatus.DEFAULT_STATUS);
                    break;
                case PhoneHmiConstants.ProjectionSwitchStatus.SETTINGS_CONNECT_CARPLAY_CLICK:
                    ProjectionDetailsPresenter.getInstance()
                            .startProjection(mDeviceDataForProjectionSwitchPopup,
                            PhoneHmiConstants.KEY_CAR_PLAY_PROFILE);
                    mProjectionSwitchConnectionHandler.setOkEventStatus(PhoneHmiConstants
                            .ProjectionSwitchStatus.DEFAULT_STATUS);
                    break;

                case PhoneHmiConstants.ProjectionSwitchStatus.HFP_CLICK:
                    decideConnectionProcess(mDeviceDataForProjectionSwitchPopup,
                            false, mScreenId, true);
                    //CACDF-31105 - A2DP always getting connected but HFP does not.
                    HashMap<Integer, Boolean> profileEnableStatus = mDeviceDataForProjectionSwitchPopup
                            .getProfileEnableStatus();
                    if (profileEnableStatus.containsKey(PhoneHmiConstants.KEY_A2DP_PROFILE)
                            && profileEnableStatus.get(PhoneHmiConstants.KEY_A2DP_PROFILE)) {
                        changeFunctionIconState(mDeviceDataForProjectionSwitchPopup
                                        .getDeviceId(), PhoneHmiConstants.FUNCTION_MEDIA,
                                PhoneHmiConstants.FUNCTION_STATE_CONNECT);
                    }
                    mProjectionSwitchConnectionHandler.setOkEventStatus(PhoneHmiConstants
                            .ProjectionSwitchStatus.DEFAULT_STATUS);
                    break;

                case PhoneHmiConstants.ProjectionSwitchStatus.A2DP_CLICK:
                    changeFunctionIconState(mDeviceDataForProjectionSwitchPopup
                                    .getDeviceId(), PhoneHmiConstants.FUNCTION_MEDIA,
                            PhoneHmiConstants.FUNCTION_STATE_CONNECT);
                    mProjectionSwitchConnectionHandler.setOkEventStatus(PhoneHmiConstants
                            .ProjectionSwitchStatus.DEFAULT_STATUS);
                    break;

                default:
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "onProjectionPopupOkEventTriggered for invalid event");
                    sLogUtility.info(PhoneHmiLogIds
                            .DEVICE_LIST_FRAGMENT_PROJECTION_OK_EVENT_INVALID_CASE);
                    break;
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.DDP_ON_PROJECTION_POPUP_OK_EVENT_TRIGGERED_DEVICE_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceDataForProjectionSwitchPopup is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Continue pairing if user clicked 'No' in projection disconnection popup
     * @param status : Info about next action
     */
    public void onProjectionPopupNoEventTriggered(int status) {
        sLogUtility.info(PhoneHmiLogIds.DDP_ON_PROJECTION_POPUP_NO_EVENT_TRIGGERED, status);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "onProjectionPopupNoEventTriggered status = [" + status + "]");

    }

    /**
     * @brief Class implements the Runnable interface for pairing progress timeout
     */
    private class PairingProgressTimeOut implements Runnable {
        /**
         * @brief Over ride method to execute pairing progress task on time delay
         */
        @Override
        public void run() {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Triggered after pairing progress timeout");
            sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_RUN_PAIRING_PROGRESS_TIME_OUT,
                    "Triggered after pairing progress timeout",
                    "Triggered after pairing progress timeout");
            mIsTimerComplete = true;
            mProgressTimeHandler = null;
            onPairingSuccess();
        }
    }

    /**
     * @brief Class implements the Runnable interface for endless pairing timeout
     */
    private class EndLessPairingTimeOut implements Runnable {
        /**
         * @brief Over ride method to execute endless pairing progress task on time delay
         */
        @Override
        public void run() {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Triggered after end less pairing timeout "
                            + "- mPairingProgressCompleteStatus : " + mPairingProgressCompleteStatus);
            sLogUtility.info(PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_RUN_ENDLESS_PAIRING_TIME_OUT,
                    mPairingProgressCompleteStatus);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mMaxPairStatus" + mMaxPairStatus);
            sLogUtility.info(PhoneHmiLogIds.DDP_MAX_PAIR_POPUP_STATUS, mMaxPairStatus);
            // CACDF-58568 : Checks active status of 'Delete Confirmation' popup before cancelling all pairing popups.
            if (!mPairingProgressCompleteStatus && !mMaxPairStatus) {
                mIsTimerStarted = false;
                mIsTimerComplete = false;
                mIsPairingSuccess = false;
                mIsSupportedProfilesReceived = false;
                //CACDF-72877 : Fix for unwanted auto-connection during pairing.
                mDeviceDetailsModel.resetPairingProgressStatus();
                //onChangeScreen(PhoneHmiConstants.SCREEN_ID_PAIRING_COMPLETED_PAGE);
                // handleMakeFavouriteScreen();
                Context context = PhoneMainActivity.getAppContext();
                if (context != null) {
                    // pairing is not success or failure, so we forcefully close the popup
                    PopupServicePresenter.getInstance(context).cancelAllPairingPopups();
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "context is null");
                    sLogUtility.warn(PhoneHmiLogIds.DDP_EPT_CONTEXT_NULL);
                }
            } else {
                // Do nothing
            }

        }
    }

    /**
     * @brief Overridden function to get settings popup status.
     * @return boolean : Represents settings popup status
     */
    @Override
    public boolean getSettingsPopupStatus() {
        return mDeviceDetailsModel.getSettingsPopupStatus();
    }


    /**
     * @brief Overridden function to set instance of device settings
     * @param deviceSettingInstance : instance of DeviceSettingsFragment
     */
    @Override
    public void setSettingDialogPopupStatus(DeviceSettingsFragment deviceSettingInstance) {
        mDeviceSettingsInstance = deviceSettingInstance;
    }

    /**
     * @brief Overridden function to get instance of device settings
     * @return mDeviceSettingsInstance : instance of DeviceSettingsFragment
     */
    @Override
    public DeviceSettingsFragment getSettingDialogPopupStatus() {
        return mDeviceSettingsInstance;
    }

    /**
     * @brief Overridden function to set instance of dnd settings
     * @param dndSettingInstance : instance of DeviceSettingsFragment
     */
    @Override
    public void setDndDialogPopupStatus(DndSettingsListFragment dndSettingInstance) {
        mDndSettingsInstance = dndSettingInstance;
    }

    /**
     * @brief Overridden function to get instance of device settings
     * @return mDndSettingsInstance : instance of DndSettingsListFragment
     */
    @Override
    public DndSettingsListFragment getDndDialogPopupStatus() {
        return mDndSettingsInstance;
    }

    /**
     * @brief Overridden function to close dnd settings dialog
     */
    @Override
    public void closeDndSettingsDialog() {
     //Do nothing
    }

    /**
     * @brief Method to get device discovery popup display status.
     * @param displayStatus : display status.
     */
    @Override
    public void setDiscoveryPopupDisplayStatus(int displayStatus) {
        mDeviceDetailsModel.setDiscoveryPopupDisplayStatus(displayStatus);

    }

    /**
     * @brief Method used to get the deviceData from deviceId.
     * @param deviceId : device id for the same.
     * @return DeviceData : Device data object
     */
    @Override
    public DeviceData getDeviceDataFromDeviceId(String deviceId) {
        return mDeviceDetailsModel.getDeviceDataFromDeviceId(deviceId);
    }

    /**
     * @brief This method is used to close device manager screen
     */
    @Override
    public void switchToMultiPagerFragment() {
        TraceLog.entryLog();
        Iterator<IDeviceDetailsView> iterator = mDeviceDetailsView.iterator();
        while (iterator.hasNext()) {
            IDeviceDetailsView deviceDetailsView = iterator.next();
            if (deviceDetailsView != null) {
                deviceDetailsView.switchToMultiPagerFragment();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.DDP_STMPF_DVC_DETAILS_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check for showing No Phone connected popup.
     * @param ignoreA2dp : true if A2DP connection status should be ignored
     * @return boolean : return true if BTSA is only connected.
     */
    @Override
    public boolean noPhoneConnectedPopupCheck(boolean ignoreA2dp) {
        TraceLog.entryLog();
        boolean popupShow = false;
        List<DeviceData> pairedDeviceList = getPairedDeviceList();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectedDeviceList : " + pairedDeviceList
                + ", ignoreA2dp=" + ignoreA2dp);
        if (pairedDeviceList != null
                && pairedDeviceList.size() > PhoneHmiConstants.LIST_SIZE_ZERO) {
            List<DeviceData> hfpConnectedDevices
                    = getConnectedDevices(DeviceConstants.PROFILE_HFP);
            List<DeviceData> andridAutoConnectedDevices
                    = getConnectedDevices(DeviceConstants.PROFILE_ANDROID_AUTO);
            List<DeviceData> carPlayConnectedDevices
                    = getConnectedDevices(DeviceConstants.PROFILE_CAR_PLAY);
            List<DeviceData> avrcpConnectedDevices
                    = getConnectedDevices(DeviceConstants.PROFILE_AVRCP);
            List<DeviceData> a2dpConnectedDevices
                    = getConnectedDevices(DeviceConstants.PROFILE_A2DP);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " hfp: " + hfpConnectedDevices.size()
                    + " aa: " + andridAutoConnectedDevices.size()
                    + " cp: " + carPlayConnectedDevices.size()
                    + " avrcp: " + avrcpConnectedDevices.size()
                    + " a2dp: " + a2dpConnectedDevices.size()
                    + " ignoreA2dp: " + ignoreA2dp);
            sLogUtility.info(PhoneHmiLogIds.PS_PSM_BTSA_ONLYCHECK,
                    new Integer[]{hfpConnectedDevices.size(), andridAutoConnectedDevices.size(),
                            carPlayConnectedDevices.size(),
                                avrcpConnectedDevices.size(), a2dpConnectedDevices.size(),
                                  ignoreA2dp ? PhoneHmiConstants.TRUE : PhoneHmiConstants.FALSE});
            //check if any other profiles are connected other than a2dp and avrcp.
            if (hfpConnectedDevices.size() > PhoneHmiConstants.DEFAULT_INDEX_ZERO
                    || andridAutoConnectedDevices.size() > PhoneHmiConstants.DEFAULT_INDEX_ZERO
                    || carPlayConnectedDevices.size() > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                popupShow = false;
            } else if (avrcpConnectedDevices.size() > PhoneHmiConstants.DEFAULT_INDEX_ZERO
                    || a2dpConnectedDevices.size() > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                //CACDF-31104 - Fix for unwanted No phone connected shown
                // fix for CACDF-79259 : NoPhone popup is not expected in wired projection use case.
                if (!isAnyProjectionActive()) {
                    for (DeviceData deviceData : a2dpConnectedDevices) {
                        if (deviceData != null) {
                            boolean a2dpStatus = deviceData.getProfileEnableStatus()
                                    .get(DeviceConstants.PROFILE_A2DP);
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "a2dpStatus: "
                                    + a2dpStatus);
                            if (a2dpStatus) {
                                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                        "ignoreA2dp is true. showing popup");
                                popupShow = true;
                            }
                        }
                    }
                }
            } else if (ignoreA2dp) {
                // If ignoreA2dp is true, popup should be shown
                popupShow = true;
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "profiles are connected other than a2dp and avrcp");
            }
        } else if (ignoreA2dp) {
            popupShow = true;
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "paireddevicelist" + pairedDeviceList);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "noPhoneConnectedPopupCheck " + popupShow);
        sLogUtility.info(PhoneHmiLogIds.PS_PSM_BTSA_ONLYCHECK_STATUS, popupShow);
        if (popupShow) {
            showNoPhoneConnectedPopup(false);
        }

        TraceLog.exitLog();
        return popupShow;
    }

    /**
     * @brief Method to show NoPhoneConnected popup.
     * @param isNoPhonePaired : true if this popup is displayed in case of no devices
     */
    @Override
    public void showNoPhoneConnectedPopup(boolean isNoPhonePaired) {
        TraceLog.entryLog();
        //fix for  CACDF-54955, No phone screen should be displayed only when phonehmi is
        // active.
        PhoneMainActivity activity = PhoneMainActivity.getInstance();
        if (activity != null && activity.isPhoneScreenShowing()
                && mDriverDistractionPresenter != null
                && mDriverDistractionPresenter.getDdState()
                == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_NOT_RESTRICTED) {
            // History data should be set only when this popup is displayed in no devices paired
            // scenario.This popup should be displayed only once in an ignition cycle.
            if (isNoPhonePaired) {
                HistoricalData.setHistoricalDataMap(PhoneHmiConstants.KEY_SHOW_STATUS_OF_NO_PHONE_CONNECTED_SCREEN,
                        true);
            }
            if (!getNoPhoneConnectedStatus()) {
                NoPhoneConnectedPopupHandler noPhoneConnectedPopupHandler
                        = new NoPhoneConnectedPopupHandler(PhoneMainActivity.getAppContext());
                noPhoneConnectedPopupHandler.showPopup(null);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "NPC_Popup_already_displayed");
                sLogUtility.info(PhoneHmiLogIds.DDP_NPC_POPUP_ALREADY_DISPLAYED);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get device manager started status.
     * @return Boolean : returns true, if binding is successful
     */
    public boolean isDeviceManagerStarted() {
        return mDeviceDetailsModel.isDeviceManagerStarted();
    }

    /**
     * @brief Method used to BT on status for HMI
     * @return Boolean : returns true, if BT is ON
     */
    public boolean getBtStatusForHmi() {
        return mDeviceDetailsModel.getBtStatusForHmi();
    }


    /**
     * @brief Method to setDefaultDndLanguage.
     */

    @Override
    public void setDefaultDndLanguage() {
        TraceLog.entryLog();
        if (mContext != null) {
            String defaultMsg = PhoneUtilities
                    .getResourceString(mContext,
                            PhoneStringConstants.DndDefaultMessage.DND_AUTO_REPLY_DEFAULT_MESSAGE);
            List<DeviceData> pairedDevices = getPairedDeviceList();
            for (DeviceData deviceData : pairedDevices) {
                if (deviceData != null) {
                    deviceData.setDefaultAutoReplyMessage(defaultMsg);
                    mDeviceDetailsModel.setAutoReplyMessageForLanguageChange(deviceData);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DATA_NULL);
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mContext is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to launch Phone MainActivity.
     * @param extra : Flag to identify source of intent
     * @param bundle : bundle instance
     */
    public void launchActivity(Context context, String extra, Bundle bundle) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, "launchActivity;", "extra=" + extra + ", bundle=" + bundle.toString());
        //create intent to send broadcast
        Intent intent = new Intent();
        intent.setAction(PhoneHmiConstants.TAG_PHONE_INTENT_ACTION);
        intent.putExtra(extra, bundle);
        createExplicitFromImplicitIntent(context, intent, extra, bundle);

        //Invoke activity
        if (context != null) {
            if (mLastPackageNameOfTopActivity != null) {
                if (!mLastPackageNameOfTopActivity.equals(PhoneConstants.INTENT_ACTION_PHONE)) {
                    Intent activityIntent = context.getPackageManager()
                            .getLaunchIntentForPackage(
                                    PhoneHmiConstants.TAG_PHONE_INTENT_ACTION);
                    context.startActivity(activityIntent);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Top activity is Phone activity");
                    sLogUtility.info(PhoneHmiLogIds.DDP_TOP_PACKAGE_IS_PHONE);
                }
                sLogUtility.info(PhoneHmiLogIds.DDP_LAST_PACKAGE_NAME_OF_TOP_ACTIVITY, mLastPackageNameOfTopActivity);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "package name: " + mLastPackageNameOfTopActivity);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.LAST_PACKAGE_NAME_IS_NULL);
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.DDP_LA_CONTEXT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Add listener to the bt device capability event.
     * @param listener : consumer listener.
     */
    @Override
    public void addBtDeviceCapabilitiesListener(IBtStatusListener listener) {
        TraceLog.entryLog();
        mBtStatusListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to remove the connection listener.
     * @param connectionListener : View class reference
     */
    @Override
    public void removeConnectionListener(IConnectionStatusListener connectionListener) {
        if ((mConnectionStatusListener != null) && (connectionListener != null)) {
            mConnectionStatusListener.remove(connectionListener);
        }
    }

    /**
     * @brief Method used to set the DeviceData
     * @param deviceData : Instance of DeviceData.
     *
     */
    @Override
    public void setDeviceDataForSwitchProjection(DeviceData deviceData) {
        TraceLog.entryLog();
        mDeviceDataForProjectionSwitchPopup = deviceData;
        TraceLog.entryLog();
    }

    /**
     * @brief Method used to set Context.
     * @param context : Instance of Context.
     */
    @Override
    public void setContext(Context context) {
        TraceLog.entryLog();
        mContext = context;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to create explicit intent for the given implicit intent.
     * @param context : Context instance
     * @param implicitIntent : implicit intent to be convert
     * @param key : Key to identify extras
     * @param bundle : Instance of bundle
     */
    public void createExplicitFromImplicitIntent(Context context, Intent implicitIntent, String key,
                                                 Bundle bundle) {
        TraceLog.entryLog();
        // Retrieve all Receivers that can match the given intent
        Intent explicitIntent;
        PackageManager pm = context.getPackageManager();
        List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(implicitIntent,
                PhoneHmiConstants.DEFAULT_INDEX_ZERO);

        if (resolveInfoList == null || resolveInfoList.size() != PhoneHmiConstants.DEFAULT_INDEX_ONE) {
            sLogUtility.info(PhoneHmiLogIds
                    .PHONE_HMI_PHONE_WIDGET_NO_RECEIVERS);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "No Receivers are found");
            sLogUtility.warn(PhoneHmiLogIds.DDP_CEFII_NO_RCVRS_FOUND);
        } else {
            for (ResolveInfo resolveInfo : resolveInfoList) {
                explicitIntent = new Intent();
                ComponentName componentName = new
                        ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                        resolveInfo.activityInfo.name);
                explicitIntent.setComponent(componentName);
                explicitIntent.putExtra(key, bundle);
                explicitIntent.setFlags(Intent.FLAG_RECEIVER_FOREGROUND);
                context.sendBroadcast(explicitIntent);
            }
        }
        TraceLog.exitLog();

    }



    /**
     * @brief Overridden function used to add device list listener.
     * @param listener : listener of IDeviceListViewListener
     */
    @Override
    public void addDeviceListViewListener(IDeviceListViewListener listener) {
        mDeviceListViewListener = listener;
    }

    /**
     * @brief This method is used to set no phone connected popup display status.
     * @param displayStatus : represents display status
     */
    @Override
    public void setNoPhoneConnectedStatus(boolean displayStatus) {
        mDeviceDetailsModel.setNoPhoneConnectedStatus(displayStatus);
    }

    /**
     * @brief Overridden function used to set settings popup status.
     * @param status : settings popup status
     */
    @Override
    public void setSettingsPopupStatus(boolean status) {
        mDeviceDetailsModel.setSettingsPopupStatus(status);
        sLogUtility.info(PhoneHmiLogIds.PH_DEVICE_DETAILS_PRESENTER_SETTINGS_POPUP_STATUS, status);
    }

    /**
     * @brief Overridden function to get contact info popup status.
     * @return boolean : Represents contact info popup status
     */
    @Override
    public boolean getContactInfoPopupStatus() {
        return mDeviceDetailsModel.getContactInfoPopupStatus();
    }


    /**
     * @brief Overridden function used to set contact info popup status.
     * @param status : contact info status
     */
    @Override
    public void setContactInfoPopupStatus(boolean status) {
        mDeviceDetailsModel.setContactInfoPopupStatus(status);
    }

    /**
     * @brief Overridden function used to set the display status of device list.
     * @param status : display status of device list.
     */
    @Override
    public void setDeviceListFragmentDisplayStatus(boolean status) {
        if (mDeviceListViewListener != null) {
            mDeviceListViewListener.onDisplayDeviceList(status);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.DDP_SDLFDS_MDVC_LIST_VIEW_LSTNR_NULL);
        }
    }

    /**
     * @brief Function used to show Download PopUp.
     * @param isPairing : information about apiring sequence going on or not.
     */
    private void showDownloadPopUp(boolean isPairing) {
        TraceLog.entryLog();
        if (getMarketArea() == PhoneHmiConstants.MARKET_TYPE_EMEA && isPairing) {
            DeviceData deviceData = getCurrentPairedDeviceData();
            showConfirmationPopup(PhoneMainActivity.getInstance(),
                    PhoneHmiConstants.SCREEN_ID_DOWNLOAD_DATA, deviceData);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to check if Projection switch connection popup
     *        is already showing for the same device.
     * @return boolean : Represents if same popup is already showing or not
     */
    @Override
    public boolean isProjectionSwitchPopupShowing() {
        TraceLog.entryLog();
        boolean isPopupShowing = false;
        if (ProjectionSwitchConnectionPopupHandler.getReceiptInstanceMap().size()
                > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            HashMap<Integer, ProjectionSwitchConnectionPopupHandler> receiptInstanceMap
                    = ProjectionSwitchConnectionPopupHandler.getReceiptInstanceMap();
            Set<Integer> receiptList = receiptInstanceMap.keySet();
            for (Integer receipt : receiptList) {
                if (receipt != PhoneHmiConstants.INVALID_RECEIPT) {
                    isPopupShowing = true;
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "popup not showing");
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "ProjectionSwitchConnectionPopupHandler ReceiptInstanceMap size is 0");
        }
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_PROJECTION_SWITCH_POPUP_IS_SHOWING, isPopupShowing);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isPopupShowing = [" + isPopupShowing + "]");
        TraceLog.exitLog();
        return isPopupShowing;
    }

    /**
     * @brief Method to get the TBM E call status
     * @return int : returns the current Tbm call status.
     */
    @Override
    public int getECallStatus() {
        return mDeviceDetailsModel.getECallStatus();
    }

    /**
     * @brief Method to get show the "Function not Available" popup
     * @param module : represents the module in which this api is called.
     */
    @Override
    public void showFunctionNotAvailablePopup(int module) {
        mDeviceDetailsModel.showFunctionNotAvailablePopup(module);
    }

    /**
     * @brief Method used to notify BTSA source switch to media.
     */
    public void notifySourceSwitchToMedia() {
        TraceLog.entryLog();
        boolean a2dpStatus = mDeviceDetailsModel.getIsA2dpConnected();
        boolean avrcpStatus = mDeviceDetailsModel.getIsAvrcpConnected();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "A2dpStatus_" + a2dpStatus + "AvrcpStatus_" + avrcpStatus);
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_A2DP_STATUS_FOR_SOURCE_SWITCH, a2dpStatus);
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_AVRCP_STATUS_FOR_SOURCE_SWITCH, avrcpStatus);
        if (a2dpStatus && avrcpStatus) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SourceSwitchCalled");
            Intent intent = new Intent();
            intent.setAction(PhoneHmiConstants.TAG_MEDIA_SOURCE_SWITCH_INTENT_ACTION);
            intent.putExtra(PhoneHmiConstants.KEY_BTSA_SOURCE, String.valueOf(4));
            // Retrieve all Receivers that can match the given intent
            Intent explicitIntent;
            if (mContext != null) {
                PackageManager pm = mContext.getPackageManager();
                List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(intent,
                        PhoneHmiConstants.DEFAULT_INDEX_ZERO);

                if (resolveInfoList == null || resolveInfoList.size() != PhoneHmiConstants.DEFAULT_INDEX_ONE) {
                    sLogUtility.info(PhoneHmiLogIds
                            .PHONE_HMI_PHONE_WIDGET_NO_RECEIVERS);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "No Receivers are found");
                    sLogUtility.warn(PhoneHmiLogIds.DDP_NSSTM_NO_RCVRS_FOUND);
                } else {
                    for (ResolveInfo resolveInfo : resolveInfoList) {
                        explicitIntent = new Intent(intent);
                        ComponentName componentName = new
                                ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                                resolveInfo.activityInfo.name);
                        explicitIntent.setComponent(componentName);
                        explicitIntent.setFlags(Intent.FLAG_RECEIVER_FOREGROUND);
                        mContext.sendBroadcast(explicitIntent);
                        mDeviceDetailsModel.setIsA2dpConnected(false);
                        mDeviceDetailsModel.setIsAvrcpConnected(false);
                        mDeviceDetailsModel.setDeviceListDataForBtsa(null);
                        sLogUtility.info(PhoneHmiLogIds.NOTIFY_SOURCE_SWITCH_TO_MEDIA_CALLED);
                    }
                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.DDP_NSSTM_CONTEXT_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when any device is deleted from HU
     * @param deviceId : represents the device id of deleted device .
     * @param isLeastUsedDevice : True if deleted device is least used device otherwise false
     * @param deviceData : represents the device data of deleted device .
     */
    @Override
    public void onDeviceDeletion(String deviceId, boolean isLeastUsedDevice, DeviceData deviceData) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " Device deleted"
                + deviceId);
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_DEVICE_DELETED, deviceId);
        if (!mDownloadDataPopupShowStatus.isEmpty()) {
            mDownloadDataPopupShowStatus.remove(deviceId);
        }
        // Update caret icon when device is deleted
        updateMenuBarIcon();
        TraceLog.exitLog();
    }

    /**
     * @brief Notification to set highlight to Menubar icon and launch DM
     * @param packageName : package name
     */
    @Override
    public void notifyMenuBarHighlight(String packageName) {
        TraceLog.entryLog();
        PhoneFragmentPresenter.getInstance().setHighlightForMenuBar(packageName);
        Context context = PhoneMainActivity.getAppContext();
        if (!isPhoneScreenShowing()) {
            //Invoke activity
            if (context != null) {
                Intent activityIntent = context.getPackageManager()
                        .getLaunchIntentForPackage(
                                PhoneHmiConstants.TAG_PHONE_INTENT_ACTION);
                context.startActivity(activityIntent);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DDP_Fakehighlight_context_NULL");
                sLogUtility.warn(PhoneHmiLogIds.DDP_LA_CONTEXT_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method updates the Phone menu bar icon
     */
    private void updateMenuBarIcon() {
        // Fix for CACDF-90783 : Crash fixed
        PhoneMainActivity phoneMainActivity = PhoneMainActivity.getInstance();
        if (phoneMainActivity != null && phoneMainActivity.getApplicationContext() != null) {
            PhoneMenuBarSupport phoneMenuBarSupport = PhoneMenuBarSupport.getInstance(phoneMainActivity
                    .getApplicationContext());
            if (phoneMenuBarSupport != null) {
                phoneMenuBarSupport.onActivePhoneChangedForCaretIcon();
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "DDP phoneMenuBarSupport is null");
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "DDP phoneMainActivity is null");
        }
    }

    /**
     * @brief Method used to get package name on top activity changed.
     * @param packageName : package name
     */
    @Override
    public void packageNameOnTopActivityChanged(String packageName) {
        TraceLog.entryLog();
        // Fix for CACDF-72124,
        // if last active screen is SOS or Assist Call,and then Phone is launched.
        // Reset auto connection is not expected.
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "packageNameOnTopActivityChanged ::"
                + packageName);
        if (packageName != null) {
            sLogUtility.info(PhoneHmiLogIds.DDP_TOP_ACTY_PKG, packageName);
            mLastPackageNameOfTopActivity = packageName;
            mTopActivity = packageName;
            if (PhoneHmiConstants.SOS_PACKAGE.equals(packageName)
                    || PhoneHmiConstants.ASSIST_PACKAGE.equals(packageName)) {
                mModuleSwitchPackage = null;
            } else if (!(PhoneHmiConstants.PHONE_PACKAGE.equals(packageName))) {
                mModuleSwitchPackage = packageName;
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "packageName" + packageName);
            }
        }

        if (mDeviceDetailsView != null) {
            Iterator<IDeviceDetailsView> iterator = mDeviceDetailsView.iterator();
            while (iterator.hasNext()) {
                IDeviceDetailsView deviceDetailsView = iterator.next();
                if (deviceDetailsView != null) {
                    deviceDetailsView.notifyPackageNameOnTopActivityChanged(packageName);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_VIEW_IS_NULL);
                    sLogUtility.warn(PhoneHmiLogIds.DDP_STMPF_DVC_DETAILS_VIEW_NULL);
                }
            }
        }

        if (mTopActivityChangeListener != null) {
            Iterator<ITopActivityChangeListener> iterator = mTopActivityChangeListener.iterator();
            while (iterator.hasNext()) {
                ITopActivityChangeListener topActivityChangeView = iterator.next();
                if (topActivityChangeView != null) {
                    topActivityChangeView.notifyTopActivityChanged(packageName);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "TopActivity Change View is null");
                    sLogUtility.warn(PhoneHmiLogIds.DDP_STMPF_TOP_ACTIVITY_CHANGE_VIEW_NULL);
                }
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify screen off status changed.
     * @param screenOffStatus : screen off status.
     */
    @Override
    public void notifyScreenOffStatusChanged(int screenOffStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DDP notifyScreenOffStatusChanged"
                + screenOffStatus);
        sLogUtility.info(PhoneHmiLogIds.DDP_NOTIFY_SCREEN_OFF_STATUS_CHANGED, screenOffStatus);
        for (IConnectionStatusListener connectionStatusListener : mConnectionStatusListener) {
            if (connectionStatusListener != null) {
                connectionStatusListener.notifyScreenOffStatusChanged(screenOffStatus);
            } else {
                sLogUtility.warn(
                        PhoneHmiLogIds.DEVICE_DETAILS_PRESENTER_ON_HFP_STATUS_CHANGE_CONNECTION_LISTENER_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify any change in vehicle power state
     * @param powerState : represents the newly changed power state
     */
    @Override
    public void onPowerStatusChanged(int powerState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DDP PowerStatus: " + powerState);
        sLogUtility.info(PhoneHmiLogIds.DDP_DEVICE_DETAILS_VIEW,
                "deviceDetailsView" + mDeviceDetailsView);
        Iterator<IDeviceDetailsView> iterator = mDeviceDetailsView.iterator();
        while (iterator.hasNext()) {
            IDeviceDetailsView deviceDetailsView = iterator.next();
            if (deviceDetailsView != null) {
                deviceDetailsView.onPowerStatusChanged(powerState);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.DDP_DEVICE_DETAILS_VIEW_NULL);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method used for updating DND status forcefully.
     * @param dndStatus : Hold the global DND status value.
     */
    @Override
    public void notifyForceDndStatusChanged(boolean dndStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DDP_dndStatus: " + dndStatus);
        sLogUtility.info(PhoneHmiLogIds.DDP_DEVICE_DETAILS_VIEW,
                "deviceDetailsView" + mDeviceDetailsView);
        Iterator<IDeviceDetailsView> iterator = mDeviceDetailsView.iterator();
        while (iterator.hasNext()) {
            IDeviceDetailsView deviceDetailsView = iterator.next();
            if (deviceDetailsView != null) {
                deviceDetailsView.notifyForceDndStatusChanged(dndStatus);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_DETAILS_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.DDP_DEVICE_DETAILS_VIEW_NULL);
            }
            TraceLog.exitLog();
        }

    }

    /**
     * @brief This method invoked to remove least used device
     * @param deviceId : represents the deviceId of newly paired device
     * @param isWired : represents whether the connection is wired or wireless
     */
    @Override
    public void performClickYesMaxPaired(String deviceId, boolean isWired) {
        TraceLog.entryLog();
        if (deviceId != null) {
            mDeviceDetailsModel.performClickYesMaxPaired(deviceId, isWired);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId is null!");
            sLogUtility.warn(PhoneHmiLogIds.DDP_PCYMP_DVC_ID_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked so that newly paired device is not added
     *        and least used device is not removed
     * @param deviceId : represents the deviceId of newly paired device
     * @param isWired : represents whether the connection is wired or wireless
     */
    @Override
    public void performClickNoMaxPaired(String deviceId, boolean isWired) {
        TraceLog.entryLog();
        if (deviceId != null) {
            mDeviceDetailsModel.performClickNoMaxPaired(deviceId, isWired);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceId is null!");
            sLogUtility.warn(PhoneHmiLogIds.DDP_PCNMP_DVC_ID_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked to set the Max paired popup status
     * @param isMaxPairStatus : represents whether the max. pair device popup shown or not
     */
    @Override
    public void setMaxPairStatus(boolean isMaxPairStatus) {
        TraceLog.entryLog();
        mMaxPairStatus = isMaxPairStatus;
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked to set the Max paired popup newly added device details
     * @param deviceId : represents the deviceId of newly paired device
     * @param isWired : represents whether the connection is wired or wireless
     */
    @Override
    public void setNewDeviceDetails(String deviceId, boolean isWired) {
        TraceLog.entryLog();
        mNewDeviceId = deviceId;
        mIsWired = isWired;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if profile is active in any device
     * @param profile : Profile to check active status
     * @return boolean : true if profile is active in any device.
     */
    @Override
    public boolean isAnyDeviceActiveForProfile(int profile) {
        return mDeviceDetailsModel.isAnyDeviceActiveForProfile(profile);
    }

    /**
     * @brief The function is to add the listener.
     * @param topActivityChangeListener : Top activity change listener with top activity change interface
     */
    @Override
    public void addTopActivityChangeListener(ITopActivityChangeListener topActivityChangeListener) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_ADD_TOP_ACTIVITY_CHANGE_VIEW);
        if (topActivityChangeListener != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "TopActivity Change View is not null");
            mTopActivityChangeListener.add(topActivityChangeListener);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "TopActivity Change View is null");
            sLogUtility.warn(PhoneHmiLogIds.DDP_AV_TOP_ACTIVITY_CHANGE_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is to remove the listener.
     * @param topActivityChangeListener  : Top activity change listener with top activity change interface
     */
    @Override
    public void removeTopActivityChangeListener(ITopActivityChangeListener topActivityChangeListener) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_REMOVE_TOP_ACTIVITY_CHANGE_VIEW);
        if (topActivityChangeListener != null) {
            mTopActivityChangeListener.remove(topActivityChangeListener);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "TopActivity Change View is null");
            sLogUtility.warn(PhoneHmiLogIds.DDP_RV_TOP_ACTIVITY_CHANGE_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if any AA/CP is in connected state.
     * @return boolean : returns projection status.
     */
    @Override
    public boolean isAnyAaCpActive() {
        return mDeviceDetailsModel.isAnyAaCpActive();
    }

    /**
     * @brief This method invoked to get the Max paired popup status
     * @return boolean : represents whether the max. pair device popup shown or not
     */
    @Override
    public boolean getMaxPairStatus() {
        sLogUtility.info(PhoneHmiLogIds.DDP_MAX_PAIR_POPUP_STATUS, mMaxPairStatus);
        return mMaxPairStatus;
    }

    /**
     * @brief The function is to add the configuration change listener.
     * @param configurationChangedListener : IConfigurationChangedListener interface
     */
    @Override
    public void addConfigChangeListener(IConfigurationChangedListener configurationChangedListener) {
        TraceLog.entryLog();
        if (configurationChangedListener != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "configurationChangedListener is not null");
            sLogUtility.info(PhoneHmiLogIds.PH_DDP_ADD_CONFIGURATION_CHANGE_LISTENER);
            mConfigurationChangedListeners.add(configurationChangedListener);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "configurationChangedListener is null");
            sLogUtility.warn(PhoneHmiLogIds.PH_DDP_ADD_CONFIGURATION_CHANGE_LISTENER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is to remove the configuration change listener.
     * @param configurationChangedListener : IConfigurationChangedListener interface
     */
    @Override
    public void removeConfigChangeListener(IConfigurationChangedListener configurationChangedListener) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DDP_REMOVE_CONFIGURATION_CHANGE_LISTENER);
        if (configurationChangedListener != null) {
            mConfigurationChangedListeners.remove(configurationChangedListener);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "configurationChangedListener is null");
            sLogUtility.warn(PhoneHmiLogIds.PH_DDP_REMOVE_CONFIGURATION_CHANGE_LISTENER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * To notify configuration change received from PhoneService via PhoneBroadcastReceiver.
     */
    @Override
    public void onConfigChanges() {
        if (mConfigurationChangedListeners != null) {
            Iterator<IConfigurationChangedListener> iterator = mConfigurationChangedListeners.iterator();
            while (iterator.hasNext()) {
                IConfigurationChangedListener configurationChangedListener = iterator.next();
                if (configurationChangedListener != null) {
                    configurationChangedListener.onConfigChange();
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mConfigurationChangedListeners is null");
                    sLogUtility.warn(PhoneHmiLogIds.PH_DDP_CONFIG_CHANGE_LISTNER_NULL);
                }
            }
        }
    }

    /**
     * @brief Method to show Replace popup if call is active during pairing
     */
    @Override
    public void checkAndShowReplacePopupDuringCall() {
        TraceLog.entryLog();
        //CACDF-167978 : Fix for 3 HFP connection at the same time.
        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            List<DeviceData> connectedDeviceList = getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE);
            if (connectedDeviceList != null && !connectedDeviceList.isEmpty()) {
                int connectedDeviceCount = connectedDeviceList.size();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectedDeviceCount : "
                        + connectedDeviceCount);
                sLogUtility.info(PhoneHmiLogIds
                                .DDP_SHOW_REPLACE_POPUP_DURING_CALL,
                        "contdDeviceCnt" + connectedDeviceCount);
                DeviceData deviceData = getCurrentPairedDeviceData();
                if (deviceData != null) {
                    sLogUtility.info(PhoneHmiLogIds
                                    .DDP_SHOW_REPLACE_POPUP_DURING_CALL_DEVICE_DATA,
                            " deviceData " + deviceData.toString());
                    setDeviceDataToConnect(deviceData);
                    boolean isMultiPhoneSupport = mDeviceDetailsModel.getMultiPhoneSupport();
                    if (isMultiPhoneSupport
                            && connectedDeviceCount > PhoneHmiConstants.CONNECTED_DEVICE_COUNT_TWO) {
                        ReplaceConnectedDeviceHandler replaceConnectedDeviceHandler = new
                                ReplaceConnectedDeviceHandler(mContext);
                        replaceConnectedDeviceHandler.setScreenId(PhoneHmiConstants.SCREEN_ID_REPLACE_TWO_DEVICES);
                        replaceConnectedDeviceHandler.setIsPopupDuringCall(true);
                        Bundle bundle = new Bundle();
                        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, PhoneHmiConstants
                                .PairingPopupType.TYPE_REPLACE_CONNECTED_DEVICE);
                        replaceConnectedDeviceHandler.showPopup(bundle);
                    } else if (!isMultiPhoneSupport
                            && connectedDeviceCount > PhoneHmiConstants.CONNECTED_DEVICE_COUNT_ONE) {
                        // CACDF-171990 : Fix for 2 HFP connection at the same time when multiphone disabled.
                        // Disconnect already connected HFP device and continue HFP
                        // connection of newly paired device.
                        List<String> connectedDevices = getDevicesListExcludeDeviceData(
                                PhoneHmiConstants.KEY_HFP_PROFILE, deviceData);
                        if (connectedDevices != null && !connectedDevices.isEmpty()) {
                            String deviceIdToDisconnect = connectedDevices.get(PhoneHmiConstants.DEVICE_INDEX_ZERO);
                            sLogUtility.info(PhoneHmiLogIds.DDP_SHOW_REPLACE_POPUP_DURING_CALL_MULTI_PHONE_OFF,
                                    " deviceIdToDisconnect : " + deviceIdToDisconnect);
                            deviceConnectionStatusChange(deviceIdToDisconnect, PhoneHmiConstants.FUNCTION_PHONE,
                                    PhoneHmiConstants.FUNCTION_STATE_DISCONNECT, false);
                            displayForceDisconnect(deviceIdToDisconnect);
                        } else {
                            sLogUtility.info(PhoneHmiLogIds
                                    .DDP_REPLACE_POPUP_DURING_CALL_MULTIPHONE_OFF_CONNECTED_DEVICES_NULL_OR_EMPTY);
                        }
                    } else {
                        // Do nothing
                    }
                } else {
                    sLogUtility.warn(PhoneHmiLogIds.DDP_SHOW_REPLACE_POPUP_DURING_CALL_DEVICE_DATA_NULL);
                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.DDP_CONNECTED_DEVICES_NULL_OR_EMPTY);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to get Device List screen show status.
     * @param isShowing : show status of DeviceListFragment
     */
    @Override
    public void setDeviceListDisplayStatus(boolean isShowing) {
        this.mIsDeviceListShowing = isShowing;
    }

    /**
     * @brief This method is used to get Device List screen show status.
     * @return mIsDeviceListShowing : show status of DeviceListFragment
     */
    @Override
    public boolean isDeviceListShowing() {
        return mIsDeviceListShowing;
    }
}
