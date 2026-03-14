package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.*;

public class Climate3StatusGettingRequestTest {
    @InjectMocks
    Climate3StatusGettingRequest mClimate3StatusGettingRequest;


    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mClimate3StatusGettingRequest = new Climate3StatusGettingRequest();


    }
    @Test
    public void test_constructor(){
        Assert.assertNotNull(mClimate3StatusGettingRequest);
    }
}