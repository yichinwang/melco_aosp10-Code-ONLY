/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.camera;

import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.impl.CliParam;

@CliCmdName("start|stop|activate")
@CliCmdDesc("camera operations")
public class CameraParam extends CliParam {

    @Override
    public void parseValue(String value) {
        CameraParamEnum data = Enum.valueOf(CameraParamEnum.class, value);
        setValue(data);
    }

    @Override
    public Enum[] getValues() {
        return CameraParamEnum.values();
    }
}
