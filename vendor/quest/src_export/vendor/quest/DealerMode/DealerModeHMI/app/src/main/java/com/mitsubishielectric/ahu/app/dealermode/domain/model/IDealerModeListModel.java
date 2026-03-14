/**
 * @file       IDealerModeListModel.java
 * @brief      IDealerModeListModel This class provides notify interface definitions of
 *             DealerModeListModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.domain.model;

import androidx.fragment.app.FragmentActivity;

import com.mitsubishielectric.ahu.app.dealermode.presentation.presenter.DealerModeListPresenter;

import java.util.ArrayList;

/**
 * @brief IDealerModeListModel This class provides notify interface definition of
 *        DealerModeListModel class.
 */
public interface IDealerModeListModel {

    /**
     * @brief Interface to get the DealerMode list.
     * @return ArrayList : List of DealerMode item.
     */
    ArrayList<DealerModeListItem> getDealerModeMainList(FragmentActivity context);

    /**
     * @brief Interface to update DealerMode List.
     * @param propertyId : DealerMode id.
     */
    void updateDealerModeDetails(int propertyId);

    /**
     * @brief Interface to get DealerMode ID.
     * @return int: DealerMode ID.
     */
    int getActiveDealerModeId();

    void addPresenterListener(DealerModeListPresenter dealerModeListPresenter);
}
