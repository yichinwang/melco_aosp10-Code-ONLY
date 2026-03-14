/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement;


import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({RequestObject.class})
public class RequestObjectTest {

    @Mock
    private RequestObject mRequestObject = null;

    @Before
    public void init() {
        mRequestObject = new RequestObject(
                TestConstants.STANDARD_SEQUENCE_NUMBER_1,
                AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION, "test");
    }

    @Test
    public void MRL_2508_UT_002_test_isStopOrPause() {
        Whitebox.setInternalState(mRequestObject, TestConstants.CURRENT_STATUS,
                AudioModeManager.ACTION_STOP);
        boolean result = mRequestObject.isStopOrPause();
        assertEquals(true, result);
        Whitebox.setInternalState(mRequestObject, TestConstants.CURRENT_STATUS,
                AudioModeManager.ACTION_PAUSE);
        result = mRequestObject.isStopOrPause();
        assertEquals(true, result);
        Whitebox.setInternalState(mRequestObject, TestConstants.CURRENT_STATUS,
                AudioModeManager.ACTION_START);
        result = mRequestObject.isStopOrPause();
        assertEquals(false, result);
    }

    @Test
    public void MRL_2508_UT_003_test_isStartOrResume() {
        Whitebox.setInternalState(mRequestObject, TestConstants.CURRENT_STATUS,
                AudioModeManager.ACTION_START);
        boolean result = mRequestObject.isStartOrResume();
        assertEquals(true, result);
        Whitebox.setInternalState(mRequestObject, TestConstants.CURRENT_STATUS,
                AudioModeManager.ACTION_RESUME);
        result = mRequestObject.isStartOrResume();
        assertEquals(true, result);
        Whitebox.setInternalState(mRequestObject, TestConstants.CURRENT_STATUS,
                AudioModeManager.ACTION_STOP);
        result = mRequestObject.isStartOrResume();
        assertEquals(false, result);
    }
}
