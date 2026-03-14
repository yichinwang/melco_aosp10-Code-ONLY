/**
 * @file        ISiriusxmSubCategorySportsLivePresenter.java
 * @brief       This file contains the sub category live sports interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Richu Alexander
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmSportsSubCategoryLiveSportsFragment;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link SiriusxmSubCategorySportsLivePresenterImpl}.
 */
public interface ISiriusxmSubCategorySportsLivePresenter extends IMediaBasePresenter {

    /**
     * @brief  Method to get ChannelInfo in the direct tune screen.
     * @return ChannelInfo : Channel information.
     */
    ChannelInfo getCurrentChannelInfo();

    /**
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    void playConfirmationTone(int toneType);

    /**
     * @brief This method is called to play Sound effects.
     * @param toneType : Type of tone to be played.
     */
    void playSoundEffect(int toneType);

    /**
     * @brief This method is called to play alert tone.
     * @param toneType : Type of tone to be played.
     */
    void playAlert(int toneType);

    /**
     * @brief  Method to get keySense value.
     * @return int : Returns keySense value.
     */
    int getKeySenseValue();

    /**
     * @brief  Method to tune channel.
     * @param  channelNumber : Channel number.
     * @return int : Tune status.
     */
    int tuneChannel(long channelNumber);

    /**
     * @brief  Method to get liveS sports channel list size.
     * @return int : Returns list of live sports channel list.
     */
    int getLiveSportChannelList();

    /**
     * @brief  Method to get live sports channel list.
     */
    void getLiveSportsChannelList();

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
     * @brief Default function to notify siriusxm sports live channel data change.
     * @param channelInfoList : List of sports channel.
     */
    void onNotifyBrowseLiveSportsList(List<MetadataInfo> channelInfoList);

    /**
     *  @breif Method to get signal state
     */
    boolean getSignalState();

    /**
     * @brief Default function to notify adapter change.
     */
    void onNotifyAdapter();

    /**
     * @bried Method for setting the live channel list.
     * @param metadataInfo :Live sports Channel list
     */
    void setLiveSportsList(List<MetadataInfo> metadataInfo);

    /**
     * @brief  Method to get Recycler row count.
     * @return int: Returns the row count.
     */
    int getRowCount();

    /**
     * @param adapterPosition : Position of the adapter list.
     * @brief Method to set the onclick logic of the adapter.
     */
    void onItemClick(int adapterPosition);

    /**
     * @brief Method to set the onBindView logic of the presenter.
     * @param holder : View holder object of the adapter class.
     * @param position : Position of the list.
     * @param selectedPosition : Highlighted item position.
     */
    void onBindRepositoryRowViewAtPosition(SiriusxmSportsSubCategoryLiveSportsFragment
                                                   .SiriusxmSportsSubCategoryLiveSportsAdapter
                                                   .SiriusxmSportsSubCategoryLiveSportsViewHolder holder, int position,
                                           int selectedPosition);

    /**
     * @brief Method to update selected item position via Tune Knob.
     * @param selectedItemPosition : Selected item position.
     * @param isTuneKnobEnabled : Boolean value to enable/disable item selection.
     */
    void updateTuneKnobDetails(int selectedItemPosition, boolean isTuneKnobEnabled);
}
