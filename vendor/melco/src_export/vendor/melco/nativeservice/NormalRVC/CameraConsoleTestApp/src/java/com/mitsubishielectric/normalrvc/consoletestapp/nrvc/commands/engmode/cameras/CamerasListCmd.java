/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode.cameras;

import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.NrvcCliCmd;
import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode.mode.IEngModeCmdHandler;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.ICliParam;
import com.mitsubishielectric.ahu.normalrvc.IEMCameraConfig;
import com.mitsubishielectric.ahu.normalrvc.IEMCameraConfigList;
import com.mitsubishielectric.ahu.normalrvc.IEngineeringMode;

import java.util.Collections;
import java.util.List;

@CliCmdName("cameraList")
@CliCmdDesc("obtains a cameras list")
public class CamerasListCmd extends NrvcCliCmd implements IEngModeCmdHandler {
    private IEngineeringMode mEngineeringMode;
    private List<ICamerasListCmdHandler> mHandlers;

    public CamerasListCmd(List<ICamerasListCmdHandler> handlers) {
        super(Collections.singletonList(new CamerasListParam()));

        mHandlers = handlers;
    }

    @Override
    protected void execute() throws Exception {
        if (mEngineeringMode == null) {
            System.out.println("Engineering mode was not obtain yet");
            return;
        }

        ICliParam param = getParams().get(0);
        CamerasListParamEnum value = (CamerasListParamEnum)param.getValue();
        boolean isExternal;
        switch (value) {
            case ex:
                isExternal = true;
                break;
            case in:
                isExternal = false;
                break;
            default:
                throw new IllegalArgumentException(
                        String.format("Unexpected value: %s", value));
        }

        IEMCameraConfigList cameraList = mEngineeringMode.getCameraConfigList(isExternal);
        if (cameraList == null) {
            System.out.println("Camera list is null");
            return;
        }

        for (ICamerasListCmdHandler handler : mHandlers) {
            if (handler != null) {
                handler.onCameraListObtained(cameraList);
            }
        }

        int cameraListSize = cameraList.getSize();
        if (cameraListSize == 0) {
            System.out.println("Camera list is empty");
            return;
        }

        System.out.printf("Obtained %d cameras\n", cameraListSize);
        for (int i=0; i<cameraListSize; i++) {
            IEMCameraConfig cameraConfig = cameraList.getItem(i);
            System.out.printf(
                    "Camera: %s resolution: %dx%d\n",
                    cameraConfig.getName(),
                    cameraConfig.getCameraResolutionWidth(),
                    cameraConfig.getCameraResolutionHeight());
        }
    }

    @Override
    public void onEngModeObtained(IEngineeringMode engineeringMode) {
        mEngineeringMode = engineeringMode;
        if (mEngineeringMode == null) {
            System.out.println("Engineering mode was reset");
        }
    }
}
