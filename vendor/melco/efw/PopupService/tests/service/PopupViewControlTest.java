/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.popupservice;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;

import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.ViewGroup;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import com.mitsubishielectric.ahu.efw.lib.popupservice.BaseExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.LogConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.popupservice.utils.Logger;

import java.util.List;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;

public final class PopupViewControlTest {

    private PopupViewControl control = null;
    Context context = null;

    @BeforeEach
    void init() {
        context = new ContextWrapper();
        control = new PopupViewControl(context);
    }

    @Test
    void UT_001_updateDisplay() {
        PopupStateManager stateManager = new PopupStateManager(context);
        PopupNotificator notificator = new PopupNotificator();
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();

        PopupInfo info = new PopupInfo(0, reqInfo, listener, 0);
        ContextWrapper.TEST_getApplicationContext_ret = context;
        ContextWrapper.TEST_getSystemService = new WindowManager() {
            public void removeView(View view) {

            }
            public void addView(View view, ViewGroup.LayoutParams params) {

            }
            public void updateViewLayout(View view, ViewGroup.LayoutParams params) {

            }
        };

        control.setUp(stateManager, notificator);
        stateManager.push(info);

        control.tearDown();
    }

    @Test
    void UT_002_updateView() {
        PopupStateManager stateManager = new PopupStateManager(context);
        PopupNotificator notificator = new PopupNotificator();
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();

        reqInfo.setDisplayTime(5);
        reqInfo.setMinimumDisplayTime(4);
        PopupInfo info = new PopupInfo(0, reqInfo, listener, 0);
        info.setRemainTime(1);

        ContextWrapper.TEST_getApplicationContext_ret = context;
        ContextWrapper.TEST_getSystemService = new WindowManager() {
            public void removeView(View view) {

            }
            public void addView(View view, ViewGroup.LayoutParams params) {

            }
            public void updateViewLayout(View view, ViewGroup.LayoutParams params) {

            }
        };

        control.setUp(stateManager, notificator);
        info.setRestartTimer(true);
        stateManager.push(info);
        info.setRestartTimer(true);
        stateManager.update(0, info);

        Point position = new Point(0, 0);
        reqInfo.setDisplayPosition(position);
        info = new PopupInfo(0, reqInfo, listener, 0);
        info.setRemainTime(1);
        stateManager.push(info);
        info.setRestartTimer(true);

        stateManager.update(0, info);
    }

    @Test
    void UT_003_popupListener() {
        PopupStateManager stateManager = new PopupStateManager(context);
        PopupNotificator notificator = new PopupNotificator();
        notificator.setUp(stateManager);
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();

        control.setUp(stateManager, notificator);
        PopupInfo info = new PopupInfo(0, reqInfo, listener, 0);
        stateManager.push(info);
        stateManager.push(info);
        stateManager.push(info);

        try {
            Field mPopupListenerImplField = control.getClass().
                getDeclaredField("mPopupListenerImpl");
            mPopupListenerImplField.setAccessible(true);
            ExtPopup.PopupListener mPopupListenerImpl =
                (ExtPopup.PopupListener)mPopupListenerImplField.get(control);

            mPopupListenerImpl.onTimeout(info.getReceiptNumber());
            mPopupListenerImpl.onMinDispTimeout();
            mPopupListenerImpl.onLayout(0, 0, 0, 0);

            stateManager.push(info);
            stateManager.push(info);
            stateManager.push(info);
            mPopupListenerImpl.onTouchOutside();
            mPopupListenerImpl.onTimeout(-1);
            mPopupListenerImpl.onLayout(0, 0, 0, 0);
            mPopupListenerImpl.onTouchOutside();

            mPopupListenerImpl.onTotalLayout(0, 0, 0, 0);
            info.setWindowBackground(PopupConstants.WINDOW_BACKGROUND_TRANSPARENT);
            stateManager.push(info);
            mPopupListenerImpl.onTotalLayout(0, 0, 0, 0);

            mPopupListenerImpl.setWindowBackground(0);

            Method localeChangeViewMethod = control.getClass().
                getDeclaredMethod("localeChangeView", null);
            localeChangeViewMethod.setAccessible(true);

            RemoteViews.TEST_apply_ret = new View();

            control.localeChangeView();
        } catch (IllegalAccessException | NoSuchFieldException |
                NoSuchMethodException e) {

        }
    }
}