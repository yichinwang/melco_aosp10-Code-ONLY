/**
 * @file        TbmFotaUpdateBasePopupHandler.java
 * @brief       Base class for handling popups.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Sreejith S
 */

package com.mitsubishielectric.ahu.app.tbmfotahmi.domain.model;

import android.content.Context;

import com.mitsubishielectric.ahu.app.tbmfotahmi.common.TbmFotaHmiConstants;
import com.mitsubishielectric.ahu.app.tbmfotahmi.presentation.presenter.ITbmFotaUpdatePopupPresenter;
import com.mitsubishielectric.ahu.app.tbmfotahmi.presentation.presenter.TbmFotaUpdatePopupPresenter;

/**
 * @brief Base class for handling popups.
 */
public abstract class TbmFotaUpdateBasePopupHandler {

    /**
     * Instance of ITbmFotaUpdatePopupPresenter.
     */
    protected ITbmFotaUpdatePopupPresenter mPopupServicePresenter;

    /**
     * Integer variable to denote popup receipt number.
     */
    protected int mPopupReceiptNumber = TbmFotaHmiConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Instance of Context.
     */
    protected Context mContext;

    /**
     * @brief Constructor for TbmFotaUpdateBasePopupHandler.
     * @param context : Instance of Context.
     */
    public TbmFotaUpdateBasePopupHandler(Context context) {
        mContext = context;
        mPopupServicePresenter = TbmFotaUpdatePopupPresenter.getInstance();
    }

    /**
     * @brief Wrapper method used to show popup
     * @param  data : Instance of Object.
     */
    public abstract void show(Object data);

    /**
     * @brief Method used to show popup
     * @param  data : Instance of Object.
     */
    public abstract void showPopup(Object data);

    /**
     * @brief Method used to dismiss currently showing popup.
     */
    public abstract void dismissPopup();

}


