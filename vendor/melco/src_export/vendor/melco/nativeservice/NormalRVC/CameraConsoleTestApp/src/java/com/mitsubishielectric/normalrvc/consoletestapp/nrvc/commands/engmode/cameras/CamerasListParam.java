/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode.cameras;

import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.impl.CliParam;

@CliCmdName("ex|in")
@CliCmdDesc("config list type")
public class CamerasListParam extends CliParam {
    @Override
    public void parseValue(String value) {
        CamerasListParamEnum val = Enum.valueOf(CamerasListParamEnum.class, value);
        setValue(val);
    }

    @Override
    public Enum[] getValues() {
        return CamerasListParamEnum.values();
    }
}
