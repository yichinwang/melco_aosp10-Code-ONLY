/*
 * @file      EngineeringModeManagerTest.java
 * @brief     SiriusXM testing class file for EngineeringModeManager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Chandrima K P
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.diagnostics;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.Diag;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.util.Timer;

import static org.mockito.Mockito.*;

/**
 * @brief Junit Test class for EngineeringModeManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({EngineeringModeManager.class, LogUtility.class})
public class EngineeringModeManagerTest {

    /**
     * Member variable for keeping the EngineeringModeManager instance
     */
    @Mock
    EngineeringModeManager sEngModeManager;

    /**
     * Member variable for keeping the LogUtility instance
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Member variable for keeping the Diag instance
     */
    @Mock
    Diag mDiag;

    /**
     * Member variable for keeping Timer instance
     */
    @Mock
    Timer mTimer;

    /**
     * Member variable for keeping EngineeringModeManager instance
     */
    @InjectMocks
    EngineeringModeManager engineeringModeManager;

    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(EngineeringModeManager.class);
        when(EngineeringModeManager.getInstance()).thenReturn(sEngModeManager);
    }

    /**
     * @brief Method to test initDiag.
     */
    @Test
    public void test_initDiag() throws Exception {
        engineeringModeManager.initDiag(new Diag(null));
    }

    /**
     * @brief Method to test getInstance.
     */
    @Test
    public void test_getInstance() throws Exception {
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        EngineeringModeManager result = EngineeringModeManager.getInstance();
        Assert.assertEquals(sEngModeManager, result);
    }

    /**
     * @brief Method to test startEngMode.
     */
    @Test
    public void test_startEngMode() throws Exception {
        engineeringModeManager.startEngMode();
    }

    /**
     * @brief Method to test stopEngModeCallBack.
     */
    @Test
    public void test_stopEngModeCallback() throws Exception {
        int result = engineeringModeManager.stopEngModeCallback();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Method to test GetEmmaVersion, when Emmaversion is not null.
     */
    @Test
    public void test_getEmmaVersion_if_case() throws Exception {
        when(mDiag.getEmmaVersion()).thenReturn("getEmmaVersionResponse");
        String result = engineeringModeManager.getEmmaVersion();
        Assert.assertEquals("getEmmaVersionResponse", result);
    }

    /**
     * @brief Method to test GetEmmaVersion, when Emmaversion is null.
     */
    @Test
    public void test_getEmmaVersion_else_case() throws Exception {
        Whitebox.setInternalState(engineeringModeManager,"mDiag", (Object) null);
        engineeringModeManager.getEmmaVersion();
    }

    /**
     * @brief Method to test GetRadioId, when mDiag is not null.
     */
    @Test
    public void test_getRadioId_if_case() throws Exception {
        when(mDiag.getRadioId()).thenReturn("getRadioIdResponse");
        String result = engineeringModeManager.getRadioId();
        Assert.assertEquals("getRadioIdResponse", result);
    }

    /**
     * @brief Method to test GetRadioId, when mDiag is null.
     */
    @Test
    public void test_getRadioId_else_case() throws Exception {
        Whitebox.setInternalState(engineeringModeManager,"mDiag", (Object) null);
        engineeringModeManager.getRadioId();
    }
}

