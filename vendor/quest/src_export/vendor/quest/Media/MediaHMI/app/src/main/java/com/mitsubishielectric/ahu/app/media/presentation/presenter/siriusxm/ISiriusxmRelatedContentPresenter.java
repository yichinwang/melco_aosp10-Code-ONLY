/**
 * @file        ISiriusxmRelatedContentPresenter.java
 * @brief       This file contains the related content siriusxm presenter interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmRelatedContentFragment;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link SiriusxmRelatedContentPresenterImpl}.
 */
public interface ISiriusxmRelatedContentPresenter extends IMediaBasePresenter {

    /**
     * @brief  This method will call the api get the related channel list.
     * @return int : Api call status success or fail.
     */
    int getRelatedChannelList();

    /**
     * @breif Method to get status of subscription.
     * @return int : Status of subscription.
     */
    int getSubscribeModal();

    /**
     * @breif Method to get status of upgrade to listen method.
     * @return int: Status of subscription.
     */
    int getUpSellModal();

    /**
     * @brief  Method to get keySense value.
     * @return int : Returns keySense value.
     */
    int getKeySenseValue();

    /**
     * @brief  Method to tune channel.
     * @param  position : Position of the item in the list.
     * @return int : Tune status.
     */
    int tuneChannel(int position);

    /**
     * @brief  Method to get current playing ChannelInfo object.
     * @return ChannelInfo : Channel information.
     */
    ChannelInfo getCurrentChannelInfo();

    /**
     *  @breif Method to get signal state.
     */
    boolean getSignalState();

    /**
     * @brief Method to set the holder tile with respective contnets.
     * @param position          : Position of the View holder.
     * @param mRelated          : View holder object.
     * @param selectedPosition  : Highlighted item position.
     */
    void onBindRelatedViewHolderAtPosition(int position, SiriusxmRelatedContentFragment
            .RelatedContentAdapter.RelatedContentViewHolder mRelated, int selectedPosition);

    /**
     * @brief Method to set the channel list to the presenter.
     * @param relatedChannel : Related channel lists.
     */
    void setChannelList(List<ChannelInfo> relatedChannel);

    /**
     * @brief Method to set the onclick logic of the adapter.
     * @param adapterPosition : Position of the adapter list.
     */
    void onItemClick(int adapterPosition);

    /**
     * @brief  Method to return the channel list size.
     * @return int : size of the list.
     */
    int channelListSize();

    /**
     * @brief Method to update selected item position via Tune Knob.
     * @param selectedItemPosition : Selected item position.
     * @param isTuneKnobEnabled : Boolean value to enable/disable item selection.
     */
    void updateTuneKnobDetails(int selectedItemPosition, boolean isTuneKnobEnabled);
}
