/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.shell.impl;

import com.mitsubishielectric.normalrvc.consoletestapp.shell.ICliCmd;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.ICliParam;

import java.util.ArrayList;
import java.util.List;

public abstract class CliCmd extends CliObject implements ICliCmd {
    private List<ICliParam> mParams;
    protected boolean mPrintDecoration = true;

    public CliCmd(List<ICliParam> params) {
        mParams = params;
    }

    public CliCmd() {
        mParams = new ArrayList<>();
    }

    @Override
    public List<ICliParam> getParams() {
        return mParams;
    }

    @Override
    public void runCommand(List<String> paramValues) {
        if (mPrintDecoration) {
            System.out.printf("Start commands: '%s'\n", getName());
        }

        try {
            parse(paramValues);
            execute();
        } catch (Exception ex) {
            if (mPrintDecoration) {
                System.out.printf("Command '%s' failed\n", getName());
            }

            ex.printStackTrace();
            System.out.println();
            System.out.println();
        }

        if (mPrintDecoration) {
            System.out.printf("Command completed: '%s'\n\n", getName());
        }
    }

    @Override
    public void printFullHelp() {
        printShortHelp();
        if (!mParams.isEmpty()) {
            for (ICliParam item : mParams) {
                System.out.print("  ");
                item.printShortHelp();
            }
        }
    }

    protected void parse(List<String> paramValues) {
        for (ICliParam item : mParams) {
            item.reset();
        }

        int size = paramValues.size() > mParams.size()
            ? mParams.size()
            : paramValues.size();

        for (int i=0; i<size; i++) {
            ICliParam item = mParams.get(i);
            item.parseValue(paramValues.get(i));
        }
    }

    protected abstract void execute() throws Exception;
}