package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice;

import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.Climate1StatusGettingRequest;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.powermock.core.classloader.annotations.PrepareForTest;

import static org.junit.Assert.*;
@PrepareForTest(Cswma1StatusNotification.class)

public class Cswma1StatusNotificationTest {
    @InjectMocks
     Cswma1StatusNotification mCswma1StatusNotification ;


    @Before
    public void setUp() throws Exception {
        mCswma1StatusNotification =new Cswma1StatusNotification();
    }
    @Test
    public void test_constructor(){
        Assert.assertNotNull(mCswma1StatusNotification);
    }
}