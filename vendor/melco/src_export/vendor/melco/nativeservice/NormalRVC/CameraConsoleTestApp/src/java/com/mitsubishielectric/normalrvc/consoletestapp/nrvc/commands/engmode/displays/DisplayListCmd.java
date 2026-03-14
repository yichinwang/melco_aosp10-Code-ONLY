/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode.displays;

import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.NrvcCliCmd;
import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode.cameras.ISelectCameraHandler;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;
import com.mitsubishielectric.ahu.normalrvc.IEMDisplayConfig;
import com.mitsubishielectric.ahu.normalrvc.IEMDisplayInfoList;

@CliCmdName("displayList")
@CliCmdDesc("lists camera displays")
public class DisplayListCmd extends NrvcCliCmd implements ISelectCameraHandler {
    private IEMDisplayInfoList mDisplays;
    private int mCameraIndex;
    private String mCameraName;

    @Override
    public void onDisplayListObtained(int cameraIndex,
                                      String cameraName,
                                      IEMDisplayInfoList displays) {
        mCameraIndex = cameraIndex;
        mCameraName = cameraName == null ? "NO_NAME" : cameraName;
        mDisplays = displays;
    }

    @Override
    protected void execute() throws Exception {
        if (mDisplays == null) {
            System.out.println("Camera is not selected yet");
            return;
        }

        int displaySize = mDisplays.getSize();
        System.out.printf(
                "Camera %d %s contains %d displays\n",
                mCameraIndex,
                mCameraName,
                displaySize);

        for (int i=0; i<displaySize; i++) {
            IEMDisplayConfig displayConfig = mDisplays.getItem(i);
            System.out.printf(
                    "Display %d. Resolution: %dx%d\n",
                    i,
                    displayConfig.getDisplayResolutionWidth(),
                    displayConfig.getDisplayResolutionHeight());
        }
    }
}
