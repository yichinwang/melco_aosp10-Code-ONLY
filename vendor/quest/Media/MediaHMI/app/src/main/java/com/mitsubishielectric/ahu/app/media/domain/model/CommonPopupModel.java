/**
 * @file        CommonPopupModel.java
 * @brief       This file contains the common popup model implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sanal Varghese
 */

package com.mitsubishielectric.ahu.app.media.domain.model;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.CommonPopupPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class CommonPopupModel extends MediaBaseModelImpl implements ICommonPopupModel {

    /**
     * Instance to hold the value of SiriusXm Base Presenter.
     */
    private CommonPopupPresenter mCommonPopupPresenter;

    /**
     * @brief Method to handle CommonPopupModel
     * @param commonPopupPresenter : CommonPopupPresenter.
     */
    public CommonPopupModel(CommonPopupPresenter commonPopupPresenter) {
        TraceLog.entryLog();
        this.mCommonPopupPresenter = commonPopupPresenter;
        initBaseModel(mCommonPopupPresenter);
        TraceLog.exitLog();
    }
}
