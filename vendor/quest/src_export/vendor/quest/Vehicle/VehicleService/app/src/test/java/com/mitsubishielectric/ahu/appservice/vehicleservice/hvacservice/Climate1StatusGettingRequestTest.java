package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import android.os.Parcelable;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest(Climate1StatusGettingRequest.class)
public class Climate1StatusGettingRequestTest {

    @InjectMocks
    Climate1StatusGettingRequest mClimate1StatusGettingRequest;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mClimate1StatusGettingRequest = new Climate1StatusGettingRequest();
    }

@Test
    public void test_constructor(){
        Assert.assertNotNull(mClimate1StatusGettingRequest);
}


}

//Generated with love by TestMe :) Please report issues and submit feature requests at: http://weirddev.com/forum#!/testme