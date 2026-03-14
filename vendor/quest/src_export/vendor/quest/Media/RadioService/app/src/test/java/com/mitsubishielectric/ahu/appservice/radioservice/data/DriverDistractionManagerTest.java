/**
 * @file      DriverDistractionManagerTest.java
 * @brief     Test class for Driver Distraction related functionality.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Althaf Ahammed
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkListener;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.verifyNoMoreInteractions;

/**
 * @brief class for testing Driver Distraction related functionality
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ DriverDistractionManager.class,
        DdControlServiceManager.class,
        ExtSrvManager.class,
        ERestrictionState.class,
        LogUtility.class})
@PowerMockListener(AnnotationEnabler.class)
public class DriverDistractionManagerTest {

    /**
     * Instance of DriverDistractionManager
     */
    private DriverDistractionManager mDriverDistractionManager;

    /**
     * Instance of DdControlServiceManager
     */
    DdControlServiceManager mDdControlServiceManager;

    /**
     * Instance of ExtSrvManager
     */
    ExtSrvManager mExtSrvManager;

    @Mock
    ERestrictionState mERestrictionState;

    /**
     * Variable to store LogUtility instance.
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store the object of Runnable.
     */
    @Mock
    private Runnable mCheckDriverDistractionManagerBinderAction;

    /**
     * Variable to store the object of Handler.
     */
    @Mock
    private Handler mHandler;


    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception {
        mLogUtility = mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
        mDriverDistractionManager =  DriverDistractionManager.getInstance();
        Whitebox.setInternalState(mDriverDistractionManager, "mDdControlServiceManager", mDdControlServiceManager);
        Whitebox.setInternalState(mDriverDistractionManager, "mHandler", mock(Handler.class));
        PowerMockito.mockStatic(DdControlServiceManager.class);
        mDdControlServiceManager=PowerMockito.mock(DdControlServiceManager.class);
        PowerMockito.when(DdControlServiceManager.getInstance()).thenReturn(mDdControlServiceManager);
        mExtSrvManager=mock(ExtSrvManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        PowerMockito.mockStatic(ERestrictionState.class);
        mERestrictionState=PowerMockito.mock(ERestrictionState.class);

    }

    /**
     * @brief Method to test getinstance()
     */
    @Test
    public void test_getInstance() {
        assertNotNull(DriverDistractionManager.getInstance());
    }

    /**
     * @brief Method to test registerDdListener()
     * @throws RemoteException : remote exception
     * @throws NoSuchFieldException : private field exception
     */
    @Test
    public void test_registerDdListener() throws Exception {
        mDriverDistractionManager.registerDdListener();
    }


    /**
     * @brief Method to test unRegisterDdListener
     */
    @Test
    public void test_unRegisterDdListener() throws Exception {
        try {
            Field fieldHandler = mDriverDistractionManager.getClass().getDeclaredField("mDdControlServiceManager");
            FieldSetter.setField(mDriverDistractionManager, fieldHandler, mDdControlServiceManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mDriverDistractionManager.unRegisterDdListener();
    }

    /**
     * @brief Method to test OnDiagBandChange null
     */
    @Test
    public void test_unRegisterDdListenerNull() throws Exception {
        try {
            Field fieldHandler = mDriverDistractionManager.getClass().getDeclaredField("mDdControlServiceManager is null");
            FieldSetter.setField(mDriverDistractionManager, fieldHandler, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mDriverDistractionManager.unRegisterDdListener();
    }

    /**
     * @brief Method to test getJudgementState()
     */
    @Test(expected = Exception.class)
    public void test_getJudgementState() throws Exception {
        when(mDdControlServiceManager.getJudgmentState(EJudgmentType.Type1))
                .thenThrow(new Exception());
        assertEquals(ERestrictionState.NOT_RESTRICTED,
                mDriverDistractionManager.getJudgementState(EJudgmentType.Type1));
    }

    /**
     * @brief Method to test init()
     */
    @Test
    public void test_init() throws Exception {
        IBinder iBinder=mock(IBinder.class);
        when(mExtSrvManager
                .getService(Const.DRIVER_DISTRACTION_CONTROL_SERVICE)).thenReturn(iBinder);
        mDriverDistractionManager.init();
    }

    /**
     * @brief Method to test init()
     */
    @Test
    public void test_notinit() throws Exception {
        when(mExtSrvManager
                .getService(Const.DRIVER_DISTRACTION_CONTROL_SERVICE)).thenReturn(null);
        mDriverDistractionManager.init();
    }

    /**
     * @brief Method to test init()
     */
    @Test
    public void test_stop() throws Exception {
        mDriverDistractionManager.stop();
    }

    /**
     * @brief Method to test getJudgementState()
     */
    @Test
    public void test_getJudgementStateif() throws Exception {

        ERestrictionState type = mDriverDistractionManager. getJudgementState(EJudgmentType.Type1);
        assertEquals(type,null);
    }

    /**
     * Method to test test_audioModeManagerBinderAction.
     */
    @Test
    public void test_Action() {
        Whitebox.setInternalState(mDriverDistractionManager, "mHandler",
                (Object) null);
        when(ExtSrvManager.getInstance()).thenReturn(null);
        Runnable runnable
                = Whitebox.getInternalState(mDriverDistractionManager,
                "mCheckDriverDistractionManagerBinderAction");
        runnable.run();
        verifyNoMoreInteractions(mHandler);
    }

    /**
     * Method to test test_AudioModeManagerBinderAction_esmNull.
     */
    @Test
    public void test_CpuComManagerBinderAction_esmNull() {
        Whitebox.setInternalState(mDriverDistractionManager, "mHandler", mHandler);
        Runnable runnable
                = Whitebox.getInternalState(mDriverDistractionManager,
                "mCheckDriverDistractionManagerBinderAction");
        ExtSrvManager extSrvManager = mock(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        IBinder iBinder = mock(IBinder.class);
        when(extSrvManager.getService(Const.DRIVER_DISTRACTION_CONTROL_SERVICE))
                .thenReturn(iBinder);
        runnable.run();

    }



}