package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.audio;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Method;

@RunWith(PowerMockRunner.class)
public class MxAudioTelematicRequestDataTest {

    /**
     * Variable to store mock object of MxAudioTelematicRequestData
     */
    @InjectMocks
    public MxAudioTelematicRequestData mxAudioTelematicRequestData;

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
        Method method = mxAudioTelematicRequestData.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method to test getTotalLineNumber() method for null data.
     */
    @Test
    public void test_processStringData() {
        mxAudioTelematicRequestData = new MxAudioTelematicRequestData(" "," "," ");
        String message=" ";
        mxAudioTelematicRequestData.processStringData(message);
    }

    /**
     * @brief Method to test prepareMessageList() method for null data.
     */
    @Test
    public void test_prepareMessageList() throws Exception {
        Method method = setPrivateMethod("prepareMessageList", String.class,String.class,String.class);
        method.invoke(mxAudioTelematicRequestData, "","","");
    }
    /**
     * @brief Method to test processData() method for null data.
     */
    @Test
    public void test_processData() throws Exception {
        Method method = setPrivateMethod("processData", String.class, byte.class);
        byte b = 10;
        method.invoke(mxAudioTelematicRequestData, " ", b);
    }

    /**
     * @brief Method to test noTextData() method for null data.
     */
    @Test
    public void test_noTextData() throws Exception {
        Method method = setPrivateMethod("noTextData", byte.class);
        byte b = 10;
        method.invoke(mxAudioTelematicRequestData, b);
    }

    /**
     * @brief Method to test processMessage() method for null data.
     */
    @Test
    public void test_processMessage() throws Exception {
        Method method = setPrivateMethod("processMessage",String.class,byte.class);
        byte b = 10;
        method.invoke(mxAudioTelematicRequestData, "",b);
    }

    /**
     * @brief Method to test calculateCharLength() method for null data.
     */
    @Test
    public void test_calculateCharLength() throws Exception {
        Method method = setPrivateMethod("calculateCharLength",String.class);
        method.invoke(mxAudioTelematicRequestData, "");
    }

    /**
     * @brief Method to test checkAndFramed() method for null data.
     */
    @Test
    public void test_checkAndFramed() throws Exception {
        Method method = setPrivateMethod("checkAndFramed",int.class);
        int a = 10;
        method.invoke(mxAudioTelematicRequestData,a);
    }
}

