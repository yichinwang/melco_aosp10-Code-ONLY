/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.unpacker;

public interface IUnpackListener {

    public void onUnpackStart();

    public void onUnpackSuccess(PackageVersionInfo info);

    public void onUnpackError(String msg, int code);
}
