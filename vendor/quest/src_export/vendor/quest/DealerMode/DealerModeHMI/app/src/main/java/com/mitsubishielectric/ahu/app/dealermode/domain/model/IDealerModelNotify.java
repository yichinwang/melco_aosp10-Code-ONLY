/**
 * @file       IDealerModelNotify.java
 * @brief      IDealerModelNotify class provides notify interface definitions of
 *             DealerModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author    Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.domain.model;

/**
 * @brief IDealerModelNotify class provides notify interface definition of
 *        DealerModel class.
 */
public interface IDealerModelNotify {

    /**
     * @brief Interface to notify when view is changed.
     * @param id : View ID.
     */
    void onViewChanged(int id);

    /**
     * @brief Interface to notify presenter the Vsm Service is Connected.
     */
    void onDealerModeServiceConnected();

    /**
     * @brief Interface to exit DealerMode.
     */
    void exitDealerMode();
}
