package com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu;

import org.junit.Test;

import static org.junit.Assert.*;

public class UpdateFailedExceptionTest {
    private static final int mTestErrorCodes[] = {-1, 0, 1, 42, 88};
    private static final String mTestString = "testString";

    @Test
    public void getErrorCode() {
        for (int i = 0; i < mTestErrorCodes.length; ++i) {
            UpdateFailedException test = new UpdateFailedException(mTestString, mTestErrorCodes[i]);
            assertEquals(mTestErrorCodes[i], test.getErrorCode());
        }
    }
}