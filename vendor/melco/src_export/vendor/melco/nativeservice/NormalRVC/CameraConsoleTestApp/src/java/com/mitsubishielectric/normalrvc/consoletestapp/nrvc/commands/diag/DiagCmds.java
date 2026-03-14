/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.diag;

import com.mitsubishielectric.normalrvc.consoletestapp.shell.ICliCmd;

import java.util.Collections;
import java.util.List;

public class DiagCmds {

    public static List<ICliCmd> getCommands() {
        return Collections.singletonList(
                new SendDiagCmd());
    }
}
