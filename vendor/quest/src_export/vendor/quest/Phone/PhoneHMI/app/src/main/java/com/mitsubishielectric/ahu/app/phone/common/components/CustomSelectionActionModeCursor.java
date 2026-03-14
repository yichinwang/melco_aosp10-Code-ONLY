
/**
 * @file      CustomSelectionActionModeCursor.java
 * @brief     Class used to set custom action for keyboard cursor.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.phone.common.components;

import android.view.ActionMode;
import android.view.Menu;
import android.view.MenuItem;

/**
 * @brief Class used to set custom action for keyboard cursor.
 */
public class CustomSelectionActionModeCursor implements ActionMode.Callback {

    /**
     * @brief onCreate for Action mode.
     * @param mode : Type of action.
     * @param menu : Instance of Menu.
     * @return boolean : return false inorder to disable menu sequence.
     */
    @Override
    public boolean onCreateActionMode(ActionMode mode, Menu menu) {
        return false;
    }

    /**
     * @brief onPrepare for Action mode.
     * @param mode : Type of action.
     * @param menu : Instance of Menu.
     * @return boolean : return false inorder to disable menu sequence.
     */
    @Override
    public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
        return false;
    }

    /**
     * @brief onActionItemClicked for Action mode.
     * @param mode : Type of action.
     * @param item : Instance of MenuItem.
     * @return boolean : return false inorder to disable menu sequence.
     */
    @Override
    public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
        return false;
    }

    /**
     * @brief onDestroyActionMode for Action mode.
     * @param mode : ActionMode instance.
     */
    @Override
    public void onDestroyActionMode(ActionMode mode) {
    }
}