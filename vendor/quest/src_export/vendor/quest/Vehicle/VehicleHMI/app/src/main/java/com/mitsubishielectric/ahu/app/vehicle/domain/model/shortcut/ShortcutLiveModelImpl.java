/**
 * @file        ShortcutLiveModelImpl.java
 * @brief       ShortcutLiveModelImpl class is used to update data when hmi is not loaded..
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Swarna E M
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.shortcut;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Observer;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleControlsInterfaceManager;
import com.mitsubishielectric.ahu.hmi.support.homeapp.HomeSupport;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class ShortcutLiveModelImpl extends Observer {

    /**
     * Shortcut remove listener to enable removed shortcuts.
     */
    private HomeSupport.OnShortcutRemovedListenter mShortcutRemoveListener = shortcutId -> {
        TraceLog.entryLog();
        VehicleControlsInterfaceManager mVehicleControlsInterfaceManager =
                VehicleControlsInterfaceManager.getInstance();
        if (mVehicleControlsInterfaceManager != null) {
            mVehicleControlsInterfaceManager.removeShortcut(shortcutId);
        }
        TraceLog.exitLog();
    };

    @Override
    public void notifyEvent(int event, Object data) {
    }
}