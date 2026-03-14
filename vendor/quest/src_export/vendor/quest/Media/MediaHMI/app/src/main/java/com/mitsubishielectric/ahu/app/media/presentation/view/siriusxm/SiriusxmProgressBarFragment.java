/**
 * @file        SiriusxmProgressBarFragment.java
 * @brief       Fragment class used to show Siriusxm progress bar.
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmProgressBarPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmProgressBarPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LiveProgress;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.Locale;


/**
 * @brief This class contains the implementation of SiriusxmProgressBarFragment for showing
 *        progress bar.
 */
public class SiriusxmProgressBarFragment extends MediaBaseFragment implements ISiriusxmProgressBarView {
    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store siriusxm progress bar.
     */
    private SeekBar mSeekBar;

    /**
     * Variable to store Siriusxm progress text.
     */
    private TextView mTextProgressTime;

    /**
     * Variable to store object of ISiriusxmPlaybackControlPresenter.
     */
    private ISiriusxmProgressBarPresenter mSiriusxmProgressBarPresenter;

    /**
     * @brief Siriusxm Playback Control fragment Constructor.
     */
    public SiriusxmProgressBarFragment() {
        mSiriusxmProgressBarPresenter =
                new SiriusxmProgressBarPresenterImpl(this);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        initBaseFragment(mSiriusxmProgressBarPresenter);
    }

    /**
     * @brief  Fragment life cycle method onCreateView.
     * @param  inflater : Object of LayoutInflater.
     * @param  container : Object of ViewGroup.
     * @param  savedInstanceState : Object of Bundle.
     * @return View : Object of View.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_siriusxm_progress_bar, container, false);
        mSeekBar = view.findViewById(R.id.siriusxm_progress_bar);
        mTextProgressTime = view.findViewById(R.id.text_view_siriusxm_progress_time_stamp);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_PROGRESS_BAR_ONCREATE);
        mSeekBar.setMax(100);
        mSeekBar.setEnabled(false);
        mSiriusxmProgressBarPresenter.getCurrentLiveProgress();
        return view;
    }

    /**
     * @brief Method to update siriusxm progress bar timestamp text
     * @param timeStamp : Timestamp value to be displayed.
     */
    @Override
    public void updateTimeStamp(String timeStamp) {
        mTextProgressTime.setText(String.format(Locale.ENGLISH, "%s", timeStamp));
    }

    /**
     * @brief Method to handle the percent that is played.
     * @param playPercent : Percentage played of the total buffer.
     */
    @Override
    public void playPercentOfFilledBuffer(int playPercent) {
        mSeekBar.post(() -> mSeekBar.setProgress(playPercent));
    }

    /**
     * @brief Method to handle the total buffer size.
     * @param bufferPercent : Percentage buffer filled.
     */
    @Override
    public void totalBufferPercent(int bufferPercent) {
        mSeekBar.post(() -> mSeekBar.setSecondaryProgress(bufferPercent));
    }

    /**
     * @brief Method to update siriusxm progress bar liveTimestamp text
     */
    @Override
    public void updateLiveTimeStamp() {
        mTextProgressTime.setText(MediaUtils.getStringResource(getContext(),
                hmi.common.resources.R.string.media_siriusxm_widget_live_text));
    }

    /**
     * @brief This method is invoked when the view gets destroyed.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        LiveProgress liveProgress = new LiveProgress();
        liveProgress.setBufferFillPercentOfTotalBuffer(MediaConstants.CONST_ZERO);
        liveProgress.setPlayPercentOfTotalBuffer(MediaConstants.CONST_ZERO);
        liveProgress.setTimeToLive(MediaConstants.CONST_ZERO);
        liveProgress.setPlayPercentOfFilledBuffer(MediaConstants.CONST_ZERO);
        if (mSiriusxmProgressBarPresenter != null) {
            mSiriusxmProgressBarPresenter.onNotifyLiveProgressChange(liveProgress);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "onDestroyView : Progress presenter is null");
        }
    }
}
