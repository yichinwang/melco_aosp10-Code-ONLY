/**
 * @file        BrowseCategoryPresenterImpl.java
 * @brief       This file contains the browse category presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sangeetha
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.media;

import com.mitsubishielectric.ahu.app.media.domain.model.media.BrowseCategoryModelImpl;
import com.mitsubishielectric.ahu.app.media.domain.model.media.IBrowseCategoryModel;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.IBrowseCategoryView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief   Implementation of BrowseCategory Presenter class.
 *          BrowseCategoryPresenterImpl class contain implementation for
 *          BrowseCategory presenter class.
 */
public class BrowseCategoryPresenterImpl extends MediaBasePresenterImpl
        implements IBrowseCategoryPresenter {
    /**
     * variable to store object of IBrowseCategoryView
     */
    private IBrowseCategoryView mBrowseCategoryView;
    /**
     * variable to store object of IBrowseCategoryModel
     */
    private IBrowseCategoryModel mBrowseCategoryModel;

    /**
     * @brief BrowseCategoryPresenterImpl constructor
     * @param browseCategoryView : object of IBrowseCategoryView
     */
    public BrowseCategoryPresenterImpl(IBrowseCategoryView browseCategoryView) {
        mBrowseCategoryView = browseCategoryView;
        mBrowseCategoryModel = new BrowseCategoryModelImpl(this);
        //Initialize media base presenter class
        initBasePresenter(mBrowseCategoryView, mBrowseCategoryModel);
    }

    /**
     * @brief Method to get source state info
     * @return SourceStateInfo: source state info
     */
    @Override
    public SourceStateInfo getCurrentSourceState() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBrowseCategoryModel.getCurrentSourceState();
    }

    /**
     * @brief Method to get source indexing status
     * @return IndexingStatus: indexing status
     */
    @Override
    public MediaIndexingStatus getIndexingStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBrowseCategoryModel.getIndexingStatus();
    }

    /**
     * @brief Method to notify indexing status
     * @param indexingStatus : indexing status
     */
    @Override
    public void onNotifyIndexingStatus(MediaIndexingStatus indexingStatus) {
        TraceLog.entryLog();
        mBrowseCategoryView.onNotifyIndexingStatus(indexingStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get available browsing category list
     * @return {@List of Integer}: browse category list
     */
    @Override
    public List<Integer> getAvailableBrowsingCategory() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBrowseCategoryModel.getAvailableBrowsingCategory();
    }

    /**
     * @brief Method to informs service that browse has exited
     */
    @Override
    public void exitBrowse() {
        TraceLog.entryLog();
        mBrowseCategoryModel.exitBrowse();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get root folder size based on number of partitions
     * @return int : partition size
     */
    @Override
    public int getRootFolderListSize() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBrowseCategoryModel.getRootFolderListSize();
    }

    /**
     * @brief Function to select root folder item from multi partition
     * @param index : index of partition
     */
    @Override
    public void selectRootFolderItem(int index) {
        TraceLog.entryLog();
        mBrowseCategoryModel.selectRootFolderItem(index);
        TraceLog.exitLog();
    }
}

