/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode.displays;

import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.impl.CliParam;

@CliCmdName("[value]")
@CliCmdDesc("display control attribute value. If absent prints a current value")
public class ControlDisplayValueParam extends CliParam {
    @Override
    public void parseValue(String value) {
        Double data = Double.parseDouble(value);
        setValue(data);
    }

    @Override
    public Enum[] getValues() {
        return null;
    }
}
