/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.diag;

import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.impl.CliParam;

import java.util.ArrayList;
import java.util.List;

@CliCmdName("data")
@CliCmdDesc("bytes sequence in format 0x01,0xA0 ...")
class SendDiagParam extends CliParam {
    @Override
    public void parseValue(String value) {
        String[] values = value.split(",");
        List<Byte> data = new ArrayList<>();

        for (String item : values) {
            if (value.startsWith("0x")) {
                byte b = Byte.parseByte(item.substring(2), 16);
                data.add(b);
            } else {
                throw new IllegalArgumentException(
                        String.format(
                                "Unable to parse values from '%s'",
                                value));
            }
        }

        setValue(data);
    }

    @Override
    public Enum[] getValues() {
        return null;
    }
}
