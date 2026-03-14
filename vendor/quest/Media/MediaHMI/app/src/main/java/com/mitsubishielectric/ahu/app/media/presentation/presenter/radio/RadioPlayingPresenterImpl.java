/**
 * @file        RadioPlayingPresenterImpl.java
 * @brief       This file contains the playing radio presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Lasitha M
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio;

import com.mitsubishielectric.ahu.app.media.domain.model.radio.IRadioPlayingModel;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.RadioPlayingModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioPlayingView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation of radio playing presenter class.
 *        This class contain implementation for radio Playing Presenter class.
 */
public class RadioPlayingPresenterImpl extends MediaBasePresenterImpl
        implements IRadioPlayingPresenter {

    /**
     * variable store object of IRadioPlayingView.
     */
    private IRadioPlayingView mRadioPlayingView;

    /**
     * variable store object of IRadioPlayingModel.
     */
    private IRadioPlayingModel mRadioPlayingModel;

    /**
     * @brief RadioPlayingPresenterImpl constructor.
     * @param radioPlayingView : object of IRadioPlayingView.
     */
    public RadioPlayingPresenterImpl(IRadioPlayingView radioPlayingView) {
        TraceLog.entryLog();
        mRadioPlayingView = radioPlayingView;
        mRadioPlayingModel = new RadioPlayingModelImpl(this);
        // Initialize media base presenter class
        initBasePresenter(mRadioPlayingView, mRadioPlayingModel);
        TraceLog.exitLog();
    }

}
