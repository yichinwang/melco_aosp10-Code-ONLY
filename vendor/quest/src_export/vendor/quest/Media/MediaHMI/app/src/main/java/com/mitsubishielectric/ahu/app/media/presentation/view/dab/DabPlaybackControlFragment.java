/**
 * @file        DabPlaybackControlFragment.java
 * @brief       This file contains the implementation of playback controls of Dab fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Karthika K S
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab;

import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioPlaybackControlPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioPlaybackControlPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioPlaybackControlView;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation for Dab PlaybackControlFragment class.
 *        DabPlaybackControlFragment contains the implementations for Playback controls like
 *        Seek Up, Seek Down etc. And also extends MediaBaseFragment class.
 */
public class DabPlaybackControlFragment extends MediaBaseFragment implements
        IRadioPlaybackControlView, View.OnClickListener {

    /**
     * Constant to indicate invalid skip status
     */
    private static final int CONST_INVALID_SKIP_STATUS = -1;

    /**
     * Interface of PlaybackControlPresenter.
     */
    private IRadioPlaybackControlPresenter mDabPlaybackControlPresenter;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief Dab Playback Control fragment Constructor.
     */
    public DabPlaybackControlFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mDabPlaybackControlPresenter = new RadioPlaybackControlPresenterImpl(this);
        initBaseFragment(mDabPlaybackControlPresenter);
    }

    /**
     * @brief  Fragment life cycle method onCreateView.
     * @param  inflater           : Object of LayoutInflater.
     * @param  container          : Object of ViewGroup.
     * @param  savedInstanceState : Object of Bundle.
     * @return View               : Return View.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        TraceLog.entryLog();
        View view = inflater.inflate(R.layout.fragment_dab_playback_control, container, false);
        // Get play controls from view and add click listeners
        RelativeLayout relativeLayoutNextButton = view.findViewById(R.id.relative_layout_play_control_next);
        RelativeLayout relativeLayoutPreviousButton = view.findViewById(R.id.relative_layout_play_control_previous);
        relativeLayoutNextButton.setOnClickListener(DabPlaybackControlFragment.this);
        relativeLayoutPreviousButton.setOnClickListener(DabPlaybackControlFragment.this);
        AsyncTask.execute(() -> mDabPlaybackControlPresenter.clearFilteredStationList(RadioConstants.Band.BAND_DAB));
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Setting click listeners of the class.
     * @param view : Object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int status = CONST_INVALID_SKIP_STATUS;
        int currentIndex = mDabPlaybackControlPresenter.getDabCurrentStationPosition();
        TraceLog.log(Log.INFO, TAG, "Current station index = " + currentIndex);
        if (view.getId() == R.id.relative_layout_play_control_next) {
            unMuteAudio();
            status = mDabPlaybackControlPresenter.skipStation(RadioConstants.Direction.DIRECTION_UP,
                    currentIndex, MediaConstants.CONST_ONE);
        } else if (view.getId() == R.id.relative_layout_play_control_previous) {
            unMuteAudio();
            status = mDabPlaybackControlPresenter.skipStation(RadioConstants.Direction.DIRECTION_DOWN,
                    currentIndex, MediaConstants.CONST_ONE);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Event not handled");
        }

        TraceLog.log(Log.INFO, TAG, "Skip station status :" + status);
        mLogUtility.info(DabHmiLogIds.DAB_PLAYBACK_CONTROL_FRAGMENT_SKIP_STATION_STATUS, status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        super.onTuneKnobScrolledRight(stepSize);
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Tune knob scroll right in dab play control");
        int currentFragment = mDabPlaybackControlPresenter.getCurrentFragment();
        TraceLog.log(Log.INFO, TAG, "Current Fragment in Dab Play Control Frag"
                + currentFragment);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_DAB_PLY_BCK_FRGMNT_TUNEKNOB_RIGHT,
                mDabPlaybackControlPresenter.getCurrentFragment());
        // Checking whether the current fragment is visible or not.
        if ((currentFragment == MediaConstants.FragmentsTag.PLAYING_FRAGMENT)
                || (currentFragment == MediaConstants.FragmentsTag.SOURCE_FRAGMENT)) {
            // Event of scroll right.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll right action in playback");
            unMuteAudio();
            // Change to next station.
            int currentIndex = mDabPlaybackControlPresenter.getDabCurrentStationPosition();
            mDabPlaybackControlPresenter.skipStation(RadioConstants.Direction.DIRECTION_UP, currentIndex, stepSize);
        } else {
            // Event of scroll right.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll right action not required:"
                    + currentFragment);
        }
        mDabPlaybackControlPresenter.setSeekProgress(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        super.onTuneKnobScrolledLeft(stepSize);
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Tune knob scroll left in dab play control");
        int currentFragment = mDabPlaybackControlPresenter.getCurrentFragment();
        TraceLog.log(Log.INFO, TAG, "Current Fragment in Dab Play Control Frag"
                + currentFragment);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_DAB_PLY_BCK_FRGMNT_TUNEKNOB_LEFT,
                mDabPlaybackControlPresenter.getCurrentFragment());
        // Checking whether the current fragment is visible or not.
        if ((currentFragment == MediaConstants.FragmentsTag.PLAYING_FRAGMENT)
                || (currentFragment == MediaConstants.FragmentsTag.SOURCE_FRAGMENT)) {
            // Event of scroll left.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll left action in playback");
            unMuteAudio();
            // Change to previous station.
            int currentIndex = mDabPlaybackControlPresenter.getDabCurrentStationPosition();
            mDabPlaybackControlPresenter.skipStation(RadioConstants.Direction.DIRECTION_DOWN, currentIndex, stepSize);
        } else {
            // Event of scroll left.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll left action not required:"
                    + currentFragment);
        }
        mDabPlaybackControlPresenter.setSeekProgress(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unmute audio while tunning if it is in mute state.
     */
    private void unMuteAudio() {
        TraceLog.entryLog();
        mDabPlaybackControlPresenter.requestRadioMuteState();
        TraceLog.exitLog();
    }

}
