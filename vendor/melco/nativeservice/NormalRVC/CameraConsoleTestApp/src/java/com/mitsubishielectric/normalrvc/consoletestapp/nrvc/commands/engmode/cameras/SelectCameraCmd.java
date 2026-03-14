/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode.cameras;

import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.NrvcCliCmd;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.ICliParam;
import com.mitsubishielectric.ahu.normalrvc.IEMCameraConfig;
import com.mitsubishielectric.ahu.normalrvc.IEMCameraConfigList;
import com.mitsubishielectric.ahu.normalrvc.IEMDisplayInfoList;

import java.util.Collections;
import java.util.List;

@CliCmdName("selectCamera")
@CliCmdDesc("set current camera")
public class SelectCameraCmd extends NrvcCliCmd implements ICamerasListCmdHandler {
    private IEMCameraConfigList mCameraList;
    private List<ISelectCameraHandler> mHandlers;

    public SelectCameraCmd(List<ISelectCameraHandler> handlers) {
        super(Collections.singletonList(new SelectCameraParam()));

        mHandlers = handlers;
    }

    @Override
    protected void execute() throws Exception {
        if (mCameraList == null) {
            System.out.println("Camera list not obtain yet");
            return;
        }

        ICliParam param = getParams().get(0);
        int index = (int)param.getValue();
        if (index < 0) {
            System.out.printf("Index %d cannot be less 0\n", index);
            return;
        }

        int cameraCount = mCameraList.getSize();
        if (index >= cameraCount) {
            System.out.printf("Index %d cannot be more %d (count of cameras)\n",
                              index,
                              cameraCount);
            return;
        }

        IEMCameraConfig cameraConfig = mCameraList.getItem(index);
        IEMDisplayInfoList displays = cameraConfig.select();

        System.out.printf(
                "Selected camera: %s resolution: %dx%d. Display count: %d\n",
                cameraConfig.getName(),
                cameraConfig.getCameraResolutionWidth(),
                cameraConfig.getCameraResolutionHeight(),
                displays.getSize());

        for (ISelectCameraHandler handler : mHandlers) {
            if (handler != null) {
                handler.onDisplayListObtained(index, cameraConfig.getName(), displays);
            }
        }
    }

    @Override
    public void onCameraListObtained(IEMCameraConfigList cameraList) {
        mCameraList = cameraList;
    }
}
