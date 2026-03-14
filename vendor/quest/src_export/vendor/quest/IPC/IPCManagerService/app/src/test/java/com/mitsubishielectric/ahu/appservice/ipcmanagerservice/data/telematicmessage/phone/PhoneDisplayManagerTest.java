package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.power.IVehiclePwrServiceListener;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IIpcDisplayListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;

/**
 * @brief Junit test class for the PhoneDisplayManager.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({PhoneDisplayManager.class, PhoneMessageRequest.class,
        Parcel.class, VehiclePwrManager.class})
public class PhoneDisplayManagerTest {

    /**
     * Variable to store mock object of IIpcDisplayListener
     */
    @Mock
    private IIpcDisplayListener mListener;

    /**
     * Variable to store mock object of PhoneDisplayManager
     */
    @InjectMocks
    private PhoneDisplayManager mPhoneDisplayManager;

    /**
     * @biref Instance of the Listener list.
     */
    @Mock
    private ArrayList<IIpcDisplayListener> mListenerList;

    /**
     * Variable to store mock object of VehiclePwrManager
     */
    @Mock
    VehiclePwrManager mVehiclePwrManager;

    /**
     * Variable to store mock object of IVehiclePwrServiceListener list
     */
    @Mock
    private ArrayList<IVehiclePwrServiceListener> mVehiclePwrServiceListener;


    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        Field listenerList;
        try {
            listenerList = PhoneDisplayManager.class.getDeclaredField("mListenerList");
            listenerList.setAccessible(true);
            listenerList.set(mPhoneDisplayManager, mListenerList);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test getInstance() method.
     */
    @Test
    public void test_getInstance() throws NoSuchFieldException, IllegalAccessException {
        PowerMockito.suppress(PowerMockito.constructor(VehiclePwrManager.class));
        Field listenerList;
            listenerList = VehiclePwrManager.class.getDeclaredField("mVehiclePwrServiceListener");
            listenerList.setAccessible(true);
            listenerList.set(mVehiclePwrManager, mVehiclePwrServiceListener);
            mVehiclePwrServiceListener = new ArrayList<>();
        PhoneDisplayManager result = PhoneDisplayManager.getInstance();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test subscribeListener() method.
     */
    @Test
    public void test_subscribeListener() {
        mPhoneDisplayManager.subscribeListener(mListener);
    }

    /**
     * @brief Method to test subscribeListener() method for null data.
     */
    @Test
    public void test_subscribeListener_null() {
        mPhoneDisplayManager.subscribeListener(null);
    }

    /**
     * @brief Method to test removeListener() method.
     */
    @Test
    public void test_removeListener() {
        mPhoneDisplayManager.subscribeListener(mListener);
        mPhoneDisplayManager.removeListener(mListener);
    }

    /**
     * @brief Method to test notifyStatus() method.
     */
    @Test(expected = NullPointerException.class)
    public void test_notifyStatus() {
        Field listenerList;
        try {
            listenerList = PhoneDisplayManager.class.getDeclaredField("mListenerList");
            listenerList.setAccessible(true);
            listenerList.set(mPhoneDisplayManager, mListenerList);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        mPhoneDisplayManager.subscribeListener(mListener);
        mPhoneDisplayManager.notifyStatus(0);
    }
}
