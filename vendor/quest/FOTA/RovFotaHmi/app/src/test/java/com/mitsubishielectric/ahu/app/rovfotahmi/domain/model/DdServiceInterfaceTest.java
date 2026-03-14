/**
 * @file      DdServiceInterfaceTest.java
 * @brief     Test class for DdServiceInterface
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Roney Joseph
 */
package com.mitsubishielectric.ahu.app.rovfotahmi.domain.model;

import android.content.ComponentName;
import android.content.Context;
import android.os.Binder;
import android.os.IBinder;
import android.os.RemoteException;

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
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.exceptions.base.MockitoException;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.spy;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief test class for DdServiceInterface.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({DdServiceInterface.class,DdControlServiceManager.class, ExtSrvManager.class, LogUtility.class})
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

    ERestrictionState eRestrictionState;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID)).thenReturn(mLogUtility);
        PowerMockito.whenNew(DdServiceEventListener.class).withArguments(anyObject()).thenReturn(mDdServiceEventListener);
        ddServiceInterface=new DdServiceInterface(mDriverDistractionModel);
        eRestrictionState=ERestrictionState.RESTRICTED;
        PowerMockito.mockStatic(DdControlServiceManager.class);
        when(DdControlServiceManager.getInstance()).thenReturn(mDdControlServiceManager);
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
    public void testGetVehicleJudgmentState() throws Exception {
        Mockito.when(ddServiceInterface.getVehicleJudgmentState()).thenThrow(RemoteException.class);
        when(mDdControlServiceManager.getJudgmentState(EJudgmentType.Type7)).thenReturn(eRestrictionState);
        ERestrictionState result = ddServiceInterface.getVehicleJudgmentState();
        Assert.assertEquals(ERestrictionState.NOT_RESTRICTED, result);
    }

    @Test
    public void setDdControlServiceBinder()throws Exception {
        when(ExtSrvManager.getInstance().getService(Const.DRIVER_DISTRACTION_CONTROL_SERVICE)).thenReturn(mock(IBinder.class));
        Field fieldContext = ddServiceInterface.getClass().getDeclaredField("mLogUtility");
        fieldContext.setAccessible(true);
        fieldContext.set(ddServiceInterface,mLogUtility);
        mDdControlServiceManager.subscribe(EJudgmentType.Type4,
                mDdServiceEventListener);
        ddServiceInterface.setDdControlServiceBinder(mock(IBinder.class));
    }

    @Test
    public void unSubscibeListeners() throws Exception{
        ddServiceInterface.unSubscibeListeners();
    }
}
