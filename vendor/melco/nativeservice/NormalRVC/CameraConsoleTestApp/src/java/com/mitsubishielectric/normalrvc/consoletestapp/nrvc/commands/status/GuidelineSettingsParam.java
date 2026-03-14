/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.status;

import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.impl.CliParam;

@CliCmdName("get|on|off")
@CliCmdDesc("guideline status")
public class GuidelineSettingsParam extends CliParam {
    @Override
    public void parseValue(String value) {
        setValue(Enum.valueOf(GuidelineSettingsParamEnum.class, value));
    }

    @Override
    public Enum[] getValues() {
        return GuidelineSettingsParamEnum.values();
    }
}
