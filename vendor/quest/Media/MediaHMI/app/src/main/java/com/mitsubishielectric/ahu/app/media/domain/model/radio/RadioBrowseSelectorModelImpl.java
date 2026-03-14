/**
 * @file      RadioBrowseModelImpl.java
 * @brief     This file contains the radio browse model implementation
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.app.media.domain.model.radio;

import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioBrowseSelectorPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation for RadioBrowseSelectorModel class.
 *
 */
public class RadioBrowseSelectorModelImpl extends MediaBaseModelImpl implements IRadioBrowseSelectorModel {

    /**
     * variable to store object of IRadioBrowseSelectorPresenter.
     */
    private IRadioBrowseSelectorPresenter mIRadioBrowseSelectorPresenter;

    /**
     * @brief RadioBrowseSelectorModelImpl constructor.
     * @param radioBrowsePresenter : object of IRadioBrowseSelectorPresenter.
     */
    public RadioBrowseSelectorModelImpl(IRadioBrowseSelectorPresenter radioBrowsePresenter) {
        TraceLog.entryLog();
        mIRadioBrowseSelectorPresenter = radioBrowsePresenter;
        initBaseModel(mIRadioBrowseSelectorPresenter);
        TraceLog.exitLog();
    }
}
