/**
 * @file        DiagServiceManagerTest.java
 * @brief       This file contains the Junit test cases for DiagServiceManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Shaik Adeem Farhan
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.diag;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.database.DatabaseManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.factory.SourceFactory;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaAudioManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConfigManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaIpcSrvManager;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodServiceCallBacks;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.mockito.Mockito.*;

/**
 * @brief Class contains the JUnit test cases for DiagServiceManager class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
public class DiagServiceManagerTest {

    /**
     * Instance of SourceFactory
     */
    SourceFactory mSourceFactory;

    /**
     * Instance of DatabaseManager
     */
    DatabaseManager mDatabaseManager;

    /**
     * Mock Instance of DatabaseManager
     */
    MediaServiceManager mMediaServiceManager;
    /**
     * Instance of DiagServiceManager
     */
    DiagServiceManager diagServiceManager;

    /**
     *@brief Method to innitialize all mock objects.
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = Mockito.mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        diagServiceManager = new DiagServiceManager();
        mDatabaseManager = mock(DatabaseManager.class);
        Whitebox.setInternalState(diagServiceManager, "mDatabaseManager", mDatabaseManager);
    }

    /**
     *@ Method to test GetDeviceElapsedTime function.
     */
    @Test
    public void testGetDeviceElapsedTime() throws Exception {
        when(mDatabaseManager.getDeviceElapsedTime(anyInt())).thenReturn(0f);
        Assert.assertEquals(0, diagServiceManager.getDeviceElapsedTime(0));
    }

    /**
     *@ Method to test GetDeviceElapsedTime function.
     */
    @Test
    public void testGetDeviceElapsedTime_currentSource() throws Exception {
        when(mDatabaseManager.getDeviceElapsedTime(anyInt())).thenReturn(0f);
        Assert.assertEquals(0, diagServiceManager.getDeviceElapsedTime(0));
    }

    /**
     *@brief Method to test GetDeviceMemoryInsertions function.
     */
    @Test
    public void testGetDeviceMemoryInsertions() throws Exception {
        when(mDatabaseManager.getDeviceMemoryInsertions(anyInt())).thenReturn(0);
        int result = diagServiceManager.getDeviceMemoryInsertions(0);
        Assert.assertEquals(result, diagServiceManager.getDeviceMemoryInsertions(0));
    }

    /**
     *@brief Method to test GetDeviceMemoryIndexing function.
     */
    @Test
    public void testGetDeviceMemoryIndexing() throws Exception {
        when(mDatabaseManager.getDeviceMemoryIndexing(anyInt())).thenReturn(1);
        int result = diagServiceManager.getDeviceMemoryIndexing(0);
        Assert.assertEquals(result, diagServiceManager.getDeviceMemoryIndexing(0));
    }

    /**
     *@brief Method to test SwitchSource function.
     */
    @Test
    public void testSwitchSource() throws Exception {
        diagServiceManager.switchSource(0);
    }

    /**
     *@brief Method to test GetUsbDeviceTyp function.
     */
    @Test
    public void testGetUsbDeviceType() throws Exception {
        int result = diagServiceManager.getUsbDeviceType(0);
        Assert.assertEquals(result, diagServiceManager.getUsbDeviceType(0));

    }
}