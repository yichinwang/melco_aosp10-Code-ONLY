/**
 * @file        RadioBrowsePresenterImp.java
 * @brief       This file contains the radio browse presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sridharan N
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio;

import com.mitsubishielectric.ahu.app.media.domain.model.radio.IRadioBrowseModel;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.RadioBrowseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioBrowseView;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation of RadioBrowsePresenterImp class.
 *        RadioBrowsePresenterImp class contain implementation for radio browse presenter.
 */
public class RadioBrowsePresenterImp  extends MediaBasePresenterImpl
        implements IRadioBrowsePresenter {

    /**
     * variable store object of IRadioBrowseView.
     */
    private IRadioBrowseView mRadioBrowseView;

    /**
     * variable store object of IRadioPlayingModel.
     */
    private IRadioBrowseModel mRadioBrowseModel;

    /**
     * @brief constructor of RadioBrowsePresenterImp.
     * @param radioBrowseView : object of IRadioBrowseView.
     */
    public RadioBrowsePresenterImp(IRadioBrowseView radioBrowseView) {
        TraceLog.entryLog();
        mRadioBrowseView = radioBrowseView;
        mRadioBrowseModel = new RadioBrowseModelImpl(this);
        // Initialize media base presenter class
        initBasePresenter(mRadioBrowseView, mRadioBrowseModel);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify wave band change.
     * @param sourceStateInfo : source state info.
     */
    @Override
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        mRadioBrowseView.onWaveBandChanged(sourceStateInfo);
        TraceLog.exitLog();
    }
}
