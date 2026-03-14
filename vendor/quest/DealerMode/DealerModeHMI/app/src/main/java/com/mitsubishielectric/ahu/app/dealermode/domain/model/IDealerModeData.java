/**
 * @file       IDealerModeData.java
 * @brief      IDealerModeData This class provides notify interface definitions of
 *             DealerModeMainModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.domain.model;

import androidx.fragment.app.FragmentActivity;

import java.util.ArrayList;

/**
 *  @brief    IDealerModeData This class provides notify interface definition of
 *            DealerModeMainModel class.
 */
public interface IDealerModeData {

    /**
     * @brief Interface to get DealerMode main list.
     * @return ArrayList: List of DealerMode.
     */
    ArrayList<DealerModeListItem> getDealerModeMainList();

    /**
     * @brief Interface to get DealerMode details list.
     * @param propertyId : DealerMode Property Id.
     * @param mContext   : context fo Fragment
     * @return ArrayList : List of DealerMode detail.
     */
    ArrayList<DealerModeListItem> getDealerModeDetailList(int propertyId, FragmentActivity mContext);

    /**
     * @breif Interface to be invoked when DealerMode Service is Connected.
     */
    void onDealerModeServiceConnected();

}
