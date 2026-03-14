/**
 * @file      ISiriusxmBrowseModel.java
 * @brief     Interface model class for updating Sirius browse model
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Anisha
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link SiriusxmBrowseModelImpl}.
 */
public interface ISiriusxmBrowseModel extends IMediaBaseModel {

    /**
     * @brief  Method to get Sirius Browse SuperCategoryInfo list.
     * @param serviceStatus : Status of the service.
     * @return List<CategoryInfo/> : SuperCategoryInfo.
     */
    List<CategoryInfo> getSuperCategoryList(int serviceStatus);

    /**
     * @brief  Method to get Super category name.
     * @return string : Super category name.
     */
    String getSuperCategoryName();

    /**
     * @brief Method to set Super category name.
     * @param superCategoryName : Super category name.
     */
    void setSuperCategoryName(String superCategoryName);

    /**
     * @brief  Method to get value for is channel change event received.
     * @return boolean : Boolean value for channelUpdated.
     */
    boolean getIsChannelUpdated();
}
