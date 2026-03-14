package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception;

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
@PrepareForTest(AvailabilityError.class)

public class AvailabilityErrorTest {
    @InjectMocks
    AvailabilityError mAvailabilityError ;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mAvailabilityError = new AvailabilityError("msg");
    }
    @Test
    public void test_constructor(){
        Assert.assertNotNull(mAvailabilityError);
    }

}
