/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice;

public class Logger {

    public Logger(String className) {}

    public Logger(String className, String tag) {}

    public void d(String message) {}

    public void e(String message) {}

    public void e(String message, Throwable e) {}

    public void uml(int debuglevel, String message) {}

    public void uml1(String message) {}
}
