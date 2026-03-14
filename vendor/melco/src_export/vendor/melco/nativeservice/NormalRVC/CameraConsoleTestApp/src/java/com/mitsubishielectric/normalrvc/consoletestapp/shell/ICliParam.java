/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.shell;

public interface ICliParam extends ICliObject {
    void parseValue(String value);

    Object getValue();

    void reset();

    Enum[] getValues();
}