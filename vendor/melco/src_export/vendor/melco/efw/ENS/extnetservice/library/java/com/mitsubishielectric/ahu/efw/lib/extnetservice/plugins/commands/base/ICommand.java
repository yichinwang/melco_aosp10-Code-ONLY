/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.base;

import android.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;

/** Base interface for command creation */
public interface ICommand {

    /**
     * Execute current command
     *
     * @param manager - {@link ExtNetworkControllerManager}
     * @return result code {@link ResultCode}
     */
    int execute(@NonNull ExtNetworkControllerManager manager);

    /**
     * Revert all changes if command executions doesn't successful
     *
     * @param manager {@link ExtNetworkControllerManager}
     * @return result code {@link ResultCode}
     */
    int rollback(@NonNull ExtNetworkControllerManager manager);
}
