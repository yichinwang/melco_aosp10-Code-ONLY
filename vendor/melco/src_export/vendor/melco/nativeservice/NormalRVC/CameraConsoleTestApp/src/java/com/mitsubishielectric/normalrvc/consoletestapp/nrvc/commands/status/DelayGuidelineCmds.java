/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.status;

import com.mitsubishielectric.normalrvc.consoletestapp.shell.ICliCmd;

import java.util.Arrays;
import java.util.List;

public class DelayGuidelineCmds {

    public static List<ICliCmd> getCommands() {
        return Arrays.<ICliCmd>asList(
                new DelaySettingsCmd(),
                new GuideLineSettingsCmd(),
                new HatchStatusCmd(),
                new VideoInputStatusCmd());
    }
}
