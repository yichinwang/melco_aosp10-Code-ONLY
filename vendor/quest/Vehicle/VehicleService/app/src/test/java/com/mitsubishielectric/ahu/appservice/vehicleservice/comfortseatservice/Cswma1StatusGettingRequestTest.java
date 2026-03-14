package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice;

import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.Climate1StatusGettingRequest;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.*;

@PrepareForTest(Cswma1StatusGettingRequest.class)
public class Cswma1StatusGettingRequestTest {
    @InjectMocks
    Cswma1StatusGettingRequest mCswma1StatusGettingRequest ;


    @Before
    public void setUp() throws Exception {
       // MockitoAnnotations.initMocks(this);
        mCswma1StatusGettingRequest = new Cswma1StatusGettingRequest();

    }
    @Test
    public void test_constructor(){
        Assert.assertNotNull(mCswma1StatusGettingRequest);
    }

}