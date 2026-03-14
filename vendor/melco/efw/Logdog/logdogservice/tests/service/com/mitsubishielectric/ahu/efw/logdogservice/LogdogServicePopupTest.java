/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.logdogservice;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;
import android.os.Binder;
import android.os.IBinder;
import android.os.Handler;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

/**
 * Tests for LogdogServicePopup class The name of the function is defined as
 * YYY - The index number NNN - The original name of function
 *
 * @author Kyrylo Kravtsov
 * @created 30.02.2020
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogdogServicePopup.class, PopupManager.class, LogdogCyclic.class, Handler.class,
        ExtSrvManager.class})
public class LogdogServicePopupTest {

    @Mock private Binder mBinderMock;
    @Mock private LogdogCyclic mLogdogCyclicMock;
    @Mock private ExtSrvManager mExtSrvManagerMock;
    @Mock private Handler mHandlerMock;

    @Captor private ArgumentCaptor<IBinder.DeathRecipient> mDeathRecipientCaptor;

    @Test
    public void UT_001_test_init() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);;
    }

    @Test
    public void UT_002_test_init_context_null() {
        Context context = null;
        LogdogServicePopup.getInstance().init(context);
    }

    @Test
    public void UT_003_test_notifyBackupStart() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupStart(true, 1, 1, 1, 1, true);
    }

    @Test
    public void UT_004_test_notifyBackupStart_false_isStarted() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupStart(false, 1, 1, 1, 1, true);
    }

    @Test
    public void UT_005_test_notifyBackupStart_false_isShowPopup() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupStart(true, 1, 1, 1, 1, false);
    }

    @Test
    public void UT_006_test_notifyBackupResult() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupResult(true, 1, 1, 1, 1, "test", true);
    }

    @Test
    public void UT_007_test_notifyBackupResult_false_isSuccess() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupResult(false, 1, 1, 1, 1, "test", true);
    }

    @Test
    public void UT_008_test_notifyBackupResult_false_isShowPopup() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupResult(true, 1, 1, 1, 1, "test", false);
    }

    @Test
    public void UT_09_test_notifyBackupResult_empty_directory_name() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupResult(true, 1, 1, 1, 1, "", true);
    }

    @Test
    public void UT_010_test_notifyBackupResult_null_directory_name() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupResult(true, 1, 1, 1, 1, null, true);
    }

    @Test
    public void UT_011_test_notifyGetScreenshotResult() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyGetScreenshotResult(true, 1, 1, "test", true);
    }

    @Test
    public void UT_012_notifyGetScreenshotResult_false_isSuccess() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyGetScreenshotResult(false, 1, 1, "test", true);
    }

    @Test
    public void UT_013_notifyGetScreenshotResult_false_isShowPopup() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyGetScreenshotResult(true, 1, 1, "test", false);
    }

    @Test
    public void UT_014_notifyGetScreenshotResult_empty_directory_name() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyGetScreenshotResult(true, 1, 1, "", true);
    }

    @Test
    public void UT_015_notifyGetScreenshotResult_null_directory_name() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyGetScreenshotResult(true, 1, 1, null, true);
    }

    @Test
    public void UT_016_test_notifyBackupResult_outputKind_None() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupResult(true, 1, 0, 1, 1, "test", true);
    }

    @Test
    public void UT_017_test_notifyBackupResult_outputKind_USB() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupResult(true, 1, 2, 1, 1, "test", true);
    }

    @Test
    public void UT_018_test_notifyBackupResult_outputKind_SDCard() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupResult(true, 1, 3, 1, 1, "test", true);
    }

    @Test
    public void UT_019_test_notifyBackupResult_outputKind_eMMC() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupResult(true, 1, 4, 1, 1, "test", true);
    }

    @Test
    public void UT_020_test_notifyBackupResult_outputKind_Standard() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupResult(true, 1, 9, 1, 1, "test", true);
    }

    @Test
    public void UT_021_test_notifyBackupResult_outputKind_default() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupResult(true, 1, 8, 1, 1, "test", true);
    }

    @Test
    public void UT_022_test_notifyBackupStart_ESM_exception() {
        ExtSrvManager.setRetMode(ExtSrvManager.TST_RETMODE_EXCEPTION);
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupStart(true, 1, 1, 1, 1, true);
        ExtSrvManager.setRetMode(ExtSrvManager.TST_RETMODE_TRUE);
    }

    @Test
    public void UT_023_test_notifyBackupStart_ESM_binder() {
        ExtSrvManager.setRetMode(ExtSrvManager.TST_RETMODE_FALSE);
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupStart(true, 1, 1, 1, 1, true);
        ExtSrvManager.setRetMode(ExtSrvManager.TST_RETMODE_TRUE);
    }

    @Test
    public void UT_024_test_notifyBackupStart_ESM_NULL_POINTER() {
        ExtSrvManager.setRetMode(ExtSrvManager.TST_RETMODE_EXCEPTION);
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupStart(true, 1, 1, 1, 1, true);
        ExtSrvManager.setRetMode(ExtSrvManager.TST_RETMODE_TRUE);
    }

    @Test
    public void UT_025_test_notifyBackupStart_cancel_exception() {
        PopupManager.setCancelRetMode(PopupManager.TST_RETMODE_REMOTE_EXCEPTION);
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupStart(true, 1, 1, 1, 1, true);
        PopupManager.setCancelRetMode(PopupManager.TST_RETMODE_TRUE);
    }

    @Test
    public void UT_026_test_notifyBackupStart_show_Remote_exception() {
        PopupManager.setShowRetMode(PopupManager.TST_RETMODE_REMOTE_EXCEPTION);
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupStart(true, 1, 1, 1, 1, true);
        PopupManager.setShowRetMode(PopupManager.TST_RETMODE_TRUE);
    }

    @Test
    public void UT_027_test_notifyBackupStart_show_Illigal_exception() {
        PopupManager.setShowRetMode(PopupManager.TST_RETMODE_ILLEGAL_ARGUMENT_EXCEPTION);
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupStart(true, 1, 1, 1, 1, true);
        PopupManager.setShowRetMode(PopupManager.TST_RETMODE_TRUE);
    }

    @Test
    public void UT_028_test_notifyBackupResult_ESM_exception() {
        ExtSrvManager.setRetMode(ExtSrvManager.TST_RETMODE_EXCEPTION);
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupResult(true, 1, 1, 1, 1, "test", true);
        ExtSrvManager.setRetMode(ExtSrvManager.TST_RETMODE_TRUE);
    }

    @Test
    public void UT_029_test_notifyBackupResult_ESM_binder() {
        ExtSrvManager.setRetMode(ExtSrvManager.TST_RETMODE_FALSE);
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupResult(true, 1, 1, 1, 1, "test", true);
        ExtSrvManager.setRetMode(ExtSrvManager.TST_RETMODE_TRUE);
    }

    @Test
    public void UT_030_test_notifyBackupResult_ESM_NULL_POINTER() {
        ExtSrvManager.setRetMode(ExtSrvManager.TST_RETMODE_EXCEPTION);
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupResult(true, 1, 1, 1, 1, "test", true);
        ExtSrvManager.setRetMode(ExtSrvManager.TST_RETMODE_TRUE);
    }

    @Test
    public void UT_031_test_notifyBackupResult_cancel_exception() {
        PopupManager.setCancelRetMode(PopupManager.TST_RETMODE_REMOTE_EXCEPTION);
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupResult(true, 1, 1, 1, 1, "test", true);
        PopupManager.setCancelRetMode(PopupManager.TST_RETMODE_TRUE);
    }

    @Test
    public void UT_032_test_notifyBackupResult_show_Remote_exception() {
        PopupManager.setShowRetMode(PopupManager.TST_RETMODE_REMOTE_EXCEPTION);
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupResult(true, 1, 1, 1, 1, "test", true);
        PopupManager.setShowRetMode(PopupManager.TST_RETMODE_TRUE);
    }

    @Test
    public void UT_033_test_notifyBackupResult_show_Illigal_exception() {
        PopupManager.setShowRetMode(PopupManager.TST_RETMODE_ILLEGAL_ARGUMENT_EXCEPTION);
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupResult(true, 1, 1, 1, 1, "test", true);
        PopupManager.setShowRetMode(PopupManager.TST_RETMODE_TRUE);
    }

    @Test
    public void UT_034_test_notifyGetScreenshotResult_ESM_exception() {
        ExtSrvManager.setRetMode(ExtSrvManager.TST_RETMODE_EXCEPTION);
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyGetScreenshotResult(true, 1, 1, "test", true);
        ExtSrvManager.setRetMode(ExtSrvManager.TST_RETMODE_TRUE);
    }

    @Test
    public void UT_035_test_notifyGetScreenshotResult_ESM_binder() {
        ExtSrvManager.setRetMode(ExtSrvManager.TST_RETMODE_FALSE);
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyGetScreenshotResult(true, 1, 1, "test", true);
        ExtSrvManager.setRetMode(ExtSrvManager.TST_RETMODE_TRUE);
    }

    @Test
    public void UT_036_test_notifyGetScreenshotResult_ESM_NULL_POINTER() {
        ExtSrvManager.setRetMode(ExtSrvManager.TST_RETMODE_EXCEPTION);
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyGetScreenshotResult(true, 1, 1, "test", true);
        ExtSrvManager.setRetMode(ExtSrvManager.TST_RETMODE_TRUE);
    }

    @Test
    public void UT_037_test_notifyGetScreenshotResult_cancel_exception() {
        PopupManager.setCancelRetMode(PopupManager.TST_RETMODE_REMOTE_EXCEPTION);
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyGetScreenshotResult(true, 1, 1, "test", true);
        PopupManager.setCancelRetMode(PopupManager.TST_RETMODE_TRUE);
    }

    @Test
    public void UT_038_test_notifyGetScreenshotResult_show_Remote_exception() {
        PopupManager.setShowRetMode(PopupManager.TST_RETMODE_REMOTE_EXCEPTION);
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyGetScreenshotResult(true, 1, 1, "test", true);
        PopupManager.setShowRetMode(PopupManager.TST_RETMODE_TRUE);
    }

    @Test
    public void UT_039_test_notifyGetScreenshotResult_show_Illigal_exception() {
        PopupManager.setShowRetMode(PopupManager.TST_RETMODE_ILLEGAL_ARGUMENT_EXCEPTION);
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyGetScreenshotResult(true, 1, 1, "test", true);
        PopupManager.setShowRetMode(PopupManager.TST_RETMODE_TRUE);
    }

    @Test
    public void UT_040_test_LogdogServicePopupNotificationListener() throws Exception {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopupNotificationListener listener = Whitebox.getInternalState(
                LogdogServicePopup.getInstance(), "mPopupNotificationListener");
        listener.onSeekBarProgressChanged(1, 1, 1);

        listener.onStateChanged(1, 1, 1);
        // coverage when mStateChanged is true
        listener.onStateChanged(1, 1, 1);

        listener.onListViewGetView(1, 1, 1);

        // coverage when PopupManager::cancel
        mockStatic(PopupManager.class);
        PopupManager popupManagerMock = mock(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManagerMock);
        doThrow(RemoteException.class).doNothing().
                when(popupManagerMock).cancel(anyInt(), eq(false));

        listener.needCancel();
        listener.needCancel();
    }

    @Test
    public void UT_041_test_notifyBackupResult_logMove_extkind_logget() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupResult(true, 1, 1, 2, 1, "test", true);
    }

    @Test
    public void UT_042_test_notifyBackupResult_logMove_EXT_KIND_SNAPSHOTANDLOGGET() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupResult(true, 1, 1, 3, 1, "test", true);
    }

    @Test
    public void UT_043_test_notifyBackupResult_logMove_EXT_KIND_SNAPSHOTANDLOGGET_eMMC() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupResult(true, 1, 4, 3, 1, "test", true);
    }

    @Test
    public void UT_044_test_notifyBackupResult_logMove_EXT_KIND_SNAPSHOTANDLOGGET_USB() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupResult(true, 1, 2, 3, 1, "test", true);
    }

    @Test
    public void UT_045_test_notifyGetScreenshotResultDiag() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyGetScreenshotResultDiag(true, 1, "test", true);
    }

    @Test
    public void UT_046_test_notifyBackupStartDiag() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupStartDiag(true, 1, true);
    }

    @Test
    public void UT_047_test_notifyBackupResultDiag() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupResultDiag(true, true, 1, 2, "test", true, false);
    }

    @Test
    public void UT_048_test_notifyBackupStart_kindExtraInfo_Periodic_Logging() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().setPeriodicLoggingTimeout(0);
        LogdogServicePopup.getInstance().notifyBackupStart(true, 1, 1, 5, 1, true);
    }

    @Test
    public void UT_049_test_notifyBackupResult_kindExtraInfo_Periodic_Logging() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupResult(true, 1, 1, 5, 1, "test", true);
    }

    @Test
    public void UT_050_test_notifyBackupStart_PeriodicLoggingTimeout() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().setPeriodicLoggingTimeout(1);
        LogdogServicePopup.getInstance().notifyBackupStart(true, 1, 1, 5, 1, true);
    }

    @Test
    public void UT_051_test_notifyBackupResult_Periodic_Logging_false_isSuccess() {
        Context context = new Context();
        LogdogServicePopup.getInstance().init(context);
        LogdogServicePopup.getInstance().notifyBackupResult(false, 1, 1, 5, 1, "test", true);
    }

    @Test
    public void UT_052_test_initPopupManager_success() throws Exception {
        whenNew(Handler.class).withAnyArguments().thenReturn(mHandlerMock);
        setupSingletons();
        when(mExtSrvManagerMock.getService(Const.POPUP_SERVICE)).thenReturn(mBinderMock);

        LogdogServicePopup.getInstance().initPopupManager();

        verifyPopupManagerWasInit();
    }

    @Test
    public void UT_053_test_initPopupManager_throwIllegalStateException_retryIsSuccess()
            throws Exception {
        whenNew(Handler.class).withAnyArguments().thenReturn(mHandlerMock);
        setupSingletons();
        when(mExtSrvManagerMock.getService(Const.POPUP_SERVICE)).
                thenThrow(IllegalStateException.class).thenReturn(mBinderMock);
        setupPostDelayed();

        LogdogServicePopup.getInstance().initPopupManager();

        verifyPopupManagerWasInit();
    }

    @Test
    public void UT_054_test_initPopupManager_throwIllegalStateException_retryThrowException()
            throws Exception {
        whenNew(Handler.class).withAnyArguments().thenReturn(mHandlerMock);
        setupSingletons();
        when(mExtSrvManagerMock.getService(Const.POPUP_SERVICE)).
                thenThrow(IllegalStateException.class);
        when(mHandlerMock.postDelayed(any(), anyLong())).thenThrow(RuntimeException.class);

        LogdogServicePopup.getInstance().initPopupManager();

        verifyPopupManagerWasNeverInit();
    }

    @Test
    public void UT_055_test_initPopupManager_binderDied() throws Exception {
        whenNew(Handler.class).withAnyArguments().thenReturn(mHandlerMock);
        setupSingletons();
        when(mExtSrvManagerMock.getService(Const.POPUP_SERVICE)).thenReturn(mBinderMock);

        LogdogServicePopup.getInstance().initPopupManager();

        IBinder.DeathRecipient recipient = captureDeathRecipient();
        recipient.binderDied();

        verifyStatic(PopupManager.class, times(2));
        PopupManager.setBinder(any(Binder.class));
    }

    @Test
    public void UT_056_test_initPopupManager_linkToDeathThrowRemoteException() throws Exception {
        whenNew(Handler.class).withAnyArguments().thenReturn(mHandlerMock);
        setupSingletons();
        when(mExtSrvManagerMock.getService(Const.POPUP_SERVICE)).thenReturn(mBinderMock);
        doThrow(RemoteException.class).when(mBinderMock).linkToDeath(any(), anyInt());

        LogdogServicePopup.getInstance().initPopupManager();

        verifyPopupManagerWasNeverInit();
    }

    private void setupSingletons() {
        mockStatic(PopupManager.class);
        mockStatic(ExtSrvManager.class);
        mockStatic(LogdogCyclic.class);

        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManagerMock);
        when(LogdogCyclic.getInstance(LogConstants.LOGDOG_FID)).thenReturn(mLogdogCyclicMock);
    }

    private void setupPostDelayed() {
        when(mHandlerMock.postDelayed(any(Runnable.class), anyLong())).thenAnswer(i -> {
            Runnable r = i.getArgument(0);
            r.run();
            return true;
        });
    }

    private IBinder.DeathRecipient captureDeathRecipient() throws Exception {
        verify(mBinderMock).linkToDeath(mDeathRecipientCaptor.capture(), anyInt());
        return mDeathRecipientCaptor.getValue();
    }

    private void verifyPopupManagerWasInit() {
        verifyStatic(PopupManager.class);
        PopupManager.setBinder(any(Binder.class));
    }

    private void verifyPopupManagerWasNeverInit() {
        verifyStatic(PopupManager.class, never());
        PopupManager.setBinder(any(Binder.class));
    }

    @After
    public void resetInstance() {
        Whitebox.setInternalState(LogdogServicePopup.class, "sInstance", (LogdogServicePopup)null);
    }
}
