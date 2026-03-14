/**
 * @file       IEngModeMainModel.java
 * @brief      IEngModeMainModel class provides notify interface definitions of
 *             EngModeMainModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.domain.model;

import android.content.Context;

/**
 * @brief IEngModeMainModel class provides interface definitions of
 *        EngModeMainModel class.
 */
public interface IEngModeMainModel {

    /**
     * @brief Interface to get the active EngMode view.
     */
    int getActiveEngModeView();

    /**
     * @brief Interface to set EngMode view Id.
     */
    void setActiveEngModeId();

    /**
     * @brief Interface to exitEngMode.
     */
    void exitEngMode();

    /**
     * @brief Method to initialize the All service
     * @param context : Reference to the Context.
     */
    void initializeService(Context context);

    /**
     * @brief Request for unbinding Service
     * @param context : Context of current class
     */
    void deInitialize(Context context);


    /**
     * @brief Method to initialize the Personal Account service
     * @param context : Reference to the Context.
     */
    void initializePerAccService(Context context);

    /**
     * @brief Request for unbinding Personal Account Service
     * @param context : Context of current class
     */
    void deInitializePerAccService(Context context);


}
