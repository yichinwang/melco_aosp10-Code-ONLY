package com.mitsubishielectric.ahu.app.fotahmi.domain.model.ism;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
public class IsmManagerTest {

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    @Mock
    IsmManager ismManager;



    /*
     * Method for getting inner class object*/
    public Object getInnerClass(String fieldName) throws Exception{
        Field field = ismManager.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(ismManager);
    }

    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = ismManager.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(ismManager, value);
    }

    @Before
    public void setup() throws Exception{
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID))
                .thenReturn(mLogUtility);
        ismManager = IsmManager.getInstance();

    }

    @Test
    public void testOnConnected_mIsmConnection() throws Exception{
        Object object = getInnerClass("mIsmConnection");
        Method method = object.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        method.setAccessible(true);
        method.invoke(object,mock(ComponentName.class), mock(IBinder.class));
    }

    @Test
    public void testOnDisconnected_mIsmConnection() throws Exception{
        Object object = getInnerClass("mIsmConnection");
        Method method = object.getClass().getDeclaredMethod("onServiceDisconnected",ComponentName.class);
        method.setAccessible(true);
        method.invoke(object, mock(ComponentName.class));
    }

    @Test
    public void testOnSystemStateChanged_mISystemStateListener() throws Exception{
        Object object = getInnerClass("mISystemStateListener");
        Method method = object.getClass().getDeclaredMethod("onSystemStateChange", ESystemState.class);
        method.setAccessible(true);
        method.invoke(object,ESystemState.UNKNOWN);
    }

    @Test
    public void testBindService() throws Exception{
        ismManager.bindService(mock(Context.class));
    }

    @Test
    public void testStartSubscribingToIsmSystemState_if() throws Exception{
        Field ismServiceIsConnected = IsmManager.class.getDeclaredField("mIsmServiceIsConnected");
        ismServiceIsConnected.setAccessible(true);
        ismServiceIsConnected.set(ismManager,true);
        ismManager.startSubscribingToIsmSystemState();
    }

    @Test
    public void testStartSubscribingToIsmSystemState_else() throws Exception{

        setPrivateField("mContext", mock(Context.class));
        Field ismServiceIsConnected = IsmManager.class.getDeclaredField("mIsmServiceIsConnected");
        ismServiceIsConnected.setAccessible(true);
        ismServiceIsConnected.set(ismManager,false);
        ismManager.startSubscribingToIsmSystemState();
    }

    @Test
    public void testGetSystemState() throws Exception{
        ismManager.getSystemState();
    }

    @Test
    public void testRun_SubscriptionRetryThread() throws Exception{

    }




}
