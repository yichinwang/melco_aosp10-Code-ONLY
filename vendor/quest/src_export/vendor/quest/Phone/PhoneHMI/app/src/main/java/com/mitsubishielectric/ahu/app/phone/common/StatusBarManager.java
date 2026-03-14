/**
 * @file      StatusBarManager.java
 * @brief     Class to handle StatusBar actions
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praseeda T
 */

package com.mitsubishielectric.ahu.app.phone.common;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.Icon;
import android.os.Bundle;
import android.util.Log;
import android.widget.RemoteViews;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.phone.PhoneMainActivity;
import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.domain.model.ICallStatusObserver;
import com.mitsubishielectric.ahu.app.phone.domain.model.IProjectionScreenShowingObserver;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneCallbackManagerModel;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.ICallDetailsView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDeviceDetailsView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IPhoneBookView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IPhoneView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IProfileDetailsView;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Class to handle StatusBar actions
 */
public class StatusBarManager implements ICallDetailsView, IPhoneView, IProfileDetailsView,
        IPhoneBookView, IProjectionScreenShowingObserver, ICallStatusObserver, IDeviceDetailsView {

    /**
     * Singleton instance of StatusBarManager.
     */
    private static StatusBarManager sSingletonInstance;

    /**
     * Value  to send as message for Trace Log.
     */

    private static final String PACKAGE_NAME = " Package name";

    /**
     * Value  to send as message for Trace Log.
     */

    private static final String  VISIBILITY_STATUS = " Visibility status";

    /**
     * Constants for HashCodeSharedPreference
     */
    private static final String CALL_ADDED_SHARED_PREF = "Calladdedsharedpref";
    private static final String CALL_ADDED_CODE_VALUE = "callAddedValue";

    /*
     * List for showing emergency numbers
     */
    private List<String> mEmergencyNumbers;

    /**
     * Instance of Context.
     */
    private  Context mContext;


    /**
     * Instance of Call status remote view.
     */
    private RemoteViews mRemoteViewCallStatus;

    /**
     * Instance of Siri status remote view.
     */
    private RemoteViews mRemoteViewSiriStatus;


    /**
     * Instance of StatusBarSupport.
     */
    private StatusBarSupport mStatusBarSupport;

    /**
     * Instance of ICallDetailsPresenter.
     */
    private ICallDetailsPresenter mCallDetailsPresenter;

    /**
     * Variable to store top activity.
     */
    private String mTopActivity = PhoneHmiConstants.STRING_EMPTY;

    /**
     * Variable to store call status.
     */
    private String mCallStatus;

    /**
     * Presenter class of PhoneFragment
     */
    private IPhonePresenter mPhoneFragmentPresenter;

    /**
     * Variable to store formatted duration.
     */
    private String mFormattedDuration = PhoneHmiConstants.STRING_EMPTY;

    /**
     * Instance of IPhoneBookPresenter.
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * variable to store projection active status
     */
    private boolean mIsAnyProjectionActive;
    private boolean mIsProjectionOnTop;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * Variable of store calldata
     */
    private CallData mStatusCallData;

    /**
     * Variable of store previous calldata
     */
    private CallData mPrvCallData;

    /**
     * Variable of visibility status
     */
    private boolean mVisibilityStatus;

    /**
     * Variable of  Siri visibility status
     */
    private boolean mSiriStatus;

    /**
     * Variable of  store device id
     */
    private String mActiveVrDeviceId;

    /**
     * Variable to store call added status
     */
    private boolean mCallDataAdded;

    /**
     * Variable to store siri added status
     */
    private boolean mSiriAdded;

    /**
     * Variable to store country code
     */
    private int mCountryCode;

    /**
     * Stores id of device with active call.
     */
    private String mActiceCallDevice = null;

    /**
     * Variable to store IDeviceDetailsPresenter
     */

    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Instance of IDeviceSettingsPresenter.
     */
    private IDeviceSettingsPresenter mDeviceSettingsPresenter;

    /**
     *  Instance of PhoneCallbackManagerModel
     */
    private final PhoneCallbackManagerModel mPhoneCallbackManagerModel;

    /**
     * @brief Private Constructor for StatusBarManager.
     */
    private StatusBarManager(Context context) {
        TraceLog.entryLog();
        mContext = context;
        initStatusBarSupport(mContext);
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mCallDetailsPresenter = CallDetailsPresenter.getInstance();
        mPhoneFragmentPresenter = PhoneFragmentPresenter.getInstance();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mDeviceSettingsPresenter = DeviceSettingsPresenter
                .getInstance(mContext);
        mPhoneCallbackManagerModel = PhoneCallbackManagerModel.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        if (mPhoneBookPresenter != null) {
            mEmergencyNumbers = mPhoneBookPresenter.getEmergencyNumbers();
        }
        //code smell fix
        initialize();
        initiateRemoteViewForCall();
        initiateRemoteViewForSiri();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to add observer and view.
     */
    private void initialize() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "PS initialize :: triggered");
        mCallDetailsPresenter.addView(this);
        mPhoneFragmentPresenter.addView(this);
        mPhoneBookPresenter.addView(this);
        mDeviceDetailsPresenter.addProfileDeviceView(this);
        mDeviceDetailsPresenter.addView(this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants
                .TYPE_PROJECTION_SCREEN_SHOWING, this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants
                .TYPE_CALL_STATUS_OBSERVER, this);
        TraceLog.exitLog();
    }


    /**
     * @brief Method used to initialize home support
     * @param context : Instance of Context
     */
    private void initStatusBarSupport(Context context) {
        TraceLog.entryLog();
        // Fetching country code.
        mCountryCode = PhoneBaseModel.getInstance().getVariantCountryCode();
        if (context != null && mStatusBarSupport == null) {
            StatusBarSupport.init(mContext);
            StatusBarSupport.getInstance(statusBarSupport -> mStatusBarSupport = statusBarSupport);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SBSPHT: initStatusBarSupport");
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "context is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initiate remote view to update call status in status bar.
     */
    private void initiateRemoteViewForCall() {
        TraceLog.entryLog();
        mRemoteViewCallStatus = new RemoteViews(PhoneHmiConstants.TAG_PHONE_INTENT_ACTION,
                R.layout.call_status_remote_view);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, PACKAGE_NAME
                + mRemoteViewCallStatus.getPackage());
        mLogUtility.info(PhoneHmiLogIds.STATUS_BAR_MANAGER_REMOTE_VIEW_PACKAGE_NAME, PACKAGE_NAME
                + mRemoteViewCallStatus.getPackage(), PACKAGE_NAME
                + mRemoteViewCallStatus.getPackage());
        Intent intent = new Intent(mContext.getApplicationContext(),
                PhoneMainActivity.class);
        Bundle bundle = new Bundle();
        bundle.putString(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE,
                PhoneHmiConstants.BUNDLE_ENTRY_TYPE_STATUS_ENTRY);

        // CACDF-36373 - Fix for displaying current call tab on pressing the call status on status bar.
        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            bundle.putInt(PhoneHmiConstants.BUNDLE_TAB_POSITION,
                    PhoneHmiConstants.TAB_ID_CALL);
        } else {
            bundle.putInt(PhoneHmiConstants.BUNDLE_TAB_POSITION,
                    PhoneHmiConstants.TAB_ID_CALL_EPF);
        }

        intent.putExtra(PhoneHmiConstants.EXTRA_STATUS, bundle);
        PendingIntent pendingIntent = PendingIntent.getActivity(mContext.getApplicationContext(),
                PhoneHmiConstants.DEFAULT_INDEX_ONE, intent, PendingIntent.FLAG_UPDATE_CURRENT);
        mRemoteViewCallStatus.setOnClickPendingIntent(R.id.linear_layout_call_status_parent, pendingIntent);
        FragmentVisibilityChecker.getInstance(mContext).clearAllMaps();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update Device Manager in status bar when E-call active
     * @param eCallStatus : Represents the E call status.
     */
    public void setShortcutIconAvailability(int eCallStatus) {
        TraceLog.entryLog();
        if (mStatusBarSupport != null) {
            mLogUtility.info(PhoneHmiLogIds.SBM_STATUS_BAR_ECALL_STATUS, eCallStatus);
            if (eCallStatus == DeviceConstants.EPhoneCallStatus.STARTED) {
                mStatusBarSupport.setShortcutIconAvailability(StatusBarSupport.STATUS_BAR_SHORTCUT_DEVICE_MANAGER,
                        false);
            } else {
                mStatusBarSupport.setShortcutIconAvailability(StatusBarSupport.STATUS_BAR_SHORTCUT_DEVICE_MANAGER,
                        true);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SBM_StatusBarSupport Null!");
            mLogUtility.warn(PhoneHmiLogIds.SBM_STATUS_BAR_SUPPORT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set callAdded status to sharedPreference.
     * @param status callAdded status.
     */
    private void setCallAddedStatusToSharedPreferences(boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setCallAddedStatusToSharedPreferences : "
                + status);
        mLogUtility.info(PhoneHmiLogIds.CALL_ADDED_STATUS, status);
        if (mContext != null) {
            SharedPreferences callAddedPreferences = mContext
                    .getSharedPreferences(CALL_ADDED_SHARED_PREF, Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = callAddedPreferences.edit();
            editor.putBoolean(CALL_ADDED_CODE_VALUE, status);
            editor.apply();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "setCallAddedStatusToSharedPreferences context null");
            mLogUtility.info(PhoneHmiLogIds.HASH_CODE_CNTX_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get callAdded status from sharedPreference.
     * @return boolean: call added status.
     */
    private boolean getCallAddedStatusFromSharedPreferences() {
        TraceLog.entryLog();
        boolean status = false;
        if (mContext != null) {
            SharedPreferences callAddedPreferences = mContext
                    .getSharedPreferences(CALL_ADDED_SHARED_PREF, Context.MODE_PRIVATE);
            status = callAddedPreferences.getBoolean(CALL_ADDED_CODE_VALUE, false);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "getHashCodeToSharedPreferences context null");
            mLogUtility.info(PhoneHmiLogIds.HASH_CODE_CNTX_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "getCallAddedStatusFromSharedPreferences : " + status);
        mLogUtility.info(PhoneHmiLogIds.GET_CALL_ADDED_STATUS, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to initiate remote view to update siri status in status bar.
     */
    private void initiateRemoteViewForSiri() {
        TraceLog.entryLog();
        mRemoteViewSiriStatus = new RemoteViews(PhoneHmiConstants.TAG_PHONE_INTENT_ACTION,
                R.layout.siri_status_remote_view);
        TraceLog.exitLog();

    }

    /**
     * @brief Method to get singleton instance.
     * @param context : Context instance
     */
    public static synchronized StatusBarManager getInstance(Context context) {
        TraceLog.entryLog();
        if (sSingletonInstance == null) {
            sSingletonInstance = new StatusBarManager(context);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "New instance created");
        }

        if (sSingletonInstance != null) {
            sSingletonInstance.initStatusBarSupport(context);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Instance HashCode :: "
                    + sSingletonInstance.hashCode());
        }
        return sSingletonInstance;
    }

    /**
     * @brief Method to set status bar visibility.
     */
    public void setStatusBarVisibility() {
        TraceLog.entryLog();
        mVisibilityStatus = checkVisibilityStatus();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, VISIBILITY_STATUS
                + mVisibilityStatus);
        mLogUtility.info(PhoneHmiLogIds.STATUS_BAR_MANAGER_VISIBILITY_STATUS, VISIBILITY_STATUS
                + mVisibilityStatus, VISIBILITY_STATUS
                + mVisibilityStatus);
        displayStatusDetails();

        TraceLog.exitLog();

    }

    /**
     * @brief Function used to check the device enable status.
     * @param callDataList : List value represents various call status.     *
     * @return boolean  : Return the dialing status.
     */
    private boolean isDeviceHfpEnabled(List<CallData> callDataList) {
        TraceLog.entryLog();
        boolean isDeviceEnabled = false;
        if (callDataList != null && !callDataList.isEmpty()) {
            for (CallData callData : callDataList) {
                if (callData != null && callData.getDeviceId() != null
                        && mDeviceDetailsPresenter != null) {
                    isDeviceEnabled = mDeviceDetailsPresenter.getDeviceHfpEnableStatus(
                            callData.getDeviceId());
                    if (isDeviceEnabled) {
                        break;
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callData is null");
                    mLogUtility.warn(PhoneHmiLogIds.SBM_IDHE_CALLDATA_OR_DVCID_NULL);
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callDataList is null or empty");
            mLogUtility.warn(PhoneHmiLogIds.SBM_IDHE_CALLDATA_LIST_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isDeviceEnabled: " + isDeviceEnabled);
        mLogUtility.info(PhoneHmiLogIds.PH_SBM_IS_DEVICE_ENABLED, isDeviceEnabled);
        TraceLog.exitLog();
        return isDeviceEnabled;
    }

    /**
     * @brief Method to set status bar visibility.
     * @param siriStatus : siri status
     */
    public void setSiriStatusBarVisibility(boolean siriStatus) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.STATUS_BAR_SIRI_STATUS, siriStatus);
        mSiriStatus = siriStatus;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " siri status " + mSiriStatus
                + " siri added " + mSiriAdded);
        mLogUtility.info(PhoneHmiLogIds.STATUS_BAR_SIRI_ADDED, mSiriAdded);
        if (!mSiriStatus && mSiriAdded) {
            //hide siri details from statusbar when siri is disconnected
            hideSiriStatus();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "siri displayed ");
        }
        displayStatusDetails();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set device Id
     * @param deviceId : deviceId of the device
     */
    public void setDeviceId(String deviceId) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.STATUS_BAR_SIRI_DEVICE_ID, "Active_DeviceId: " + deviceId);
        mActiveVrDeviceId = deviceId;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set status bar visibility.
     */
    public void setScreenToService(int screenId) {
        TraceLog.entryLog();
        mPhoneBookPresenter.setCurrentHmiScreen(screenId);
        TraceLog.exitLog();

    }

    /**
     * @brief Method to decide visibility for status bar.
     */
    private boolean checkVisibilityStatus() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "PS checkVisibilityStatus :: mIsProjectionOnTop : " + mIsProjectionOnTop);
        boolean isCarLifeActive = false;
        boolean visibility;
        if (mDeviceDetailsPresenter != null) {
            isCarLifeActive = mDeviceDetailsPresenter.isCarlifeProjectionActive();
            mIsAnyProjectionActive = mDeviceDetailsPresenter.isAnyProjectionActive();
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsAnyProjectionActive : " + mIsAnyProjectionActive);
        mLogUtility.info(PhoneHmiLogIds.PH_SBM_IS_CARLIFE_ACTIVE, isCarLifeActive);
        mLogUtility.info(PhoneHmiLogIds.PH_SBM_IS_PROJECTION_ACTIVE, mIsAnyProjectionActive);
        mLogUtility.info(PhoneHmiLogIds.PH_SBM_IS_PROJECTION_ON_TOP, mIsProjectionOnTop);
        //Fix for CACDF-57769,CACDF-65606
        //Status bar is not needed to show
        //if projection(except carLife) is active and projection screen is showing on top
        if ((mIsAnyProjectionActive && !isCarLifeActive) || mIsProjectionOnTop) {
            visibility = false;
            mLogUtility.info(PhoneHmiLogIds.PH_SBM_PROJECTION_VISIBILITY_TRIGGERED);
            //setting true if,user is in other module.
        } else if (isUserInOtherModule()) {
            visibility = true;
        } else {
            int screenId = mPhoneBookPresenter.getCurrentHmiScreen();
            //Check the current active screen
            //Need to show status bar, if screen is other than keypad or call tab
            if (PhoneHmiConstants.SCREEN_ID_DEFAULT_KEYPAD_TAB == screenId
                    || PhoneHmiConstants.SCREEN_ID_CALL_IN_PROGRESS == screenId) {
                visibility = false;
            } else {
                visibility = true;
            }
            //Check the current active screen is keypad of 8.4 & 10.1L
            //And if active call is not in active phone
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)
                    && mActiceCallDevice != null && mDeviceDetailsPresenter != null
                    && !(mActiceCallDevice.equals(mDeviceDetailsPresenter.getActivePhone()))
                    && PhoneHmiConstants.SCREEN_ID_DEFAULT_KEYPAD_TAB == screenId) {
                visibility = true;
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "visibility is : "
                        + visibility);
            }

            int currentActiveTab = mPhoneFragmentPresenter.getLastViewedTab();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "currentActiveTab : "
                    + currentActiveTab);
            //CACDF-38326 - Fix for displaying call details on favorite screen -start
            if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                //CACDF-32613-Logic for identifying call tab is currently visible to user.
                if ((isUserInPhoneModule() || mDeviceDetailsPresenter.isPhoneScreenShowing())
                        && currentActiveTab != PhoneHmiConstants.TAB_ID_PHONE_BOOK
                        && currentActiveTab != PhoneHmiConstants.TAB_ID_RECENTS
                        && currentActiveTab == PhoneHmiConstants.TAB_ID_DEVICE
                        && mCallDetailsPresenter != null) {
                    //CACDF-46924 - Display current call timer on status bar for device manager screen
                    //via loading vehicle module.
                    if (mCallDetailsPresenter.getActiveStatus()) {
                        visibility = false;
                    } else {
                        visibility = true;
                    }
                }
                //CACDF-161082,CACDF-73166 - Fix to display call timer in statusbar when DM screen is visible to user
                if (mPhoneFragmentPresenter.getDmInForegroundStatus() && mPhoneFragmentPresenter.getIsModuleSwitch()) {
                    visibility = true;
                    mLogUtility.info(PhoneHmiLogIds.PH_SBM_DM_ACTIVE_AND_OTHER_MODULE);
                }
            } else {
                if ((isUserInPhoneModule() || mDeviceDetailsPresenter.isPhoneScreenShowing())
                        && mCallDetailsPresenter != null && mCallDetailsPresenter.getActiveStatus()
                        && !mPhoneFragmentPresenter.getShortcutActivityStatus()) {
                    if (currentActiveTab == PhoneHmiConstants.TAB_ID_CALL_EPF) {
                        visibility = false;
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Statusbar_visibility:" + visibility);
                        mLogUtility.info(PhoneHmiLogIds.PH_SBM_CALL_ACTIVE_AND_EPF_SCREEN);
                        if (mPhoneFragmentPresenter.getDmInForegroundStatus()) {
                            visibility = true;
                        } else {
                            mLogUtility.info(PhoneHmiLogIds.PH_SBM_CVS_DM_IS_NOT_ACTIVE);
                        }
                    } else if (currentActiveTab == PhoneHmiConstants.TAB_ID_KEYPAD_EPF) {
                        visibility = false;
                        //Set status bar visibility true when active-call device changes.
                        if (mActiceCallDevice != null && mDeviceDetailsPresenter != null
                                && !(mActiceCallDevice.equals(mDeviceDetailsPresenter.getActivePhone()))) {
                            visibility = true;
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "visibility_of_Statusbar: "
                                    + visibility);
                        }
                    } else {
                        // do nothing
                    }
                }
            }
            // CACDF-38326 - End
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " " + visibility + "" + screenId);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " " + visibility);
        mLogUtility.info(PhoneHmiLogIds.PH_SBM_CHECK_VISIBILITY_STATUS_VISIBILITY, visibility);
        TraceLog.exitLog();
        return visibility;
    }

    /**
     * @brief Method to check other module is currently showing.
     * @return  boolean : true if other modules are showing
     */
    private boolean isUserInOtherModule() {
        TraceLog.entryLog();
        boolean isUserinOtherModule = false;
        if (mDeviceDetailsPresenter != null) {
            mTopActivity = mDeviceDetailsPresenter.getTopActivity();
        }
        if (mTopActivity.equals(PhoneHmiConstants.MEDIA_PACKAGE)
                || mTopActivity.equals(PhoneHmiConstants.VEHICLE_PACKAGE)
                || mTopActivity.equals(PhoneHmiConstants.APPS_PACKAGE)
                || mTopActivity.equals(PhoneHmiConstants.CLIMATE_PACKAGE)
                || mTopActivity.equals(PhoneHmiConstants.PERSONAL_ACCOUNT_PACKAGE)) {
            isUserinOtherModule = true;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isUserInOtherModule "
                + isUserinOtherModule);
        mLogUtility.info(PhoneHmiLogIds.PH_SBM_IS_USER_IN_OTHER_MODULE, isUserinOtherModule);
        TraceLog.exitLog();
        return isUserinOtherModule;
    }

    /**
     * @brief Method to set Top activity
     * @param topActivity : value of top activity
     */
    public void setTopActivityPackage(String topActivity) {
        TraceLog.entryLog();
        if (topActivity != null) {
            mLogUtility.info(PhoneHmiLogIds.PH_SBM_SET_TOP_ACTIVITY, topActivity);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Topactivity "
                    + topActivity);
            mTopActivity = topActivity;
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PH_SBM_TOP_ACTIVITY_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add call status to status bar .
     */
    private void addCallStatus() {
        TraceLog.entryLog();
        PhoneUtilities.logPrivateData(PhoneHmiLogIds.PH_SBM_CALL_CALLDATA_STATUS, mCallStatus, Log.INFO);
        if (mCallDetailsPresenter != null) {
            List<CallData> callDataList = mCallDetailsPresenter.getCurrentCalls();
            if (callDataList != null && callDataList.size() > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SBSPHT: addcallstatus entry");
                // CACAQ-11574 - To avoid exception , use resource id instead of Bitmap directly.
                if (mContext != null) {
                    int phoneResId = mContext.getResources().getIdentifier(PhoneDrawableConstants.Call
                                    .IC_CALL_SUCESS,
                            PhoneStringConstants.RESOURCE_TYPE,
                            PhoneStringConstants.RESOURCE_PACKAGE);
                    mRemoteViewCallStatus.setTextViewText(R.id.text_view_call_status, mCallStatus);
                    mRemoteViewCallStatus.setTextViewText(R.id.text_view_call_duration, mFormattedDuration);
                    mRemoteViewCallStatus.setImageViewIcon(R.id.image_view_call_icon, Icon.createWithResource(
                            PhoneStringConstants.RESOURCE_PACKAGE, phoneResId));
                    if (mStatusBarSupport != null) {
                        try {
                            mStatusBarSupport.addStatusBarInfoView(mRemoteViewCallStatus,
                                    PhoneHmiConstants.PRIORITY, PhoneHmiConstants.CALL_STATUS_VALUE);
                            mCallDataAdded = true;
                            mPrvCallData = mStatusCallData;
                            setCallAddedStatusToSharedPreferences(mCallDataAdded);
                        } catch (IllegalArgumentException e) {
                            TraceLog.exceptionLog("Illegal argument exception in addcallstatus", e);
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    "SBSPHT: addcallstatus exception");
                            //Before adding new remote view,remove last added remoteview ifany exception occured.
                            mStatusBarSupport.removeStatusBarInfoView(PhoneHmiConstants.CALL_STATUS_VALUE);
                            mCallDataAdded = false;
                            setCallAddedStatusToSharedPreferences(mCallDataAdded);
                            mLogUtility.info(PhoneHmiLogIds.REMOVED_LAST_CALL_VIEW_FROM_STATUS_BAR_DURING_EXCEPTION);
                            // remoteView is overflowed, create a new one and re-try:
                            initiateRemoteViewForCall();
                            mRemoteViewCallStatus.setTextViewText(R.id.text_view_call_status, mCallStatus);
                            mRemoteViewCallStatus.setTextViewText(R.id.text_view_call_duration, mFormattedDuration);
                            mRemoteViewCallStatus.setImageViewIcon(R.id.image_view_call_icon, Icon.createWithResource(
                                    PhoneStringConstants.RESOURCE_PACKAGE, phoneResId));
                            mStatusBarSupport.addStatusBarInfoView(mRemoteViewCallStatus,
                                    PhoneHmiConstants.PRIORITY, PhoneHmiConstants.CALL_STATUS_VALUE);
                            mCallDataAdded = true;
                            mPrvCallData = mStatusCallData;
                            setCallAddedStatusToSharedPreferences(mCallDataAdded);
                            mLogUtility.info(PhoneHmiLogIds.ADDED_CALL_VIEW_AFTER_EXCEPTION);
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SBSPHT: mStatusBarSupport is null");
                    }
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCallDataAdded status: "
                            + mCallDataAdded);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add siri status to status bar .
     */
    private void addSiriStatus() {
        TraceLog.entryLog();
        boolean iphoneStatus = getIphoneStatus();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "siri_Iphone_Status " + iphoneStatus);
        mLogUtility.info(PhoneHmiLogIds.PH_SBM_ADD_SIRI_STATUS, iphoneStatus);
        String siriListening = null;
        if (iphoneStatus) {
            siriListening = PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.VrScreen.SIRI_LISTENING_TEXT);
        } else {
            siriListening = PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.VrScreen.VR_LISTENING_TEXT);
        }
        if (mRemoteViewSiriStatus != null) {
            mRemoteViewSiriStatus.setTextViewText(R.id.text_view_siri_status,
                    siriListening);
            if (mStatusBarSupport != null) {
                try {
                    mStatusBarSupport.addStatusBarInfoView(mRemoteViewSiriStatus,
                            PhoneHmiConstants.PRIORITY, PhoneHmiConstants.SIRI_STATUS_VALUE);
                    mSiriAdded = true;
                    mLogUtility.info(PhoneHmiLogIds.ADDED_SIRI_VIEW_IN_STATUS_BAR);
                } catch (IllegalArgumentException e) {
                    TraceLog.exceptionLog("Illegalargumentexception in addSiriStatus", e);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SBSPHT: addcallstatus exception");
                    //Before adding new remote view,remove last added remoteview ifany exception occured.
                    mStatusBarSupport.removeStatusBarInfoView(PhoneHmiConstants.SIRI_STATUS_VALUE);
                    mSiriAdded = false;
                    mLogUtility.info(PhoneHmiLogIds.REMOVED_LAST_SIRI_VIEW_FROM_STATUS_BAR_DURING_EXCEPTION);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SBSPHT: removing last hashcode");
                    // remoteView is overflowed, create a new one and re-try:
                    mRemoteViewCallStatus = new RemoteViews(PhoneHmiConstants.TAG_PHONE_INTENT_ACTION,
                            R.layout.siri_status_remote_view);
                    mRemoteViewSiriStatus.setTextViewText(R.id.text_view_siri_status,
                            siriListening);
                    mStatusBarSupport.addStatusBarInfoView(mRemoteViewSiriStatus,
                            PhoneHmiConstants.PRIORITY, PhoneHmiConstants.SIRI_STATUS_VALUE);
                    mSiriAdded = true;
                    mLogUtility.info(PhoneHmiLogIds.ADDED_SIRI_CALL_VIEW_AFTER_EXCEPTION);
                }
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mSiriAdded status: "
                    + mSiriAdded);
            mLogUtility.info(PhoneHmiLogIds.PH_SBM_ADDCALL_SIRI_STATUS, mSiriAdded);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.STATUS_BAR_ADD_SIRI_VIEW_NULL,
                    "StatusBarManager addSiriStatus mRemoteViewSiriStatus null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get iphone status.
     * @return boolean : Status of iphone or not.
     */
    private boolean getIphoneStatus() {
        TraceLog.entryLog();
        boolean iphoneStatus = false;
        DeviceData deviceData = null;
        if (mActiveVrDeviceId != null && mDeviceDetailsPresenter != null) {
            deviceData = mDeviceDetailsPresenter.getDeviceDataFromDeviceId(mActiveVrDeviceId);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "status bar deviceID is null");
        }
        if (deviceData != null) {
            mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_STATUS_BAR_DEVICE_DATA, "DEVICE_DATA: "
                    + deviceData.toString());
            iphoneStatus = deviceData.isAppleorNot();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "status bar devicedata is null");
        }
        mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_STATUS_BAR_IPHONE_STATUS, iphoneStatus);
        TraceLog.exitLog();
        return iphoneStatus;
    }


    /**
     * @brief Method to hide call status to status bar .
     */
    public void hideCallStatus() {
        TraceLog.entryLog();
        mRemoteViewCallStatus.setTextViewText(R.id.text_view_call_status,
                PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.EMPTY_DEVICE_STATUS));
        mRemoteViewCallStatus.setTextViewText(R.id.text_view_call_duration,
                PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.EMPTY_DEVICE_STATUS));
        mRemoteViewCallStatus.setImageViewIcon(R.id.image_view_call_icon, null);
        if (mStatusBarSupport != null) {
            mStatusBarSupport.removeStatusBarInfoView(PhoneHmiConstants.CALL_STATUS_VALUE);
            mCallDataAdded = false;
            setCallAddedStatusToSharedPreferences(mCallDataAdded);
            mLogUtility.info(PhoneHmiLogIds.REMOVED_CALL_VIEW_FROM_STATUS_BAR);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SBSPHT: mStatusBarSupport  null");
            mLogUtility.info(PhoneHmiLogIds.PH_SBM_HIDCALL_CALLDATA_STATUS, mCallDataAdded);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCallDataAdded status: "
                + mCallDataAdded);
        TraceLog.exitLog();

    }

    /**
     * @brief Method to hide siri status to status bar .
     */
    private void hideSiriStatus() {
        TraceLog.entryLog();
        if (mRemoteViewSiriStatus != null) {
            mRemoteViewSiriStatus.setTextViewText(R.id.text_view_siri_status,
                    PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.EMPTY_DEVICE_STATUS));
            if (mStatusBarSupport != null) {
                mStatusBarSupport.removeStatusBarInfoView(PhoneHmiConstants.SIRI_STATUS_VALUE);
                mSiriAdded = false;
                mLogUtility.info(PhoneHmiLogIds.REMOVED_SIRI_VIEW_FROM_STATUS_BAR);
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.STATUS_BAR_HIDE_SIRI_VIEW_NULL,
                    "StatusBarManager hideSiriStatus mRemoteViewSiriStatus null");
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mSiriAdded status: "
                + mSiriAdded);
        mLogUtility.info(PhoneHmiLogIds.PH_SBM_HIDECALL_SIRI_STATUS, mSiriAdded);
        TraceLog.exitLog();
    }


    /**
     * @brief Overridden function used to get the call details of current call.
     * @param callDataList : Current call data list.
     */
    @Override
    public void callStatusChanged(List<CallData> callDataList) {
        TraceLog.entryLog();
        if (mDeviceDetailsPresenter != null) {
            mIsAnyProjectionActive = mDeviceDetailsPresenter.isAnyProjectionActive();
        }
        if (mDeviceSettingsPresenter != null) {
            mIsProjectionOnTop = mDeviceSettingsPresenter.isProjectionScreenShown();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceSettingsPresenter null");
        }
        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)
            && callDataList != null && !callDataList.isEmpty()) {
            for (CallData callData : callDataList) {
                mActiceCallDevice = callData.getDeviceId();
            }
        }

        boolean isAnyHfpEnable = isDeviceHfpEnabled(mCallDetailsPresenter.getAllCurrentCalls());
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isAnyProjectionActive : "
                + mIsAnyProjectionActive + " isAnyHfpEnable : " + isAnyHfpEnable);
        mLogUtility.info(PhoneHmiLogIds.PH_SBM_SWITCH_TO_CALL_TAB_IS_ANY_PROJECTION_ENABLED,
                mIsAnyProjectionActive);
        mLogUtility.info(PhoneHmiLogIds.PH_SBM_SWITCH_TO_CALL_TAB_IS_ANY_HFP_DEVICE_ENABLED,
                isAnyHfpEnable);
        mVisibilityStatus = checkVisibilityStatus();
        mStatusCallData = getCallDataForStatus(callDataList);
        mCallStatus = getActiveCallInformation(mStatusCallData);
        PhoneUtilities.logPrivateData(PhoneHmiLogIds.PH_SBM_CALL_STATUS, mCallStatus, Log.INFO);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCallStatus : " + mCallStatus);
        // If call data is same as previous data no need to update status bar again
        if (mPrvCallData == null) {
            mLogUtility.info(PhoneHmiLogIds.PH_SBM_CSC_PRVCALLDATA_NULL);
            displayStatusDetails();
        } else if (mStatusCallData != null
                && !mPrvCallData.equals(mStatusCallData)) {
            displayStatusDetails();
        } else if (mStatusCallData != null
                && mPrvCallData.equals(mStatusCallData)) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "newCallData value: "
                    + mStatusCallData.toString());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "previousData value: "
                    + mPrvCallData.toString());
            mLogUtility.info(PhoneHmiLogIds.PH_SBM_CSC_NEW_CALL_DATA_VALUE, mStatusCallData.toString());
            PhoneUtilities.logPrivateData(PhoneHmiLogIds.PH_SBM_CSC_NEW_CALL_DATA_NAME_AND_NUM,
                    mStatusCallData.callDataValues(), Log.INFO);
            mLogUtility.info(PhoneHmiLogIds.PH_SBM_CSC_PREVIOUS_CALL_DATA_VALUE,
                    mPrvCallData.toString());
            PhoneUtilities.logPrivateData(PhoneHmiLogIds.PH_SBM_CSC_PREVIOUS_CALL_DATA_VALUE,
                    mPrvCallData.callDataValues(), Log.INFO);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "callData.getCallNumber() and callData.getCallId() " + mPrvCallData.callDataValues());
            mLogUtility.info(PhoneHmiLogIds.PH_SBM_CSC_NEW_PREVIOUS_DATA_SAME);
        } else if (mStatusCallData == null) {
            //CACDF-79208:Clear call info when call is terminated
            resetPhoneTab();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mStatusCallData is null ");
            mLogUtility.info(PhoneHmiLogIds.PH_SBM_CSC_CALL_DATA_NULL);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mStatusCallData" + mStatusCallData);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify rebind success status.
     */
    @Override
    public void rebindSuccessPhoneService() {
        //Do nothing.
    }

    /**
     * @param callId   : Contains the active call Id
     * @param duration : Contains the call duration
     * @brief Method used to notify call duration changes.
     */
    @Override
    public void callDurationChanged(int callId, long duration) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PS :: callDurationChanged triggered");
        mVisibilityStatus = checkVisibilityStatus();
        mStatusCallData = getCallDataForStatus(mCallDetailsPresenter.getCurrentCalls());
        //CACDF-83969 :Fix for Misbehaviour of Call information on status bar
        if (mStatusCallData != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mStatusCallData not null entry");
            if (mCallStatus == null || mCallStatus.trim().isEmpty()) {
                mCallStatus = getActiveCallInformation(mStatusCallData);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "updatecallduration mstatus" + mCallStatus);
                mLogUtility.info(PhoneHmiLogIds.PH_SBM_DISPLAY_STATUS_DETAILS_MSTATUS, mCallStatus);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCallStatus not fetched");
                mLogUtility.info(PhoneHmiLogIds.PH_SBM_CALL_DURATION_CHANGED_CALL_STATUS_NOT_FETCHED);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mStatusCallData is null");
            mLogUtility.info(PhoneHmiLogIds.PH_SBM_CALL_DURATION_CHANGED_STATUS_CALL_DATA_NULL);
        }
        if (mStatusCallData != null && mStatusCallData.getCallId() == callId) {
            mFormattedDuration = PhoneUtilities.formatCallDuration(duration);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Display onupdatecallDuration");
            mLogUtility.info(PhoneHmiLogIds.PH_SBM_UPDATE_CALL_DURATION);
            displayStatusDetails();
        } else {
            if (!mVisibilityStatus && (mCallDataAdded || getCallAddedStatusFromSharedPreferences())) {
                mLogUtility.info(PhoneHmiLogIds.PH_SBM_UPDATE_CALL_DURATION_HIDECALL_STATUS);
                hideCallStatus();
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mVisibilityStatus: " + mVisibilityStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to show siri or call details in status bar accordingly
     */
    private void displayStatusDetails() {
        TraceLog.entryLog();
        if (mStatusCallData != null && mVisibilityStatus) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mStatusCallData : "
                    + mStatusCallData.toString());
            mLogUtility.info(PhoneHmiLogIds.PH_SBM_DISPLAY_STATUS_DETAILS_MSTATUS_CALLDATA, mStatusCallData.toString());
            PhoneUtilities.logPrivateData(PhoneHmiLogIds.PH_SBM_DISPLAY_STATUS_DETAILS_MSTATUS_CALLDATA,
                    mStatusCallData.callDataValues(), Log.INFO);
            mLogUtility.info(PhoneHmiLogIds.PH_SBM_DISPLAY_STATUS_DETAILS_MSIRISTATUS, mSiriStatus);
            if (!mStatusCallData.getIsCarPlayCall()) {
                addCallStatus();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mStatusCallData getIsCarPlayCall false");
                mLogUtility.info(PhoneHmiLogIds.PH_SBM_DISPLAY_STATUS_DETAILS_GET_IS_CAR_PLAY_CALL_FALSE);
            }
            //CACDF-31544-Listening shown over projection screen
        } else if (mSiriStatus && mStatusCallData == null && !mIsAnyProjectionActive) {
            addSiriStatus();
        } else {
            // To avid unwanted calling of RemoveStatusbarinfoview need to check wether it is already added.
            mLogUtility.info(PhoneHmiLogIds.PH_SBM_DISPLAY_STATUS_DETAILS_HIDECALL_STATUS,
                    "mCallDataAdded" + mCallDataAdded + "mSiriAdded" + mSiriAdded);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "hide call mCallDataAdded : "
                    + mCallDataAdded);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "hide call mSiriAdded : "
                    + mSiriAdded);
            if (mCallDataAdded  || getCallAddedStatusFromSharedPreferences()) {
                hideCallStatus();
            } else if (mSiriAdded) {
                hideSiriStatus();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Call or Siri not added on statusbar");
                mLogUtility.warn(PhoneHmiLogIds.PH_SBM_HIDECALL_NO_CALL_OR_SIRI_ADDED);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to extract the call details of current call.
     * @param callDataList : Current call data list.
     * @return CallData : extracted active call data.
     */
    @Nullable
    private CallData getCallDataForStatus(List<CallData> callDataList) {
        TraceLog.entryLog();
        CallData activeCallData = null;
        CallData holdCallData = null;
        CallData dialingCallData = null;
        for (CallData loopData : callDataList) {
            if ((loopData.getCallStatus() == CallData.CALL_STATE_ACTIVE)) {
                if (activeCallData == null) {
                    activeCallData = loopData;
                }
            } else if (loopData.getCallStatus() == CallData.CALL_STATE_HOLD) {
                mFormattedDuration = PhoneHmiConstants.STRING_EMPTY;
                if (holdCallData == null) {
                    holdCallData = loopData;
                }
            } else if (loopData.getCallStatus() == CallData.CALL_STATE_DIALING) {
                if (dialingCallData == null) {
                    dialingCallData = loopData;
                }
            } else if (loopData.getCallStatus() == CallData.CALL_STATE_TERMINATED) {
                mFormattedDuration = PhoneHmiConstants.STRING_EMPTY;
                mCallStatus = PhoneHmiConstants.STRING_EMPTY;
                mLogUtility.info(PhoneHmiLogIds.PH_SBM_CALL_STATUS_EMPTY);
            } else {
                //do nothing
            }
        }

        CallData statusCallData = null;
        if (dialingCallData != null) {
            statusCallData = dialingCallData;
        } else if (activeCallData != null) {
            statusCallData = activeCallData;
        } else if (holdCallData != null) {
            statusCallData = holdCallData;
        } else {
            //do nothing
        }

        if (statusCallData != null) {
            if (statusCallData.getIsConference()) {
                mFormattedDuration =  PhoneHmiConstants.STRING_EMPTY;
            } else {
                int callStatus = statusCallData.getCallStatus();
                if (callStatus == CallData.CALL_STATE_DIALING) {
                    mFormattedDuration = PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.MultiCallScreen.CALLING);
                } else if (callStatus == CallData.CALL_STATE_TERMINATED) {
                    mFormattedDuration = PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.MultiCallScreen.CALL_ENDED);
                } else {
                    mFormattedDuration = PhoneHmiConstants.STRING_EMPTY;
                }
            }
        }
        mLogUtility.info(PhoneHmiLogIds.STATUS_BAR_MANAGER_GET_CALL_DATA_FOR_STATUS_FORMATTED_DURATION,
                mFormattedDuration);
        TraceLog.exitLog();
        return statusCallData;
    }

    /**
     * @brief Overridden function used to notify the call duration changes
     * @param callId : Contains the active call Id
     * @param duration : Contains the call duration
     */
    @Override
    public void updateCallDuration(int callId, long duration) {
        TraceLog.entryLog();
        //Do nothing
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to notify the call audio transfer changes.
     * @param deviceId : Contains the bluetooth device address
     * @param state : Contains the audio transfer status
     */
    @Override
    public void callAudioTransferStatusChanged(String deviceId, int state) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to notify the call mute status changes.
     * @param micMuteStatus : mic mute status.
     */
    @Override
    public void callMuteStatusChanged(int micMuteStatus) {
        //do nothing.
    }

    /**
     * @brief The function is to remove the view.
     * @param callDataList : View class object to be removed
     */
    @Override
    public void removeMultiCallScreen(List<CallData> callDataList) {
        TraceLog.entryLog();
        TraceLog.exitLog();

    }

    /**
     * @brief The function is to close PU0047 popup
     */
    @Override
    public void closePU0047Popup() {
        //Do nothing
    }

    /**
     * @brief Overridden function used to end call and dial Popup
     */
    @Override
    public void closeEndCallAndDialPopup() {
        //Do nothing
    }

    /**
     * @brief Function used to notify to close end call and dial popup.
     */
    @Override
    public void dismissEndCallAndDialPopup() {
        //Do Nothing
    }

    /**
     * @brief Method used to switch to call tab.
     * @param callDataList : Contains the call detail list
     */
    @Override
    public void switchToCallTab(List<CallData> callDataList) {
        //Do Nothing
    }

    /**
     * @brief Overridden function used to enable shortcut calls.
     * @param deviceId : Contains device id
     */
    @Override
    public void isShortcutEnable(String deviceId) {
        //Do nothing
    }

    /**
     * @brief Overridden function used to reset the phone tab.
     */
    @Override
    public void resetPhoneTab() {
        TraceLog.entryLog();
        mCallStatus = PhoneHmiConstants.STRING_EMPTY;
        mLogUtility.info(PhoneHmiLogIds.PH_SBM_RESET_PHONE_TAB_CALLSTATUS_EMPTY);
        mFormattedDuration = PhoneHmiConstants.STRING_EMPTY;
        if (mCallDataAdded || getCallAddedStatusFromSharedPreferences()) {
            hideCallStatus();
            mLogUtility.info(PhoneHmiLogIds.PH_SBM_RESET_PHONE_TAB_HIDECALL_STATUS);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PH_SBM_RESET_PHONE_TAB_NO_CALL_ADDED);
        }
        TraceLog.exitLog();
    }



    /**
     * @brief This method used to update the view of incoming call
     * @param callData : Contains the call details
     * @param incomingStatus : Contains the call status used to check whether it is an Incoming call
     */
    @Override
    public void incomingCallStatusChanged(CallData callData, boolean incomingStatus) {
        TraceLog.entryLog();
        TraceLog.exitLog();

    }

    /**
     * @brief Function used to handle device disconnection. All the Phone tabs except Devices tab
     *        will be disabled(greyed out) if no device is connected and switch to Devices tab.
     * @param deviceId : Id of a particular device.
     */
    @Override
    public void onDisconnected(@NonNull String deviceId) {
        //Do Nothing
    }

    /**
     * @brief Function used to handle device disconnection. All the Phone tabs will be enabled
     *        if they are disabled(greyed out) when a device is connected.
     */
    @Override
    public void onConnected() {
        //Do nothing
    }

    /**
     * @brief Function used to handle tab enable and disable states
     */
    @Override
    public void changeTabEnableStatus() {
        //Do Nothing
    }

    /**
     * @brief Assigns corresponding screen to different tabs.
     */
    @Override
    public void loadScreen() {
        //Do Nothing
    }

    /**
     * @brief Assigns corresponding screen to different tabs.
     */
    @Override
    public void loadScreenOnRebind() {
        //Do Nothing
    }

    /**
     * @brief Overridden method to notify voice recognition status
     * @param vrStatus : Voice recognition status.1 if voice recognition starts else 0.
     */
    @Override
    public void voiceRecognitionStatusChanged(@PhoneHmiConstants.VoiceRecognition int vrStatus) {
        TraceLog.entryLog();
        //Do Nothing
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden Method to show device manager
     */
    @Override
    public void showDeviceManager() {
        //Do Nothing
    }

    /**
     * @brief Method to handle device manager popup
     * @param showStatus : represent the screen device manager popup status.
     */
    @Override
    public void handleDeviceManagerPopup(boolean showStatus) {
        //do nothing.
    }

    /**
     * @brief Method used to get active call number/name
     * @param activeCallData currently active call data
     * @return String active call number/contact name
     */
    private String getActiveCallInformation(CallData activeCallData) {
        TraceLog.entryLog();
        String phoneContactName = PhoneConstants.EMPTY_STRING;
        if (activeCallData != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "callData.getIsConference() " + activeCallData.getIsConference());
            if (!activeCallData.getIsConference()) {
                if (activeCallData.getContactName() != null
                        && !(activeCallData.getContactName().trim().isEmpty())) {
                    phoneContactName = PhoneUtilities.unicodeWrap(activeCallData.getContactName());
                }
                if (phoneContactName == null || phoneContactName.trim().isEmpty()) {
                    // no name
                    if (activeCallData.getCallNumber() != null && !activeCallData.getCallNumber().isEmpty()) {
                        phoneContactName = PhoneUtilities.unicodeWrap(PhoneUtilities.getAsYouTypeNumberFormatForRegion(
                                mCountryCode, activeCallData.getCallNumber()));
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contactNumber :"
                                + phoneContactName);
                        PhoneUtilities.logPrivateData(PhoneHmiLogIds
                                        .STATUS_BAR_MGR_GET_ACTIVE_CALL_INFO_PHONE_CONTACT_NUMBER,
                                phoneContactName, Log.INFO);
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PRIVATE_NUMBER");
                        phoneContactName = PhoneUtilities.getResourceString(mContext,
                                PhoneStringConstants.ActiveCallScreen.PRIVATE_NUMBER);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callData CallNumber is null");
                    }
                }
                if (mEmergencyNumbers != null && !mEmergencyNumbers.isEmpty()) {
                    try {
                        if (activeCallData.getCallNumber()
                                .equals(mEmergencyNumbers.get(PhoneConstants.EMERGENCY_NUMBER_INDEX))) {
                            phoneContactName = PhoneUtilities.getResourceString(mContext,
                                    PhoneStringConstants.ActiveCallScreen.EMERGENCY_NUMBER);
                        } else if (!(mEmergencyNumbers.get(PhoneConstants.TOWING_NUMBER_INDEX).isEmpty())
                                && activeCallData.getCallNumber()
                                .equals(mEmergencyNumbers.get(PhoneConstants.TOWING_NUMBER_INDEX))) {
                            phoneContactName = PhoneUtilities.getResourceString(mContext,
                                    PhoneStringConstants.ActiveCallScreen.TOWING_NUMBER);
                        } else {
                            //Do nothing
                        }
                    } catch (IndexOutOfBoundsException indexOutOfBoundsException) {
                        TraceLog.exceptionLog("Index out of bounds exception", indexOutOfBoundsException);
                        mLogUtility.error(PhoneHmiLogIds.STATUS_BAR_MGR_GACI_EXCEPTION,
                                indexOutOfBoundsException.getMessage());
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "emergency list empty");
                    mLogUtility.warn(PhoneHmiLogIds.STATUS_BAR_MGR_EMERGENCY_NMBR_EMPTY);
                }
            } else {
                phoneContactName = PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.ActiveCallScreen.CALL_CONFERENCE);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "active callData is null");
            mLogUtility.info(PhoneHmiLogIds.STATUS_BAR_MGR_GET_ACTIVE_CALL_INFO_ELSE,
                    String.valueOf(phoneContactName.length()));
        }
        PhoneUtilities.logPrivateData(PhoneHmiLogIds.STATUS_BAR_MGR_GET_ACTIVE_CALL_INFO_CONTACT_NAME,
                phoneContactName, Log.INFO);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "active call number:" + phoneContactName);
        TraceLog.exitLog();
        return phoneContactName;
    }

    /**
     * @brief This method will be invoked when Hfp connection status change is received.
     * @param status : Hfp status.
     * @param deviceId : Paired device details.
     */
    @Override
    public void onHfpStatusChanged(String deviceId, int status) {
     //Do nothing
    }

    /**
     * @brief This method will be invoked when A2DP connection status change is received.
     * @param status : A2dp status.
     * @param deviceId : Paired device details.
     */
    @Override
    public void onA2dpStatusChanged(String deviceId, int status) {
        //Do nothing
    }

    /**
     * @brief This method will be invoked when AVRCP connection status change is received.
     * @param status : AVRCP status.
     * @param deviceId : Paired device details.
     */
    @Override
    public void onAvrcpStatusChanged(String deviceId, int status) {
        //Do nothing
    }

    /**
     * @brief This method will be invoked when Projection connection status change is received.
     * @param status : Projection status.
     * @param deviceId : Paired device details.
     * @param projectionType : Type of Projection.
     */
    @Override
    public void onProjectionStatusChanged(String deviceId, int status, int projectionType) {
        TraceLog.entryLog();
        if (mDeviceDetailsPresenter != null) {
            mIsAnyProjectionActive = mDeviceDetailsPresenter.isAnyProjectionActive();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsAnyProjectionActive" + mIsAnyProjectionActive);
            mLogUtility.info(PhoneHmiLogIds.PH_SBM_CHECK_VISIBILITY_STATUS_ISANY_PROJECTION_ACTIVE,
                    mIsAnyProjectionActive);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceDetailsPresenter is null");
            mLogUtility.info(PhoneHmiLogIds.PH_SBM_ON_PROJECTION_STATUS_CHANGED);
        }
        checkVisibilityStatus();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method used for updating phonebook based on connection status.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onPbapStateChanged(DeviceData deviceData) {
       //Do nothing
    }

    /**
     * @brief This method is used for handling the contacts list change event.
     * @param deviceId : Represents the device id.
     * @param contactListSize : Size of the ContactsList.
     */
    @Override
    public void notifyContactsListChanged(String deviceId, int contactListSize) {
        TraceLog.entryLog();
        if (deviceId != null && mStatusCallData != null && isNotifiedIdSameAsCallDeviceId(deviceId)) {
            mCallStatus = getActiveCallInformation(mStatusCallData);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mCallStatus:" + mCallStatus);
            mLogUtility.info(PhoneHmiLogIds.PH_SBM_NOTIFY_CONTACT_LIST_CHANGED_MCALLSTATUS, mCallStatus);
            displayStatusDetails();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to find call device id is same as notified contact list id.
     * @param deviceId :Represents the device id.
     * @return boolean :True if notified list id same as call device id.
     */
    private boolean isNotifiedIdSameAsCallDeviceId(String deviceId) {
        TraceLog.entryLog();
        boolean isCallDeviceId = false;
        if (mCallDetailsPresenter != null && mDeviceDetailsPresenter != null) {
            if (mStatusCallData != null && mStatusCallData.getDeviceId() != null
                    && mStatusCallData.getDeviceId().equals(deviceId)) {
                isCallDeviceId = true;
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mCallDetailsPresenter is null:" + (mCallDetailsPresenter == null));
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isCallDeviceId in statusbar : " + isCallDeviceId);
        mLogUtility.info(PhoneHmiLogIds.PH_SBM_ISNOTIFIED_SAME_CALLDEVICEID, isCallDeviceId);
        TraceLog.exitLog();
        return isCallDeviceId;
    }

    /**
     * @brief This method is used for handling the contacts download complete event.
     * @param deviceId : Represents the device id.
     * @param contactListSize : Size of the ContactsList.
     */
    @Override
    public void notifyContactsListDownloadComplete(String deviceId, int contactListSize) {
        //Do nothing
    }

    /**
     * @brief This method will be invoked when active phone change is received
     *        from Phone service.
     * @param deviceId : Device address.
     */
    @Override
    public void onActivePhoneChanged(String deviceId) {
        //Do nothing
    }

    /**
     * @brief Listener method invoked when favorite contacts is changed.
     * @param deviceId : Device id of the connected phone.
     * @param favoriteContactDataList : List of updated favorites.
     */
    @Override
    public void onFavoriteContactsChanged(String deviceId, List<FavoriteContactData> favoriteContactDataList) {
        //Do nothing
    }

    /**
     * @brief Method used for notifying the keypad search result.
     * @param searchDisplayName : Represents the search result text.
     * @param searchResultNumber : Represents the search result number.
     * @param searchText : Represents the search text.
     * @param searchResultCount : Represents the search result count.
     */
    @Override
    public void notifyKeypadSearchResult(String searchDisplayName, String searchResultNumber,
                                         String searchText, int searchResultCount) {
        //Do nothing
    }

    /**
     * @brief Method used to change the screen based on type and screen Id
     * @param screenId : Screen Id of the Screen
     * @param bundle : bundle to store the information of contact.
     */
    @Override
    public void changeScreen(int screenId, Bundle bundle) {
        //Do nothing
    }

    /**
     *@brief Method used for returning to Phone book Screen.
     * @param position : index position in the list.
     * @param deviceId : device Id of the device in the contact info screen.
     */
    @Override
    public void exitContactInfoScreen(int position, String deviceId) {
        //Do nothing
    }

    /**
     * @brief Method used for loading search in progress screen.
     */
    @Override
    public void loadSearchInProgress() {
        //Do nothing
    }

    /**
     * @brief Method used for notifying the keyboard search result.
     * @param searchResultCount : Represents the search result count.
     * @param searchText : Represents the search text.
     */
    @Override
    public void notifyKeyboardSearchResult(int searchResultCount, String searchText) {
        //Do nothing
    }

    /**
     * @brief Method used to handle search result item click.
     * @param listPosition : Represents the list position.
     */
    @Override
    public void onSearchResultItemClicked(int listPosition) {
        //Do nothing
    }

    /**
     * @brief Method used for notifying download state change.
     * @param deviceId : Represents the device id.
     * @param downloadState : Represents the download state.
     */
    @Override
    public void notifyDownloadStateChanged(String deviceId, int downloadState) {
        //Do nothing
    }

    /**
     * @brief Function used to notifyStatus screen change.
     * @param screenId : Fragment screen Id
     */
    @Override
    public void onChangeScreen(int screenId) {
        //Do nothing
    }

    /**
     * @brief Method to notify device discovery finished.
     * @param deviceDataList : All found device data list
     */
    @Override
    public void onBluetoothDiscoveryFinished(List<DeviceData> deviceDataList) {
        //Do nothing
    }

    /**
     * @brief Method to notify device is found.
     * @param deviceDataList : found device data list
     */
    @Override
    public void onBluetoothDeviceFound(List<DeviceData> deviceDataList) {
        //Do nothing
    }

    /**
     * @brief Overridden method used for displaying new screen based on connection status.
     * @param deviceData : Instance of devicedata.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        //Do nothing
    }

    /**
     * @brief This method is used for handling the paired device list change event from service.
     * @param deviceDataList : Paired device list.
     */
    @Override
    public void onPairedDeviceListChanged(List<DeviceData> deviceDataList) {
        //Do nothing
    }

    /**
     * @brief Function used to notify the sorted device list changes.
     * @param sortedDeviceList : Hold the sorted device list.
     */
    @Override
    public void onSortedDeviceListChanged(List<String> sortedDeviceList) {
        //Do nothing
    }

    /**
     * @brief to handle the connected device details events.
     * @param deviceData : instance of DeviceData
     */
    @Override
    public void onAudioGatewayStateChanged(DeviceData deviceData) {
        //Do nothing
    }

    /**
     * @brief This method is used to handle the multi phone support status
     * @param status : Multi phone support status
     */
    @Override
    public void onMultiPhoneStatusChanged(boolean status) {
        //Do nothing
    }

    /**
     * @brief Method to notify No Device Found To DiscoveryFragment
     * @param isDeviceFound : true if devices found, else false
     */
    @Override
    public void onDiscoveryFinished(boolean isDeviceFound) {
        //Do nothing
    }

    /**
     * @brief This method is used to trigger when user profile changes.
     * @param updateStatus : User profile changes status value.
     */
    @Override
    public void onPersonalAccountStatusChanged(int updateStatus) {
        //Do nothing
    }

    /**
     * @brief Method used to change "Add Device" button state
     * @param enableStatus : If button state is true then enable "Add device" button otherwise disable.
     */
    @Override
    public void onAddDeviceButtonStateChanged(boolean enableStatus) {
        //Do nothing
    }

    /**
     * @brief This method is used to close device manager screen
     */
    @Override
    public void switchToMultiPagerFragment() {
        //Do nothing
    }

    /**
     * @brief Method used for notifying tbm call state change.
     * @param eCallStatus : Represents the E call status.
     */
    @Override
    public void notifyTbmCallStateChanged(int eCallStatus) {
        TraceLog.entryLog();
        //CACDF-152474: To grey out Device Manager in status bar when E-call active
        mLogUtility.info(PhoneHmiLogIds.SBM_TBM_STATUS_CHANGED_ECALL_STATUS, eCallStatus);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SBM_TBM_Status_Ecall_Status: " + eCallStatus);
        setShortcutIconAvailability(eCallStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying emergency number change.
     * @param emergencyNumbers : List of emergency/tow numbers.
     */
    @Override
    public void notifyEmergencyNumberChanged(List<String> emergencyNumbers) {
        if (emergencyNumbers != null && !emergencyNumbers.isEmpty()) {
            mEmergencyNumbers = new ArrayList<>(emergencyNumbers);
        }
    }

    /**
     * @brief Method to notify the device dnd status.
     * @param status : represents the dnd status.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyDndStatusChanged(boolean status, String deviceId) {
        //Do nothing
    }

    /**
     * @brief Method to notify missed call count on dnd mode.
     * @param count : represents the missed call count.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyMissedCallCounterChanged(int count, String deviceId) {
        //Do nothing
    }

    /**
     * @brief Method used to trigger when ever projection screen showing.
     * @param isShowing : true if projection screen is in foreground
     */
    @Override
    public void onProjectionScreenShowing(boolean isShowing) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "status bar onProjectionScreenShowing isShowing = [" + isShowing + "]");
        mIsProjectionOnTop = isShowing;
        mLogUtility.info(PhoneHmiLogIds.PH_SBM_IS_PROJECTION_SCREEN_SHOWING, mIsProjectionOnTop);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify package name while top activity changed.
     * @param packageName : package name.
     */
    @Override
    public void packageNameOnTopActivityChanged(String packageName) {
        //Do nothing
    }

    /**
     * @brief Method to handle configuration change
     */
    public void onRootViewUpdated() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PH_SBM_RVU_SIRI_STATUS_PROJ_STATUS,
                "Siri Status: " + mSiriStatus + "AnyProjActive: " + mIsAnyProjectionActive);
        if (mStatusCallData != null) {
            mLogUtility.info(PhoneHmiLogIds.PH_SBM_RVU_STATUS_CALL_DATA, mStatusCallData.toString());
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "onRootViewUpdate_Siri_Status" + mSiriStatus);
        if (mSiriStatus && mStatusCallData == null && !mIsAnyProjectionActive) {
            addSiriStatus();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle language change
     */
    public void updateStatusBarOnLanguageChanges() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PH_SBM_RVU_STATUS_ON_LANGUAGE_CHANGE);
        initiateRemoteViewForCall();
        getCallDataForStatus(mCallDetailsPresenter.getCurrentCalls());
        callStatusChanged(mCallDetailsPresenter.getCurrentCalls());
        displayStatusDetails();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check phone module is currently showing.
     * @return  boolean : true if other modules are showing
     */
    private boolean isUserInPhoneModule() {
        TraceLog.entryLog();
        boolean isUserInPhoneModule = false;
        if (mDeviceDetailsPresenter != null) {
            mTopActivity = mDeviceDetailsPresenter.getTopActivity();
        }
        if (PhoneHmiConstants.PHONE_PACKAGE.equals(mTopActivity)) {
            isUserInPhoneModule = true;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isUserInPhoneModule "
                + isUserInPhoneModule);
        mLogUtility.info(PhoneHmiLogIds.PH_SBM_IS_USER_IN_PHONE_MODULE, isUserInPhoneModule);
        TraceLog.exitLog();
        return isUserInPhoneModule;
    }
}