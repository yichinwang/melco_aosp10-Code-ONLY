package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.sam;

import android.content.Context;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Class contains the JUnit test cases for SamManager class.
 * All the test cases for methods in the SamManager is included in this class.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({SamManager.class})
public class SamManagerTest {

    /**
     * Variable to store mocked object of SamManager.
     */

    @InjectMocks
    SamManager sSamManager;

    /**
     * Variable to store mocked object of Context.
     */
    @Mock
    private Context mContext;

    @Mock
    LogUtility mLoggerInstance;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID)).thenAnswer((Answer<LogUtility>) invocation -> mLoggerInstance);
     //   sSamManager = SamManager.getInstance();
    }

    /**
     * Method to test getInstance.
     */
    @Test
    public void testGetInstance() throws RuntimeException {
        Object result = sSamManager.getInstance();
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the terminateSamListener.
     */
    @Test
    public void testTerminateSamListener() {
        sSamManager.terminateSamListener();
    }

    /**
     * Method to test the getSamStatus.
     */
    @Test
    public void testgetSamStatus() {
        int value = sSamManager.getSamStatus();
        Assert.assertEquals(0, value);
    }

}

