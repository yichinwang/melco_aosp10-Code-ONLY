/**
 * @file       NormalRvcServiceManagerTest.java
 * @brief      This file contains the Junit test cases for NormalRvcServiceManager class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.normalrvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.content.Context;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.SystemSettingManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ICameraSettingsAidl;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.NormalRvcServiceInterface;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;

/**
 * @brief  This file contains the Junit test cases for NormalRvcServiceManager class.
 */

@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*","org.robolectric.*","android.*"})
public class NormalRvcServiceManagerTest {

    @Rule
    public PowerMockRule powerMockRule=new PowerMockRule();
    /**
     * Variable to store mocked object of NormalRvcServiceInterface.
     */
    @Mock
    NormalRvcServiceInterface mNormalRvcServiceInterface;

    /**
     * Variable to store mocked object of NormalRvcServiceManager.
     */
    @InjectMocks
    NormalRvcServiceManager normalRvcServiceManager;

    /**
     * Variable to store mocked object of ICameraSettingsAidl.
     */
    @Mock
    ICameraSettingsAidl mIcameraSettingAidl;

    @Mock
    LogUtility mLogUtility;

    @Mock
    private Util mUtil = new Util();

    /**
     * Variable to store mocked object of Context.
     */
    @Mock
    Context mcontext;

    private void setPrivateField(String fieldName,Object value) throws Exception{
        Field privateField = normalRvcServiceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(normalRvcServiceManager, value);
    }
    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        normalRvcServiceManager = NormalRvcServiceManager.getInstance();

        setPrivateField("mNormalRvcServiceInterface",mNormalRvcServiceInterface);
    }

    /**
     * Method to test getInstance.
     */
    @Test
    public void testGetInstance()  {
        normalRvcServiceManager = NormalRvcServiceManager.getInstance();
    }

    /**
     * Method to test Camera Status of PARK_VIEW_CAMERA_DELAY.
     */
    @Test
    public void testSetCameraStatus() {
        when(mNormalRvcServiceInterface.getSettingsInterface()).thenReturn(mIcameraSettingAidl);
        int[] kinds = new int[]{
                VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_DELAY,
                VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES,
                VsmServiceInterfaceConstants.Kind.PARK_VIEW_BACKUP_CAMERA_STATIC_GUIDELINES,
                VsmServiceInterfaceConstants.Kind.PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES,
                VsmServiceInterfaceConstants.Kind.CAMERA_CHMSL_DYNAMIC_CENTERLINE,
                VsmServiceInterfaceConstants.Kind.CAMERA_CHMSL_GUIDEANCELINE,
                VsmServiceInterfaceConstants.Kind.SVC_DELAY,
                VsmServiceInterfaceConstants.Kind.SVC_GUIDELINES,
                VsmServiceInterfaceConstants.Kind.FORWARD_CAMERA_GUIDELINES,
                VsmServiceInterfaceConstants.Kind.VIRTUAL_WALL,
                VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_REAR_DOOR,
        };

        for (int i : kinds) {
            normalRvcServiceManager.setCameraStatus(i, 0);
          //  normalRvcServiceManager.getCameraStatus(i);
        }
    }

    /**
     * Method to test GetCameraStatus.
     */
    @Test
    public void testGetCameraStatus() {
        when(mNormalRvcServiceInterface.getSettingsInterface()).thenReturn(mIcameraSettingAidl);
        int[] kinds = new int[]{
                VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_DELAY,
                VsmServiceInterfaceConstants.Kind.BACKUP_CAMERA_DELAY,
                VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES,
                VsmServiceInterfaceConstants.Kind.CAMERA_DYNAMIC_GRID,
                VsmServiceInterfaceConstants.Kind.PARK_VIEW_BACKUP_CAMERA_STATIC_GUIDELINES,
                VsmServiceInterfaceConstants.Kind.PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES,
                VsmServiceInterfaceConstants.Kind.CAMERA_CHMSL_DYNAMIC_CENTERLINE,
                VsmServiceInterfaceConstants.Kind.CAMERA_CHMSL_GUIDEANCELINE,
                VsmServiceInterfaceConstants.Kind.SVC_DELAY,
                VsmServiceInterfaceConstants.Kind.SVC_GUIDELINES,
                VsmServiceInterfaceConstants.Kind.FORWARD_CAMERA_GUIDELINES,
                VsmServiceInterfaceConstants.Kind.VIRTUAL_WALL,
                VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_REAR_DOOR,
        };

        for (int i : kinds) {
              normalRvcServiceManager.getCameraStatus(i);
        }
    }

    /**
     * Method to test Bind the service.
     */
    @Test
    public void testBindNormalRvcService() {
        normalRvcServiceManager.bindNormalRvcService(mcontext);
    }

    /**
     * Method to test when service is Connected Successfully.
     */
    @Test
    public void testOnServiceConnected()  {
        normalRvcServiceManager.onServiceConnected(null, null);
    }

    /**
     * Method to test when service is disconnected .
     */
    @Test
    public void testOnServiceDisconnected()  {
        normalRvcServiceManager.onServiceDisconnected(null);
    }




    /**
     * Method to test notifyDelayStatus_false.
     */
    @Test
    public void testNotifyDelayStatus() throws RemoteException  {
        normalRvcServiceManager.notifyDelayStatus(false);
    }

    /**
     * Method to test notifyGuidelineStatus_false.
     */
    @Test
    public void testNotifyGuidelineStatus() throws  RemoteException{
        normalRvcServiceManager.notifyGuidelineStatus(true);
    }

    /**
     * Method to test notifyGuidelineStatus_false.
     */
    @Test
    public void testNotifyGuidelineStatus_second() throws  RemoteException{
        when(!(mUtil.isPNetArchitecture())).thenReturn(true);
        normalRvcServiceManager.notifyGuidelineStatus(false);
    }

    /**
     * Method to test notifySwingDoorStatus_false.
     */
    @Test
    public void testNotifySwingDoorStatus() throws RemoteException  {
        normalRvcServiceManager.notifySwingDoorStatus(false);
    }



@Test
    public void testnotifyFfcGuidelineStatus(){
        int a[] ={1,2,3};
        normalRvcServiceManager.setTrailerSettings(a);
}

    @Test
    public void testgetTrailerSvcSettingsProgramStatus(){
        normalRvcServiceManager.getTrailerSvcSettingsProgramStatus();
    }

    @Test
    public void testgetTrailerSvcConnectionStatus(){
        normalRvcServiceManager.getTrailerSvcConnectionStatus();
    }

    @Test
    public void testgetTrailerSettingsValue(){
        normalRvcServiceManager.getTrailerSettingsValue(1);
    }

    @Test
    public void testSetGetConnectionStatus(){
        normalRvcServiceManager.setConnectionStatus(true);
        boolean result = normalRvcServiceManager.getConnectionStatus();
        Assert.assertEquals(result,true);
    }
}

