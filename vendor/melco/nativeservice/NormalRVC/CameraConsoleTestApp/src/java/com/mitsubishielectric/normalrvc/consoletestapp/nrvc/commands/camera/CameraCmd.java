/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.camera;

import android.os.RemoteException;

import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.NrvcCliCmd;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.ICliParam;

import java.util.Collections;

@CliCmdName("camera")
@CliCmdDesc("camera commands")
class CameraCmd extends NrvcCliCmd {
    private static RvcStatusListener sListener = new RvcStatusListener();

    private boolean mActivated = false;

    CameraCmd() {
        super(Collections.singletonList(new CameraParam()));
    }

    @Override
    protected void execute() throws Exception {
        ICliParam param = getParams().get(0);
        CameraParamEnum value = (CameraParamEnum) param.getValue();
        switch (value) {
            case activate:
                activateCamera();
                break;
            case start:
                startCamera();
                break;
            case stop:
                stopCamera();
                break;
            case type:
                getCameraType();
                break;
            default:
                throw new IllegalArgumentException(String.format("Unexpected value: '%s'", value));
        }
    }

    private void startCamera() throws RemoteException {
        sService.start(0);
    }

    private void stopCamera() throws RemoteException {
        sService.stop();
    }

    private void activateCamera() throws RemoteException {
        if (mActivated) {
            System.out.println("Camera already activated");
            return;
        }

        sService.activate(sListener);
        mActivated = true;
    }

    private void getCameraType() throws RemoteException {
        int camType = sService.getCameraType();
        System.out.printf("Camera type: %d\n", camType);
    }
}