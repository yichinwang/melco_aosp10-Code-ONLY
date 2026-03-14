package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.*;
@RunWith(PowerMockRunner.class)
@PrepareForTest(RHvacIcsStatStatusGettingRequest.class)

public class RHvacIcsStatStatusGettingRequestTest {
    @InjectMocks
    RHvacIcsStatStatusGettingRequest  mRHvacIcsStatStatusGettingRequest;


    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mRHvacIcsStatStatusGettingRequest = new RHvacIcsStatStatusGettingRequest();

    }
    @Test
    public void test_constructor(){
        Assert.assertNotNull(mRHvacIcsStatStatusGettingRequest);
    }
}