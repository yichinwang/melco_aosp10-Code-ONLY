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

@CliCmdName("guideline")
@CliCmdDesc("gets or sets guideline settings")
class GuideLineSettingsCmd extends NrvcCliCmd {
    GuideLineSettingsCmd() {
        super(Collections.singletonList(new GuidelineSettingsParam()));
    }

    @Override
    protected void execute() throws Exception {
        ICliParam param = getParams().get(0);
        GuidelineSettingsParamEnum paramValue = (GuidelineSettingsParamEnum) param.getValue();
        switch (paramValue) {
            case get:
                getGuidelineSettings();
                break;
            case on:
                setGuidelineSettings(true);
                break;
            case off:
                setGuidelineSettings(false);
                break;
        }
    }

    private void getGuidelineSettings() throws Exception {
        boolean res = sService.getGuidelineSetting();
        System.out.printf("Guideline settings: %b\n", res);
    }

    private void setGuidelineSettings(boolean value) throws Exception {
        boolean res = sService.setGuidelineSetting(value);
        System.out.printf("Guideline set settings result: %b\n", res);
    }
}
