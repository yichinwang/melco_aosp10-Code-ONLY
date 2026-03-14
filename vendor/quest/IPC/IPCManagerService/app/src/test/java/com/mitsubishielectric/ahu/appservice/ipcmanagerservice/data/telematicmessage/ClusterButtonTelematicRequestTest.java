package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.PropertyValueConstant;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

/**
 * @brief Junit test class for the CherokeeTelematicRequest.class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ClusterButtonTelematicRequest.class})
public class ClusterButtonTelematicRequestTest {

    ClusterButtonTelematicRequest.Builder builder =  ClusterButtonTelematicRequest.Builder.newInstance();

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() throws  Exception {
        MockitoAnnotations.initMocks(this);
        builder =  ClusterButtonTelematicRequest.Builder.newInstance();
    }


    @Test
    public void test_Builder() throws Exception {
        Whitebox.setInternalState(builder,"mCenterClusterButtonInfo",(byte)1);
        Whitebox.setInternalState(builder,"mLeftArrowClusterButtonInfo",(byte)1);
        Whitebox.setInternalState(builder,"mRightArrowClusterButtonInfo",(byte)1);
        builder.build();
    }

    @Test
    public void test_setCenterClusterButtonInfo() throws Exception {
        byte info = 1;
        builder.setCenterClusterButtonInfo(info);
    }

    @Test
    public void test_setLeftArrowClusterButtonInfo() throws Exception {
        byte info = 1;
        builder.setLeftArrowClusterButtonInfo(info);
    }

    @Test
    public void test_setRightArrowClusterButtonInfo() throws Exception {
        byte info = 1;
        builder.setRightArrowClusterButtonInfo(info);
    }
}
