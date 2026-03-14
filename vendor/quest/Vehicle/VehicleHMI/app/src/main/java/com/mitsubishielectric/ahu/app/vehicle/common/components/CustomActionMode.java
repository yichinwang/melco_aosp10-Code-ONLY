/**
 * @file      CustomActionMode.java
 * @brief     Class used to set custom action for keyboard cursor.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Jimmy Venattu
 */

package com.mitsubishielectric.ahu.app.vehicle.common.components;

import android.view.ActionMode;
import android.view.Menu;
import android.view.MenuItem;
/**
 * @brief Class used to set custom action for keyboard cursor.
 */

public class CustomActionMode implements ActionMode.Callback {
    /**
     * @brief  Called when action mode is first created. The menu supplied will be used to
     *          generate action buttons for the action mode.
     * @param  mode : ActionMode being created
     * @param  menu : Menu used to populate action buttons
     * @return true if the action mode should be created, false if entering this
     *              mode should be aborted.
     */
    @Override
    public boolean onCreateActionMode(ActionMode mode, Menu menu) {
        return false;
    }
    /**
     * @brief  Called to refresh an action mode's action menu whenever it is invalidated.
     * @param  mode : ActionMode being prepared
     * @param  menu : Menu used to populate action buttons
     * @return true if the menu or action mode was updated, false otherwise.
     */

    @Override
    public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
        return false;
    }
    /**
     * @brief  Called to report a user click on an action button.
     * @param  mode : The current ActionMode
     * @param  item : The item that was clicked
     * @return true if this callback handled the event, false if the standard MenuItem
     *          invocation should continue.
     */

    @Override
    public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
        return false;
    }
    /**
     * @brief Called when an action mode is about to be exited and destroyed.
     * @param mode : The current ActionMode being destroyed
     */

    @Override
    public void onDestroyActionMode(ActionMode mode) {
        //do nothing
    }
}
