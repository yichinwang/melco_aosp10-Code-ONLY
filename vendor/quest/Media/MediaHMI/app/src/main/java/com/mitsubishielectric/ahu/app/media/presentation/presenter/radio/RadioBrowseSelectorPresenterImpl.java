/**
 * @file      RadioBrowseSelectorPresenterImpl.java
 * @brief     This file contains the RadioBrowseSelectorPresenterImpl methods
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio;

import com.mitsubishielectric.ahu.app.media.domain.model.radio.IRadioBrowseSelectorModel;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.RadioBrowseSelectorModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioBrowseSelectorView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation of IRadioBrowseSelectorPresenter class.
 */
public class RadioBrowseSelectorPresenterImpl extends MediaBasePresenterImpl
        implements IRadioBrowseSelectorPresenter {

    /**
     * variable store object of IRadioBrowseSelectorView.
     */
    private IRadioBrowseSelectorView mRadioBrowseSelectorView;

    /**
     * variable store object of IRadioBrowseSelectorModel.
     */
    private IRadioBrowseSelectorModel mRadioBrowseSelectorModel;

    /**
     * @brief Constructor of RadioBrowseSelectorPresenterImpl.
     * @param radioBrowseView : Object of IRadioBrowseSelectorView.
     */
    public RadioBrowseSelectorPresenterImpl(IRadioBrowseSelectorView radioBrowseView) {
        TraceLog.entryLog();
        mRadioBrowseSelectorView = radioBrowseView;
        mRadioBrowseSelectorModel = new RadioBrowseSelectorModelImpl(this);
        // Initialize media base presenter class
        initBasePresenter(mRadioBrowseSelectorView, mRadioBrowseSelectorModel);
        TraceLog.exitLog();
    }
}
