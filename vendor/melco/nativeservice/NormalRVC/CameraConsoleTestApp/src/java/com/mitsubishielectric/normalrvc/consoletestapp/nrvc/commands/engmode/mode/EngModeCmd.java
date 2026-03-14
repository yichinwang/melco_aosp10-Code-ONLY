/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode.mode;

import android.os.RemoteException;

import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.NrvcCliCmd;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.ICliParam;
import com.mitsubishielectric.ahu.normalrvc.IEngineeringMode;

import java.util.Collections;
import java.util.List;

@CliCmdName("engMode")
@CliCmdDesc("engineering mode")
public class EngModeCmd extends NrvcCliCmd {
    private List<IEngModeCmdHandler> mHandlers;

    public EngModeCmd(List<IEngModeCmdHandler> handlers) {
        super(Collections.singletonList(new EngModeParam()));

        mHandlers = handlers;
    }

    @Override
    protected void execute() throws RemoteException {
        ICliParam param = getParams().get(0);
        EngModeParamEnum value = (EngModeParamEnum)param.getValue();
        switch (value) {
            case enable:
                enableEngineeringMode();
                break;
            case disable:
                disableEngineeringMode();
                break;
            case get:
                getEngineeringMode();
                break;
            default:
                throw new IllegalArgumentException(
                        String.format("Unexpected value: %s", value));
        }
    }

    private void enableEngineeringMode() throws RemoteException {
        boolean res = sService.enableEngineeringMode();
        System.out.printf("Enable engineering mode result: %b\n", res);
    }

    private void disableEngineeringMode() throws RemoteException {
        boolean res = sService.disableEngineeringMode();
        System.out.printf("Disable engineering mode result: %b\n", res);
    }

    private void getEngineeringMode() throws RemoteException {
        IEngineeringMode engineeringMode = sService.getEngineeringMode();
        System.out.printf("Get engineering mode result: %b\n", engineeringMode != null);

        for (IEngModeCmdHandler handler : mHandlers) {
            if (handler != null) {
                handler.onEngModeObtained(engineeringMode);
            }
        }
    }
}
