/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins;

import android.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.base.ICommand;

/**
 * Transact executor for all stored commands If execution fails this executor will roll back
 * automatically
 */
public final class TransactCommand {

    private MacroCommand mCommand = new MacroCommand();

    /**
     * Add command {@link ICommand} to stored command list
     *
     * @param command - command to add
     * @return this
     */
    public TransactCommand addCmd(@NonNull ICommand command) {
        mCommand.addCmd(command);

        return this;
    }

    /**
     * Execute all stored command
     *
     * @param manager - {@link ExtNetworkControllerManager}
     * @return resultCode {@link ResultCode}
     */
    public int execute(@NonNull ExtNetworkControllerManager manager) {
        int result = mCommand.execute(manager);
        if (result != ResultCode.RC_OK.getCode()) {
            result = mCommand.rollback(manager);
        }
        return result;
    }
}
