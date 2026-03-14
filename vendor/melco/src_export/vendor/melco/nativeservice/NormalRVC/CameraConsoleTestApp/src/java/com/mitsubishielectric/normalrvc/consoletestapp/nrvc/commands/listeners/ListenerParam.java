/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.listeners;

import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.impl.CliParam;

@CliCmdName("add|remove|status")
@CliCmdDesc("listener operation")
class ListenerParam extends CliParam {
    @Override
    public void parseValue(String value) {
        setValue(Enum.valueOf(ListenerParamEnum.class, value));
    }

    @Override
    public Enum[] getValues() {
        return ListenerParamEnum.values();
    }
}
