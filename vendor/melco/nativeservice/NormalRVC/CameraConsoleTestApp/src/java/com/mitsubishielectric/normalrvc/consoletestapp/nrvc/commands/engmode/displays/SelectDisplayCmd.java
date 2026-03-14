/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode.displays;

import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.NrvcCliCmd;
import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode.cameras.ISelectCameraHandler;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.ICliParam;
import com.mitsubishielectric.ahu.normalrvc.IEMDisplayConfig;
import com.mitsubishielectric.ahu.normalrvc.IEMDisplayControl;
import com.mitsubishielectric.ahu.normalrvc.IEMDisplayInfoList;

import java.util.Collections;
import java.util.List;

@CliCmdName("selectDisplay")
@CliCmdDesc("selects current display")
public class SelectDisplayCmd extends NrvcCliCmd implements ISelectCameraHandler {
    private List<ISelectDisplayHandler> mHandlers;
    private IEMDisplayInfoList mDisplays;

    public SelectDisplayCmd(List<ISelectDisplayHandler> handlers) {
        super(Collections.singletonList(new SelectDisplayParam()));

        mHandlers = handlers;
    }

    @Override
    public void onDisplayListObtained(int cameraIndex,
                                      String cameraName,
                                      IEMDisplayInfoList displays) {
        mDisplays = displays;
    }

    @Override
    protected void execute() throws Exception {
        if (mDisplays == null) {
            System.out.println("Camera is not selected yet");
            return;
        }

        ICliParam param = getParams().get(0);
        int index = (int)param.getValue();
        if (index < 0) {
            System.out.printf("Index %d cannot be less 0\n", index);
            return;
        }

        int displayCount = mDisplays.getSize();
        if (index >= displayCount) {
            System.out.printf("Index %d cannot be more %d (count fo displays)\n",
                              index,
                              displayCount);
            return;
        }

        IEMDisplayConfig displayConfig = mDisplays.getItem(index);
        IEMDisplayControl control = displayConfig.select();
        System.out.println("Selected display:");

        System.out.printf("Hue: %d\n", control.getHue());
        System.out.printf("Saturation: %f\n", control.getSaturation());

        System.out.printf("Contrast: %d\n", control.getContrast());
        System.out.printf("Brightness: %d\n", control.getBrightness());

        System.out.printf("Scaling: %d\n", control.getScaling());
        System.out.printf("Appear: %d\n", control.getAppear());

        System.out.printf("Left: %d\n", control.getLeft());
        System.out.printf("Top: %d\n", control.getTop());
        System.out.printf("Right: %d\n", control.getRight());
        System.out.printf("Down: %d\n", control.getDown());

        System.out.printf("Start X: %d\n", control.getStartPositionX());
        System.out.printf("Start Y: %d\n", control.getStartPositionY());

        for (ISelectDisplayHandler handler : mHandlers) {
            if (handler != null) {
                handler.onControlSelected(index, control);
            }
        }
    }
}
