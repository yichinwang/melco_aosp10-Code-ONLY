/**
 * @file        IBrowsePartitionListModel.java
 * @brief       This file contains the browse partition list model interface methods.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anu
 */

package com.mitsubishielectric.ahu.app.media.domain.model.media;

import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;

/**
 * @brief   This interface is for
 *          {@link com.mitsubishielectric.ahu.app.media.domain.model.media.BrowsePartitionListModel}
 */
public interface IBrowsePartitionListModel extends IMediaBaseModel {

    /**
     * @brief Function to select root folder item from multi partition
     * @param index : index of partition
     */
    void selectRootFolderItem(int index);
}
