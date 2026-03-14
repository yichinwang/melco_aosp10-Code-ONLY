/**
 * @file        BrowsePartitionListModel.java
 * @brief       This file contains the browse partition list model implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anu
 */

package com.mitsubishielectric.ahu.app.media.domain.model.media;

import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IBrowsePartitionListPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation for BrowsePartitionListModel class.
 *          BrowsePartitionListModel contains the implementations required BrowsePartitionList Model.
 */
public class BrowsePartitionListModel extends MediaBaseModelImpl implements IBrowsePartitionListModel {
    /**
     * Variable to store object of IBrowsePartitionListPresenter
     */
    private IBrowsePartitionListPresenter mBrowsePartitionListPresenter;

    /**
     * @brief BrowsePartitionListModel class Constructor
     * @param browsePartitionListPresenter : object of IBrowsePartitionListPresenter
     */
    public BrowsePartitionListModel(IBrowsePartitionListPresenter browsePartitionListPresenter) {
        mBrowsePartitionListPresenter = browsePartitionListPresenter;
        //Initialize media base model class
        initBaseModel(mBrowsePartitionListPresenter);
    }

    /**
     * @brief Function to select root folder item from multi partition
     * @param index : index of partition
     */
    @Override
    public void selectRootFolderItem(int index) {
        TraceLog.entryLog();
        getMediaHmiServiceInterface().selectRootFolderItem(index);
        TraceLog.exitLog();
    }
}
