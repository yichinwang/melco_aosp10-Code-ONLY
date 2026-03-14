/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.util;

import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCInt;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;

import org.mockito.invocation.Invocation;
import org.mockito.stubbing.Answer;

public class MelcoPLTestHelper {
    protected Answer<Invocation> getVCByteAnswer(byte value) {
        return invocation -> {
            invocation.getArgumentAt(1, VCByte.class).value = value;
            return null; // void method in a block-style lambda, so return null
        };
    }

    protected Answer<Invocation> getVCByteArrayAnswer(byte[] value) {
        return invocation -> {
            byte[] modifiable = invocation.getArgumentAt(1, byte[].class);
            System.arraycopy(value, 0, modifiable, 0, modifiable.length);
            return null; // void method in a block-style lambda, so return null
        };
    }

    protected Answer<Invocation> getVCStringAnswer(String value) {
        return invocation -> {
            invocation.getArgumentAt(1, VCString.class).value = value;
            return null; // void method in a block-style lambda, so return null
        };
    }

    protected Answer<Invocation> getVCIntAnswer(int value) {
        return invocation -> {
            invocation.getArgumentAt(1, VCInt.class).value = value;
            return null; // void method in a block-style lambda, so return null
        };
    }
}