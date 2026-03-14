/**
 * @file        WidgetNowPlayFragment.java
 * @brief       This file contains the media widget base fragment implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.MediaWidgetFragment;
import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IPlayingPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.PlayingPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.widgets.DabNowPlayWidgetWlFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.widgets.DabWidgetNowplayFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.widgets.MediaWidgetNowplayFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.widgets.RadioWidgetNowPlayFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.widget.SiriusxmWidgetFragment;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief   Implementation for WidgetNowPlayFragment class.
 *          WidgetNowPlayFragment contains the base implementations required for.
 */
public class WidgetNowPlayFragment extends MeaaFragment implements IPlayingView {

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
     * Variable to check view is created or not.
     */
    private boolean mIsAllViewsInitialized = false;

    /**
     * Variable to store auth state.
     */
    private boolean mAuthState = false;

    /**
     * @brief WidgetNowPlayFragment constructor
     */
    public WidgetNowPlayFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                WidgetNowPlayFragment.class.getSimpleName());
        mPlayingPresenter = new PlayingPresenterImpl(this);
    }

    /**
     * @brief Fragment life cycle method onCreate
     * @param savedInstance : object of Bundle
     */
    @Override
    public void onCreate(Bundle savedInstance) {
        super.onCreate(savedInstance);
        TraceLog.entryLog();
        mFragmentLog.logOnCreate();
        mPlayingPresenter.start();
        TraceLog.exitLog();
    }

    /**
     * @brief onCreateView
     * @param inflater : layoutInflater
     * @param container : viewGroup
     * @return View  : view object.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container) {
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_widget_now_play, container, false);
        setAllViewsInitialized(true);
        updateNowPlayWidgetView();
        return view;
    }

    /**
     * @brief Fragment life cycle method onDestroy
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        TraceLog.entryLog();
        setAllViewsInitialized(false);
        mFragmentLog.logOnDestroy();
        mPlayingPresenter.stop();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify wave band change.
     * @param sourceStateInfo : Source state info.
     */
    @Override
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            if (sourceStateInfo != null) {
                int activeSourceType = sourceStateInfo.getSourceType();
                TraceLog.log(Log.INFO, TAG, "activeSourceType : " + activeSourceType);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRGMNT_ON_WAVE_BAND_CHNGD_ACTIVE_SRC_TYPE,
                        activeSourceType);
                if (!MediaUtils.isMediaSource(sourceStateInfo.getSourceType())) {
                    loadPlayingFragment(activeSourceType);
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "onWaveBandChanged currentSourceStatus is null ");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "WidgetNowPlayFragment onWaveBandChanged sourceStateInfo");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onWaveBandChanged Fragment is not attached");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRGMNT_IS_NOT_ATTACHED_ON_WAVE_BAND_CHNGD);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        //empty function, not required for widget implementation
    }

    /**
     * @brief Function to get the listener of tune knob scrolling right.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {

        //empty function, not required for widget implementation
    }

    /**
     * @brief Function to get the listener of tune knob scrolling left.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        //empty function, not required for widget implementation
    }

    /**
     * @brief Method for notify source state change.
     * @param sourceStateInfo : source state information.
     */
    @Override
    public void onNotifySourceStateChange(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            if (sourceStateInfo != null) {
                int activeSourceType = sourceStateInfo.getSourceType();
                TraceLog.log(Log.INFO, TAG, "activeSourceType : " + activeSourceType);
                mLogUtility.info(MediaHmiLogIds
                                .MEDIA_HMI_WIDGET_NOW_PL_FRGMNT_ON_NOTIFY_SRC_STATE_CHNG_ACTIVE_SRC_TYPE,
                        activeSourceType);
                if (MediaUtils.isMediaSource(sourceStateInfo.getSourceType())
                        || sourceStateInfo.getSourceType() == Constants.SourceType.SIRIUS_XM) {
                    loadPlayingFragment(activeSourceType);
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "onNotifySourceStateChange currentSourceStatus is null ");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "WidgetNowPlayFragment onNotifySourceStateChange sourceStateInfo");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onNotifySourceStateChange Fragment is not attached");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRGMNT_IS_NOT_ATTACHED_ON_NOTIFY_SRC_STATE_CHNG);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To enable or disable playing tab based on selected source.
     * @param enablePlayingTab : Variable used to identify enabled or disabled state of playing TAB.
     */
    public void updatePlayingTab(boolean enablePlayingTab) {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            MediaWidgetFragment widgetFragment = (MediaWidgetFragment) getParentFragment();
            if (widgetFragment != null) {
                widgetFragment.updatePlayingTab(enablePlayingTab);
            } else {
                TraceLog.log(Log.DEBUG, TAG, "Playing Fragment not initialized");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "updatePlayingTab Fragment is not attached");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set status of view is created or not.
     * @param  status : status of view creation
     */
    private void setAllViewsInitialized(boolean status) {
        TraceLog.entryLog();
        mIsAllViewsInitialized = status;
        TraceLog.log(Log.INFO, TAG, "mIsAllViewsInitialized: " + mIsAllViewsInitialized);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to return boolean to check whether view is created or not.
     * @return boolean : status of view creation
     */
    private boolean isAllViewsInitialized() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "isAdded(): " + isAdded());
        TraceLog.log(Log.INFO, TAG, "mIsAllViewsInitialized(): " + mIsAllViewsInitialized);
        TraceLog.exitLog();
        return (isAdded() && mIsAllViewsInitialized);
    }

    /**
     * @brief Method to update playing widget view
     */
    private void updateNowPlayWidgetView() {
        TraceLog.entryLog();
        updatePlayingFragment();
        TraceLog.exitLog();
    }

    /**
     * @brief Update the playing fragment view
     */
    private void updatePlayingFragment() {
        TraceLog.entryLog();
        SourceStateInfo sourceState = mPlayingPresenter.getCurrentSourceState();
        if (sourceState != null) {
            int currentSource = sourceState.getSourceType();
            TraceLog.log(Log.INFO, TAG, "currentSource " + currentSource);
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRGMNT_UPDATE_PL_FRGMNT_CRNT_SRC, currentSource);
            loadPlayingFragment(currentSource);
        } else {
            TraceLog.log(Log.WARN, TAG, "currentSourceStatus is null ");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "WidgetNowPlayFragment updatePlayingFragment sourceState");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to load PlayingFragment based on the current source type.
     * @param sourceType : source type.
     */
    private void loadPlayingFragment(int sourceType) {
        TraceLog.entryLog();
        switch (sourceType) {
            case Constants.SourceType.BTA:
            case Constants.SourceType.USB1:
            case Constants.SourceType.USB2:
            case Constants.SourceType.AUX:
            case Constants.SourceType.CP_PROJECTION:
            case Constants.SourceType.AA_PROJECTION:
            case Constants.SourceType.CL_PROJECTION:
            case Constants.SourceType.ALEXA:
                loadMediaWidgetNowPlayFragment();
                break;
            case Constants.SourceType.RADIO_AM:
            case Constants.SourceType.RADIO_FM:
                loadRadioWidgetNowPlayFragment();
                break;
            case Constants.SourceType.DAB:
                loadRadioDabWidgetNowPlayFragment();
                break;
            case Constants.SourceType.SIRIUS_XM:
                loadSiriusxmWidgetNowPlayFragment();
                break;
            default:
                TraceLog.log(Log.ERROR, TAG, "Source not handled : " + sourceType);
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRGMNT_LOAD_PLYING_TAB_SRC_NOT_HANDLED,
                        sourceType);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify auth state change.
     * @param authState : authState info.
     */
    @Override
    public void onNotifyAuthStateChange(boolean authState) {
        TraceLog.entryLog();
        mAuthState = authState;
        TraceLog.log(Log.INFO, TAG, "notifyAuthStateChange " + authState);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_WIDGET_NOW_PLAYING_AUTH_STATE_CHANGE, authState);
        SourceStateInfo sourceState = mPlayingPresenter.getCurrentSourceState();
        if (sourceState != null) {
            if (isAdded()) {
                int sourceType = sourceState.getSourceType();
                if (sourceType == Constants.SourceType.ALEXA) {
                    loadMediaWidgetNowPlayFragment();
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "onNotifyAuthStateChange isAdded is null ");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "WidgetPlayingFragment onNotifyAuthStateChange sourceState");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add Siriusxm widget fragment.
     */
    private void loadSiriusxmWidgetNowPlayFragment() {
        TraceLog.entryLog();
        Fragment fragment = new SiriusxmWidgetFragment();
        FragmentTransaction transaction = getChildFragmentManager().beginTransaction();
        transaction.replace(R.id.linear_layout_media_widget_nowplay_container, fragment, null);
        transaction.commitAllowingStateLoss();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add RadioWidgetNowPlayFragment
     */
    private void loadRadioWidgetNowPlayFragment() {
        TraceLog.entryLog();
        FragmentManager fragmentManager = getChildFragmentManager();
        Fragment fragment = fragmentManager
                .findFragmentById(R.id.linear_layout_media_widget_nowplay_container);
        if (fragment instanceof RadioWidgetNowPlayFragment) {
            return;
        } else {
            Fragment fragments = new RadioWidgetNowPlayFragment();
            FragmentTransaction transaction = getChildFragmentManager().beginTransaction();
            transaction.replace(R.id.linear_layout_media_widget_nowplay_container, fragments, null);
            transaction.commitAllowingStateLoss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add MediaWidgetNowplayFragment
     */
    private void loadMediaWidgetNowPlayFragment() {
        TraceLog.entryLog();
        Fragment fragment = new MediaWidgetNowplayFragment();
        FragmentTransaction transaction = getChildFragmentManager().beginTransaction();
        transaction.replace(R.id.linear_layout_media_widget_nowplay_container, fragment, null);
        transaction.commitAllowingStateLoss();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add RadioWidgetNowPlayFragment
     */
    private void loadRadioDabWidgetNowPlayFragment() {
        TraceLog.entryLog();
        if (MediaUtils.isEightPointFour(getContext()) || MediaUtils.isTenPointOneL(getContext())) {

            Fragment fragment = new DabNowPlayWidgetWlFragment();
            FragmentTransaction transaction = getChildFragmentManager().beginTransaction();
            transaction.replace(R.id.linear_layout_media_widget_nowplay_container, fragment, null);
            transaction.commitAllowingStateLoss();

        } else {

            Fragment fragment = new DabWidgetNowplayFragment();
            FragmentTransaction transaction = getChildFragmentManager().beginTransaction();
            transaction.replace(R.id.linear_layout_media_widget_nowplay_container, fragment, null);
            transaction.commitAllowingStateLoss();

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the id of the fragment.
     */
    public void switchToSourceFragment() {
        TraceLog.entryLog();
        MediaWidgetFragment mediaWidgetFragment = (MediaWidgetFragment) getParentFragment();
        mediaWidgetFragment.switchPage(MediaConstants.WidgetPage.PAGE_SOURCE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to return width of view.
     * @return int : width.
     */
    public int getWidth() {
        TraceLog.entryLog();
        MediaWidgetFragment widgetFragment = (MediaWidgetFragment) getParentFragment();
        int width = widgetFragment.getWidth();
        TraceLog.exitLog();
        return width;
    }

    /**
     * @brief Method to return height of view.
     * @return int : height.
     */
    public int getHeight() {
        TraceLog.entryLog();
        MediaWidgetFragment widgetFragment = (MediaWidgetFragment) getParentFragment();
        int height = widgetFragment.getHeight();
        TraceLog.exitLog();
        return height;
    }

}
