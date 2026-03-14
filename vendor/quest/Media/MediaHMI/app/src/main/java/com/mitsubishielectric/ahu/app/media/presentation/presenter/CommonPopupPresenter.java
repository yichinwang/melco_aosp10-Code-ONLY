/**
 * @file        CommonPopupPresenter.java
 * @brief       This file contains the common popup presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sanal Varghese
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import com.mitsubishielectric.ahu.app.media.domain.model.CommonPopupModel;
import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;

public class CommonPopupPresenter extends MediaBasePresenterImpl implements ICommonPopupPresenter {

    /**
     * Variable to hold instance of mediabase view.
     */
    private IMediaBaseView mIMediaBaseView;

    /**
     * Variable to hold instance of mediabase view.
     */
    private CommonPopupModel mCommonPopupModel;

    /**
     * @brief Method for CommonPopupPresenter.
     * @param mediaBaseView : mediaBaseView
     */
    public CommonPopupPresenter(IMediaBaseView mediaBaseView) {
        this.mIMediaBaseView = mediaBaseView;
        mCommonPopupModel = new CommonPopupModel(this);
        initBasePresenter(mIMediaBaseView, mCommonPopupModel);
    }


}
