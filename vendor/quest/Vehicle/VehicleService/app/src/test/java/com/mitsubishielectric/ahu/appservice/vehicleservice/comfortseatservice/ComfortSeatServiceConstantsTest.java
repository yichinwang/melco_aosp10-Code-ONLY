package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.powermock.core.classloader.annotations.PrepareForTest;

import static org.junit.Assert.*;
@PrepareForTest(ComfortSeatServiceConstants.class)
public class ComfortSeatServiceConstantsTest {
        ComfortSeatServiceConstants mComfortSeatServiceConstants;
    @Before
    public void setUp() throws Exception {
        mComfortSeatServiceConstants=new ComfortSeatServiceConstants();
    }
    @Test
    public void test_ComfortSeatServiceConstants() throws Exception{
        Assert.assertNotNull(mComfortSeatServiceConstants);

    }
}