/**
 * @file        ISiriusxmCategoryPresenter.java
 * @brief       This file contains the Siriusxm category interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Richu Alexander
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import android.net.Uri;
import android.os.Parcelable;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmCategoryFragment;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link SiriusxmCategoryPresenterImpl}.
 */
public interface ISiriusxmCategoryPresenter extends IMediaBasePresenter {

    /**
     * @brief  Method to get FilteredCategoryList list.
     * @param superCategoryName : Super category name to be passed to get the category list.
     * @return List<CategoryInfo/> : Returns list of category.
     */
    List<CategoryInfo> getFilteredCategoryHashList(String superCategoryName);

    /**
     * @brief  Method to get FilteredCategoryList list.
     * @param superCategoryName : Super category name to be passed to get the category list.
     */
    List<CategoryInfo> getFilteredCategoryList(String superCategoryName);

    /**
     * @brief  Method to get liveS sports channel list.
     */
    void getLiveSportsChannelList();

    /**
     * @brief  Method to get live sports channel list size.
     * @return int : live sports list size
     */
    int getLiveSportsChannelListSize();

    /**
     * @brief  This method is used to get the image uri for specified category.
     * @param  type : The type of image to be displayed (SiriusxmConstants.ImageType).
     * @param  superCategoryName : SuperCategoryName to be passed.
     * @return Uri: Image Uri of the specified category.
     */
    Uri getImageUriString(int type, String superCategoryName);

    /**
     * @brief Default function to notify siriusxm sports live channel data change.
     * @param channelInfoList : List of sports channel.
     */
    void onNotifyBrowseLiveSportsList(List<MetadataInfo> channelInfoList);

    /**
     * @brief Method to call the Category api.
     */
    void callCategoryApi();

    /**
     * @brief Method to call the updated list.
     */
    void updateList();

    /**
     * @brief Default function to notify siriusxm category data change.
     * @param categoryInfoList : List of category list.
     */
    void onNotifyBrowseCategoryList(List<CategoryInfo> categoryInfoList);

    /**
     * Method to get Category RecyclerView state.
     * @return recycler view state
     */
    Parcelable getCategoryRecyclerState(String type);

    /**
     *  Method to set category recycler view state.
     */
    void setCategoryRecyclerState(String type, Parcelable categoryRecyclerState);

    /**
     * @bried Method for setting the Category list.
     * @param categoryList :Category list.
     */
    void setCategoryList(List<CategoryInfo> categoryList);

    /**
     * @brief  Method to get Recycler row count.
     */
    int getRowCount();

    /**
     * @breif Method to check live sports game availability.
     * @return boolean : Status of live sports availability.
     */
    boolean isLiveSportsAvailable();

    /**
     * @breif Method to set live sports game availability.
     * @param isAvailable : Status of live sports availability.
     */
    void setLiveSportsAvailable(boolean isAvailable);

    /**
     * @brief Method to set the onBindView logic to the presenter.
     * @param holder : View holder object of the adapter class.
     * @param position : Position of the list.
     * @param mSuperCategoryName : Super category name.
     * @param sportsLiveCount : Live sports count
     * @param selectedPosition : Highlighted item position.
     */
    void onBindRepositoryRowViewAtPosition(SiriusxmCategoryFragment
                                                   .CategoryAdapter.CategoryViewHolder
                                                   holder, int position, String mSuperCategoryName,
                                           int sportsLiveCount, int selectedPosition);

    /**
     * @brief This method is called to notify Logo update event.
     */
    void onNotifyLogoUpdateEvent();

    /**
     * @brief Method to set the onclick logic of the adapter.
     * @param adapterPosition : Position of the adapter list.
     * @param mSuperCategoryName : Super category name.
     * @param mSportsLiveCount : Sports live count.
     */
    void onItemClick(int adapterPosition, String mSuperCategoryName, int mSportsLiveCount);

    /**
     * @brief Method to update selected item position via Tune Knob.
     * @param selectedItemPosition : Selected item position.
     * @param isTuneKnobEnabled : Boolean value to enable/disable item selection.
     */
    void updateTuneKnobDetails(int selectedItemPosition, boolean isTuneKnobEnabled);
}
