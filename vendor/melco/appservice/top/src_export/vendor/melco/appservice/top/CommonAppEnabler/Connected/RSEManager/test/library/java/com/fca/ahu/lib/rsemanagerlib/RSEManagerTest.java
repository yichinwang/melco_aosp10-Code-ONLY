/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.rsemanagerlib;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;

import com.fca.uconnect.managers.IRSEManager;
import com.fca.uconnect.PropertyNotSupported;
import com.mitsubishielectric.ahu.appservice.fcarseserviceinterface.IFcaRseService;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class RSEManagerTest {

    @Mock private IFcaRseService mIFcaRseServiceMock;

    private RSEManager mRSEManager;

    @Before
    public void setup() {
        mRSEManager = new RSEManager(mIFcaRseServiceMock);
    }

    @Test
    public void REF_13995_UT_001_getManagerVersion() {
        assertEquals(mRSEManager.getManagerVersion(), IRSEManager.version);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_002_activateListenIn() throws Exception {
        mRSEManager.activateListenIn(0);

        verify(mIFcaRseServiceMock).activateListenIn(0);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_003_activateListenIn_remoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaRseServiceMock).activateListenIn(anyInt());

        mRSEManager.activateListenIn(0);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_004_activateFPDMListenIn() throws Exception {
        mRSEManager.activateFPDMListenIn(0);

        verify(mIFcaRseServiceMock).activateFPDMListenIn(0);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_005_activateFPDMListenIn_remoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaRseServiceMock).activateFPDMListenIn(anyInt());

        mRSEManager.activateFPDMListenIn(0);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_006_deactivateListenIn() throws Exception {
        mRSEManager.deactivateListenIn();

        verify(mIFcaRseServiceMock).deactivateListenIn();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_007_deactivateListenIn_remoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaRseServiceMock).deactivateListenIn();

        mRSEManager.deactivateListenIn();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_008_deactivateFPDMListenIn() throws Exception {
        mRSEManager.deactivateFPDMListenIn();

        verify(mIFcaRseServiceMock).deactivateFPDMListenIn();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_009_deactivateFPDMListenIn_remoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaRseServiceMock).deactivateFPDMListenIn();

        mRSEManager.deactivateFPDMListenIn();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_010_getCabinAudioStatus() throws Exception {
        mRSEManager.getCabinAudioStatus();

        verify(mIFcaRseServiceMock).getCabinAudioStatus();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_011_getCabinAudioStatus_remoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaRseServiceMock).getCabinAudioStatus();

        mRSEManager.getCabinAudioStatus();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_012_getFPDMAudioStatus() throws Exception {
        mRSEManager.getFPDMAudioStatus();

        verify(mIFcaRseServiceMock).getFPDMAudioStatus();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_013_getFPDMAudioStatus_remoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaRseServiceMock).getFPDMAudioStatus();

        mRSEManager.getFPDMAudioStatus();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_014_getVideoReadbackButtonStatus() throws Exception {
        mRSEManager.getVideoReadbackButtonStatus();

        verify(mIFcaRseServiceMock).getVideoReadbackButtonStatus();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_015_getVideoReadbackButtonStatus_remoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaRseServiceMock).getVideoReadbackButtonStatus();

        mRSEManager.getVideoReadbackButtonStatus();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_016_getRearSeatNavigation() throws Exception {
        mRSEManager.getRearSeatNavigation();

        verify(mIFcaRseServiceMock).getRearSeatNavigation();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_017_getRearSeatNavigation_remoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaRseServiceMock).getRearSeatNavigation();

        mRSEManager.getRearSeatNavigation();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_018_getRearSeatNavigationStatus() throws Exception {
        mRSEManager.getRearSeatNavigationStatus(0);

        verify(mIFcaRseServiceMock).getRearSeatNavigationStatus(0);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_019_getRearSeatNavigationStatus_remoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaRseServiceMock).
                getRearSeatNavigationStatus(anyInt());

        mRSEManager.getRearSeatNavigationStatus(0);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_020_getPassengerScreenUconnectTheater() throws Exception {
        mRSEManager.getPassengerScreenUconnectTheater();

        verify(mIFcaRseServiceMock).getPassengerScreenUconnectTheater();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_021_getPassengerScreenUconnectTheater_remoteException()
            throws Exception {
        doThrow(RemoteException.class).when(mIFcaRseServiceMock).
                getPassengerScreenUconnectTheater();

        mRSEManager.getPassengerScreenUconnectTheater();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_022_getFPDListenInStatus() throws Exception {
        mRSEManager.getFPDListenInStatus();

        verify(mIFcaRseServiceMock).getFPDListenInStatus();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_023_getFPDListenInStatus_remoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaRseServiceMock).getFPDListenInStatus();

        mRSEManager.getFPDListenInStatus();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_024_startRearSeatNavigation() throws Exception {
        mRSEManager.startRearSeatNavigation(0);

        verify(mIFcaRseServiceMock).startRearSeatNavigation(0);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_025_startRearSeatNavigation_remoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaRseServiceMock).startRearSeatNavigation(anyInt());

        mRSEManager.startRearSeatNavigation(0);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_026_pauseRearSeatNavigation() throws Exception {
        mRSEManager.pauseRearSeatNavigation(0);

        verify(mIFcaRseServiceMock).pauseRearSeatNavigation(0);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_027_pauseRearSeatNavigation_remoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaRseServiceMock).pauseRearSeatNavigation(anyInt());

        mRSEManager.pauseRearSeatNavigation(0);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_028_stopRearSeatNavigation() throws Exception {
        mRSEManager.stopRearSeatNavigation(0);

        verify(mIFcaRseServiceMock).stopRearSeatNavigation(0);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_029_stopRearSeatNavigation_remoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaRseServiceMock).stopRearSeatNavigation(anyInt());

        mRSEManager.stopRearSeatNavigation(0);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_030_playReadbackText() throws Exception {
        mRSEManager.playReadbackText(null);

        verify(mIFcaRseServiceMock).playReadbackText(null);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_031_playReadbackText_remoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaRseServiceMock).playReadbackText(any());

        mRSEManager.playReadbackText(null);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_032_processRearSeatNavigationTouchEvents() throws Exception {
        mRSEManager.processRearSeatNavigationTouchEvents(null, 0);

        verify(mIFcaRseServiceMock).processRearSeatNavigationTouchEvents(null, 0);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_033_processRearSeatNavigationTouchEvents_remoteException()
            throws Exception {
        doThrow(RemoteException.class).when(mIFcaRseServiceMock).
                processRearSeatNavigationTouchEvents(any(), anyInt());

        mRSEManager.processRearSeatNavigationTouchEvents(null, 0);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_034_registerCabinAudioStatusChange() throws Exception {
        mRSEManager.registerCabinAudioStatusChange(null);

        verify(mIFcaRseServiceMock).registerCabinAudioStatusChange(null);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_035_registerCabinAudioStatusChange_remoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaRseServiceMock).
                registerCabinAudioStatusChange(any());

        mRSEManager.registerCabinAudioStatusChange(null);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_036_unregisterCabinAudioStatusChange() throws Exception {
        mRSEManager.unregisterCabinAudioStatusChange(null);

        verify(mIFcaRseServiceMock).unregisterCabinAudioStatusChange(null);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_037_unregisterCabinAudioStatusChange_remoteException()
            throws Exception {
        doThrow(RemoteException.class).when(mIFcaRseServiceMock).
                unregisterCabinAudioStatusChange(any());

        mRSEManager.unregisterCabinAudioStatusChange(null);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_038_registerFPDMAudioStatusChange() throws Exception {
        mRSEManager.registerFPDMAudioStatusChange(null);

        verify(mIFcaRseServiceMock).registerFPDMAudioStatusChange(null);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_039_registerFPDMAudioStatusChange_remoteException()
            throws Exception {
        doThrow(RemoteException.class).when(mIFcaRseServiceMock).
                registerFPDMAudioStatusChange(any());

        mRSEManager.registerFPDMAudioStatusChange(null);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_040_unregisterFPDMAudioStatusChange() throws Exception {
        mRSEManager.unregisterFPDMAudioStatusChange(null);

        verify(mIFcaRseServiceMock).unregisterFPDMAudioStatusChange(null);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_041_unregisterFPDMAudioStatusChange_remoteException()
            throws Exception {
        doThrow(RemoteException.class).when(mIFcaRseServiceMock).
                unregisterFPDMAudioStatusChange(any());

        mRSEManager.unregisterFPDMAudioStatusChange(null);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_042_registerRSESettingsChange() throws Exception {
        mRSEManager.registerRSESettingsChange(null);

        verify(mIFcaRseServiceMock).registerRSESettingsChange(null);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_043_registerRSESettingsChange_remoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaRseServiceMock).registerRSESettingsChange(any());

        mRSEManager.registerRSESettingsChange(null);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_044_unregisterRSESettingsChange() throws Exception {
        mRSEManager.unregisterRSESettingsChange(null);

        verify(mIFcaRseServiceMock).unregisterRSESettingsChange(null);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_045_unregisterRSESettingsChange_remoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaRseServiceMock).unregisterRSESettingsChange(any());

        mRSEManager.unregisterRSESettingsChange(null);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_046_registerFPDListenInChange() throws Exception {
        mRSEManager.registerFPDListenInChange(null);

        verify(mIFcaRseServiceMock).registerFPDListenInChange(null);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_047_registerFPDListenInChange_remoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaRseServiceMock).registerFPDListenInChange(any());

        mRSEManager.registerFPDListenInChange(null);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_048_unregisterFPDListenInChange() throws Exception {
        mRSEManager.unregisterFPDListenInChange(null);

        verify(mIFcaRseServiceMock).unregisterFPDListenInChange(null);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_049_unregisterFPDListenInChange_remoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaRseServiceMock).unregisterFPDListenInChange(any());

        mRSEManager.unregisterFPDListenInChange(null);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_050_registerRearSeatNavigationStatusChange() throws Exception {
        mRSEManager.registerRearSeatNavigationStatusChange(null, 0);

        verify(mIFcaRseServiceMock).registerRearSeatNavigationStatusChange(null, 0);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_051_registerRearSeatNavigationStatusChange_remoteException()
            throws Exception {
        doThrow(RemoteException.class).when(mIFcaRseServiceMock).
                registerRearSeatNavigationStatusChange(any(), anyInt());

        mRSEManager.registerRearSeatNavigationStatusChange(null, 0);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_052_unregisterRearSeatNavigationStatusChange() throws Exception {
        mRSEManager.unregisterRearSeatNavigationStatusChange(null, 0);

        verify(mIFcaRseServiceMock).unregisterRearSeatNavigationStatusChange(null, 0);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13995_UT_053_unregisterRearSeatNavigationStatusChange_remoteException()
            throws Exception {
        doThrow(RemoteException.class).when(mIFcaRseServiceMock).
                unregisterRearSeatNavigationStatusChange(any(), anyInt());

        mRSEManager.unregisterRearSeatNavigationStatusChange(null, 0);
    }
}
