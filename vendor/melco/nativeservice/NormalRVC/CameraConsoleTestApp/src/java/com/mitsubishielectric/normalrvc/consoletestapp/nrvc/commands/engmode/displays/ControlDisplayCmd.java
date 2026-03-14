/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.engmode.displays;

import android.os.RemoteException;

import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.NrvcCliCmd;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.ICliParam;
import com.mitsubishielectric.ahu.normalrvc.IEMDisplayControl;

import java.util.Arrays;

@CliCmdName("controlDisplay")
@CliCmdDesc("Get or sets display control attributes")
public class ControlDisplayCmd extends NrvcCliCmd implements ISelectDisplayHandler {
    private int mIndex;
    private IEMDisplayControl mControl;

    public ControlDisplayCmd() {
        super(Arrays.<ICliParam>asList(
                new ControlDisplayAttrParam(),
                new ControlDisplayValueParam()
        ));
    }

    @Override
    public void onControlSelected(int index, IEMDisplayControl control) {
        mIndex = index;
        mControl = control;
    }

    @Override
    protected void execute() throws Exception {
        if (mControl == null) {
            System.out.println("Display control is not selected yet");
            return;
        }

        ICliParam attrParam = getParams().get(0);
        ICliParam valueParam = getParams().get(1);

        ControlDisplayAttrParamEnum attr = (ControlDisplayAttrParamEnum)attrParam.getValue();

        if (valueParam.getValue() == null) {
            getValue(attr);
            return;
        }

        double value = (double)valueParam.getValue();
        setValue(attr, value);
    }

    private void getValue(ControlDisplayAttrParamEnum attr) throws RemoteException {
        Object value = null;
        switch (attr) {
            case appear:
                value = mControl.getAppear();
                break;
            case brightness:
                value = mControl.getBrightness();
                break;
            case contrast:
                value = mControl.getContrast();
                break;
            case down:
                value = mControl.getDown();
                break;
            case hue:
                value = mControl.getHue();
                break;
            case left:
                value = mControl.getLeft();
                break;
            case right:
                value = mControl.getRight();
                break;
            case top:
                value = mControl.getTop();
                break;
            case startX:
                value = mControl.getStartPositionX();
                break;
            case startY:
                value = mControl.getStartPositionY();
                break;
            case scaling:
                value = mControl.getScaling();
                break;
            case saturation:
                value = mControl.getSaturation();
                break;
            default:
                throw new IllegalArgumentException(
                        String.format("Unexpected value: '%s'", attr));
        }

        System.out.printf("Display %d. %s = ", mIndex, attr);
        System.out.println(value);
    }

    private void setValue(ControlDisplayAttrParamEnum attr, double value) throws RemoteException {
        switch (attr) {
            case appear:
                mControl.setAppear((int)value);
                break;
            case brightness:
                mControl.setBrightness((int)value);
                break;
            case contrast:
                mControl.setContrast((int)value);
                break;
            case down:
                mControl.setDown((int)value);
                break;
            case hue:
                mControl.setHue((int)value);
                break;
            case left:
                mControl.setLeft((int)value);
                break;
            case right:
                mControl.setRight((int)value);
                break;
            case top:
                mControl.setTop((int)value);
                break;
            case startX:
                mControl.setStartPositionX((int)value);
                break;
            case startY:
                mControl.setStartPositionY((int)value);
                break;
            case scaling:
                mControl.setScaling((int)value);
                break;
            case saturation:
                mControl.setSaturation((float)value);
                break;
            default:
                throw new IllegalArgumentException(
                        String.format("Unexpected value: '%s'", attr));
        }

        System.out.printf("Display %d. Value of %s was changed\n", mIndex, attr);
    }
}
