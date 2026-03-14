/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc;

import com.mitsubishielectric.normalrvc.consoletestapp.loop.CliCommandLoop;
import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.camera.CameraCmds;
import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.zoom.ZoomCmds;
import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.diag.DiagCmds;
import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode.EngModeCmds;
import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.listeners.ListenersCmds;
import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.status.DelayGuidelineCmds;
import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.touch.TouchManagerCmds;

public class NrvcCommandLoop extends CliCommandLoop {
    @Override
    public void initialize() {
        addCommandRange(CameraCmds.getCommands());
        addCommandRange(DelayGuidelineCmds.getCommands());
        addCommandRange(ListenersCmds.getCommands());
        addCommandRange(DiagCmds.getCommands());
        addCommandRange(EngModeCmds.getCommands());
        addCommandRange(ZoomCmds.getCommands());
	addCommandRange(TouchManagerCmds.getCommands());
    }
}
