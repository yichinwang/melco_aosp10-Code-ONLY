package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.audio;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

/**
 * @brief Junit test class for the DjD2DtTelematicRequestData.java  .
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({DjD2DtTelematicRequestData.class})
public class DjD2DtTelematicRequestDataTest {

    /**
     * object of the class DjD2DtTelematicRequestData.java
     **/
    DjD2DtTelematicRequestData djD2DtTelematicRequestData;

    String firstMessage = "msg";

    String secondMessage = "msg2";

    String thirdMessage = "msg3";

    String fourthMessage = "msg4";

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        djD2DtTelematicRequestData = new DjD2DtTelematicRequestData(firstMessage,secondMessage,thirdMessage,fourthMessage);
    }

    @Test
    public void test_processData() throws Exception {
        byte lineCode = 1;
        Whitebox.invokeMethod(djD2DtTelematicRequestData,"processData",firstMessage,lineCode);
    }
}
