/**
 * @file        NormalRvcPopupPresenter.java
 * @brief       Implementation of INormalRvcPopupModel.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Revathy S Surendran
 */

package com.mitsubishielectric.ahu.app.normalrvc.presentation.presenter;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.app.normalrvc.domain.model.INormalRvcPopupModel;
import com.mitsubishielectric.ahu.app.normalrvc.domain.model.NormalRvcPopupModel;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Implementation of NormalRvcPopupPresenter class.
 *        NormalRvcPopupPresenter class contain implementation for Camera rvc popup presenter class.
 */

public class NormalRvcPopupPresenter implements INormalRvcPopupPresenter {

    /**
     * Instance of INormalRvcPopupPresenter
     */
    private static INormalRvcPopupPresenter sPopupPresenter;

    /**
     * Instance of INormalRvcPopupModel
     */
    private final INormalRvcPopupModel mPopupModel;

    /**
     * @brief Constructor of NormalRvcPopupPresenter.
     * @param context : Instance of Context
     */
    public NormalRvcPopupPresenter(Context context) {
        TraceLog.entryLog();
        mPopupModel = NormalRvcPopupModel.getInstance(context);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get instance of INormalRvcPopupPresenter
     * @param context : Instance of Context
     * @return INormalRvcPopupPresenter : Return instance of INormalRvcPopupPresenter
     */
    public static synchronized INormalRvcPopupPresenter getInstance(Context context) {
        TraceLog.entryLog();
        if (sPopupPresenter == null) {
            synchronized (NormalRvcPopupPresenter.class) {
                sPopupPresenter = new NormalRvcPopupPresenter(context);
            }
        }
        TraceLog.exitLog();
        return sPopupPresenter;
    }

    /**
     * @brief Method to show popup
     * @param reqInfo : Instance of ExtPopupReqInfo.
     * @param popupNotificationListener : Listener instance of the popup.
     * @return int : Receipt number of Popup.
     */
    @Override
    public int showPopup(ExtPopupReqInfo reqInfo,
                         ExtPopupNotificationListener popupNotificationListener) {
        return mPopupModel.showPopup(reqInfo, popupNotificationListener);
    }

    /**
     * @brief Method used to register id's of related attributes.
     * @param intentList : List containing intents.
     * @param popupReceiptNumber : Receipt number of current showing popup.
     */
    @Override
    public void registerIntent(List<Intent> intentList, int popupReceiptNumber) {
        TraceLog.entryLog();
        if (mPopupModel != null) {
            mPopupModel.registerIntent(intentList, popupReceiptNumber);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to dismiss popup
     * @param popUpReceiptNumber : Receipt number of Popup.
     * @return boolean : Status of the current dismissing popup.
     */
    @Override
    public boolean dismissPopup(int popUpReceiptNumber) {
        return mPopupModel.dismissPopup(popUpReceiptNumber);
    }
}
