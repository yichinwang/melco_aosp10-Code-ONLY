/**
 * @file        PersonalAccountThemeBaseActivity.java
 * @brief       PersonalAccountThemeBaseActivity is used to handle theme changes
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Anila Baby
 */

package com.mitsubishielectric.ahu.app.personalaccount;

import androidx.fragment.app.FragmentActivity;

/**
 * @brief PersonalAccountThemeBaseActivity is used to handle theme changes
 */
public abstract class PersonalAccountThemeBaseActivity extends FragmentActivity {

    /**
     * @brief Abstract method to set root updater
     * @param rootUpdater : Instance of IRootUpdater
     * @param tag : class name
     */
    public abstract void setRootUpdater(String tag, IRootUpdater rootUpdater);

    /**
     * @brief Abstract method to remove root updater instance
     * @param tag : class name
     */
    public abstract void removeRootUpdate(String tag);
}
