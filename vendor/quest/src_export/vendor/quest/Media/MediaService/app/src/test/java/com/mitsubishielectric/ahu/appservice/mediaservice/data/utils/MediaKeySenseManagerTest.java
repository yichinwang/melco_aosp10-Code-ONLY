/**
 * @file        MediaKeySenseManagerTest.java
 * @brief       This file contains the Junit test cases for MediaKeySenseManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Abhinand P
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.mediaservice.data.aux.AuxConstants;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.aux.CpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.aux.VCpuCommands;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

/**
 * @brief Class contains the JUnit test cases for MediaServiceManager class.
 * All the test cases for methods in the MediaServiceManager is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
public class MediaKeySenseManagerTest {

    /**
     * instance of MediaKeySenseManager
     */
    MediaKeySenseManager mMediaKeySenseManager;

    /**
     * Member variable for storing MediaAudioManager.
     */
    @Mock
    MediaAudioManager mMediaAudioManager;

    /**
     * Member variable for storing CpuCommand.
     */
    @Mock
    CpuCommand mCanMuteChangeNotification;

    /**
     * Member variable for storing CpuCommand.
     */
    @Mock
    CpuCommand mCanMuteGettingResponse;

    /**
     * Member variable for storing CpuCommand.
     */
    @Mock
    CpuCommand mCanMuteGettingRequest;

    /**
     * Member variable for storing MediaCpuComManager.
     */
    @Mock
    MediaCpuComManager mMediaCpuComManager;

    /**
     * Member variable for storing CpuComServiceListener.
     */
    @Mock
    CpuComServiceListener mCpuComServiceListener;

    /**
     * Member variable for storing IKsListener.
     */
    @Mock
    MediaKeySenseManager.IKsListener mIksListener;

    /**
     * @brief Method to initialize mock
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mMediaKeySenseManager = MediaKeySenseManager.getKeySenseManagerInstance();
        Whitebox.setInternalState(mMediaKeySenseManager, "mMediaAudioManager", mMediaAudioManager);
        Whitebox.setInternalState(mMediaKeySenseManager, "mCanMuteChangeNotification", mCanMuteChangeNotification);
        Whitebox.setInternalState(mMediaKeySenseManager, "mCanMuteGettingResponse", mCanMuteGettingResponse);
        Whitebox.setInternalState(mMediaKeySenseManager, "mCanMuteGettingRequest", mCanMuteGettingRequest);
        Whitebox.setInternalState(mMediaKeySenseManager, "mMediaCpuComManager", mMediaCpuComManager);
        Whitebox.setInternalState(mMediaKeySenseManager, "mCpuComServiceListener", mCpuComServiceListener);
        Whitebox.setInternalState(mMediaKeySenseManager, "mIksListener", mIksListener);
    }

    /**
     * @brief Method to test init.
     */
    @Test
    public void test_init() {
        mMediaKeySenseManager.init(mIksListener);
        Whitebox.setInternalState(mMediaKeySenseManager,
                "mCpuComServiceListener", (Object) null);
        Whitebox.setInternalState(mMediaKeySenseManager,
                "mCanMuteChangeNotification", (Object) null);
        Whitebox.setInternalState(mMediaKeySenseManager,
                "mCanMuteGettingResponse", (Object) null);
        Whitebox.setInternalState(mMediaKeySenseManager,
                "mCanMuteGettingRequest", (Object) null);
        mMediaKeySenseManager.init(mIksListener);
    }

    /**
     * @brief Method to test UnRegisterListeners.
     */
    @Test
    public void test_unRegisterListeners() {
        mMediaKeySenseManager.unRegisterListeners();
        Whitebox.setInternalState(mMediaKeySenseManager,
                "mIsRegisterExtendedVolumeListener", true);
        mMediaKeySenseManager.unRegisterListeners();
    }

    /**
     * @brief Method to test onVolumeStateChanged.
     */
    @Test
    public void test_onVolumeStateChanged() {
        AudioModeManager.OnVolumeExtendedStateListener mOnVolumeExtendedStateListener
                = Whitebox.getInternalState(mMediaKeySenseManager, "mOnVolumeExtendedStateListener");
        mOnVolumeExtendedStateListener.onVolumeStateChanged(0, 1, 1, 1);
        mOnVolumeExtendedStateListener.onVolumeStateChanged(1, 1, 1, 1);
    }

    /**
     * @brief Method to test onReceiveCmd.
     */
    @Test
    public void test_onReceiveCmd() throws RemoteException {
        CpuComServiceListener.ICpuComServiceListener mIcpuComServiceListener
                = Whitebox.getInternalState(mMediaKeySenseManager, "mIcpuComServiceListener");
        mIcpuComServiceListener.onReceiveCmd(new CpuCommand(VCpuCommands.CMD_AUX,
                VCpuCommands.SUBCMD_CAN_MUTE_GET_RESPONSE,
                new byte[]{AuxConstants.VcpuConnectionStatus.CONNECTED, Constants.MuteState.ON}));
        mIcpuComServiceListener.onReceiveCmd(new CpuCommand(VCpuCommands.CMD_AUX,
                VCpuCommands.SUBCMD_CAN_MUTE_CHANGE_NOTIFICATION,
                new byte[]{Constants.CanMuteStateChangeType.KEY_SENSE_ENTERTAINMENT_MUTE, Constants.MuteState.ON}));
        mIcpuComServiceListener.onReceiveCmd(new CpuCommand(VCpuCommands.CMD_AUX,
                VCpuCommands.SUBCMD_CAN_MUTE_CHANGE_NOTIFICATION,
                new byte[]{3, Constants.MuteState.ON}));
        mIcpuComServiceListener.onReceiveCmd(new CpuCommand(VCpuCommands.CMD_AUX,
                VCpuCommands.SUBCMD_CAN_MUTE_GET_REQ,
                new byte[]{3, Constants.MuteState.ON}));
        mIcpuComServiceListener.onReceiveCmd(new CpuCommand(0x98,
                VCpuCommands.SUBCMD_CAN_MUTE_GET_REQ,
                new byte[]{3, Constants.MuteState.ON}));
        Whitebox.setInternalState(mMediaKeySenseManager,
                "mIksListener", (Object) null);
        mIcpuComServiceListener.onReceiveCmd(new CpuCommand(0x98,
                VCpuCommands.SUBCMD_CAN_MUTE_GET_REQ,
                new byte[]{3, Constants.MuteState.ON}));
    }
}