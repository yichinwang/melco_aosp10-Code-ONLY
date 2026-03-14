/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TPM_ADD_POPUP_TO_QUEUE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TPM_BACKLIGHT_NOT_NEEDED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TPM_CALL_APP_PACKAGE_NOT_FOUND;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TPM_FNA_ALREADY_REQUESTED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TPM_PNL_ON_STATE_CHANGED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TPM_RECEIVE_INTENT_WITHOUT_SEQUENCE_NUMBER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TPM_RECEIVE_INTENT_WITH_SEQUENCE_NUMBER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TPM_REQUEST_PM_SHOW;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TPM_SHOW_INVALID_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TPM_SHOW_POPUP_FROM_QUEUE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TPM_SHOW_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TPM_SHOW_REQUEST;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.CALL_APP_PACKAGE;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.INVALID_SEQUENCE_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.TBM_POPUP_INTENT_ACTION_EXTRA;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.TBM_POPUP_INTENT_ACTION_SOS_FAIL_STS_POPUP;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.TBM_POPUP_INTENT_BUB_DOWN_FAIL_STS_POPUP;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.TBM_POPUP_INTENT_BUB_MAINTENANCE_FAIL_STS_POPUP;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.TBM_POPUP_INTENT_CLOSE_FEATURE_NOT_AVAILABLE;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.TBM_POPUP_INTENT_GPS_FAIL_STS_POPUP;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.TBM_POPUP_INTENT_SYSTEM_FAIL_STS_POPUP;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.TBM_POPUP_INTENT_WIFI_FAIL_STS_POPUP;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.TBM_POPUP_LEGISLATIVE_CALL_START;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.TBM_STATUS_BAR_POPUP_ACTION;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.ConditionVariable;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.Pair;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * This class is responsible for request show popup in popup service
 * and make actions before show popup
 */
public class TbmPopupManager implements ITbmPopupManager {

    private static final long BACKLIGHT_SWITCHING_DELAY_MS = 3000;
    private final IBacklightController mBackLightController;
    private final PopupManager mPopupManager;
    private final IUserStatus mUserStatus;
    private final IPopupDataStorage mPopupStorage;
    private final IPopupContainer mPopupContainer;
    private final ISequenceNumberGenerator mSequenceNumberGenerator;
    private final Queue<Pair<InternalPopupNames, Integer>> mPopupQueue = new LinkedList<>();
    private final AtomicBoolean mBacklightScheduled = new AtomicBoolean(false);
    private final Map<ESystemState, List<InternalPopupNames>> mCachedPopups = new HashMap<>();
    private final Map<InternalPopupNames, Boolean> mFeatureNotAvailableStates =
            new ConcurrentHashMap<>();
    private ScheduledFuture<?> mScheduledFuture;
    private boolean mPopupDisplayed;
    private InternalPopupNames mCurrentPopup;
    private ESystemState mCurrentSystemState = ESystemState.UNKNOWN;

    private final ISystemStateListener mSystemStateListener = new ISystemStateListener.Stub() {
        @Override
        public void onSystemStateChange(ESystemState systemState) {
            ESystemState previousSystemState = mCurrentSystemState;
            mCurrentSystemState = systemState;
            boolean needToRecreateSosFailPopup =
                    isStandbyToFullTransition(previousSystemState, mCurrentSystemState);
            if (isIdleToFullTransition(previousSystemState, mCurrentSystemState)
                    || isStandbyToTimedTransition(previousSystemState, mCurrentSystemState)
                    || needToRecreateSosFailPopup) {
                cancelBacklightTimerIfNeeded(needToRecreateSosFailPopup);
                if (!needToRecreateSosFailPopup && mBackLightController.isBacklightRequested()) {
                    mPopupContainer.clear(false);
                    mPopupDisplayed = false;
                }
            }
            List<ESystemState> states = Collections.emptyList();
            switch (systemState) {
                case TIMED:
                    states = Arrays.asList(ESystemState.STANDBY, ESystemState.TIMED);
                    break;
                case IDLE:
                    states = Arrays.asList(ESystemState.STANDBY, ESystemState.TIMED,
                            ESystemState.IDLE);
                    break;
                case FULL:
                    states = Arrays.asList(ESystemState.STANDBY, ESystemState.TIMED,
                            ESystemState.IDLE, ESystemState.FULL);
                    break;
                default:
                    break;
            }
            triggerPopupsForSystemState(states);
        }
    };

    public TbmPopupManager(IBacklightController backlightController,
                           PopupManager popupManager,
                           IUserStatus userStatus,
                           IPopupDataStorage popupDataStorage,
                           IPopupContainer popupContainer,
                           ISequenceNumberGenerator sequenceNumberGenerator,
                           Context context) {
        mBackLightController = Objects.requireNonNull(backlightController,
                "TBM.TbmPopupManager: BackLightController should be not null");
        mPopupManager = Objects.requireNonNull(popupManager,
                "TBM.TbmPopupManager: PopupManager should be not null");
        mUserStatus = Objects.requireNonNull(userStatus,
                "TBM.TbmPopupManager: UserStatus should be not null");
        mPopupStorage = Objects.requireNonNull(popupDataStorage,
                "TBM.TbmPopupManager: PopupStorage should be not null");
        mPopupContainer = Objects.requireNonNull(popupContainer,
                "TBM.TbmPopupManager: PopupContainer should be not null");
        mSequenceNumberGenerator = Objects.requireNonNull(sequenceNumberGenerator,
                "TBM.TbmPopupManager: ISequenceNumberGenerator should be not null");
        Objects.requireNonNull(context, "TBM.TbmPopupManager: Context should be not null");

        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(TBM_POPUP_INTENT_ACTION_SOS_FAIL_STS_POPUP);
        intentFilter.addAction(TBM_POPUP_INTENT_BUB_MAINTENANCE_FAIL_STS_POPUP);
        intentFilter.addAction(TBM_POPUP_INTENT_BUB_DOWN_FAIL_STS_POPUP);
        intentFilter.addAction(TBM_POPUP_INTENT_WIFI_FAIL_STS_POPUP);
        intentFilter.addAction(TBM_POPUP_INTENT_GPS_FAIL_STS_POPUP);
        intentFilter.addAction(TBM_POPUP_INTENT_SYSTEM_FAIL_STS_POPUP);
        intentFilter.addAction(TBM_POPUP_INTENT_CLOSE_FEATURE_NOT_AVAILABLE);
        intentFilter.addAction(TBM_POPUP_LEGISLATIVE_CALL_START);
        intentFilter.addAction(TBM_STATUS_BAR_POPUP_ACTION);

        BroadcastReceiver intentReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                String action = intent.getAction();
                if (TBM_STATUS_BAR_POPUP_ACTION.equals(action)) {
                    String packageName = intent.getStringExtra(CALL_APP_PACKAGE);
                    if (!TextUtils.isEmpty(packageName)) {
                        Intent launchIntent = context.getPackageManager()
                                .getLaunchIntentForPackage(packageName);
                        if (launchIntent != null) {
                            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            context.startActivity(launchIntent);
                        } else {
                            MLog.w(TBM_FUNCTION_ID, TPM_CALL_APP_PACKAGE_NOT_FOUND);
                        }
                    }
                } else {
                    int sequenceNumber = intent.getIntExtra(TBM_POPUP_INTENT_ACTION_EXTRA, 0);
                    if (sequenceNumber != 0) {
                        MLog.i(TBM_FUNCTION_ID, TPM_RECEIVE_INTENT_WITH_SEQUENCE_NUMBER,
                                sequenceNumber);
                        remove(sequenceNumber, true);
                    } else {
                        MLog.i(TBM_FUNCTION_ID, TPM_RECEIVE_INTENT_WITHOUT_SEQUENCE_NUMBER);
                    }
                }
            }
        };
        context.registerReceiver(intentReceiver, intentFilter);
    }

    @Override
    public void schedule(InternalPopupNames popupName) {
        ESystemState systemState = getMinSystemState(popupName);
        if (systemState.ordinal() <= mCurrentSystemState.ordinal()) {
            show(popupName);
        } else {
            mCachedPopups.computeIfAbsent(systemState, v -> new ArrayList<>()).add(popupName);
        }
    }

    @Override
    public int show(InternalPopupNames popupName) {
        int resultId = INVALID_SEQUENCE_ID;
        int sequenceNumber = mSequenceNumberGenerator.getNextValue();
        if (popupName.isUserInteractionPopup()) {
            if (!mFeatureNotAvailableStates.getOrDefault(popupName, false)) {
                resultId = showPopupByRequest(popupName, sequenceNumber);
            } else {
                MLog.i(TBM_FUNCTION_ID, TPM_FNA_ALREADY_REQUESTED);
            }
        } else if (!mPopupDisplayed || !popupName.isTbmErrorPopup()) {
            resultId = showPopupByRequest(popupName, sequenceNumber);
        } else {
            boolean popupAbsentInQueue = mPopupQueue.stream()
                    .noneMatch(elem -> elem.first == popupName);
            if (popupAbsentInQueue && popupName != mCurrentPopup) {
                MLog.i(TBM_FUNCTION_ID, TPM_ADD_POPUP_TO_QUEUE, popupName.name());
                mPopupQueue.add(Pair.create(popupName, sequenceNumber));
            }
        }
        return resultId;
    }

    @Override
    public void remove(int sequenceId, boolean errorPopup) {
        if (mPopupContainer.removeBySequenceId(sequenceId)) {
            cancelBacklightTimerIfNeeded(false);
            if (errorPopup) {
                showNextPopupFromQueue();
            }
        }
    }

    @Override
    public void clear() {
        mCachedPopups.clear();
        mPopupQueue.clear();
        mPopupContainer.clear(true);
        mPopupDisplayed = false;
        mCurrentPopup = null;
        cancelBacklightTimerIfNeeded(false);
    }

    @Override
    public void cancelQueuedPopup(InternalPopupNames popupNames) {
        for (List<InternalPopupNames> queued : mCachedPopups.values()) {
            queued.remove(popupNames);
        }
    }

    public ISystemStateListener getSystemStateListener() {
        return mSystemStateListener;
    }

    private void showNextPopupFromQueue() {
        mPopupDisplayed = false;
        if (!mPopupQueue.isEmpty()) {
            MLog.i(TBM_FUNCTION_ID, TPM_SHOW_POPUP_FROM_QUEUE);
            Pair<InternalPopupNames, Integer> queueHead = mPopupQueue.remove();
            showPopupByRequest(queueHead.first, queueHead.second);
        }
    }

    private synchronized int showPopupByRequest(InternalPopupNames popupName, int sequenceNumber) {
        MLog.i(TBM_FUNCTION_ID, TPM_SHOW_REQUEST, popupName.toString());

        int resultId = INVALID_SEQUENCE_ID;
        PopupData popupData;
        if (popupName.isTbmErrorPopup() || popupName.isUserInteractionPopup()) {
            popupData = mPopupStorage.getTbmErrorPopupData(popupName, sequenceNumber);
        } else {
            popupData = mPopupStorage.getCallStatePopupData(popupName);
        }

        if (popupData == null) {
            MLog.w(TBM_FUNCTION_ID, TPM_SHOW_INVALID_ID, popupName.toString());
        } else {
            if (isErrorPopupRequestDuringUserOff(popupName)) {
                popupData = mPopupStorage.getFullScreenPopup(popupName, sequenceNumber);
            } else {
                popupData.setBacklightOff(false);
            }
            ConditionVariable condition = new ConditionVariable();
            try {
                PopupEventListener listener = new PopupEventListener(condition, popupName);
                MLog.i(TBM_FUNCTION_ID, TPM_REQUEST_PM_SHOW);
                int externalPopupId = mPopupManager.show(popupData.getExtPopupReqInfo(), listener);
                condition.block();
                mPopupContainer.add(externalPopupId, sequenceNumber,
                        popupData.getBacklightOff());
                resultId = sequenceNumber;
                if (popupName.isTbmErrorPopup()) {
                    mPopupDisplayed = true;
                    mCurrentPopup = popupName;
                }
            } catch (RemoteException e) {
                logException(TPM_SHOW_REMOTE_EXCEPTION, e);
            } finally {
                condition.close();
            }
            if (isErrorPopupRequestDuringUserOff(popupName)) {
                if (mCurrentSystemState == ESystemState.STANDBY) {
                    mBacklightScheduled.set(true);
                    ScheduledExecutorService executor =
                            Executors.newSingleThreadScheduledExecutor();
                    Runnable task = () -> {
                        mBackLightController.turnOn();
                        mBacklightScheduled.set(false);
                    };
                    if (mScheduledFuture == null || mScheduledFuture.isDone()) {
                        mScheduledFuture = executor.schedule(
                                task, BACKLIGHT_SWITCHING_DELAY_MS, TimeUnit.MILLISECONDS);
                    }
                    executor.shutdown();
                } else if (mCurrentSystemState == ESystemState.IDLE) {
                    mBackLightController.turnOn();
                } else {
                    MLog.w(TBM_FUNCTION_ID, TPM_BACKLIGHT_NOT_NEEDED);
                }
            }
        }
        return resultId;
    }

    private boolean isErrorPopupRequestDuringUserOff(InternalPopupNames popupName) {
        ESystemState systemState = mCurrentSystemState;
        boolean isSosPopup = popupName == InternalPopupNames.SOS_FAIL_STS_POPUP
                && (systemState == ESystemState.IDLE || systemState == ESystemState.STANDBY);
        boolean isSystemPopup = popupName == InternalPopupNames.SYSTEM_FAIL_STS_POPUP
                && (systemState == ESystemState.IDLE);
        return isSosPopup || isSystemPopup;
    }

    private boolean isStandbyToFullTransition(ESystemState previous, ESystemState current) {
        return previous == ESystemState.STANDBY && current == ESystemState.FULL;
    }

    private boolean isStandbyToTimedTransition(ESystemState previous, ESystemState current) {
        return previous == ESystemState.STANDBY && current == ESystemState.TIMED;
    }

    private boolean isIdleToFullTransition(ESystemState previous, ESystemState current) {
        return previous == ESystemState.IDLE && current == ESystemState.FULL;
    }

    private void cancelBacklightTimerIfNeeded(boolean needToRecreateSosFailPopup) {
        if (mBacklightScheduled.get()) {
            if (mScheduledFuture != null && !mScheduledFuture.isDone()) {
                mScheduledFuture.cancel(true);
            }
            mBacklightScheduled.set(false);
            if (needToRecreateSosFailPopup) {
                mPopupContainer.clear(false);
                mPopupDisplayed = false;
                mCachedPopups.computeIfAbsent(
                        ESystemState.FULL,
                        v -> new ArrayList<>()).add(InternalPopupNames.SOS_FAIL_STS_POPUP);
            }
        }
    }

    private ESystemState getMinSystemState(InternalPopupNames popupName) {
        ESystemState systemState = ESystemState.UNKNOWN;
        switch (popupName) {
            case SOS_FAIL_STS_POPUP:
                systemState = ESystemState.STANDBY;
                break;
            case SYSTEM_FAIL_STS_POPUP:
                systemState = ESystemState.TIMED;
                break;
            case BUB_DOWN_FAIL_STS_POPUP:
            case BUB_MAINTENANCE_FAIL_STS_POPUP:
            case WIFI_FAIL_STS_POPUP:
            case GPS_FAIL_STS_POPUP:
                systemState = ESystemState.FULL;
                break;
            default:
                break;
        }
        return systemState;
    }

    private void triggerPopupsForSystemState(List<ESystemState> systemStates) {
        systemStates.forEach(systemState -> {
            List<InternalPopupNames> popups = mCachedPopups.getOrDefault(
                    systemState, Collections.emptyList());
            popups.forEach(this::show);
            mCachedPopups.remove(systemState);
        });
    }

    private class PopupEventListener implements ExtPopupNotificationListener {

        private final ConditionVariable mCondition;
        private final InternalPopupNames mPopupName;

        PopupEventListener(ConditionVariable conditionVariable, InternalPopupNames popupName) {
            mCondition = conditionVariable;
            mPopupName = popupName;
        }

        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            MLog.i(TBM_FUNCTION_ID, TPM_PNL_ON_STATE_CHANGED,
                    displayStatus, extInfo, receiptNumber);
            if (displayStatus != PopupConstants.DISPLAY_STATUS_DISPOSE) {
                mCondition.open();
                if (mPopupName.isUserInteractionPopup()) {
                    mFeatureNotAvailableStates.put(mPopupName, true);
                }
            } else {
                if (mPopupName.isTbmErrorPopup()) {
                    mPopupDisplayed = false;
                    mCurrentPopup = null;
                }
                if (mPopupName.isUserInteractionPopup()) {
                    mFeatureNotAvailableStates.put(mPopupName, false);
                }
            }
        }
    }
}
