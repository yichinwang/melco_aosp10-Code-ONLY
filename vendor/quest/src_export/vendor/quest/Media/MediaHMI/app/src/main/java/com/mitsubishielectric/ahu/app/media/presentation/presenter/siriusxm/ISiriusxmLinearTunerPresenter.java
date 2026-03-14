/**
 * @file        ISiriusxmLinearTunerPresenter.java
 * @brief       This file contains Siriusxm Linear Tuner Presenter interface methods.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Abhijith.
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.holders.LinearTunerNormalHolder;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;

import java.util.List;

/**
 * @brief This interface is for SiriusxmLinearTunerPresenterImpl class.
 */
public interface ISiriusxmLinearTunerPresenter extends IMediaBasePresenter {

    /**
     * @brief Method to request channel list.
     */
    void getChannelList();

    /**
     * @brief Callback Method on Success after requesting getChannelList.
     * @param channelInfoList : ChannelInfo List.
     */
    void onNotifyGetChannelListSuccess(List<ChannelInfo> channelInfoList);

    /**
     * @brief Callback Method on Failure after requesting getChannelList.
     * @param errorMsg : Error message during failure on getting channel list.
     */
    void onNotifyGetChannelListFailure(String errorMsg);

    /**
     * @brief  Method to get currently tuned channel index.
     * @return int : Channel index.
     */
    int getChannelIndex();

    /**
     * @brief Initialize the Runnable.
     *        Involvement in tracking IDLE STATE and once time elapsed,
     *        navigate back to Now Playing Screen.
     */
    void setUpRunnable();

    /**
     * @brief  Method to get keySense value.
     * @return int : Returns keySense value.
     */
    int getKeySenseValue();

    /**
     * @brief Method to notify status after tune channel initiated.
     * @param status : Tune status of the particular channel.
     */
    void onNotifyTuneChannelStatus(int status);

    /**
     * @brief Method to release resources of SiriusXmLinearTunerModel.
     */
    void releaseModelResource();

    /**
     * @brief Method for binding recycler view view holder operation.
     * @param linearTunerNormalHolder : LinearTunerNormalHolder instance.
     * @param position : Item position.
     */
    void onBindRowViewAtPosition(LinearTunerNormalHolder linearTunerNormalHolder, int position);

    /**
     * @brief  Method for getting total item count.
     * @return int : Recycler view total view count.
     */
    int getRowsCount();

    /**
     * @brief  Method, returns for returning view type.
     *         VIEW_TYPE_NORMAL for Normal Tiles and
     *         VIEW_TYPE_GAP for TRANSPARENT GAP, representing last channel in a List.
     * @return int : Item View Type Position.
     */
    int getRowViewType(int position);

    /**
     * @brief Method for handling each recycler view item click.
     * @param adapterPosition : Item position.
     */
    void onItemClick(int adapterPosition);

    /**
     * @brief Initialize the Handler.
     */
    void initHandler();

    /**
     * @brief Start the runnable for tracking IDLE time.
     */
    void startTrackingIdleState();

    /**
     * @brief Remove Runnable from Handler.
     */
    void stopTrackingIdleState();

    /**
     * @brief Method to find the index of next/previous channel from current channel index.
     */
    void nextPreChannelFinder();

    /**
     * @brief Method for setting channel index and direction - ie, previous or next.
     * @param channelIndex : Current channel index.
     * @param direction : Direction of initial scroll.
     */
    void setChannelModeIndex(int channelIndex, int direction);

    /**
     * @brief  Method to get channel list size.
     * @return int : List size.
     */
    int getChannelListSize();

    /**
     * @brief Method to clean up resources - listeners, adapter, list, handler.
     */
    void cleanUpResources();

    /**
     * @brief Method to remove tune delay runnable from handler.
     */
    void removeTunerCallbacksAndMessages();

    /**
     * @brief Method for tuning to a channel while linear tuner item is in focus.
     * @param realPosition : Item position.
     */
    void onFocusChannelTuning(int realPosition);

    /**
     * @brief  Method to set current scroll status.
     * @param  scrollStatus : Is scrolling or not.
     */
    void setIsScrolling(boolean scrollStatus);

    /**
     * @brief This method will notify the signal state - ie: available or not.
     * @param availability : Boolean availability true or false.
     */
    void onNotifySignalStateChangeEvent(boolean availability);

    /**
     * @brief Method for tuning to a channel while linear tuner item is in tuned using HardKey.
     * @param realPosition : Item position.
     */
    void onTuneKnobTuneChannel(int realPosition);

    /**
     * @brief Method for notify channel list change event.
     * @param channelInfoList : Channel info list.
     */
    void onNotifyChannelListChange(List<ChannelInfo> channelInfoList);
}
