/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode.config;

import android.os.RemoteException;

import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.NrvcCliCmd;
import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode.mode.IEngModeCmdHandler;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.ICliParam;
import com.mitsubishielectric.ahu.normalrvc.IEngineeringMode;

import java.util.Collections;

@CliCmdName("config")
@CliCmdDesc("config operations")
public class ConfigCmd extends NrvcCliCmd implements IEngModeCmdHandler {
    private IEngineeringMode mEngineeringMode;

    public ConfigCmd() {
        super(Collections.singletonList(new ConfigParam()));
    }

    @Override
    protected void execute() throws RemoteException {
        ICliParam param = getParams().get(0);
        ConfigParamEnum value = (ConfigParamEnum)param.getValue();
        switch (value) {
            case end:
                endConfig();
                break;
            case export:
                exportConfig();
                break;
            case save:
                saveConfig();
                break;
            default:
                throw new IllegalArgumentException(
                        String.format(
                                "Unexpected value: '%s'",
                                value));
        }
    }

    @Override
    public void onEngModeObtained(IEngineeringMode engineeringMode) {
        mEngineeringMode = engineeringMode;
        if (mEngineeringMode == null) {
            System.out.println("Engineering mode was reset");
        }
    }

    private void endConfig() throws RemoteException {
        if (mEngineeringMode == null) {
            System.out.println("Engineering mode was not obtain yet");
            return;
        }

        mEngineeringMode.endConfig(false);
    }

    private void saveConfig() throws RemoteException {
        if (mEngineeringMode == null) {
            System.out.println("Engineering mode was not obtain yet");
            return;
        }

        mEngineeringMode.endConfig(true);
    }

    private void exportConfig() throws RemoteException {
        if (mEngineeringMode == null) {
            System.out.println("Engineering mode was not obtain yet");
            return;
        }

        boolean res = mEngineeringMode.exportConfig();
        System.out.printf("Export config result: %b\n", res);
    }
}
