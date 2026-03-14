/**
 * @file        BaseActivity.java
 * @brief       Base Activity of PhoneMain Activity
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Jayesh J Nair
 */

package com.mitsubishielectric.ahu.app.phone;

import androidx.fragment.app.FragmentActivity;

/**
 * @brief  Base Activity of PhoneMain Activity.
 */
public  abstract class BaseActivity extends FragmentActivity {
    public abstract void setRootUpdater(IRootUpdater rootUpdater);

    public abstract void removeRootUpdater(IRootUpdater rootUpdater);

}
