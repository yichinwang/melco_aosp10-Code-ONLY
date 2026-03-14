/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning;

/**
 * Part number version representation base class
 */
public abstract class PartNumberVersion extends AbstractVersion {

    public PartNumberVersion(String s, int len, byte pad) {
        super(s.replaceAll("\\.", "").getBytes(), len, pad);
    }

    public PartNumberVersion(byte[] v, int len, byte pad) {
        super(v, len, pad);
    }
}
