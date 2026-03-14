/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.status;

import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.NrvcCliCmd;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.ICliParam;

import java.util.Collections;

@CliCmdName("delay")
@CliCmdDesc("gets or sets delay camera settings")
class DelaySettingsCmd extends NrvcCliCmd {
    DelaySettingsCmd() {
        super(Collections.singletonList(new DelaySettingsParam()));
    }

    @Override
    protected void execute() throws Exception {
        ICliParam param = getParams().get(0);
        DelaySettingsParamEnum paramValue = (DelaySettingsParamEnum)param.getValue();
        switch (paramValue) {
            case get:
                getDelaySettings();
                break;
            case on:
                setDelaySettings(true);
                break;
            case off:
                setDelaySettings(false);
                break;
        }
    }

    private void getDelaySettings() throws Exception {
        boolean res = sService.getDelaySetting();
        System.out.printf("Delay settings: %b\n", res);
    }

    private void setDelaySettings(boolean value) throws Exception {
        boolean res = sService.setDelaySetting(value);
        System.out.printf("Delay set settings result: %b\n", res);
    }
}
