/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode.displays;

import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.impl.CliParam;

@CliCmdName("hue|saturation|contrast|brightness|scaling|appear|left|top|right|down|startX|startY")
@CliCmdDesc("display control attribute")
public class ControlDisplayAttrParam extends CliParam {
    @Override
    public void parseValue(String value) {
        ControlDisplayAttrParamEnum data = Enum.valueOf(ControlDisplayAttrParamEnum.class, value);
        setValue(data);
    }

    @Override
    public Enum[] getValues() {
        return ControlDisplayAttrParamEnum.values();
    }
}
