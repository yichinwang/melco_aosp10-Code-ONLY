package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.powermock.core.classloader.annotations.PrepareForTest;

import static org.junit.Assert.*;
@PrepareForTest(ComfortSeatServiceLogId.class)
public class ComfortSeatServiceLogIdTest {
    ComfortSeatServiceLogId mcomfortSeatServiceLogId;

    @Before
    public void setUp() throws Exception {
        mcomfortSeatServiceLogId=new ComfortSeatServiceLogId();
    }
    @Test
    public void test_ComfortSeatServiceLogId() throws Exception{
        Assert.assertNotNull(mcomfortSeatServiceLogId);

    }
}