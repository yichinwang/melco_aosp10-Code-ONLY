/**
 * @file      ISiriusxmCategoryModel.java
 * @brief     Interface model class for updating Sirius browse category list
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Richu
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import android.net.Uri;
import android.os.Parcelable;

import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link SiriusxmCategoryModelImpl}.
 */
public interface ISiriusxmCategoryModel extends IMediaBaseModel {

    /**
     * @brief  Method to get Sirius Browse filtered categoryInfo list.
     * @param superCategoryName : Super category list name to be passed to get the category list.
     * @return List<CategoryInfo /> : Returns CategoryInfo as list.
     */
    List<CategoryInfo> getFilteredCategoryHashList(String superCategoryName);

    /**
     * @brief  Method to get Sirius Browse filtered categoryInfo list.
     * @param superCategoryName : Super category list name to be passed to get the category list.
     */
    List<CategoryInfo> getFilteredCategoryList(String superCategoryName);

    /**
     * @brief  This method is used to get the image uri for specified category.
     * @param  type : The type of image to be displayed (SiriusxmConstants.ImageType).
     * @param  superCategoryName : The super category name to be passed.
     * @return Uri: Image Uri of the specified category.
     */
    Uri getImageUriString(int type, String superCategoryName);

    /**
     * @brief  Method to get sports live Channel list.
     */
    void getLiveSportsChannelList();

    /**
     * @breif Method to get Category RecyclerView state.
     * @return Recycler view state.
     */
    Parcelable getCategoryRecyclerState(String type);

    /**
     *  @breif Method to set category recycler view state.
     */
    void setCategoryRecyclerState(String type, Parcelable categoryRecyclerState);

    /**
     * @brief  Method to get live sports channel list size.
     * @return int : live sports list size
     */
    int getLiveSportsChannelListSize();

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
}
