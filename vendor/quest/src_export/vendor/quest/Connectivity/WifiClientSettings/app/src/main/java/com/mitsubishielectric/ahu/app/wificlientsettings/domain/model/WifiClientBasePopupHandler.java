package com.mitsubishielectric.ahu.app.wificlientsettings.domain.model;

import android.content.Context;

import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.IWifiClientPopupPresenter;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.WifiClientPopupPresenter;

/**
 * @brief Base class for handling popups.
 */
public abstract class WifiClientBasePopupHandler {

    /**
     * Instance of IWifiClientPopupPresenter.
     */
    protected IWifiClientPopupPresenter mPopupServicePresenter;

    /**
     * Integer variable to denote popup receipt number.
     */
    protected int mPopupReceiptNumber = WifiClientSettingsHmiConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Instance of Context.
     */
    protected Context mContext;

    /**
     * @brief Constructor for PersonalAccountBasePopupHandler.
     * @param context : Instance of Context.
     */
    public WifiClientBasePopupHandler(Context context) {
        mContext = context;
        mPopupServicePresenter = WifiClientPopupPresenter.getInstance();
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

