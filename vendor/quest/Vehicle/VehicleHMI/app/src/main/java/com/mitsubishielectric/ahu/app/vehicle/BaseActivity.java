/**
 * @brief A brief description about class ended by period character provide detailed
 *        description about class here.
 * @author Unnikrishnan SR on 17/1/19
 */

package com.mitsubishielectric.ahu.app.vehicle;

import androidx.fragment.app.FragmentActivity;

import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IRootUpdater;

/**
 * @brief Base activity class of Vehicle HMI.
 */
public abstract class BaseActivity extends FragmentActivity {

    /**
     * @brief Method to set RootUpdater for updating views.
     * @param rootUpdater : instance of IRootUpdater.
     */
    public abstract void setRootUpdater(IRootUpdater rootUpdater);

    /**
     * @brief Method to unset RootUpdater for updating views.
     * @param rootUpdater : instance of IRootUpdater.
     */
    public abstract void removeRootUpdater(IRootUpdater rootUpdater);

}