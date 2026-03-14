/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice;

public class EKeyPriority {
    public static final int PRIORITY_MIN = 0;
    public static final int PRIORITY_RESIDENT = 32;
    public static final int PRIORITY_FOREGROUND = 64;
    public static final int PRIORITY_OVERLAY = 128;
    public static final int PRIORITY_INTERRUPT = 192;
    public static final int PRIORITY_MAX = 255;
}
