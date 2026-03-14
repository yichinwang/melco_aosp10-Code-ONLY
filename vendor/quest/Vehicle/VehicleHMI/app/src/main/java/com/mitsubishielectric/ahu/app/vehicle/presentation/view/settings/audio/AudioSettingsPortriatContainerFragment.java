/**
 * @file AudioSettingsPortriatContainerFragment.java
 * @brief AudioSettingsPortriatContainerFragment to show view of Vehicle Settings.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Suhail KK
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio;

import android.content.res.Configuration;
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
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings.VehicleSettingsDetailPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.VehicleMainFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.VehicleSettingsDetailsFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;
import java.util.Objects;


/**
 * @brief AudioSettingsContainerFragment to show audio view of Vehicle Settings.
 */
public class AudioSettingsPortriatContainerFragment extends Fragment implements IAudioSettingsView,
        View.OnClickListener {

    /**
     * Instance of VehicleSettingsPresenter.
     */
    private VehicleSettingsDetailPresenter mVehicleSettingsDetailPresenter =
            new VehicleSettingsDetailPresenter(null, this);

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
    private AudioSettingsPortraitListFragment mAudioSettingsPortraitListFragment;

    /**
     * Audio settings list
     */
    private ArrayList<SettingsListItem> mLstAudioSettings;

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
     * Variable to Audio settings from Audio
     */
    private boolean mIsAudioSettingsFromProfile = false;

    /**
     * Handler for visibility of layout to avoid blank screen
     */
    private Handler mLayoutVisibilityHandler = new Handler();

    /**
     * Variable to Store currently selected Item
     */
    private int mCurrentlySelectedSettingsItem = -1;

    /**
     * Instance of Data class
     */
    private Data mData = Data.getInstance();

    /**
     * @return AudioSettingsContainerFragment: list of vehicle setting fragments
     * @brief Method to get instance of VehicleSettingsFragment Class.
     */
    public static AudioSettingsPortriatContainerFragment newInstance() {
        TraceLog.entryLog();

        Bundle args = new Bundle();
        AudioSettingsPortriatContainerFragment fragment = new AudioSettingsPortriatContainerFragment();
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
            if (bundle.containsKey(VehicleHmiConstants
                    .EXTRA_AUDIO_SETTINGS_FROM_PROFILE)) {
                mIsAudioSettingsFromProfile = bundle.getBoolean(VehicleHmiConstants
                        .EXTRA_AUDIO_SETTINGS_FROM_PROFILE);
            } else {
                mIsAudioSettingsFromProfile = false;
            }
        }

    }

    /**
     * @brief Interface to update the Balance fade view.
     */
    @Override
    public void updateBalanceFadeView() {
        TraceLog.entryLog();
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
        if (mBankScrollerLayout.getVisibility() != View.VISIBLE) {
            mBankScrollerLayout.setVisibility(View.VISIBLE);
        }
        if (mAudioSettingsContainer.getVisibility() != View.VISIBLE) {
            mAudioSettingsContainer.setVisibility(View.VISIBLE);
        }
        mVehicleSettingsDetailPresenter.startObserver();
        if (mIsPaused) {
            mVehicleSettingsDetailPresenter.resetToMain();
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
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                        "mBankScrollerLayout is null");
            }
        }, 1200);

        mLayoutVisibilityHandler.postDelayed(() -> {
            if (mBankScrollerLayout != null) {
                mBankScrollerLayout.setVisibility(View.VISIBLE);
                mAudioSettingsContainer.setVisibility(View.VISIBLE);
            } else {
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                        "mBankScrollerLayout is null");
            }
        }, 1250);
        mIsPaused = true;
        mVehicleSettingsDetailPresenter.stopObserver();
        super.onPause();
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
        super.onDestroy();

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
        VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        mHandler.postDelayed(() -> {
            mBankScrollerLayout.setVisibility(View.VISIBLE);
            mAudioSettingsContainer.setVisibility(View.VISIBLE);
            mAudioSettingsPortraitListFragment.updateSettingsList(mLstAudioSettings);
        }, 300);
    }

    /**
     * @param lstAudioSettings : Audio settings list.
     * @brief Load Audio settings list item
     */
    @Override
    public void loadAudioSettingsView(ArrayList<SettingsListItem> lstAudioSettings) {
        if (lstAudioSettings != null) {
            mLstAudioSettings = (ArrayList<SettingsListItem>) lstAudioSettings.clone();
        } else {
            mLstAudioSettings.clear();
        }
        if (null != mLstAudioSettings) {
            generateLookUpTable();
            loadAudioSettingsList();
            updateBalanceFadeView();
            setClickListener();
        }
    }

    /**
     * @brief Load bank scroll
     */
    private void loadAudioSettingsList() {
        if (null != mLstAudioSettings && mLstAudioSettings.size() > 0) {
            mAudioSettingsPortraitListFragment = new AudioSettingsPortraitListFragment();
            FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.linear_layout_bank_scroll_container, mAudioSettingsPortraitListFragment);
            fragmentTransaction.commitAllowingStateLoss();
            holdTillTransaction();
        }
    }

    /**
     * @brief Click listener for Bank scroll
     */
    private void setClickListener() {
        Util util = new Util();
        mAudioSettingsPortraitListFragment.setClickListener(new AudioSettingsPortraitListFragment.ItemClickListener() {
            @Override
            public void onItemClick(int index) {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "AudioSettingsPotraitFragment index : " + index);
                mCurrentlySelectedSettingsItem = index;
                mVehicleSettingsDetailPresenter.audioSettingsChanged(util
                        .getAudioSettingsViewId(mLstAudioSettings.get(index).getSettingId()));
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
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                mData.setmIsFromSettingsContainer(true);
                if (mIsAudioSettingsFromProfile) {
                    mVehicleSettingsDetailPresenter.getSettingsViewListCount();
                    mVehicleSettingsDetailPresenter.removeLastView(VehicleHmiConstants.DEFAULT_INT_VALUE_TWO);
                    mVehicleSettingsDetailPresenter.updateListView();
                } else {
                    mVehicleSettingsDetailPresenter.removeLastView(VehicleHmiConstants.DEFAULT_INT_VALUE_TWO);
                    mVehicleSettingsDetailPresenter.updateView();
                }
            } else if (getTargetFragment() instanceof VehicleSettingsDetailsFragment) {
                FragmentManager fragmentManager = getFragmentManager();
                fragmentManager.popBackStack("VehicleSettingsDetailsFragment",
                        FragmentManager.POP_BACK_STACK_INCLUSIVE);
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
        Log.d("AUDIO_PORTRAINT_CONTAINER", "OnBack press");

    }

    /**
     * @param newConfig : Configuration instance
     * @brief : Method used to notify when configuration is changed.
     */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "AudioSettingsPotraitContainerFragment"
                + " onConfigurationChanged called");
        setScreenHeader();
        TraceLog.exitLog();
    }

    /**
     * @param lstAudioSettings : Audio settings list.
     * @brief update bank scroller list
     */
    @Override
    public void updateBankScroller(ArrayList<SettingsListItem> lstAudioSettings) {
        TraceLog.entryLog();
        if (lstAudioSettings != null) {
            mLstAudioSettings = (ArrayList<SettingsListItem>) lstAudioSettings.clone();
        } else {
            mLstAudioSettings.clear();
        }

        if (null != mLstAudioSettings) {
            generateLookUpTable();
            mAudioSettingsPortraitListFragment.updateSettingsList(mLstAudioSettings);
        }
    }
}
