/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.status;

import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertFalse;
import static junit.framework.TestCase.assertTrue;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Matchers.anyInt;
import static org.powermock.api.mockito.PowerMockito.doAnswer;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.Parcel;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        Parcel.class,
        UPDATE_STATUS.class
})
public class UpdateStatusTest {
    private int mValue = 0;

    @Mock
    Parcel mockParcel;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.suppress(PowerMockito.method(Parcel.class, "init"));
        PowerMockito.suppress(PowerMockito.method(Parcel.class, "nativeWriteInt"));
        PowerMockito.suppress(PowerMockito.method(Parcel.class, "nativeReadInt"));
        mockParcel = PowerMockito.spy(Parcel.obtain());

        doAnswer(new Answer() {
            public Object answer(InvocationOnMock invocation) {
                mValue = invocation.getArgumentAt(0, Integer.class);
                return null;
            }
        }).when(mockParcel).writeInt(anyInt());

        when(mockParcel.readInt()).thenAnswer((Answer) invocation -> {
            return mValue;
        });
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFromIntegerNegative() {
        UPDATE_STATUS status = UPDATE_STATUS.fromInteger(-1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFromIntegerOutOfRange() {
        UPDATE_STATUS status = UPDATE_STATUS.fromInteger(UPDATE_STATUS.UPDATE_FINISHED_AB_SYNC_NOT_FINISHED.toInteger()+1);
    }

    @Test()
    public void testFromInteger() {
        assertTrue(UPDATE_STATUS.UPDATE_NOT_STARTED.isEqual(UPDATE_STATUS.fromInteger(0)));
        assertTrue(UPDATE_STATUS.UPDATE_FINISHED.isEqual(UPDATE_STATUS.fromInteger(1)));
        assertTrue(UPDATE_STATUS.UPDATE_ONGOING.isEqual(UPDATE_STATUS.fromInteger(2)));
        assertTrue(UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL.isEqual(UPDATE_STATUS.fromInteger(3)));
        assertTrue(UPDATE_STATUS.UPDATE_FAILED_CONSISTENCY_CHECK_FAILED.isEqual(UPDATE_STATUS.fromInteger(4)));
        assertTrue(UPDATE_STATUS.UPDATE_FINISHED_AB_SYNC_NOT_FINISHED.isEqual(UPDATE_STATUS.fromInteger(5)));
    }

    @Test()
    public void testToInteger() {
        assertEquals(UPDATE_STATUS.UPDATE_NOT_STARTED.toInteger(), 0);
        assertEquals(UPDATE_STATUS.UPDATE_FINISHED.toInteger(), 1);
        assertEquals(UPDATE_STATUS.UPDATE_ONGOING.toInteger(), 2);
        assertEquals(UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL.toInteger(), 3);
        assertEquals(UPDATE_STATUS.UPDATE_FAILED_CONSISTENCY_CHECK_FAILED.toInteger(), 4);
        assertEquals(UPDATE_STATUS.UPDATE_FINISHED_AB_SYNC_NOT_FINISHED.toInteger(), 5);
    }

    @Test()
    public void testGetValue() {
        assertEquals(UPDATE_STATUS.UPDATE_NOT_STARTED.getValue(), 0x00);
        assertEquals(UPDATE_STATUS.UPDATE_FINISHED.getValue(), 0x01);
        assertEquals(UPDATE_STATUS.UPDATE_ONGOING.getValue(), 0x011);
        assertEquals(UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL.getValue(), 0x91);
        assertEquals(UPDATE_STATUS.UPDATE_FAILED_CONSISTENCY_CHECK_FAILED.getValue(), 0x92);
        assertEquals(UPDATE_STATUS.UPDATE_FINISHED_AB_SYNC_NOT_FINISHED.getValue(), 0x96);
    }

    private void testIsEqualImpl(UPDATE_STATUS status) {
        for (int s = 0; s < UPDATE_STATUS.UPDATE_FINISHED_AB_SYNC_NOT_FINISHED.toInteger(); s++) {
            if (status.toInteger() == s)
            {
                assertTrue(status.isEqual(UPDATE_STATUS.fromInteger(s)));
            } else {
                assertFalse(status.isEqual(UPDATE_STATUS.fromInteger(s)));
            }
        }
    }

    @Test()
    public void testIsEqual() {
        testIsEqualImpl(UPDATE_STATUS.UPDATE_NOT_STARTED);
        testIsEqualImpl(UPDATE_STATUS.UPDATE_FINISHED);
        testIsEqualImpl(UPDATE_STATUS.UPDATE_ONGOING);
        testIsEqualImpl(UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL);
        testIsEqualImpl(UPDATE_STATUS.UPDATE_FAILED_CONSISTENCY_CHECK_FAILED);
        testIsEqualImpl(UPDATE_STATUS.UPDATE_FINISHED_AB_SYNC_NOT_FINISHED);
    }

    @Test()
    public void testToString() {
        assertEquals(UPDATE_STATUS.UPDATE_NOT_STARTED.toString(), "UPDATE_NOT_STARTED (0x0)");
        assertEquals(UPDATE_STATUS.UPDATE_FINISHED.toString(), "UPDATE_FINISHED (0x1)");
        assertEquals(UPDATE_STATUS.UPDATE_ONGOING.toString(), "UPDATE_ONGOING (0x11)");
        assertEquals(UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL.toString(), "UPDATE_FAILED_DURING_INSTALL (0x91)");
        assertEquals(UPDATE_STATUS.UPDATE_FAILED_CONSISTENCY_CHECK_FAILED.toString(), "UPDATE_FAILED_CONSISTENCY_CHECK_FAILED (0x92)");
        assertEquals(UPDATE_STATUS.UPDATE_FINISHED_AB_SYNC_NOT_FINISHED.toString(), "UPDATE_FINISHED_AB_SYNC_NOT_FINISHED (0x96)");

    }

    @Test()
    public void testDescribeContents() {
        assertEquals(UPDATE_STATUS.UPDATE_NOT_STARTED.describeContents(), 0);
        assertEquals(UPDATE_STATUS.UPDATE_FINISHED.describeContents(), 0);
        assertEquals(UPDATE_STATUS.UPDATE_ONGOING.describeContents(), 0);
        assertEquals(UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL.describeContents(), 0);
        assertEquals(UPDATE_STATUS.UPDATE_FAILED_CONSISTENCY_CHECK_FAILED.describeContents(), 0);
        assertEquals(UPDATE_STATUS.UPDATE_FINISHED_AB_SYNC_NOT_FINISHED.describeContents(),0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateFromParcelIncorrectValue() {
        mockParcel.writeInt(-1); // write to parcel incorrect value
        UPDATE_STATUS status = UPDATE_STATUS.CREATOR.createFromParcel(mockParcel);
    }

    private boolean createFromParcelImpl(UPDATE_STATUS status) {
        mockParcel.writeInt(status.toInteger()); // write to parcel correct value
        UPDATE_STATUS s = UPDATE_STATUS.CREATOR.createFromParcel(mockParcel);
        return s.isEqual(status);
    }

    @Test()
    public void testCreateFromParcelCorrectValue() {
        assertTrue(createFromParcelImpl(UPDATE_STATUS.UPDATE_NOT_STARTED));
        assertTrue(createFromParcelImpl(UPDATE_STATUS.UPDATE_FINISHED));
        assertTrue(createFromParcelImpl(UPDATE_STATUS.UPDATE_ONGOING));
        assertTrue(createFromParcelImpl(UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL));
        assertTrue(createFromParcelImpl(UPDATE_STATUS.UPDATE_FAILED_CONSISTENCY_CHECK_FAILED));
        assertTrue(createFromParcelImpl(UPDATE_STATUS.UPDATE_FINISHED_AB_SYNC_NOT_FINISHED));
    }

    private boolean writeToParcelImpl(UPDATE_STATUS status) {
        status.writeToParcel(mockParcel, 0);
        return mValue == status.toInteger();
    }

    @Test()
    public void testWriteToParcel() {
        assertTrue(writeToParcelImpl(UPDATE_STATUS.UPDATE_FINISHED));
        assertTrue(writeToParcelImpl(UPDATE_STATUS.UPDATE_FINISHED));
        assertTrue(writeToParcelImpl(UPDATE_STATUS.UPDATE_ONGOING));
        assertTrue(writeToParcelImpl(UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL));
        assertTrue(writeToParcelImpl(UPDATE_STATUS.UPDATE_FAILED_CONSISTENCY_CHECK_FAILED));
        assertTrue(writeToParcelImpl(UPDATE_STATUS.UPDATE_FINISHED_AB_SYNC_NOT_FINISHED));
    }

    @Test()
    public void testCreateFromParcelArray() {
        final int size = 123;
        UPDATE_STATUS[] statuses = UPDATE_STATUS.CREATOR.newArray(size);
        assertTrue(statuses != null && statuses.length == size);
    }

}

