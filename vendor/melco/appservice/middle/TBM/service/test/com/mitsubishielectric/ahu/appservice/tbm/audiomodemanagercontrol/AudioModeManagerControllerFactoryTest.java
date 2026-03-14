/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.audiomodemanagercontrol;

import static com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType.ATL_MI;

import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EMarketArea;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.ITBMConfigurationProvider;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingService;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class AudioModeManagerControllerFactoryTest {
    @Mock
    private AudioModeManager mAudioModeManagerMock;
    @Mock
    private AudioMicManager mMicManagerMock;
    @Mock
    private ITBMConfigurationProvider mTbmConfigurationProviderMock;
    @Mock
    private AudioSignalProcessingService mAudioSignalProcessingServiceMock;

    private AudioModeManagerControllerFactory mAudioModeManagerControllerFactory;

    @Before
    public void setUp() {
        mAudioModeManagerControllerFactory = new AudioModeManagerControllerFactory(
                new AudioModeManagerAdapter(mAudioModeManagerMock, mMicManagerMock,
                        mAudioSignalProcessingServiceMock, ATL_MI, EMarketArea.EMEA),
                mTbmConfigurationProviderMock);
    }

    @Test (expected = NullPointerException.class)
    public void createInstanceWithNullAudioModeManagerAdapter() {
        new AudioModeManagerControllerFactory(null, mTbmConfigurationProviderMock);
    }

    @Test (expected = NullPointerException.class)
    public void createInstanceWithNullAudioMicManager() {
        mAudioModeManagerControllerFactory = new AudioModeManagerControllerFactory(
                new AudioModeManagerAdapter(mAudioModeManagerMock, mMicManagerMock,
                        mAudioSignalProcessingServiceMock, ATL_MI, EMarketArea.EMEA), null);
    }

    /**
     * Factory should call getUsbConnectionPresent() method from mTbmConfigurationProvide in create()
     */
    @Test
    public void callGetUsbConnectionOncreate(){
        //when

        mAudioModeManagerControllerFactory.create();
        verify(mTbmConfigurationProviderMock, times(1)).getUsbConnectionPresent();
    }

    /**
     * If USB_connection is absent should create Dummy object
     */
    @Test
    public void createDummyAudioModeManagerController(){
        when(mTbmConfigurationProviderMock.getUsbConnectionPresent()).thenReturn(false);
        IAudioModeManagerController testAMMController = mAudioModeManagerControllerFactory.create();
        testAMMController.onAudioRequest(true);
        testAMMController.onCallStateChanged(ECallType.TYPE_CALL_ECALL,
                ECallStatus.STATE_CALL_IDLE);
        testAMMController.onRearCameraStatusChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        testAMMController.onSystemStateChanged(ESystemState.FULL);
        assertTrue(testAMMController instanceof DummyAudioModeManagerController);
    }

    /**
     * If USB-connection is present should create real AudioModeManagerController object
     */
    @Test
    public void createAudioModeManagerController(){
        when(mTbmConfigurationProviderMock.getUsbConnectionPresent()).thenReturn(true);
        IAudioModeManagerController testAMMController = mAudioModeManagerControllerFactory.create();
        assertTrue(testAMMController instanceof AudioModeManagerController);
    }
}