/**
 * @file       IDealerModeMainModel.java
 * @brief      IDealerModeMainModel class provides notify interface definitions of
 *             DealerModeMainModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.domain.model;

import android.content.Context;

/**
 * @brief IDealerModeMainModel class provides interface definition of
 *        DealerModeMainModel class.
 */
public interface IDealerModeMainModel {

    /**
     * @brief Interface to get the active DealerMode view.
     * @return int : DealerMode ID
     */
    int getActiveDealerModeView();

    /**
     * @brief Interface to set DealerMode view Id.
     */
    void setActiveDealerModeId();

    /**
     * @brief Method to initialize the DealerMode service
     * @param context : Reference to the Context.
     */
    void initializeService(Context context);

    /**
     * @brief Interface to exit DealerMode.
     */
    void exitDealerMode();

    /**
     * @brief Request for unbinding Service
     * @param context : Context of current class
     */
    void deInitialize(Context context);

}
