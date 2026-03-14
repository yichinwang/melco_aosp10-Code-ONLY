/**
 * @file        DiagInterfaceTest.java
 * @brief       This file contains the Junit test cases for DiagInterface class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy S Surendran
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.settings.CameraSettingsManager;
import com.mitsubishielectric.ahu.normalrvc.IDiag;
import com.mitsubishielectric.ahu.normalrvc.INormalRVCService;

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

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.when;

/**
 * @brief Class contains the JUnit test cases for DiagInterface class.
 * All the test cases for methods in the DiagInterface is included in this class.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest= Config.NONE)
public class DiagInterfaceTest {

    /**
     * Member variable to store DiagInterface object.
     */
    @InjectMocks
    DiagInterface mDiagInterface;
    /**
     * Member variable to store IDiag object.
     */
    @Mock
    IDiag mIDiag;
    /**
     * Member variable to store INormalRVCService object.
     */
    @Mock
    INormalRVCService mNormalRVCService;
    /**
     * Member variable to store NormalRvcAppServiceManager object.
     */
    @Mock
    private NormalRvcAppServiceManager mNormalRvcAppServiceManager;
    /**
     * Member variable to store CameraSettingsManager object.
     */
    private CameraSettingsManager mCameraSettingsManager;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mCameraSettingsManager = new CameraSettingsManager();
        mDiagInterface = new DiagInterface();
    }

    /**
     * @brief  Method to test sendDiagCommand method.
     */
    @Test
    public void testSendDiagCommand() {
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mock(INormalRVCService.class));
        mDiagInterface.sendDiagCommand(new byte[]{(byte) 0});
    }

    /**
     * @brief  Method to test sendDiagCommand method when remote exception is thrown.
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void testSendDiagCommand_remoteexception() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        when(mNormalRVCService.getDiagnostic()).thenReturn(mIDiag);
        doThrow(RemoteException.class).when(mIDiag).sendDiagCommand(new byte[]{(byte) 0});
        mDiagInterface.sendDiagCommand(new byte[]{(byte) 0});
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mCameraSettingsManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }
}