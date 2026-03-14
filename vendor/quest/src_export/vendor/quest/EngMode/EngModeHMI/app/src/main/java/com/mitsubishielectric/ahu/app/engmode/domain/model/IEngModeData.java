/**
 * @file       IEngModeData.java
 * @brief      IEngModeData This class provides notify interface definitions of
 *             EngModeMainModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.domain.model;

import androidx.fragment.app.FragmentActivity;

import java.util.List;

/**
 *  @brief IEngModeData This class provides notify interface definitions of
 *         EngModeMainModel class.
 */
public interface IEngModeData {

    /**
     * Interface to get EngMode main list.
     * @return ArrayList of EngModeListItem : List of EngMode Main Menu.
     */
    List<EngModeListItem> getEngModeMainList();

    /**
     * Interface to get EngMode details list.
     * @param propertyId : EngMode Property Id.
     * @param context : Context of FragmentActivity
     * @return ArrayList of EngModeListItem : List of EngMode detail menu.
     */
    List<EngModeListItem> getEngModeDetailList(int propertyId, FragmentActivity context);

}
