package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation;

import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TurnByTurnInformation;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief Junit test class for the TurnByTurnInfoMessage.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({TurnByTurnInfoMessage.class})
public class TurnByTurnInfoMessageTest {

    /**
     * Variable to store instance of TurnByTurnInfoMessage.
     */
    TurnByTurnInfoMessage turnByTurnInfoMessage;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        turnByTurnInfoMessage = new TurnByTurnInfoMessage(1, "textualInformation",
                new TurnByTurnInformation(10, 1, 0, 1, 0));
    }

    /**
     * @brief Method to test the constructor.
     */
    @Test
    public void test_TurnByTurnInfoMessage() throws Exception {
        Assert.assertNotNull(turnByTurnInfoMessage);
    }

    /**
     * @brief Method to test toString.
     */
    @Test
    public void test_toString() throws Exception {
        String result = turnByTurnInfoMessage.toString();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test getPhonePopupSetting.
     */
    @Test
    public void test_getInfoCode() throws Exception {
        int result = turnByTurnInfoMessage.getInfoCode();
        Assert.assertEquals(1,result);
    }

    /**
     * @brief Method to test getTextualInformation.
     */
    @Test
    public void test_getTextualInformation() throws Exception {
        String  result = turnByTurnInfoMessage.getTextualInformation();
        Assert.assertEquals("textualInformation",result);
    }

    /**
     * @brief Method to test getPictogramId.
     */
    @Test
    public void test_getPictogramId() throws Exception {
        int  result = turnByTurnInfoMessage.getPictogramId();
        Assert.assertEquals(10,result);
    }

    /**
     * @brief Method to test getDistance.
     */
    @Test
    public void test_getDistance() throws Exception {
        int  result = turnByTurnInfoMessage.getDistance();
        Assert.assertEquals(1,result);
    }

    /**
     * @brief Method to test getUnit.
     */
    @Test
    public void test_getUnit() throws Exception {
        int  result = turnByTurnInfoMessage.getUnit();
        Assert.assertEquals(0,result);
    }

    /**
     * @brief Method to test getResolution.
     */
    @Test
    public void test_getResolution() throws Exception {
        int  result = turnByTurnInfoMessage.getResolution();
        Assert.assertEquals(1,result);
    }

    /**
     * @brief Method to test getLastAnnouncement.
     */
    @Test
    public void test_getLastAnnouncement() throws Exception {
        int  result = turnByTurnInfoMessage.getLastAnnouncement();
        Assert.assertEquals(0,result);
    }
}