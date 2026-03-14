package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.powermock.core.classloader.annotations.PrepareForTest;

import static org.junit.Assert.*;
@PrepareForTest(HvacA1StatusNotification.class)
public class HvacA1StatusNotificationTest {
    HvacA1StatusNotification mHvacA1StatusNotification;

    @Before
    public void setUp() throws Exception {
        mHvacA1StatusNotification=new HvacA1StatusNotification();
    }
    @Test
    public void test_constructor(){
        Assert.assertNotNull(mHvacA1StatusNotification);
    }
}