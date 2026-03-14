package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneData;

import java.lang.reflect.Method;

/**
 * @brief Junit test class for the  .
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({MxPhoneTelematicRequestData.class})
public class MxPhoneTelematicRequestDataTest {

    /**
     * Variable to store mock object of MxPhoneTelematicRequestData
     */
    @InjectMocks
    public MxPhoneTelematicRequestData mxPhoneTelematicRequestData;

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
        Method method = mxPhoneTelematicRequestData.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method to test getTotalLineNumber() method for null data.
     */
    @Test
    public void test_getTotalLineNumber() {
        mxPhoneTelematicRequestData = new MxPhoneTelematicRequestData(null,null,null);
        mxPhoneTelematicRequestData.getTotalLineNumber();
    }
    /**
     * @brief Method to test processStringData() method for null data.
     */
    @Test
    public void test_processStringData() {
        mxPhoneTelematicRequestData = new MxPhoneTelematicRequestData(null,null,null);
        String message = "message";
        mxPhoneTelematicRequestData.processStringData(message);
    }

    /**
     * @brief Method to test noTextData() method for null data.
     */
    @Test
    public void test_noTextData() throws Exception {
        Method method = setPrivateMethod("noTextData", byte.class);
        byte b = 10;
        method.invoke(mxPhoneTelematicRequestData, b);
    }

    /**
     * @brief Method to test calculateCharLength() method for null data.
     */
    @Test
    public void test_calculateCharLength() throws Exception {
        Method method = setPrivateMethod("calculateCharLength", String.class);
        method.invoke(mxPhoneTelematicRequestData, "");
    }

    /**
     * @brief Method to test checkAndFramed() method for null data.
     */
    @Test
    public void test_checkAndFramed() throws Exception {
        Method method = setPrivateMethod("checkAndFramed", int.class);
        int a = 10;
        method.invoke(mxPhoneTelematicRequestData,a);
    }

    /**
     * @brief Method to test prepareDataForProcessing() method for null data.
     */
    @Test
    public void test_prepareDataForProcessing() throws Exception {
        Method method = setPrivateMethod("prepareDataForProcessing",PhoneData.class,PhoneData.class,PhoneData.class);
        method.invoke(mxPhoneTelematicRequestData,null,null,null);
    }


}

