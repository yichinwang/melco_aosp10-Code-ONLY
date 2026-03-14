package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Method;

/**
 * @biref Junit test class for the TelematicMessageReqDataForCherokee.
 */
@RunWith(PowerMockRunner.class)
public class TelematicMessageReqDataForCherokeeTest {

    /**
     * Variable to store mock object of MxAudioTelematicRequestData
     */
    @InjectMocks
    public TelematicMessageReqDataForCherokee mTelematicMessageReqDataForCherokee;


    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }


    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mTelematicMessageReqDataForCherokee.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    @Test
    public void test_prepareMessageList() throws  Exception {
        Method method = setPrivateMethod("prepareMessageList", String.class, String.class, String.class, String.class);
        method.invoke(mTelematicMessageReqDataForCherokee, "", "", "", "");

    }

    @Test
    public void test_processMessage() throws  Exception {
        Method method = setPrivateMethod("processMessage", String.class,byte.class);
        byte b = 10;
        method.invoke(mTelematicMessageReqDataForCherokee, "", b);

    }


}
