/**
 * @file VehicleSettingsFragment.java
 * @brief VehicleSettingsFragment to show view of Vehicle Settings.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Suhail KK
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.vehicle.BaseActivity;
import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings.VehicleSettingsPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.VehicleMainFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio.AudioSettingsContainerFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio.AudioSettingsPortriatContainerFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio.AutoPlayFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio.AutoRadioOnFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio.AuxVolumeOffsetSettingsFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio.BalanceFadeSettingsFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio.EqualizerSettingsFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio.IAudioSettingsView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio.LoudnessFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio.RadioOffWithDoorFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio.SpeedAdjustedVolFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio.SurroundSoundFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio.VolumeAdjustmentFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.license.TrustedCredentialsFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.license.systemlicense.SystemWebViewLicenseFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.license.thirdpartylicense.ThirdPartyLicenseFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.system.information.EncryptDeviceFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.Objects;

/**
 * @brief VehicleSettingsFragment to show view of Vehicle Settings.
 */
public class VehicleSettingsFragment extends Fragment implements IBasePager, IVehicleSettingsView, IRootUpdater {

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

    /**
     * Instance of VehicleSettingsPresenter.
     */
    private VehicleSettingsPresenter mVehicleSettingsPresenter =
            new VehicleSettingsPresenter(this);

    /**
     * Member variable to hold the status of setting page selected
     */
    private boolean mPageSelected = false;

    /**
     * Instance of the handler
     */
    private VehicleSettingsFragmentHandler mHandler = new VehicleSettingsFragmentHandler();


    /**
     * Instance of Frame Layout
     */
    private FrameLayout mFrameLayout;

    private Data mData = Data.getInstance();

    /**
     * Handler for visibility of layout to avoid blank screen
     */
    private Handler mLayoutVisibilityHandler = new Handler();

    /**
     * @return VehicleSettingsFragment: list of vehicle setting fragments
     * @brief Method to get instance of VehicleSettingsFragment Class.
     */
    public static VehicleSettingsFragment newInstance() {
        TraceLog.entryLog();

        Bundle args = new Bundle();
        VehicleSettingsFragment fragment = new VehicleSettingsFragment();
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
                R.layout.fragment_vehicle_settings_container, container, false);
        mVehicleSettingsPresenter.initialize(getActivity().getApplicationContext());
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSF-onCreateView");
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
        mFrameLayout = view.findViewById(R.id.fragment_settings_container);
    }

    /**
     * @brief Method invokes when Page is selected.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        mPageSelected = true;
        mVehicleSettingsPresenter.updateSettingDisplayStatus(VehicleHmiConstants
                .SettingScreenDisplay.ACTIVE_SCREEN);
        ExternalInputKeyServiceInterfaceManager.getInstance()
                .setPageSelected(VsmServiceInterfaceConstants.TabId.SETTINGS_TAB_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Method invokes when Page is unselected.
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        mPageSelected = false;
        mVehicleSettingsPresenter.updateSettingDisplayStatus(VehicleHmiConstants
                .SettingScreenDisplay.NOT_ACTIVE_SCREEN);
        TraceLog.exitLog();
    }

    /**
     * @param extra : int extra value.
     * @brief Method to change the view to VehicleSettingsDetailFragment.
     */
    @Override
    public void updateSettingsDetailsView(int extra, boolean setPosition) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "updateSettingsDetailsView extra : "
                + extra + " setPosition : "
                + setPosition + " getMovedOtherApps : "
                + mData.getMovedOtherApps());
        if (!mData.getMovedOtherApps()) {
            Bundle bundle = new Bundle();
            bundle.putInt(VehicleHmiConstants.EXTRA_SELECT_CLOCK_SETTINGS, extra);
            bundle.putBoolean(VehicleHmiConstants.EXTRA_SET_DETAIL_PAGE_POSITION, setPosition);
            FragmentManager fragmentManager = getFragmentManager();
            if (fragmentManager != null) {
                Fragment fragment = new VehicleSettingsDetailsFragment();
                fragment.setArguments(bundle);
                FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.addToBackStack(null);
                fragmentTransaction.replace(R.id.fragment_settings_container, fragment)
                        .commitAllowingStateLoss();
                mData.setmIsClockSettingsSelected(false);
            } else {
                mData.setmIsClockSettingsSelected(true);
            }
            if (mPageSelected) {
                hideViewPagerTab(true);
            }
        } else {
            mData.setmIsMovedOtherApps(false);
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "Navigate from other apps");
        }
        TraceLog.exitLog();
    }

    /**
     * @param extra : int extra value.
     * @brief Method to change the view to VehicleSettingsDetailFragment.
     */
    @Override
    public void updateSettingsContainerView(int extra, boolean setPosition) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "updateSettingsContainerView extra : "
                + extra + " setPosition : "
                + setPosition + " getMovedOtherApps : "
                + mData.getMovedOtherApps());
        if (!mData.getMovedOtherApps()) {
            mData.setmIsFromSettingsContainer(false);
            Bundle bundle = new Bundle();
            bundle.putInt(VehicleHmiConstants.EXTRA_SELECT_CLOCK_SETTINGS, extra);
            bundle.putBoolean(VehicleHmiConstants.EXTRA_SET_DETAIL_PAGE_POSITION, setPosition);
            bundle.putBoolean(VehicleHmiConstants.EXTRA_CALLED_FROM, VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
            Fragment fragment = getFragmentManager().findFragmentById(R.id
                    .fragment_settings_container);
            if (fragment instanceof VehicleSettingsContainerFragment) {
                if (mData.getmIsClockSettingsSelected()) {
                    mData.setmIsClockSettingsSelected(false);
                    fragment.setArguments(bundle);
                }
                IVehicleSettingsListView vehicleSettingsListView = (IVehicleSettingsListView) fragment;
                vehicleSettingsListView.loadSettingsDetails(extra, setPosition);
            }
            if (mPageSelected) {
                hideViewPagerTab(true);
            }
        } else {
            mData.setmIsMovedOtherApps(false);
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "Navigate from other apps");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to change the view to VehicleSettingsListFragment.
     */
    @Override
    public void updateSettingsListView() {
        TraceLog.entryLog();
        int screenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "updateSettingsListView right screenSize : "
                + screenSize + " getMovedOtherApps : " + mData.getMovedOtherApps());
        if (!mData.getMovedOtherApps()) {
            if (screenSize == CommonControlConstants.ScreenSize
                    .EIGHT_POINT_FOUR || screenSize == CommonControlConstants.ScreenSize
                    .TEN_POINT_ONE || screenSize == CommonControlConstants.ScreenSize
                    .TEN_POINT_TWO_FIVE_INCH) {
                FragmentManager fragmentManager = getFragmentManager();
                Fragment containerFragment = null;
                Fragment mainFragment = null;
                if (fragmentManager != null) {
                    containerFragment = fragmentManager.findFragmentById(R.id
                            .fragment_settings_container);
                }
                if (getActivity() != null) {
                    mainFragment = Objects.requireNonNull(getActivity()).getSupportFragmentManager()
                            .findFragmentByTag(VehicleMainFragment.class.getSimpleName());
                } else {
                    TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "updateSettingsListView "
                            + "getActivity is null");
                }

                if (fragmentManager != null
                        && (!(containerFragment instanceof VehicleSettingsContainerFragment
                        && mainFragment instanceof VehicleMainFragment
                        && Data.getInstance().getmIsRearCameraOpened()))) {
                    if (containerFragment instanceof VehicleSettingsContainerFragment) {
                        IVehicleSettingsContainerView vehicleSettingsListView
                                = (IVehicleSettingsContainerView) containerFragment;
                        vehicleSettingsListView.cleanMemberVariableReferences();
                    }
                    Fragment fragment = new VehicleSettingsContainerFragment();
                    FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
                    if (mData.getmIsClockSettingsSelected()) {
                        mData.setmIsClockSettingsSelected(false);
                        Bundle bundle = new Bundle();
                        bundle.putInt(VehicleHmiConstants.EXTRA_SELECT_CLOCK_SETTINGS, VehicleHmiConstants
                                .SettingDetailExtra.CLOCK_AND_DATE_SETTING);
                        bundle.putBoolean(VehicleHmiConstants.EXTRA_SET_DETAIL_PAGE_POSITION,
                            VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                        bundle.putBoolean(VehicleHmiConstants.EXTRA_CALLED_FROM,
                            VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                        fragment.setArguments(bundle);
                    }
                    fragmentTransaction.addToBackStack("VehicleSettingsContainerFragment");
                    fragmentTransaction.replace(R.id.fragment_settings_container, fragment)
                            .commitAllowingStateLoss();
                } else {
                    Data.getInstance().setmIsRearCameraOpened(false);
                }
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "updateSettingsListView right screenSize : "
                        + screenSize);
                FragmentManager fragmentManager = getFragmentManager();
                if (fragmentManager != null) {
                    Fragment fragment = new VehicleSettingsListFragment();
                    FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
                    fragmentTransaction.addToBackStack(null);
                    fragmentTransaction.replace(R.id.fragment_settings_container, fragment)
                            .commitAllowingStateLoss();
                }
                if (mPageSelected) {
                    hideViewPagerTab(true);
                }
            }
            holdTillTransaction();
        } else {
            mData.setmIsMovedOtherApps(false);
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "Navigate from other apps");
        }
        TraceLog.exitLog();
    }

    @Override
    public void updateSettingsDetailsViewForIntent(int extra, boolean setPosition) {
        TraceLog.entryLog();
        mData.setLanguageUpdated(false);
        Bundle bundle = new Bundle();
        bundle.putInt(VehicleHmiConstants.EXTRA_SELECT_CLOCK_SETTINGS, extra);
        bundle.putBoolean(VehicleHmiConstants.EXTRA_SET_DETAIL_PAGE_POSITION, setPosition);
        bundle.putBoolean(VehicleHmiConstants.EXTRA_CALLED_FROM, setPosition);

        FragmentManager fragmentManager = getFragmentManager();
        Fragment containerFragment = null;
        if (fragmentManager != null) {
            containerFragment = fragmentManager.findFragmentById(R.id
                    .fragment_settings_container);
        }
        if (containerFragment instanceof VehicleSettingsContainerFragment) {
            IVehicleSettingsContainerView vehicleSettingsListView
                    = (IVehicleSettingsContainerView) containerFragment;
            vehicleSettingsListView.cleanMemberVariableReferences();
        }

        if (fragmentManager != null) {
            Fragment fragment = new VehicleSettingsContainerFragment();
            fragment.setArguments(bundle);
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.replace(R.id.fragment_settings_container, fragment)
                    .commitAllowingStateLoss();
        }
        if (mPageSelected) {
            hideViewPagerTab(true);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update the Balance fade view.
     */
    @Override
    public void updateBalanceFadeView() {
        TraceLog.entryLog();
        int screenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();

        if (screenSize == CommonControlConstants.ScreenSize
                .TEN_POINT_ONE_P) {
            Fragment fragment = getFragmentManager().findFragmentById(R.id
                    .fragment_settings_container);
            if (fragment instanceof AudioSettingsPortriatContainerFragment) {
                IAudioSettingsView iAudioSettingsView = (IAudioSettingsView) fragment;
                iAudioSettingsView.updateBalanceFadeView();
            }
        } else if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || screenSize == CommonControlConstants.ScreenSize
                .TEN_POINT_TWO_FIVE_INCH) {
            Fragment fragment = getFragmentManager().findFragmentById(R.id
                    .fragment_settings_container);
            if (fragment instanceof VehicleSettingsContainerFragment) {
                IVehicleSettingsContainerView vehicleSettingsListView = (IVehicleSettingsContainerView) fragment;
                vehicleSettingsListView.updateAudioSettingsView(VsmServiceInterfaceConstants.Kind.BALANCE_FADE);
            }
        } else {
            Fragment fragment = new BalanceFadeSettingsFragment();
            FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.replace(R.id.fragment_settings_container, fragment)
                    .commitAllowingStateLoss();
            holdTillTransaction();
            mFrameLayout.setVisibility(View.GONE);
            hideViewPagerTab(false);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update the Equalizer view.
     */
    @Override
    public void updateEqualizerView() {
        TraceLog.entryLog();
        int screenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        if (screenSize == CommonControlConstants.ScreenSize
                .TEN_POINT_ONE_P) {
            Fragment fragment = getFragmentManager().findFragmentById(R.id
                    .fragment_settings_container);
            if (fragment instanceof AudioSettingsPortriatContainerFragment) {
                IAudioSettingsView iAudioSettingsView = (IAudioSettingsView) fragment;
                iAudioSettingsView.updateEqualizerView();
            }
        } else if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            Fragment fragment = getFragmentManager().findFragmentById(R.id
                    .fragment_settings_container);
            if (fragment instanceof VehicleSettingsContainerFragment) {
                IVehicleSettingsContainerView vehicleSettingsListView = (IVehicleSettingsContainerView) fragment;
                vehicleSettingsListView.updateAudioSettingsView(VsmServiceInterfaceConstants.Kind
                        .EQUALIZER);
            }
        } else {
            Fragment fragment = new EqualizerSettingsFragment();
            FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.replace(R.id.fragment_settings_container, fragment)
                    .commitAllowingStateLoss();
            holdTillTransaction();
            mFrameLayout.setVisibility(View.GONE);
            hideViewPagerTab(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to change the view to Speed Adjusted Volume.
     */
    @Override
    public void updateSpeedAdjustedVolumeView() {
        TraceLog.entryLog();
        int screenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        if (screenSize == CommonControlConstants.ScreenSize
                .TEN_POINT_ONE_P) {
            Fragment fragment = getFragmentManager().findFragmentById(R.id
                    .fragment_settings_container);
            if (fragment instanceof AudioSettingsPortriatContainerFragment) {
                IAudioSettingsView iAudioSettingsView = (IAudioSettingsView) fragment;
                iAudioSettingsView.updateSpeedAdjustedVolumeView();
            }
        } else if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            Fragment fragment = getFragmentManager().findFragmentById(R.id
                    .fragment_settings_container);
            if (fragment instanceof VehicleSettingsContainerFragment) {
                IVehicleSettingsContainerView vehicleSettingsListView = (IVehicleSettingsContainerView) fragment;
                vehicleSettingsListView.updateAudioSettingsView(VsmServiceInterfaceConstants.Kind
                        .SPEED_ADJUSTED_VOLUME);
            }
        } else {
            Fragment fragment = new SpeedAdjustedVolFragment();
            FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.replace(R.id.fragment_settings_container, fragment)
                    .commitAllowingStateLoss();
            holdTillTransaction();
            mFrameLayout.setVisibility(View.GONE);
            hideViewPagerTab(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update the Surround sound view.
     */
    @Override
    public void updateSurroundSoundView() {
        TraceLog.entryLog();
        int screenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        if (screenSize == CommonControlConstants.ScreenSize
                .TEN_POINT_ONE_P) {
            Fragment fragment = getFragmentManager().findFragmentById(R.id
                    .fragment_settings_container);
            if (fragment instanceof AudioSettingsPortriatContainerFragment) {
                IAudioSettingsView iAudioSettingsView = (IAudioSettingsView) fragment;
                iAudioSettingsView.updateSurroundSoundView();
            }
        } else if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            Fragment fragment = getFragmentManager().findFragmentById(R.id
                    .fragment_settings_container);
            if (fragment instanceof VehicleSettingsContainerFragment) {
                IVehicleSettingsContainerView vehicleSettingsListView = (IVehicleSettingsContainerView) fragment;
                vehicleSettingsListView.updateAudioSettingsView(VsmServiceInterfaceConstants.Kind
                        .SURROUND_SOUND);
            }
        } else {
            Fragment fragment = new SurroundSoundFragment();
            FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.replace(R.id.fragment_settings_container, fragment)
                    .commitAllowingStateLoss();
            holdTillTransaction();
            mFrameLayout.setVisibility(View.GONE);
            hideViewPagerTab(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update the Loudness view.
     */
    @Override
    public void updateLoudnessView() {
        TraceLog.entryLog();
        int screenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        if (screenSize == CommonControlConstants.ScreenSize
                .TEN_POINT_ONE_P) {
            Fragment fragment = getFragmentManager().findFragmentById(R.id
                    .fragment_settings_container);
            if (fragment instanceof AudioSettingsPortriatContainerFragment) {
                IAudioSettingsView iAudioSettingsView = (IAudioSettingsView) fragment;
                iAudioSettingsView.updateLoudnessView();
            }
        } else if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            Fragment fragment = getFragmentManager().findFragmentById(R.id
                    .fragment_settings_container);
            if (fragment instanceof VehicleSettingsContainerFragment) {
                IVehicleSettingsContainerView vehicleSettingsListView = (IVehicleSettingsContainerView) fragment;
                vehicleSettingsListView.updateAudioSettingsView(VsmServiceInterfaceConstants.Kind
                        .LOUDNESS);
            }
        } else {
            Fragment fragment = new LoudnessFragment();
            FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.replace(R.id.fragment_settings_container, fragment)
                    .commitAllowingStateLoss();
            holdTillTransaction();
            mFrameLayout.setVisibility(View.GONE);
            hideViewPagerTab(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update the Aux Volume Offset view.
     */
    @Override
    public void updateAuxVolumeOffsetView() {
        TraceLog.entryLog();
        int screenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        if (screenSize == CommonControlConstants.ScreenSize
                .TEN_POINT_ONE_P) {
            Fragment fragment = getFragmentManager().findFragmentById(R.id
                    .fragment_settings_container);
            if (fragment instanceof AudioSettingsPortriatContainerFragment) {
                IAudioSettingsView iAudioSettingsView = (IAudioSettingsView) fragment;
                iAudioSettingsView.updateAuxVolumeOffsetView();
            }
        } else if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            Fragment fragment = getFragmentManager().findFragmentById(R.id
                    .fragment_settings_container);
            if (fragment instanceof VehicleSettingsContainerFragment) {
                IVehicleSettingsContainerView vehicleSettingsListView = (IVehicleSettingsContainerView) fragment;
                vehicleSettingsListView.updateAudioSettingsView(VsmServiceInterfaceConstants.Kind
                        .AUX_VOLUME_OFFSET);
            }
        } else {
            Fragment fragment = new AuxVolumeOffsetSettingsFragment();
            FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.replace(R.id.fragment_settings_container, fragment)
                    .commitAllowingStateLoss();
            holdTillTransaction();
            mFrameLayout.setVisibility(View.GONE);
            hideViewPagerTab(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update the AutoPlay view.
     */
    @Override
    public void updateAutoPlayView() {
        TraceLog.entryLog();
        int screenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        if (screenSize == CommonControlConstants.ScreenSize
                .TEN_POINT_ONE_P) {
            Fragment fragment = getFragmentManager().findFragmentById(R.id
                    .fragment_settings_container);
            if (fragment instanceof AudioSettingsPortriatContainerFragment) {
                IAudioSettingsView iAudioSettingsView = (IAudioSettingsView) fragment;
                iAudioSettingsView.updateAutoPlayView();
            }
        } else if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            Fragment fragment = getFragmentManager().findFragmentById(R.id
                    .fragment_settings_container);
            if (fragment instanceof VehicleSettingsContainerFragment) {
                IVehicleSettingsContainerView vehicleSettingsListView = (IVehicleSettingsContainerView) fragment;
                vehicleSettingsListView.updateAudioSettingsView(VsmServiceInterfaceConstants.Kind
                        .AUTO_PLAY);
            }
        } else {
            Fragment fragment = new AutoPlayFragment();
            FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.replace(R.id.fragment_settings_container, fragment)
                    .commitAllowingStateLoss();
            holdTillTransaction();
            mFrameLayout.setVisibility(View.GONE);
            hideViewPagerTab(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update the Auto on Radio view.
     */
    @Override
    public void updateAutoOnRadioView() {
        TraceLog.entryLog();
        int screenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        if (screenSize == CommonControlConstants.ScreenSize
                .TEN_POINT_ONE_P) {
            Fragment fragment = getFragmentManager().findFragmentById(R.id
                    .fragment_settings_container);
            if (fragment instanceof AudioSettingsPortriatContainerFragment) {
                IAudioSettingsView iAudioSettingsView = (IAudioSettingsView) fragment;
                iAudioSettingsView.updateAutoOnRadioView();
            }
        } else if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            Fragment fragment = getFragmentManager().findFragmentById(R.id
                    .fragment_settings_container);
            if (fragment instanceof VehicleSettingsContainerFragment) {
                IVehicleSettingsContainerView vehicleSettingsListView = (IVehicleSettingsContainerView) fragment;
                vehicleSettingsListView.updateAudioSettingsView(VsmServiceInterfaceConstants.Kind
                        .AUTO_ON_RADIO);
            }
        } else {
            Fragment fragment = new AutoRadioOnFragment();
            FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.replace(R.id.fragment_settings_container, fragment)
                    .commitAllowingStateLoss();
            holdTillTransaction();
            mFrameLayout.setVisibility(View.GONE);
            hideViewPagerTab(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update the Radio Off With Door view.
     */
    @Override
    public void updateRadioOffWithDoorView() {
        TraceLog.entryLog();
        int screenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        if (screenSize == CommonControlConstants.ScreenSize
                .TEN_POINT_ONE_P) {
            Fragment fragment = getFragmentManager().findFragmentById(R.id
                    .fragment_settings_container);
            if (fragment instanceof AudioSettingsPortriatContainerFragment) {
                IAudioSettingsView iAudioSettingsView = (IAudioSettingsView) fragment;
                iAudioSettingsView.updateRadioOffWithDoorView();
            }
        } else if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            Fragment fragment = getFragmentManager().findFragmentById(R.id
                    .fragment_settings_container);
            if (fragment instanceof VehicleSettingsContainerFragment) {
                IVehicleSettingsContainerView vehicleSettingsListView = (IVehicleSettingsContainerView) fragment;
                vehicleSettingsListView.updateAudioSettingsView(VsmServiceInterfaceConstants.Kind
                        .RADIO_OFF_WITH_DOOR);
            }
        } else {
            Fragment fragment = new RadioOffWithDoorFragment();
            FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.replace(R.id.fragment_settings_container, fragment)
                    .commitAllowingStateLoss();
            holdTillTransaction();
            mFrameLayout.setVisibility(View.GONE);
            hideViewPagerTab(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update the Volume Adjustment view.
     */
    @Override
    public void updateVolumeAdjustmentView() {
        TraceLog.entryLog();
        int screenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        if (screenSize == CommonControlConstants.ScreenSize
                .TEN_POINT_ONE_P) {
            Fragment fragment = getFragmentManager().findFragmentById(R.id
                    .fragment_settings_container);
            if (fragment instanceof AudioSettingsPortriatContainerFragment) {
                IAudioSettingsView iAudioSettingsView = (IAudioSettingsView) fragment;
                iAudioSettingsView.updateVolumeAdjustmentView();
            }
        } else if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            Fragment fragment = getFragmentManager().findFragmentById(R.id
                    .fragment_settings_container);
            if (fragment instanceof VehicleSettingsContainerFragment) {
                IVehicleSettingsContainerView vehicleSettingsListView = (IVehicleSettingsContainerView) fragment;
                vehicleSettingsListView.updateAudioSettingsView(VsmServiceInterfaceConstants.Kind
                        .VOLUME_ADJUSTMENT);
            }
        } else {
            Fragment fragment = new VolumeAdjustmentFragment();
            FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.replace(R.id.fragment_settings_container, fragment)
                    .commitAllowingStateLoss();
            holdTillTransaction();
            mFrameLayout.setVisibility(View.GONE);
            hideViewPagerTab(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update the Third Party License view.
     */
    @Override
    public void updateThirdPartyLicenseView() {
        TraceLog.entryLog();

        Fragment fragment = getFragmentManager().findFragmentById(R.id
                .fragment_settings_container);
        if (fragment instanceof VehicleSettingsContainerFragment) {
            IVehicleSettingsContainerView vehicleSettingsListView = (IVehicleSettingsContainerView) fragment;
            vehicleSettingsListView.updateThirdPartyLicenseView();
        } else {
            Fragment thirdPartyLicenseFragment = new ThirdPartyLicenseFragment();
            FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.replace(R.id.fragment_settings_container, thirdPartyLicenseFragment)
                    .commitAllowingStateLoss();
            hideViewPagerTab(false);
        }
        TraceLog.exitLog();
    }

    @Override
    public void updateSystemWebViewLicenseView() {
        TraceLog.entryLog();

        Fragment fragment = getFragmentManager().findFragmentById(R.id
                .fragment_settings_container);
        if (fragment instanceof VehicleSettingsContainerFragment) {
            IVehicleSettingsContainerView vehicleSettingsListView = (IVehicleSettingsContainerView) fragment;
            vehicleSettingsListView.updateSystemWebViewLicenseView();
        } else {
            Fragment systemWebViewFragment = new SystemWebViewLicenseFragment();
            FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.replace(R.id.fragment_settings_container, systemWebViewFragment)
                    .commitAllowingStateLoss();
            hideViewPagerTab(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update the Third Party License view.
     */
    @Override
    public void updateTrustedCredentialsView() {
        TraceLog.entryLog();
        Fragment fragment = getFragmentManager().findFragmentById(R.id
                .fragment_settings_container);
        if (fragment instanceof VehicleSettingsContainerFragment) {
            IVehicleSettingsContainerView vehicleSettingsListView = (IVehicleSettingsContainerView) fragment;
            vehicleSettingsListView.updateTrustedCredentialsView();
        } else {
            Fragment trustedCredentialsFragment = new TrustedCredentialsFragment();
            FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.replace(R.id.fragment_settings_container, trustedCredentialsFragment)
                    .commitAllowingStateLoss();
            hideViewPagerTab(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update the Encrypt Device view.
     */
    @Override
    public void updateEncryptDeviceView() {

        TraceLog.entryLog();
        Fragment fragment = new EncryptDeviceFragment();
        FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.replace(R.id.fragment_settings_container, fragment)
                .commitAllowingStateLoss();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to invoke onResume fragment.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSF onresume");
        mFrameLayout.setVisibility(View.VISIBLE);
        mVehicleSettingsPresenter.startObserver();
        if (mPageSelected) {
            mVehicleSettingsPresenter.updateSettingDisplayStatus(VehicleHmiConstants
                    .SettingScreenDisplay.ACTIVE_SCREEN);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to invoke onPause fragment.
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSF-onPause");
        mFrameLayout.setVisibility(View.INVISIBLE);
        mVehicleSettingsPresenter.stopObserver();
        mVehicleSettingsPresenter.updateSettingDisplayStatus(VehicleHmiConstants
                .SettingScreenDisplay.NOT_ACTIVE_SCREEN);
        super.onPause();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update last mode.
     */
    public void updateToLastMode() {
        mVehicleSettingsPresenter.resetToMainList();

        mData.setmVehicleSettingListTop(VehicleHmiConstants.INITIAL_RECYCLERVIEW_TOP);
        mData.setmVehicleSettingListIndex(VehicleHmiConstants.ZERO_INDEX);
        mData.setmVehicleSettingListPickedPosition(VehicleHmiConstants.ZERO_INDEX);
        mVehicleSettingsPresenter.loadSettingsListView();
    }

    /**
     * @brief Method to load Clock and Date setting.
     */
    public void loadClockAndDateSetting() {
        TraceLog.entryLog();
        mData.setmVehicleSettingListTop(VehicleHmiConstants.INITIAL_RECYCLERVIEW_TOP);
        mData.setmVehicleSettingListIndex(VehicleHmiConstants.ZERO_INDEX);
        mData.setmVehicleSettingListPickedPosition(VehicleHmiConstants.ZERO_INDEX);
        mVehicleSettingsPresenter.loadDateSettingsView();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load my profile detail setting.
     */
    public void loadMyProfileSetting() {
        TraceLog.entryLog();
        mData.setmVehicleSettingListTop(VehicleHmiConstants.INITIAL_RECYCLERVIEW_TOP);
        mData.setmVehicleSettingListIndex(VehicleHmiConstants.ZERO_INDEX);
        mData.setmVehicleSettingListPickedPosition(VehicleHmiConstants.ZERO_INDEX);
        mVehicleSettingsPresenter.loadMyProfileSettingView();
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
        mVehicleSettingsPresenter.loadNotificationSettingView();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to invoke onDestroy fragment.
     */
    @Override
    public void onDestroy() {
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSF-onDestroy");
        mVehicleSettingsPresenter = null;
        mHandler = null;
        mLayoutVisibilityHandler = null;
        mLoggerInstance = null;
        mData = null;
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
        if (getActivity() != null) {
            Fragment fragment = getActivity().getSupportFragmentManager()
                    .findFragmentByTag(VehicleMainFragment.class.getSimpleName());
            if (fragment instanceof VehicleMainFragment) {
                ((VehicleMainFragment) fragment).showHideMediaTab(showHide);
            }
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "getActivity is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to visibility of the layout
     */
    private void holdTillTransaction() {
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSF holdTillTransaction");
        mHandler.postDelayed(() -> {
            if (mFrameLayout != null) {
                mFrameLayout.setVisibility(View.VISIBLE);
            }
        }, 300);
    }

    /**
     * @brief Method to load previous Mode.
     */
    public void updateToPreviousMode() {
        mVehicleSettingsPresenter.updateToPreviousMode();
    }

    /**
     * @brief : Method to load Audio settings container
     */
    @Override
    public void updateAudioSettingsView() {
        TraceLog.entryLog();
        Fragment fragment;
        int screenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        if (screenSize
                == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            fragment = new AudioSettingsPortriatContainerFragment();
        } else {
            fragment = new AudioSettingsContainerFragment();
        }
        FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.replace(R.id.fragment_settings_container, fragment)
                .commitAllowingStateLoss();
        hideViewPagerTab(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to hide info popup
     */
    public void hidePopup() {
        TraceLog.entryLog();
        int screenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        if (screenSize == CommonControlConstants.ScreenSize
                .EIGHT_POINT_FOUR || screenSize == CommonControlConstants.ScreenSize
                .TEN_POINT_ONE || screenSize == CommonControlConstants.ScreenSize
                .TEN_POINT_TWO_FIVE_INCH) {
            FragmentManager fragmentManager = getFragmentManager();
            Fragment containerFragment = null;
            if (fragmentManager != null) {
                containerFragment = fragmentManager.findFragmentById(R.id
                        .fragment_settings_container);

                if (containerFragment != null && containerFragment instanceof VehicleSettingsContainerFragment) {
                    ((VehicleSettingsContainerFragment) containerFragment).hidePopup();
                } else {
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_VSF_CONTAINER_FRAGMENT_NULL);
                }
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_VSF_FRAGMENT_MANAGER_NULL);
            }
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_VSF_SCREEN_SIZE, screenSize);
        }
    }


    /**
     * @brief Method to cancel clock Handler
     */
    public void cancelClockHandler() {
        TraceLog.entryLog();
        int screenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        if (screenSize == CommonControlConstants.ScreenSize
                .EIGHT_POINT_FOUR || screenSize == CommonControlConstants.ScreenSize
                .TEN_POINT_ONE || screenSize == CommonControlConstants.ScreenSize
                .TEN_POINT_TWO_FIVE_INCH) {
            FragmentManager fragmentManager = getFragmentManager();
            Fragment containerFragment = null;
            if (fragmentManager != null) {
                containerFragment = fragmentManager.findFragmentById(R.id
                        .fragment_settings_container);

                if (containerFragment != null && containerFragment instanceof VehicleSettingsContainerFragment) {
                    ((VehicleSettingsContainerFragment) containerFragment).cancelClockHandler();
                } else {
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_VSF_CONTAINER_FRAGMENT_NULL);
                }
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_VSF_FRAGMENT_MANAGER_NULL);
            }
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_VSF_SCREEN_SIZE, screenSize);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This Class provides implementation details of VehicleMainFragmentHandler class.
     */
    private static class VehicleSettingsFragmentHandler extends Handler {

    }

}
