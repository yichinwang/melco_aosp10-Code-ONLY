/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.status;

import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.impl.CliParam;

@CliCmdName("get|on|off")
@CliCmdDesc("delay status")
class DelaySettingsParam extends CliParam {
    @Override
    public void parseValue(String value) {
        setValue(Enum.valueOf(DelaySettingsParamEnum.class, value));
    }

    @Override
    public Enum[] getValues() {
        return DelaySettingsParamEnum.values();
    }
}
