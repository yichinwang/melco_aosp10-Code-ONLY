/**
 * @file      DdServiceInterfaceTest.java
 * @brief     Test class for DdServiceInterface
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Roney Joseph
 */
package com.mitsubishielectric.ahu.app.fotahmi.domain.model;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;

import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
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
//import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.anyString;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief test class for DdServiceInterface.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class,DdServiceInterface.class,DdControlServiceManager.class, ExtSrvManager.class})
public class DdServiceInterfaceTest {

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of DdServiceEventListener.
     */
    @Mock
    DdServiceEventListener mDdServiceEventListener;

    /**
     * Instance of IDriverDistractionModel.
     */
    @Mock
    IDriverDistractionModel mDriverDistractionModel;

    /**
     * Instance of DdServiceInterface.
     */

    @Mock
    DdServiceInterface ddServiceInterface;


    @Mock
    DdControlServiceManager mDdControlServiceManager;

    /**
     * Instance of Context.
     */
    @Mock
    Context mContext;

    @Mock
    ExtSrvManager mExtSrvManager;

    /**
     * Instance of Ibinder.
     */
    @Mock
    IBinder mbinder;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID))
                .thenReturn(mLogUtility);
        PowerMockito.whenNew(DdServiceEventListener.class).withArguments(anyObject()).thenReturn(mDdServiceEventListener);
        ddServiceInterface=new DdServiceInterface(mDriverDistractionModel);

        ERestrictionState eRestrictionState=ERestrictionState.RESTRICTED;

        PowerMockito.mockStatic(DdControlServiceManager.class);


        when(DdControlServiceManager.getInstance()).thenReturn(mDdControlServiceManager);

        when(mDdControlServiceManager.getJudgmentState(EJudgmentType.Type1)).thenReturn(eRestrictionState);

        PowerMockito.mockStatic(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);


    }
    /**
     * @brief  Test method is used to bind to ExtendedServiceManager.
     */
    @Test
    public void testBindExtendedService() throws Exception {
        ddServiceInterface.setDdControlServiceBinder(mbinder);
    }
    /**
     * @brief  Test method is used to get Vehicle Judgement State.
     */
    @Test
    public void testGetVehicleJudgmentState_if() throws Exception {
        SoftwareUpdateData.setCountryCode(FotaHmiConstants.HONG_KONG_COUNTRY_CODE);
        ERestrictionState result = ddServiceInterface.getVehicleJudgmentState();
        Assert.assertEquals(ERestrictionState.RESTRICTED, result);
    }

/*    @Test
    public void testGetVehicleJudgmentState_else() throws Exception {
        when(mDdControlServiceManager.getJudgmentState(EJudgmentType.Type4)).thenReturn(ERestrictionState.RESTRICTED);
        SoftwareUpdateData.setCountryCode(FotaHmiConstants.DEFAULT_COUNTRY_CODE);
        ERestrictionState result = ddServiceInterface.getVehicleJudgmentState();
        Assert.assertEquals(ERestrictionState.RESTRICTED, result);
    }*/

    @Test
    public void testGetVehicleJudgmentState_catch() throws Exception {
        when(mDdControlServiceManager.getJudgmentState(EJudgmentType.Type4)).thenReturn(ERestrictionState.RESTRICTED);
        SoftwareUpdateData.setCountryCode(FotaHmiConstants.DEFAULT_COUNTRY_CODE);
        ERestrictionState result = ddServiceInterface.getVehicleJudgmentState();
        Assert.assertEquals(ERestrictionState.RESTRICTED, result);
    }



    /**
     * @brief Testcase for test onServiceConnect  method
     */
    @Test
    public void testonServiceConnected() throws Exception {

        Field fieldContext = ddServiceInterface.getClass().getDeclaredField("mLogUtility");
        fieldContext.setAccessible(true);
        fieldContext.set(ddServiceInterface,mLogUtility);
        mDdControlServiceManager.subscribe(EJudgmentType.Type4,
                mDdServiceEventListener);
    }


    @Test
    public void setDdControlServiceBinder_firstIf()throws Exception {
        SoftwareUpdateData.setCountryCode(FotaHmiConstants.HONG_KONG_COUNTRY_CODE);
        IBinder ddControlManager = mock(IBinder.class);
        when(ExtSrvManager.getInstance().getService(Const.DRIVER_DISTRACTION_CONTROL_SERVICE)).thenReturn(ddControlManager);
        ddServiceInterface.setDdControlServiceBinder(mbinder);
    }
    @Test
    public void setDdControlServiceBinder_firstIfIf()throws Exception {
        SoftwareUpdateData.setCountryCode(FotaHmiConstants.DEFAULT_COUNTRY_CODE);
        IBinder ddControlManager = mock(IBinder.class);
        when(ExtSrvManager.getInstance().getService(Const.DRIVER_DISTRACTION_CONTROL_SERVICE)).thenReturn(ddControlManager);
        ddServiceInterface.setDdControlServiceBinder(mbinder);
    }

    @Test
    public void setDdControlServiceBinder_firstElse()throws Exception {
        ddServiceInterface.setDdControlServiceBinder(mbinder);
    }

    @Test
    public void testUnsubscribeListeners() throws Exception{
        ddServiceInterface.unSubscibeListeners();
    }
}
