/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.zoom;

import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.impl.CliParam;

@CliCmdName("zoom")
@CliCmdDesc("usage: zoom <command>\n\n" +
        "enable - enable zoom\n" +
        "disable - disable zoom\n" +
        "addListener - make app listen for changes (by default listens)\n" +
        "rmListener - make app delete itself from zoom changes listening\n" +
        "getStatus - get zoom status\n\n")
public class ZoomParam extends CliParam {

    @Override
    public void parseValue(String value) {
        ZoomParamEnum data = Enum.valueOf(ZoomParamEnum.class, value);
        setValue(data);
    }

    @Override
    public Enum[] getValues() {
        return ZoomParamEnum.values();
    }
}
