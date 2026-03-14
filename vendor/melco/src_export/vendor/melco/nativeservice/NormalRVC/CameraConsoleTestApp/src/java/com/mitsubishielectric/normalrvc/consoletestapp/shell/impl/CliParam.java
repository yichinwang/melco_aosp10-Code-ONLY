/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.shell.impl;

import com.mitsubishielectric.normalrvc.consoletestapp.shell.ICliParam;

public abstract class CliParam extends CliObject implements ICliParam {
    private Object mValue;

    @Override
    public void printFullHelp() {
        // Nothing to do
    }

    @Override
    public Object getValue() {
        return mValue;
    }

    @Override
    public void reset() {
        mValue = null;
    }

    protected void setValue(Object value) {
        mValue = value;
    }
}