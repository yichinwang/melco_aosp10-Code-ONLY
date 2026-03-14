package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;

import static org.junit.Assert.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ToroInfoData.class, DefaultInfoCode.class})
public class ToroInfoDataTest {

    /**
     * Variable to store instance of MxInfoData.
     */
    @InjectMocks
    ToroInfoData mToroInfoData;

    /**
     * Variable to store Media Info Code Id.
     */
    @Mock
    HashMap<Integer, Byte> mMediaInfoCodeId = new HashMap<>();

    /*
     * Method to set up before test begins.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    /*
     * Method to tear down after test ends.
     */
    @After
    public void tearDown() throws Exception {
        mMediaInfoCodeId = null;
    }

    /*
     * Method to test get Vehicle Model Name.
     */
    @Test
    public void getModelName() {
        String result = mToroInfoData.getModelName();
        Assert.assertNotNull(result);
        Assert.assertEquals(result, IpcServiceManagerConstants.VehicleModel.TORO);
    }
}