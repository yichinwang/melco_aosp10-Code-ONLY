package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.*;
@PrepareForTest(OutOfRangeException.class)

public class OutOfRangeExceptionTest {
    @InjectMocks
    OutOfRangeException mOutOfRangeException;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mOutOfRangeException = new OutOfRangeException("msg");
    }
    @Test
    public void test_constructor(){
        Assert.assertNotNull(mOutOfRangeException);
    }


}