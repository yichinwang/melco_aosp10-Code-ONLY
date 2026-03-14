/**
 * @file RadioPlayingModelImpl.java
 * @brief This file contains the playback control model implementation
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Lasitha M
 */

package com.mitsubishielectric.ahu.app.media.domain.model.radio;

import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioPlayingPresenter;

/**
 * @brief Implementation of radio playing model class.
 */
public class RadioPlayingModelImpl extends MediaBaseModelImpl
        implements IRadioPlayingModel {
    /**
     * variable to store object of IRadioPlayingPresenter.
     */
    private IRadioPlayingPresenter mRadioPlayingPresenter;

    /**
     * @brief RadioPlayingModelImpl constructor.
     * @param radioPlayingPresenter : object of IRadioPlayingPresenter.
     */
    public RadioPlayingModelImpl(IRadioPlayingPresenter radioPlayingPresenter) {
        mRadioPlayingPresenter = radioPlayingPresenter;
        // Initialize media base model class
        initBaseModel(mRadioPlayingPresenter);
    }
}
