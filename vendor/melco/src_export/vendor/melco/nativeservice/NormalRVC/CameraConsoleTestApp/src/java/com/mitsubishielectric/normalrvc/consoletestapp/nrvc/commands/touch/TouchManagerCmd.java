/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */


package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.touch;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.normalrvc.ITouchEventManager;
import com.mitsubishielectric.ahu.normalrvc.Point;
import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.NrvcCliCmd;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.ICliParam;

import java.util.Arrays;

@CliCmdName("tm")
@CliCmdDesc("touchManager commands")
public class TouchManagerCmd extends NrvcCliCmd {

    TouchManagerCmd() {
        super(Arrays.<ICliParam>asList(
                new TouchManagerParam(),
                new IntegerCoordsParamsXY(),
                new IntegerCoordsParamsXY()
        ));
    }

    @Override
    protected void execute() throws Exception {
        ICliParam pressParam = getParams().get(0);
        TouchManagerParamEnum value = (TouchManagerParamEnum)pressParam.getValue();
        switch(value) {
            case touch:
                doTouch(true);
                break;
            case untouch:
                doTouch(false);
                break;
            case convert:
                convertToCameraCoords(createPoint(true));
                break;
        }
    }

    void doTouch(boolean isTouch) throws RemoteException {
        ITouchEventManager touchEventMgr = sService.getTouchEventManager();
        touchEventMgr.OnTouchEvent(isTouch, createPoint(isTouch));
    }

    Point createPoint(boolean isTouch) {
        Point point = new Point();

        if (isTouch) {
            ICliParam xParam = getParams().get(1);
            ICliParam yParam = getParams().get(2);

            int x = (int)xParam.getValue();
            int y = (int)yParam.getValue();
            point.set(x, y);
        }

        return point;
    }

    void convertToCameraCoords(Point screenCoords) throws RemoteException {
        ITouchEventManager touchEventManager = sService.getTouchEventManager();
        Point cameraCoords = touchEventManager.convertToCameraCoords(screenCoords);
        System.out.println("x: " + cameraCoords.getX() + ",y= " + cameraCoords.getY());
    }
}
