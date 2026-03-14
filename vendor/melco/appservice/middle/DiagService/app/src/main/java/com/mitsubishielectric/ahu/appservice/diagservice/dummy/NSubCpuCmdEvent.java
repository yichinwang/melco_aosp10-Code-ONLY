/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.dummy;

@SuppressWarnings({"unused", "WeakerAccess"})        //将来拡張用
public class NSubCpuCmdEvent {
    public int mSubCmd;
    public int mCmdId;
    public int mSize;
    public final byte[] mBuff = new byte[248];
}
