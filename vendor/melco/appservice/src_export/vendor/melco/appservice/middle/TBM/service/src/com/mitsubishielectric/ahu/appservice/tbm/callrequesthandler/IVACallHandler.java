/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.IVACH_TERM_CALL_ERROR;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.IVACH_MAKE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.IVACH_START;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.IVACH_CANCEL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.IVACH_TERMINATE;

/**
 * This class implements processing of IVA Call Action request messages.
 */
public final class IVACallHandler implements IIVACallHandler, ICallStateProcessorListener {
    private final IIVACallMaker mIVACallMaker;
    private final IIVACallStarter mIVACallStarter;
    private final IIVACallCanceler mIVACallCanceler;
    private final IIVACallTerminator mIVACallTerminator;
    private boolean mIsCallInitialized;

    public IVACallHandler(IIVACallMaker ivaCallMaker,
                             IIVACallStarter ivaCallStarter,
                             IIVACallCanceler ivaCallCanceler,
                             IIVACallTerminator ivaCallTerminator) {
        mIVACallMaker = Objects.requireNonNull(ivaCallMaker, "TBM. IVACallHandler. "
                + "IIVACallMaker is null");
        mIVACallStarter = Objects.requireNonNull(ivaCallStarter, "TBM. IVACallHandler. "
                + "IIVACallStarter is null");
        mIVACallCanceler = Objects.requireNonNull(ivaCallCanceler, "TBM. IVACallHandler. "
                + "IIVACallCanceler is null");
        mIVACallTerminator = Objects.requireNonNull(ivaCallTerminator, "TBM. IVACallHandler. "
                + "IIVACallTerminator is null");
    }

    @Override
    public synchronized boolean makeIVACall() {
        MLog.i(TBM_FUNCTION_ID, IVACH_MAKE);
        return mIVACallMaker.makeIVACall();
    }

    @Override
    public synchronized boolean startIVACall() {
        MLog.i(TBM_FUNCTION_ID, IVACH_START);

        return mIVACallStarter.startIVACall();
    }

    @Override
    public synchronized boolean cancelIVACall() {
        MLog.i(TBM_FUNCTION_ID, IVACH_CANCEL);

        return mIVACallCanceler.cancelIVACall();
    }

    @Override
    public synchronized boolean terminateIVACall() {
        MLog.i(TBM_FUNCTION_ID, IVACH_TERMINATE);

        if (!mIsCallInitialized) {
            MLog.w(TBM_FUNCTION_ID, IVACH_TERM_CALL_ERROR);
            return false;
        }

        return mIVACallTerminator.terminateIVACall();
    }

    @Override
    public void onCallStateChanged(ECallType callType, ECallStatus callstate) {
        if (callType == ECallType.TYPE_CALL_IVA) {
            switch (callstate) {
                case STATE_CALL_LOADING:    // fallthrough
                case STATE_CALL_DIALING:
                    mIsCallInitialized = true;
                    break;
                case STATE_CALL_IDLE:
                    mIsCallInitialized = false;
                    break;
                default:
                    break;
            }
        }
        if (callType == ECallType.TYPE_CALL_NO_CALL && callstate == ECallStatus.STATE_CALL_IDLE) {
            mIsCallInitialized = false;
        }
    }
}
