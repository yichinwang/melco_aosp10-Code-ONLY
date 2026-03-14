/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.logdogservice;

import static org.junit.Assert.*;
import static org.powermock.api.mockito.PowerMockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.method;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Binder;
import android.os.Bundle;
import android.os.DropBoxManager;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.os.SystemProperties;
import android.util.SparseArray;

import com.mitsubishielectric.ahu.efw.logdogservice.LogdogServiceController;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.ILogdogNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.ILogdogFileCollectionNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.ILogdogDiagNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogFileCollectionThread;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogFileCollectionStateList;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;

import java.util.List;
import java.util.ArrayList;

/**
 * Tests for LogdogServiceController class
 *
 * @author Dmytro Levytskyi
 * @created 24.11.2020
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogdogServiceController.class, LogdogCyclic.class, SystemProperties.class})
@SuppressStaticInitializationFor(
        "com.mitsubishielectric.ahu.efw.logdogservice.LogdogServiceController")
public class LogdogServiceControllerTest {

    private static final String NATIVE_INIT_NATIVE_SERVICE_METHOD_NAME = "nativeInitNativeService";
    private static final String NATIVE_REQUEST_BACKUP_METHOD_NAME = "nativeRequestBackup";
    private static final String NATIVE_REQUEST_SCREENSHOT_METHOD_NAME = "nativeRequestScreenshot";
    private static final String NATIVE_START_WATCHING_DAEMON_STATE_METHOD_NAME =
            "nativeStartWatchingDaemonState";
    private static final String NATIVE_NOTIFY_PIN_RULESET_RESULT_METHOD_NAME =
            "nativeNotifyPinRulesetResult";

    private static final String FILE_COLLECTION_STATE_LIST_FIELD_NAME = "mFileCollectionStateList";
    private static final String BACKUP_ID_FIELD_NAME = "mBackupid";
    private static final String CLIENT_ID_FIELD_NAME = "mClientID";
    private static final String FILE_COLLECTION_LISTENERS_FIELD_NAME = "mFileCollectionListeners";
    private static final String FILE_COLLECTION_THREAD_LIST_FIELD_NAME =
            "mFileCollectionThreadList";

    private static final int TIMEOUT_FOR_NOTIFY_LOGGING_COMPLETE_MS = 10;

    @Mock private LogdogFileCollectionStateList mLogdogFileCollectionStateListMock;
    @Mock private SparseArray<LogdogFileCollectionThread> mSparseArrayMock;
    @Mock private LogdogFileCollectionThread mLogdogFileCollectionThreadMock;
    @Mock private LogdogCyclic mLogdogCyclicMock;
    @Mock private LogdogCyclicData mLogdogCyclicDataMock;
    @Mock private RemoteCallbackList mRemoteCallbackListMock;
    @Mock private ILogdogFileCollectionNotificationListener
            mILogdogFileCollectionNotificationListenerMock;

    private static Method findRequestedMethod(String name) {
        final Method[] methods = LogdogServiceController.class.getDeclaredMethods();

        for (Method method : methods) {
            if (method.getName().equals(name)) {
                return method;
            }
        }
        return null;
    }

    @BeforeClass
    public static void init() {
        suppress(method(LogdogServiceController.class, NATIVE_INIT_NATIVE_SERVICE_METHOD_NAME));
        suppress(method(LogdogServiceController.class,
                NATIVE_START_WATCHING_DAEMON_STATE_METHOD_NAME));
        LogdogServiceController controller = LogdogServiceController.getInstance();
        controller.initLogdogServiceController(new Context());
    }

    @Test
    public void UT_001_test_setListener() throws Exception {
        mockStatic(LogdogServiceController.class);
        LogdogServiceController controllerMock = mock(LogdogServiceController.class);
        doCallRealMethod().when(controllerMock).setListener(Mockito.any());

        when(controllerMock, NATIVE_INIT_NATIVE_SERVICE_METHOD_NAME,
                Mockito.anyBoolean(), Mockito.anyBoolean()).thenReturn(0);

        RemoteCallbackList<ILogdogNotificationListener> listener = new RemoteCallbackList<>();
        controllerMock.setListener(null);
        controllerMock.setListener(listener);
    }

    @Test
    public void UT_002_test_setDiagListener() throws Exception {
        mockStatic(LogdogServiceController.class);
        LogdogServiceController controllerMock = mock(LogdogServiceController.class);
        doCallRealMethod().when(controllerMock).
                setDiagListener(Mockito.any(RemoteCallbackList.class));

        when(controllerMock, NATIVE_INIT_NATIVE_SERVICE_METHOD_NAME,
                Mockito.anyBoolean(), Mockito.anyBoolean()).thenReturn(0);

        RemoteCallbackList<ILogdogDiagNotificationListener> listener = new RemoteCallbackList<>();
        controllerMock.setDiagListener(null);
        controllerMock.setDiagListener(listener);
    }

    @Test
    public void UT_003_test_requestBackup() throws Exception {
        mockStatic(LogdogServiceController.class);
        LogdogServiceController controllerMock = mock(LogdogServiceController.class);
        doCallRealMethod().when(controllerMock).requestBackup(Mockito.anyInt());

        when(controllerMock, NATIVE_REQUEST_BACKUP_METHOD_NAME, Mockito.anyInt(), Mockito.anyInt(),
                Mockito.anyInt(), Mockito.anyBoolean(), Mockito.anyString()).thenReturn(-42);
        when(controllerMock, NATIVE_REQUEST_BACKUP_METHOD_NAME, Mockito.anyInt(), Mockito.eq(1),
                Mockito.anyInt(), Mockito.anyBoolean(), Mockito.anyString()).thenReturn(0);

        controllerMock.requestBackup(1);
        controllerMock.requestBackup(5);
    }

    @Test
    public void UT_004_test_requestScreenshot() throws Exception {
        mockStatic(LogdogServiceController.class);
        LogdogServiceController controllerMock = mock(LogdogServiceController.class);
        doCallRealMethod().when(controllerMock).requestScreenshot(Mockito.anyInt());

        when(controllerMock, NATIVE_REQUEST_SCREENSHOT_METHOD_NAME,
                Mockito.anyInt()).thenReturn(-42);
        when(controllerMock, NATIVE_REQUEST_SCREENSHOT_METHOD_NAME,
                Mockito.eq(1)).thenReturn(0);

        controllerMock.requestScreenshot(1);
        controllerMock.requestScreenshot(5);
    }

    @Test
    public void UT_005_test_notifyTimeUpdate() throws Exception {
        mockStatic(LogdogServiceController.class);
        LogdogServiceController controllerMock = mock(LogdogServiceController.class);
        doCallRealMethod().when(controllerMock).notifyTimeUpdate();

        when(controllerMock, "nativeNotifyTimeUpdate").thenReturn(-42).thenReturn(0);

        controllerMock.notifyTimeUpdate();
        controllerMock.notifyTimeUpdate();
    }

    @Test
    public void UT_006_test_notifyPinRulesetResult() throws Exception {
        mockStatic(LogdogServiceController.class);
        LogdogServiceController controllerMock = mock(LogdogServiceController.class);
        doCallRealMethod().when(controllerMock).
                notifyPinRulesetResult(Mockito.anyBoolean(), Mockito.anyBoolean());

        when(controllerMock, NATIVE_NOTIFY_PIN_RULESET_RESULT_METHOD_NAME,
                Mockito.anyBoolean(), Mockito.anyBoolean()).thenReturn(0);
        when(controllerMock, NATIVE_NOTIFY_PIN_RULESET_RESULT_METHOD_NAME,
                Mockito.anyBoolean(), Mockito.eq(true)).thenReturn(-42);

        controllerMock.notifyPinRulesetResult(true, true);
        controllerMock.notifyPinRulesetResult(true, false);
    }

    @Test
    public void UT_007_test_requestSnapshotLog() throws Exception {
        mockStatic(LogdogServiceController.class);
        LogdogServiceController controllerMock = mock(LogdogServiceController.class);
        doCallRealMethod().when(controllerMock).requestSnapshotLog(
            Mockito.anyInt(), Mockito.anyInt(), Mockito.anyBoolean(), Mockito.anyString());

        when(controllerMock, NATIVE_REQUEST_BACKUP_METHOD_NAME, Mockito.anyInt(), Mockito.anyInt(),
                Mockito.anyInt(), Mockito.anyBoolean(), Mockito.anyString()).thenReturn(-42);
        when(controllerMock, NATIVE_REQUEST_BACKUP_METHOD_NAME, Mockito.eq(5), Mockito.anyInt(),
                Mockito.anyInt(), Mockito.anyBoolean(), Mockito.anyString()).thenReturn(0);

        controllerMock.requestSnapshotLog(1, 1, true, "");
        controllerMock.requestSnapshotLog(1, 2, true, "");
        controllerMock.requestSnapshotLog(5, 2, true, "");
    }

    @Test
    public void UT_008_test_requestScreenCapture() throws Exception {
        mockStatic(LogdogServiceController.class);
        LogdogServiceController controllerMock = mock(LogdogServiceController.class);
        doCallRealMethod().when(controllerMock).requestScreenCapture(Mockito.anyInt());

        when(controllerMock, NATIVE_REQUEST_SCREENSHOT_METHOD_NAME,
                Mockito.anyInt()).thenReturn(-42);
        when(controllerMock, NATIVE_REQUEST_SCREENSHOT_METHOD_NAME, Mockito.eq(1)).thenReturn(0);

        controllerMock.requestScreenCapture(1);
        controllerMock.requestScreenCapture(5);
    }

    @Test
    public void UT_009_test_setGetExtLoggingEnabled() throws Exception {
        mockStatic(LogdogServiceController.class);
        LogdogServiceController controllerMock = mock(LogdogServiceController.class);
        doCallRealMethod().when(controllerMock).setExtLoggingEnabled(Mockito.anyBoolean());
        doCallRealMethod().when(controllerMock).getExtLoggingEnabled();

        when(controllerMock, "nativeSetExtLoggingEnabled", Mockito.anyBoolean()).
                thenReturn(0).thenReturn(-42);
        when(controllerMock, "nativeGetExtLoggingEnabled").thenReturn(0).thenReturn(-42);

        controllerMock.setExtLoggingEnabled(true);
        try {
            controllerMock.setExtLoggingEnabled(false);
            fail("An RuntimeException was expected");
        } catch (Exception e) {}

        controllerMock.getExtLoggingEnabled();
        try {
            controllerMock.getExtLoggingEnabled();
            fail("An RuntimeException was expected");
        } catch (Exception e) {}
    }

    @Test
    public void UT_010_test_LogdogNotificationListener() throws RemoteException {
        suppress(method(LogdogServiceController.class, NATIVE_INIT_NATIVE_SERVICE_METHOD_NAME));
        LogdogServiceController controller = LogdogServiceController.getInstance();
        RemoteCallbackList<ILogdogNotificationListener> listeners = new RemoteCallbackList<>();
        ILogdogNotificationListener lst = new ILogdogNotificationListener();
        listeners.register(lst);

        controller.setListener(null);
        controller.notifyBackupStartCtrl(true, 1, 1, 1, 1, true);
        controller.notifyBackupResultCtrl(true, 1, 1, 1, 1, "", true);
        controller.notifyGetScreenshotResultCtrl(true, 1, 1, "", true);
        controller.notifyExtLoggingEnabledCtrl(true);

        controller.setListener(listeners);
        controller.notifyBackupStartCtrl(true, 1, 1, 1, 1, true);
        assertEquals(1, lst.execFlag);
        controller.notifyBackupResultCtrl(true, 1, 1, 1, 1, "", true);
        assertEquals(2, lst.execFlag);
        controller.notifyGetScreenshotResultCtrl(true, 1, 1, "", true);
        assertEquals(3, lst.execFlag);
        controller.notifyExtLoggingEnabledCtrl(true);
        assertEquals(5, lst.execFlag);

        lst.setRetMode(ILogdogNotificationListener.TST_RETMODE_EXCEPTION);
        lst.execFlag = 0;
        controller.notifyBackupStartCtrl(true, 1, 1, 1, 1, true);
        assertEquals(1, lst.execFlag);
        controller.notifyBackupResultCtrl(true, 1, 1, 1, 1, "", true);
        assertEquals(2, lst.execFlag);
        controller.notifyGetScreenshotResultCtrl(true, 1, 1, "", true);
        assertEquals(3, lst.execFlag);
        controller.notifyExtLoggingEnabledCtrl(true);
        assertEquals(5, lst.execFlag);
    }

    @Test
    public void UT_011_test_LogdogDiagNotificationListener() throws RemoteException {
        suppress(method(LogdogServiceController.class, NATIVE_INIT_NATIVE_SERVICE_METHOD_NAME));
        LogdogServiceController controller = LogdogServiceController.getInstance();
        RemoteCallbackList<ILogdogDiagNotificationListener> listeners = new RemoteCallbackList<>();
        ILogdogDiagNotificationListener lst = new ILogdogDiagNotificationListener();
        listeners.register(lst);

        controller.setDiagListener(null);
        controller.notifyBackupStartCtrlDiag(true, 1, true);
        controller.notifyBackupResultCtrlDiag(true, true, 1, 1, "", true, false);
        controller.notifyGetScreenshotResultCtrlDiag(true, 1, "", true);
        controller.notifyExtLoggingEnabledCtrl(true);
        controller.notifyPeriodicLoggingTimeoutDiag(1);

        controller.setDiagListener(listeners);
        controller.notifyBackupStartCtrlDiag(true, 1, true);
        assertEquals(1, lst.execFlag);
        controller.notifyBackupResultCtrlDiag(true, true, 1, 1, "", true, false);
        assertEquals(2, lst.execFlag);
        controller.notifyGetScreenshotResultCtrlDiag(true, 1, "", true);
        assertEquals(3, lst.execFlag);
        controller.notifyExtLoggingEnabledCtrl(true);
        assertEquals(4, lst.execFlag);

        lst.setRetMode(ILogdogDiagNotificationListener.TST_RETMODE_EXCEPTION);
        lst.execFlag = 0;
        controller.notifyBackupStartCtrlDiag(true, 1, true);
        assertEquals(1, lst.execFlag);
        controller.notifyBackupResultCtrlDiag(true, true, 1, 1, "", true, false);
        assertEquals(2, lst.execFlag);
        controller.notifyGetScreenshotResultCtrlDiag(true, 1, "", true);
        assertEquals(3, lst.execFlag);
        controller.notifyExtLoggingEnabledCtrl(true);
        assertEquals(4, lst.execFlag);
    }

    @Test
    public void UT_012_test_requestPinRulesetCtrl() throws RemoteException {
        LogdogServiceController controller = LogdogServiceController.getInstance();
        controller.requestPinRulesetCtrl(true);
        controller.requestPinRulesetCtrl(false);
    }

    @Test
    public void UT_013_test_getInterfaceName() throws Exception {
        LogdogServiceController controller = LogdogServiceController.getInstance();
        Class[] parameterType = null;
        Object[] parameter = null;
        String returnValue;

        Method getInterfaceName = controller.getClass().getDeclaredMethod("getInterfaceName", parameterType);
        getInterfaceName.setAccessible(true);

        Context.retMode = Context.TST_RETMODE_FALSE;
        returnValue = (String)getInterfaceName.invoke(controller, parameter);

        Context.retMode = Context.TST_RETMODE_TRUE;
        returnValue = (String)getInterfaceName.invoke(controller, parameter);
    }

    @Test
    public void UT_014_test_daemonReqCollectInfoCtrlShipmentFalse() throws Exception {
        suppress(method(LogdogServiceController.class, "nativeNotifyCollectedInfo"));
        LogdogServiceController controller = spy(LogdogServiceController.getInstance());

        when(controller, "mkInfoDir", Mockito.anyBoolean())
            .thenReturn("temp");

        controller.daemonReqCollectInfoCtrl(1, true, true, false);
    }

    @Test
    public void UT_015_test_collectFiles() throws Exception {
        LogdogServiceController controller = LogdogServiceController.getInstance();
        RemoteCallbackList<ILogdogFileCollectionNotificationListener> listeners
            = new RemoteCallbackList<>();
        listeners.register(new ILogdogFileCollectionNotificationListener());
        LogdogFileCollectionThread thread = new LogdogFileCollectionThread(listeners, 1);
        String infoDirName = "";
        Object[] parameter =  {thread, infoDirName};
        boolean returnValue;

        LogdogFileCollectionStateList mFileCollectionStateList = new LogdogFileCollectionStateList("aaa", "aaa");
        mFileCollectionStateList.backup();
        Field mFCSList =
                controller.getClass().getDeclaredField(FILE_COLLECTION_STATE_LIST_FIELD_NAME);
        mFCSList.setAccessible(true);
        mFCSList.set(controller, mFileCollectionStateList);

        Method collectFiles = findRequestedMethod("collectFiles");
        collectFiles.setAccessible(true);

        returnValue = (boolean)collectFiles.invoke(controller, parameter);
    }

    @Test(expected = RuntimeException.class)
    public void UT_016_test_notifyCollectedInfo() throws Exception {
        LogdogServiceController controller = LogdogServiceController.getInstance();
        int requestNo = 1;
        String infoDirName = "";
        Object[] parameter =  {requestNo, infoDirName};

        Method notifyCollectedInfo = findRequestedMethod("notifyCollectedInfo");
        notifyCollectedInfo.setAccessible(true);

        notifyCollectedInfo.invoke(controller, parameter);
        parameter[0] = (Object)5;
        notifyCollectedInfo.invoke(controller, parameter);
    }

    @Test
    public void UT_017_test_setPermissions() throws Exception {
        LogdogServiceController controller = LogdogServiceController.getInstance();
        String pathToSet = "aaa";
        String permDAC = "rwxrwxrwx";
        Object[] parameter =  {pathToSet, permDAC};

        Method setPermissions = findRequestedMethod("setPermissions");
        setPermissions.setAccessible(true);

        setPermissions.invoke(controller, parameter);
        parameter[1] = (Object)"---------";
        setPermissions.invoke(controller, parameter);
        parameter[1] = (Object)"-";
        setPermissions.invoke(controller, parameter);
    }

    @Test
    public void UT_018_test_setGroupOwner() throws Exception {
        LogdogServiceController controller = LogdogServiceController.getInstance();
        String pathToSet = "aaa";
        String groupOwner = "bbb";
        Object[] parameter =  {pathToSet, groupOwner};

        Method setGroupOwner = findRequestedMethod("setGroupOwner");
        setGroupOwner.setAccessible(true);

        setGroupOwner.invoke(controller, parameter);
    }

    @Test
    public void UT_019_test_captureScreenImage() throws Exception {
        LogdogServiceController controller = LogdogServiceController.getInstance();
        String infoDirName = "aaa";
        Object[] parameter =  {infoDirName};

        Method captureScreenImage = findRequestedMethod("captureScreenImage");
        captureScreenImage.setAccessible(true);

        captureScreenImage.invoke(controller, parameter);
    }

    @Test
    public void UT_020_test_collectSystemResourceInfoShipmentFalse() throws Exception {
        LogdogServiceController controller = LogdogServiceController.getInstance();
        String infoDirName = "aaa";
        Object[] parameter =  {infoDirName, false};

        Method collectSystemResourceInfo = findRequestedMethod("collectSystemResourceInfo");
        collectSystemResourceInfo.setAccessible(true);

        collectSystemResourceInfo.invoke(controller, parameter);
    }

    @Test
    public void UT_021_test_getSerialNo() throws Exception {
        LogdogServiceController controller = LogdogServiceController.getInstance();
        String infoDirName = "aaa";
        Object[] parameter =  {infoDirName};

        Method getSerialNo = findRequestedMethod("getSerialNo");
        getSerialNo.setAccessible(true);

        getSerialNo.invoke(controller, parameter);
    }

    @Test
    public void UT_022_test_notifyLoggingComplete()
            throws NoSuchFieldException, IllegalAccessException, RemoteException {
        LogdogServiceController controller = LogdogServiceController.getInstance();
        int backupId;

        Field mBackupid = controller.getClass().getDeclaredField(BACKUP_ID_FIELD_NAME);
        mBackupid.setAccessible(true);
        backupId = (int)mBackupid.get(controller);

        controller.notifyLoggingComplete(1, backupId+1);
        controller.notifyLoggingComplete(1, backupId);
    }

    @Test
    public void UT_023_test_collectSystemResourceInfoShipmentTrue() throws Exception {
        LogdogServiceController controller = LogdogServiceController.getInstance();
        String infoDirName = "aaa";
        Object[] parameter =  {infoDirName, true};

        Method collectSystemResourceInfo = findRequestedMethod("collectSystemResourceInfo");
        collectSystemResourceInfo.setAccessible(true);

        collectSystemResourceInfo.invoke(controller, parameter);
    }

    @Test
    public void UT_024_test_daemonReqCollectInfoCtrlShipmentTrue() throws Exception {
        suppress(method(LogdogServiceController.class, "nativeNotifyCollectedInfo"));
        LogdogServiceController controller = spy(LogdogServiceController.getInstance());

        when(controller, "mkInfoDir", Mockito.anyBoolean())
            .thenReturn("temp");

        controller.daemonReqCollectInfoCtrl(1, true, true, true);
    }

    @Test
    public void UT_025_test_getWFLogs() throws Exception {
        LogdogServiceController controller = LogdogServiceController.getInstance();
        String infoDirName = "aaa";
        Object[] parameter =  {infoDirName};

        Method getWFLogs = findRequestedMethod("getWFLogs");
        getWFLogs.setAccessible(true);

        getWFLogs.invoke(controller, parameter);
    }

    @Test
    public void UT_026_test_getBTLogs() throws Exception {
        LogdogServiceController controller = LogdogServiceController.getInstance();
        String infoDirName = "aaa";
        Object[] parameter =  {infoDirName};

        Method getBTLogs = findRequestedMethod("getBTLogs");
        getBTLogs.setAccessible(true);

        getBTLogs.invoke(controller, parameter);
    }

    @Test
    public void UT_027_test_getDropbox() throws Exception {
        LogdogServiceController controller = LogdogServiceController.getInstance();
        String infoDirName = "aaa";
        Object[] parameter =  {infoDirName};

        Method getDropbox = findRequestedMethod("getDropbox");
        getDropbox.setAccessible(true);

        Context.retMode = Context.TST_RETMODE_TRUE;
        DropBoxManager.mEntries = new ArrayList<DropBoxManager.Entry>();
        DropBoxManager.mEntries.add(new DropBoxManager.Entry());
        getDropbox.invoke(controller, parameter);
    }

    @Test
    public void UT_028_test_backupEventLog() throws Exception {
        mockStatic(LogdogServiceController.class);
        LogdogServiceController controllerMock = mock(LogdogServiceController.class);
        doCallRealMethod().when(controllerMock).backupEventLog();

        when(controllerMock, "nativeBackupEventLog").thenReturn(-42).thenReturn(0);

        controllerMock.backupEventLog();
        controllerMock.backupEventLog();
    }

    @Test
    public void UT_029_test_notifyLoggingComplete_backupIdNotEquals() throws Exception {
        final int backupId = 0;
        final int clientId = 0;

        setupInternalStateForNotifyLoggingCompleteTest(backupId);
        setupLogdogCyclicWrite();

        LogdogServiceController.getInstance().notifyLoggingComplete(clientId, backupId + 1);

        verifyNotifyLoggingCompleteFailed();
    }

    @Test
    public void UT_030_test_notifyLoggingComplete_backupIdsAreNotEqual() throws Exception {
        final int backupId = 0;
        final int clientId = 0;

        setupInternalStateForNotifyLoggingCompleteTest(backupId);
        setupLogdogCyclicWrite();

        LogdogServiceController.getInstance().notifyLoggingComplete(clientId, backupId + 1);

        waitToThreadComplete();
        verifyNotifyLoggingCompleteFailed();
    }

    @Test
    public void UT_031_test_notifyLoggingComplete_copySuccess() throws Exception {
        final int backupId = 0;
        final int clientId = 0;
        final int numListeners = 1;

        setupInternalStateForNotifyLoggingCompleteTest(backupId);
        setupLogdogCyclicWrite();
        when(mLogdogFileCollectionStateListMock.copyFilesAtClientid(Mockito.anyInt())).
                thenReturn(LogdogFileCollectionStateList.COPY_SUCCESS);
        when(mSparseArrayMock.get(Mockito.anyInt())).thenReturn(mLogdogFileCollectionThreadMock);
        when(mLogdogFileCollectionThreadMock.getNumListeners()).thenReturn(numListeners);
        when(mLogdogFileCollectionStateListMock.getFinishedNum()).thenReturn(numListeners);

        LogdogServiceController.getInstance().notifyLoggingComplete(clientId, backupId);

        waitToThreadComplete();
        verifyNotifyLoggingCompleteSuccess();
        verifyFinishedEnumWasIncremented();
    }

    @Test
    public void UT_032_test_notifyLoggingComplete_copyFailed() throws Exception {
        final int backupId = 0;
        final int clientId = 0;
        final int numListeners = 1;

        setupInternalStateForNotifyLoggingCompleteTest(backupId);
        setupLogdogCyclicWrite();
        when(mLogdogFileCollectionStateListMock.copyFilesAtClientid(Mockito.anyInt())).
                thenReturn(LogdogFileCollectionStateList.COPY_FAILED);
        when(mSparseArrayMock.get(Mockito.anyInt())).thenReturn(mLogdogFileCollectionThreadMock);
        when(mLogdogFileCollectionThreadMock.getNumListeners()).thenReturn(numListeners);
        when(mLogdogFileCollectionStateListMock.getFinishedNum()).thenReturn(numListeners);

        LogdogServiceController.getInstance().notifyLoggingComplete(clientId, backupId);

        waitToThreadComplete();
        verifyNotifyLoggingCompleteSuccess();
        verifyFinishedEnumWasIncremented();
    }

    @Test
    public void UT_032_test_notifyLoggingComplete_copyFailed_numListenersAreNotEquals()
            throws Exception {
        final int backupId = 0;
        final int clientId = 0;
        final int numListeners = 1;

        setupInternalStateForNotifyLoggingCompleteTest(backupId);
        setupLogdogCyclicWrite();
        when(mLogdogFileCollectionStateListMock.copyFilesAtClientid(Mockito.anyInt())).
                thenReturn(LogdogFileCollectionStateList.COPY_FAILED);
        when(mSparseArrayMock.get(Mockito.anyInt())).thenReturn(mLogdogFileCollectionThreadMock);
        when(mLogdogFileCollectionThreadMock.getNumListeners()).thenReturn(numListeners);
        when(mLogdogFileCollectionStateListMock.getFinishedNum()).thenReturn(numListeners + 1);

        LogdogServiceController.getInstance().notifyLoggingComplete(clientId, backupId);

        waitToThreadComplete();
        verifyNotifyLoggingCompleteFailed();
        verifyFinishedEnumWasIncremented();
    }

    @Test
    public void UT_034_test_notifyLoggingComplete_copyFailed_threadIsNull() throws Exception {
        final int backupId = 0;
        final int clientId = 0;

        setupInternalStateForNotifyLoggingCompleteTest(backupId);
        setupLogdogCyclicWrite();
        when(mLogdogFileCollectionStateListMock.copyFilesAtClientid(Mockito.anyInt())).
                thenReturn(LogdogFileCollectionStateList.COPY_FAILED);

        LogdogServiceController.getInstance().notifyLoggingComplete(clientId, backupId);

        waitToThreadComplete();
        verifyNotifyLoggingCompleteFailed();
        verifyFinishedEnumWasIncremented();
    }

    @Test
    public void UT_035_test_addFileCollectionListener_registerFailed() throws Exception {
        final int clientId = 0;
        final String appDirName = "appDirName";

        setupInternalStateForAddFileCollectionListenerTest(clientId);
        setupLogdogCyclicWrite();
        when(mRemoteCallbackListMock.register(Mockito.any())).thenReturn(false);

        assertEquals(LogdogServiceController.getInstance().addFileCollectionListener(
                mILogdogFileCollectionNotificationListenerMock, appDirName),
                LogdogServiceController.CLIENTID_INVALID);
    }

    @Test
    public void UT_036_test_addFileCollectionListener_success() throws Exception {
        final int clientId = Integer.MAX_VALUE;
        final String appDirName = "appDirName";

        setupInternalStateForAddFileCollectionListenerTest(clientId);
        setupLogdogCyclicWrite();
        when(mRemoteCallbackListMock.register(Mockito.any())).thenReturn(true);

        assertEquals(LogdogServiceController.getInstance().addFileCollectionListener(
                mILogdogFileCollectionNotificationListenerMock, appDirName), clientId);
    }

    @Test
    public void UT_037_test_requestPinRulesetCtrl_productIsEnabled() throws Exception {
        setupProductProperties(true);

        LogdogServiceController controller = spy(LogdogServiceController.getInstance());

        controller.requestPinRulesetCtrl(true);
        controller.requestPinRulesetCtrl(false);

        verifyPrivate(controller, Mockito.never()).
                invoke(NATIVE_NOTIFY_PIN_RULESET_RESULT_METHOD_NAME,
                Mockito.anyBoolean(), Mockito.anyBoolean());
    }

    private void setupLogdogCyclicWrite() throws Exception {
        mockStatic(LogdogCyclic.class);
        when(LogdogCyclic.getInstance(Mockito.anyInt())).thenReturn(mLogdogCyclicMock);

        whenNew(LogdogCyclicData.class).withAnyArguments().thenReturn(mLogdogCyclicDataMock);
        when(mLogdogCyclicDataMock.put(Mockito.anyInt())).thenReturn(mLogdogCyclicDataMock);
        when(mLogdogCyclicDataMock.put(Mockito.anyInt(), Mockito.anyString())).
                thenReturn(mLogdogCyclicDataMock);
    }

    private void setupProductProperties(boolean isProductEnabled) {
        mockStatic(SystemProperties.class);
        when(SystemProperties.getBoolean("ro.vendor.build.product", false)).
                thenReturn(isProductEnabled);
    }

    private void setupInternalStateForNotifyLoggingCompleteTest(int backupId) {
        Whitebox.setInternalState(LogdogServiceController.getInstance(),
                FILE_COLLECTION_STATE_LIST_FIELD_NAME, mLogdogFileCollectionStateListMock);
        Whitebox.setInternalState(LogdogServiceController.getInstance(),
                FILE_COLLECTION_THREAD_LIST_FIELD_NAME, mSparseArrayMock);
        Whitebox.setInternalState(LogdogServiceController.getInstance(),
                BACKUP_ID_FIELD_NAME, backupId);
    }

    private void setupInternalStateForAddFileCollectionListenerTest(int cliendId) {
        Whitebox.setInternalState(LogdogServiceController.getInstance(),
                FILE_COLLECTION_LISTENERS_FIELD_NAME, mRemoteCallbackListMock);
        Whitebox.setInternalState(LogdogServiceController.getInstance(),
                FILE_COLLECTION_STATE_LIST_FIELD_NAME, mLogdogFileCollectionStateListMock);
        Whitebox.setInternalState(LogdogServiceController.class, CLIENT_ID_FIELD_NAME, cliendId);
    }

    private void verifyNotifyLoggingCompleteSuccess() {
        Mockito.verify(mLogdogFileCollectionThreadMock).notifyComplete();
    }

    private void verifyNotifyLoggingCompleteFailed() {
        Mockito.verify(mLogdogFileCollectionThreadMock, Mockito.never()).notifyComplete();
    }

    private void verifyFinishedEnumWasIncremented() {
        Mockito.verify(mLogdogFileCollectionStateListMock).incrementFinishedNum();
    }

    private void waitToThreadComplete() {
        try {
            Thread.sleep(TIMEOUT_FOR_NOTIFY_LOGGING_COMPLETE_MS);
        } catch(InterruptedException e){
            Thread.currentThread().interrupt();
        }
    }
}
