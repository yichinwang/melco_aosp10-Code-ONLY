/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.rsemanagerlib;

import com.mitsubishielectric.ahu.appservice.fcarseserviceinterface.IFcaRseService;
import com.mitsubishielectric.ahu.appservice.fcarseserviceinterface.IFcaRearSeatNavigationStatusChange;

import com.fca.uconnect.managers.IRSEManager;
import com.fca.uconnect.PropertyNotSupported;

import android.os.RemoteException;
import android.view.MotionEvent;

public final class RSEManager implements IRSEManager {

    private IFcaRseService mRseService;

    public RSEManager(IFcaRseService serviceConnection) {
        mRseService = serviceConnection;
    }

    @Override
    public String getManagerVersion() {
        return version;
    }

    @Override
    public boolean activateListenIn(int audioListenInScreenNumber) throws PropertyNotSupported {
        try {
            mRseService.activateListenIn(audioListenInScreenNumber);
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public boolean activateFPDMListenIn(int audioListenInScreenNumber)
            throws PropertyNotSupported {
        try {
            mRseService.activateFPDMListenIn(audioListenInScreenNumber);
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public boolean deactivateListenIn() throws PropertyNotSupported {
        try {
            mRseService.deactivateListenIn();
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public boolean deactivateFPDMListenIn() throws PropertyNotSupported {
        try {
            mRseService.deactivateFPDMListenIn();
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public int getCabinAudioStatus() throws PropertyNotSupported {
        try {
            mRseService.getCabinAudioStatus();
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public int getFPDMAudioStatus() throws PropertyNotSupported {
        try {
            mRseService.getFPDMAudioStatus();
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public boolean getVideoReadbackButtonStatus() throws PropertyNotSupported {
        try {
            mRseService.getVideoReadbackButtonStatus();
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public boolean getRearSeatNavigation() throws PropertyNotSupported {
        try {
            mRseService.getRearSeatNavigation();
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public int getRearSeatNavigationStatus(int rseScreenNumber) throws PropertyNotSupported {
        try {
            mRseService.getRearSeatNavigationStatus(rseScreenNumber);
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public boolean getPassengerScreenUconnectTheater() throws PropertyNotSupported {
        try {
            mRseService.getPassengerScreenUconnectTheater();
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public boolean getFPDListenInStatus() throws PropertyNotSupported {
        try {
            mRseService.getFPDListenInStatus();
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public void startRearSeatNavigation(int rseScreenNumber) throws PropertyNotSupported {
        try {
            mRseService.startRearSeatNavigation(rseScreenNumber);
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public void pauseRearSeatNavigation(int rseScreenNumber) throws PropertyNotSupported, IllegalStateException {
        try {
            mRseService.pauseRearSeatNavigation(rseScreenNumber);
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public void stopRearSeatNavigation(int rseScreenNumber) throws PropertyNotSupported, IllegalStateException {
        try {
            mRseService.stopRearSeatNavigation(rseScreenNumber);
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public int playReadbackText(String text) throws PropertyNotSupported {
         try {
            mRseService.playReadbackText(text);
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public void processRearSeatNavigationTouchEvents(MotionEvent event, int rseScreenNumber) throws PropertyNotSupported,
            IllegalStateException {
        try {
            mRseService.processRearSeatNavigationTouchEvents(event, rseScreenNumber);
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public boolean registerCabinAudioStatusChange(final FcaCabinAudioStatusChange fcaCabinAudioStatusChange)
            throws PropertyNotSupported {
        try {
            mRseService.registerCabinAudioStatusChange(null);
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public boolean unregisterCabinAudioStatusChange(final FcaCabinAudioStatusChange fcaCabinAudioStatusChange)
            throws PropertyNotSupported {
        try {
            mRseService.unregisterCabinAudioStatusChange(null);
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public boolean registerFPDMAudioStatusChange(final FcaFPDMAudioStatusChange fcaFPDMAudioStatusChange)
            throws PropertyNotSupported {
        try {
            mRseService.registerFPDMAudioStatusChange(null);
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public boolean unregisterFPDMAudioStatusChange(final FcaFPDMAudioStatusChange fcaFPDMAudioStatusChange)
            throws PropertyNotSupported {
        try {
            mRseService.unregisterFPDMAudioStatusChange(null);
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public boolean registerRSESettingsChange(final FcaRSESettingsChange fcaRSESettingsChange)
            throws PropertyNotSupported {
        try {
            mRseService.registerRSESettingsChange(null);
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public boolean unregisterRSESettingsChange(final FcaRSESettingsChange fcaRSESettingsChange)
            throws PropertyNotSupported {
        try {
            mRseService.unregisterRSESettingsChange(null);
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public boolean registerFPDListenInChange(final FcaFPDListenInChange fcaFPDListenInChange)
            throws PropertyNotSupported {
        try {
            mRseService.registerFPDListenInChange(null);
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public boolean unregisterFPDListenInChange(final FcaFPDListenInChange fcaFPDListenInChange)
            throws PropertyNotSupported {
        try {
            mRseService.unregisterFPDListenInChange(null);
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public boolean registerRearSeatNavigationStatusChange(final FcaRearSeatNavigationStatusChange fcaRearSeatNavigationStatusChange,
                                                                   int rseScreenNumber)
            throws PropertyNotSupported {
        try {
            mRseService.registerRearSeatNavigationStatusChange(null, rseScreenNumber);
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public boolean unregisterRearSeatNavigationStatusChange(final FcaRearSeatNavigationStatusChange fcaRearSeatNavigationStatusChange,
                                                                     int rseScreenNumber)
            throws PropertyNotSupported {
        try {
            mRseService.unregisterRearSeatNavigationStatusChange(null, rseScreenNumber);
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }
}
