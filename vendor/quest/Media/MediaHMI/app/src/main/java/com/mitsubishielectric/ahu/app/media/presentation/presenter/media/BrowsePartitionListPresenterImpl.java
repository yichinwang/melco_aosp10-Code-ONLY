/**
 * @file        BrowsePartitionListPresenterImpl.java
 * @brief       This file contains the browse partition list presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anu
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.media;

import com.mitsubishielectric.ahu.app.media.domain.model.media.BrowsePartitionListModel;
import com.mitsubishielectric.ahu.app.media.domain.model.media.IBrowsePartitionListModel;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.IMediaBrowsePartitionListView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation of BrowsePartitionList Presenter class.
 *          BrowsePartitionListPresenterImpl class contain implementation for
 *          BrowsePartitionList presenter class.
 */
public class BrowsePartitionListPresenterImpl extends MediaBasePresenterImpl
        implements IBrowsePartitionListPresenter {
    /**
     * variable to store object of IBrowsePartitionListModel
     */
    private IBrowsePartitionListModel mBrowsePartitionListModel;

    /**
     * variable to store object of IMediaBrowsePartitionListView
     */
    private IMediaBrowsePartitionListView mMediaBrowsePartitionListView;

    /**
     * @brief BrowsePartitionListPresenterImpl constructor
     * @param browsePartitionListView : object of IMediaBrowsePartitionListView
     */
    public BrowsePartitionListPresenterImpl(IMediaBrowsePartitionListView browsePartitionListView) {
        mMediaBrowsePartitionListView = browsePartitionListView;
        mBrowsePartitionListModel = new BrowsePartitionListModel(this);
        //Initialize media base presenter class
        initBasePresenter(mMediaBrowsePartitionListView, mBrowsePartitionListModel);
    }

    /**
     * @brief Function to select root folder item from multi partition
     * @param index : index of partition
     */
    @Override
    public void selectRootFolderItem(int index) {
        TraceLog.entryLog();
        mBrowsePartitionListModel.selectRootFolderItem(index);
        TraceLog.exitLog();
    }
}
