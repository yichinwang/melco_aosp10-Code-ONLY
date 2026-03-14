package com.mitsubishielectric.ahu.appservice.vehicleservice.etservice;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;

import static org.junit.Assert.*;
@PrepareForTest(AmbTempDispStatusNotification.class)

public class AmbTempDispStatusNotificationTest {
   AmbTempDispStatusNotification mAmbTempDispStatusNotification;
    @Before
    public void setUp() throws Exception {
        // MockitoAnnotations.initMocks(this);

        mAmbTempDispStatusNotification=new AmbTempDispStatusNotification();
    }
    @Test
    public void test_constructor(){
        Assert.assertNotNull(mAmbTempDispStatusNotification);
    }
}