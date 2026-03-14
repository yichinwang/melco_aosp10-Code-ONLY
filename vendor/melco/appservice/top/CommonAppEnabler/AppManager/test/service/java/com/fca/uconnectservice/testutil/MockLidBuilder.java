/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.testutil;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.liddataproviderinterface.LidErrorStatus;
import com.mitsubishielectric.ahu.appservice.liddataproviderinterface.LidValue;

public class MockLidBuilder {

    private String mName;

    private boolean mIsError;

    private LidErrorStatus mErrorStatus;

    private LidValue.Type mType;

    private Number mValue;

    public MockLidBuilder setName(String name) {
        mName = name;
        return this;
    }

    public MockLidBuilder setIsError(boolean isError) {
        mIsError = isError;
        return this;
    }

    public MockLidBuilder setErrorStatus(LidErrorStatus errorStatus) {
        mErrorStatus = errorStatus;
        return this;
    }

    public MockLidBuilder setType(LidValue.Type type) {
        mType = type;
        return this;
    }

    public MockLidBuilder setValue(Number value) {
        mValue = value;
        return this;
    }

    public LidValue build() {
        LidValue lidMock = mock(LidValue.class);
        when(lidMock.getName()).thenReturn(mName);
        when(lidMock.isError()).thenReturn(mIsError);
        when(lidMock.getError()).thenReturn(mErrorStatus);
        when(lidMock.getType()).thenReturn(mType);
        when(lidMock.getValue()).thenReturn(mValue);
        return lidMock;
    }

    public static LidValue mockLidInt(String name, int value) {
        return new MockLidBuilder()
                .setName(name)
                .setType(LidValue.Type.VAL_INT)
                .setValue(value)
                .build();
    }

    public static LidValue mockLidFloat(String name, float value) {
        return new MockLidBuilder()
                .setName(name)
                .setType(LidValue.Type.VAL_FLOAT)
                .setValue(value)
                .build();
    }

    public static LidValue mockLidLong(String name, long value) {
        return new MockLidBuilder()
                .setName(name)
                .setType(LidValue.Type.VAL_LONG)
                .setValue(value)
                .build();
    }

    public static LidValue mockLidUndefined(String name) {
        return new MockLidBuilder()
                .setName(name)
                .setType(LidValue.Type.VAL_UNDEFINED)
                .build();
    }

    public static LidValue mockLidError(String name) {
        return new MockLidBuilder()
                .setName(name)
                .setIsError(true)
                .setErrorStatus(LidErrorStatus.ERR_GENERIC)
                .build();
    }

    public static LidValue mockLidError(String name, LidErrorStatus errorStatus) {
        return new MockLidBuilder()
                .setName(name)
                .setIsError(true)
                .setErrorStatus(errorStatus)
                .build();
    }

}
