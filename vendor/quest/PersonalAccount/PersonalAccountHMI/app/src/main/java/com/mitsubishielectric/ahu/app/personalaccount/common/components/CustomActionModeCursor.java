/**
 * @file      CustomActionModeCursor.java
 * @brief     Class used to set custom action for keyboard cursor.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Ashil
 */

package com.mitsubishielectric.ahu.app.personalaccount.common.components;

import android.view.ActionMode;
import android.view.Menu;
import android.view.MenuItem;

/**
 * @brief Class used to set custom action for keyboard cursor.
 */
public class CustomActionModeCursor implements ActionMode.Callback {

    @Override
    public boolean onCreateActionMode(ActionMode mode, Menu menu) {
        return false;
    }

    @Override
    public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
        return false;
    }

    @Override
    public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
        return false;
    }

    @Override
    public void onDestroyActionMode(ActionMode mode) {
        //do nothing
    }
}
