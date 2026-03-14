/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcarseservice;

import com.mitsubishielectric.ahu.appservice.fcarseservice.FcaRseServiceLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcarseserviceinterface.IFcaRseService;
import com.mitsubishielectric.ahu.appservice.fcarseserviceinterface.IFcaCabinAudioStatusChange;
import com.mitsubishielectric.ahu.appservice.fcarseserviceinterface.IFcaFPDListenInChange;
import com.mitsubishielectric.ahu.appservice.fcarseserviceinterface.IFcaFPDMAudioStatusChange;
import com.mitsubishielectric.ahu.appservice.fcarseserviceinterface.IFcaRSESettingsChange;
import com.mitsubishielectric.ahu.appservice.fcarseserviceinterface.IFcaRearSeatNavigationStatusChange;

import android.app.Service;
import android.content.Context;
import android.content.ComponentName;
import android.content.Intent;
import android.os.IBinder;
import android.view.MotionEvent;

public final class FcaRseService extends Service {

    private IFcaRseService.Stub mBinder = new IFcaRseService.Stub() {

        @Override
        public boolean activateListenIn(int audioListenInScreenNumber) {
            MLog.i(FcaRseServiceLog.FUNC_ID,
                    FcaRseServiceLog.LOG_ID_API_CALLED, "activateListenIn");
            return false;
        }

        @Override
        public boolean activateFPDMListenIn(int audioListenInScreenNumber) {
            MLog.i(FcaRseServiceLog.FUNC_ID,
                    FcaRseServiceLog.LOG_ID_API_CALLED, "activateFPDMListenIn");
            return false;
        }

        @Override
        public boolean deactivateListenIn() {
            MLog.i(FcaRseServiceLog.FUNC_ID,
                    FcaRseServiceLog.LOG_ID_API_CALLED, "deactivateListenIn");
            return false;
        }

        @Override
        public boolean deactivateFPDMListenIn() {
            MLog.i(FcaRseServiceLog.FUNC_ID,
                    FcaRseServiceLog.LOG_ID_API_CALLED, "deactivateFPDMListenIn");
            return false;
        }

        @Override
        public int getCabinAudioStatus() {
            MLog.i(FcaRseServiceLog.FUNC_ID,
                    FcaRseServiceLog.LOG_ID_API_CALLED, "getCabinAudioStatus");
            return 0;
        }

        @Override
        public int getFPDMAudioStatus() {
            MLog.i(FcaRseServiceLog.FUNC_ID,
                    FcaRseServiceLog.LOG_ID_API_CALLED, "getFPDMAudioStatus");
            return 0;
        }

        @Override
        public boolean getVideoReadbackButtonStatus() {
            MLog.i(FcaRseServiceLog.FUNC_ID,
                    FcaRseServiceLog.LOG_ID_API_CALLED, "getVideoReadbackButtonStatus");
            return false;
        }

        @Override
        public boolean getRearSeatNavigation() {
            MLog.i(FcaRseServiceLog.FUNC_ID,
                    FcaRseServiceLog.LOG_ID_API_CALLED, "getRearSeatNavigation");
            return false;
        }

        @Override
        public int getRearSeatNavigationStatus(int rseScreenNumber) {
            MLog.i(FcaRseServiceLog.FUNC_ID,
                    FcaRseServiceLog.LOG_ID_API_CALLED, "getRearSeatNavigationStatus");
            return 0;
        }

        @Override
        public boolean getPassengerScreenUconnectTheater() {
            MLog.i(FcaRseServiceLog.FUNC_ID,
                    FcaRseServiceLog.LOG_ID_API_CALLED, "getPassengerScreenUconnectTheater");
            return false;
        }

        @Override
        public boolean getFPDListenInStatus() {
            MLog.i(FcaRseServiceLog.FUNC_ID,
                    FcaRseServiceLog.LOG_ID_API_CALLED, "getFPDListenInStatus");
            return false;
        }

        @Override
        public void startRearSeatNavigation(int rseScreenNumber) {
            MLog.i(FcaRseServiceLog.FUNC_ID,
                    FcaRseServiceLog.LOG_ID_API_CALLED, "startRearSeatNavigation");
        }

        @Override
        public void pauseRearSeatNavigation(int rseScreenNumber) {
            MLog.i(FcaRseServiceLog.FUNC_ID,
                    FcaRseServiceLog.LOG_ID_API_CALLED, "pauseRearSeatNavigation");
            return;
        }

        @Override
        public void stopRearSeatNavigation(int rseScreenNumber) {
            MLog.i(FcaRseServiceLog.FUNC_ID,
                    FcaRseServiceLog.LOG_ID_API_CALLED, "stopRearSeatNavigation");
            return;
        }

        @Override
        public int playReadbackText(String text) {
            MLog.i(FcaRseServiceLog.FUNC_ID,
                    FcaRseServiceLog.LOG_ID_API_CALLED, "playReadbackText");
            return 0;
        }

        @Override
        public void processRearSeatNavigationTouchEvents(MotionEvent event, int rseScreenNumber) {
            MLog.i(FcaRseServiceLog.FUNC_ID,
                    FcaRseServiceLog.LOG_ID_API_CALLED, "processRearSeatNavigationTouchEvents");
            return;
        }

        @Override
        public boolean registerCabinAudioStatusChange(final IFcaCabinAudioStatusChange fcaCabinAudioStatusChange) {
            MLog.i(FcaRseServiceLog.FUNC_ID,
                    FcaRseServiceLog.LOG_ID_API_CALLED, "registerCabinAudioStatusChange");
            return false;
        }

        @Override
        public boolean unregisterCabinAudioStatusChange(final IFcaCabinAudioStatusChange fcaCabinAudioStatusChange) {
            MLog.i(FcaRseServiceLog.FUNC_ID,
                    FcaRseServiceLog.LOG_ID_API_CALLED, "unregisterCabinAudioStatusChange");
            return false;
        }

        @Override
        public boolean registerFPDMAudioStatusChange(final IFcaFPDMAudioStatusChange fcaFPDMAudioStatusChange) {
            MLog.i(FcaRseServiceLog.FUNC_ID,
                    FcaRseServiceLog.LOG_ID_API_CALLED, "registerFPDMAudioStatusChange");
            return false;
        }

        @Override
        public boolean unregisterFPDMAudioStatusChange(final IFcaFPDMAudioStatusChange fcaFPDMAudioStatusChange) {
            MLog.i(FcaRseServiceLog.FUNC_ID,
                    FcaRseServiceLog.LOG_ID_API_CALLED, "unregisterFPDMAudioStatusChange");
            return false;
        }

        @Override
        public boolean registerRSESettingsChange(final IFcaRSESettingsChange fcaRSESettingsChange) {
            MLog.i(FcaRseServiceLog.FUNC_ID,
                    FcaRseServiceLog.LOG_ID_API_CALLED, "registerRSESettingsChange");
            return false;
        }

        @Override
        public boolean unregisterRSESettingsChange(final IFcaRSESettingsChange fcaRSESettingsChange) {
            MLog.i(FcaRseServiceLog.FUNC_ID,
                    FcaRseServiceLog.LOG_ID_API_CALLED, "unregisterRSESettingsChange");
            return false;
        }

        @Override
        public boolean registerFPDListenInChange(final IFcaFPDListenInChange fcaFPDListenInChange) {
            MLog.i(FcaRseServiceLog.FUNC_ID,
                    FcaRseServiceLog.LOG_ID_API_CALLED, "registerFPDListenInChange");
            return false;
        }

        @Override
        public boolean unregisterFPDListenInChange(final IFcaFPDListenInChange fcaFPDListenInChange) {
            MLog.i(FcaRseServiceLog.FUNC_ID,
                    FcaRseServiceLog.LOG_ID_API_CALLED, "unregisterFPDListenInChange");
            return false;
        }

        @Override
        public boolean registerRearSeatNavigationStatusChange(final IFcaRearSeatNavigationStatusChange fcaRearSeatNavigationStatusChange,
                                                                   int rseScreenNumber) {
            MLog.i(FcaRseServiceLog.FUNC_ID,
                    FcaRseServiceLog.LOG_ID_API_CALLED, "registerRearSeatNavigationStatusChange");
            return false;
        }

        @Override
        public boolean unregisterRearSeatNavigationStatusChange(final IFcaRearSeatNavigationStatusChange fcaRearSeatNavigationStatusChange,
                                                                     int rseScreenNumber) {
            MLog.i(FcaRseServiceLog.FUNC_ID,
                    FcaRseServiceLog.LOG_ID_API_CALLED, "unregisterRearSeatNavigationStatusChange");
            return false;
        }
    };

    /**
     * onBind request handler.
     *
     * @param  intent intent that was used to bind to this service, as given to bindService()
     * @return        IBinder through which clients can use this service
     */
    @Override
    public IBinder onBind(Intent mIntent) {
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_ON_BIND);
        return mBinder;
    }

    /**
     * Start service handler.
     *
     * @param intent  Intent supplied to Context.startService()
     * @param flags   additional data about this start request
     * @param startId an unique integer representing this specific request to start
     * @return        value indicates what semantics the system should use for the service's
     *                current started state. Always returns START_STICKY
     */
    @Override
    public int onStartCommand(Intent mIntent, int flags, int startId) {
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_ON_START_COMMAND,
                flags);
        super.onStartCommand(mIntent, flags, startId);
        return START_STICKY;
    }

    /**
     * Service creation handler.
     */
    @Override
    public void onCreate() {
        MLog.initialize(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.logMessageFormats);
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_ON_CREATE);
        super.onCreate();
    }

    /**
     * Service destruction handler.
     */
    @Override
    public void onDestroy() {
        MLog.i(FcaRseServiceLog.FUNC_ID, FcaRseServiceLog.LOG_ID_ON_DESTROY);
        MLog.terminate(FcaRseServiceLog.FUNC_ID);
        super.onDestroy();
    }

}
