/**
 * @file        EmCameraConfigInterfaceTest.java
 * @brief       This file contains the Junit test cases for EmCameraConfigInterface class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy S Surendran
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs.engineeringmode;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.engineeringmode.EngineeringModeManager;
import com.mitsubishielectric.ahu.normalrvc.IEMCameraConfig;
import com.mitsubishielectric.ahu.normalrvc.IEMCameraConfigList;
import com.mitsubishielectric.ahu.normalrvc.IEngineeringMode;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

import static com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager.getNormalRvcAppServiceManager;
import static org.mockito.Mockito.*;

/**
 * @brief Class contains the JUnit test cases for EmCameraConfigInterface class.
 * All the test cases for methods in the EmCameraConfigInterface is included in this class.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest= Config.NONE)
public class EngineeringModeInterfaceTest {

    /**
     * variable to store object of IEngineeringMode.
     */
    @Mock
    IEngineeringMode mEngineeringMode;
    /**
     * variable to store object of EngineeringModeInterface.
     */
    @InjectMocks
    EngineeringModeInterface mEngineeringModeInterface;
    /**
     * Member variable to store IEMCameraConfigList object.
     */
    @Mock
    IEMCameraConfigList mCameraConfigList;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief  Method to test exportConfig method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testExportConfig() throws Exception {
        setReflectPrivateField("mEngineeringMode").set(mEngineeringModeInterface, mEngineeringMode);
        mEngineeringModeInterface.exportConfig();
        verify(mEngineeringMode, atLeast(1)).exportConfig();
    }

    /**
     * @brief  Method to test endConfig method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testEndConfig() throws Exception {
        setReflectPrivateField("mEngineeringMode").set(mEngineeringModeInterface, mEngineeringMode);
        mEngineeringModeInterface.endConfig(false);
        verify(mEngineeringMode, atLeast(1)).endConfig(false);
    }

    /**
     * @brief  Method to test getCameraConfigList method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test(expected = NullPointerException.class)
    public void testGetCameraConfigList() throws Exception {
        IEMCameraConfigList iemCameraConfigList = mock(IEMCameraConfigList.class);
        NormalRvcAppServiceManager normalRvcAppServiceManager = getNormalRvcAppServiceManager();
        EngineeringModeManager engineeringModeManager = normalRvcAppServiceManager.getEngineeringModeManager();
        normalRvcAppServiceManager = Mockito.mock(NormalRvcAppServiceManager.class);
        //when(normalRvcAppServiceManager.getNormalRvcAppServiceManager()).thenReturn(normalRvcAppServiceManager);
        engineeringModeManager = Mockito.mock(EngineeringModeManager.class);
        when(normalRvcAppServiceManager.getEngineeringModeManager()).thenReturn(engineeringModeManager);
        when(engineeringModeManager.getEngineeringMode()).thenReturn(mEngineeringMode);
        when(mEngineeringMode.getCameraConfigList(true)).thenReturn(iemCameraConfigList);
        mEngineeringModeInterface.getCameraConfigList(true);
        verify(mEngineeringModeInterface, times(1)).getCameraConfigList(true);
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mEngineeringModeInterface.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }
}