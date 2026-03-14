/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.touch;

import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.impl.CliParam;

public class IntegerCoordsParamsXY extends CliParam {

    @Override
    public void parseValue(String value) {
        int data = Integer.parseInt(value);
        setValue(data);
    }

    @Override
    public Enum[] getValues() {
        return null;
    }
}
