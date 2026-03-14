/**
 * @file      ISiriusxmBrowseSuperCategoryModel.java
 * @brief     Interface model class for updating Sirius browse super category list
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Haleem
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link SiriusxmBrowseSuperCategoryModelImpl}.
 */
public interface ISiriusxmBrowseSuperCategoryModel extends IMediaBaseModel {

    /**
     * @brief  Method to get Sirius Browse SuperCategoryInfo list.
     * @param serviceStatus : Status of the service.
     * @return List<CategoryInfo/> : SuperCategoryInfo.
     */
    List<CategoryInfo> getSuperCategoryList(int serviceStatus);

    /**
     * @brief  Method to get Sirius service status.
     * @return int : Service state status.
     */
    int getServiceStatusState();
}
