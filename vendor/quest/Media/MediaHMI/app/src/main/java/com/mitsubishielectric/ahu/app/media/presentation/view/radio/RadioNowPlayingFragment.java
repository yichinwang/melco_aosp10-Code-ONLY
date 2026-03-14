/**
 * @file        RadioNowPlayingFragment.java
 * @brief       This file contains the implementation of radio now playing view
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IPlayingPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.PlayingPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.FavoriteBarFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.IPlayingView;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.PlayingFragment;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief   Implementation for RadioNowPlayingFragment class.
 *          This class contains the implementations for radio now playing view
 */
public class RadioNowPlayingFragment extends MediaBaseFragment implements IPlayingView, IBasePager {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * Constant to store message for currentSourceStatus is null
     */
    private static final String LOG_CONSTANT_SOURCE_STATUS_NULL = "currentSourceStatus is null ";

    /**
     * Constant to store message for activeSourceType
     */
    private static final String LOG_CONSTANT_ACTIVE_SOURCE_TYPE = "activeSourceType : ";

    /**
     * Constant to store message for Fragment is not attached
     */
    private static final String LOG_CONSTANT_FRAGMENT_NOT_ATTACHED = "Fragment is not attached";

    /**
     * variable to hold mixed preset fragment
     */
    MixedPresetFragment mMixedPresetFragment;

    /**
     * variable to hold object of RadioMetadataAndPlaybackControlFragment
     */
    RadioMetadataAndPlaybackControlFragment mRadioMetadataAndPlaybackControlFragment;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Variable to hold favorite sources
     */
    private LinearLayout mFavoriteBarContainer;

    /**
     * Variable to hold preset items
     */
    private FrameLayout mPresetContainer;

    /**
     * Variable to store MediaBasePresenter instance.
     */
    private IPlayingPresenter mPlayingPresenter;

    /**
     * Variable to store screen resolution for 10.1P screen
     */
    private boolean mScreenDensityTpoP = false;

    /**
     * Variable to store previous source state info.
     */
    private int mPreviousSource = MediaConstants.ITEM_INVALID;

    /**
     * @brief Constructor of radio now playing fragment
     */
    public RadioNowPlayingFragment() {
        mPlayingPresenter = new PlayingPresenterImpl(this);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                PlayingFragment.class.getSimpleName());
        initBaseFragment(mPlayingPresenter);
    }

    /**
     * @brief Fragment life cycle method onCreateView
     * @param inflater : object of LayoutInflater
     * @param container : object of ViewGroup
     * @param savedInstanceState : object of Bundle
     * @return View : view object
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_radio_now_playing, container, false);
        mScreenDensityTpoP = ScreenResolution.getInstance(view.getContext()).getScreenSize()
                == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P;
        mFavoriteBarContainer = view.findViewById(R.id.linear_layout_favorite_container);
        int favoriteVisibility = mPlayingPresenter.getFavoriteBarVisibility() ? View.VISIBLE : View.INVISIBLE;
        mFavoriteBarContainer.setVisibility(favoriteVisibility);
        if (!mScreenDensityTpoP) {
            mPresetContainer = view.findViewById(R.id.frame_layout_presets_container);
            mPresetContainer.setVisibility(View.VISIBLE);
        }
        // Update playing view .
        updateView();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Fragment Lifecycle method onDestroyView.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mFragmentLog.logOnDestroyView();
        mFavoriteBarContainer = null;
        mMixedPresetFragment = null;
        mRadioMetadataAndPlaybackControlFragment = null;
        TraceLog.log(Log.INFO, TAG, "onDestroyView");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_DESTROY);
    }

    /**
     * @brief Fragment Lifecycle method onPause.
     */
    @Override
    public void onPause() {
        super.onPause();
        mFragmentLog.logOnPause();
    }

    /**
     * @brief Android lifecycle function onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mFragmentLog.logOnDestroy();
        TraceLog.log(Log.INFO, TAG, "onDestroy");
    }

    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be called when a page in the view pager start swiping.
     */
    @Override
    public void onPageSwipeInitiated() {
        TraceLog.entryLog();
        if (mRadioMetadataAndPlaybackControlFragment != null) {
            mRadioMetadataAndPlaybackControlFragment. onPageSwipeInitiated();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Playing page selected
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mMixedPresetFragment != null) {
                mMixedPresetFragment.onPageSelected();
            }
            if (mRadioMetadataAndPlaybackControlFragment != null) {
                mRadioMetadataAndPlaybackControlFragment. onPageSelected();
            }
        } else {
            TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_FRAGMENT_NOT_ATTACHED);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_NOT_ATTACHED_ON_PAGE_SELECTED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when a page is selected.
     * @param position : Position of the selected page.
     */
    public void onPageSelected(int position) {
        TraceLog.entryLog();
        if (isAdded()) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_PAGE_SELECTED);
            if (mRadioMetadataAndPlaybackControlFragment != null) {
                mRadioMetadataAndPlaybackControlFragment.onPageSelected(position);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_FRAGMENT_NOT_ATTACHED);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_NOT_ATTACHED_ON_PAGE_SELECTED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Playing page unselected
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        if (isAdded()) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_PAGE_UNSELECTED);
            if (mRadioMetadataAndPlaybackControlFragment != null) {
                mRadioMetadataAndPlaybackControlFragment.onPageUnSelected();
            }
            if (mMixedPresetFragment != null) {
                mMixedPresetFragment.onPageUnSelected();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify source change
     * @param sourceStateInfo : Source state info
     */
    @Override
    public void onNotifySourceStateChange(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (sourceStateInfo != null) {
                int activeSourceType = sourceStateInfo.getSourceType();
                TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_ACTIVE_SOURCE_TYPE + activeSourceType);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_NOTIFY_SRC_STATE_CHNG_ACTIVE_SRC_TYPE,
                        activeSourceType);

            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "PlayingFragment onNotifySourceStateChange sourceStateInfo");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_FRAGMENT_NOT_ATTACHED);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_NOT_ATTACHED_ON_NOTIFY_SRC_STATE_CHNG);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify source change from radio service
     * @param sourceStateInfo : Object of SourceStateInfo class
     */
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (sourceStateInfo != null) {
                int activeSourceType = sourceStateInfo.getSourceType();
                TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_ACTIVE_SOURCE_TYPE + activeSourceType);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_WAVE_BAND_CHNGD_ACTIVE_SRC_TYPE,
                        activeSourceType);
                if (!MediaUtils.isMediaSource(sourceStateInfo.getSourceType())) {
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_LOAD_PLAYING_FRAGMENT, activeSourceType);
                    loadRadioNowPlayingFragment(activeSourceType);
                    mPreviousSource = sourceStateInfo.getSourceType();
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "PlayingFragment onWaveBandChanged sourceStateInfo");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_FRAGMENT_NOT_ATTACHED);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_NOT_ATTACHED_ON_WAVE_BAND_CHNGD);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of preset button pressed.
     * @param index : Highlight index of preset.
     * @param stationIdInfo : StationIdInfo of the selected preset.
     * @param presetKey : Preset key of the selected preset.
     * @param band : Band of the selected preset.
     */
    @Override
    public void onPresetButtonPressed(int index, StationIdInfo stationIdInfo, int presetKey, int band) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_HMI_PLAYING_FRAG_PRESET_TUNED_BAND, band);
        if (stationIdInfo != null && SiriusxmConstants.BandType.BAND_SIRIUS != band) {
            TraceLog.log(Log.INFO, TAG, "Index : " + index);
            mLogUtility.info(MediaHmiLogIds.RADIO_HMI_PLAYING_FRAG_PRESET_TUNED_INDEX, index);
            SourceStateInfo sourceState = mPlayingPresenter.getCurrentSourceState();
            if (sourceState != null) {
                int currentSource = sourceState.getSourceType();
                if (stationIdInfo.getBand() != RadioConstants.INVALID_VALUE) {
                    if (currentSource != stationIdInfo.getBand()) {
                        mPlayingPresenter.switchSource(stationIdInfo.getBand());
                    }
                    mPlayingPresenter.requestRadioMuteState();
                    int result = mPlayingPresenter.tunePreset(index, stationIdInfo);
                    if (result == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {
                        mPlayingPresenter.setHighlightedIndex(index);
                    }
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to change the screen from Sirius to Radio when tune is completed.
     * @param stationInfo  : Object of StationInfo.
     */
    @Override
    public void onTuneComplete(StationInfo stationInfo) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_TUNE_COMPLETE_SERVICE_LINK_ENTRY);
        if (isAdded()) {
            if (stationInfo != null) {
                int activeSourceType = stationInfo.getBandMode();
                TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_ACTIVE_SOURCE_TYPE + activeSourceType);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_WAVE_BAND_CHNGD_ACTIVE_SRC_TYPE,
                        activeSourceType);
                mLogUtility.info(DabHmiLogIds.DAB_TUNE_COMPLETE_SERVICE_LINK_STATUS,
                        stationInfo.isServiceLink());
                if (!MediaUtils.isMediaSource(stationInfo.getBandMode())) {
                    SourceStateInfo sourceState = mPlayingPresenter.getCurrentSourceState();
                    TraceLog.log(Log.INFO, TAG, "onTuneComplete : stationInfo.getBandMode() : " + stationInfo
                            .getBandMode() + " mPreviousSource : " + mPreviousSource);
                    if (!stationInfo.isServiceLink() && mPreviousSource != stationInfo.getBandMode()) {
                        loadRadioNowPlayingFragment(activeSourceType);
                        mPreviousSource = sourceState.getSourceType();
                    }
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "PlayingFragment onWaveBandChanged sourceStateInfo");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_FRAGMENT_NOT_ATTACHED);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_NOT_ATTACHED_ON_WAVE_BAND_CHNGD);
        }
    }

    /**
     * @brief Method to update playing view
     */
    public void updateView() {
        TraceLog.entryLog();
        if (isAdded()) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ADDED_UPDATE_VIEW);
            updateRadioNowPlayingFragment();
            loadFavoriteFragment();
        } else {
            TraceLog.log(Log.INFO, TAG, "PlayingFragment updateView is not updated");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_IS_NOT_ADDED_UPDATE_VIEW);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show/hide favorites bar
     * @param showHideFavBar : Flag to show/hide favorites bar
     */
    public void showHideFavoritesBar(boolean showHideFavBar) {
        TraceLog.entryLog();
        if (isAdded() && mFavoriteBarContainer != null) {
            TraceLog.log(Log.INFO, TAG, "showHideFavBar :" + showHideFavBar);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_SHOW_HIDE_FAV_BAR, showHideFavBar);
            int visibility = View.INVISIBLE;
            if (showHideFavBar) {
                visibility = View.VISIBLE;
            }
            mFavoriteBarContainer.setVisibility(visibility);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method is used to load PlayingFragment based on the current source type
     * @param sourceType : source type
     */
    private void loadRadioNowPlayingFragment(int sourceType) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_LOAD_PLAYING_FRAGMENT, sourceType);
        switch (sourceType) {
            case Constants.SourceType.RADIO_AM:
            case Constants.SourceType.RADIO_FM:
                loadRadioMetadataAndPlaybackControlFragment();
                if (!mScreenDensityTpoP) {
                    addMixedPresetFragment();
                }
                break;
            default:
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_LOAD_SRC_NOT_HANDLED, sourceType);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Update the radio playing fragment view
     */
    private void updateRadioNowPlayingFragment() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_UPDATE_PLAYING_FRAGMENT);
        SourceStateInfo sourceState = mPlayingPresenter.getCurrentSourceState();
        if (sourceState != null) {
            int currentSource = sourceState.getSourceType();
            TraceLog.log(Log.INFO, TAG, "currentSource " + currentSource);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_UPDATE_PLYING_FRAG_CRNT_SRC, currentSource);
            loadRadioNowPlayingFragment(currentSource);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "PlayingFragment updateRadioNowPlayingFragment sourceState");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to load FavoriteFragment
     */
    private void loadFavoriteFragment() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_LOAD_FAV_FRAGMENT);
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.linear_layout_favorite_container,
                new FavoriteBarFragment()).commitAllowingStateLoss();
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to load RadioMetadataAndPlaybackControlFragment
     */
    private void loadRadioMetadataAndPlaybackControlFragment() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_LOAD_RADIO_FRAGMENT);
        FragmentManager fragmentManager = getChildFragmentManager();
        Fragment fragment = fragmentManager.findFragmentById(R.id.linear_layout_metadata_container);
        if (fragment instanceof RadioMetadataAndPlaybackControlFragment) {
            return;
        } else {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            mRadioMetadataAndPlaybackControlFragment = new RadioMetadataAndPlaybackControlFragment();
            fragmentTransaction.replace(R.id.linear_layout_metadata_container,
                    mRadioMetadataAndPlaybackControlFragment).commitAllowingStateLoss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add mixed preset fragment.
     */
    private void addMixedPresetFragment() {
        TraceLog.entryLog();
        FragmentManager fragmentManager = getChildFragmentManager();
        Fragment fragment = fragmentManager.findFragmentById(R.id.frame_layout_presets_container);
        if (fragment instanceof MixedPresetFragment) {
            mLogUtility.info(DabHmiLogIds.PRESET_POPUP, "RadioNowPlayingFragment addMixedPresetFragment() Not Added");
            return;
        } else {
            mLogUtility.info(DabHmiLogIds.PRESET_POPUP, "RadioNowPlayingFragment addMixedPresetFragment() Added");
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            mMixedPresetFragment = new MixedPresetFragment();
            fragmentTransaction.replace(R.id.frame_layout_presets_container,
                    mMixedPresetFragment, MixedPresetFragment.class.getSimpleName()).commitAllowingStateLoss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to dismiss direct tune fragment if added.
     */
    public void dismissDirectTune() {
        TraceLog.entryLog();
        if (mRadioMetadataAndPlaybackControlFragment != null) {
            mRadioMetadataAndPlaybackControlFragment.dismissDirectTune();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to dismiss PopupPreset if added.
     */
    public void dismissPopupPreset() {
        TraceLog.entryLog();
        if (mMixedPresetFragment != null) {
            mLogUtility.info(DabHmiLogIds.PRESET_POPUP, "RadioNowPlayingFragment dismissPopupPreset");
            mMixedPresetFragment.dismissPopupPreset();
        }
        TraceLog.exitLog();
    }
}
