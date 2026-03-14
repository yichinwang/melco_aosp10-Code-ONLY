/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.touch;

import com.mitsubishielectric.normalrvc.consoletestapp.shell.ICliCmd;

import java.util.Collections;
import java.util.List;

public class TouchManagerCmds {
    public static List<ICliCmd> getCommands() {
        return Collections.singletonList(new TouchManagerCmd());
    }
}

// com.mitsubishielectric.normalrvc.console =>
// com.mitsubishielectric.normalrvc.console