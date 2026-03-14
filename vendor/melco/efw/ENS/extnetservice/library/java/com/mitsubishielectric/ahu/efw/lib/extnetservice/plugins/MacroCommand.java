/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins;

import android.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.base.ICommand;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * Executor for all stored commands You should check result code after execution and if it does't
 * equal {@link ResultCode#RC_OK} You must invoke roll back manually
 */
public class MacroCommand implements ICommand {

    private static final Logger mLogger =
            new Logger(MacroCommand.class.getSimpleName(), Constants.PumlTags.TAG_CLIENT);

    private List<ICommand> mCommands = new ArrayList<>();
    private LinkedList<ICommand> mFinishedCommands = new LinkedList<>();

    /**
     * Add command {@link ICommand} to stored command list
     *
     * @param command - command to add
     * @return this
     */
    public MacroCommand addCmd(@NonNull ICommand command) {
        if (command != null) {
            mCommands.add(command);
        }

        return this;
    }

    /**
     * Execute all stored command
     *
     * @param manager - {@link ExtNetworkControllerManager}
     * @return resultCode {@link ResultCode}
     */
    @Override
    public int execute(@NonNull ExtNetworkControllerManager manager) {
        int result = ResultCode.RC_ERROR.getCode();

        for (ICommand cmd : mCommands) {
            result = cmd.execute(manager);
            mLogger.d(
                    cmd
                            + " has been passed with code "
                            + ResultCode.getStringRepresentationFor(result));
            if (result != ResultCode.RC_OK.getCode()) {
                break;
            }

            mFinishedCommands.addFirst(cmd);
        }

        return result;
    }

    /**
     * Rollback result of execution all stored command
     *
     * @param manager - {@link ExtNetworkControllerManager}
     * @return resultCode {@link ResultCode}
     */
    @Override
    public int rollback(@NonNull ExtNetworkControllerManager manager) {
        final int RC_OK = ResultCode.RC_OK.getCode();
        int lastResult = RC_OK;

        for (ICommand cmd : mFinishedCommands) {
            int result = cmd.rollback(manager);
            mLogger.d(
                    "Rollback of "
                            + cmd
                            + " with status code "
                            + ResultCode.getStringRepresentationFor(result));
            lastResult = (result != RC_OK ? result : lastResult);
        }
        mFinishedCommands.clear();
        return lastResult;
    }
}
