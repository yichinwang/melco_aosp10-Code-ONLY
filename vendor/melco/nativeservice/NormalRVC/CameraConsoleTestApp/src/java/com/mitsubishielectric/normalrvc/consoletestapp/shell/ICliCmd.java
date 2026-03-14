/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.shell;

import java.util.List;

public interface ICliCmd extends ICliObject {
    void runCommand(List<String> paramValues);

    List<ICliParam> getParams();
}