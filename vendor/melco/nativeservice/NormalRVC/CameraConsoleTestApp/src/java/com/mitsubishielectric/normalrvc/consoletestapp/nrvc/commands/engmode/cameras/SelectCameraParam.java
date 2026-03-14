/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode.cameras;

import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.impl.CliParam;

@CliCmdName("index")
@CliCmdDesc("Camera index in list")
public class SelectCameraParam extends CliParam {
    @Override
    public void parseValue(String value) {
        int index = Integer.parseInt(value);
        setValue(index);
    }

    @Override
    public Enum[] getValues() {
        return null;
    }
}
