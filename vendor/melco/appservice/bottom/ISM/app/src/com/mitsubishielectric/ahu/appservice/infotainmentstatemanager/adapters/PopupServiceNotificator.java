/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.POPUP_CANCEL_FAILED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.POPUP_SHOW_FAILED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PSN_CANCEL_POPUP_NOT_DISPLAYING;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PSN_ON_LIST_VIEW_GET_VIEW;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PSN_ON_SEEK_BAR_PROGRESS_CHANGED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PSN_ON_STATE_CHANGED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PSN_ON_STATE_CHANGED_CANCEL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PSN_POPUP_MANAGER_CANCEL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PSN_POPUP_MANAGER_CANCEL_RETURN;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PSN_POPUP_MANAGER_SHOW_RETURN;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PSN_SHOW_RETURN_EXISTING_NUMBER;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PSN_STACK_OVERFLOW_ERROR;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PSN_STARTUP_RESTRICTION_ACTIVE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logThrowable;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.Const.EMERGENCY_POPUP_SHOW_PRIORITY;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.Const.INVALID_POPUP_RECEIPT_NUMBER;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.Const.SPLASH_POPUP_SHOW_PRIORITY;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.Const.STARTUP_POPUP_SHOW_PRIORITY;

import android.content.Context;
import android.os.RemoteException;
import android.widget.RemoteViews;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.R;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.processor.IInfotainmentStateProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.startuppopuprestriction.IPopupRestrictionControlListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public class PopupServiceNotificator
        implements IInfotainmentStateProcessorListener, IPopupRestrictionControlListener {
    enum EPopupStatus {
        REQUESTED,
        DISPLAYING,
        PENDING_CANCELLATION
    }

    private final Map<Integer, EPopupStatus> mPopups = new ConcurrentHashMap<>();
    private final Object mLock = new Object();

    private final ExtPopupNotificationListener mExtPopupNotificationListener =
            new ExtPopupNotificationListener() {
                @Override
                public PopupListItemViewInfo onListViewGetView(
                        int position, int receiptNumber, int resourceId) {
                    MLog.i(
                            ISM_FUNCTION_ID,
                            PSN_ON_LIST_VIEW_GET_VIEW,
                            position,
                            receiptNumber,
                            resourceId);
                    return null;
                }

                @Override
                public void onSeekBarProgressChanged(
                        int progress, int receiptNumber, int resourceId) {
                    MLog.i(
                            ISM_FUNCTION_ID,
                            PSN_ON_SEEK_BAR_PROGRESS_CHANGED,
                            progress,
                            receiptNumber,
                            resourceId);
                }

                @Override
                public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
                    MLog.i(
                            ISM_FUNCTION_ID,
                            PSN_ON_STATE_CHANGED,
                            displayStatus,
                            extInfo,
                            receiptNumber);

                    EPopupStatus status;
                    synchronized (mLock) {
                        status = mPopups.get(receiptNumber);
                        if (status != EPopupStatus.PENDING_CANCELLATION) {
                            mPopups.put(receiptNumber, EPopupStatus.DISPLAYING);
                        }
                    }

                    if (status == EPopupStatus.PENDING_CANCELLATION) {
                        MLog.i(ISM_FUNCTION_ID, PSN_ON_STATE_CHANGED_CANCEL);
                        cancelPopup(receiptNumber);
                    }
                }
            };

    private final ExtPopupReqInfo mRestrictionPopupReqInfo = new ExtPopupReqInfo();

    private final PopupManager mPopupManager;
    private volatile int mRestrictionPopupReceiptNumber = INVALID_POPUP_RECEIPT_NUMBER;
    private boolean mStartupPopupRestriction;

    public PopupServiceNotificator(Context context, PopupManager popupManager) {
        mPopupManager =
                Objects.requireNonNull(
                        popupManager,
                        "ISM.PopupServiceNotificator: " + "PopupManager should be not null.");

        RemoteViews remoteViews =
                new RemoteViews(context.getPackageName(), R.layout.popup_restrict_layout);

        mRestrictionPopupReqInfo.setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN);
        mRestrictionPopupReqInfo.setDisplayTime(PopupConstants.DISPLAY_TIME_MIN);
        mRestrictionPopupReqInfo.setUserOperation(false);
        mRestrictionPopupReqInfo.setContent(remoteViews);
    }

    @Override
    public synchronized void onPopupRestrictionStatusChanged(boolean status) {
        if (status) {
            mRestrictionPopupReqInfo.setShowPriority(STARTUP_POPUP_SHOW_PRIORITY);
        }
        mStartupPopupRestriction = status;
        setRestriction(status);
    }

    @Override
    public synchronized void onStateChanged(EISState state) {
        if (mStartupPopupRestriction) {
            MLog.i(ISM_FUNCTION_ID, PSN_STARTUP_RESTRICTION_ACTIVE);
            return;
        }
        switch (state) {
            case CameraRear:
                mRestrictionPopupReqInfo.setShowPriority(PopupConstants.SHOW_PRIORITY_MAX);
                setRestriction(true);
                break;
            case Splash:
                mRestrictionPopupReqInfo.setShowPriority(SPLASH_POPUP_SHOW_PRIORITY);
                setRestriction(true);
                break;
            case Emergency:
                mRestrictionPopupReqInfo.setShowPriority(EMERGENCY_POPUP_SHOW_PRIORITY);
                setRestriction(true);
                break;
            case VcpuUpdate: // fallthrough
            case OtaLock:
            case MMI_OFF:
            case LoadShed:
            case Abnormal:
            case ScreenOff:
            case AntiTheft:
            case Default:
                setRestriction(false);
                break;
            default:
                throw new IllegalStateException(
                        "ISM. PopupServiceNotificator.onStateChanged(): "
                                + "Unexpected value: "
                                + state);
        }
    }

    private void setRestriction(boolean enableRestriction) {
        cancelPreviousPopup();

        if (enableRestriction) {
            enableNewPopup();
        }
    }

    private void cancelPreviousPopup() {
        if (mRestrictionPopupReceiptNumber == INVALID_POPUP_RECEIPT_NUMBER) {
            return;
        }

        int tempReceiptNumber = mRestrictionPopupReceiptNumber;
        mRestrictionPopupReceiptNumber = INVALID_POPUP_RECEIPT_NUMBER;

        EPopupStatus popupStatus;

        synchronized (mLock) {
            popupStatus = mPopups.get(tempReceiptNumber);
            if (popupStatus != EPopupStatus.DISPLAYING) {
                MLog.i(
                        ISM_FUNCTION_ID,
                        PSN_CANCEL_POPUP_NOT_DISPLAYING,
                        tempReceiptNumber,
                        popupStatus != null ? popupStatus.toString() : "null");
                mPopups.put(tempReceiptNumber, EPopupStatus.PENDING_CANCELLATION);
            }
        }

        if (popupStatus == EPopupStatus.DISPLAYING) {
            MLog.i(ISM_FUNCTION_ID, PSN_POPUP_MANAGER_CANCEL);
            cancelPopup(tempReceiptNumber);
        }
    }

    private void cancelPopup(int receiptNumber) {
        try {
            final boolean requestResult = mPopupManager.cancel(receiptNumber, false);

            if (requestResult) {
                mPopups.remove(receiptNumber);
            }

            MLog.i(
                    ISM_FUNCTION_ID,
                    PSN_POPUP_MANAGER_CANCEL_RETURN,
                    receiptNumber,
                    requestResult ? "TRUE" : "FALSE");
        } catch (RemoteException e) {
            logException(POPUP_CANCEL_FAILED, e);
        }
    }

    private void enableNewPopup() {
        try {
            mRestrictionPopupReceiptNumber =
                    mPopupManager.show(mRestrictionPopupReqInfo, mExtPopupNotificationListener);

            final EPopupStatus status =
                    mPopups.putIfAbsent(mRestrictionPopupReceiptNumber, EPopupStatus.REQUESTED);
            if (status != null) {
                MLog.i(
                        ISM_FUNCTION_ID,
                        PSN_SHOW_RETURN_EXISTING_NUMBER,
                        mRestrictionPopupReceiptNumber);
            } else {
                MLog.i(
                        ISM_FUNCTION_ID,
                        PSN_POPUP_MANAGER_SHOW_RETURN,
                        mRestrictionPopupReceiptNumber);
            }
        } catch (RemoteException e) {
            logException(POPUP_SHOW_FAILED, e);
        } catch (Throwable e) {
            logThrowable(PSN_STACK_OVERFLOW_ERROR, e);
        }
    }
}
