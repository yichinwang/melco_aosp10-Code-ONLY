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
@PrepareForTest(Climate1StatusNotification.class)

public class Climate1StatusNotificationTest {
    @InjectMocks
    Climate1StatusNotification mClimate1StatusNotification;


    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mClimate1StatusNotification = new Climate1StatusNotification();

    }
    @Test
    public void test_constructor() {
        Assert.assertNotNull(mClimate1StatusNotification);
    }
}