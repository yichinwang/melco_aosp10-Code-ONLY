/**
 * @file        SiriusxmNowPlayingFragment.java
 * @brief       This file contains the implementation of sxm now playing view
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.os.Parcel;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.Guideline;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IPlayingPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.PlayingPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.FavoriteBarFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.IPlayingView;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.PlayingFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.MixedPresetFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.DirectTuneCallback;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.LinearTunerCallback;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation for SiriusxmNowPlayingFragment class.
 *          This class contains the implementations for sxm now playing view
 */
@SuppressLint("ParcelCreator")
public class SiriusxmNowPlayingFragment extends MediaBaseFragment implements IPlayingView, IBasePager,
        LinearTunerCallback, SiriusxmMetadataAndPlaybackControlFragment.ISiriusxmPlaybackProgress {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * variable to hold mixed preset fragment
     */
    MixedPresetFragment mMixedPresetFragment;

    /**
     * Variable to store SiriusxmProgressBarFragment.
     */
    SiriusxmProgressBarFragment mSiriusxmProgressBarFragment;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * variable to store object of IPlayingPresenter
     */
    private IPlayingPresenter mPlayingPresenter;

    /**
     * variable to store instance of SiriusxmLinearTunerFragment.
     * removing fragment during source change.
     */
    private SiriusxmLinearTunerFragment mSiriusxmLinearTunerFragment;

    /**
     * Variable to hold favorite sources
     */
    private LinearLayout mFavoriteBarContainer;

    /**
     * Variable to hold preset items
     */
    private FrameLayout mPresetContainer;

    /**
     * Variable to change the metadata height.
     */
    private Guideline mMetadataHeight;

    /**
     * Variable to store SiriusxmMetadataAndPlaybackControlFragment;
     */
    private SiriusxmMetadataAndPlaybackControlFragment mSiriusxmMetadataAndPlaybackControlFragment;

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * @brief Constructor of sxm playing fragment
     */
    public SiriusxmNowPlayingFragment() {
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
        View view = inflater.inflate(R.layout.fragment_siriusxm_now_playing, container, false);
        mFavoriteBarContainer = view.findViewById(R.id.linear_layout_favorite_container);
        mPresetContainer = view.findViewById(R.id.frame_layout_presets_container);
        mMetadataHeight = view.findViewById(R.id.gd_height_metadata);
        mContext = view.getContext();
        int favoriteVisibility = mPlayingPresenter.getFavoriteBarVisibility() ? View.VISIBLE : View.INVISIBLE;
        LinearLayout metaDataContainer = view.findViewById(R.id.linear_layout_metadata_container);
        mFavoriteBarContainer.setVisibility(favoriteVisibility);
        metaDataContainer.setVisibility(View.VISIBLE);
        mPresetContainer.setVisibility(View.VISIBLE);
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
        if (mSiriusxmLinearTunerFragment != null) {
            mSiriusxmLinearTunerFragment = null;
        }
        mFragmentLog.logOnDestroyView();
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
        TraceLog.log(Log.INFO, TAG, "onPageSwipeInitiated");
        TraceLog.exitLog();
    }

    /**
     * @brief Playing page selected
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        if (isAdded()) {
            TraceLog.log(Log.INFO, TAG, "onPageSelected");
            if (mSiriusxmMetadataAndPlaybackControlFragment != null) {
                mSiriusxmMetadataAndPlaybackControlFragment.onPageSelected();
            }
        } else {
            TraceLog.log(Log.INFO, TAG, SiriusXmConstants.FRAGMENT_NOT_ATTACHED);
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
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_PAGE_SELECTED);
        TraceLog.exitLog();
    }

    /**
     * @brief Playing page unselected
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        if (isAdded()) {
            TraceLog.log(Log.INFO, TAG, "onPageUnSelected");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_PAGE_UNSELECTED);
            if (mSiriusxmMetadataAndPlaybackControlFragment != null) {
                mSiriusxmMetadataAndPlaybackControlFragment.onPageUnSelected();
                TraceLog.exitLog();
            }
            if (mSiriusxmLinearTunerFragment != null) {
                mSiriusxmLinearTunerFragment.onPageUnSelected();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    @Override
    public void sxmScreenNavigationEvent(String screen) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "sxmScreenNavigationEvent" + screen);
        switch (screen) {
            case SiriusxmConstants.Screen.NOW_PLAYING :
                int currentActiveSource = ServiceInterfaceManager.getInstance()
                        .getMediaHmiServiceInterface().getCurrentSource();
                int appStatus = ServiceInterfaceManager.getInstance()
                        .getMediaHmiData().getAppActiveStatus();
                if (currentActiveSource == Constants.SourceType.SIRIUS_XM
                        && appStatus == MediaConstants.ActiveTag.ACTIVE) {
                    removeLinearTunerOnSourceChanged();
                }
                break;
            case SiriusxmConstants.Screen.DIRECT_TUNER :
                break;

            case SiriusxmConstants.Screen.LINEAR_TUNER :
                break;

            case SiriusxmConstants.Screen.RECOMMENDED :
                break;

            case SiriusxmConstants.Screen.DIAL_PHONE :
                break;
            default:
                break;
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
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method for LinearTunerCallback
     *        from SiriusxmTuneControl prev/next btn onClick.
     *        Replaces with LinearTuner Screen.
     * @param channelIndex : Channel Index for currently playing channel.
     * @param channelMode : Channel Mode, prev or next.
     * @param directTuneCallback : Instance of DirectTuneCallback.
     */
    @Override
    public void doLinearTunerTransaction(int channelIndex, int channelMode,
                                         DirectTuneCallback directTuneCallback) {
        TraceLog.log(Log.INFO, TAG, "doLinearTunerTransaction()");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_DO_LIN_TUNER_TRANSACTIN, "doLinearTunerTransaction");
        if (getFragmentManager() != null && mPlayingPresenter.getCurrentSourceState() != null
                && mPlayingPresenter.getCurrentSourceState()
                .getSourceType() == Constants.SourceType.SIRIUS_XM) {
            mSiriusxmLinearTunerFragment = SiriusxmLinearTunerFragment
                    .initLinearTunerFragment(getFragmentManager(), channelIndex, channelMode, directTuneCallback);
            mSiriusxmLinearTunerFragment.setLinearTunerCallback(this);
            setMediaTabVisibility(false);
            ViewGroup.MarginLayoutParams layoutParams
                    = (ViewGroup.MarginLayoutParams) mPresetContainer.getLayoutParams();
            layoutParams.setMargins(MediaConstants.CONST_ZERO,
                    MediaConstants.CONST_TWELVE, MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO);
            mPresetContainer.setLayoutParams(layoutParams);
        }
    }

    /**
     * @brief Method to set the background image while exiting linear tuner.
     */
    @Override
    public void setBackgroundOnExit() {
        if (mSiriusxmMetadataAndPlaybackControlFragment != null) {
            mSiriusxmMetadataAndPlaybackControlFragment.setBackgroundOnExit();
            setMediaTabVisibility(true);
            ViewGroup.MarginLayoutParams layoutParams
                    = (ViewGroup.MarginLayoutParams) mPresetContainer.getLayoutParams();
            layoutParams.setMargins(MediaConstants.CONST_ZERO,
                    MediaConstants.CONST_ZERO,
                    MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO);
            mPresetContainer.setLayoutParams(layoutParams);
        }
    }

    /**
     * @brief Callback method for Parcelable.
     *        Implementation not needed.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Callback method for Parcelable.
     *        Implementation not needed.
     */

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        TraceLog.log(Log.INFO, TAG, "write to parcel");
    }

    /**
     * @brief Method to update playing view
     */
    public void updateView() {
        TraceLog.entryLog();
        if (isAdded()) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ADDED_UPDATE_VIEW);
            loadSxmPlayingFragment();
            loadFavoriteFragment();
        } else {
            TraceLog.log(Log.INFO, TAG, "PlayingFragment updateView is not updated");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_IS_NOT_ADDED_UPDATE_VIEW);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to load PlayingFragment based on the current source type.
     */
    private void loadSxmPlayingFragment() {
        TraceLog.entryLog();
        mPresetContainer.setVisibility(View.VISIBLE);
        loadSiriusxmPlayingFragment();
        addMixedPresetFragment();
        updateMetadataHeight(PlayingFragment.EXPANDED_INFO_MAX_HEIGHT);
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
     * @brief Method is used to load Siriusxm playing fragment.
     */
    private void loadSiriusxmPlayingFragment() {
        TraceLog.entryLog();
        FragmentManager fragmentManager = getChildFragmentManager();
        Fragment fragment = fragmentManager.findFragmentById(R.id.linear_layout_metadata_container);
        if (fragment instanceof SiriusxmPlayingFragment) {
            return;
        } else {
            mSiriusxmMetadataAndPlaybackControlFragment = new SiriusxmMetadataAndPlaybackControlFragment();
            LinearTunerCallback linearTunerCallback = this;
            SiriusxmMetadataAndPlaybackControlFragment.ISiriusxmPlaybackProgress playbackProgress = this;
            Bundle bundle = new Bundle();
            bundle.putParcelable(MediaConstants.BUNDLE_PROGRESS_PARCEL_KEY, playbackProgress);
            bundle.putParcelable(MediaConstants.BUNDLE_PARCEL_KEY, linearTunerCallback);
            mSiriusxmMetadataAndPlaybackControlFragment.setArguments(bundle);
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.linear_layout_metadata_container,
                    mSiriusxmMetadataAndPlaybackControlFragment).commitAllowingStateLoss();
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
            return;
        } else {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            mMixedPresetFragment = new MixedPresetFragment();
            fragmentTransaction.replace(R.id.frame_layout_presets_container,
                    mMixedPresetFragment, MixedPresetFragment.class.getSimpleName()).commitAllowingStateLoss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to add seekbar control fragment.
     */
    private void addSiriusxmProgressBarFragment() {
        TraceLog.entryLog();
        FragmentManager fragmentManager = getChildFragmentManager();
        Fragment fragment = fragmentManager.findFragmentById(R.id.frame_layout_presets_container);
        if (fragment instanceof SiriusxmProgressBarFragment) {
            return;
        } else {
            if (mSiriusxmProgressBarFragment == null) {
                mSiriusxmProgressBarFragment = new SiriusxmProgressBarFragment();
            }
            if (!mSiriusxmProgressBarFragment.isVisible()) {
                FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
                fragmentTransaction.add(R.id.frame_layout_presets_container,
                        mSiriusxmProgressBarFragment, SiriusxmProgressBarFragment.class
                                .getSimpleName()).commitAllowingStateLoss();
                fragmentTransaction.addToBackStack(null);
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Fragment not added");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Remove Linear tuner screen when source state changes.
     */
    private void removeLinearTunerOnSourceChanged() {
        if (mSiriusxmLinearTunerFragment != null && mSiriusxmLinearTunerFragment.isVisible()) {
            mSiriusxmLinearTunerFragment.navigateBackToNowPlaying();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "PlayingFragment removeLinearTunerOnSourceChanged mSiriusxmLinearTunerFragment");
        }
    }

    /**
     * @brief This method is used to remove progress bar fragment.
     */
    private void removeProgressBarFragment() {
        TraceLog.entryLog();
        if (isAdded()) {
            FragmentManager fragmentManager = getChildFragmentManager();
            Fragment fragment = fragmentManager.findFragmentByTag(SiriusxmProgressBarFragment.class.getSimpleName());
            if (fragment instanceof SiriusxmProgressBarFragment) {
                fragmentManager.beginTransaction().remove(fragment).commitAllowingStateLoss();
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "removeProgressBarFragment: fragment not added");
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
     * @brief Method to set multi page tab visibility.
     * @param visibility : Tab visibility.
     */
    public void setMediaTabVisibility(boolean visibility) {
        TraceLog.entryLog();
        SiriusxmPlayingFragment siriusxmPlayingFragment = (SiriusxmPlayingFragment) getParentFragment();
        if (siriusxmPlayingFragment != null) {
            siriusxmPlayingFragment.setMediaTabVisibility(visibility);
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
                    // Call to unmute the audio if it is muted.
                    unMuteAudio();
                    int result = mPlayingPresenter.tunePreset(index, stationIdInfo);
                    if (result == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {
                        mPlayingPresenter.setHighlightedIndex(index);
                    }
                }
            }
        }
    }

    /**
     * @brief Method to unmute the audio if it is muted.
     */
    public void unMuteAudio() {
        if (mPlayingPresenter.requestRadioMuteState()
                == MediaConstants.RadioMuteState.MUTE_ON) {
            mPlayingPresenter.changeRadioMute(MediaConstants.RadioMuteState.MUTE_OFF);
        }
    }

    /**
     * @brief Method used for switch mange notification tab.
     * @param position : Tab position.
     * @param clickFrom : It represent the current page artist/sports.
     */
    public void navigateToManageNotification(int position, int clickFrom) {
        TraceLog.entryLog();
        SiriusxmPlayingFragment siriusxmPlayingFragment = (SiriusxmPlayingFragment) getParentFragment();
        if (siriusxmPlayingFragment != null) {
            siriusxmPlayingFragment.switchTab(position);
            siriusxmPlayingFragment.navigateToManageNotification(clickFrom);
        } else {
            TraceLog.log(Log.INFO, TAG, "navigateToManageNotification:media fragment null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle click from SiriusxmMetadataAndPlaybackControlFragment to PlayingFragment.
     */
    @Override
    public void onClickPlaybackControl() {
        TraceLog.entryLog();
        addSiriusxmProgressBarFragment();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove progress bar fragment from Now PLaying fragment.
     */
    @Override
    public void removeProgressBar() {
        TraceLog.entryLog();
        if (mSiriusxmProgressBarFragment != null) {
            removeProgressBarFragment();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the background image and lineratuner show status while launching linear tuner.
     */
    @Override
    public void linearTunerFragmentCreated() {
        if (mSiriusxmMetadataAndPlaybackControlFragment != null) {
            mSiriusxmMetadataAndPlaybackControlFragment.linearTunerFragmentCreated();
        }
    }

    /**
     * @brief Method to remove the background image and lineratuner hide status while launching linear tuner.
     */
    @Override
    public void linearTunerFragmentDestroyed() {
        if (mSiriusxmMetadataAndPlaybackControlFragment != null) {
            mSiriusxmMetadataAndPlaybackControlFragment.linearTunerFragmentDestroyed();
        }
    }

    /**
     * @brief Method to change the screen from Sirius to Radio when tune is completed.
     * @param stationInfo  : Object of StationInfo.
     */
    @Override
    public void onTuneComplete(StationInfo stationInfo) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the metadata container height.
     * @param heightPercent : Height percentage of the meta data layout.
     */
    public void updateMetadataHeight(float heightPercent) {
        if (mMetadataHeight != null) {
            ConstraintLayout.LayoutParams params = (ConstraintLayout.LayoutParams) mMetadataHeight.getLayoutParams();
            params.guidePercent = heightPercent;
            mMetadataHeight.post(() -> mMetadataHeight.setLayoutParams(params));
        }
    }

}
