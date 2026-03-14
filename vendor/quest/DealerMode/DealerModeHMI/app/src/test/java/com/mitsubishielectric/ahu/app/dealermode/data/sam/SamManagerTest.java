package com.mitsubishielectric.ahu.app.dealermode.data.sam;


import com.mitsubishielectric.ahu.lib.dealermodeserviceinterface.DealerModeServiceInterfaceConstants;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.core.classloader.annotations.PrepareForTest;

@RunWith(MockitoJUnitRunner.class)
@PrepareForTest({SamManager.class})
public class SamManagerTest {

    @Mock
    SamManager mSamManager;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @After
    public void tearDown() throws Exception {
        mSamManager = null;
    }


    @Test
    public void registerSamListener() {
        mSamManager.registerSamListener();
    }

    @Test
    public void terminateSamListener() {
        mSamManager.terminateSamListener();
    }

    @Test
    public void getSamStatus() {
        Assert.assertEquals(DealerModeServiceInterfaceConstants.SamStatus.ABSENT, mSamManager.getSamStatus());
    }
}