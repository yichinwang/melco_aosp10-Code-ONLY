/**
 * @file TelematicNavigationReqDataTest.java
 * @brief Test class for TelematicNavigationReqData.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.DefaultInfoCode;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.RenegadeMcaInfoData;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TurnByTurnInformation;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.HashMap;

import static com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants.*;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @breif Junit test class for the TelematicNavigationReqData.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({Util.class, DefaultInfoCode.class})
public class TelematicNavigationReqDataTest {

    /**
     * Variable to store instance of TurnByTurnInfoMessage.
     */
    TurnByTurnInfoMessage turnByTurnInfoMessage;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() throws NoSuchFieldException, IllegalAccessException {
        MockitoAnnotations.initMocks(this);
        Util util = Util.getInstance();
        Field iDataNotifier = util.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(util, new RenegadeMcaInfoData());
        PowerMockito.mockStatic(Util.class);
        when(Util.getInstance()).thenReturn(util);
        turnByTurnInfoMessage = new TurnByTurnInfoMessage(1, "textualInformation",
                new TurnByTurnInformation(10, "1", 0, 1, 0));
    }

    /**
     * @brief Method to check getInstance.
     */
    @Test
    public void test_getInstance_parameter() throws Exception {
        TelematicNavigationReqData result = new TelematicNavigationReqData(getActualInfoCode("N"), turnByTurnInfoMessage, true);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to check getDistanceToTurn.
     */
    @Test
    public void test_getDistanceToTurn() throws Exception {
        TurnByTurnInfoMessage turnByTurnInfoMessage = new TurnByTurnInfoMessage(1, "textualInformation",
                new TurnByTurnInformation(10, 1, 0, 1, 0));
        TelematicNavigationReqData result = new TelematicNavigationReqData(getActualInfoCode("N"), turnByTurnInfoMessage, false);
        Assert.assertEquals(0x00, result.getDistanceToTurn1());
    }

    /**
     * @brief Method to check getDistanceToTurn2.
     */
    @Test
    public void test_getDistanceToTurn2() throws Exception {
        TurnByTurnInfoMessage turnByTurnInfoMessage = new TurnByTurnInfoMessage(1, "textualInformation",
                new TurnByTurnInformation(10, 1, 0, 1, 0));
        TelematicNavigationReqData result = new TelematicNavigationReqData(getActualInfoCode("N"), turnByTurnInfoMessage, false);
        Assert.assertEquals(0x00, result.getDistanceToTurn2());
    }

    /**
     * @brief Method to check getTelematicNavData3.
     */
    @Test
    public void test_getDistanceToTurn3() throws Exception {
        TurnByTurnInfoMessage turnByTurnInfoMessage = new TurnByTurnInfoMessage(1, "textualInformation",
                new TurnByTurnInformation(10, 1, 0, 1, 0));
        TelematicNavigationReqData result = new TelematicNavigationReqData(getActualInfoCode("N"), turnByTurnInfoMessage, false);
        Assert.assertEquals(0x00, result.getTelematicNavData3());
    }

    /**
     * @brief Method to check getTelematicNavData5.
     */
    @Test
    public void test_getTelematicNavData5() throws Exception {
        TurnByTurnInfoMessage turnByTurnInfoMessage = new TurnByTurnInfoMessage(1, "textualInformation",
                new TurnByTurnInformation(10, 1, 0, 1, 0));
        TelematicNavigationReqData result = new TelematicNavigationReqData(getActualInfoCode("N"), turnByTurnInfoMessage, false);
        Assert.assertEquals(0x00, result.getTelematicNavData5());
    }

    /**
     * @brief Method to check getDirection.
     */
    @Test
    public void test_getDirection() throws Exception {
        TurnByTurnInfoMessage turnByTurnInfoMessage = new TurnByTurnInfoMessage(1, "textualInformation",
                new TurnByTurnInformation(10, 1, 0, 1, 0));
        TelematicNavigationReqData result = new TelematicNavigationReqData(getActualInfoCode("N"), turnByTurnInfoMessage, false);
        Assert.assertEquals(0x00, result.getDirection());
    }

    /**
     * @brief Method to check getResolutionDistToTurn.
     */
    @Test
    public void test_getResolutionDistToTurn() throws Exception {
        TelematicNavigationReqData result = new TelematicNavigationReqData(getActualInfoCode("N"), turnByTurnInfoMessage, false);
    }

    /**
     * @brief Method check getUnit method is working or not using java reflection api.
     */
    @Test
    public void testGetUnit() throws Exception {
        TelematicNavigationReqData result = new TelematicNavigationReqData(getActualInfoCode("N"), turnByTurnInfoMessage, false);
    }

    /**
     * @brief Method check getDistanceToTurn2 method
     */
    @Test
    public void testgetDistanceToTurn2() throws Exception {

        TelematicNavigationReqData result = new TelematicNavigationReqData(getActualInfoCode("N"), turnByTurnInfoMessage, false);
    }


    /**
     * @brief Method check getLastAnnouncement method is working or not using java reflection api.
     */
    @Test
    public void testGetLastAnnouncement() throws Exception {
        TelematicNavigationReqData result = new TelematicNavigationReqData(getActualInfoCode("N"), turnByTurnInfoMessage, false);
    }

    /**
     * @brief Method to get the direction info code.
     */
    private Byte getActualInfoCode(String info) {
        HashMap<String, Byte> mDirectionId = new HashMap<>();
        mDirectionId.put(IpcManagerConstants.Direction.NORTH,
                DirectionId.NORTH);
        mDirectionId.put(IpcManagerConstants.Direction.NORTH_EAST,
                DirectionId.NORTH_EAST);
        mDirectionId.put(IpcManagerConstants.Direction.EAST,
                DirectionId.EAST);
        mDirectionId.put(IpcManagerConstants.Direction.SOUTH_EAST,
                DirectionId.SOUTH_EAST);
        mDirectionId.put(IpcManagerConstants.Direction.SOUTH,
                DirectionId.SOUTH);
        mDirectionId.put(IpcManagerConstants.Direction.SOUTH_WEST,
                DirectionId.SOUTH_WEST);
        mDirectionId.put(IpcManagerConstants.Direction.WEST,
                DirectionId.WEST);
        mDirectionId.put(IpcManagerConstants.Direction.NORTH_WEST,
                DirectionId.NORTH_WEST);
        return mDirectionId.get(info);
    }

}