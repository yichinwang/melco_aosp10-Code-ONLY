/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.status;

import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.NrvcCliCmd;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;

@CliCmdName("input")
@CliCmdDesc("gets video input status")
class VideoInputStatusCmd extends NrvcCliCmd {
    @Override
    protected void execute() throws Exception {
        int inputStatus = sService.getVideoInputStatus();
        System.out.printf("Input status: %s\n", inputStatus);
    }
}
