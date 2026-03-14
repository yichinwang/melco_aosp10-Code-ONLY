/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.shell.impl;

import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.ICliObject;

abstract class CliObject implements ICliObject {
    private String mName;
    private String mDescription;

    CliObject() {
        mName = getDeclaredName();
        mDescription = getDeclaredDescription();
    }

    @Override
    public String getName() {
        return mName;
    }

    @Override
    public String getDescription() {
        return mDescription;
    }

    @Override
    public void printShortHelp() {
        System.out.printf("%s - %s\n", mName, mDescription);
    }

    private String getDeclaredName() {
        Class<?> clazz = this.getClass();
        CliCmdName cmdName = clazz.getAnnotation(CliCmdName.class);
        if (cmdName == null) {
            throw new IllegalArgumentException("Command name not found");
        }

        return cmdName.value();
    }

    private String getDeclaredDescription() {
        Class<?> clazz = this.getClass();
        CliCmdDesc cmdDesc = clazz.getAnnotation(CliCmdDesc.class);
        if (cmdDesc == null) {
            throw new IllegalArgumentException("Command description not found");
        }

        return cmdDesc.value();
    }
}