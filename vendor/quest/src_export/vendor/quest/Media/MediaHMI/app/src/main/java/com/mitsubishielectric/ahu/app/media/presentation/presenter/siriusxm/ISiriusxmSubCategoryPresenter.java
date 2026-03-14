/**
 * @file        ISiriusxmSubCategoryPresenter.java
 * @brief       This file contains the sub category interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Richu Alexander
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import android.net.Uri;
import android.os.Parcelable;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmSubCategoryFragment;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link SiriusxmSubCategoryPresenterImpl}.
 */
public interface ISiriusxmSubCategoryPresenter extends IMediaBasePresenter {

    /**
     * @brief  Method to get ChannelInfo in the direct tune screen.
     * @return ChannelInfo : Channel information.
     */
    ChannelInfo getCurrentChannelInfo();

    /**
     * @brief  Method to tune channel.
     * @param  channelNumber : Channel number.
     * @return int : Tune status.
     */
    int tuneChannel(long channelNumber);

    /**
     * @brief  This method is used to get the image uri for specified channel.
     * @param  type : The type of image to be displayed (SiriusxmConstants.ImageType).
     * @param  channelNumber : The channel number.
     * @return Uri: Image Uri of the specified channel.
     */
    Uri getImageUriString(int type, long channelNumber);

    /**
     * @brief  Method to get filtered channel list.
     * @param superCategoryName : Super category name to be passed to get the channel list.
     * @param categoryName : Category name to be passed to get the channel list.
     */
    void getFilteredChannelList(String superCategoryName, String categoryName);

    /**
     * @brief  Method to get keySense value.
     * @return int : Returns keySense value.
     */
    int getKeySenseValue();

    /**
     * @brief Default function to notify siriusxm channel data change.
     * @param channelInfoList : List of channel list.
     */
    void onNotifyBrowseChannelList(List<ChannelInfo> channelInfoList);

    /**
     * @brief Default function to notify siriusxm channel tune change.
     */
    void onNotifyBrowseChannelChange();

    /**
     * @brief Function to notify siriusxm signal change.
     * @param state : State of the signal
     */
    void onNotifySignalStateChangeEvent(boolean state);

    /**
     * @brief Method to get Category RecyclerView state.
     * @return String : Recycler view state
     */
    Parcelable getCategoryRecyclerState(String type);

    /**
     *  @brief Method to set category recycler view state.
     */
    void setCategoryRecyclerState(String type, Parcelable categoryRecyclerState);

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
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    void playConfirmationTone(int toneType);

    /**
     *  @breif Method to get signal state
     */
    boolean getSignalState();

    /**
     * @breif Method to get status of subscription.
     * @return int : Status of subscription.
     */
    int getSubscribeModal();

    /**
     * @breif Method to get status of upgrade to listen method.
     * @return status of subscription.
     */
    int getUpSellModal();

    /**
     * @bried Method for setting the SubCategory list.
     * @param channelInfo :Channel list
     */
    void setSubCategoryList(List<ChannelInfo> channelInfo);

    /**
     * @brief  Method to get Recycler row count.
     * @return int : Returns the row count.
     */
    int getRowCount();

    /**
     * @brief Method to set the onBindView logic of the presenter.
     * @param holder : View holder object of the adapter class.
     * @param position : Position of the list.
     * @param selectedPosition : Highlighted item position.
     */
    void onBindRepositoryRowViewAtPosition(SiriusxmSubCategoryFragment.SiriusxmSubCategoryAdapter
                                                   .SiriusxmSubCategoryViewHolder holder, int position,
                                           int selectedPosition);

    /**
     * @brief Method to set the onclick logic of the adapter.
     * @param adapterPosition : Position of the adapter list.
     */
    void onItemClick(int adapterPosition);

    /**
     * @brief This method is called to notify Logo update event.
     */
    void onNotifyLogoUpdateEvent();

    /**
     * @brief Method to update selected item position via Tune Knob.
     * @param selectedItemPosition : Selected item position.
     * @param isTuneKnobEnabled : Boolean value to enable/disable item selection.
     */
    void updateTuneKnobDetails(int selectedItemPosition, boolean isTuneKnobEnabled);
}
