/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import static org.junit.Assert.assertEquals;
import static org.powermock.api.mockito.PowerMockito.when;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class CounterUnitTests {
    private Counter mCounter;

    @Mock IFileOperationWrapper mIFileOperationWrapper;

    @Before
    public void init() {
        mCounter = new Counter(mIFileOperationWrapper);
    }

    @Test
    public void clear() {
        mCounter.clear();
    }

    @Test
    public void getValueNF() {
        when(mIFileOperationWrapper.exists()).thenReturn(true);
        when(mIFileOperationWrapper.readInt()).thenReturn(1);
        assertEquals(1, mCounter.getValue());
    }

    @Test
    public void getValueEF() {
        when(mIFileOperationWrapper.exists()).thenReturn(false);
        assertEquals(0, mCounter.getValue());
    }

    @Test
    public void incrementNF() {
        when(mIFileOperationWrapper.exists()).thenReturn(true);
        when(mIFileOperationWrapper.readInt()).thenReturn(1);
        when(mIFileOperationWrapper.writeInt(2)).thenReturn(true);
        assertEquals(true, mCounter.increment());
    }

    @Test
    public void incrementEF() {
        when(mIFileOperationWrapper.exists()).thenReturn(false);
        when(mIFileOperationWrapper.writeInt(1)).thenReturn(false);
        assertEquals(false, mCounter.increment());
    }

    @Test
    public void set() {
        when(mIFileOperationWrapper.writeInt(1)).thenReturn(true);
        assertEquals(true, mCounter.set(1));
    }
}
