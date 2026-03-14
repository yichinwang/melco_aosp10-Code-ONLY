/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode;

import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode.cameras.CamerasListCmd;
import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode.cameras.SelectCameraCmd;
import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode.config.ConfigCmd;
import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode.displays.ControlDisplayCmd;
import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode.displays.DisplayListCmd;
import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode.displays.SelectDisplayCmd;
import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode.mode.EngModeCmd;
import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode.mode.IEngModeCmdHandler;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.ICliCmd;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class EngModeCmds {
    public static List<ICliCmd> getCommands() {
        ControlDisplayCmd controlDisplayCmd = new ControlDisplayCmd();
        DisplayListCmd displayListCmd = new DisplayListCmd();
        ConfigCmd configCmd = new ConfigCmd();

        SelectDisplayCmd selectDisplayCmd = new SelectDisplayCmd(
                Collections.singletonList(controlDisplayCmd));

        SelectCameraCmd selectCameraCmd = new SelectCameraCmd(
                Arrays.asList(
                        displayListCmd,
                        selectDisplayCmd));

        CamerasListCmd camerasListCmd = new CamerasListCmd(
                Collections.singletonList(selectCameraCmd));

        List<IEngModeCmdHandler> engModeHandlers = Arrays.asList(
                configCmd,
                camerasListCmd);

        return Arrays.asList(
                new EngModeCmd(engModeHandlers),
                configCmd,
                camerasListCmd,
                displayListCmd,
                selectCameraCmd,
                selectDisplayCmd,
                controlDisplayCmd);
    }
}
