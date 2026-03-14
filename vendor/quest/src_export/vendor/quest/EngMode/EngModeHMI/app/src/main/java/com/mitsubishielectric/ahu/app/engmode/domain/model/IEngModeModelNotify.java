/**
 * @file       IEngModeModelNotify.java
 * @brief      IEngModeModelNotify class provides notify interface definitions of
 *             EngModeModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.domain.model;

/**
 * @brief IEngModeModelNotify class provides notify interface definitions of
 *        EngModeModel class.
 */
public interface IEngModeModelNotify {

    /**
     * @brief Interface to notify when view is changed.
     * @param id : View ID.
     */
    void onViewChanged(int id);

    /**
     * @brief Interface to exitEngMode.
     */
    void exitEngMode();
}
