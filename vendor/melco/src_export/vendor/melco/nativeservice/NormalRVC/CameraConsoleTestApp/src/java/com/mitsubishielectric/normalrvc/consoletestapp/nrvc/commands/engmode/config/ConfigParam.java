/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode.config;

import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.impl.CliParam;

@CliCmdName("export|end|save")
@CliCmdDesc("operation")
class ConfigParam extends CliParam {
    @Override
    public void parseValue(String value) {
        ConfigParamEnum data = Enum.valueOf(ConfigParamEnum.class, value);
        setValue(data);
    }

    @Override
    public Enum[] getValues() {
        return ConfigParamEnum.values();
    }
}
