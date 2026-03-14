/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.shell;

public interface ICliObject {
    String getName();

    String getDescription();

    void printShortHelp();

    void printFullHelp();
}