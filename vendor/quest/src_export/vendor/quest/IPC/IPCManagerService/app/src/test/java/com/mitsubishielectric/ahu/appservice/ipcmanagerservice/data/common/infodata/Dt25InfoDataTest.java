package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.*;


@RunWith(PowerMockRunner.class)
@PrepareForTest({Dt25InfoData.class, DefaultInfoCode.class})
public class Dt25InfoDataTest {

    Dt25InfoData dt25InfoData;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        dt25InfoData = new Dt25InfoData();
    }

    @Test
    public void test_getInstance() throws Exception {
        Assert.assertNotNull(dt25InfoData);
    }


    @Test
    public void test_getModelName() throws Exception {
        Assert.assertEquals(IpcServiceManagerConstants.VehicleModel.VEHICLE_DT25,
                dt25InfoData.getModelName());
    }
}