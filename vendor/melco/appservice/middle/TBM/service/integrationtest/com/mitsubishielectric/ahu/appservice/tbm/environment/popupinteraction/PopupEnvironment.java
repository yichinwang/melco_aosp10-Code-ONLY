/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.environment.popupinteraction;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;

import android.content.BroadcastReceiver;
import android.content.IntentFilter;
import android.os.RemoteException;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallErrorStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.tbm.environment.TbmEnvironment;
import com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.DisabledIconClickHandler;
import com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.SequenceNumberGenerator;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;

import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@PrepareForTest(RemoteViews.class)
public abstract class PopupEnvironment extends TbmEnvironment {

    protected static final String TBM_POPUP_INTENT_ACTION_SOS_FAIL_STS_POPUP =
            "closeIntentTbmPopupSosFail";
    protected static final String TBM_POPUP_INTENT_ACTION_EXTRA = "tbmPopupSequenceNumber";
    private static final int GENERATOR_START = 0;

    private final SequenceNumberGenerator mGenerator = new SequenceNumberGenerator(GENERATOR_START);
    private final List<ISystemStateListener> mStateListeners = new ArrayList<>();
    protected final Map<ExtPopupReqInfo, Integer> mPopupInfoMap = new HashMap<>();

    protected ExtPopupReqInfo mPopupReqInfo;
    protected ExtPopupNotificationListener mPopupNotificationListener;

    protected DisabledIconClickHandler mDisabledIconClickHandler;
    protected BroadcastReceiver mTbmPopupActionReceiver;

    @Override
    public void setExternalInteractions() throws Exception {
        notifyAppStartWithDelay(100);

        setUpNotificationHandler();

        Mockito.doAnswer(invocation -> {
            ISystemStateListener systemStateListener = invocation.getArgument(0);
            mStateListeners.add(systemStateListener);
            return null;
        }).when(mIsmService).subscribeSystemState(any(ISystemStateListener.class));

        Mockito.doAnswer(invocation -> {
            int popupId = mGenerator.getNextValue();
            mPopupReqInfo = invocation.getArgument(0);
            mPopupInfoMap.put(mPopupReqInfo, popupId);
            mPopupNotificationListener = invocation.getArgument(1);
            return popupId;
        }).when(mPopupManager).show(any(), any());

        Mockito.doAnswer(invocation -> {
            mPopupInfoMap.remove(mPopupReqInfo);
            mPopupReqInfo = null;
            return true;
        }).when(mPopupManager).cancel(anyInt(), anyBoolean());

        Mockito.doAnswer(invocation -> {
            BroadcastReceiver receiver = invocation.getArgument(0);
            if (receiver instanceof DisabledIconClickHandler) {
                mDisabledIconClickHandler = (DisabledIconClickHandler) receiver;
            } else {
                mTbmPopupActionReceiver = receiver;
            }
            return null;
        }).when(mContext).registerReceiver(any(BroadcastReceiver.class), any(IntentFilter.class));
    }

    public void notifySystemState(ESystemState systemState) throws RemoteException {
        for (ISystemStateListener listener : mStateListeners) {
            listener.onSystemStateChange(systemState);
        }
    }

    public void setIsmECallErrorStatus(EECallErrorStatus errorStatus) throws RemoteException {
        Mockito.when(mIsmService.getECallErrorStatus()).thenReturn(errorStatus);
    }

    protected void resetPopupCounter() {
        mGenerator.reset();
    }

    protected void setUpRemoteViews() throws Exception {
        PowerMockito.mockStatic(RemoteViews.class);
        PowerMockito.whenNew(RemoteViews.class).withAnyArguments()
                .thenAnswer(invocation -> Mockito.mock(RemoteViews.class));
    }
}
