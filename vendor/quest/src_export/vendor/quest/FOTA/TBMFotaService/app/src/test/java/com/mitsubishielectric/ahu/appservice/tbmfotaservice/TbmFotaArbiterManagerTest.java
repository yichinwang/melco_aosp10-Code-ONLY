package com.mitsubishielectric.ahu.appservice.tbmfotaservice;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ota.arbiter.ArbiterServiceManager;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.IInstallationRequestApprovalListener;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.UPDATE_TYPE;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.arbiter.TbmFotaArbiterManager;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceLogId;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static junit.framework.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * @brief test case for TBMFotaService.class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({TbmFotaArbiterManager.class,IInstallationRequestApprovalListener.class, LogUtility.class, ArbiterServiceManager.class})
@PowerMockIgnore({"java.lang.*", "java.library.*"})
public class TbmFotaArbiterManagerTest {

    /**
     * instance of TbmFotaArbiterManager
     */
    private TbmFotaArbiterManager mTbmFotaArbiterManager;

    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * Variable to store object of LogUtility
     */
    @Mock
    Context context;

    @Mock
    IInstallationRequestApprovalListener iInstallationRequestApprovalListener;

    /**
     * Member variable for keeping the instance of ArbiterServiceManager
     */
    @Mock
    private ArbiterServiceManager mArbiterServiceManager;

    /**
     * @brief Method to be called before a test case
     */
    Field isArbiterServiceBindingSuccessful, installationRequestApprovalListener ;

    private void setPrivateField(String fieldName, Object value) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mTbmFotaArbiterManager.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mTbmFotaArbiterManager, value);
    }

    /*
     * Method for getting inner class object*/
    public Object getInnerClass(String fieldName) throws Exception{
        Field field = mTbmFotaArbiterManager.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(mTbmFotaArbiterManager);
    }
    @Before
    public void setUp() throws NoSuchFieldException, IllegalAccessException {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(IInstallationRequestApprovalListener.class);
        PowerMockito.when(LogUtility.getLogInstance()).thenReturn(mLoggerInstance);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_SRV_FUNCTION_ID))
                .thenReturn(mLoggerInstance);
        PowerMockito.mockStatic(ArbiterServiceManager.class);
        when(ArbiterServiceManager.getInstance(context)).thenReturn(mArbiterServiceManager);
        mTbmFotaArbiterManager = TbmFotaArbiterManager.getInstance(context);
        isArbiterServiceBindingSuccessful = mTbmFotaArbiterManager.getClass().getDeclaredField("mIsArbiterServiceBindingSuccessfull");
        isArbiterServiceBindingSuccessful.setAccessible(true);

/*        installationRequestApprovalListener = mTbmFotaArbiterManager.getClass().getDeclaredField("mIInstallationRequestApprovalListener");
        installationRequestApprovalListener.setAccessible(true);
        installationRequestApprovalListener.set(mTbmFotaArbiterManager,iInstallationRequestApprovalListener);*/
    }


//    @Test
//    public void testOnRequestGranted_stub() throws Exception{
////        Object object = getInnerClass("mIInstallationRequestApprovalListener");
//        Field field = TbmFotaArbiterManager.class.getDeclaredField("mIInstallationRequestApprovalListener");
//        field.setAccessible(true);
//        Object object = field.get(mTbmFotaArbiterManager);
//
//        Method method = object.getClass().getDeclaredMethod("onRequestGranted");
//
//        method.setAccessible(true);
//        method.invoke(object);
//    }
//    @Test
//    public void testOnRequestDenied_stub() throws Exception{

//
//        Field field = TbmFotaArbiterManager.class.getDeclaredField("mIInstallationRequestApprovalListener");
//        field.setAccessible(true);
//        Object object = field.get(mTbmFotaArbiterManager);
////        Object object = getInnerClass("mIInstallationRequestApprovalListener");
//        Method method = object.getClass().getDeclaredMethod("onRequestDenied");
//        method.setAccessible(true);
//        method.invoke(object);
//    }

    /**
     * @brief method to test RequestInstallation
     */
    @Test
    public void testRequestInstallation_ifIfIf() throws Exception {
        isArbiterServiceBindingSuccessful.set(mTbmFotaArbiterManager,true);
        mTbmFotaArbiterManager.requestInstallation();
        mTbmFotaArbiterManager.requestInstallation();
    }

    @Test
    public void testRequestInstallation_exception() throws Exception {
        isArbiterServiceBindingSuccessful.set(mTbmFotaArbiterManager,true);
        ArbiterServiceManager arbiterServiceManager = mock(ArbiterServiceManager.class);
        doThrow(RemoteException.class).when(arbiterServiceManager).installationRequest(any(),any());
        setPrivateField("mArbiterServiceManager",arbiterServiceManager);

        mTbmFotaArbiterManager.requestInstallation();
    }

    @Test
    public void testRequestInstallation_ifIfElse() throws Exception {
        isArbiterServiceBindingSuccessful.set(mTbmFotaArbiterManager,true);
        setPrivateField("mIInstallationRequestApprovalListener", null);

        mTbmFotaArbiterManager.requestInstallation();
    }

    @Test
    public void testRequestInstallation_ifElse() throws Exception {
        setPrivateField("mIInstallationRequestApprovalListener", null);
        setPrivateField("mIsArbiterServiceBindingSuccessfull", false);
        mTbmFotaArbiterManager.requestInstallation();
    }

    @Test
    public void testRequestInstallation_else() throws Exception {
        Field field = mTbmFotaArbiterManager.getClass().getDeclaredField("mArbiterServiceManager");
        field.setAccessible(true);
        field.set(mTbmFotaArbiterManager,null);
        mTbmFotaArbiterManager.requestInstallation();
    }


    /**
     * @brief method to test RequestInstallation
     */
    @Test
    public void testRequestInstallationFinished_ifIf() throws Exception {
        setPrivateField("mArbiterServiceManager", mock(ArbiterServiceManager.class));
        setPrivateField("mIsArbiterServiceBindingSuccessfull", true);

        mTbmFotaArbiterManager.requestInstallationFinished();
    }

    @Test
    public void testRequestInstallationFinished_exception() throws Exception {
        ArbiterServiceManager arbiterServiceManager = mock(ArbiterServiceManager.class);
        doThrow(RemoteException.class).when(arbiterServiceManager).installationFinished(UPDATE_TYPE.OTA_TBM);
        setPrivateField("mArbiterServiceManager", arbiterServiceManager);
        setPrivateField("mIsArbiterServiceBindingSuccessfull", true);

        mTbmFotaArbiterManager.requestInstallationFinished();
    }

    @Test
    public void testRequestInstallationFinished_ifElse() throws Exception {
        setPrivateField("mArbiterServiceManager", mock(ArbiterServiceManager.class));
        setPrivateField("mIsArbiterServiceBindingSuccessfull", false);

        mTbmFotaArbiterManager.requestInstallationFinished();
    }


    @Test
    public void testRequestInstallationFinished_else() throws Exception {
        setPrivateField("mArbiterServiceManager", null);
        mTbmFotaArbiterManager.requestInstallationFinished();
    }

    /**
     * @brief Testcase for GetRequestInstallationStatus
     */
    @Test
    public void testGetRequestInstallationStatus() throws Exception {
        mTbmFotaArbiterManager.getRequestInstallationStatus();
    }

    /**
     * @brief Testcase for GetERequestApproverState
     */
    @Test
    public void testGetERequestApproverState() throws Exception {
        mTbmFotaArbiterManager.getERequestApproverState();
    }

    @Test
    public void testOnServiceConnected_inner() throws Exception{
        Field mArbitaryServiceConnection = mTbmFotaArbiterManager.getClass().getDeclaredField("mArbitaryServiceConnection");
        mArbitaryServiceConnection.setAccessible(true);
        Object obj = mArbitaryServiceConnection.get(mTbmFotaArbiterManager);
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        ComponentName componentName = mock(ComponentName.class);
        IBinder binder = mock(IBinder.class);
        onServiceConnected.setAccessible(true);
        onServiceConnected.invoke(obj,componentName,binder);
    }

    @Test
    public void testOnServiceDisconnected_inner() throws Exception{
        Field mArbitaryServiceConnection = mTbmFotaArbiterManager.getClass().getDeclaredField("mArbitaryServiceConnection");
        mArbitaryServiceConnection.setAccessible(true);
        Object obj = mArbitaryServiceConnection.get(mTbmFotaArbiterManager);
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        ComponentName componentName = mock(ComponentName.class);
        onServiceConnected.setAccessible(true);
        onServiceConnected.invoke(obj,componentName);
    }


}