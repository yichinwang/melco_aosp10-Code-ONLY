/**
 * @file VehicleSettingsContainerFragment.java
 * @brief VehicleSettingsContainerFragment to show view of Vehicle Settings Container in 8.4"
 * screen.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Suhail KK
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings;

import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.vehicle.BaseActivity;
import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.VehicleMainActivity;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleSettingsProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VehicleSettingsPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings.VehicleSettingsDetailPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings.VehicleSettingsListPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio.AudioSettingsContainerFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio.IAudioSettingsView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.license.TrustedCredentialsFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.license.systemlicense.SystemWebViewLicenseFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.license.thirdpartylicense.ThirdPartyLicenseFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.bankscroller.BankScroller;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * @brief VehicleSettingsContainerFragment to show view of Vehicle Settings.
 */
public class VehicleSettingsContainerFragment extends Fragment implements
        IVehicleSettingsListView, IRootUpdater, IVehicleSettingsContainerView,
        BankScroller.IBankScrollerAddListener,
        VehicleSettingsDetailsFragment.IVehicleSettingsDetailsAddListener, ITirePressureSettingsView,
        BankScroller.ItemClickListener {


    /**
     * Reference to ExternalKeyInputs for SettingsListHolder.
     */
    private static IExternalKeyEvent sExternalKeyRefForSettingsListAdapter;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

    /**
     * Instance of VehicleSettingsListFragment.
     */
    private VehicleSettingsListPresenter mVehicleSettingsListPresenter =
            new VehicleSettingsListPresenter(this);

    /**
     * Reference to Setting Detail List Items.
     */
    private ArrayList<SettingsListItem> mSettingDetailListItems = new ArrayList<>();

    /**
     *Variable for picked positions
     */
    private List<Integer> mPickedPositions = new ArrayList<>();

    /**
     * Member variable to next feature enable status.
     */
    private boolean mNextFeatureEnableStatus;

    /**
     * Member Variable for to identify is system info or not
     */
    private boolean mIsSystemInformation = false;

    /**
     * Member variable to previous feature enable status.
     */
    private boolean mPreviousFeatureEnableSatus;

    /**
     * Instance of BankScroll
     */
    private BankScroller mBankScroller;

    /**
     * Instance of Frame Layout for BankScroll
     */
    private FrameLayout mBankScrollerLayout;

    /**
     * Instance of the handler
     */
    private VehicleSettingsContainerFragmentHandler mHandler = new VehicleSettingsContainerFragmentHandler();

    /**
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Instance of Frame Layout to load third layer
     */
    private FrameLayout mDetailsContainer;

    /**
     * Progress Bar for loading delay
     */
    private ProgressBar mProgressBar;

    /**
     * Instance variable of Handler used for to keep time delay.
     */
    private Handler mThemeModeTimeDelayHandler = new Handler();

    /**
     * Runnable Instance for handling time delay for theme mode status change.
     */
    private Runnable mThememodeTimeDelayRunnable = null;

    /**
     ** Member variable to store caller of setting item.
     */
    private boolean mIsCalledFromUserSetting = false;

    /**
     ** Member variable to store setting index .
     */
    private int mSettingIndex = VehicleHmiConstants.INVALID_INT_VALUE;

    /**
     ** Member variable to store Shortcut service Index .
     */
    private int mKindIndex = VehicleHmiConstants.DEFAULT_INT_VALUE;

    /**
     * Variable to store Current active selection
     */
    private int mCurrentlySelectedItemPosition = VehicleHmiConstants.INVALID_INT_VALUE;

    /**
     * Instance of Vehicle Settings property pool.
     */
    private VehicleSettingsPropertyPool mVehicleSettingsPropertyPool = VehicleSettingsPropertyPool.getInstance();

    /**
     * Copy of current active list.
     */
    private ArrayList<Integer> mViewChangeBackupIdList = null;

    /**
     * Instance of Data class
     */
    private Data mData = Data.getInstance();

    /**
     * Copy of current active list.
     */
    private int mPreviousScreenId;

    /**
     * Vehicle property denoting timeout Setting Screen.
     */
    private VehicleSettingsProperty mTimeoutScreen;

    /**
     ** Member variable to store selected index of bankscroll .
     */
    private int mBankScrollSelectedIndex = VehicleHmiConstants.INVALID_INT_VALUE;

    /**
     ** Member variable to store ignitionStatus.
     */
    private int mIgnStatus = VehicleHmiConstants.INVALID_INT_VALUE;

    /**
     * Variable to store status of bankscroller update completion.
     */
    private boolean mIsBankScrollerUpdated = false;

    /**
     * Variable to store status of update mainsetting.
     */
    private boolean mIsSettingUPositionChanged = false;

    /**
     * Instance of VehicleSettingsDetailPresenter.
     */
    private VehicleSettingsDetailPresenter mVehicleSettingsDetailPresenter =
            new VehicleSettingsDetailPresenter(this);


    /**
     * @brief Method invokes when view is created.
     *
     * @param inflater           LayoutInflater object that can be used to inflate any views
     *                           in the fragment.
     * @param container          Contains the view to be attached.
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle).
     * @return VehicleMainFragmentView.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LIFE_CYCLE_STATUS, " VSCF-onCreateView : " + mIgnStatus);
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "startObserver onCreateView");
        mVehicleSettingsListPresenter.startObserver();
        mData.setContainerFragObserver(true);
        mVehicleSettingsDetailPresenter.addVehicleSettingsDetailPresenter(this);
        mData.setmPickedPosition(VehicleHmiConstants.VALUE_INVALID);
        Data.getInstance().setmIndex(VehicleHmiConstants.INITIAL_RECYCLERVIEW_INDEX);
        mData.setmIsFromSettingsContainer(false);
        View vehicleSettingsListFragmentView = inflater.inflate(R.layout
                .fragment_vehicle_settings_first_level_container, container, false);
        mBankScrollerLayout = vehicleSettingsListFragmentView.findViewById(R.id
                .fragment_bank_scroll_container);
        mDetailsContainer = vehicleSettingsListFragmentView.findViewById(R.id
                .fragment_settings_details_container);
        mProgressBar = vehicleSettingsListFragmentView.findViewById(R.id.details_progress_bar);
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "vVehicleSettingsContainerFragment"
            + " oncreateview bankscroller setting invisible");
        mBankScrollerLayout.setVisibility(View.INVISIBLE);
        mAudioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
        mVehicleSettingsListPresenter.loadSettingsList();

        Bundle bundleArgs = getArguments();
        if (null != bundleArgs) {
            if (bundleArgs.containsKey(VehicleHmiConstants.EXTRA_CALLED_FROM)) {
                mIsCalledFromUserSetting = bundleArgs.getBoolean(
                        VehicleHmiConstants.EXTRA_CALLED_FROM);
                mKindIndex = bundleArgs.getInt(
                        VehicleHmiConstants.EXTRA_SELECT_CLOCK_SETTINGS);
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                        + "OnCreate mIsCalledFromUserSetting : " + mIsCalledFromUserSetting
                        + " mKindIndex: " + mKindIndex);
                if (mKindIndex == VehicleHmiConstants.SettingDetailExtra.CLOCK_AND_DATE_SETTING) {
                    mData.clearmPickedPositions();
                    mSettingIndex = getSettingIndexPosition(VsmServiceInterfaceConstants.Kind.CLOCK_AND_DATE);
                    if (mSettingIndex == 0) {
                        mSettingIndex = getSettingIndexPosition(VsmServiceInterfaceConstants.Kind.CLOCK_SETTINGS);
                        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSCF "
                                + "OnCreate 2nd try SIndex : " + mSettingIndex);
                    }
                    mData.setBankScrollerPosition(mSettingIndex);
                    mData.setmTabPosition(VsmServiceInterfaceConstants.TabId.INVALID_TAB_ID);

                    mViewChangeBackupIdList =
                            new ArrayList<Integer>(mVehicleSettingsPropertyPool.getViewChangeIdList());
                    mPreviousScreenId = VehicleSettingsPropertyPool.getInstance().getPreviousScreenId();
                } else if (mKindIndex == VehicleHmiConstants.SettingDetailExtra.MY_PROFILE_SETTING) {
                    mData.setmTabPosition(VsmServiceInterfaceConstants.TabId.INVALID_TAB_ID);
                    mData.clearmPickedPositions();
                    mSettingIndex = getSettingIndexPosition(VsmServiceInterfaceConstants.Kind.MY_PROFILE);
                } else if (mKindIndex == VehicleHmiConstants.SettingDetailExtra.NOTIFICATION_SETTING) {
                    mData.setmTabPosition(VsmServiceInterfaceConstants.TabId.INVALID_TAB_ID);
                    mData.clearmPickedPositions();
                    mSettingIndex = getSettingIndexPosition(VsmServiceInterfaceConstants.Kind.NOTIFICATION);
                    mData.setBankScrollerPosition(mSettingIndex);
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onCreateView: Unknown Kind Index");
                }
            } else {
                mIsCalledFromUserSetting = false;
            }
        }
        TraceLog.exitLog();
        return vehicleSettingsListFragmentView;
    }


    /**
     * @brief Invokes the onResume method
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "vehiclesettings containerfragment onresume");
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                + "onResume : " + mCurrentlySelectedItemPosition
                + " Module's Index : " + mData.getmSelectedSettingIndex()
                + " Observer Status : " + mData.getContainerFragObserver());
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LIFE_CYCLE_STATUS, " VSCF-onResume : " + mIgnStatus);
        if (mVehicleSettingsListPresenter != null) {
            if (!mData.getContainerFragObserver()) {
                mVehicleSettingsListPresenter.startObserver();
            }

            mHandler.postDelayed(() -> {
                String lstPackageName = mData.getLastActivityName();
                if (lstPackageName != null && lstPackageName
                        .equals(VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME)) {
                    updateBankScrollerAfterIgnOff();
                } else {
                    TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSCF onResume"
                            + "lstPackageName is null " + " mIgnStatus : " + mIgnStatus
                            + " mProgressBar.getVisibility()" + mProgressBar.getVisibility());
                    if (mIgnStatus == 0 && mProgressBar.getVisibility() != View.VISIBLE) {
                        updateBankScrollerAfterIgnOff();
                    }
                }
            }, 100);
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment onResume"
                    + "mProgressBar Visibility" + mProgressBar.getVisibility() + "BankScrollerLayout Visibility"
                    + mBankScrollerLayout.getVisibility());
            if (mProgressBar.getVisibility() == View.VISIBLE
                    && mBankScrollerLayout.getVisibility() == View.INVISIBLE) {
                mProgressBar.setVisibility(View.VISIBLE);
                if (mBankScroller != null && mBankScroller.isAdded()) {
                    TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSCF onResume"
                            + "mProgressBar VISIBLE" + mBankScroller.isAdded());
                    mBankScrollerLayout.setVisibility(View.VISIBLE);
                } else {
                    TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSCF "
                            + "mBankScroller is not added");
                }
                mVehicleSettingsListPresenter.loadSettingsList();
            }
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                    + "mVehicleSettingsListPresenter is null");
        }
        String lstPackageName = mData.getLastActivityName();
        if (lstPackageName != null && lstPackageName
                .equals(VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME)) {
            updateBankScrollerAfterIgnOff();
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSCF "
                    + "lstPackageName is null");
        }
        TraceLog.log(Log.INFO, "VehicleSettingsContainerFragment:", "Theme mode changed"
                + mData.getIsThemeModeChanged() + "Bank scroller position: " + mData.getBankScrollerPosition());
        if (mBankScroller != null && mData != null && mData.getIsThemeModeChanged()) {
            mBankScroller.setBankButtonSelected(mData.getBankScrollerPosition());
            new Handler().postDelayed(() -> {
                if (mBankScroller != null && mData != null) {
                    TraceLog.log(Log.INFO, "VehicleSettingsContainerFragment",
                            "condition Inside handle time delay");
                    mBankScroller.setBankButtonSelected(mData.getBankScrollerPosition());
                }
            }, 500);
        }
        // Time delay used for to persist theme mode changed value for 600ms.
        // Otherwise some unwanted calls may cause switches the bankscroller position.
        // from selected position to some wrong position.
        mThememodeTimeDelayRunnable = new Runnable() {
            @Override
            public void run() {
                if (mData != null) {
                    mData.setIsThemeModeChanged(false);
                }
            }
        };
        mThemeModeTimeDelayHandler.postDelayed(mThememodeTimeDelayRunnable, 600);
    }

    /**
     * @brief Update the bankscroller during ign and module switched from camera app
     */
    private void updateBankScrollerAfterIgnOff() {
        TraceLog.entryLog();
        if (mVehicleSettingsListPresenter != null) {
            int ignStatus = mVehicleSettingsListPresenter.getworkingConditions();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_UPDATE_BANK_SCROLLER_AFTER_IGN,
                    "IgnStatus : " + ignStatus
                    + " Last IgnStatus : " + mIgnStatus + "ProgressBar visibility"
                    + mProgressBar.getVisibility());
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                    + "updateBankScrollerAfterIgnOff IgnStatus : " + ignStatus
                    + " Last IgnStatus : " + mIgnStatus + "ProgressBar visibility"
                    + mProgressBar.getVisibility());
            if (mIgnStatus != ignStatus) {
                mData.setLastIgnStatus(ignStatus);
                mIgnStatus = ignStatus;
                mVehicleSettingsListPresenter.loadSettingsList();

            } else {
                if (mProgressBar.getVisibility() == View.VISIBLE) {
                    mVehicleSettingsListPresenter.loadSettingsList();
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Invokes the onPause method
     */
    @Override
    public void onPause() {
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                + "onPause : " + mCurrentlySelectedItemPosition + " mIgnStatus : " + mIgnStatus);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LIFE_CYCLE_STATUS, " VSCF-onPause : " + mIgnStatus);
        // To pick the latest first index while switching
        if (mVehicleSettingsListPresenter != null) {
            mVehicleSettingsListPresenter.stopObserver();
        }
        mData.setContainerFragObserver(false);
        super.onPause();
    }

    /**
     * @brief Invokes the onDestroyView method
     */
    @Override
    public void onDestroyView() {
        mIsCalledFromUserSetting = false;
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                + "onDestroyView : " + mCurrentlySelectedItemPosition + " mIgnStatus : " + mIgnStatus);
        if (mBankScroller != null) {
            mBankScroller.unRegisterBankScrollerAddListener();
            mBankScroller.unRegisterClickListener();
        }
        super.onDestroyView();
    }

    /**
     * @brief Invokes the onDestroy method
     */
    @Override
    public void onDestroy() {
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                + "onDestroy : " + mCurrentlySelectedItemPosition + " mIgnStatus : " + mIgnStatus);
        if (null != mThememodeTimeDelayRunnable) {
            mThemeModeTimeDelayHandler.removeCallbacks(mThememodeTimeDelayRunnable);
        }
        sExternalKeyRefForSettingsListAdapter = null;
        mBankScrollerLayout = null;
        mVehicleSettingsPropertyPool = null;
        mVehicleSettingsListPresenter = null;
        mPickedPositions = null;
        mAudioManager = null;
        mThemeModeTimeDelayHandler = null;
        super.onDestroy();
    }


    /**
     * @brief Method to update Settings list items.
     * @param settingsItem : List of Settings items.
     */
    @Override
    public void updateSettingsList(ArrayList<SettingsListItem> settingsItem) {
        TraceLog.entryLog();
        mSettingDetailListItems = (ArrayList<SettingsListItem>) settingsItem.clone();
        if (isAdded()) {
            if (mSettingDetailListItems != null && mSettingDetailListItems.size() <= VehicleHmiConstants.ZERO_VALUE) {
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSCF updateSettingsList "
                        + "mSettingDetailListItems: " + VehicleHmiConstants.INVALID_INT_VALUE);
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VSCF updateSettingsList "
                        + "mSettingDetailListItems has value");
            }
            if (null == mBankScroller) {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_BANK_SCROLLER_NULL,
                        "VehicleSettingsContainerFragment "
                                + "updateSettingsList():: bankscroller is null");
                loadBankScroll();
            } else {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_BANK_SCROLLER_NOT_NULL);
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                        + "updateSettingsList():: bankscroller not null");
                holdTillTransaction();
                if (mData.getLanguageUpdated()) {
                    updateBankScroller();
                }
            }
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                    + "updateSettingsList fragment is not Added");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update changed Settings main list.
     * @param settingsListItems : List of settings main list.
     */
    @Override
    public void updateChangedSettingsList(ArrayList<SettingsListItem> settingsListItems) {
        TraceLog.entryLog();
        if (settingsListItems != null) {
            boolean mIsLastIgnitionOff = false;
            mSettingDetailListItems = (ArrayList<SettingsListItem>) settingsListItems.clone();
            if (null == mBankScroller) {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_UPDATE_CHANGED_SETTING_LIST,
                        "mBankScroller is NULL");
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                        + "updateChangedSettingsList mBankScroller is NULL");

                loadBankScroll();
            } else {
                if (null != mVehicleSettingsListPresenter) {
                    mIsBankScrollerUpdated = false;
                    int ignStatus = mVehicleSettingsListPresenter.getworkingConditions();
                    mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_UPDATE_CHANGED_SETTING_LIST,
                            "updateChangedSettingsList ignStatus : " + ignStatus
                            + " Last ignStatus : " + ignStatus
                            + " isLanguage : " + mData.getLanguageUpdated());
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                            + "updateChangedSettingsList ignStatus : " + ignStatus
                            + " Last ignStatus : " + ignStatus
                            + " isLanguage : " + mData.getLanguageUpdated());
                    if (ignStatus == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                        mIsLastIgnitionOff = true;
                    }
                    mData.setLastIgnStatus(ignStatus);
                    if (ignStatus != mIgnStatus) {
                        mIsSystemInformation = false;
                        refreshSettingListAfterIgnOffOn(ignStatus, mIsLastIgnitionOff);
                        mIgnStatus = ignStatus;
                    } else {
                        Log.d("VSCF", "There no change in IGN cycle & no need to update..");
                    }
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                            + "mVehicleSettingsListPresenter is null");
                }
            }
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                    + "updateChangedSettingsList settingsListItems is NULL");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Temporary solution to open Engineering Mode from Vehicle Settings
     */
    @Override
    public void startEngineeringMode() {
        try {
            Intent launchIntent = getActivity().getPackageManager().getLaunchIntentForPackage(
                    VehicleHmiConstants.ENGINEERING_MODE_APP_PACKAGE_NAME);
            if (launchIntent != null) {
                startActivity(launchIntent);
            }
        } catch (ActivityNotFoundException e) {
            TraceLog.exceptionLog("VehicleSettingsContainerFragment startEngineeringMode ", e);
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_ENGG_MODE_ACTIVITY_NOT_FOUND,
                    String.valueOf(e));
        }

    }

    /**
     * @brief Method for handle Tune knob enter pressed.
     */
    @Override
    public void onTuneKnobEnterPressed() {
        if (mData.getmPickedPosition() != VehicleHmiConstants.VALUE_INVALID) {
            sExternalKeyRefForSettingsListAdapter.handleTuneKnobEnterPressed();
        }
    }

    /**
     * @brief Temporary solution to open Dealer Mode from Vehicle Settings.
     */
    @Override
    public void startDealerMode() {
        try {
            Intent launchIntent = getActivity().getPackageManager().getLaunchIntentForPackage(
                    VehicleHmiConstants.DEALER_MODE_APP_PACKAGE_NAME);
            if (launchIntent != null) {
                startActivity(launchIntent);
            }
        } catch (ActivityNotFoundException e) {
            TraceLog.exceptionLog("VehicleSettingsContainerFragment startDealerMode ", e);
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_DEALER_MODE_ACTIVITY_NOT_FOUND,
                    String.valueOf(e));
        }
    }

    /**
     * @brief Temporary solution to open Anti Theft from Vehicle Settings.
     */
    @Override
    public void startAntiTheft() {
        try {
            Intent launchIntent = getActivity().getPackageManager().getLaunchIntentForPackage(
                    VehicleHmiConstants.ANTI_THEFT_APP_PACKAGE_NAME);
            if (launchIntent != null) {
                startActivity(launchIntent);
            }
        } catch (ActivityNotFoundException e) {
            TraceLog.exceptionLog("VehicleSettingsContainerFragment startAntiTheft ", e);
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_ANTI_THEFT_ACTIVITY_NOT_FOUND,
                    String.valueOf(e));
        }
    }

    /**
     * @brief Temporary solution to open Compass from Vehicle Settings.
     */
    @Override
    public void startCompass() {
        try {
            Intent launchIntent = getActivity().getPackageManager().getLaunchIntentForPackage(
                    VehicleHmiConstants.COMPASS_APP_PACKAGE_NAME);
            if (launchIntent != null) {
                startActivity(launchIntent);
            }
        } catch (ActivityNotFoundException e) {
            TraceLog.exceptionLog("VehicleSettingsContainerFragment startCompass ", e);
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_COMPASS_ACTIVITY_NOT_FOUND,
                    String.valueOf(e));
        }
    }

    @Override
    public void showKeySenseKeyPadValidationFragment() {

    }

    @Override
    public void closeKeypad() {

    }

    @Override
    public void notifyCloseKeypad() {

    }

    /**
     * @brief Method for ExternalInputKey reference to handle Main SettingsListAdapter.
     * @param holder : Reference to VehicleSettingsListViewHolder.
     */
    public static void assignArrowWithValueViewHolderReference(
            VehicleSettingsListAdapter.VehicleSettingsListViewHolder holder) {
        TraceLog.entryLog();
        sExternalKeyRefForSettingsListAdapter = holder;
        TraceLog.exitLog();
    }

    /**
     *@brief Method to show toast in Main List in Settings Tab
     *@param status : boolean.
     */
    @Override
    public void updateImplementationStatus(Boolean status) {
        if (!status) {
            Toast.makeText(getContext(), "Functionality Not Implemented", Toast.LENGTH_LONG).show();
        }
    }

    /**
     * @brief Method to set Root Updater to BaseActivity.
     * @param context : Context instance
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment onAttach");
        if (context instanceof BaseActivity) {
            ((BaseActivity) context).setRootUpdater(this);
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "Not an Instance");
        }
    }

    /**
     * @brief Method to update root view.
     */
    @Override
    public void onRootViewUpdate() {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_THEMECHANGED, "RootView Updated");
        TraceLog.exitLog();
    }

    /**
     * @brief : Get Settings list
     * @return : ArrayList
     */
    private ArrayList<String> getSettingsList() {
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment getSettingsList called");
        ArrayList<String> settingsList = new ArrayList<>();
        Util util = new Util();
        for (SettingsListItem item : mSettingDetailListItems) {
            if (getContext() != null) {
                String settingPropertyName = util.propertyToString(getContext(), item
                        .getSettingId());
                if (VsmServiceInterfaceConstants.Kind
                        .LANGUAGE == item.getSettingId()) {
                    String deviceLocale = Locale.getDefault().toString();

                    boolean mLanuageset = SystemSettingsInterfaceManager.getInstance().isLanguageSetOne();
                    int selectedLanguage = Util.getLanguageId(deviceLocale, mLanuageset);
                    mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LANGUAGE_ID, "language ID : " + deviceLocale);

                    settingPropertyName = settingPropertyName + UiResourceConstant.EMPTY_SPACE
                            + UiResourceConstant.OPEN_BRACE
                            + util.getLanguageNameFromLanguageMap(getContext(), selectedLanguage)
                            + UiResourceConstant.CLOSING_BRACE;

                }
                settingsList.add(settingPropertyName);
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "getContext() is null");
            }
        }
        return settingsList;
    }

    /**
     * @brief Load bank scroll
     */
    private void loadBankScroll() {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LOAD_BANK_SCROLL_CALLED);
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment loadBankScroll called");
        if (null != mSettingDetailListItems && mSettingDetailListItems.size()
                > VehicleHmiConstants.DEFAULT_INT_VALUE) {
            if (null != getFragmentManager()) {
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                    "VehicleSettingsContainerFragment loading bankscroll");
                mBankScroller = BankScroller.getInstance(getSettingsList(),
                        UiResourceConstant.BANK_SCROLL_ITEM_SELECTOR,
                        UiResourceConstant.BANK_SCROLL_UP_BUTTON_SELECTOR,
                        UiResourceConstant.BANK_SCROLL_DOWN_BUTTON_SELECTOR, getDisabledButtonIds());
                mBankScroller.setIsStringId(false);
                mBankScroller.setBankScrollerAddListener(this);
                mBankScroller.setClickListener(this);
                FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
                fragmentTransaction.replace(R.id.fragment_bank_scroll_container, mBankScroller);
                fragmentTransaction.commitAllowingStateLoss();
            } else {
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                    "VehicleSettingsContainerFragment getFragmentManager null");
            }
            mIsBankScrollerUpdated = true;
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                    + "loadBankScroll list size is 0 ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to visibility of the layout
     */
    private void holdTillTransaction() {
        int firstEnabledItemPosition = getFirstEnabledItemPosition();
        mIgnStatus = mVehicleSettingsListPresenter.getworkingConditions();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_HOLD_TILL_TRANSACTION,
                "VehicleSettingsContainerFragment "
                        + "holdTillTransaction : " + mCurrentlySelectedItemPosition + " IGN " + mIgnStatus
                        + " isLanguageSelected : " + mData.getLanguageUpdated());
        mHandler.postDelayed(() -> {
            if (mBankScroller != null && mBankScroller.isAdded()) {
                if (mIsCalledFromUserSetting) {
                    mBankScroller.setBankButtonSelected(mSettingIndex);
                    triggerIgnPopup();
                    mData.setBankScrollerPosition(VehicleHmiConstants.ZERO_VALUE);
                } else {
                    if (mData.getmSelectedSettingIndex() != VehicleHmiConstants.VALUE_INVALID) {
                        if (Data.getInstance().getLastActivityName()
                                .equals(VehicleHmiConstants.WIFI_CLIENT_SETTINGS_PACKAGE_NAME)) {
                            mBankScroller.setBankButtonSelected(mData.getmSelectedSettingIndex());
                        } else {
                            mBankScroller.setBankButtonSelected(VehicleHmiConstants.ZERO_VALUE);
                        }
                        mData.setmSelectedSettingIndex(VehicleHmiConstants.VALUE_INVALID);
                        triggerIgnPopup();
                    } else {
                        if (isAllowsetInitialFocus(firstEnabledItemPosition)) {
                            if (null != mData && mData.getIsThemeModeChanged()) {
                                mBankScroller.setBankButtonSelected(mData.getBankScrollerPosition());
                            } else if (null != mData && mData.getmIsVehicleResumed()) {
                                mBankScroller.setBankButtonSelected(mData.getBankScrollerPosition());
                                mData.setBankScrollerPosition(VehicleHmiConstants.ZERO_VALUE);

                            } else {
                                mBankScroller.setBankButtonSelected(VehicleHmiConstants.ZERO_VALUE);
                            }
                            triggerIgnPopup();
                        }
                    }
                }
                mPickedPositions = mData.getmVehicleSettingsDetailListsPickedPositions();

                if (mPickedPositions != null
                        && mPickedPositions.isEmpty()) {
                    TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                            + "holdTillTransaction set true");
                }
                if (mPickedPositions != null
                        && !mPickedPositions.isEmpty()) {
                    TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                            + "sPickedPositions has value");
                }
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                        + "holdTillTransaction mBankScrollerLayout : true");
                enableDisableBasedOnAvailability();
            } else {
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                        + "holdTillTransaction mBankScroller is not added");
            }
        }, 100);
    }

    /**
     * @brief Method to visibility of the layout and selected position
     */
    private void refreshSettingListAfterIgnOffOn(int ignStatus, boolean isLastIgnitionOff) {

        TraceLog.entryLog();
        int firstEnabledItemPosition = getFirstEnabledItemPosition();
        int viewListSize = mVehicleSettingsPropertyPool.getViewChangeIdList().size();

        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_REFRESH_SETTING_LIST_AFTER_IGN_OFF_ON,
                "refreshSettingListAfterIgbnoffOn ignStatus : " + ignStatus
                + " Last ignStatus : " + mIgnStatus
                + " firstEnabledItemPosition : " + firstEnabledItemPosition
                + " mCurrentlySelectedItemPosition : " + mCurrentlySelectedItemPosition
                + " Size : " + mVehicleSettingsPropertyPool.getViewChangeIdList().size());
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                + "refreshSettingListAfterIgbnoffOn ignStatus : " + ignStatus
                + " Last ignStatus : " + mIgnStatus
                + " firstEnabledItemPosition : " + firstEnabledItemPosition
                + " mCurrentlySelectedItemPosition : " + mCurrentlySelectedItemPosition
                + " Size : " + mVehicleSettingsPropertyPool.getViewChangeIdList().size());
        mHandler.postDelayed(() -> {
            if (null != mBankScroller && mBankScroller.isAdded()) {
                if (mIsCalledFromUserSetting) {
                    mBankScroller.setBankButtonSelected(mSettingIndex);
                    triggerIgnPopup();
                } else {
                    TraceLog.log(Log.WARN, "VehicleSettingsContainerFragment:",
                            "last selected index" + mData.getmSelectedSettingIndex());
                    mCurrentlySelectedItemPosition = VehicleHmiConstants.INVALID_INT_VALUE;
                    triggerIgnPopup();
                    mBankScroller.setBankButtonSelected(mCurrentlySelectedItemPosition);
                }
                if (mVehicleSettingsPropertyPool.getViewChangeIdList().size() <= VehicleHmiConstants
                        .DEFAULT_INT_VALUE_ONE) {
                    TraceLog.log(Log.WARN, "VehicleSettingsContainerFragment "
                            + "refreshSettingListAfterIgnOffOn:",
                            "mBankScrollerLayout setting visible");
                    mBankScrollerLayout.setVisibility(View.VISIBLE);
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VSCF 3rd level setting");
                }
                Fragment currentFragment = getFragmentManager().findFragmentById(R.id
                        .fragment_settings_details_container);
                if (null != currentFragment) {
                    if (currentFragment instanceof AudioSettingsContainerFragment) {
                        TraceLog.log(Log.WARN, "VehicleSettingsContainerFragment "
                                + "refreshSettingListAfterIgnOffOn:",
                                "mBankScrollerLayout setting gone");
                        mBankScrollerLayout.setVisibility(View.GONE);
                    } else if (viewListSize <= VehicleHmiConstants.FIRST_INDEX) {
                        mBankScrollerLayout.setVisibility(View.VISIBLE);
                    } else {
                        if (mIsSystemInformation) {
                            TraceLog.log(Log.WARN, "VehicleSettingsContainerFragment "
                                    + "refreshSettingListAfterIgnOffOn:",
                                "mBankScrollerLayout setting gone "
                                    + "mIsSystemInformation=true");
                            mBankScrollerLayout.setVisibility(View.GONE);
                        } else {
                            TraceLog.log(Log.WARN, "VehicleSettingsContainerFragment "
                                    + "refreshSettingListAfterIgnOffOn:",
                                "mBankScrollerLayout setting gone "
                                    + "mIsSystemInformation=false");
                            mBankScrollerLayout.setVisibility(View.GONE);
                        }
                    }
                } else {
                    TraceLog.log(Log.WARN, "VehicleSettingsContainerFragment:",
                            "currentfrag is null");
                }
                if (mVehicleSettingsPropertyPool.getViewChangeIdList().size()
                        <= VehicleHmiConstants.FIRST_INDEX) {
                    enableDisableBasedOnAvailability();
                    mIsBankScrollerUpdated = true;
                }
            } else {
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                        + "refreshSettingListAfterIgbnoffOn mBankScroller is not added");
            }
        }, 30);
    }

    /**
     * @brief : This method is used to trigger Ign popup.
     */
    private void triggerIgnPopup() {
        if (mData.isSelectedSettingsTab() && null != mVehicleSettingsListPresenter) {
            int ignStatus = mVehicleSettingsListPresenter.getworkingConditions();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_CONTAINER_FRAGMENT_TRIGGER_IGN_POPUP,
                     "ignStatus :" + ignStatus + " mData.ismIsOpenFromVehicle() :" + mData.ismIsOpenFromVehicle()
                             + " mData.getmIsVehicleResumed() : " + mData.getmIsVehicleResumed());
            if (ignStatus ==  VehicleHmiConstants.DEFAULT_INT_VALUE && mData.ismIsOpenFromVehicle()
                    && mData.getmIsVehicleResumed()) {
                mVehicleSettingsListPresenter.loadSettingsDetails(VsmServiceInterfaceConstants
                        .Kind.SHOW_IGN_OFF_POPUP, VehicleHmiConstants.ZERO_INDEX);
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                        + "triggerIgnPopup popup not allowed ignStatus" + ignStatus
                        + "ismIsOpenFromVehicle" + mData.ismIsOpenFromVehicle() + "getmIsVehicleResumed"
                        + mData.getmIsVehicleResumed());
            }
        }
    }

    /**
     * @brief Method to determine whether setting bank scroll is required
     * @param mfirstEnabledItemPosition first enabled position
     */
    private boolean isAllowsetInitialFocus(int mfirstEnabledItemPosition) {
        boolean mReturnValue;
        if (mCurrentlySelectedItemPosition == VehicleHmiConstants.INVALID_INT_VALUE) {
            mReturnValue = true;
        } else if (mCurrentlySelectedItemPosition != mfirstEnabledItemPosition) {
            if (mSettingDetailListItems.get(mCurrentlySelectedItemPosition).getIsEnable()) {
                mReturnValue = false;
            } else {
                mReturnValue = true;
            }
        } else {
            mReturnValue = true;
        }
        return mReturnValue;
    }

    /**
     * @brief Method to show details fragment
     */
    /**
     * @brief Method to visibility of the layout
     */
    private void handleLoadingDelay() {
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment:"
            + " handleLoadingDelay() setting mDetailsContainer gone");
        mDetailsContainer.setVisibility(View.GONE);
        mHandler.postDelayed(() -> mDetailsContainer.setVisibility(View.VISIBLE), 500);
    }

    /**
     * @brief : Enable/Disable based on availability
     */
    private void enableDisableBasedOnAvailability() {
        TraceLog.entryLog();
        if (mBankScroller.isAdded()) {
            ArrayList<Integer> lstDisabledIds = new ArrayList<>();
            ArrayList<Integer> lstEnabledIds = new ArrayList<>();

            for (SettingsListItem item : mSettingDetailListItems) {
                if (item.getRestrictionStatus() == VsmServiceInterfaceConstants.JudgmentState.RESTRICTED
                        || (!item.getIsEnable())) {
                    lstDisabledIds.add(mSettingDetailListItems.indexOf(item));
                } else {
                    lstEnabledIds.add(mSettingDetailListItems.indexOf(item));
                }
            }
            if (lstDisabledIds.size() > VehicleHmiConstants.DEFAULT_INT_VALUE) {
                int disableMaxValue = Collections.max(lstDisabledIds);
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "disableMaxValue: "
                        + disableMaxValue);
                if (disableMaxValue == lstDisabledIds.size()) {
                    int disableMaxValIndex = lstDisabledIds.indexOf(disableMaxValue);
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "disableMaxValIndex: "
                            + disableMaxValIndex);
                    lstDisabledIds.remove(disableMaxValIndex);
                }
                mBankScroller.setButtonDisable(lstDisabledIds);
            }
            if (lstEnabledIds.size() > VehicleHmiConstants.DEFAULT_INT_VALUE) {
                int enableMaxValue = Collections.max(lstEnabledIds);
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "enableMaxValue: "
                        + enableMaxValue);
                if (enableMaxValue == lstEnabledIds.size()) {
                    int enableMaxValIndex = lstEnabledIds.indexOf(enableMaxValue);
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "enableMaxValIndex: "
                            + enableMaxValIndex);
                    lstEnabledIds.remove(enableMaxValIndex);
                }
                mBankScroller.setButtonEnable(lstEnabledIds);
            }
            mPickedPositions = mData.getmVehicleSettingsDetailListsPickedPositions();
            if (mPickedPositions != null
                    && mPickedPositions.isEmpty()) {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                        + "enableDisableBasedOnAvailability set true");
            }
            if (mData.getLanguageUpdated()) {
                updateBankScroller();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : This method is used to update the item when bankscroller item select.
     */
    private void onBankScrollerSelectItemUpdate(int position) {
        mData.setmIsFromSettingsContainer(true);
        mData.setmIsMovedOtherApps(false);
        clearPickedPositions();
        mCurrentlySelectedItemPosition = position;
        mBankScrollSelectedIndex = position;
        if (!mData.getIsThemeModeChanged()) {
            mData.setUserSelectedBankScrollerPosition(position);
        }
        mData.setmSelectedSettingIndex(VehicleHmiConstants.VALUE_INVALID);
        mProgressBar.setVisibility(View.VISIBLE);
        if (!mData.getmIsBackPressed()) {
            mVehicleSettingsPropertyPool.clearViewChangeIdList();
            mVehicleSettingsListPresenter.onBankScrollItemChanged();
        }
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_BANK_SCROLLER_SELECT_ITEM_UPDATE,
                " position : " + position
                + " mData.getIsThemeModeChanged() : " + mData.getIsThemeModeChanged()
                + " mData.getmIsBackPressed() : " + mData.getmIsBackPressed());
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "onBankScrollerSelectItemUpdate: "
                + " position : " + position
                + " mData.getIsThemeModeChanged() : " + mData.getIsThemeModeChanged()
                + " mData.getmIsBackPressed() : " + mData.getmIsBackPressed());
        if (position != VehicleHmiConstants.INVALID_INT_VALUE) {
            mVehicleSettingsListPresenter.loadSettingsDetails(
                    mSettingDetailListItems.get(position)
                            .getSettingId(), mSettingDetailListItems
                            .get(position).getSettingId());
            new Handler().postDelayed(() -> {
                mIsCalledFromUserSetting = false;
            }, 100);
        }
    }

    private void clearPickedPositions() {
        TraceLog.entryLog();
        mPickedPositions = mData.getmVehicleSettingsDetailListsPickedPositions();
        if (!mData.ismVehicleSettingDetailsBackPressed()
                && mPickedPositions != null
                && !mPickedPositions.isEmpty()) {
            mPickedPositions.clear();
        }
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                "VehicleSettingsContainerFragment clearPickedPositions : "
                        + mData.ismVehicleSettingDetailsBackPressed());
        TraceLog.exitLog();
    }

    /**
     * @brief : Load Settings details
     */
    @Override
    public void loadSettingsDetails(int extra, boolean setPosition) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                + "loadSettingsDetails setPosition : " + setPosition + " mData.getmIsBackPressed() :"
                + mData.getmIsBackPressed());
        if (mData.getmIsBackPressed()) {
            mData.setmIsBackPressed(false);
            mProgressBar.setVisibility(View.GONE);
        } else {
            Bundle bundle = new Bundle();
            bundle.putBoolean(VehicleHmiConstants.BUNDLE_VEHICLE_SETTINGS_SOURCE_SCREEN, true);
            if (getFragmentManager() != null) {
                VehicleSettingsDetailsFragment fragment = new VehicleSettingsDetailsFragment();
                fragment.setBankScrollerAddListener(this);
                fragment.addDetailsFragmentCallBack(this);
                fragment.setArguments(bundle);
                FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
                fragmentTransaction.addToBackStack("VehicleSettingsDetailsFragment");
                fragmentTransaction.replace(R.id.fragment_settings_details_container, fragment)
                        .commitAllowingStateLoss();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update the Third Party License view.
     */
    @Override
    public void updateThirdPartyLicenseView() {
        TraceLog.entryLog();
        Fragment fragment = new ThirdPartyLicenseFragment();
        if (getFragmentManager() != null) {
            FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.replace(R.id.fragment_settings_details_container, fragment)
                    .commitAllowingStateLoss();
        }
        updateListDetailsForThirdLayer();
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update the Third Party License view.
     */
    @Override
    public void updateSystemWebViewLicenseView() {
        TraceLog.entryLog();

        Fragment systemWebViewFragment = new SystemWebViewLicenseFragment();
        if (getFragmentManager() != null) {
            FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.replace(R.id.fragment_settings_details_container, systemWebViewFragment)
                    .commitAllowingStateLoss();
        }
        updateListDetailsForThirdLayer();
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update the Third Party License view.
     */
    @Override
    public void updateTrustedCredentialsView() {
        TraceLog.entryLog();
        Fragment fragment = new TrustedCredentialsFragment();
        if (getFragmentManager() != null) {
            FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.replace(R.id.fragment_settings_details_container, fragment)
                    .commitAllowingStateLoss();
        }
        updateListDetailsForThirdLayer();
        TraceLog.exitLog();
    }

    @Override
    public void updateAudioSettingsView(int viewId) {
        TraceLog.entryLog();
        Fragment currentFragment = getFragmentManager().findFragmentById(R.id
                .fragment_settings_details_container);
        TraceLog.log(Log.WARN, "AUDIO_SETTINGS_VIEW", "viewId " + viewId);
        if (currentFragment instanceof AudioSettingsContainerFragment) {
            IAudioSettingsView audioSettingsView = (IAudioSettingsView) currentFragment;
            mBankScrollerLayout.setVisibility(View.GONE);
            audioSettingsView.updateAudioSettingsView(viewId);
        } else {
            Bundle bundle = new Bundle();
            if (viewId == VehicleHmiConstants.VALUE_INVALID) {
                bundle.putBoolean(VehicleHmiConstants.EXTRA_AUDIO_SETTINGS_FROM_PROFILE,
                        VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                viewId = VsmServiceInterfaceConstants.Kind.BALANCE_FADE;
            }
            bundle.putInt(VehicleHmiConstants.EXTRA_AUDIO_SETTINGS_CONTAINER, viewId);
            Fragment fragment = new AudioSettingsContainerFragment();
            FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
            fragment.setArguments(bundle);
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.replace(R.id.fragment_settings_details_container, fragment)
                    .commitAllowingStateLoss();
            updateListDetailsForThirdLayer();
            handleLoadingDelay();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Update Set up all tires
     */
    @Override
    public void updateSetUpAllTiresView() {
        TraceLog.entryLog();
        int tpmProgramStatus = mVehicleSettingsDetailPresenter.getAudioSettings(
                VsmServiceInterfaceConstants.Kind.TRAILER_TYRE_PRESSURE_CONFIGURED);
        TraceLog.log(Log.WARN, "VehicleSettingContainer Frag:", "TpmProgramStatus:" + tpmProgramStatus);
        if (tpmProgramStatus == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
            VsmServiceInterfaceManager
                    .getInstance().setStatus(VsmServiceInterfaceConstants.Kind
                    .SET_UP_ALL_TIRES_DELETE_POPUP, VsmServiceInterfaceManager
                    .getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                            .TRAILER_SETTING_CURRENT_TRAILER));
        } else {
            DialogFragment newFragment = new SetupAllTiresFragment();
            newFragment.show(getFragmentManager(), "SetupAllTiresFragment");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : This Method is used to load setup all tyre fragment when Yes button in popup press
     */
    @Override
    public void setupAllTyreDeleteYesButton() {
        DialogFragment newFragment = new SetupAllTiresFragment();
        newFragment.show(getFragmentManager(), "SetupAllTiresFragment");
    }

    /**
     * @brief Update Set up all tires
     */
    @Override
    public void deleteTirePressureYesButton() {
        TraceLog.entryLog();
        if (mData.getmScreenLoaded() == VehicleHmiConstants.ZERO_INDEX) {
            mData.setmScreenLoaded(VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
            //DialogFragment newFragment = new SetupAllTiresFragment();
            //newFragment.show(getFragmentManager(), "SetupAllTiresFragment");
            Util.dismissDialog(getFragmentManager());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : This method is used to send delete tire signal
     */
    @Override
    public void notifyDeleteTyrePressureConfiguration() {
        //$Trailer_Not_Configured$ = TRUE (0x1) message from the TTPM module, HU shall reset the
        // $Clear_Trailer_TPM_Settings$ message back to the default value of (0x0)
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TYRE_PRESURE_CONFIG_CHANGE,
                "VSC Fragment : notifyDeleteTyrePressureConfiguration");
        mVehicleSettingsDetailPresenter.updateTirePressure(
                VsmServiceInterfaceConstants.Kind.CLEAR_TRLR_TPM_SETTINGS, VehicleHmiConstants.DEFAULT_INT_VALUE);
    }

    /**
     * @brief: This method is used to close all dialog fragment when power mode other than iginiton run.
     */
    @Override
    public void notifyPowerModeChangeInTrailer() {
        if (null != getFragmentManager()) {
            Util.dismissDialog(getFragmentManager());
        }
    }

    @Override
    public void showKeysenseKeyPad() {

    }

    /**
     * @brief This method is used to close the open dialogs.
     */
    @Override
    public void dismissDialog() {
        TraceLog.entryLog();
        if (null != getFragmentManager()) {
            Util.dismissDialog(getFragmentManager());
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Update Set up all tires
     */
    @Override
    public void loadReplaceSingleTire() {
        TraceLog.entryLog();
        DialogFragment newFragment = new ReplaceSingleFragment();
        newFragment.show(getFragmentManager(), "TAG");
        TraceLog.exitLog();
    }

    /**
     * @brief Update Set up all tires
     */
    @Override
    public void loadSetTargetTirePressure() {
        TraceLog.entryLog();
        //change part of CR-994
        Bundle bundle = new Bundle();
        bundle.putInt(VehicleHmiConstants.VEHICLE_TIRES_BUNDLE_KEY, VehicleHmiConstants.DEFAULT_INT_VALUE);
        bundle.putInt(VehicleHmiConstants.VEHICLE_AXLES_BUNDLE_KEY, VehicleHmiConstants.DEFAULT_INT_VALUE);
        bundle.putInt(VehicleHmiConstants.VEHICLE_SELECTED_TIRE_KEY, VehicleHmiConstants.DEFAULT_INT_VALUE);
        bundle.putInt(VehicleHmiConstants.VEHICLE_SCREEN_BUNDLE_KEY, VsmServiceInterfaceConstants.Kind
                .SET_TARGET_TIRE_PRESSURE);
        DialogFragment newFragment = new TargetTirePressureKeyboard();
        newFragment.setArguments(bundle);
        newFragment.show(getFragmentManager(), "TAG");
        TraceLog.exitLog();
    }

    /**
     * @brief Get the position of given Kind
     * @return respective kind setting position
     */
    private int getSettingIndexPosition(int mSettingId) {
        int position = 0;
        if (null != mSettingDetailListItems) {
            for (SettingsListItem item : mSettingDetailListItems) {
                if (item.getRestrictionStatus() != VsmServiceInterfaceConstants.JudgmentState
                        .RESTRICTED
                        && (item.getIsEnable())
                        && mSettingId == item.getSettingId()) {
                    position = mSettingDetailListItems.indexOf(item);
                    break;

                }
            }
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                    + "getSettingIndexPosition mSettingDetailListItems is null");
        }
        return position;
    }

    /**
     * @brief Method to update Bank Scroller
     */
    @Override
    public void updateBankScroller() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                + "updateBankScroller selectedPosition : " + mCurrentlySelectedItemPosition
                + " bankScrollIndex : " + mBankScrollSelectedIndex
                + " Bankscroll visibilty : " + mBankScrollerLayout.getVisibility()
                + "DetailsConta visibilty : " + mDetailsContainer.getVisibility()
                + "mBankScroller.isAdded() :" + mBankScroller.isAdded());

        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_UPDATE_BANKSCROLLER,  "updateBankScroller selectedPosition : "
                + mCurrentlySelectedItemPosition
                + " bankScrollIndex : " + mBankScrollSelectedIndex
                + " Bankscroll visibilty : " + mBankScrollerLayout.getVisibility()
                + "DetailsConta visibilty : " + mDetailsContainer.getVisibility()
                + "mBankScroller.isAdded() :" + mBankScroller.isAdded());
        if (mBankScroller.isAdded()) {

            if (mCurrentlySelectedItemPosition >= VehicleHmiConstants.ZERO_VALUE) {
                if (mBankScrollSelectedIndex == VehicleHmiConstants.INVALID_INT_VALUE) {
                    mBankScrollSelectedIndex = mCurrentlySelectedItemPosition;
                }
                mCurrentlySelectedItemPosition = VehicleHmiConstants.INVALID_INT_VALUE;
                mPickedPositions = mData.getmVehicleSettingsDetailListsPickedPositions();
                if (mPickedPositions != null
                        && mPickedPositions.isEmpty()) {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                            + "enableDisableBasedOnAvailability set true");
                }
            }
            mBankScroller.updateData(getSettingsList(), getDisabledButtonIds(), UiResourceConstant
                            .BANK_SCROLL_ITEM_SELECTOR,
                    UiResourceConstant.BANK_SCROLL_UP_BUTTON_SELECTOR,
                    UiResourceConstant.BANK_SCROLL_DOWN_BUTTON_SELECTOR, mBankScrollSelectedIndex);
            if (mData.getLanguageUpdated()) {
                mData.setLanguageUpdated(false);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to clean Member Variable References
     */
    @Override
    public void cleanMemberVariableReferences() {
        TraceLog.entryLog();
        mAudioManager = null;
        if (mBankScroller != null) {
            mBankScroller.unRegisterBankScrollerAddListener();
            mBankScroller.unRegisterClickListener();
        }
        sExternalKeyRefForSettingsListAdapter = null;
        mBankScroller = null;

        if (null != mThememodeTimeDelayRunnable) {
            mThemeModeTimeDelayHandler.removeCallbacks(mThememodeTimeDelayRunnable);
        }
        sExternalKeyRefForSettingsListAdapter = null;
        TraceLog.exitLog();
    }

    /**
     * @brief Get Disabled Buttons Id
     */

    private ArrayList<Integer> getDisabledButtonIds() {
        ArrayList lstDisabledIds = new ArrayList();
        for (SettingsListItem item : mSettingDetailListItems) {
            if (item.getRestrictionStatus() == VsmServiceInterfaceConstants.JudgmentState.RESTRICTED
                    || (!item.getIsEnable())) {
                lstDisabledIds.add(mSettingDetailListItems.indexOf(item));
            }
        }
        return lstDisabledIds;
    }

    /**
     * @brief : updateListDetails For ThirdLayer
     */
    @Override
    public void updateListDetailsForThirdLayer() {

        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                + "updateListDetailsForThirdLayer selectedPosition : " + mCurrentlySelectedItemPosition
                + " bankScrollIndex : " + mBankScrollSelectedIndex);
        if (mBankScrollSelectedIndex == VehicleHmiConstants.INVALID_INT_VALUE
                && mCurrentlySelectedItemPosition != VehicleHmiConstants.INVALID_INT_VALUE) {
            mBankScrollSelectedIndex = mCurrentlySelectedItemPosition;
        }
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment"
            + " updateListDetailsForThirdLayer()"
            + "setting mBankScrollerLayout visibility gone");
        mBankScrollerLayout.setVisibility(View.GONE);
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
            + "updateListDetailsForThirdLayer()"
            + "setting mDetailsContainer visibility visible");
        mDetailsContainer.setVisibility(View.VISIBLE);
        ((VehicleMainActivity) getActivity()).showHideMultiPager(false);
    }

    /**
     * @brief Show bankScroller
     */
    @Override
    public void showSettingsBankScroll() {
        if (mVehicleSettingsPropertyPool == null) {
            mVehicleSettingsPropertyPool = VehicleSettingsPropertyPool.getInstance();
        }
        int viewListSize = mVehicleSettingsPropertyPool.getViewChangeIdList().size();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                + "showSettingsBankScroll selectedPosition : " + mCurrentlySelectedItemPosition
                + " bankScrollIndex : " + mBankScrollSelectedIndex
                + " viewListSize : " + viewListSize);
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SHOW_SETTING_BANKSCROLLER,
            "showSettingsBankScroll selectedPosition : "
                + mCurrentlySelectedItemPosition
                + " bankScrollIndex : " + mBankScrollSelectedIndex);
        if (viewListSize <= VehicleHmiConstants.FIRST_INDEX) {
            if (mCurrentlySelectedItemPosition >= 0 || mBankScrollSelectedIndex >= 0) {
                if (mCurrentlySelectedItemPosition == VehicleHmiConstants.INVALID_INT_VALUE
                        && mBankScroller != null) {
                    mBankScroller.setBankButtonSelected(mBankScrollSelectedIndex);
                }
                mBankScrollerLayout.setVisibility(View.VISIBLE);
                ((VehicleMainActivity) getActivity()).showHideMultiPager(true);
            }
        } else {
            mBankScrollerLayout.setVisibility(View.GONE);
            mDetailsContainer.setVisibility(View.VISIBLE);
            ((VehicleMainActivity) getActivity()).showHideMultiPager(false);
        }
    }

    /**
     * @brief Get the position of First enabled item
     * @return int-First enabled position
     */
    private int getFirstEnabledItemPosition() {
        int position = 0;
        if (null != mSettingDetailListItems) {
            for (SettingsListItem item : mSettingDetailListItems) {
                if (item.getRestrictionStatus() != VsmServiceInterfaceConstants.JudgmentState
                        .RESTRICTED
                        && (item.getIsEnable())) {
                    position = mSettingDetailListItems.indexOf(item);
                    break;
                }
            }
        }
        return position;
    }

    /**
     * @brief Callback method for BankScroll add
     */
    @Override
    public void onBankScrollerAdded() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                + "onBankScrollerAdded selectedPosition : " + mCurrentlySelectedItemPosition
                + " bankScrollIndex : " + mBankScrollSelectedIndex);
        if (!mData.getmIsAudioSettingClosed()) {
            mCurrentlySelectedItemPosition = VehicleHmiConstants.VALUE_INVALID;
        } else {
            mData.setmIsAudioSettingClosed(false);
        }
        holdTillTransaction();
        TraceLog.exitLog();
    }

    /**
     * @brief - Callback when Fragment view inflation completed
     */
    @Override
    public void onVehicleSettingsDetailsAdded() {
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                "VehicleSettingsContainerFragment" + "ProgressBar visibility:"
                        + mProgressBar.getVisibility());
        if (mProgressBar.getVisibility() == View.VISIBLE) {
            mProgressBar.setVisibility(View.GONE);
        }
    }

    /**
     * @param newConfig : Configuration instance
     * @brief : Method used to notify when configuration is changed.hol
     */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                + "onConfigurationChanged selectedPosition : " + mCurrentlySelectedItemPosition
                + " bankScrollIndex : " + mBankScrollSelectedIndex
                + " mBankScroller.isAdded() : " + mBankScroller.isAdded()
                + " Bankscroll visibility : " + mBankScrollerLayout.getVisibility()
                + "DetailsConta visibility : " + mDetailsContainer.getVisibility());
        mData.setLanguageUpdated(true);
        if (mBankScroller.isAdded()) {
            if (mBankScrollerLayout.getVisibility() == View.VISIBLE
                    && mCurrentlySelectedItemPosition >= VehicleHmiConstants.ZERO_VALUE) {
                mBankScrollSelectedIndex = mCurrentlySelectedItemPosition;
                mCurrentlySelectedItemPosition = VehicleHmiConstants.INVALID_INT_VALUE;
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                        + "onConfigurationChanged after selectedPosition : " + mCurrentlySelectedItemPosition
                        + " bankScrollIndex : " + mBankScrollSelectedIndex);
                mBankScroller.updateData(getSettingsList(), UiResourceConstant
                                .BANK_SCROLL_ITEM_SELECTOR,
                        UiResourceConstant.BANK_SCROLL_UP_BUTTON_SELECTOR,
                        UiResourceConstant.BANK_SCROLL_DOWN_BUTTON_SELECTOR,
                        mBankScrollSelectedIndex);
                mData.setLanguageUpdated(false);
                mBankScroller.setButtonDisable(getDisabledButtonIds());
                mBankScroller.setBankButtonSelected(mBankScrollSelectedIndex);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycle method onDetach.
     */
    @Override
    public void onDetach() {
        TraceLog.entryLog();
        sExternalKeyRefForSettingsListAdapter = null;
        mHandler.removeCallbacksAndMessages(null);
        mAudioManager = null;
        mVehicleSettingsListPresenter = null;
        super.onDetach();
        if (getActivity() instanceof VehicleMainActivity) {
            ((VehicleMainActivity) getActivity()).removeRootUpdater(this);
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "Not an Instance");
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "Not an Instance");
        }
        mHandler = null;
        TraceLog.exitLog();
    }

    /**
     * @brief To get selected bankscroller index
     * @return Index value of bankscroller
     */
    public int getBankScrollSelectedIndex() {
        return mCurrentlySelectedItemPosition;
    }


    /**
     * @brief Method to hide info popup
     */
    public void hidePopup() {
        FragmentManager fragmentManager = getFragmentManager();
        Fragment detailsFragment = null;
        if (fragmentManager != null) {
            detailsFragment = fragmentManager.findFragmentById(R.id
                    .fragment_settings_details_container);
            if (detailsFragment != null && detailsFragment instanceof VehicleSettingsDetailsFragment) {
                ((VehicleSettingsDetailsFragment) detailsFragment).hideInfoPopup();
            } else {
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSCF " + "detailsFragment is null");
            }
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSCF " + "fragmentManager is null");
        }
    }

    /**
     * @brief Method to show IGN popup
     */
    private void showIgnPopup(int ignStatus, int settingIndex) {
        TraceLog.entryLog();
        boolean canAllowPopup = false;
        if (mSettingDetailListItems != null && mSettingDetailListItems.get(settingIndex).getIsEnable()
                && mData.ismIsOpenFromVehicle()) {
            canAllowPopup = true;
        }
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSCF showIgnPopup "
                + "ignStatus : " + ignStatus + "canAllowPopup : " + canAllowPopup);
        if (ignStatus == VehicleHmiConstants.DEFAULT_INT_VALUE && mVehicleSettingsListPresenter != null
                && canAllowPopup) {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                    + "refreshSettingListAfterIgnOffOn popup requested");
            mVehicleSettingsListPresenter.loadSettingsDetails(VsmServiceInterfaceConstants
                    .Kind.SHOW_IGN_OFF_POPUP, settingIndex);
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                    + "refreshSettingListAfterIgnOffOn popup not allowed");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to launch the application
     */
    private void launchApplication(String packageName, String name) {
        TraceLog.entryLog();
        Intent intent = new Intent(VehicleHmiConstants.INTENT_ACTION);
        intent.addCategory(VehicleHmiConstants.INTENT_CATEGORY);
        intent.setComponent(new ComponentName(packageName, name));
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        getActivity().startActivity(intent);
        TraceLog.exitLog();
    }


    /**
     * @brief Method to cancel clock Handler
     */
    public void cancelClockHandler() {
        TraceLog.entryLog();
        mIsCalledFromUserSetting = false;
        TraceLog.exitLog();
    }

    @Override
    public void onBackKeyPress() {

    }

    /**
     * @brief Method to play the rejection tone
     */
    private void playRejectionTone() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                + "playRejectionTone " + mIsBankScrollerUpdated);
        if (mIsBankScrollerUpdated && mAudioManager != null) {
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        }
        TraceLog.exitLog();
    }

    @Override
    public void onItemClick(String item, int position) {
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                "VehicleSettingsContainerFragment onItemClick"
                        + " isAdded() : " + isAdded() + " isResumed() : " + isResumed()
                        + " mBankScroller != null : " + (mBankScroller != null)
                        + " mBankScroller.isAdded() : "
                        + ((mBankScroller != null) ? mBankScroller.isAdded() : false)
                        + "mIgnStatus" + mIgnStatus + "Currentselectedposition:"
                        + mCurrentlySelectedItemPosition
                        + "First enabled pos:" + getFirstEnabledItemPosition()
                        + "mData.getIsThemeModeChanged()" + mData.getIsThemeModeChanged()
                        + "position: " + position + "item: " + item);
        if (!isAdded() && !isResumed()) {
            FragmentManager fragmentManager = getFragmentManager();
            if (fragmentManager != null) {
                Fragment fragment = new VehicleSettingsContainerFragment();
                FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.addToBackStack(null);
                fragmentTransaction.replace(R.id.fragment_settings_container, fragment)
                        .commitAllowingStateLoss();
            }
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "VehicleSettingsContainerFragment executePendingTransactions else");
        }
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                "VehicleSettingsContainerFragment afterPendingexecution"
                        + " isAdded() : " + isAdded() + " isResumed() : " + isResumed());
        if (isAdded() && isResumed() && mBankScroller != null
                && mBankScroller.isAdded()
                && mIgnStatus != VehicleHmiConstants.INVALID_INT_VALUE) {

            if (mData.getmIsRearCameraOpened()) {
                mCurrentlySelectedItemPosition = VehicleHmiConstants.INVALID_INT_VALUE;
                Log.d(VehicleHmiConstants.TAG,
                        "mCurrentlySelectedItemPosition INVALID_INT_VALUE");
            }

            if (mIgnStatus == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                if (position == getFirstEnabledItemPosition()) {
                    if (mCurrentlySelectedItemPosition != VehicleHmiConstants.INVALID_INT_VALUE) {
                        if (mVehicleSettingsPropertyPool.getViewChangeIdList().size()
                                <= VehicleHmiConstants.FIRST_INDEX) {
                            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSCF onItemClick propertyPool size1: "
                                    + mVehicleSettingsPropertyPool.getViewChangeIdList().size());
                            onBankScrollerSelectItemUpdate(position);
                        }
                        triggerIgnPopup();
                    }
                } else {
                    if ((mSettingDetailListItems.get(position).getRestrictionStatus()
                            == VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED)
                            && (position < mSettingDetailListItems.size())) {
                        if (mVehicleSettingsPropertyPool.getViewChangeIdList().size()
                                <= VehicleHmiConstants.FIRST_INDEX) {
                            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSCF onItemClick propertyPool size2: "
                                    + mVehicleSettingsPropertyPool.getViewChangeIdList().size());
                            onBankScrollerSelectItemUpdate(position);
                        }
                        triggerIgnPopup();
                    } else {
                        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_ITEM_CLICK_POSITION, position);
                    }
                }
            } else if (position != mCurrentlySelectedItemPosition) {
                if (position < mSettingDetailListItems.size()) {
                    if (!mSettingDetailListItems.get(position).getIsEnable()) {
                        if (mVehicleSettingsListPresenter != null) {
                            mVehicleSettingsListPresenter.onBankScrollItemChanged();
                            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SHOW_IGN_OFF_POPUP_ON_ITEM_CLICK,
                                    mData.isSelectedSettingsTab());
                            if (mData.isSelectedSettingsTab()) {
                                mVehicleSettingsListPresenter.loadSettingsDetails(VsmServiceInterfaceConstants
                                                .Kind.SHOW_IGN_OFF_POPUP,
                                        mSettingDetailListItems.get(position).getSettingId());
                            }
                        }
                        if (mBankScroller.isAdded() && mCurrentlySelectedItemPosition
                                >= VehicleHmiConstants.ZERO_VALUE) {
                            mBankScroller.setBankButtonSelected(mCurrentlySelectedItemPosition);
                        }
                        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_AUDIO_PLAY_REJECTION_TONE,
                                "VSC Fragment : onItemClick - disabled 0");
                        playRejectionTone();
                    } else {
                        if (mSettingDetailListItems.get(position).getRestrictionStatus()
                                == VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED) {

                            if (!mData.getmIsBackPressed()) {
                                mVehicleSettingsPropertyPool.clearViewChangeIdList();
                                mVehicleSettingsListPresenter.onBankScrollItemChanged();
                            }

                            if (mVehicleSettingsPropertyPool.getViewChangeIdList().size()
                                    <= VehicleHmiConstants.FIRST_INDEX) {
                                onBankScrollerSelectItemUpdate(position);
                            }
                            triggerIgnPopup();
                        } else {
                            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_AUDIO_PLAY_REJECTION_TONE,
                                    "VSC Fragment : onItemClick - restricted 0");
                            playRejectionTone();
                        }
                    }
                } else {
                    mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_ITEM_CLICK_POSITION, position);
                }
            } else {
                if (position < mSettingDetailListItems.size()) {
                    if (!mSettingDetailListItems.get(position).getIsEnable()
                            || mSettingDetailListItems.get(position).getRestrictionStatus()
                            == VsmServiceInterfaceConstants.JudgmentState.RESTRICTED) {
                        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_AUDIO_PLAY_REJECTION_TONE,
                                "VSC Fragment : onItemClick - restricted 1");
                        playRejectionTone();
                    }
                    if (!mSettingDetailListItems.get(position).getIsEnable()) {
                        if (mVehicleSettingsListPresenter != null) {
                            mVehicleSettingsListPresenter.onBankScrollItemChanged();
                            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SHOW_IGN_OFF_POPUP_ON_ITEM_CLICK2,
                                    mData.isSelectedSettingsTab());
                            if (mData.isSelectedSettingsTab()) {
                                mVehicleSettingsListPresenter.loadSettingsDetails(VsmServiceInterfaceConstants
                                                .Kind.SHOW_IGN_OFF_POPUP,
                                        mSettingDetailListItems.get(position).getSettingId());
                            }
                        }
                    }
                } else {
                    mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_ITEM_CLICK_POSITION, position);
                }
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsContainerFragment "
                        + "current index and previous index is same");
            }
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                    "onItemClick ELSE position : " + position
                            + " item : " + item + " mIgnStatus : " + mIgnStatus
                            + "Currentselectedposition:" + mCurrentlySelectedItemPosition
                            + "First enabled pos:" + getFirstEnabledItemPosition()
                            + "mData.getIsThemeModeChanged()" + mData.getIsThemeModeChanged());

            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                    "VehicleSettingsContainerFragment is null or not initialized");
            if (mLoggerInstance != null) {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_NULL,
                        "VehicleSettingsContainerFragment is null or not initialized"
                                + " isAdded() : " + isAdded() + " isResumed() : " + isResumed()
                                + " mBankScroller != null : " + (mBankScroller != null)
                                + " mBankScroller.isAdded() : "
                                + ((mBankScroller != null) ? mBankScroller.isAdded() : false));
            }
        }
    }

    @Override
    public void onItemClick(String item) {
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onItemClick: " + item);
    }

    @Override
    public void onItemClick(String item, int index, boolean isDisabled) {
        if (isAdded() && isResumed() && mBankScroller != null && mBankScroller.isAdded()) {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                    "VehicleSettingsContainerFragment onItemClick 3 : "
                            + index + " item : " + item
                            + " mIgnStatus : " + mIgnStatus
                            + " setting item : " + mCurrentlySelectedItemPosition);
            if (mIgnStatus != VehicleHmiConstants.INVALID_INT_VALUE) {
                if (mVehicleSettingsListPresenter != null) {
                    mVehicleSettingsListPresenter.onBankScrollItemChanged();
                }
                if ((mSettingDetailListItems != null)
                        && (mSettingDetailListItems.size() > VehicleHmiConstants.DEFAULT_INT_VALUE)
                        && (index < mSettingDetailListItems.size())) {
                    if (mSettingDetailListItems.get(index).getSettingId()
                            == VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE
                            && mSettingDetailListItems.get(index).getRestrictionStatus()
                            == VsmServiceInterfaceConstants.JudgmentState.RESTRICTED) {
                        if (mVehicleSettingsListPresenter != null) {
                            mVehicleSettingsListPresenter.showDdcPopup(
                                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                                    VsmServiceInterfaceConstants.JudgmentState.RESTRICTED);
                        }
                    } else {
                        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SHOW_IGN_OFF_POPUP_ON_ITEM_CLICK3,
                                mData.isSelectedSettingsTab());
                        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SHOW_IGN_OFF_POPUP_ON_ITEM_CLICK3,
                                mData.getmIsVehicleResumed());
                        if (mData.isSelectedSettingsTab() && mData.getmIsVehicleResumed()) {
                            if (mVehicleSettingsListPresenter != null) {
                                mVehicleSettingsListPresenter.loadSettingsDetails(VsmServiceInterfaceConstants
                                                .Kind.SHOW_IGN_OFF_POPUP,
                                        mSettingDetailListItems.get(index).getSettingId());
                            }
                        }
                    }
                } else {
                    mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_ITEM_CLICK_INDEX, index);
                }

                if (mIgnStatus == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_AUDIO_PLAY_REJECTION_TONE,
                            "VSC Fragment : onItemClick - disabled 1");
                    playRejectionTone();
                } else {
                    TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                            "IGn OFF");
                }
            }
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                    "VehicleSettingsContainerFragment is null or not initialized onItemClick3");
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_NULL,
                    "VehicleSettingsContainerFragment is null or not initialized onItemClick3"
                            + " isAdded() : " + isAdded() + " isResumed() : " + isResumed()
                            + " mBankScroller != null : " + (mBankScroller != null)
                            + " mBankScroller.isAdded() : "
                            + ((mBankScroller != null) ? mBankScroller.isAdded() : false));
        }
    }

    @Override
    public void onItemClick(boolean isAutoSelected, String item, int index) {
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_ITEM_CLICK,
                "VehicleSettingsContainerFragment onItemClick 4 : "
                        + index + " item : " + item
                        + " mIgnStatus : " + mIgnStatus
                        + "isAutoSelected : " + isAutoSelected);
        if (!isAutoSelected) {
            clearPickedPositions();
            if (mIgnStatus == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "VehicleSettingsContainerFragment onItemClick 4 index: "
                                + index);
                mCurrentlySelectedItemPosition = index;
                mData.setUserSelectedBankScrollerPosition(index);
            }
        } else {
            TraceLog.log(Log.INFO, "VehicleSettingsContainerFragment:",
                    "onItemClick: autoSelected" + isAutoSelected + "Refresh List index"
                            + index);
            if ((mSettingDetailListItems != null)
                    && (mSettingDetailListItems.size() > VehicleHmiConstants.DEFAULT_INT_VALUE)
                    && (index < mSettingDetailListItems.size())) {
                if (mSettingDetailListItems.get(index).getSettingId()
                        == VsmServiceInterfaceConstants.Kind.CAMERA) {
                    TraceLog.log(Log.WARN, "VehicleSettingsContainerFragment:",
                            "onItemClick: Camera Settings");
                    if (index == mCurrentlySelectedItemPosition) {
                        mData.setmIsFromSettingsContainer(true);
                        mData.setmIsMovedOtherApps(false);
                        mProgressBar.setVisibility(View.VISIBLE);
                        mVehicleSettingsPropertyPool.clearViewChangeIdList();
                        if (mVehicleSettingsListPresenter != null) {
                            mVehicleSettingsListPresenter.onBankScrollItemChanged();
                            mVehicleSettingsListPresenter.loadSettingsDetails(
                                mSettingDetailListItems.get(index)
                                    .getSettingId(), mSettingDetailListItems
                                    .get(index).getSettingId());
                        }
                    }
                }
            } else {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_ITEM_CLICK_INDEX, index);
            }
        }
    }

    /**
     * @brief This Class provides implementation details of VehicleSettingsContainerFragmentHandler class.
     */
    private static class VehicleSettingsContainerFragmentHandler extends Handler {

    }
}
