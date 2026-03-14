/**
 * @file      IHmiSupportManager.java
 * @brief     Interface implementation for HmiSupportManager..
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Praveen
 */

package com.mitsubishielectric.ahu.app.antitheft.data.hmisupport;

import android.content.Context;

/**
 * @brief Interface implementation for IHmiSupportManager.
 */
public interface IHmiSupportManager {


    /**
     * @brief Method Disables menu bar items.
     */
    void disableMenuBarItems();

    /**
     * @brief Method Disables menu bar items, except items listed in the exclusion.
     * @param itemsToBeExcluded : list of navigation bar to be excluded.
     */
    void disableMenuBarItemsWithExceptionOf(java.lang.String... itemsToBeExcluded);

    /**
     * @brief Method Enables menu bar items
     */
    void enableMenuBarItems();

    /**
     * @brief Method to set the context.
     * @param applicationContext : Reference to the context
     */
    void setContext(Context applicationContext);
}
