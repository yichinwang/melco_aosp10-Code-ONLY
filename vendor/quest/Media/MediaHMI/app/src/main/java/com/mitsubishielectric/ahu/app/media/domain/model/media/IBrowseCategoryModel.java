/**
 * @file        IBrowseCategoryModel.java
 * @brief       This file contains the browse category model interface methods.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sangeetha
 */

package com.mitsubishielectric.ahu.app.media.domain.model.media;

import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;

import java.util.List;

/**
 * @brief   This interface is for
 *          {@link com.mitsubishielectric.ahu.app.media.domain.model.media.BrowseCategoryModelImpl}
 */
public interface IBrowseCategoryModel extends IMediaBaseModel {
    /**
     * Method to get current source state
     */
    @Override
    SourceStateInfo getCurrentSourceState();

    /**
     * Method to get indexing status
     */
    MediaIndexingStatus getIndexingStatus();

    /**
     * Method to get available browsing category list
     */
    List<Integer> getAvailableBrowsingCategory();

    /**
     * Method to informs service that browse has exited
     */
    void exitBrowse();

    /**
     * @brief Function to get root folder size based on number of partitions
     * @return int : partition size
     */
    int getRootFolderListSize();

    /**
     * @brief Function to select root folder item from multi partition
     * @param index : index of partition
     */
    void selectRootFolderItem(int index);
}
