/**
 * @file       IEngModeDetailModel.java
 * @brief      IEngModeDetailModel This class provides notify interface definitions of
 *             EngModeDetailModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.domain.model;

import android.os.RemoteException;
import androidx.fragment.app.FragmentActivity;

import java.util.List;

/**
 * @brief IEngModeDetailModel class provides notify interface definitions of
 *        EngModeDetailModel class.
 */
public interface IEngModeDetailModel {

    /**
     * @brief Interface to get EngMode details list.
     * @param propertyId : EngMode Property type
     * @param context : Context of FragmentActivity
     * @return List of EngModeListItem : List of EngMode detail.
     */
    List<EngModeListItem> getEngModeDetailList(int propertyId, FragmentActivity context);

    /**
     * @brief Interface to get EngMode ID.
     * @return int : EngMode ID.
     */
    int getActiveEngModeDetailId();

    /**
     * @brief Interface to update EngMode view.
     * @param viewId : View ID.
     */
    void updateEngModeView(int viewId);

    /**
     * @brief Interface to change radio button checked.
     * @param propertyId : engmode propertyId
     * @param checkedStatus : status of toggle button
     */
    void setEngModeToggleStatus(int propertyId, boolean checkedStatus);


    /**
     * @brief Interface to change radio group Status.
     * @param propertyId : engmode propertyId
     */
    void setEngModeRadioGroupData(int propertyId, int isEnable) throws RemoteException;

    /**
     * @brief Interface to send Hu Reset Command.
     * @param propertyId : engmode propertyId
     */
    void sendHuResetCommand(int propertyId);

    /**
     * @brief Interface to send IVSM Reset Request.
     */
    void sendIvsmResetSiriusxm();

    /**
     * @brief Interface to send Baseline Reset Request.
     */
    void sendBaselineResetSiriusxm();

    /**
     * @brief Interface to notify Baseline Reset callback.
     */
    void notifyBaselineResetComplete(boolean status);

    /**
     * @brief Interface to send IVSM Reset callback.
     */
    void notifyResetIvsm(boolean status);
}
