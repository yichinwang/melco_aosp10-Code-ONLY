/**
 * @file       IDealerModeDetailModel.java
 * @brief      IDealerModeDetailModel This class provides notify interface definitions of
 *             DealerModeDetailModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.domain.model;

import androidx.fragment.app.FragmentActivity;

import java.util.ArrayList;

/**
 * @brief IDealerModeDetailModel class provides notify interface definition of
 *        DealerModeDetailModel class.
 */
public interface IDealerModeDetailModel {


    /**
     * @brief Interface to get DealerMode details list.
     * @param propertyType : DealerMode Property type
     * @param context : Context of FragmentActivity
     * @return ArrayList: List of DealerMode detail.
     */
    ArrayList<DealerModeListItem> getDealerModeDetailList(int propertyType, FragmentActivity context);

    /**
     * @brief Interface to get DealerMode ID.
     * @return int: DealerMode ID.
     */
    int getActiveDealerModeDetailId();

    void notifyBaselineResetComplete(boolean status);

    void notifyResetIvsm(boolean status);



}
