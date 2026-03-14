package com.mitsubishielectric.ahu.appservice.vehicleservice.etservice;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.powermock.core.classloader.annotations.PrepareForTest;

import static org.junit.Assert.*;
@PrepareForTest(BcmFd10StatusGettingRequest.class)

public class BcmFd10StatusGettingRequestTest {
  BcmFd10StatusGettingRequest mBcmFd10StatusGettingRequest;
    @Before
    public void setUp() throws Exception {
        mBcmFd10StatusGettingRequest =new BcmFd10StatusGettingRequest();
    }
    @Test
    public void test_constructor(){
        Assert.assertNotNull(mBcmFd10StatusGettingRequest);
    }
}