/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode.mode;

import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.impl.CliParam;

@CliCmdName("enable|disable|get")
@CliCmdDesc("engineering mode operation")
class EngModeParam extends CliParam {
    @Override
    public void parseValue(String value) {
        EngModeParamEnum val = Enum.valueOf(EngModeParamEnum.class, value);
        setValue(val);
    }

    @Override
    public Enum[] getValues() {
        return EngModeParamEnum.values();
    }
}
