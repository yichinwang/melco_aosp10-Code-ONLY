/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.listeners;

import com.mitsubishielectric.normalrvc.consoletestapp.shell.ICliCmd;

import java.util.Arrays;
import java.util.List;

public class ListenersCmds {
    public static List<ICliCmd> getCommands() {
        return Arrays.<ICliCmd>asList(
                new SettingsListenerCmd(),
                new CameraStatusListenerCmd(),
                new DtcListenerCmd());
    }
}
