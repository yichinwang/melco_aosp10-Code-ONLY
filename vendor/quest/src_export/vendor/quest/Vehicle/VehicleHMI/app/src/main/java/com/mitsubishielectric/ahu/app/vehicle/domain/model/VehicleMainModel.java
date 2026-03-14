/**
 * @file VehicleMainModel.java
 * @brief VehicleMainModel class provides interface to connect with Vehicle service.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.IVehicleSettingsPropertyObserver;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Timer;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleSettingsProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.ScreenManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VehicleSettingsPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.VehicleMainPresenter;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.TripServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.TabId;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


/**
 * @brief VehicleMainModel class provides interface to connect with
    Vehicle service extending VehicleModel.
 */
public class VehicleMainModel implements IVehicleMainModel, IVehicleSettingsPropertyObserver {

    /**
     * Constant for Trip available
     */
    public static final int TRIP_NOT_AVAILABLE = 0;

    /**
     * Constant for Trip available
     */
    public static final int TRIP_AVAILABLE_INVAILD = -1;
    /**
     * Instance of VehicleTripServiceInterfaceManager
     */
    private VehicleTripServiceInterfaceManager mVehicleTripServiceInterfaceManager
            = VehicleTripServiceInterfaceManager.getInstance();

    /**
     * Instance of ExternalInputKeyServiceInterfaceManager
     */
    private ExternalInputKeyServiceInterfaceManager mExternalInputKeyServiceInterfaceManager
            = ExternalInputKeyServiceInterfaceManager.getInstance();

    /**
     * Instance of VehicleTripServiceInterfaceManager
     */
    private VsmServiceInterfaceManager mVsmServiceInterfaceManager
            = VsmServiceInterfaceManager.getInstance();

    /**
     * Instance of VehicleTripServiceInterfaceManager
     */
    private SystemSettingsInterfaceManager mSystemSettingsInterfaceManager
            = SystemSettingsInterfaceManager.getInstance();

    /**
     * Instance of ScreenManager
     */
    private ScreenManager mScreenManager = ScreenManager.getInstance();

    /**
     * Instance of VehicleMainPresenter
     */
    private VehicleMainPresenter mVehicleMainPresenter = null;

    /**
     * Instance of Vehicle Settings property pool.
     */
    private VehicleSettingsPropertyPool mVehicleSettingsPropertyPool;

    /**
     * Instance to store the context.
     */
    private WeakReference<Context> mContext;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Vehicle property denoting Vehicle page reload.
     */
    private VehicleSettingsProperty mTimeoutScreen;

    /**
     * Member variable to know the status of vsm service is connected
     */
    private boolean mIsVsmConnected = false;

    /**
     * Member variable to know the status of language changes
     */
    private boolean mIsLanguageChnage = false;

    /**
     * Member variable to know the value of tab no
     */
    private int mTabNo = 0;

    /**
     * Member variable to hold the fca app list
     */
    private ArrayList<FcaAppInfo> mFcaAppList;

    /**
     * Instance of Data.
     */
    private Data mData = Data.getInstance();

    /**
     * Member variable to hold the instance of timer
     */
    private Timer mSettingTimer = new Timer(VehicleHmiConstants.ONE_SEC) {
        @Override
        public void onTimerStopped() {
            mSettingTimer.stop();
            if (mSystemSettingsInterfaceManager.getSettingList(VsmServiceInterfaceConstants
                    .Kind.MAIN_SETTINGS).size() > VehicleHmiConstants.DEFAULT_INT_VALUE) {
                loadTabs();
            } else {
                mSettingTimer.start();
            }
        }
    };

    /**
     * Constructor of VehicleMainModel
     */
    public VehicleMainModel() {
        entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

        mVehicleTripServiceInterfaceManager.addMainModelNotifyListener(this);
        mVsmServiceInterfaceManager.addMainModelNotifyListener(this);
        mSystemSettingsInterfaceManager.addMainModelNotifyListener(this);
        mExternalInputKeyServiceInterfaceManager.addMainModelNotifyListener(this);

        mVehicleSettingsPropertyPool = VehicleSettingsPropertyPool.getInstance();

        //Get all observable properties for Vehicle front
        if (mVehicleSettingsPropertyPool != null) {
            mTimeoutScreen = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.VEHICLE_TIMEOUT_SCREEN);
        }

        exitLog();
    }

    /**
     * @return TabList: returns the Tabs items to be displayed
     * @brief Method to get list of tabs.
     */
    @Override
    public ArrayList<Integer> getAvailableTabList() {
        entryLog();
        ArrayList<Integer> tabList = new ArrayList<>();

        int tripAvailability = mVehicleTripServiceInterfaceManager.getIntStatus(TripServiceInterfaceConstants
                .Kind.TRIP_AVAILABILITY);
        boolean cameraAvailability = mVsmServiceInterfaceManager.getCameraTabAvailabilityStatus();
        boolean controlTabAvailability = mVsmServiceInterfaceManager.getControlTabAvailabilityStatus();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Camera Tab availability:" + cameraAvailability);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Control tab Tab availability:" + controlTabAvailability);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Trip tab Tab availability:" + tripAvailability);
        if (tripAvailability != TRIP_AVAILABLE_INVAILD) {
            if (tripAvailability != TRIP_NOT_AVAILABLE) {
                tabList.add(TabId.TRIP_TAB_ID);
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_TAB_NOT_AVAILABLE);
            }
            if (cameraAvailability || Util.cameraAvailableStatus()) {
                tabList.add(TabId.CAMERA_TAB_ID);
            }
            if (controlTabAvailability) {
                tabList.add(TabId.CONTROLS_TAB_ID);
            }
            tabList.add(TabId.SETTINGS_TAB_ID);
        } else {
            tabList = null;
        }

        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_BRAND_CONFIG_RECEIVED, tripAvailability);

        return tabList;
    }

    /**
     * @param context : Context type
     * @brief Request to bind to the vehicle service
     */

    @Override
    public void initializeService(Context context) {
        mContext = new WeakReference<>(context);
        Log.d(VehicleHmiConstants.TAG, "VMM initializeService");
        mVehicleTripServiceInterfaceManager.bindService(mContext.get());
    }

    /**
     * @param context : Context type
     * @brief Request to bind to the vehicle service
     */

    @Override
    public  void initializeServiceTuneKnob(Context context) {
        mContext = new WeakReference<>(context);
        mExternalInputKeyServiceInterfaceManager.bindService(mContext.get());

    }

    /**
     * @param isConnected : boolean type
     * @brief load tab on success of connection
     */
    @Override
    public void onServiceConnectedStatus(boolean isConnected) {
        TraceLog.entryLog();
        if (isConnected) {
            mSystemSettingsInterfaceManager.bindSystemSettingsService(mContext.get());
            mScreenManager.init(mContext.get());
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_MODEL_CONNECTION_FAILED);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Load vehicle Table on brand config received
     */
    public void loadVehicleTabs() {
        TraceLog.entryLog();
        new Handler(Looper.getMainLooper()).post(this::onVsmServiceConnected);
        TraceLog.exitLog();
    }


    /**
     * @param vehicleMainPresenter : Reference of VehicleMainPresenter.
     * @brief Method to add Vehicle main presenter
     */
    @Override
    public void addVehicleMainPresenter(VehicleMainPresenter vehicleMainPresenter) {
        mVehicleMainPresenter = vehicleMainPresenter;
    }

    /**
     * @brief Method to UnSubscribe External Key Press.
     */
    @Override
    public void unSubscribeExternalKeyPress() {
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_UNSUBSCRIBE_ON_PAUSE);
        mExternalInputKeyServiceInterfaceManager.unSubscribeExternalKeyPress();
        mExternalInputKeyServiceInterfaceManager.unSubScribeBackPress();
    }

    /**
     * @return Integer.
     * @brief Method to get the last mode.
     */
    @Override
    public int getLastModeStatus() {
        int lastModePosition;
        lastModePosition = mVsmServiceInterfaceManager
                .getStatus(VsmServiceInterfaceConstants.Kind.LAST_MODE);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LAST_MODE_POSITION, lastModePosition);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "LastMode :" + lastModePosition);
        return lastModePosition;
    }

    /**
     * @param position value of last mode position.
     * @brief Method to update the last mode.
     */
    @Override
    public void updateLastMode(int position) {
        entryLog();
        mVsmServiceInterfaceManager.setStatus(VsmServiceInterfaceConstants.Kind.LAST_MODE, position);
        exitLog();
    }


    /**
     * @param tabId selected tab Id.
     * @brief Method to update the Selected tab.
     */
    @Override
    public void updateSelectedPage(int tabId) {
        entryLog();
        mExternalInputKeyServiceInterfaceManager.setPageSelected(tabId);
        exitLog();
    }

    /**
     * @breif This method will be invoked when VsmService is binded successfully
     */
    @Override
    public void onVsmServiceConnected() {
        entryLog();
        Log.d("HMI_APP", "onVsmServiceConnected");
        if (mSystemSettingsInterfaceManager.getSettingList(VsmServiceInterfaceConstants
                .Kind.MAIN_SETTINGS).size() > VehicleHmiConstants.DEFAULT_INT_VALUE) {
            loadTabs();
        } else {
            mSettingTimer.start();
        }
        exitLog();
    }

    /**
     * @brief Method to load tabs
     */
    private void loadTabs() {
        entryLog();
        mVehicleMainPresenter.loadAvailableTabs();
        if (mVsmServiceInterfaceManager.getStatus(VsmServiceInterfaceConstants.Kind.ANTI_THEFT_STATUS)
                == VsmServiceInterfaceConstants.AntiTheftStatus.ON) {
            tripEnableStatus(false);
        } else {
            tripEnableStatus(true);
        }
        mIsVsmConnected = true;
        exitLog();
    }

    /**
     * @brief Method to load control tabs
     */
    public void loadControlTab() {
        entryLog();
        mVehicleMainPresenter.loadAvailableControlTabs();
        mIsVsmConnected = true;
        exitLog();
    }

    /**
     * @breif Method to be invoked when SystemSettingService is Connected.
     */
    @Override
    public void onSystemSettingServiceServiceConnected() {
        entryLog();
        mVsmServiceInterfaceManager.bindService(mContext.get());
        exitLog();
    }

    /**
     * @return ArrayList of FcaAppInfo : Fca app information
     * @brief Method to check third party available status
     */
    public ArrayList<FcaAppInfo> fcaAppAvailability() {
        entryLog();
        ArrayList<FcaAppInfo> fcaAppList = new ArrayList<>();
        if (mFcaAppList != null && !mFcaAppList.isEmpty() && !mIsLanguageChnage) {
            Log.d("HMI_APP", "fcaAppAvailability mFcaAppList has value : " + mFcaAppList.size());
            fcaAppList = mFcaAppList;
        } else {
            mIsLanguageChnage = false;
            mFcaAppList = new ArrayList<>();
            mFcaAppList.clear();
            if (mContext != null && mContext.get() != null) {
                PackageManager pm = mContext.get().getPackageManager();

                Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
                mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);

                List<ResolveInfo> appList = pm.queryIntentActivities(mainIntent, 0);
                Collections.sort(appList, new ResolveInfo.DisplayNameComparator(pm));
                Set<Integer> set = new HashSet<>();

                for (ResolveInfo temp : appList) {
                    Log.d("HMI_APP", "fcaAppAvailability package name : " + temp.activityInfo
                        .packageName);
                    if (temp.activityInfo.packageName.length() > VehicleHmiConstants.THIRD_PARTY_PACKAGE_NAME
                        .length() && temp.activityInfo.packageName.substring(VehicleHmiConstants
                            .DEFAULT_INT_VALUE, VehicleHmiConstants.THIRD_PARTY_PACKAGE_NAME.length())
                        .equals(VehicleHmiConstants.THIRD_PARTY_PACKAGE_NAME)) {

                        try {
                            ApplicationInfo applicationInfo = mContext.get().getPackageManager()
                                .getApplicationInfo(temp.activityInfo.packageName,
                                    PackageManager.GET_META_DATA);

                            if (applicationInfo != null) {
                                try {
                                    if (applicationInfo.metaData.getInt(VehicleHmiConstants.TAB_SEQ_NO)
                                        > VehicleHmiConstants.DEFAULT_INT_VALUE
                                        && applicationInfo.metaData.getInt(VehicleHmiConstants.TAB_APP_NAME)
                                        != 0 && !set.contains(applicationInfo.metaData
                                        .getInt(VehicleHmiConstants.TAB_SEQ_NO))) {
                                        Log.d("HMI_APP", "fcaAppAvailability TAB_SEQ_NO : " + applicationInfo.metaData
                                            .getInt(VehicleHmiConstants.TAB_SEQ_NO));
                                        Log.d("HMI_APP", "fcaAppAvailability TAB_SEQ_NAME : " + applicationInfo.metaData
                                            .getInt(VehicleHmiConstants.TAB_APP_NAME));
                                        set.add(applicationInfo.metaData.getInt(VehicleHmiConstants.TAB_SEQ_NO));
                                        FcaAppInfo fcaAppInfoList = new FcaAppInfo();
                                        fcaAppInfoList.setPackageName(temp.activityInfo.packageName);
                                        fcaAppInfoList.setActivityName(temp.activityInfo.name);
                                        fcaAppInfoList.setTabSeqNo(applicationInfo.metaData
                                            .getInt(VehicleHmiConstants.TAB_SEQ_NO));
                                        fcaAppInfoList.setTabName(Util.getStringResourceFromInt(mContext
                                            .get(), applicationInfo.metaData
                                            .getInt(VehicleHmiConstants.TAB_APP_NAME)));

                                        PackageManager manager = mContext.get().getPackageManager();
                                        Resources resources = manager.getResourcesForApplication(applicationInfo
                                            .packageName);
                                        if (null != resources && applicationInfo.metaData
                                            .getInt(VehicleHmiConstants.TAB_APP_NAME_VALUE) != 0) {
                                            String tabName = resources.getString(applicationInfo.metaData
                                                .getInt(VehicleHmiConstants.TAB_APP_NAME_VALUE));
                                            if (tabName != null) {
                                                fcaAppInfoList.setTabName(tabName);
                                                Log.d("HMI_APP", "fcaAppAvailability tabName : " + tabName);
                                            } else {
                                                Log.d("HMI_APP", "fcaAppAvailability tabName is null");
                                            }
                                        } else {
                                            Log.d("HMI_APP", "fcaAppAvailability resource object is null");
                                        }
                                        fcaAppList.add(fcaAppInfoList);


                                    } else {
                                        mLoggerInstance.debug(VehicleHmiLogId.VEHICLE_HMI_FCA_META_DATA_INCORRECT,
                                            temp.activityInfo.packageName);
                                    }
                                } catch (NullPointerException exception) {
                                    TraceLog.log(VehicleHmiConstants.TAG,
                                        VehicleHmiConstants.BLANK_STRING_VALUE + exception);
                                } catch (ClassCastException exception) {
                                    TraceLog.log(VehicleHmiConstants.TAG,
                                        VehicleHmiConstants.BLANK_STRING_VALUE + exception);
                                }
                            } else {
                                mLoggerInstance.debug(VehicleHmiLogId.VEHICLE_HMI_APP_INFO_NULL);
                            }
                        } catch (PackageManager.NameNotFoundException exception) {
                            mLoggerInstance.debug(VehicleHmiLogId.VEHICLE_HMI_PACKAGE_NOT_FOUND);
                            TraceLog.exceptionLog(VehicleHmiConstants.BLANK_STRING_VALUE, exception);
                        }
                    }
                }
                Collections.sort(fcaAppList);
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_CHK_THIRD_PARTY_AVAILABILITY_CONTEXT_NULL);
            }
        }


        if (fcaAppList.size() > 0) {
            mFcaAppList = fcaAppList;
        }
        exitLog();
        return fcaAppList;
    }

    /**
     * @brief This method is called when setting tab is selected.
     */
    @Override
    public void settingTabSelected() {
        entryLog();
        int workingCondition = mVsmServiceInterfaceManager.getStatus(VsmServiceInterfaceConstants
                .Kind.WORKING_CONDITION);
        if (workingCondition == VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID) {
            mVsmServiceInterfaceManager.setStatus(VsmServiceInterfaceConstants.Kind
                    .SHOW_CANCELABLE_IGN_OFF_POPUP, VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE);
        }
        exitLog();
    }

    /**
     * @return Integer.
     * @brief Interface to get Ign Status.
     */
    @Override
    public int getIgnStatus() {
        entryLog();
        int workingCondition = mVsmServiceInterfaceManager.getStatus(VsmServiceInterfaceConstants
                .Kind.WORKING_CONDITION);
        exitLog();
        return workingCondition;
    }

    /**
     * @return VehicleHmiStatus : boolean type
     * @brief Method to check VehicleHmi status.
     */
    @Override
    public boolean isVehicleHmiOpen() {
        return mVehicleMainPresenter.isVehicleHmiOpen();
    }

    /**
     * @brief Interface to hide popup related to Ign Off Status
     */
    @Override
    public void hideIgnOffPopup() {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_HIDE_IGN_OFF_POPUP);
        mVsmServiceInterfaceManager.setStatus(VsmServiceInterfaceConstants.Kind.SHOW_IGN_OFF_POPUP,
                VsmServiceInterfaceConstants.IgnOffPopUp.HIDE_IGN_ON_POPUP);
        mVsmServiceInterfaceManager.setStatus(VsmServiceInterfaceConstants.Kind.HIDE_ALL_OPENED_POPUP,
                VehicleHmiConstants.DEFAULT_INT_VALUE);
        mSystemSettingsInterfaceManager.setStatus(SysInterfaceConstant.Kind.RESET_POPUP_CANCEL,
                VehicleHmiConstants.DEFAULT_INT_VALUE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to request stop initializing vehicle service
     */
    public void stopInitializeService() {
        if (mContext != null && mContext.get() != null) {
            mExternalInputKeyServiceInterfaceManager.unBindService(mContext.get());
            mVsmServiceInterfaceManager.unbindService();
            mVehicleTripServiceInterfaceManager.unbindService(mContext.get());
            mSystemSettingsInterfaceManager.unbindService(mContext.get());
        }
    }

    /**
     * @brief Method used to startObserver observer.
     */
    public void startObserving() {
        mTimeoutScreen.registerObserver(this);
    }

    /**
     * @brief Method used to stopObserver observer.
     */
    public void stopObserving() {
        mTimeoutScreen.unRegisterObserver(this);
    }

    /**
     * @param propertyType : Vehicle Settings property type.
     * @param data         : Vehicle Settings property value.
     * @brief Method to notify Settings property change.
     */
    @Override
    public void notifySettingsPropertyChange(int propertyType, int data) {
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_NOTIFY_SETTINGS_PROPERTY_CHANGED_VEHICLE_MAIN_MODEL,
                new Integer[]{propertyType, data});
        if (data == VehicleHmiConstants.PreviousPageId.TRIP_MAIN_LIST) {
            mVehicleMainPresenter.switchTab(TabId.TRIP_TAB_ID);
        } else if (data == VehicleHmiConstants.PreviousPageId.CONTROL_MAIN_LIST) {
            mVehicleMainPresenter.switchTab(TabId.CONTROLS_TAB_ID);
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Unknown Tab");
        }
    }

    /**
     * @param status : boolean type
     * @brief Enable trip tab based on the Status
     */
    @Override
    public void tripEnableStatus(boolean status) {
        TraceLog.entryLog();
        if (mVehicleMainPresenter != null) {
            mVehicleMainPresenter.tripEnableStatus(status);
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VehicleMainPresenter is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @param status : boolean type
     * @brief Rear Camera Opened Status
     */
    @Override
    public void rearCameraOpened(boolean status) {
        TraceLog.entryLog();
        mVehicleMainPresenter.rearCameraOpened(status);
        TraceLog.exitLog();
    }

    /**
     * @return FcaAppInfo list : Fca app information
     * @brief Method to get Fca tab availability
     */
    @Override
    public ArrayList<FcaAppInfo> getFcaTabAvailability() {
        TraceLog.entryLog();
        ArrayList<FcaAppInfo> fcaAppList = new ArrayList<>();
        int workingCondition = getIgnStatus();
        Log.d("HMI_APP", "getFcaTabAvailability : " + workingCondition
                + " isEvTab : " + mData.getEvTabAvailable());
        if (workingCondition == VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID) {
            fcaAppList = fcaAppAvailability();
        } else if (mSystemSettingsInterfaceManager.getStatus(SysInterfaceConstant.Kind
                    .SECOND_APP_PACKAGES_LIST) > VehicleHmiConstants.DEFAULT_INT_VALUE) {
            Log.d("HMI_APP", "getFcaTabAvailability-1");
            fcaAppList = fcaAppAvailability();
        } else {
            Log.d("HMI_APP", "getFcaTabAvailability() else");
        }
        TraceLog.exitLog();
        return fcaAppList;
    }

    @Override
    public void setTabNo(int tabNo) {
        TraceLog.entryLog();
        mTabNo = tabNo;
        TraceLog.exitLog();
    }

    @Override
    public int getTabNo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mTabNo;
    }

    /**
     * @param languageChange : status of language changes.
     * @brief Method to set language change status
     */
    @Override
    public void setLanguageChange(boolean languageChange) {
        mIsLanguageChnage = languageChange;
    }

    /**
     * @brief : This method is used for close the ignition popup.
     */
    @Override
    public void closeIgnitionPopup() {
        mVehicleMainPresenter.closeIgnPopup();
    }

    /**
     * @brief : This method is used for close the ignition popup.
     */
    @Override
    public void showModuleSwitchPopup() {
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SHOW_MODULE_SWITCH_IGN_OFF_POPUP);
        mVsmServiceInterfaceManager.setStatus(VsmServiceInterfaceConstants.Kind.SHOW_IGN_OFF_POPUP,
                VehicleHmiConstants.DEFAULT_INT_VALUE);
    }

    /**
     * @brief Method to get vehicle model.
     * @return int : Returns vehicle model.
     */
    @Override
    public int getVehicleModel() {
        return mSystemSettingsInterfaceManager
                .getStatus(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
    }

    /**
     * @brief Method to show cancelable Ignition Off popup
     */
    @Override
    public void showCancelableIgnOffPopup() {
        TraceLog.entryLog();
        int workingCondition = mVsmServiceInterfaceManager.getStatus(VsmServiceInterfaceConstants
                .Kind.WORKING_CONDITION);
        if (workingCondition == VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID) {
            mVsmServiceInterfaceManager.setStatus(VsmServiceInterfaceConstants.Kind.SHOW_CANCELABLE_IGN_OFF_POPUP,
                    VsmServiceInterfaceConstants.IgnOffPopUp.SHOW_IGN_OFF_POPUP);
        }
        TraceLog.exitLog();
    }
}
