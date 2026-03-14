package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage;

import android.os.Build;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Method;

/**
 * @brief Junit test class for the CherokeeTelematicRequest.class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({CherokeeTelematicRequest.class})
public class CherokeeTelematicRequestTest {


    CherokeeTelematicRequest.Builder builder =  CherokeeTelematicRequest.Builder.newInstance();


    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        builder =  CherokeeTelematicRequest.Builder.newInstance();
    }



    @Test
    public void test_Builder() throws Exception {
        builder.build();
    }


    @Test
    public void test_setInfoCode() throws Exception {
        byte info = 1;
        builder.setInfoCode(info);
    }

    @Test
    public void test_setFirstMessage() throws Exception {
        String info = "msg";
        builder.setFirstMessage(info);
    }

    @Test
    public void test_setSecondMessage() throws Exception {
        String info = "msg";
        builder.setSecondMessage(info);
    }

    @Test
    public void test_setThirdMessage() throws Exception {
        String info = "msg";
        builder.setThirdMessage(info);
    }

    @Test
    public void test_setFourthMessage() throws Exception {
        String info = "msg";
        builder.setFourthMessage(info);
    }
}
