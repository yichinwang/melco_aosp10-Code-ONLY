/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.popupservice;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;

import android.graphics.Rect;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.content.Context;
import android.content.ContextWrapper;
import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupObserver;
import com.mitsubishielectric.ahu.efw.lib.popupservice.LogConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupSeekBar;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupStatus;
import com.mitsubishielectric.ahu.efw.popupservice.utils.Logger;

import java.util.List;

import java.lang.reflect.Method;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

public final class PopupNotificatorTest {

    private PopupNotificator notificator;
    private PopupStateManager stateManager;

    IPopupObserver observer = new IPopupObserver() {
        public void onChange(PopupStatus popupStatus) throws RemoteException {

        }

        public IBinder asBinder() {
            return null;
        }
    };

    @Test
    void UT_001_addObserver() {

        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();

        PopupInfo info = new PopupInfo(0, reqInfo, listener, 0);
        Rect rect = new Rect(0, 0, 0, 0);
        info.setRect(rect);
        stateManager.push(info);

        try {
            notificator.addObserver(observer);
        } catch (RemoteException e) {

        }
    }

    @Test
    void UT_002_notifyObservers() {

        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();

        PopupInfo info = new PopupInfo(0, reqInfo, listener, 0);
        Rect rect = new Rect(0, 0, 0, 0);
        info.setRect(rect);
        stateManager.push(info);

        notificator.getStackInfo();

        try {
            notificator.addObserver(observer);
        } catch (RemoteException e) {

        }

        PopupStatus status = new PopupStatus(0, rect, rect, 0, false);
        try {
            Method notifyObserversMethod = notificator.getClass().
                getDeclaredMethod("notifyObservers", PopupStatus.class);
            notifyObserversMethod.setAccessible(true);
            notifyObserversMethod.invoke(notificator, status);
        } catch (NoSuchMethodException | IllegalAccessException |
              InvocationTargetException e) {

        }
    }

    @BeforeEach
    void init() {
        notificator = new PopupNotificator();
        Context context = new ContextWrapper();

        stateManager = new PopupStateManager(context);
        notificator.setUp(stateManager);
    }
}