/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.status;

import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.NrvcCliCmd;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;

@CliCmdName("hatch")
@CliCmdDesc("gets the hatch status")
class HatchStatusCmd extends NrvcCliCmd {
    @Override
    protected void execute() throws Exception {
        boolean res = sService.getHatchOpenedStatus();
        System.out.printf("Hatch status: %b\n", res);
    }
}
