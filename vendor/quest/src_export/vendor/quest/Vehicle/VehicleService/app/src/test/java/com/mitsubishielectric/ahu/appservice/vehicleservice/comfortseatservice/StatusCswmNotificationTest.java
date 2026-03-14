package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.powermock.core.classloader.annotations.PrepareForTest;

import static org.junit.Assert.*;
@PrepareForTest(StatusCswmNotification.class)
public class StatusCswmNotificationTest {
     StatusCswmNotification mStatusCswmNotification;
    @Before
    public void setUp() throws Exception {
        mStatusCswmNotification =new StatusCswmNotification();
    }
    @Test
    public void test_constructor(){
        Assert.assertNotNull(mStatusCswmNotification);
    }
}