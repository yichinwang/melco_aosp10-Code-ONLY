/**
 * @file        SiriusxmPlayingPresenterImpl.java
 * @brief       This file contains the playing siriusxm presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import android.os.CountDownTimer;
import android.os.Handler;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.ISiriusxmPlayingModel;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.SiriusxmPlayingModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmPlayingView;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Implementation of siriusxm playing presenter class.
 *        This class contain implementation for siriusxm Playing Presenter class.
 */
public class SiriusxmPlayingPresenterImpl extends MediaBasePresenterImpl
        implements ISiriusxmPlayingPresenter {

    /**
     * Variable to store the object of ui update handler.
     */
    private final Handler mUiHandler;

    /**
     * Variable to store object of ISiriusxmPlayingView.
     */
    private ISiriusxmPlayingView mSiriusxmPlayingView;

    /**
     * Variable to store object of ISiriusxmPlayingModel.
     */
    private ISiriusxmPlayingModel mSiriusxmPlayingModel;

    /**
     * LogUtility Instance.
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store the object of current channel info
     */
    private ChannelInfo mCurrentChannelInfo;

    /**
     * Variable to store CountDownTimer.
     */
    private CountDownTimer mCountDownTimer = new CountDownTimer(SiriusXmConstants.SIRIUSXM_PROGRESS_BAR_TIMER,
                                         SiriusXmConstants.SIRIUSXM_TIMER_INTERVAL) {
        @Override
        public void onTick(long millisUntilFinished) {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        @Override
        public void onFinish() {
            if (mSiriusxmPlayingView != null) {
                mSiriusxmPlayingView.removeProgressBar();
            }
        }
    };

    /**
     * @brief SiriusxmPlayingPresenterImpl constructor.
     * @param siriusxmPlayingView : object of ISiriusxmPlayingView.
     */
    public SiriusxmPlayingPresenterImpl(ISiriusxmPlayingView siriusxmPlayingView) {
        mSiriusxmPlayingView = siriusxmPlayingView;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mSiriusxmPlayingModel = new SiriusxmPlayingModelImpl(this);
        // Initialize media base presenter class
        initBasePresenter(mSiriusxmPlayingView, mSiriusxmPlayingModel);
        mUiHandler = new Handler();
    }

    /**
     * @brief Method is used to notify siriusxm channel change.
     */
    @Override
    public void onNotifyChannelChange(ChannelInfo channelInfo) {
        if (mCurrentChannelInfo != null && channelInfo != null) {
            TraceLog.log(Log.INFO, TAG, "nowplay previous channel info"
                    + mCurrentChannelInfo.getChannelNumber()
                    + "current channel info" + channelInfo.getChannelNumber());
            if (mCurrentChannelInfo.getChannelNumber() != channelInfo.getChannelNumber()) {
                mSiriusxmPlayingView.addSeekbarControlFragment();
                mSiriusxmPlayingView.removeProgressBar();
                mSiriusxmPlayingView.removeBackgroundColor();
            } else {
                TraceLog.log(Log.INFO, TAG, "channel changed");
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "onNotifyChannelChange : channel info null");
        }
        mCurrentChannelInfo = channelInfo;
        checkSubscriptionStatus();
    }

    /**
     * @brief Method is used to subscription status of the user.
     */
    @Override
    public void getSubscribeStatusService() {
        mSiriusxmPlayingModel.getSubscribeStatusService();
    }

    /**
     * @brief Method to check the subscription status of the user.
     */
    @Override
    public void checkSubscriptionStatus() {
        if (mSiriusxmPlayingView.getScreenSize() == CommonControlConstants.ScreenSize.SEVEN_INCH) {
            if (mSiriusxmPlayingModel.getServiceState() == SiriusxmConstants.ServiceState.READY) {
                int status = mSiriusxmPlayingModel.getSubscriptionStatus();
                TraceLog.log(Log.INFO, TAG, "Siriusxm  user subscription status : " + status);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYING_PRESENTER_CHECK_SUBSCRIPTION_STATUS,
                        status);
                if (status == SiriusxmConstants.SubscriptionStatus.NOT_SUBSCRIBED) {
                    mSiriusxmPlayingView.showSubscribeButton();
                } else {
                    mSiriusxmPlayingView.hideSubscribeButton();
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "Siriusxm  Service is not ready");
                mSiriusxmPlayingView.hideSubscribeButton();
            }
        } else if (mSiriusxmPlayingView.getScreenSize()
                == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mSiriusxmPlayingView.getScreenSize()
                == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            enableRelatedIcon();
        } else {
            TraceLog.log(Log.INFO, TAG, "Screen size other than available ones");
        }
    }

    /**
     * @brief Method to enable/disable related icon
     */
    public void enableRelatedIcon() {
        if (mSiriusxmPlayingModel.getServiceState() == SiriusxmConstants.ServiceState.READY) {
            int status = mSiriusxmPlayingModel.getSubscriptionStatus();
            TraceLog.log(Log.INFO, TAG, "Siriusxm  user subscription status : " + status);
            mSiriusxmPlayingView.showRelatedIcon(status
                    == SiriusxmConstants.SubscriptionStatus.SUBSCRIBED);
        } else {
            TraceLog.log(Log.INFO, TAG, "Siriusxm  Service is not ready");
            mSiriusxmPlayingView.showRelatedIcon(false);
        }
    }


    /**
     * @brief  This method is used to show the subscription modal popup.
     * @return int : Status of the api call.
     */
    @Override
    public int showSubscriptionModal() {
        return mSiriusxmPlayingModel.showSubscriptionModal();
    }

    /**
     * @brief This method is notified when there is change in siriusxm service state.
     * @param state : State of the service.
     */
    @Override
    public void onNotifyServiceStateReady(int state) {
        mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYING_PRESENTER_ON_NOTIFY_SERVICE_STATE,
                "onNotifyServiceStateReady :" + state);
        if (state == SiriusxmConstants.ServiceState.READY) {
            checkSubscriptionStatus();
        } else {
            TraceLog.log(Log.INFO, TAG, "Siriusxm Service state is stopped");
        }
    }

    /**
     * @brief This method will notify subscription status change.
     * @param subscriptionStatus : Subscription status change.
     *                             SubscriptionStatus[Error, Subscribed, NotSubscribed].
     */
    @Override
    public void onNotifySubscriptionStatusChange(int subscriptionStatus) {
        checkSubscriptionStatus();
    }

    /**
     * @brief Method to start the timer task for showing progress bar.
     */
    @Override
    public void startTimer() {
        TraceLog.entryLog();
        mCountDownTimer.start();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to kill the timer task.
     */
    @Override
    public void killTimer() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYING_PRESENTER_ON_NOTIFY_SERVICE_STATE, "killTimer handled");
        // Stop the timer, if it's not already null
        if (mCountDownTimer != null) {
            mCountDownTimer.cancel();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the playback controls pressed status to true or false.
     * @param replayPressed : Boolean value for Replay Button is pressed.
     */
    @Override
    public void setPlaybackPressed(boolean replayPressed) {
        mSiriusxmPlayingModel.setPlaybackPressed(replayPressed);
    }

    /**
     * @brief This method will notify the related channel list.
     * @param channelInfoList : The list containing the details of related channels.
     */
    @Override
    public void onNotifyRelatedChannelList(List<ChannelInfo> channelInfoList) {
        mUiHandler.post(() -> mSiriusxmPlayingView.onNotifyRelatedChannelList(channelInfoList));
    }

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    @Override
    public void sxmScreenNavigationEvent(String screen) {
        mSiriusxmPlayingView.sxmScreenNavigationEvent(screen);
    }

    /**
     * @brief This method will notify antenna state change.
     * @param isAntennaAvailable : Antenna available or not.
     */
    @Override
    public void onNotifyAntennaStateChangeEvent(boolean isAntennaAvailable) {
        mSiriusxmPlayingView.onNotifyAntennaStateEvent(isAntennaAvailable);
    }

    /**
     * @brief This method is called to notify Logo update event.
     * @param logoItemType : The type of logo currently updated.
     */
    @Override
    public void onNotifyLogoUpdateEvent(int logoItemType) {
        mSiriusxmPlayingView.onNotifyLogoUpdateEvent(logoItemType);
    }

    /**
     * @brief This method is used to set the replay toggle state.
     * @param state : State of the replay button.ie ON/OFF.
     */
    @Override
    public void setReplayToggleState(boolean state) {
        mSiriusxmPlayingModel.setReplayToggleState(state);
    }

    /**
     * @brief  This method is used to get the replay toggle state.
     * @return boolean : State of the replay button.ie ON/OFF.
     */
    @Override
    public boolean getReplayToggleState() {
        return mSiriusxmPlayingModel.getReplayToggleState();
    }

    /**
     * @brief This method will notify the signal is available or not.
     * @param availability : Boolean availability true or false.
     */
    @Override
    public void onNotifySignalStateChangeEvent(boolean availability) {
        mSiriusxmPlayingView.onNotifySignalStateChangeEvent(availability);
    }

    /**
     * @brief This method is called to notify Logo update event.
     */
    @Override
    public void onNotifyDirectTuneLogoUpdateEvent() {
        mSiriusxmPlayingView.onNotifyDirectTuneLogoUpdateEvent();
    }

    /**
     * @brief This method is used to notify direct tune when metadata of selected channel changes.
     * @param metaData : Metadata information.
     */
    @Override
    public void onNotifyDirectTuneLiveMetaData(MetaData metaData) {
        mSiriusxmPlayingView.onNotifyDirectTuneLiveMetaData(metaData);
    }

    /**
     * @brief This method is used to notify direct tune when channel list changes.
     */
    @Override
    public void onNotifyChannelListChange() {
        mSiriusxmPlayingView.onNotifyChannelListChange();
    }

    /**
     * @brief This method is used to notify related list API error.
     */
    @Override
    public void onNotifyRelatedListApiError() {
        mSiriusxmPlayingView.onNotifyRelatedListApiError();
    }

    /**
     * @brief Method to kill the timer task.
     */
    @Override
    public void cancelRelatedAsyncTask() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYING_PRESENTER_ON_NOTIFY_SERVICE_STATE, "cancelRelatedAsyncTask");
        mSiriusxmPlayingModel.cancelRelatedAsyncTask();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to notify Emma fault event.
     * @param faultEventType : Fault Event Type.
     */
    @Override
    public void onNotifyFaultEvent(int faultEventType) {
        TraceLog.log(Log.INFO, TAG, "onNotifyFaultEvent: " + faultEventType);
        if (faultEventType == SiriusxmConstants.FaultEvent.SAT_MODULE_ERROR) {
            mSiriusxmPlayingView.hideSubscribeButton();
        } else {
            TraceLog.log(Log.INFO, TAG, "unhandled fault event");
        }
    }

    /**
     * @brief  This method is called to tune channel with direction of knob.
     * @param  direction : HardKeyDirection next or previous.
     * @param  step      : Step size.
     * @return int       : Api call status success or fail.
     */
    @Override
    public int tuneChannelWithStep(int direction, int step) {
        return mSiriusxmPlayingModel.tuneChannelWithStep(direction, step);
    }
}