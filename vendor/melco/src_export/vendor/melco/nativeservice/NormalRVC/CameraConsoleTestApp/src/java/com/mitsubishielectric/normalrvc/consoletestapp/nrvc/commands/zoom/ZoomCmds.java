/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.zoom;

import com.mitsubishielectric.normalrvc.consoletestapp.shell.ICliCmd;

import java.util.Collections;
import java.util.List;

public class ZoomCmds {
    public static List<ICliCmd> getCommands() {
        return Collections.singletonList(new ZoomCmd());
    }
}

// com.mitsubishielectric.normalrvc.console => com.mitsubishielectric.normalrvc.console