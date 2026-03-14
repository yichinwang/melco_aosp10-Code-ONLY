/**
 * @file        ISiriusxmPlayingModel.java
 * @brief       Interface for radio playing model
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;

/**
 * @brief This interface is for
 *        {@link SiriusxmPlayingModelImpl}.
 */
public interface ISiriusxmPlayingModel extends IMediaBaseModel {

    /**
     * @brief  Method to get the subscription status.
     * @return int : Status of the subscription.
     */
    int getSubscriptionStatus();

    /**
     * @brief  Method to get subscription status from service
     * @return int : To fetch the subscription status from the service.
     */
    int getSubscribeStatusService();

    /**
     * @brief  This method is used to show the subscription modal popup.
     * @return int : Status of the api call.
     */
    int showSubscriptionModal();

    /**
     * @brief Method to return the service state.
     * @return int : Service state.
     */
    int getServiceState();

    /**
     * @brief Method to set the playback controls pressed status to true or false.
     * @param replayPressed : Boolean value for Replay Button is pressed.
     */
    void setPlaybackPressed(boolean replayPressed);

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
     * @brief  This method is called to tune channel with direction of knob.
     * @param  direction : HardKeyDirection next or previous.
     * @param  step      : Step size.
     * @return int       : Api call status success or fail.
     */
    int tuneChannelWithStep(int direction, int step);
}
