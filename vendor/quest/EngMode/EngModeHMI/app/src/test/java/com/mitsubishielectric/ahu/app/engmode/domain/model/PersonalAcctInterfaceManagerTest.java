package com.mitsubishielectric.ahu.app.engmode.domain.model;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountEnggModeInterface;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountEnggModeListener;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountServiceCallback;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountServiceInterface;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;

@RunWith(RobolectricTestRunner.class)
public class PersonalAcctInterfaceManagerTest {

    /**
     * variable to store object of PersonalAcctInterfaceManager
     */
    @InjectMocks
    PersonalAcctInterfaceManager mPersonalAcctInterfaceManager;

    /**
     * variable to store instatnce of PersonalAcctInterfaceManager
     */
    @Mock
    PersonalAcctInterfaceManager sInstance;

    /**
     * Instance of mIPersonalAccountEnggModeInterface.
     */
    @Mock
    IPersonalAccountEnggModeInterface mIPersonalAccountEnggModeInterface;

    /**
     * Instance of mIPersonalAccountEnggModeCallback.
     */
    @Mock
    IPersonalAccountServiceCallback mIPersonalAccountEnggModeCallback;

    /**
     * Instance of mPersonalAccountServiceInterface.
     */
    @Mock
    IPersonalAccountServiceInterface mPersonalAccountServiceInterface;

    /**
     * Instance of mIPersonalAccountEnggModeListener.
     */
    @Mock
    IPersonalAccountEnggModeListener mIPersonalAccountEnggModeListener;

    /**
     * variable to store mock object of Context
     */
    @Mock
    Context mContext;

    /**
     * Instance of mIPersonalAccountEnggModeListener.
     */
    Object mIPersonalAccountEnggModeListenerObject;

    /**
     * Instance of ComponentName.
     */
    @Mock
    private ComponentName mComponentName;

    /**
     * Instance of IBinder.
     */
    @Mock
    private IBinder iBinder;

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        mPersonalAcctInterfaceManager = PersonalAcctInterfaceManager.getInstance();
        mIPersonalAccountEnggModeListenerObject = setField("mIPersonalAccountEnggModeListener");
    }

    /**
     * @brief Test case to check setField
     */
    private Object setField(String fieldName) throws Exception {
        Field privateField = mPersonalAcctInterfaceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        return privateField.get(mPersonalAcctInterfaceManager);
    }

    /**
     * @brief Test case to check getInstance method
     */
    @Test
    public void test_getInstance() {
        Assert.assertNotNull(mPersonalAcctInterfaceManager.getInstance());
    }

    /**
     * @brief Test case to check bindeService method
     */

    @Test
    public void test_bindService_else() throws Exception {
        mPersonalAcctInterfaceManager.bindService(mContext);
    }

    /**
     * @brief Test case to check restoreUserAccountData method
     */
    @Test
    public void test_restoreUserAccountData() throws RemoteException {
        when(mIPersonalAccountEnggModeInterface.restoreAccountDataFromEngineeringMode(anyString())).thenReturn("abc");
        mPersonalAcctInterfaceManager.restoreUserAccountData("data");

    }

    /**
     * @brief Test case to check restoreUserAccountData method
     */
    @Test
    public void test_restoreUserAccountData_catch() throws Exception {
        mPersonalAcctInterfaceManager.restoreUserAccountData("null");
        Field privateF = mPersonalAcctInterfaceManager.getClass().getDeclaredField("mIPersonalAccountEnggModeInterface");
        privateF.setAccessible(true);
        privateF.set(mPersonalAcctInterfaceManager,mIPersonalAccountEnggModeInterface);
        mPersonalAcctInterfaceManager.restoreUserAccountData("null");
        doThrow(RemoteException.class).when(mIPersonalAccountEnggModeInterface).restoreAccountDataFromEngineeringMode("null");
        mPersonalAcctInterfaceManager.restoreUserAccountData("null");
    }

    /**
     * @brief Test case to check restoreUserSettingsData method
     */
    @Test
    public void test_restoreUserSettingsData() throws RemoteException {
        when(mIPersonalAccountEnggModeInterface.restoreSettingsDataFromEngineeringMode(anyString())).thenReturn("null");
        mPersonalAcctInterfaceManager.restoreUserSettingsData("data");
    }

    /**
     * @brief Test case to check restoreUserSettingsData method
     */
    @Test
    public void test_restoreUserSettingsData_else() throws Exception {
        mPersonalAcctInterfaceManager.restoreUserSettingsData("null");
        Field privateF = mPersonalAcctInterfaceManager.getClass().getDeclaredField("mIPersonalAccountEnggModeInterface");
        privateF.setAccessible(true);
        privateF.set(mPersonalAcctInterfaceManager,null);
        when(mIPersonalAccountEnggModeInterface.restoreSettingsDataFromEngineeringMode(anyString())).thenReturn(null);
        mPersonalAcctInterfaceManager.restoreUserSettingsData("data");
    }

    /**
     * @brief Test case to check restoreUserSettingsData method
     */
    @Test
    public void test_restoreUserSettingsData_catch() throws Exception {
        mPersonalAcctInterfaceManager.restoreUserSettingsData("null");
        Field privateF = mPersonalAcctInterfaceManager.getClass().getDeclaredField("mIPersonalAccountEnggModeInterface");
        privateF.setAccessible(true);
        privateF.set(mPersonalAcctInterfaceManager,mIPersonalAccountEnggModeInterface);
        mPersonalAcctInterfaceManager.restoreUserSettingsData("null");
        doThrow(RemoteException.class).when(mIPersonalAccountEnggModeInterface).restoreSettingsDataFromEngineeringMode("null");
        mPersonalAcctInterfaceManager.restoreUserSettingsData("null");

    }

    /**
     * @brief Test case to check getPersonalAccountData method
     */
    @Test
    public void test_getPersonalAccountData() throws RemoteException {
        try {
            Field mPersonalAccount = mPersonalAcctInterfaceManager.getClass()
                    .getDeclaredField("mPersonalAccount");
            mPersonalAccount.setAccessible(true);
            mPersonalAccount.set(mPersonalAcctInterfaceManager, "abc");
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        String result = mPersonalAcctInterfaceManager.getPersonalAccountData();
        Assert.assertEquals("abc", result);

    }

    /**
     * @brief Test case to check getPersonalSettingsData method
     */
    @Test
    public void test_getPersonalSettingsData() throws RemoteException {
        try {
            Field mSettingsData = mPersonalAcctInterfaceManager.getClass()
                    .getDeclaredField("mSettingsData");
            mSettingsData.setAccessible(true);
            mSettingsData.set(mPersonalAcctInterfaceManager, "abc");
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        String result = mPersonalAcctInterfaceManager.getPersonalSettingsData();
        Assert.assertEquals("abc", result);
    }

    /**
     * @brief Test case to check unbindService method
     */
    @Test
    public void test_unbindService() throws ClassNotFoundException {
        PersonalAcctInterfaceManager personalAcctInterfaceManager = new PersonalAcctInterfaceManager();
        personalAcctInterfaceManager.getClass().getDeclaredClasses();
        Context context = Mockito.spy(Context.class);
        mPersonalAcctInterfaceManager.unbindService(context);
    }

    /**
     * @brief Test case to check unbindService method
     */
    @Test
    public void test_unbindService_catch() throws Exception {
        Context context = Mockito.spy(Context.class);
        Whitebox.setInternalState(mPersonalAcctInterfaceManager,"mIPersonalAccountEnggModeCallback",mIPersonalAccountEnggModeCallback);
        doThrow(RemoteException.class).when(mIPersonalAccountEnggModeCallback).unregisterEngineeringModeCallBack
                (any(IPersonalAccountEnggModeListener.class));
        mPersonalAcctInterfaceManager.unbindService(context);
    }

    /**
     * @brief Test case to check exportAccountDataToEngineeringMode method
     */
    @Test
    public void test_exportAccountDataToEngineeringMode() throws Exception {
        Whitebox.invokeMethod(mIPersonalAccountEnggModeListenerObject, "exportAccountDataToEngineeringMode","null");
    }

    /**
     * @brief Test case to check exportAccountDataToEngineeringMode method
     */
    @Test
    public void test_exportAccountDataToEngineeringMode_else() throws Exception {
        Whitebox.invokeMethod(mIPersonalAccountEnggModeListenerObject, "exportAccountDataToEngineeringMode","");
    }

    /**
     * @brief Test case to check exportSettingsDataToEngineeringMode method
     */
    @Test
    public void test_exportSettingsDataToEngineeringMode() throws Exception {
        Whitebox.invokeMethod(mIPersonalAccountEnggModeListenerObject, "exportSettingsDataToEngineeringMode","null");
    }

    /**
     * @brief Test case to check exportSettingsDataToEngineeringMode method
     */
    @Test
    public void test_exportSettingsDataToEngineeringMode_else() throws Exception {
        Whitebox.invokeMethod(mIPersonalAccountEnggModeListenerObject, "exportSettingsDataToEngineeringMode","");
    }

    /**
     * @brief Test case to check updateData method
     */
    @Test
    public void test_updateData() throws Exception {
        Whitebox.invokeMethod(mIPersonalAccountEnggModeListenerObject, "updateData",1,"null");
    }

    /**
     * @brief Test case to check onServiceConnected method
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        Object save = createInnerClass("PersonalAccountServiceConnection");
        Whitebox.invokeMethod(save,"onServiceConnected",mComponentName,iBinder);
    }

    /**
     * @brief Test case to createInnerClass
     */
    private Object createInnerClass(String innerClassName) throws ClassNotFoundException, NoSuchMethodException, InvocationTargetException,
            IllegalAccessException, InstantiationException {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.app.engmode.domain.model"
                + ".PersonalAcctInterfaceManager$" + innerClassName);
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PersonalAcctInterfaceManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mPersonalAcctInterfaceManager);
    }

    /**
     * @brief Test case to check onServiceDisconnected method
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {
        Object save = createInnerClass("PersonalAccountServiceConnection");
        Whitebox.invokeMethod(save,"onServiceDisconnected",mComponentName);
    }

}