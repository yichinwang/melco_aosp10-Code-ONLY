package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.powermock.core.classloader.annotations.PrepareForTest;

import static org.junit.Assert.*;
@PrepareForTest(StatusCswmGettingRequest.class)
public class StatusCswmGettingRequestTest {
    StatusCswmGettingRequest mStatusCswmGettingRequest;


    @Before
    public void setUp() throws Exception {
        mStatusCswmGettingRequest=new StatusCswmGettingRequest();
    }
    @Test
    public void test_constructor(){
        Assert.assertNotNull(mStatusCswmGettingRequest);
    }
}