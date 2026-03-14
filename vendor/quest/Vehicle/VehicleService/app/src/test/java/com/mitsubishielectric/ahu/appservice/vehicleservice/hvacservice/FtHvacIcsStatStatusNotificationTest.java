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
@PrepareForTest(FtHvacIcsStatStatusNotification.class)

public class FtHvacIcsStatStatusNotificationTest {
    @InjectMocks
    FtHvacIcsStatStatusNotification mFtHvacIcsStatStatusNotification  ;


    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mFtHvacIcsStatStatusNotification = new FtHvacIcsStatStatusNotification();

    }
    @Test
    public void test_constructor(){
        Assert.assertNotNull(mFtHvacIcsStatStatusNotification);
    }

}