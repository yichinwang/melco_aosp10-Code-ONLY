/**
 * @file        IBrowsePartitionListPresenter.java
 * @brief       This file contains the browse partition list presenter interface methods.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anu
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.media;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;

/**
 * @brief   This interface is for
 *       {@link com.mitsubishielectric.ahu.app.media.presentation.presenter.media.BrowsePartitionListPresenterImpl}
 */
public interface IBrowsePartitionListPresenter extends IMediaBasePresenter {

    /**
     * @brief Function to select root folder item from multi partition
     * @param index : index of partition
     */
    void selectRootFolderItem(int index);

}
