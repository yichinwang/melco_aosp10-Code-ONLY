/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.zoom;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.normalrvc.IZoomButtonStatusListener;
import com.mitsubishielectric.ahu.normalrvc.IZoomManager;
import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.NrvcCliCmd;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.ICliParam;

import java.util.Collections;

@CliCmdName("zoom")
@CliCmdDesc("zoom external api commands")
class ZoomCmd extends NrvcCliCmd {

    static class ZoomListener extends IZoomButtonStatusListener.Stub {
        @Override
        public void onZoomButtonStatusUpdate(int status) {
            System.out.println("warning, ButtonStatusUpdate changed to: " + status);
        }
    }

    static private IZoomManager mZoomManager = null;

    private IZoomButtonStatusListener mZoomButtonStatusListener;

    ZoomCmd() {
        super(Collections.singletonList(new ZoomParam()));
        try {
            mZoomManager = sService.getZoomManager();
            addListener();
            printShortHelp();
        } catch (RemoteException exception) {
            System.out.println("remote exception got: " + exception.toString());
        }
    }

    @Override
    protected void execute() throws Exception {
        ICliParam param = getParams().get(0);
        ZoomParamEnum value = (ZoomParamEnum) param.getValue();

        if (value != null) {

            if (mZoomManager != null) {

                switch (value) {
                    // logic according to parameter

                    case enable:
                        System.out.println("setting zoom to true");
                        mZoomManager.setZoomButtonPressState(true);
                        break;

                    case disable:
                        System.out.println("setting zoom to false");
                        mZoomManager.setZoomButtonPressState(false);
                        break;

                    case getStatus:
                        System.out.println("zoom state: " + mZoomManager.getZoomButtonStatus());
                        break;

                    case addListener:
                        addListener();
                        break;

                    case rmListener:
                        removeListener();
                        break;

                    default:
                        throw new IllegalArgumentException(String.format("Unexpected value: '%s'", value));
                }
            } else {
                System.out.println("no manager, can't use api");
            }

        } else {
            printFullHelp();
        }
    }

    private void removeListener() {

        if (mZoomButtonStatusListener != null) {

            try {
                mZoomManager.removeZoomButtonStatusListener(mZoomButtonStatusListener);
                mZoomButtonStatusListener = null;
                System.out.println("listener removed");
            } catch (RemoteException exception) {
                System.out.println("error removing listener: " + exception.toString());
            }

        } else {
            System.out.println("already removed");
        }
    }

    private void addListener() {

        if (mZoomButtonStatusListener == null) {

            try {
                mZoomButtonStatusListener = new ZoomListener();
                mZoomManager.addZoomButtonStatusListener(mZoomButtonStatusListener);
                System.out.println("listener added");
            } catch (RemoteException exception) {
                System.out.println("error adding listener: " + exception.toString());
            }

        } else {
            System.out.println("already added");
        }
    }
}
