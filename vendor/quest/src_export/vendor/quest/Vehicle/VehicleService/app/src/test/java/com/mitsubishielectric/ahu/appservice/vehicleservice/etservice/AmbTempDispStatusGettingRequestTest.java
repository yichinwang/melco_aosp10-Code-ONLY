package com.mitsubishielectric.ahu.appservice.vehicleservice.etservice;

import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.StatusCswmNotification;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.powermock.core.classloader.annotations.PrepareForTest;

import static org.junit.Assert.*;
@PrepareForTest(AmbTempDispStatusGettingRequest.class)

public class AmbTempDispStatusGettingRequestTest {
    AmbTempDispStatusGettingRequest mAmbTempDispStatusGettingRequest;
    @Before
    public void setUp() throws Exception {
        mAmbTempDispStatusGettingRequest=new AmbTempDispStatusGettingRequest();
    }
    @Test
    public void test_constructor(){
        Assert.assertNotNull(mAmbTempDispStatusGettingRequest);
    }
}