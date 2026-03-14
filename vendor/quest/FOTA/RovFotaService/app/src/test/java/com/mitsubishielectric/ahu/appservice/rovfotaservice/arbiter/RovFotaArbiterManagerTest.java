package com.mitsubishielectric.ahu.appservice.rovfotaservice.arbiter;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ota.arbiter.ArbiterServiceManager;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.UPDATE_TYPE;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.hmi.RovHmiNotifier;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@RunWith(PowerMockRunner.class)
@PrepareForTest({RovFotaArbiterManager.class, LogUtility.class,})
@PowerMockIgnore({"java.lang.*", "java.library.*"})
public class RovFotaArbiterManagerTest {

    /**
     * instance of RovFotaArbiterManager
     */
    @Mock
    RovFotaArbiterManager mRovFotaArbiterManager;
    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    @Mock
    Context context;

    @Mock
    ArbiterServiceManager mArbiterServiceManager;

    /**
     * @brief Method for getting inner class object
     */
    public Object getInnerClass(String fieldName) throws Exception{
        Field field = RovFotaArbiterManager.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(mRovFotaArbiterManager);
    }

    /**
     * @brief Method for setting private fields
     */
    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mRovFotaArbiterManager.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mRovFotaArbiterManager, value);
    }

    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogInstance()).thenReturn(mLoggerInstance);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_SRV_FUNCTION_ID))
                .thenReturn(mLoggerInstance);
        mRovFotaArbiterManager = RovFotaArbiterManager.getInstance(context);

    }

    /**
     * @brief Method for testing getRequestInstallationStatus()
     */
    @Test
    public void getRequestInstallationStatus() {
        mRovFotaArbiterManager.getRequestInstallationStatus();
    }

    /**
     * @brief Method for testing getERequestApproverState()
     */
    @Test
    public void getERequestApproverState() {
        mRovFotaArbiterManager.getERequestApproverState();
    }


    @Test
    public void testGetInstance(){
    }

    /**
     * @brief Method for testing requestInstallation()
     *  mArbiterServiceManager - not null, mIsArbiterServiceBindingSuccessfull - true
     */
    @Test
    public void testRequestInstallation_ifIf() throws NoSuchFieldException, IllegalAccessException {
        setPrivateField("mArbiterServiceManager", mock(ArbiterServiceManager.class));
        setPrivateField("mIsArbiterServiceBindingSuccessfull",true);
        mRovFotaArbiterManager.requestInstallation();

    }

    @Test
    public void testRequestInstallation_exception() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        ArbiterServiceManager arbiterServiceManager = mock(ArbiterServiceManager.class);
        setPrivateField("mArbiterServiceManager", arbiterServiceManager);
        setPrivateField("mIsArbiterServiceBindingSuccessfull",true);
        doThrow(RemoteException.class).when(arbiterServiceManager).installationRequest(any(),any());

        mRovFotaArbiterManager.requestInstallation();

    }

    /**
     * @brief Method for testing requestInstallation()
     *  mArbiterServiceManager - not null, mIsArbiterServiceBindingSuccessfull - false
     */
    @Test
    public void testRequestInstallation_ifElse() throws Exception {
        setPrivateField("mIsArbiterServiceBindingSuccessfull",false);
        mRovFotaArbiterManager.requestInstallation();
    }

    /**
     * @brief Method for testing requestInstallation()
     *  mArbiterServiceManager - null
     */
    @Test
    public void testRequestInstallation_else() throws Exception {
        setPrivateField("mArbiterServiceManager", null);
        mRovFotaArbiterManager.requestInstallation();
    }

    /**
     * @brief Method for testing requestInstallationFinished()
     *  mArbiterServiceManager - not null, mIsArbiterServiceBindingSuccessfull - true
     */
    @Test
    public void testRequestInstallationFinished_ifIf() throws NoSuchFieldException, IllegalAccessException {
        setPrivateField("mArbiterServiceManager", mock(ArbiterServiceManager.class));
        setPrivateField("mIsArbiterServiceBindingSuccessfull",true);
        mRovFotaArbiterManager.requestInstallationFinished();
    }
    @Test
    public void testRequestInstallationFinished_exception() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        ArbiterServiceManager arbiterServiceManager = mock(ArbiterServiceManager.class);
        setPrivateField("mArbiterServiceManager", arbiterServiceManager);
        setPrivateField("mIsArbiterServiceBindingSuccessfull",true);
        doThrow(RemoteException.class).when(arbiterServiceManager).installationFinished(UPDATE_TYPE.OTA_TBM);
        mRovFotaArbiterManager.requestInstallationFinished();
    }

    /**
     * @brief Method for testing requestInstallationFinished()
     *  mArbiterServiceManager - not null, mIsArbiterServiceBindingSuccessfull - false
     */
    @Test
    public void testRequestInstallationFinished_ifElse() throws Exception {
        setPrivateField("mArbiterServiceManager", mock(ArbiterServiceManager.class));
        setPrivateField("mIsArbiterServiceBindingSuccessfull",false);
        mRovFotaArbiterManager.requestInstallationFinished();
    }

    /**
     * @brief Method for testing requestInstallationFinished()
     *  mArbiterServiceManager - null
     */
    @Test
    public void testRequestInstallationFinished_else() throws Exception {
        setPrivateField("mArbiterServiceManager", null);
        mRovFotaArbiterManager.requestInstallationFinished();
    }

    /**
     * @brief Method for testing onServiceConnected() in mArbitaryServiceConnection
     */
    @Test
    public void testOnServiceConnected_mArbitaryServiceConnection() throws Exception{
        Object object = getInnerClass("mArbitaryServiceConnection");
        Method method = object.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        method.setAccessible(true);
        method.invoke(object,mock(ComponentName.class), mock(IBinder.class));
    }

    /**
     * @brief Method for testing onServiceDisconnected() in mArbitaryServiceConnection
     */
    @Test
    public void testOnServiceDisconnected_mArbitaryServiceConnection() throws Exception{
        Object object = getInnerClass("mArbitaryServiceConnection");
        Method method = object.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        method.setAccessible(true);
        method.invoke(object,mock(ComponentName.class));
    }

    /**
     * @brief Method for testing onRequestGranted() in mIInstallationRequestApprovalListener
     */
    @Test
    public void testOnRequestGranted_mIInstallationRequestApprovalListener() throws Exception{
        Object object = getInnerClass("mIInstallationRequestApprovalListener");
        Method method = object.getClass().getDeclaredMethod("onRequestGranted");
        method.setAccessible(true);
        method.invoke(object);
    }

    /**
     * @brief Method for testing onRequestDenied() in mIInstallationRequestApprovalListener
     */
    @Test
    public void testOnRequestDenied_mIInstallationRequestApprovalListener() throws Exception{
        Object object = getInnerClass("mIInstallationRequestApprovalListener");
        Method method = object.getClass().getDeclaredMethod("onRequestDenied");
        method.setAccessible(true);
        method.invoke(object);
    }
}