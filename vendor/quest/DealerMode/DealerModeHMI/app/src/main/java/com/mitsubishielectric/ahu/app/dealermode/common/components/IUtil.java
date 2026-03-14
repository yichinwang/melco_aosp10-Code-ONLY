/**
 * @file      IUtil.java
 * @brief     IUtil This class provides interfaces to Util class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.common.components;

import android.content.Context;

/**
 * @brief IUtil class provides interfaces to Util class.
 */
public interface IUtil {

    /**
     * @brief Interface to button type from propertyId.
     * @param propertyId : int property Id
     * @return Button type : int returns button type
     */
    int getButtonType(int propertyId);

    /**
     * @brief Interface to String from Property.
     * @param propertyId : property Id
     * @return String : resource of Property
     */
    int propertyToString(int propertyId);

    /**
     * @brief Method to get dealermode unit name.
     * @param context : application context
     * @param unitId : DealerMode Detail Id.
     * @return Property Unit name.
     */
    String getPropertyUnitName(Context context, int unitId);
}
