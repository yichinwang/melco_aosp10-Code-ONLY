/**
 * @file SoftwareUpdateBasePopupHandler.java
 * @brief Base class for handling popups.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Krishnendhu
 */

package com.mitsubishielectric.ahu.app.rovfotahmi.domain.model;

import android.content.Context;

import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter.ISoftwareUpdatePopupPresenter;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter.SoftwareUpdatePopupPresenter;

/**
 * @brief Base class for handling popups.
 */
public abstract class SoftwareUpdateBasePopupHandler {

    /**
     * Instance of IPersonalAccountPopupPresenter.
     */
    protected static IDriverDistractionPresenter sDriverDistractionPresenter;

    /**
     * Instance of IPersonalAccountPopupPresenter.
     */
    protected ISoftwareUpdatePopupPresenter mPopupServicePresenter;

    /**
     * Integer variable to denote popup receipt number.
     */
    protected int mPopupReceiptNumber = RovFotaHmiConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Instance of Context.
     */
    protected Context mContext;

    /**
     * @brief Constructor for SoftwareUpdateBasePopupHandler.
     * @param context : Instance of Context.
     */
    public SoftwareUpdateBasePopupHandler(Context context) {
        mContext = context;
        mPopupServicePresenter = SoftwareUpdatePopupPresenter.getInstance();
        sDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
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


