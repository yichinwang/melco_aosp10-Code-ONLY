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
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.RemoteException;
import android.graphics.Point;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import com.mitsubishielectric.ahu.efw.lib.popupservice.BaseExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.LogConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.popupservice.utils.Logger;

import java.util.HashSet;
import java.util.ArrayList;
import java.util.List;

import java.lang.reflect.Method;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

public final class PopupDisplayJudgeTest {

    private PopupDisplayJudge court = null;

    @Test
    void UT_001_createAndSetupAndStartAndStop() {
        Context context = new ContextWrapper();
        court = new PopupDisplayJudge(context);

        PopupStateManager stateManager = new PopupStateManager(context);
        court.setUp(stateManager);

        court.start();
        court.stop();
    }

    @BeforeEach
    void init() {
        Context context = new ContextWrapper();
        court = new PopupDisplayJudge(context);

        PopupStateManager stateManager = new PopupStateManager(context);
        court.setUp(stateManager);

        court.start();
    }

    @Test
    void UT_002_show() {
        BaseExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();
        court.show(0, reqInfo, listener, 0);
    }

    @Test
    void UT_003_show2() {
        BaseExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();

        Context context = new ContextWrapper();
        PopupStateManager stateManager = new PopupStateManager(context);

        PopupInfo info = new PopupInfo(0, reqInfo, listener, 0);
        for (int i = 0; i <= Configuration.POPUP_STACK_MAX; ++i) {
          stateManager.push(info);
        }
        court.setUp(stateManager);

        court.show(0, reqInfo, listener, 0);
    }

    @Test
    void UT_004_judgeShow() {
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();

        Context context = new ContextWrapper();
        PopupStateManager stateManager = new PopupStateManager(context);

        PopupInfo info = new PopupInfo(0, reqInfo, listener, 0);
        stateManager.push(info);

        ExtPopupReqInfo reqInfo2 = new ExtPopupReqInfo();
        reqInfo2.setShowPriority(5);
        PopupInfo info2 = new PopupInfo(0, reqInfo2, listener, 0);
        stateManager.push(info2);

        court.setUp(stateManager);

        court.show(0, reqInfo, listener, 0);
    }

    @Test
    void UT_005_judgeSho2() {
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();

        Context context = new ContextWrapper();
        PopupStateManager stateManager = new PopupStateManager(context);

        PopupInfo info = new PopupInfo(0, reqInfo, listener, 0);
        stateManager.push(info);

        court.setUp(stateManager);

        court.show(0, reqInfo, listener, 0);
    }

    @Test
    void UT_006_postCancel() {
        court.postCancel(0, false);
    }

    @Test
    void UT_007_cancel() {
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();

        Context context = new ContextWrapper();
        PopupStateManager stateManager = new PopupStateManager(context);

        PopupInfo info = new PopupInfo(0, reqInfo, listener, 0);
        stateManager.push(info);
        stateManager.push(info);

        court.setUp(stateManager);
        court.cancel(0, false);
    }

    @Test
    void UT_008_cancelNeedReplayTrue() {
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();

        Context context = new ContextWrapper();
        PopupStateManager stateManager = new PopupStateManager(context);

        PopupInfo info = new PopupInfo(0, reqInfo, listener, 0);
        stateManager.push(info);
        stateManager.push(info);

        court.setUp(stateManager);
        court.cancel(0, true);
    }

    @Test
    void UT_009_cancelUid() {
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();

        Context context = new ContextWrapper();
        PopupStateManager stateManager = new PopupStateManager(context);

        PopupInfo info = new PopupInfo(0, reqInfo, listener, 0);
        stateManager.push(info);
        stateManager.push(info);
        stateManager.push(info);

        court.setUp(stateManager);
        court.cancel(0);
        //court.cancel(0);
    }

    @Test
    void UT_010_postUpdate() {
        ExtPopupUpdateInfo updateInfo = new ExtPopupUpdateInfo();
        court.postUpdate(0, updateInfo);
    }

    @Test
    void UT_011_update() {
        ExtPopupUpdateInfo updateInfo = new ExtPopupUpdateInfo();
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();

        Context context = new ContextWrapper();
        PopupStateManager stateManager = new PopupStateManager(context);

        PopupInfo info = new PopupInfo(0, reqInfo, listener, 0);
        stateManager.push(info);
        stateManager.push(info);
        stateManager.push(info);
        court.setUp(stateManager);

        court.update(0, updateInfo);

        updateInfo.setOperationEnabled(true);
        court.update(0, updateInfo);

        int enabledParts[] = { 1, 2, 3 };
        updateInfo.setOperationEnabledParts(enabledParts);
        court.update(0, updateInfo);

        Point point = new Point();
        updateInfo.setDisplayPosition(point);
        court.update(0, updateInfo);

        Bundle progress = new Bundle();
        updateInfo.setProgress(progress);
        court.update(0, updateInfo);
    }

    @Test
    void UT_012_updateString() {
        ExtPopupUpdateInfo updateInfo = new ExtPopupUpdateInfo();
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();

        Context context = new ContextWrapper();
        PopupStateManager stateManager = new PopupStateManager(context);

        PopupInfo info = new PopupInfo(0, reqInfo, listener, 0);
        stateManager.push(info);
        stateManager.push(info);
        stateManager.push(info);
        court.setUp(stateManager);

        court.update(0, updateInfo);
    }

    @Test
    void UT_013_updateString2() {
        ExtPopupUpdateInfo updateInfo = new ExtPopupUpdateInfo();
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        Bundle displayStrings = new Bundle();

        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();

        Context context = new ContextWrapper();
        PopupStateManager stateManager = new PopupStateManager(context);

        PopupInfo info = new PopupInfo(0, reqInfo, listener, 0);
        stateManager.push(info);
        stateManager.push(info);
        stateManager.push(info);
        court.setUp(stateManager);

        updateInfo.setDisplayStrings(displayStrings);

        court.update(0, updateInfo);
    }

    @Test
    void UT_014_updateString3() {
        ExtPopupUpdateInfo updateInfo = new ExtPopupUpdateInfo();
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        Bundle displayStrings = new Bundle();

        reqInfo.setDisplayStrings(displayStrings);
        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();

        Context context = new ContextWrapper();
        PopupStateManager stateManager = new PopupStateManager(context);

        PopupInfo info = new PopupInfo(0, reqInfo, listener, 0);
        stateManager.push(info);
        stateManager.push(info);
        stateManager.push(info);
        court.setUp(stateManager);

        HashSet<String> set = new HashSet();
        set.add("setString1");
        set.add("setString2");
        displayStrings.setKeySet(set);
        updateInfo.setDisplayStrings(displayStrings);

        court.update(0, updateInfo);
    }

    @Test
    void UT_015_judgeWhenBeforeWins() {
        List<PopupInfo> list = new ArrayList();
        BaseExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        BaseExtPopupReqInfo reqInfo2 = new ExtPopupReqInfo();
        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();

        try {
            Method setRemovalTypeMethod = reqInfo.getClass().
                getDeclaredMethod("setRemovalType", int.class);
            setRemovalTypeMethod.setAccessible(true);
            setRemovalTypeMethod.invoke(reqInfo, PopupConstants.REMOVAL_TYPE_REMAIN);
        } catch (NoSuchMethodException | IllegalAccessException |
              InvocationTargetException e) {

        }

        PopupInfo info = new PopupInfo(0, reqInfo, listener, 0);
        list.add(info);

        try {
            Method judgeWhenBeforeWinsMethod = court.getClass().
                getDeclaredMethod("judgeWhenBeforeWins", BaseExtPopupReqInfo.class,
                PopupDisplayJudge.JudgeShowResult.class, int.class, List.class);
            judgeWhenBeforeWinsMethod.setAccessible(true);
            Constructor resultConstructor =
                PopupDisplayJudge.JudgeShowResult.class.getDeclaredConstructor();
            PopupDisplayJudge.JudgeShowResult result =
                (PopupDisplayJudge.JudgeShowResult)resultConstructor.newInstance();

            judgeWhenBeforeWinsMethod.invoke(court, reqInfo, result, 0, list);

            ((ExtPopupReqInfo)reqInfo2).setShowPriority(5);
            judgeWhenBeforeWinsMethod.invoke(court, reqInfo2, result, 0, list);
        } catch (NoSuchMethodException | IllegalAccessException |
              InvocationTargetException | InstantiationException e) {

        }
    }

    @Test
    void UT_016_judgeWhenAfterWinsAndApplyMinimumDisplayTime() {
        List<PopupInfo> list = new ArrayList();
        BaseExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        BaseExtPopupReqInfo reqInfo2 = new ExtPopupReqInfo();

        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();
        PopupInfo info = new PopupInfo(0, reqInfo, listener, 0);
        list.add(info);

        try {
            Method method = court.getClass().
                getDeclaredMethod("judgeWhenAfterWinsAndApplyMinimumDisplayTime",
                BaseExtPopupReqInfo.class, PopupDisplayJudge.JudgeShowResult.class,
                int.class, List.class);

            method.setAccessible(true);
            Constructor resultConstructor =
                PopupDisplayJudge.JudgeShowResult.class.getDeclaredConstructor();
            PopupDisplayJudge.JudgeShowResult result =
                (PopupDisplayJudge.JudgeShowResult)resultConstructor.newInstance();

            method.invoke(court, reqInfo, result, 0, list);

            info.getPopupReqInfo().setMinimumDisplayTime(1);
            list.add(info);
            method.invoke(court, reqInfo, result, 0, list);

            info.setMinimumDisplayTimePassed(true);
            info.getPopupReqInfo().setMinimumDisplayTime(1);
            list.add(info);
            method.invoke(court, reqInfo, result, 0, list);

            ((ExtPopupReqInfo)reqInfo2).setShowPriority(5);
            method.invoke(court, reqInfo2, result, 1, list);

            ((ExtPopupReqInfo)reqInfo2).setShowPriority(0);
            method.invoke(court, reqInfo2, result, 0, list);
        } catch (NoSuchMethodException | IllegalAccessException |
              InvocationTargetException | InstantiationException e) {

        }
    }
}