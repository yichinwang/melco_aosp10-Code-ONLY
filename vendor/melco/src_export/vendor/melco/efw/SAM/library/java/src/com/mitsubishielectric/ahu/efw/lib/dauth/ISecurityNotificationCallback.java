/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.dauth;

public interface ISecurityNotificationCallback {
    public void onNotify(boolean enabled, long seqId);
}
