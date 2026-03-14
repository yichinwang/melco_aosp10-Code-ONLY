/**
 * @file        PlayingSinglePaneFragment.java
 * @brief       This file contains the implementation of playing single pane view
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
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
import com.mitsubishielectric.ahu.app.media.domain.model.MediaLiveModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.PlayingPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.DabPlayingSinglePaneFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.MediaPlayingSinglePaneFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.RadioPlayingSinglePaneFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmPlayingSinglePaneFragment;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.MultiPagerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation for PlayingSinglePaneFragment class.
 *          This class contains the implementations for playing single pane view
 */
public class PlayingSinglePaneFragment extends PlayingFragment implements IBasePager,
        MultiPagerFragment.IPageChangeListener {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Variable to hold playing fragment root view to update theme.
     */
    private FrameLayout mPlayingFragmentRootView;

    /**
     * Variable to store page selected status.
     */
    private boolean mIsPageSelected;

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * Variable to store current source type.
     */
    private int mCurrentSourceType = MediaConstants.DEFAULT_INT_VALUE_INVALID;

    /**
     * variable to store object of MediaPlayingSinglePaneFragment
     */
    private MediaPlayingSinglePaneFragment mMediaPlayingSinglePaneFragment;

    /**
     * variable to store object of RadioPlayingSinglePaneFragment
     */
    private RadioPlayingSinglePaneFragment mRadioPlayingSinglePaneFragment;

    /**
     * variable to store object of DabPlayingSinglePaneFragment
     */
    private DabPlayingSinglePaneFragment mDabPlayingSinglePaneFragment;

    /**
     * variable to store object of SiriusxmPlayingSinglePaneFragment
     */
    private SiriusxmPlayingSinglePaneFragment mSiriusxmPlayingSinglePaneFragment;

    /**
     * Variable to store previous source state info.
     */
    private int mPreviousSource = MediaConstants.ITEM_INVALID;

    /**
     * Variable to store the object of playing fragment replace handler
     */
    private Handler mHandler = new Handler();

    /**
     * Implementation of runnable for replacement media playing fragment.
     */
    private final Runnable mReplaceRunnable = () -> {
        if (isAdded()) {
            TraceLog.log(Log.INFO, TAG, "replaceMediaPlayingFragmenmtRunnable");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_REPLACEMENT_RUNNABLE);
            SourceStateInfo sourceStateInfo = mPlayingPresenter.getCurrentSourceState();
            FragmentManager fragmentManager = getChildFragmentManager();
            Fragment fragment = fragmentManager.findFragmentById(R.id.linear_layout_playing_single_pane_container);
            if (MediaUtils.isMediaSource(sourceStateInfo.getSourceType())
                    && !(fragment instanceof MediaPlayingSinglePaneFragment)) {
                replaceMediaPlayingFragmenmt();
            } else if ((sourceStateInfo.getSourceType() == RadioConstants.Band.BAND_AM
                    || sourceStateInfo.getSourceType() == RadioConstants.Band.BAND_FM)
                    && !(fragment instanceof RadioPlayingSinglePaneFragment)) {
                replaceRadioPlayingFragmenmt();
            } else {
                TraceLog.log(Log.INFO, TAG, "invalid source");
            }
        }
    };

    /**
     * @brief Constructor of PlayingSinglePaneFragment
     */
    public PlayingSinglePaneFragment() {
        mPlayingPresenter = new PlayingPresenterImpl(this);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                PlayingSinglePaneFragment.class.getSimpleName());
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
        View view = inflater.inflate(R.layout.fragment_playing_single_pane, container, false);
        mPlayingFragmentRootView = view.findViewById(R.id.frame_layout_playing_single_pane);
        mContext = view.getContext();
        mScreenResolution = ScreenResolution.getInstance(mContext);
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Fragment lifecycle method onViewCreated.
     * @param view : Current fragment view.
     * @param savedInstanceState : Bundle saved instance.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TraceLog.log(Log.INFO, TAG, "PlayingSinglePaneFragment: onViewCreated()");
        // Update playing view .
        updateView();
    }

    /**
     * @brief Fragment Lifecycle method onDestroyView.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mFragmentLog.logOnDestroyView();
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
        mSiriusxmPlayingSinglePaneFragment = null;
        TraceLog.log(Log.INFO, TAG, "onDestroy");
    }

    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        mFragmentLog.logOnResume();
        mScreenResolution = ScreenResolution.getInstance(getContext());
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be called when a page in the view pager start swiping.
     */
    @Override
    public void onPageSwipeInitiated() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onPageSwipeInitiated");
        if (mRadioPlayingSinglePaneFragment != null && mRadioPlayingSinglePaneFragment.isAdded()) {
            mRadioPlayingSinglePaneFragment.onPageSwipeInitiated();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Playing page selected
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, TAG, "onPageSelected called");
        mIsPageSelected = true;
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_PAGE_SELECTED);
        // Assigning current selected fragment as playing fragment
        mPlayingPresenter.setCurrentFragment(MediaConstants.FragmentsTag.PLAYING_FRAGMENT);

        if (getUserVisibleHint()) {
            setMediaTabVisibility(MediaConstants.CONST_TRUE);
        }
        if (isAdded()) {
            if (mMediaPlayingSinglePaneFragment != null && mMediaPlayingSinglePaneFragment.isAdded()) {
                mMediaPlayingSinglePaneFragment.onPageSelected();
            }
            if (mRadioPlayingSinglePaneFragment != null && mRadioPlayingSinglePaneFragment.isAdded()) {
                mRadioPlayingSinglePaneFragment.onPageSelected();
            }
            if (mDabPlayingSinglePaneFragment != null && mDabPlayingSinglePaneFragment.isAdded()) {
                mDabPlayingSinglePaneFragment.onPageSelected();
            }
            if (mSiriusxmPlayingSinglePaneFragment != null && mSiriusxmPlayingSinglePaneFragment.isAdded()) {
                mSiriusxmPlayingSinglePaneFragment.onPageSelected();
            }
            TraceLog.log(Log.INFO, TAG, "getCurrentSourceState() "
                    + mPlayingPresenter.getCurrentSourceState());
            if (mPlayingPresenter.getCurrentSourceState() != null) {
                MediaLiveModelImpl.getInstance()
                        .updateStatusBar(mPlayingPresenter.getCurrentSourceState());
            }
            TraceLog.log(Log.INFO, TAG, "onPageSelected");
        } else {
            TraceLog.log(Log.INFO, TAG, "onPageSelected Fragment is not attached");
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
        TraceLog.log(Log.WARN, TAG, "onPageSelected called");
        mIsPageSelected = true;
        if (isAdded()) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_PAGE_SELECTED);
            if (mRadioPlayingSinglePaneFragment != null && mRadioPlayingSinglePaneFragment.isAdded()) {
                mRadioPlayingSinglePaneFragment.onPageSelected(position);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onPageSelected Fragment is not attached");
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
        mIsPageSelected = false;
        if (isAdded()) {
            TraceLog.log(Log.INFO, TAG, "onPageUnSelected");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_PAGE_UNSELECTED);
            if (mMediaPlayingSinglePaneFragment != null && mMediaPlayingSinglePaneFragment.isAdded()) {
                mMediaPlayingSinglePaneFragment.onPageUnSelected();
            }
            if (mRadioPlayingSinglePaneFragment != null && mRadioPlayingSinglePaneFragment.isAdded()) {
                mRadioPlayingSinglePaneFragment.onPageUnSelected();
            }
            if (mDabPlayingSinglePaneFragment != null && mDabPlayingSinglePaneFragment.isAdded()) {
                mDabPlayingSinglePaneFragment.onPageUnSelected();
            }
            if (mSiriusxmPlayingSinglePaneFragment != null && mSiriusxmPlayingSinglePaneFragment.isAdded()) {
                mSiriusxmPlayingSinglePaneFragment.onPageUnSelected();
            }
        }
    }

    /**
     * @brief Tab state change notification.
     * @param status : status of tab state enabled/disabled.
     */
    @Override
    public void onTabStateChanged(boolean status) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_TAB_STATE_CHANGED, status);
        if (isAdded()) {
            TraceLog.log(Log.INFO, TAG, "onTabStateChanged : status : " + status);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_TABSTATE_CHANGE, status);
            if (status) {
                mPlayingFragmentRootView.setVisibility(View.VISIBLE);
            } else {
                mPlayingFragmentRootView.setVisibility(View.GONE);
                //Switch tab to now playing if browse page is visible and tab status is disabled
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_SWITCH_TO_SOURCE_TAB, mIsPageSelected);
                if (mIsPageSelected && getActivity() != null) {
                    MediaFragment mediaFragment = (MediaFragment) getActivity()
                            .getSupportFragmentManager().findFragmentByTag(MediaFragment.class.getSimpleName());
                    mediaFragment.switchTab(MediaConstants.TabIndex.SOURCE);
                } else {
                    TraceLog.log(Log.WARN, TAG, "getActivity() is null");
                }
            }
        } else {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_NOT_ATTACHED_ON_TAB_STATE_CHANGED);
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
                TraceLog.log(Log.INFO, TAG, "activeSourceType : " + activeSourceType);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_NOTIFY_SRC_STATE_CHNG_ACTIVE_SRC_TYPE,
                        activeSourceType);
                //Callback for sxm source switch is also same as Media.
                if (MediaUtils.isMediaSource(sourceStateInfo.getSourceType())
                        || sourceStateInfo.getSourceType() == Constants.SourceType.SIRIUS_XM) {
                    loadPlayingSinglePaneFragment(activeSourceType);
                    mPreviousSource = activeSourceType;
                }
                // When switching source, close and remove the LinearTuner Fragment.



            } else {
                TraceLog.log(Log.WARN, TAG, "onNotifySourceStateChange currentSourceStatus is null ");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "PlayingFragment onNotifySourceStateChange sourceStateInfo");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onNotifySourceStateChange Fragment is not attached");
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
                TraceLog.log(Log.INFO, TAG, "activeSourceType : " + activeSourceType);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_WAVE_BAND_CHNGD_ACTIVE_SRC_TYPE,
                        activeSourceType);
                if (!MediaUtils.isMediaSource(sourceStateInfo.getSourceType())) {
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_LOAD_PLAYING_FRAGMENT, activeSourceType);
                    loadPlayingSinglePaneFragment(activeSourceType);
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "onWaveBandChanged currentSourceStatus is null ");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "PlayingFragment onWaveBandChanged sourceStateInfo");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onWaveBandChanged Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_NOT_ATTACHED_ON_WAVE_BAND_CHNGD);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify indexing status.
     * @param indexingStatus : indexing status.
     */
    @Override
    public void onNotifyIndexingStatus(MediaIndexingStatus indexingStatus) {
        TraceLog.entryLog();
        if (isAdded() && indexingStatus != null) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_NOTIFY_INDEXING_STATUS,
                    indexingStatus.getIndexingProgress());
            MediaFragment mediaFragment = (MediaFragment) getParentFragment();
            TraceLog.log(Log.INFO, TAG, "Notified indexignstatus : " + indexingStatus.getIndexingProgress());
            if (mediaFragment != null) {
                SourceStateInfo sourceStateInfo = mPlayingPresenter.getCurrentSourceState();
                mediaFragment.updateBrowseTab(isEnableBrowse(sourceStateInfo, indexingStatus));
            } else {
                TraceLog.log(Log.INFO, TAG, "MediaFragment not initialized");
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_NOTIFY_INDEXING_STATUS_MEDIA_FRAG_NOT_INIT);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update playing single pane view
     */
    public void updateView() {
        TraceLog.entryLog();
        if (isAdded()) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ADDED_UPDATE_VIEW);
            updatePlayingSinglePaneFragment();
        } else {
            TraceLog.log(Log.INFO, TAG, "PlayingFragment updateView is not updated");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_IS_NOT_ADDED_UPDATE_VIEW);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to load PlayingFragment based on the current source type
     * @param sourceType : source type
     */
    private void loadPlayingSinglePaneFragment(int sourceType) {
        TraceLog.entryLog();
        mHandler.removeCallbacks(mReplaceRunnable);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_LOAD_PLAYING_FRAGMENT, sourceType);
        updateBrowseTabVisibility(mPlayingPresenter.getIndexingStatus());
        updatePlayingTabName(sourceType);
        updateSystemUiVisibility();
        switch (sourceType) {
            case Constants.SourceType.BTA:
            case Constants.SourceType.USB1:
            case Constants.SourceType.USB2:
            case Constants.SourceType.AUX:
            case Constants.SourceType.CP_PROJECTION:
            case Constants.SourceType.AA_PROJECTION:
            case Constants.SourceType.CL_PROJECTION:
            case Constants.SourceType.ALEXA:
                addMediaPlayingSinglePaneFragment();
                break;
            case Constants.SourceType.RADIO_AM:
            case Constants.SourceType.RADIO_FM:
                addRadioPlayingSinglePaneFragment();
                break;

            case Constants.SourceType.SIRIUS_XM:
                addSiriusxmPlayingSinglePaneFragment();
                break;

            case Constants.SourceType.DAB:
                addDabPlayingSinglePaneFragment();
                break;

            default:
                TraceLog.log(Log.ERROR, TAG, "Source not handled : " + sourceType);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_LOAD_SRC_NOT_HANDLED, sourceType);
                break;
        }
        mCurrentSourceType = sourceType;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update system ui visibility on source change.
     */
    private void updateSystemUiVisibility() {
        TraceLog.entryLog();
        if (mRadioPlayingSinglePaneFragment != null) {
            mRadioPlayingSinglePaneFragment.dismissDirectTune();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Update the playing single pane view
     */
    private void updatePlayingSinglePaneFragment() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_UPDATE_PLAYING_FRAGMENT);
        SourceStateInfo sourceState = mPlayingPresenter.getCurrentSourceState();
        if (sourceState != null) {
            int currentSource = sourceState.getSourceType();
            TraceLog.log(Log.INFO, TAG, "currentSource " + currentSource);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_UPDATE_PLYING_FRAG_CRNT_SRC, currentSource);
            loadPlayingSinglePaneFragment(currentSource);
        } else {
            TraceLog.log(Log.WARN, TAG, "updatePlayingSinglePaneFragment currentSourceStatus is null ");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "PlayingFragment updatePlayingSinglePaneFragment sourceState");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to enable/gray out browse tab
     * @param indexingStatus :indexing status
     */
    private void updateBrowseTabVisibility(MediaIndexingStatus indexingStatus) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_UPDATE_BROWSE_TAB_VISIBILITY);
        // Logic for enabling BROWSE tab based on selected source
        SourceStateInfo sourceStateInfo = mPlayingPresenter.getCurrentSourceState();
        updateBrowseTab(isEnableBrowse(sourceStateInfo, indexingStatus));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to replaceMediaPLayingFragmenmt.
     */
    private void replaceMediaPlayingFragmenmt() {
        TraceLog.log(Log.INFO, TAG, "replaceMediaPlayingFragmenmt");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_REPLACEMENT);
        FragmentManager fragmentManager = getChildFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        mMediaPlayingSinglePaneFragment = new MediaPlayingSinglePaneFragment();
        fragmentTransaction.replace(R.id.linear_layout_playing_single_pane_container,
                mMediaPlayingSinglePaneFragment,
                MediaPlayingSinglePaneFragment.class.getSimpleName()).commitAllowingStateLoss();
    }


    /**
     * @brief Method to replaceRadioPLayingFragmenmt.
     */
    private void replaceRadioPlayingFragmenmt() {
        TraceLog.log(Log.INFO, TAG, "replaceRadioPlayingFragmenmt");
        mLogUtility.info(DabHmiLogIds.RADIO_HMI_PLYING_REPLACEMENT);
        FragmentManager fragmentManager = getChildFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        mRadioPlayingSinglePaneFragment = new RadioPlayingSinglePaneFragment();
        fragmentTransaction.replace(R.id.linear_layout_playing_single_pane_container,
                mRadioPlayingSinglePaneFragment,
                RadioPlayingSinglePaneFragment.class.getSimpleName()).commitAllowingStateLoss();
    }

    /**
     * @brief Function used to add media playing single pane view.
     */
    private void addMediaPlayingSinglePaneFragment() {
        TraceLog.entryLog();

        FragmentManager fragmentManager = getChildFragmentManager();
        Fragment fragment = fragmentManager.findFragmentById(R.id.linear_layout_playing_single_pane_container);

        if (fragment instanceof MediaPlayingSinglePaneFragment) {
            mHandler.postDelayed(mReplaceRunnable, MediaConstants.DELAY_PLAYING_SINGLE_PANE_FRAGMENT);
            mMediaPlayingSinglePaneFragment = (MediaPlayingSinglePaneFragment) fragment;
            mMediaPlayingSinglePaneFragment.addMediaNowPlayingFragment();
        } else {
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            mMediaPlayingSinglePaneFragment = new MediaPlayingSinglePaneFragment();
            fragmentTransaction.replace(R.id.linear_layout_playing_single_pane_container,
                    mMediaPlayingSinglePaneFragment,
                    MediaPlayingSinglePaneFragment.class.getSimpleName()).commitAllowingStateLoss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add radio playing single pane view.
     */
    private void addRadioPlayingSinglePaneFragment() {
        TraceLog.entryLog();
        if (mRadioPlayingSinglePaneFragment != null) {
            mLogUtility.info(DabHmiLogIds.PRESET_POPUP, "PlayingSinglePaneFragment addRadioPlayingSinglePaneFragment");
            mRadioPlayingSinglePaneFragment.dismissPopupPreset();
        }
        FragmentManager fragmentManager = getChildFragmentManager();
        Fragment fragment = fragmentManager.findFragmentById(R.id.linear_layout_playing_single_pane_container);
        if (fragment instanceof RadioPlayingSinglePaneFragment) {
            mHandler.postDelayed(mReplaceRunnable, MediaConstants.DELAY_PLAYING_SINGLE_PANE_FRAGMENT);
            mRadioPlayingSinglePaneFragment = (RadioPlayingSinglePaneFragment) fragment;
            mRadioPlayingSinglePaneFragment.addRadioNowPlayingFragment();
        } else {
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            mRadioPlayingSinglePaneFragment = new RadioPlayingSinglePaneFragment();
            fragmentTransaction.replace(R.id.linear_layout_playing_single_pane_container,
                    mRadioPlayingSinglePaneFragment,
                    RadioPlayingSinglePaneFragment.class.getSimpleName()).commitAllowingStateLoss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add sxm playing single paneview.
     */
    private void addSiriusxmPlayingSinglePaneFragment() {
        TraceLog.entryLog();
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        mSiriusxmPlayingSinglePaneFragment = new SiriusxmPlayingSinglePaneFragment();
        fragmentTransaction.replace(R.id.linear_layout_playing_single_pane_container,
                mSiriusxmPlayingSinglePaneFragment,
                SiriusxmPlayingSinglePaneFragment.class.getSimpleName()).commitAllowingStateLoss();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add media playing single pane view.
     */
    private void addDabPlayingSinglePaneFragment() {
        TraceLog.entryLog();
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        mDabPlayingSinglePaneFragment = new DabPlayingSinglePaneFragment();
        fragmentTransaction.replace(R.id.linear_layout_playing_single_pane_container,
                mDabPlayingSinglePaneFragment,
                DabPlayingSinglePaneFragment.class.getSimpleName()).commitAllowingStateLoss();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the playback ready status
     * @return boolean : playback ready status
     */
    private boolean isPlaybackReady(SourceStateInfo sourceState) {
        TraceLog.entryLog();
        boolean status = false;
        if (sourceState != null) {
            int currentSourceStatus = sourceState.getSourceStatus();
            TraceLog.log(Log.INFO, TAG, "currentSourceStatus: " + currentSourceStatus);

            int sourceType = sourceState.getSourceType();
            TraceLog.log(Log.INFO, TAG, "sourceType: " + sourceType);

            int connStatus = mPlayingPresenter.getConnectionStatus(sourceType);
            TraceLog.log(Log.INFO, TAG, "connStatus: " + connStatus);

            status = MediaUtils.getPlaybackStatus(connStatus, currentSourceStatus, sourceType);
            TraceLog.log(Log.INFO, TAG, "Current source is ready: " + status);

            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ISPLAYBACK_READY,
                    new Integer[]{currentSourceStatus, sourceType, connStatus});
        } else {
            TraceLog.log(Log.WARN, TAG, "isPlaybackReady currentSourceStatus is null ");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "PlayingFragment isPlaybackReady sourceState");
        }
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, TAG, " isPlaybackReady: " + status);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ISPLAYBACK_READY_STATUS, status);
        return status;
    }

    /**
     * @brief Method to get the browse tab active status
     * @param sourceState : Current source state
     * @param indexingStatus : Media indexing status
     * @return boolean : browse tab active status
     */
    private boolean isEnableBrowse(SourceStateInfo sourceState, MediaIndexingStatus indexingStatus) {
        TraceLog.entryLog();
        boolean status = false;
        if (sourceState != null) {
            int sourceType = sourceState.getSourceType();
            if (sourceType == Constants.SourceType.AUX || sourceType == Constants.SourceType.ALEXA) {
                status = false;
            } else {
                status = isPlaybackReady(sourceState);
                if (status && MediaUtils.isMediaSource(sourceType) && indexingStatus != null) {
                    int indexingProgress = indexingStatus.getIndexingProgress();
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLAY_SGL_PAN_FRG_ISENABLE,
                            "indexingProgress: " + indexingProgress);
                    TraceLog.log(TAG, "sourceState = [" + sourceState + "], indexingStatus = ["
                            + indexingStatus.getIndexingProgress() + "]");
                    status = MediaUtils.getScanStatus(indexingProgress);
                } else if (mPlayingPresenter.isProjection(sourceState.getSourceType())) {
                    status = false;
                } else {
                    TraceLog.log(Log.INFO, TAG, "isEnableBrowse status is not updated:");
                }
            }
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLAY_SGL_PAN_FRG_ISENABLE, "status: " + status);
        TraceLog.log(TAG, "isEnableBrowse [" + status + "]");
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to show/hide favorites bar
     * @param showHideFavBar : Flag to show/hide favorites bar
     */
    public void showHideFavoritesBar(boolean showHideFavBar) {
        TraceLog.entryLog();
        if (isAdded()) {
            TraceLog.log(Log.INFO, TAG, "showHideFavBar :" + showHideFavBar);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_SHOW_HIDE_FAV_BAR, showHideFavBar);
            if (mMediaPlayingSinglePaneFragment != null && mMediaPlayingSinglePaneFragment.isAdded()) {
                mMediaPlayingSinglePaneFragment.showHideFavoritesBar(showHideFavBar);
            }
            if (mRadioPlayingSinglePaneFragment != null && mRadioPlayingSinglePaneFragment.isAdded()) {
                mRadioPlayingSinglePaneFragment.showHideFavoritesBar(showHideFavBar);
            }
            if (mDabPlayingSinglePaneFragment != null && mDabPlayingSinglePaneFragment.isAdded()) {
                mDabPlayingSinglePaneFragment.showHideFavoritesBar(showHideFavBar);
            }
            if (mSiriusxmPlayingSinglePaneFragment != null && mSiriusxmPlayingSinglePaneFragment.isAdded()) {
                mSiriusxmPlayingSinglePaneFragment.showHideFavoritesBar(showHideFavBar);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show/hide Tracks Popup.
     * @param visibility : visibility.
     */
    public void showHideTracksPopup(int visibility) {
        TraceLog.entryLog();
        if (isAdded() && mMediaPlayingSinglePaneFragment != null && mMediaPlayingSinglePaneFragment.isAdded()) {
            mMediaPlayingSinglePaneFragment.showHideTracksPopup(visibility);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check the visibility of the tracks popup.
     * @return boolean : true or false.
     */
    public boolean isVisibleTracksPopup() {
        TraceLog.entryLog();
        boolean visibility = false;
        if (isAdded() && mMediaPlayingSinglePaneFragment != null && mMediaPlayingSinglePaneFragment.isAdded()) {
            visibility = mMediaPlayingSinglePaneFragment.isVisibleTracksPopup();
        }
        TraceLog.exitLog();
        return visibility;
    }

    /**
     * @brief Method to set the background of the tracks info.
     * @param isVisibleInfo : boolean true/false.
     * @param isVisibleTrack : boolean true/false.
     */
    public void showHideTracksInfo(boolean isVisibleInfo, boolean isVisibleTrack) {
        TraceLog.entryLog();
        if (isAdded() && mMediaPlayingSinglePaneFragment != null && mMediaPlayingSinglePaneFragment.isAdded()) {
            mMediaPlayingSinglePaneFragment.showHideTracksInfo(isVisibleInfo, isVisibleTrack);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to find whether touch area within info popup.
     * @param event :Instance of MotionEvent.
     */
    public void handleInfoPopupTouchArea(MotionEvent event) {
        TraceLog.entryLog();
        if (isAdded() && mMediaPlayingSinglePaneFragment != null && mMediaPlayingSinglePaneFragment.isAdded()) {
            mMediaPlayingSinglePaneFragment.handleInfoPopupTouchArea(event);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to find whether touch area within tracks popup.
     * @param event :Instance of MotionEvent.
     */
    public void handleTracksPopupTouchArea(MotionEvent event) {
        TraceLog.entryLog();
        if (isAdded() && mMediaPlayingSinglePaneFragment != null && mMediaPlayingSinglePaneFragment.isAdded()) {
            mMediaPlayingSinglePaneFragment.handleTracksPopupTouchArea(event);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the background of info alyout.
     * @param isVisibleInfo : boolean true/false.
     */
    public void handleInfoPopupBackground(boolean isVisibleInfo) {
        TraceLog.entryLog();
        if (isAdded() && mMediaPlayingSinglePaneFragment != null && mMediaPlayingSinglePaneFragment.isAdded()) {
            mMediaPlayingSinglePaneFragment.handleInfoPopupBackground(isVisibleInfo);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to hide DAB info popup while source popup is opened.
     */
    public void hideDabInfoPopup() {
        TraceLog.entryLog();
        if (mDabPlayingSinglePaneFragment != null && mDabPlayingSinglePaneFragment.isAdded()) {
            mDabPlayingSinglePaneFragment.hideDabInfoPopup();
        }
        TraceLog.exitLog();
    }
}
