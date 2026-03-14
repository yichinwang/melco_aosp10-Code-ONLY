package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.*;


@RunWith(PowerMockRunner.class)
@PrepareForTest({RenegadeMcaInfoData.class, DefaultInfoCode.class})
public class RenegadeMcaInfoDataTest {

    RenegadeMcaInfoData renegadeMcaInfoData;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        renegadeMcaInfoData = new RenegadeMcaInfoData();
    }

    @Test
    public void test_getInstance() throws Exception {
        Assert.assertNotNull(renegadeMcaInfoData);
    }


    @Test
    public void test_getModelName() throws Exception {
        Assert.assertEquals(IpcServiceManagerConstants.VehicleModel.RENEGADE_MCA,
                renegadeMcaInfoData.getModelName());
    }

}