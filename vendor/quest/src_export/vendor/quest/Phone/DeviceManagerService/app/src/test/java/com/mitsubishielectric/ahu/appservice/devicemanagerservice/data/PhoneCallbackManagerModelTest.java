package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief This class is for JUNIT testcases of PhoneCallbackManagerModel
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(ICallStatusObserver.class)
public class PhoneCallbackManagerModelTest {

    /**
     * PhoneCallbackManagerModel instance
     */
    @InjectMocks
    private static PhoneCallbackManagerModel sInstance;

    /**
     *ICallStatusObserver instance
     */
    @Mock
    ICallStatusObserver iCallStatusObserver;

    CopyOnWriteArrayList<ICallStatusObserver> mCallStatusObserver;


    @Before
    public void setup() throws IllegalAccessException, NoSuchFieldException {
        MockitoAnnotations.initMocks(this);
        mock(LogUtility.class);
        suppress(constructor(PhoneCallbackManagerModel.class));
        sInstance = Mockito.mock(PhoneCallbackManagerModel.class);
        sInstance = sInstance.getInstance();

        mCallStatusObserver = new CopyOnWriteArrayList<>();;
        Field field = sInstance.getClass().getDeclaredField("mCallStatusObserver");
        field.setAccessible(true);
        field.set(sInstance, mCallStatusObserver);
        mCallStatusObserver.add(mock(ICallStatusObserver.class));
    }

    /**
     * @brief Test case for notifyStatus
     */
    @Test
    public void test_notifyStatus() {
        List<CallData> callDataList = new ArrayList<>();
        CallData mCallData1 = Mockito.mock(CallData.class);
        CallData mCallData2 = Mockito.mock(CallData.class);
        callDataList.add(mCallData1);
        callDataList.add(mCallData2);
        HashMap<String, List<CallData>> hashMap = new HashMap<>();
        hashMap.put(DeviceServiceConstants.KEY_CALL_STATUS_DATA, callDataList);
        mCallStatusObserver.add(mock(ICallStatusObserver.class));
        sInstance.notifyStatus(DeviceServiceConstants.TYPE_CALL_STATUS, hashMap);
    }

    /**
     * @brief Test case for notifyStatus hashmap null case
     */
    @Test
    public void test_notifyStatus_hashMapnull() {
        sInstance.notifyStatus(DeviceServiceConstants.TYPE_CALL_STATUS, null);
    }

    /**
     * @brief Test case for notifyStatus hashmap null case
     */
    @Test
    public void test_notifyStatus_elsecase() {
        List<CallData> callDataList = new ArrayList<>();
        CallData mCallData1 = Mockito.mock(CallData.class);
        CallData mCallData2 = Mockito.mock(CallData.class);
        callDataList.add(mCallData1);
        callDataList.add(mCallData2);
        HashMap<String, List<CallData>> hashMap = new HashMap<>();
        hashMap.put(DeviceServiceConstants.KEY_CALL_STATUS_DATA, null);
        sInstance.notifyStatus(3, hashMap);
    }

    /**
     * @brief Test case for notifyStatus hashmap null case
     */
    @Test
    public void test_notifyCallStatus_else() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = sInstance.getClass().getDeclaredMethod("notifyCallStatus", HashMap.class);
        method.setAccessible(true);
//        List<CallData> callDataList = new ArrayList<>();
//        CallData mCallData1 = Mockito.mock(CallData.class);
//        CallData mCallData2 = Mockito.mock(CallData.class);
//        callDataList.add(mCallData1);
//        callDataList.add(mCallData2);
        HashMap<String, List<CallData>> hashMap = new HashMap<>();
        hashMap.put(DeviceServiceConstants.KEY_CALL_STATUS_DATA, null);
        method.invoke(sInstance,hashMap);
    }

}
