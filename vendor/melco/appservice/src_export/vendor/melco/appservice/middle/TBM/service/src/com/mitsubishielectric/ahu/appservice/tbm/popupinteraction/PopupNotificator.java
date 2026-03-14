/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PN_SOS_FAIL_CANCELLED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PN_SOS_FAIL_SCHEDULED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.tbm.EBUBFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.bubfail.IBubFailProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.gpsfail.IGpsFailProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.sosfail.ISosFailProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.systemfail.ISystemFailProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wififail.IWiFiFailProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.vpsnotification.IAppStopListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * This class receive notifications from processor listeners
 * and schedule corresponding notification
 */
public final class PopupNotificator implements
        IBubFailProcessorListener,
        ISosFailProcessorListener,
        ISystemFailProcessorListener,
        IWiFiFailProcessorListener,
        IGpsFailProcessorListener,
        IAppStopListener {

    private static final long SOS_FAIL_POPUP_DELAY_MS = 10000;

    private final ITbmPopupManager mTbmPopupManager;
    private final EArchitectureType mArchitectureType;
    private boolean mLifecycleStart = true;
    private ScheduledFuture<?> mScheduledFuture;

    public PopupNotificator(ITbmPopupManager tbmPopupManager, EArchitectureType architectureType) {
        mTbmPopupManager = Objects.requireNonNull(tbmPopupManager,
                "ITbmPopupManager should be not nullptr");
        mArchitectureType = architectureType;
    }

    /**
     * Process {@link EBUBFailStatus} and schedule battery low or battery error notification
     */
    @Override
    public void onBubFailChange(EBUBFailStatus status) {
        switch (status) {
            case BUB_FAIL_STATUS_DOWN_FAIL:
                mTbmPopupManager.schedule(InternalPopupNames.BUB_DOWN_FAIL_STS_POPUP);
                break;
            case BUB_FAIL_STATUS_MAINTENANCE_FAIL:
                mTbmPopupManager.schedule(InternalPopupNames.BUB_MAINTENANCE_FAIL_STS_POPUP);
                break;
            case BUB_FAIL_STATUS_NO_FAIL:
                mTbmPopupManager.cancelQueuedPopup(InternalPopupNames.BUB_DOWN_FAIL_STS_POPUP);
                mTbmPopupManager.cancelQueuedPopup(
                        InternalPopupNames.BUB_MAINTENANCE_FAIL_STS_POPUP);
                break;
            default:
                break;
        }
    }

    /**
     * Process {@link EFailStatus} and schedule system fail notification
     */
    @Override
    public void onSystemFailChanged(EFailStatus status) {
        handleGeneralFailStatus(status, InternalPopupNames.SYSTEM_FAIL_STS_POPUP);
    }

    /**
     * Process {@link EFailStatus} and schedule sos call fail notification
     */
    @Override
    public void onSosFailChanged(EFailStatus status) {
        if (status == EFailStatus.FAIL_STATUS_PRESENT) {
            handleSosFailPopup();
        } else {
            if (status == EFailStatus.DEFAULT) {
                mLifecycleStart = true;
            }
            if (mScheduledFuture != null && !mScheduledFuture.isDone()) {
                boolean isCanceled = mScheduledFuture.cancel(true);
                if (isCanceled) {
                    MLog.i(TBM_FUNCTION_ID, PN_SOS_FAIL_CANCELLED);
                }
            }
        }
    }

    /**
     * Process {@link EFailStatus} and schedule sos call fail notification
     */
    @Override
    public void onGpsFailChanged(EFailStatus status) {
        handleGeneralFailStatus(status, InternalPopupNames.GPS_FAIL_STS_POPUP);
    }

    /**
     * Process {@link EFailStatus} and schedule sos call fail notification
     */
    @Override
    public void onWiFiFailChanged(EFailStatus status) {
        handleGeneralFailStatus(status, InternalPopupNames.WIFI_FAIL_STS_POPUP);
    }

    @Override
    public void onAppStop() {
        mTbmPopupManager.clear();
    }

    private void handleSosFailPopup() {
        if (mArchitectureType == EArchitectureType.ATL_HI && mLifecycleStart) {
            Runnable task = () -> mTbmPopupManager.schedule(InternalPopupNames.SOS_FAIL_STS_POPUP);
            ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
            if (mScheduledFuture == null || mScheduledFuture.isDone()) {
                mScheduledFuture = executor.schedule(
                        task, SOS_FAIL_POPUP_DELAY_MS, TimeUnit.MILLISECONDS);
                MLog.i(TBM_FUNCTION_ID, PN_SOS_FAIL_SCHEDULED);
            }
            executor.shutdown();
        } else {
            mTbmPopupManager.schedule(InternalPopupNames.SOS_FAIL_STS_POPUP);
        }
        mLifecycleStart = false;
    }

    private void handleGeneralFailStatus(EFailStatus status, InternalPopupNames popup) {
        switch (status) {
            case FAIL_STATUS_PRESENT:
                mTbmPopupManager.schedule(popup);
                break;
            case FAIL_STATUS_NOT_PRESENT:
                mTbmPopupManager.cancelQueuedPopup(popup);
                break;
            default:
                break;
        }
    }
}
