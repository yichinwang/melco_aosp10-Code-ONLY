/**
 * @file        SourcePresenterImpl.java
 * @brief       This file contains the source presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import com.mitsubishielectric.ahu.app.media.domain.model.ISourceModel;
import com.mitsubishielectric.ahu.app.media.domain.model.SourceModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.ISourceView;

/**
 * @brief   Implementation of Source presenter class.
 *          SourcePresenterImpl class contain implementation for Source presenter class.
 */
public class SourcePresenterImpl extends MediaBasePresenterImpl implements ISourcePresenter {

    /**
     * variable store object of ISourceView
     */
    private ISourceView mSourceView;
    /**
     * variable store object of ISourceModel
     */
    private ISourceModel mSourceModel;

    /**
     * @brief SourcePresenterImpl constructor
     * @param sourceView : object of ISourceView
     */
    public SourcePresenterImpl(ISourceView sourceView) {
        mSourceView = sourceView;
        mSourceModel = new SourceModelImpl(this);
        initBasePresenter(mSourceView, mSourceModel);
    }
}
