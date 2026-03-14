/**
 * @file        ISiriusxmPlayingPresenter.java
 * @brief       This file contains the playing siriusxm presenter interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioMetadataPresenterImpl;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link RadioMetadataPresenterImpl}.
 */
public interface ISiriusxmPlayingPresenter extends IMediaBasePresenter {
    /**
     * @brief Default function to notify siriusxm channel change.
     * @param channelInfo : object of ChannelInfo.
     */
    void onNotifyChannelChange(ChannelInfo channelInfo);

    /**
     * @brief Method to check the subscription status of the user.
     */
    void checkSubscriptionStatus();

    /**
     * @brief Method to get the subscription status of the user.
     */
    void getSubscribeStatusService();

    /**
     * @brief  This method is used to show the subscription modal popup.
     * @return int : Status of the api call.
     */
    int showSubscriptionModal();

    /**
     * @brief This method is notified when there is change in siriusxm service state.
     * @param state : State of the service.
     */
    void onNotifyServiceStateReady(int state);

    /**
     * @brief This method will notify subscription status change.
     * @param subscriptionStatus : Subscription status change.
     *                             SubscriptionStatus[Error, Subscribed, NotSubscribed].
     */
    void onNotifySubscriptionStatusChange(int subscriptionStatus);

    /**
     * @brief Method to start the timer task for showing progress bar.
     */
    void startTimer();

    /**
     * @brief Method to kill the timer task.
     */
    void killTimer();

    /**
     * @brief Method to set the playback controls pressed status to true or false.
     * @param replayPressed : Boolean value for Replay Button is pressed.
     */
    void setPlaybackPressed(boolean replayPressed);

    /**
     * @brief This method will notify the related channel list.
     * @param channelInfoList : The list containing the details of related channels.
     */
    void onNotifyRelatedChannelList(List<ChannelInfo> channelInfoList);

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    void sxmScreenNavigationEvent(String screen);

    /**
     * @brief This method will notify antenna state change.
     * @param isAntennaAvailable : Antenna available or not.
     */
    void onNotifyAntennaStateChangeEvent(boolean isAntennaAvailable);

    /**
     * @brief This method is called to notify Logo update event.
     * @param logoItemType : The type of logo currently updated.
     */
    void onNotifyLogoUpdateEvent(int logoItemType);

    /**
     * @brief This method is used to set the replay toggle state.
     * @param state : State of the replay button.ie ON/OFF.
     */
    void setReplayToggleState(boolean state);

    /**
     * @brief  This method is used to get the replay toggle state.
     * @return boolean : State of the replay button.ie ON/OFF.
     */
    boolean getReplayToggleState();

    /**
     * @brief Method to cancel related async task if it is running.
     */
    void cancelRelatedAsyncTask();

    /**
     * @brief This method will notify the signal state - ie: available or not.
     * @param availability : Boolean availability true or false.
     */
    void onNotifySignalStateChangeEvent(boolean availability);

    /**
     * @brief This method is called to notify Logo update event.
     */
    void onNotifyDirectTuneLogoUpdateEvent();

    /**
     * @brief This method is used to notify direct tune when metadata of selected channel changes.
     * @param metaData : Metadata information.
     */
    void onNotifyDirectTuneLiveMetaData(MetaData metaData);

    /**
     * @brief Method for notify channel list change event.
     */
    void onNotifyChannelListChange();

    /**
     * @brief Method to notify related list API error.
     */
    void onNotifyRelatedListApiError();

    /**
     * @brief This method is to notify Emma fault event.
     * @param faultEventType : Fault Event Type.
     */
    void onNotifyFaultEvent(int faultEventType);

    /**
     * @brief  This method is called to tune channel with direction of knob.
     * @param  direction : HardKeyDirection next or previous.
     * @param  step      : Step size.
     * @return int       : Api call status success or fail.
     */
    int tuneChannelWithStep(int direction, int step);
}
