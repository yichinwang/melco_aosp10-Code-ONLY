/**
 * @file        SiriusxmTuneControlPresenterImpl.java
 * @brief       This file contains the TuneControl presenter implementation.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.ISiriusxmTuneControlModel;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.SiriusxmTuneControlModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmTuneControlView;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation of siriusxm TuneControl Presenter class.
 *        This class contains the implementation for siriusxm tune control presenter class.
 */
public class SiriusxmTuneControlPresenterImpl extends MediaBasePresenterImpl
        implements ISiriusxmTuneControlPresenter {

    /**
     * Variable to store the object of ISiriusxmTuneControlView.
     */
    private ISiriusxmTuneControlView mSiriusxmTuneControlView;

    /**
     * Variable to store the object of ISiriusxmTuneControlModel.
     */
    private ISiriusxmTuneControlModel mSiriusxmTuneControlModel;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief SiriusxmTuneControlPresenterImpl constructor.
     * @param siriusxmTuneControlView : Object of ISiriusxmTuneControlView.
     */
    public SiriusxmTuneControlPresenterImpl(ISiriusxmTuneControlView siriusxmTuneControlView) {
        mSiriusxmTuneControlView = siriusxmTuneControlView;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mSiriusxmTuneControlModel = new SiriusxmTuneControlModelImpl(this);
        // Initialize media base presenter class.
        initBasePresenter(mSiriusxmTuneControlView, mSiriusxmTuneControlModel);
    }

    /**
     * @brief  Method to get current siriusxm channel info.
     * @return ChannelInfo : Return channelInfo object.
     */
    @Override
    public ChannelInfo getCurrentChannelInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_TUNE_CONTROL_PRESENTER_GET_CURRENT_CHANNEL_INFO);
        return mSiriusxmTuneControlModel.getCurrentChannelInfo();
    }

    /**
     * @brief Callback method to notify siriusxm station change.
     * @param channelInfo : Current playing channel info.
     */
    @Override
    public void onNotifyCurrentChannelChange(ChannelInfo channelInfo) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_TUNE_CONTROL_PRESENTER_ONNOTIFY_CURRENT_CHANNEL_CHANGE);
        mSiriusxmTuneControlModel.setNowPlayUpdateReceiveFlag(false);
        mSiriusxmTuneControlView.onNotifyCurrentChannelChange(channelInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    @Override
    public void sxmScreenNavigationEvent(String screen) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, "SxmTuneContlPresentImpl sxmScreenNavigationEvent"
                + screen);
        mSiriusxmTuneControlView.sxmScreenNavigationEvent(screen);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to get channel index change if channel index = -1
     *        in Linear Tuner.-1 Occurs in case if channel list is null and not updated.
     * @return int : Return Channel index value.
     */
    @Override
    public int getCurrentUpdatedChannelIndex() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_TUNE_CONTROL_PRESENTER_GET_CURRENT_CHANNEL_INFO);
        return mSiriusxmTuneControlModel.getCurrentChannelIndex();
    }

    /**
     * @brief This method is used to get the flag value which is used to check if
     *        NowPlayUpdateEvent is triggered.
     * @return boolean : Returns flag value
     */
    @Override
    public boolean getNowPlayUpdateReceiveFlag() {
        return mSiriusxmTuneControlModel.getNowPlayUpdateReceiveFlag();
    }

    /**
     * @brief This method is to set current channel index to HmiData.
     * @param channelIndex : Current channel index.
     */
    @Override
    public void setCurrentChannelIndexToHmi(int channelIndex) {
        mSiriusxmTuneControlModel.setCurrentChannelIndexToHmi(channelIndex);
    }

    /**
     * @brief     Method to find nearest available channel index, in case of invalid channel number.
     * @param     seekDirection : Seek direction (next/previous).
     * @return    int : Channel index.
     */
    @Override
    public int nearChannelFinder(int seekDirection) {
        return mSiriusxmTuneControlModel.nearChannelFinder(seekDirection);
    }
}
