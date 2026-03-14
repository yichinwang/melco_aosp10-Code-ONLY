/**
 * @file        SiriusxmTuneControlFragment.java
 * @brief       This file contains the implementation of tune controls of Siriusxm fragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;

import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmTuneControlPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmTuneControlPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.DirectTuneCallback;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.LinearTunerCallback;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Implementation for SiriusxmTuneControlFragment class.
 *        SiriusxmTuneControlFragment contains the implementations for Tune controls like
 *        Next, Previous and Direct Tune and also extends MediaBaseFragment class and implements
 *        ISiriusxmTuneControlView.
 */
public class SiriusxmTuneControlFragment extends MediaBaseFragment
                    implements ISiriusxmTuneControlView, View.OnClickListener {

    /**
     * String to store name of SiriusxmPlaybackControlFragment class.
     */
    private static final String TAG = SiriusXmConstants.XM_TAG;

    /**
     * Variable to store the currently playing channel index.
     */
    private int mChannelIndex;

    /**
     * Variable to store LinearTunerCallback instance.
     */
    private LinearTunerCallback mLinearTunerCallback;

    /**
     * Interface for TuneControlPresenter implementation.
     */
    private ISiriusxmTuneControlPresenter mSiriusxmTuneControlPresenter;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store instance of DirecTuneCallback.
     */
    private DirectTuneCallback mDirectTuneCallback;

    /**
     * @brief Constructor of SiriusxmTuneControlFragment.
     */
    public SiriusxmTuneControlFragment() {
        mSiriusxmTuneControlPresenter = new
                SiriusxmTuneControlPresenterImpl(this);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        initBaseFragment(mSiriusxmTuneControlPresenter);
    }

    /**
     * @brief Fragment Lifecycle method.
     * @param savedInstanceState : Object of Bundle.
     */
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle bundle = getArguments();
        if (bundle != null) {
            mLinearTunerCallback = bundle.getParcelable(MediaConstants.BUNDLE_PARCEL_KEY);
            mDirectTuneCallback = bundle.getParcelable(MediaConstants.BUNDLE_DIRECT_TUNE_PARCEL_KEY);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_TUNE_CONTROL_FRAGMENT_ONCREATE_BUNDLE_NULL);
        }
    }

    /**
     * @brief  Fragment Lifecycle method onCreateView.
     * @param  inflater : Object of LayoutInflater.
     * @param  container : Object of ViewGroup.
     * @param  savedInstanceState : Object of Bundle.
     * @return Object of View.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_TUNE_CONTROL_FRAGMENT_ONCREATE_VIEW);
        // Inflate the layout for this fragment.
        View view = inflater.inflate(R.layout.fragment_siriusxm_tune_control, container,
                false);
        Context context = view.getContext();
        RelativeLayout tuneButton = view.findViewById(R.id.relative_layout_sxm_previous_icon);
        tuneButton.setOnClickListener(this);
        RelativeLayout nextButton = view.findViewById(R.id.relative_layout_sxm_next_icon);
        nextButton.setOnClickListener(this);
        if ((MediaUtils.isEightPointFour(context)
                || MediaUtils.isTenPointOneL(context))) {
            ConstraintLayout prevButton = view.findViewById(R.id.relative_layout_sxm_direct_tune_icon);
            prevButton.setOnClickListener(this);
        } else {
            RelativeLayout prevButton = view.findViewById(R.id.relative_layout_sxm_direct_tune_icon);
            prevButton.setOnClickListener(this);
        }
        // To update the current channel index.
        loadChannelIndex(mSiriusxmTuneControlPresenter.getCurrentChannelInfo());

        TraceLog.exitLog();
        // Inflate the layout for this fragment.
        return view;
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        TraceLog.log(Log.INFO, TAG, "on resume tune control"
                + mSiriusxmTuneControlPresenter.getSxmNotificationScreen());
        mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, "on resume tune control");
        if (mSiriusxmTuneControlPresenter.getSxmNotificationScreen() != null
                && mSiriusxmTuneControlPresenter.getSxmNotificationScreen()
                .equals(SiriusxmConstants.Screen.DIRECT_TUNER)) {
            mDirectTuneCallback.addDirectTune();
            mSiriusxmTuneControlPresenter.setSxmNotificationScreen(SiriusxmConstants.Screen.NONE);
        } else if (mSiriusxmTuneControlPresenter.getSxmNotificationScreen() != null
                && mSiriusxmTuneControlPresenter.getSxmNotificationScreen()
                .equals(SiriusxmConstants.Screen.LINEAR_TUNER)) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, "onResume tune control");
            navigateToPlayingFragment(MediaConstants.CONST_NEXT_CHANNEL_MODE);
            mSiriusxmTuneControlPresenter.setSxmNotificationScreen(SiriusxmConstants.Screen.NONE);
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "onResume tune control error");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment Lifecycle method onAttach.
     * @param context : Object of Context.
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        TraceLog.log(Log.DEBUG, TAG, "onAttach");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_TUNE_CONTROL_FRAGMENT_ON_ATTACH);
    }

    /**
     * @brief Fragment Lifecycle method onDetach.
     */
    @Override
    public void onDetach() {
        super.onDetach();
        TraceLog.log(Log.DEBUG, TAG, "onDetach");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_TUNE_CONTROL_FRAGMENT_ON_DETACH);
    }

    /**
     * @brief Setting click listeners of the class.
     * @param view : Object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int viewId = view.getId();
        if (viewId == R.id.relative_layout_sxm_previous_icon) {
            TraceLog.log(Log.INFO, TAG, "onClick : Prev Channel Indicator Tapped()");
            mLogUtility.info(SiriusxmHmiLogIds.SXM_TUNE_CONTROL_FRAGMENT_ONCLICK_PREV_CHANNEL_INDICATOR_TRAPPED);
            navigateToPlayingFragment(MediaConstants.CONST_PREV_CHANNEL_MODE);

        } else if (viewId == R.id.relative_layout_sxm_next_icon) {
            TraceLog.log(Log.INFO, TAG, "onClick : Next Channel Indicator Tapped()");
            mLogUtility.info(SiriusxmHmiLogIds.SXM_TUNE_CONTROL_FRAGMENT_ONCLICK_NEXT_CHANNEL_INDICATOR_TRAPPED);
            navigateToPlayingFragment(MediaConstants.CONST_NEXT_CHANNEL_MODE);

        } else if (viewId == R.id.relative_layout_sxm_direct_tune_icon) {
            mDirectTuneCallback.addDirectTune();
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_TUNE_CONTROL_FRAGMENT_ONCLICK_CLICK_EVENT_NOT_HANDLED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify sxm screen navigation event.
     * @param screen : screen name.
     */
    @Override
    public void sxmScreenNavigationEvent(String screen) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, "sxmScreenNavigationEvent" + screen);
        SourceStateInfo stateInfo = mSiriusxmTuneControlPresenter.getCurrentSourceState();
        if (stateInfo.getSourceType() == Constants.SourceType.SIRIUS_XM) {
            switch (screen) {
                case SiriusxmConstants.Screen.DIRECT_TUNER:
                    mDirectTuneCallback.addDirectTune();
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, "sxmScreenNavigationEvent "
                            + "DIRECT_TUNER");
                    mSiriusxmTuneControlPresenter.setSxmNotificationScreen(SiriusxmConstants.Screen.NONE);
                    break;
                case SiriusxmConstants.Screen.LINEAR_TUNER:
                    navigateToPlayingFragment(MediaConstants.CONST_NEXT_CHANNEL_MODE);
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, "SxmScreenNavigationEvent "
                            + "LINEAR_TUNER");
                    mSiriusxmTuneControlPresenter.setSxmNotificationScreen(SiriusxmConstants.Screen.NONE);
                    break;
                case SiriusxmConstants.Screen.NOW_PLAYING:
                    mDirectTuneCallback.dismissDirectTune();
                    break;
                default:
                    TraceLog.log(Log.INFO, MediaConstants.TAG, "sxm Screen Navigation event not handled");
                    break;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify siriusxm channel change.
     * @param channelInfo : Object of ChannelInfo class.
     */
    @Override
    public void onNotifyCurrentChannelChange(ChannelInfo channelInfo) {
        TraceLog.entryLog();
        loadChannelIndex(channelInfo);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_TUNE_CONTROL_FRAGMENT_ON_NOTIFY_CURRENT_CHANNEL_CHANGE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load siriusxm program type and channel number.
     * @param channelInfo : Channel information of the currently playing channel.
     */
    private void loadChannelIndex(ChannelInfo channelInfo) {
        TraceLog.entryLog();
        if (channelInfo != null) {
            mChannelIndex = channelInfo.getChannelIndex();
            TraceLog.log(Log.INFO, TAG, "mChannelIndex" + mChannelIndex);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_TUNE_CONTROL_FRAGMENT_CHANNEL_INDEX, mChannelIndex);
            mSiriusxmTuneControlPresenter.setCurrentChannelIndexToHmi(mChannelIndex);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_TUNE_CONTROL_FRAGMENT_LOAD_CHANNEL_INDEX_CHANNEL_INFO_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method, navigate to SxmPlayingFragment
     * @param channelMode : Channel Mode, prev or next.
     */
    public void navigateToPlayingFragment(int channelMode) {
        mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, "SxmTuneControlFragment "
                + "navigateToPlayingFragment");
        if (mSiriusxmTuneControlPresenter != null) {
            mChannelIndex = mSiriusxmTuneControlPresenter
                    .nearChannelFinder(channelMode);
            mSiriusxmTuneControlPresenter.setCurrentChannelIndexToHmi(mChannelIndex);
        }
        TraceLog.log(Log.INFO, TAG, "mChannelIndex : " + mChannelIndex);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_TUNE_CONTROL_FRAGMENT_CHANNEL_INDEX,
                "navigateToPlayingFragment :" + mChannelIndex);
        if (mLinearTunerCallback != null) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, "SxmTuneControlFragment "
                    + "navigateToPlayingFragment mLinearTunerCallback");
            mLinearTunerCallback.doLinearTunerTransaction(mChannelIndex, channelMode, mDirectTuneCallback);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_TUNE_CONTROL_FRAGMENT_NAVIGATE_TO_PLAYING_FRAGMENT);
        }
    }
}