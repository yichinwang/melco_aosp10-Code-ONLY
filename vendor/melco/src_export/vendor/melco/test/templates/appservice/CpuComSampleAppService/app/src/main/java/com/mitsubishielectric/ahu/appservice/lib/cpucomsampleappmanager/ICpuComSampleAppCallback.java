/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.cpucomsampleappmanager;

public interface ICpuComSampleAppCallback {
    void onObtained(String echoCommandData);
}
