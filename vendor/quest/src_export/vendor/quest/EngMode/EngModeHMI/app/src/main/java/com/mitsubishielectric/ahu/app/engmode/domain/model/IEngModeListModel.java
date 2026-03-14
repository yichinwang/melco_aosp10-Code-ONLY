/**
 * @file       IEngModeListModel.java
 * @brief      IEngModeListModel This class provides notify interface definitions of
 *             EngModeListModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.domain.model;

import java.util.List;

/**
 * @brief IEngModeListModel This class provides notify interface definitions of
 *        EngModeListModel class.
 */
public interface IEngModeListModel {

    /**
     * @brief Interface to get the EngMode list.
     * @return List of EngModeListItem : List of EngMode item.
     */
    List<EngModeListItem> getEngModeMainList();

    /**
     * @brief Interface to update EngMode List.
     * @param propertyId : EngMode id.
     */
    void updateEngModeDetails(int propertyId);

    /**
     * @brief Interface to get EngMode ID.
     * @return int : EngMode ID.
     */
    int getActiveEngModeId();

}
