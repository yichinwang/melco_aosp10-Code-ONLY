/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.touch;

import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.impl.CliParam;

@CliCmdName("touch|untouch|convert")
@CliCmdDesc("touch manager operations")
public class TouchManagerParam extends CliParam {

    @Override
    public void parseValue(String value) {
        TouchManagerParamEnum data = Enum.valueOf(TouchManagerParamEnum.class, value);
        setValue(data);
    }

    @Override
    public Enum[] getValues() {
        return TouchManagerParamEnum.values();
    }
}
