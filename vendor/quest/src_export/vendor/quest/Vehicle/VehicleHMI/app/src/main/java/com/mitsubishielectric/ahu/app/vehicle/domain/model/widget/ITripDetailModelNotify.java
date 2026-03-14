/**
 * @file      ITripDetailModelNotify.java
 * @brief     ITripDetailModelNotify class provides notify interface definitions of
 *            TripDetailModel class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author    chinchu
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.widget;

/**
 * @brief ITripDetailModelNotify class provides notify interface definitions of
 *        TripDetailModel class.
 */
public interface ITripDetailModelNotify {
    /**
     * @brief Interface to manage View changes
     * @param kind Int : value  of Kind constant of trip which is to be reset.
     * @param value Int : value  of   Reset constant.
     */
    void notifyStatus(int kind, String value);
}
