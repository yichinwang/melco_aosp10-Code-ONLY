/**
 * @file      HmiSupportManager.java
 * @brief     This class Manages MenuBarItems.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Praveen
 */

package com.mitsubishielectric.ahu.app.antitheft.data.hmisupport;

import android.content.Context;

import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;

/**
 * @brief This class Manages MenuBarItems.
 */
public class HmiSupportManager implements IHmiSupportManager {

    /**
     * Member variable to store static instance of HmiSupportManager.
     */
    private static final HmiSupportManager HMI_SUPPORT_MANAGER = new HmiSupportManager();

    /**
     * Member variable to hold the instance of application context
     */
    private Context mContext;

    /**
     * @brief Method to get instance of HmiSupportManager class.
     * @return HmiSupportManager: Instance of HmiSupportManager class.
     */
    public static HmiSupportManager getInstance() {
        return HMI_SUPPORT_MANAGER;
    }

    /**
     * @brief Method to disable all MenuBarItems.
     */
    @Override
    public void disableMenuBarItems() {
        MenuBarSupport.getInstance(mContext).disableMenuBarItems();
    }

    /**
     * @brief Method to disable disableMenuBarItems With some Exception.
     * @param itemsToBeExcluded : MenuItems to be excluded
     */
    @Override
    public void disableMenuBarItemsWithExceptionOf(String... itemsToBeExcluded) {
        MenuBarSupport.getInstance(mContext).disableMenuBarItemsWithExceptionOf(itemsToBeExcluded);
    }

    /**
     * @brief Method to enable MenuBarItems.
     */
    @Override
    public void enableMenuBarItems() {
        MenuBarSupport.getInstance(mContext).enableMenuBarItems();
    }

    /**
     * @brief Method to set application context.
     * @param applicationContext : Application context.
     */
    @Override
    public void setContext(Context applicationContext) {
        mContext = applicationContext;
    }
}
