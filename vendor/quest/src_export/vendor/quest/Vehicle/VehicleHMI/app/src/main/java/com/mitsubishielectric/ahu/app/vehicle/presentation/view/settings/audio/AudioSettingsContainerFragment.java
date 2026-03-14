/**
 * @file AudioSettingsContainerFragment.java
 * @brief AudioSettingsContainerFragment to show view of Vehicle Settings.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Suhail KK
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio;

import android.content.Context;
import android.content.res.Configuration;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;

import android.util.ArrayMap;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.vehicle.BaseActivity;
import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings.VehicleSettingsDetailPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.VehicleMainFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.bankscroller.BankScroller;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @brief AudioSettingsContainerFragment to show audio view of Vehicle Settings.
 */
public class AudioSettingsContainerFragment extends Fragment implements IAudioSettingsView,
        IRootUpdater, View.OnClickListener {

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

    /**
     * Instance of VehicleSettingsPresenter.
     */
    private VehicleSettingsDetailPresenter mVehicleSettingsDetailPresenter =
            new VehicleSettingsDetailPresenter(null, this);

    /**
     * Instance of ExternalInputKeyServiceInterfaceManager
     */
    private ExternalInputKeyServiceInterfaceManager mExternalInputKeyServiceInterfaceManager
            = ExternalInputKeyServiceInterfaceManager.getInstance();

    /**
     * Instance of the handler
     */
    private Handler mHandler = new Handler();

    /**
     * Instance of Frame Layout for BankScroll
     */
    private FrameLayout mBankScrollerLayout;

    /**
     * Instance of Frame Layout for Settings container
     */
    private FrameLayout mAudioSettingsContainer;
    /**
     * Instance of BankScroll
     */
    private BankScroller mBankScroller;

    /**
     * Variable to store status of bankscroller update completion.
     */
    private boolean mIsBankScrollerUpdated = false;

    /*
     * Variable to store the selected item
     */
    private int mPickedPosition = VehicleHmiConstants.DEFAULT_INT_VALUE;

    /*
     * Variable to store the active view id
     */
    private int mActiveViewId = VehicleHmiConstants.DEFAULT_INT_VALUE;

    /**
     * Member variable to next feature enable status.
     */
    private boolean mNextFeatureEnableStatus;

    /**
     * Member variable to store the  status of SurroundSound.
     */
    private boolean mLoadAudioSettings = false;

    /**
     * Audio settings list
     */
    private List<SettingsListItem> mLstAudioSettings;

    /**
     * Array map to map key and kind
     */
    private ArrayMap<String, Integer> mSettingsMap;

    /**
     * Instance of Back button
     */
    private ImageView mBackButton;

    /**
     * Instance for Header Text
     */
    private TextView mHeaderText;

    /**
     * Flag to know the status of the lifecycle method
     */
    private boolean mIsPaused = false;

    /**
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Variable to store active Settings View ID
     */
    private int mActiveSettingsViewId = 0;


    /**
     * Variable to Audio settings from Audio
     */
    private boolean mIsAudioSettingsFromProfile = false;

    /**
     * Variable to Store currently selected Item
     */
    private int mCurrentlySelectedSettingsItem = -1;

    private Data mData = Data.getInstance();

    /**
     * Handler for visibility of layout to avoid blank screen
     */
    private Handler mLayoutVisibilityHandler = new Handler();

    /**
     * @return AudioSettingsContainerFragment: list of vehicle setting fragments
     * @brief Method to get instance of VehicleSettingsFragment Class.
     */
    public static AudioSettingsContainerFragment newInstance() {
        TraceLog.entryLog();

        Bundle args = new Bundle();
        AudioSettingsContainerFragment fragment = new AudioSettingsContainerFragment();
        fragment.setArguments(args);

        TraceLog.exitLog();
        return fragment;
    }

    /**
     * @param inflater           LayoutInflater object that can be used to inflate any views
     *                           in the fragment.
     * @param container          Contains the view to be attached.
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle).
     * @return VehicleMainFragmentView.
     * @brief Method invokes when view is created.
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        // Inflate the layout for this fragment.
        final View vehicleSettingsListFragmentView = inflater.inflate(
                R.layout.fragment_audio_settings_container, container, false);
        mVehicleSettingsDetailPresenter.loadAudioSettingsListItem();
        mAudioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
        TraceLog.exitLog();
        return vehicleSettingsListFragmentView;
    }


    /**
     * @param view               Contain the view
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle).
     * @brief Method invokes when view is created.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mBankScrollerLayout = view.findViewById(R.id.linear_layout_bank_scroll_container);
        mAudioSettingsContainer = view.findViewById(R.id.fragment_audio_settings_container);
        mBackButton = view.findViewById(R.id.image_back_button);
        mHeaderText = view.findViewById(R.id.text_settings_item_title);
        mBackButton.setOnClickListener(this);
        getIntentExtra();
        setScreenHeader();
    }

    /**
     * @brief : Get Intent Extra from Bundle
     */
    private void getIntentExtra() {
        Bundle bundle = getArguments();
        if (null != bundle && bundle.containsKey(VehicleHmiConstants
                .EXTRA_AUDIO_SETTINGS_CONTAINER)) {
            mActiveSettingsViewId = getArguments().getInt(VehicleHmiConstants
                    .EXTRA_AUDIO_SETTINGS_CONTAINER);
            if (bundle.containsKey(VehicleHmiConstants
                    .EXTRA_AUDIO_SETTINGS_FROM_PROFILE)) {
                mIsAudioSettingsFromProfile = bundle.getBoolean(VehicleHmiConstants
                        .EXTRA_AUDIO_SETTINGS_FROM_PROFILE);
            } else {
                mIsAudioSettingsFromProfile = false;
            }
        } else {
            mActiveSettingsViewId = VehicleHmiConstants.ZERO_VALUE;
        }

    }

    /**
     * @brief Interface to update the Balance fade view.
     */
    @Override
    public void updateBalanceFadeView() {
        TraceLog.entryLog();
        mHeaderText.setText(Utils
                .getStringResource(getContext(),
                        UiResourceConstant.AUDIO));
        Fragment fragment = new BalanceFadeSettingsFragment();
        FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.replace(R.id.fragment_audio_settings_container, fragment)
                .commitAllowingStateLoss();
        hideViewPagerTab(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update the Equalizer view.
     */
    @Override
    public void updateEqualizerView() {
        TraceLog.entryLog();
        Fragment fragment = new EqualizerSettingsFragment();
        FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.replace(R.id.fragment_audio_settings_container, fragment)
                .commitAllowingStateLoss();
        hideViewPagerTab(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to change the view to Speed Adjusted Volume.
     */
    @Override
    public void updateSpeedAdjustedVolumeView() {
        TraceLog.entryLog();
        Fragment fragment = new SpeedAdjustedVolFragment();
        FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.replace(R.id.fragment_audio_settings_container, fragment)
                .commitAllowingStateLoss();
        hideViewPagerTab(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update the Surround sound view.
     */
    @Override
    public void updateSurroundSoundView() {
        TraceLog.entryLog();
        Fragment fragment = new SurroundSoundFragment();
        FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.replace(R.id.fragment_audio_settings_container, fragment)
                .commitAllowingStateLoss();
        hideViewPagerTab(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update the Loudness view.
     */
    @Override
    public void updateLoudnessView() {
        TraceLog.entryLog();
        Fragment fragment = new LoudnessFragment();
        FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.replace(R.id.fragment_audio_settings_container, fragment)
                .commitAllowingStateLoss();
        hideViewPagerTab(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update the Aux Volume Offset view.
     */
    @Override
    public void updateAuxVolumeOffsetView() {
        TraceLog.entryLog();
        Fragment fragment = new AuxVolumeOffsetSettingsFragment();
        FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.replace(R.id.fragment_audio_settings_container, fragment)
                .commitAllowingStateLoss();
        hideViewPagerTab(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update the AutoPlay view.
     */
    @Override
    public void updateAutoPlayView() {
        TraceLog.entryLog();
        Fragment fragment = new AutoPlayFragment();
        FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.replace(R.id.fragment_audio_settings_container, fragment)
                .commitAllowingStateLoss();
        hideViewPagerTab(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update the Auto on Radio view.
     */
    @Override
    public void updateAutoOnRadioView() {
        TraceLog.entryLog();
        Fragment fragment = new AutoRadioOnFragment();
        FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.replace(R.id.fragment_audio_settings_container, fragment)
                .commitAllowingStateLoss();
        hideViewPagerTab(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update the Radio Off With Door view.
     */
    @Override
    public void updateRadioOffWithDoorView() {
        TraceLog.entryLog();
        Fragment fragment = new RadioOffWithDoorFragment();
        FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.replace(R.id.fragment_audio_settings_container, fragment)
                .commitAllowingStateLoss();
        hideViewPagerTab(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update the Volume Adjustment view.
     */
    @Override
    public void updateVolumeAdjustmentView() {
        TraceLog.entryLog();
        Fragment fragment = new VolumeAdjustmentFragment();
        FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.replace(R.id.fragment_audio_settings_container, fragment)
                .commitAllowingStateLoss();
        hideViewPagerTab(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to invoke onResume fragment.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        mData.setmIsAudioSettingClosed(false);
        if (mBankScrollerLayout.getVisibility() != View.VISIBLE) {
            mBankScrollerLayout.setVisibility(View.VISIBLE);
        }
        if (mAudioSettingsContainer.getVisibility() != View.VISIBLE) {
            mAudioSettingsContainer.setVisibility(View.VISIBLE);
        }
        mVehicleSettingsDetailPresenter.startObserver();
        if (mIsPaused) {
            String lstPackageName = mData.getLastActivityName();
            String topActivityName = mData.getTopActivityName();
            if ((lstPackageName != null && lstPackageName
                    .equals(VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME))
                    || (topActivityName != null && topActivityName.equals(
                    VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME))) {
                mData.setmIsAudioSettingClosed(true);
            } else {
                mVehicleSettingsDetailPresenter.resetToMain();
            }
        } else {
            unSubscribeExternalKeyListner();

        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to invoke onPause fragment.
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        mLayoutVisibilityHandler.postDelayed(() -> {
            if (mBankScrollerLayout != null) {
                mBankScrollerLayout.setVisibility(View.INVISIBLE);
                mAudioSettingsContainer.setVisibility(View.INVISIBLE);
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_BANK_SCROLLER_LAYOUT_NULL);
            }
        }, 1200);

        mLayoutVisibilityHandler.postDelayed(() -> {
            if (mBankScrollerLayout != null) {
                mBankScrollerLayout.setVisibility(View.VISIBLE);
                mAudioSettingsContainer.setVisibility(View.VISIBLE);
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_BANK_SCROLLER_LAYOUT_NULL);
            }
        }, 1250);
        mIsPaused = true;
        mVehicleSettingsDetailPresenter.stopObserver();
        super.onPause();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to subscribe tune knob
     */
    private void unSubscribeExternalKeyListner() {
        TraceLog.entryLog();
        mExternalInputKeyServiceInterfaceManager.unSubscribeExternalKeyPress();
        mExternalInputKeyServiceInterfaceManager.subscribeBackKeyPress();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                "unsubscribed external key manager");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to subscribe tune knob
     */
    private void subscribeExternalKeyListner() {
        mExternalInputKeyServiceInterfaceManager.subscribeExternalKeyPress();
        mExternalInputKeyServiceInterfaceManager.unSubScribeBackPress();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                "subscribed external key manager");
        TraceLog.exitLog();
    }


    /**
     * @brief Method to load Notification detail setting.
     */
    public void loadNotificationSetting() {
        TraceLog.entryLog();
        mData.setmVehicleSettingListTop(VehicleHmiConstants.INITIAL_RECYCLERVIEW_TOP);
        mData.setmVehicleSettingListIndex(VehicleHmiConstants.ZERO_INDEX);
        mData.setmVehicleSettingListPickedPosition(VehicleHmiConstants.ZERO_INDEX);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to invoke onDestroy fragment.
     */
    @Override
    public void onDestroy() {
        mLoggerInstance = null;
        mVehicleSettingsDetailPresenter = null;
        mExternalInputKeyServiceInterfaceManager = null;
        mHandler = null;
        mLayoutVisibilityHandler = null;
        mBankScroller = null;
        super.onDestroy();
    }

    /**
     * @param context : Context instance
     * @brief Method to set Root Updater to BaseActivity.
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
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
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_THEMECHANGED, "RootView Updated");
    }

    /**
     * @param showHide : Flag to show/hide the tab
     * @brief Method to show/hide Vehicle tab
     */
    private void hideViewPagerTab(boolean showHide) {
        TraceLog.entryLog();
        Fragment fragment = Objects.requireNonNull(getActivity()).getSupportFragmentManager()
                .findFragmentByTag(VehicleMainFragment.class.getSimpleName());
        if (fragment instanceof VehicleMainFragment) {
            ((VehicleMainFragment) fragment).showHideMediaTab(showHide);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to visibility of the layout
     */
    private void holdTillTransaction() {
        int screenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        mHandler.postDelayed(() -> {
            mBankScrollerLayout.setVisibility(View.VISIBLE);
            mAudioSettingsContainer.setVisibility(View.VISIBLE);
            mBankScroller.setButtonDisable(getDisabledButtonIds());
            if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                mBankScroller.setBankButtonSelected(getAudioSettingsSelectedId());
            }
        }, 300);
    }

    /**
     * @param lstAudioSettings : Audio settings list.
     * @brief Load Audio settings list item
     */
    @Override
    public void loadAudioSettingsView(ArrayList<SettingsListItem> lstAudioSettings) {
        if (lstAudioSettings != null) {
            mLstAudioSettings = (List<SettingsListItem>) lstAudioSettings.clone();
        } else {
            mLstAudioSettings.clear();
        }
        if (null != mLstAudioSettings) {
            generateLookUpTable();
            loadBankScroll();
            setClickListener();
        }
    }

    /**
     * @brief Method for setting the availability of surroundsound on availability
     */
    @Override
    public void setSurroundSound(boolean loadAudioSettings) {
        Log.d("SURROUND_SOUND",
                " mloadSettings " + loadAudioSettings);
        this.mLoadAudioSettings = loadAudioSettings;
    }

    /**
     * @brief Method for enable or disable aux Volume based on availability
     */
    public void enableDisableBasedOnAvailability(ArrayList<SettingsListItem> mSettingslist) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_AUXVOLOFFSET);
        if (mBankScroller.isAdded()) {
            ArrayList<Integer> lstDisabledIds = new ArrayList<>();
            ArrayList<Integer> lstEnabledIds = new ArrayList<>();
            for (SettingsListItem item : mSettingslist) {
                if (item.getRestrictionStatus() == VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED
                        || item.getIsEnable()) {
                    lstEnabledIds.add(mSettingslist.indexOf(item));
                } else {
                    lstDisabledIds.add(mSettingslist.indexOf(item));
                    if (mActiveViewId == VsmServiceInterfaceConstants.Kind.AUX_VOLUME_OFFSET
                            || mActiveViewId == VsmServiceInterfaceConstants.Kind.SURROUND_SOUND
                            || mActiveViewId == VsmServiceInterfaceConstants.Kind.BALANCE_FADE
                            || mActiveViewId == VsmServiceInterfaceConstants.Kind.EQUALIZER
                            || mActiveViewId == VsmServiceInterfaceConstants.Kind.SPEED_ADJUSTED_VOLUME
                            || mActiveViewId == VsmServiceInterfaceConstants.Kind.LOUDNESS
                            || mActiveViewId == VsmServiceInterfaceConstants.Kind.AUTO_PLAY
                            || mActiveViewId == VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO
                            || mActiveViewId == VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR
                            || mActiveViewId == VsmServiceInterfaceConstants.Kind.VOLUME_ADJUSTMENT) {
                        mIsBankScrollerUpdated = true;
                    }
                }
            }
            if (lstDisabledIds.size() > VehicleHmiConstants.DEFAULT_INT_VALUE) {
                mBankScroller.setButtonDisable(lstDisabledIds);
                if (mActiveViewId == VsmServiceInterfaceConstants.Kind.AUX_VOLUME_OFFSET
                        || mActiveViewId == VsmServiceInterfaceConstants.Kind.SURROUND_SOUND
                        || mActiveViewId == VsmServiceInterfaceConstants.Kind.BALANCE_FADE
                        || mActiveViewId == VsmServiceInterfaceConstants.Kind.EQUALIZER
                        || mActiveViewId == VsmServiceInterfaceConstants.Kind.SPEED_ADJUSTED_VOLUME
                        || mActiveViewId == VsmServiceInterfaceConstants.Kind.LOUDNESS
                        || mActiveViewId == VsmServiceInterfaceConstants.Kind.AUTO_PLAY
                        || mActiveViewId == VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO
                        || mActiveViewId == VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR
                        || mActiveViewId == VsmServiceInterfaceConstants.Kind.VOLUME_ADJUSTMENT) {
                    updateAudioSettings(mSettingslist, mCurrentlySelectedSettingsItem);

                }
            }
            if (lstEnabledIds.size() > VehicleHmiConstants.DEFAULT_INT_VALUE) {
                mBankScroller.setButtonEnable(lstEnabledIds);
                mBankScroller.setBankButtonSelected(mCurrentlySelectedSettingsItem);
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        mPickedPosition = VehicleHmiConstants.DEFAULT_INT_VALUE;
                    }
                }, 10);
            }
        }
        mBankScrollerLayout.setVisibility(View.VISIBLE);
    }

    /**
     * @brief Method for update the audio settings view
     */
    public void updateAudioSettings(ArrayList<SettingsListItem> mSettingslist, int index) {
        int screenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        int audioSettingId = mSettingslist.get(index).getSettingId();
        if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            if (checkNextFeatureEnable(mSettingslist, index)) {
                audioSettingId = mSettingslist.get(mCurrentlySelectedSettingsItem).getSettingId();
            }
            updateAudioSettingsView(audioSettingId);
            mBankScroller.setBankButtonSelected(mCurrentlySelectedSettingsItem);
        }
    }

    /**
     * @return boolean : Returns feature enable status.
     * @brief Method for check and find next enabled feature.
     */
    public boolean checkNextFeatureEnable(ArrayList<SettingsListItem> mSettingslist, int index) {
        mNextFeatureEnableStatus = VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE;
        if (mSettingslist.get(index).getRestrictionStatus()
                == VsmServiceInterfaceConstants.JudgmentState.RESTRICTED
                || (!mSettingslist.get(index).getIsEnable())) {
            if (mSettingslist.size() - VehicleHmiConstants.DECREMENT_VALUE > index) {
                index++;
                checkNextFeatureEnable(mSettingslist, index);
            } else {
                mNextFeatureEnableStatus = VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE;
            }
        }
        mCurrentlySelectedSettingsItem = index;
        return mNextFeatureEnableStatus;
    }

    /**
     * @param lstAudioSettings : Audio settings list.
     * @brief update bank scroller list
     */
    @Override
    public void updateBankScroller(ArrayList<SettingsListItem> lstAudioSettings) {
        TraceLog.entryLog();
        if (lstAudioSettings != null) {
            mLstAudioSettings = (List<SettingsListItem>) lstAudioSettings.clone();
        } else {
            mLstAudioSettings.clear();
        }

        if (null != mLstAudioSettings) {
            generateLookUpTable();
        }

        if (mBankScroller != null && mBankScroller.isAdded()) {
            mBankScroller.updateData(getAudioSettingsList(), UiResourceConstant
                            .BANK_SCROLL_ITEM_SELECTOR,
                    UiResourceConstant.BANK_SCROLL_UP_BUTTON_SELECTOR,
                    UiResourceConstant.BANK_SCROLL_DOWN_BUTTON_SELECTOR);
            mBankScroller.setButtonDisable(getDisabledButtonIds());

        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "AudioSettingsContainerFragment"
                    + " onConfigurationChanged mBankScroller is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Load bank scroll
     */
    private void loadBankScroll() {
        if (null != mLstAudioSettings && mLstAudioSettings.size() > 0) {
            mBankScroller = BankScroller.getInstance(getAudioSettingsList(),
                    UiResourceConstant.BANK_SCROLL_ITEM_SELECTOR, UiResourceConstant.BANK_SCROLL_UP_BUTTON_SELECTOR,
                    UiResourceConstant.BANK_SCROLL_DOWN_BUTTON_SELECTOR, getDisabledButtonIds());
            mBankScroller.setIsStringId(false);
            FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.linear_layout_bank_scroll_container, mBankScroller);
            fragmentTransaction.commitAllowingStateLoss();
            if (!mLoadAudioSettings) {
                holdTillTransaction();
            } else {
                mLoadAudioSettings = false;
            }
        }
    }

    /**
     * @brief Get Audio settings list
     */
    private ArrayList<String> getAudioSettingsList() {
        ArrayList<String> settingsList = new ArrayList<>();
        Util mUtil = new Util();
        for (SettingsListItem item : mLstAudioSettings) {
            settingsList.add(mUtil.propertyToString(getActivity().getApplicationContext(), item
                    .getSettingId()));
        }
        return settingsList;
    }

    /**
     * @brief Click listener for Bank scroll
     */
    private void setClickListener() {
        Util util = new Util();
        mBankScroller.setClickListener(new BankScroller.ItemClickListener() {
            @Override
            public void onItemClick(String item, int index) {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_AUDIO_SETTING_CONTAINER_FRAGMENT_INDEX, index);
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_AUDIO_SETTING_CONTAINER_FRAGMENT_ITEM, item);
                if (util != null && mSettingsMap != null && mSettingsMap.size() > 0) {
                    try {
                        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_AUD_SETTING_CONT_FRAG_STG_MAP_SIZE,
                                mSettingsMap.size());
                        int settingIndex = mSettingsMap.get(item);
                        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_AUD_SETTING_CONT_FRAG_STG_INDEX, settingIndex);
                        if (settingIndex >= 0) {
                            if ((mPickedPosition == VehicleHmiConstants.INVALID_INT_VALUE
                                    && settingIndex == VsmServiceInterfaceConstants.Kind.AUX_VOLUME_OFFSET)
                                    || (mPickedPosition == VehicleHmiConstants.INVALID_INT_VALUE
                                    && settingIndex == VsmServiceInterfaceConstants.Kind.SURROUND_SOUND)) {
                                mLoggerInstance.info(VehicleHmiLogId
                                        .VEHICLE_HMI_AUDIO_SETTING_CONTAINER_FRAGMENT_INDEX, mPickedPosition);
                            } else {
                                mVehicleSettingsDetailPresenter.audioSettingsChanged(util
                                        .getAudioSettingsViewId(settingIndex));
                                mCurrentlySelectedSettingsItem = index;
                            }
                        }
                    } catch (NullPointerException exception) {
                        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_AUDIO_SETTING_CONTAINER_FRAGMENT_EXCEPTION,
                                exception.getMessage());
                        TraceLog.exceptionLog(VehicleHmiConstants.TAG, exception);
                    }
                } else {
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_AUDIO_SETTING_CONTAINER_FRAGMENT_SETTING_MAP_NULL);
                }
            }

            @Override
            public void onItemClick(String item) {

            }

            @Override
            public void onItemClick(String item, int index, boolean isDisabled) {
                if (!mIsBankScrollerUpdated) {
                    playRejectionTone();
                } else {
                    mIsBankScrollerUpdated = false;
                }
                mPickedPosition = VehicleHmiConstants.INVALID_INT_VALUE;
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_AUXVOLOFFSET, isDisabled);

            }
        });
    }

    /**
     * @brief Keep a look up table to map Settings String and id
     */
    private void generateLookUpTable() {
        mSettingsMap = new ArrayMap<>();
        Util mUtil = new Util();
        for (SettingsListItem item : mLstAudioSettings) {
            mSettingsMap.put(mUtil.propertyToString(getActivity().getApplicationContext(), item
                    .getSettingId()), item.getSettingId());
        }
    }

    /**
     * @param view Clicked view
     * @brief Click listener for Views
     */
    @Override
    public void onClick(View view) {
        int screenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        if (view.getId() == R.id.image_back_button) {
            if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                mData.setmIsFromSettingsContainer(true);
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_AUDIO_SETTING_BACK_BUTTON_PRESSED);
                subscribeExternalKeyListner();
                mData.setmIsReturnFromAudio(true);
                mData.setmIsAudioSettingClosed(true);
                if (mIsAudioSettingsFromProfile) {
                    mVehicleSettingsDetailPresenter.getSettingsViewListCount();
                    mVehicleSettingsDetailPresenter.removeLastView(VehicleHmiConstants.DEFAULT_INT_VALUE_TWO);
                    mVehicleSettingsDetailPresenter.updateListView();
                } else {
                    mVehicleSettingsDetailPresenter.removeLastView(VehicleHmiConstants.DEFAULT_INT_VALUE_TWO);
                    mVehicleSettingsDetailPresenter.updateView();
                }
            } else {
                mVehicleSettingsDetailPresenter.resetToMain();
                if (mIsAudioSettingsFromProfile) {
                    mVehicleSettingsDetailPresenter.removeLastView(VehicleHmiConstants.DEFAULT_INT_VALUE_TWO);
                }
            }
        }
    }

    /**
     * @brief Set Screen header
     */
    private void setScreenHeader() {
        Util util = new Util();
        if (mHeaderText != null) {
            mHeaderText.setText(util.getStringResource(getContext(), UiResourceConstant.AUDIO));
        }
    }

    /**
     * @param viewId : ViewID
     * @brief Update Audio Settings View
     */
    @Override
    public void updateAudioSettingsView(int viewId) {
        mActiveViewId = viewId;
        switch (viewId) {
            case VsmServiceInterfaceConstants.Kind.BALANCE_FADE:
                updateBalanceFadeView();
                break;
            case VsmServiceInterfaceConstants.Kind.EQUALIZER:
                updateEqualizerView();
                break;
            case VsmServiceInterfaceConstants.Kind.SPEED_ADJUSTED_VOLUME:
                updateSpeedAdjustedVolumeView();
                break;
            case VsmServiceInterfaceConstants.Kind.SURROUND_SOUND:
                updateSurroundSoundView();
                break;
            case VsmServiceInterfaceConstants.Kind.LOUDNESS:
                updateLoudnessView();
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_VOLUME_OFFSET:
                updateAuxVolumeOffsetView();
                break;
            case VsmServiceInterfaceConstants.Kind.AUTO_PLAY:
                updateAutoPlayView();

                break;
            case VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO:
                updateAutoOnRadioView();
                break;
            case VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR:
                updateRadioOffWithDoorView();
                break;
            case VsmServiceInterfaceConstants.Kind.VOLUME_ADJUSTMENT:
                updateVolumeAdjustmentView();
                break;
            default:
                //Do Nothing
                break;
        }
    }

    @Override
    public void onBackKeyPress() {
        int screenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            mData.setmIsFromSettingsContainer(true);
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_AUDIO_SETTING_BACK_BUTTON_PRESSED);
            subscribeExternalKeyListner();
            if (mIsAudioSettingsFromProfile) {
                mVehicleSettingsDetailPresenter.getSettingsViewListCount();
                mVehicleSettingsDetailPresenter.removeLastView(VehicleHmiConstants.DEFAULT_INT_VALUE_TWO);
                mVehicleSettingsDetailPresenter.updateListView();
            } else {
                mVehicleSettingsDetailPresenter.removeLastView(VehicleHmiConstants.DEFAULT_INT_VALUE_TWO);
                mVehicleSettingsDetailPresenter.updateView();
            }
        } else {
            mVehicleSettingsDetailPresenter.resetToMain();
            if (mIsAudioSettingsFromProfile) {
                mVehicleSettingsDetailPresenter.removeLastView(VehicleHmiConstants.DEFAULT_INT_VALUE_TWO);
            }
        }
    }

    /**
     * @return int -index in Bank scroll
     * @brief Get Audio settings selected id
     */
    private int getAudioSettingsSelectedId() {
        int index;
        Util mUtil = new Util();
        String selectedSettings = mUtil.propertyToString(getActivity().getApplicationContext(), mActiveSettingsViewId);
        index = getAudioSettingsList().indexOf(selectedSettings);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_AUDIO_SETTING_SELECTED_ID_SETTINGS, selectedSettings);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_AUDIO_SETTING_SELECTED_INDEX, index);
        return index;
    }

    /**
     * @return int -index in Bank scroll
     * @brief Get Audio settings selected id
     */
    private ArrayList<Integer> getDisabledButtonIds() {
        ArrayList<Integer> indexes = new ArrayList<>();
        for (SettingsListItem item : mLstAudioSettings) {
            if (item.getRestrictionStatus() == VsmServiceInterfaceConstants.JudgmentState.RESTRICTED
                    || (!item.getIsEnable())) {
                indexes.add(mLstAudioSettings.indexOf(item));
            }
        }
        return indexes;
    }

    /**
     * @brief Method to play the rejection tone
     */
    private void playRejectionTone() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Re$#- VehicleSettingsContainerFragment "
                + "playRejectionTone ");
        mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        TraceLog.exitLog();
    }

    /**
     * @param newConfig : Configuration instance
     * @brief : Method used to notify when configuration is changed.
     */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        TraceLog.entryLog();
        if (null != mLstAudioSettings) {
            generateLookUpTable();
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_AUDIO_SETTING_LIST_NULL);
        }
        setScreenHeader();
        if (mBankScroller != null && mBankScroller.isAdded()) {
            mBankScroller.updateData(getAudioSettingsList(), UiResourceConstant
                            .BANK_SCROLL_ITEM_SELECTOR,
                    UiResourceConstant.BANK_SCROLL_UP_BUTTON_SELECTOR,
                    UiResourceConstant.BANK_SCROLL_DOWN_BUTTON_SELECTOR);
            mBankScroller.setButtonDisable(getDisabledButtonIds());
            int indexValue = getAudioSettingsSelectedId();
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_AUDIO_SETTING_INDICES,
                    new Integer[]{mCurrentlySelectedSettingsItem, indexValue});
            mBankScroller.setBankButtonSelected(indexValue);

        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_AUDIO_SETTING_BANK_SCROLLER_NULL);
        }
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ONCONFIGURATIONCHANGED,
                "AudioSettingsContainerFragment onConfigurationChanged : " + newConfig.toString());
        TraceLog.exitLog();
    }
}
