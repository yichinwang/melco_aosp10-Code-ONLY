/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.rtn;

import static com.fca.uconnect.appmanager.AppManager.ERROR_INTENT_FAILURE;
import static com.fca.uconnect.appmanager.AppManager.ERROR_NONE;
import static com.fca.uconnect.appmanager.AppManager.EXTRA_CALLBACK;
import static com.fca.uconnect.appmanager.AppManager.EXTRA_REQUEST_CODE;
import static com.fca.uconnect.appmanager.AppManager.EXTRA_TIME;
import static com.fca.uconnect.appmanager.AppManager.RESULT_NOK;
import static com.fca.uconnect.appmanager.AppManager.RESULT_OK;
import static com.fca.uconnect.managers.ITBMController.TYPE_RESET_CLEAR_PERSONAL_DATA;
import static com.fca.uconnect.managers.ITBMController.TYPE_RESET_RESTORE_APP;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atMost;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.doNothing;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Messenger;

import com.fca.uconnect.PropertyNotSupported;
import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnect.managers.ITBMController;
import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.FcaSecureTime;
import com.fca.uconnectservice.Utils;
import com.fca.uconnectservice.appmanagerdrm.AppManagerDRM;
import com.fca.uconnectservice.appmanagerinstaller.uninstaller.Uninstaller;
import com.fca.uconnectservice.connections.tbmcontroller.TbmControllerManager;
import com.fca.uconnectservice.restore.RestoreApplication;
import com.fca.uconnectservice.rtn.RtnExecutor.ERequestType;
import com.fca.uconnectservice.saver.ConfigurationSaver;
import com.fca.uconnectservice.saver.FirstBootSaver;
import com.fca.uconnectservice.saver.RtnSaver;
import com.fca.uconnectservice.suspendtoram.SuspendToRamController;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.powermock.core.MockRepository;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Constructor;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RunWith(PowerMockRunner.class)
@PrepareForTest(fullyQualifiedNames = {
        "com.fca.uconnectservice.suspendtoram.SuspendToRamController",
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.fca.uconnectservice.saver.ConfigurationSaver",
        "com.fca.uconnectservice.saver.FirstBootSaver",
        "com.fca.uconnectservice.saver.RtnSaver",
        "com.fca.uconnectservice.rtn.RtnExecutor",
        "com.fca.uconnectservice.rtn.RtnExecutor$ERequestType",
        "com.fca.uconnectservice.AppManagerService",
        "com.fca.uconnectservice.Utils",
        "android.os.Bundle",
        "android.os.Messenger",
        "java.util.concurrent.Executors",
        "java.util.concurrent.ExecutorService",
        "com.fca.uconnectservice.appmanagerinstaller.uninstaller.Uninstaller",
        "com.fca.uconnectservice.appmanagerdrm.AppManagerDRM",
        "com.fca.uconnectservice.restore.RestoreApplication",
        "com.fca.uconnectservice.FcaSecureTime",
        "com.fca.uconnectservice.connections.tbmcontroller.TbmControllerManager",
        "java.util.concurrent.CountDownLatch",
        "android.content.Context"})
@SuppressStaticInitializationFor({
        "com.fca.uconnectservice.suspendtoram.SuspendToRamController",
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.fca.uconnectservice.saver.RtnSaver",
        "com.fca.uconnectservice.AppManagerService",
        "com.fca.uconnectservice.Utils",
        "android.os.Bundle",
        "android.os.Messenger",
        "com.fca.uconnectservice.appmanagerinstaller.uninstaller.Uninstaller",
        "com.fca.uconnectservice.appmanagerdrm.AppManagerDRM",
        "com.fca.uconnectservice.restore.RestoreApplication",
        "com.fca.uconnectservice.FcaSecureTime",
        "com.fca.uconnectservice.connections.tbmcontroller.TbmControllerManager"})
public class RtnExecutorTest {

    private void resetAndMockStaticContextOfDependencies() throws Exception {
        mockStatic(Executors.class);
        mockStatic(SuspendToRamController.class);

        mockStatic(MLog.class);
        doNothing().when(MLog.class, "i", anyInt(), anyInt(), any());

        mockStatic(AppManagerService.class);
        when(AppManagerService.getContext()).thenReturn(mContextMock);

        mockStatic(Utils.class);
        doNothing().when(Utils.class, "sendMessage",
                any(), any(), anyInt(), anyInt(), anyInt(), anyInt());

        mockStatic(FcaSecureTime.class);
    }

    // common
    private Intent mIntentMock = mock(Intent.class);
    private Bundle mBundleMock = mock(Bundle.class);
    private Messenger mMessengerMock = mock(Messenger.class);
    private ExecutorService mThreadPoolMock = mock(ExecutorService.class);
    private SuspendToRamController mStrControllerMock = mock(SuspendToRamController.class);
    private Context mContextMock = mock(Context.class);

    private static final int REQUEST_CODE = 73742;
    private static final long RTN_TIMESTAMP = 3423894;

    private Runnable mExecuteRtnRunnable = null;

    // checkLastTimestamp
    private RtnSaver mRtnSaverMock = mock(RtnSaver.class);

    // restore (HMI_RTN, APP_RTN, CPD_RTN)
    private Uninstaller mUninstallerMock = mock(Uninstaller.class);
    private AppManagerDRM mAppManagerDrmMock = mock(AppManagerDRM.class);
    private RestoreApplication mRestoreApplicationMock = mock(RestoreApplication.class);
    private FirstBootSaver mFirstBootSaverMock = mock(FirstBootSaver.class);
    private ConfigurationSaver mConfigurationSaverMock = mock(ConfigurationSaver.class);

    // tbmComm (APP_RTN, CPD_RTN)
    private TbmControllerManager mTbmControllerMock = mock(TbmControllerManager.class);
    private ITBMController.FcaResetCallBack mResetCb;
    private static final long ACCEPTABLE_RESPONSE_TIME = 2000;
    private static final long UNACCEPTABLE_RESPONSE_TIME = 15000;
    private static final int TYPE_RESET_UNKNOWN = 669;

    private void resetNonStaticMocks() {
        reset(mIntentMock);
        reset(mBundleMock);
        reset(mMessengerMock);
        reset(mThreadPoolMock);
        reset(mStrControllerMock);
        reset(mRtnSaverMock);
        reset(mContextMock);
    }

    /** Must be invoked at the very beginning of each test case */
    private void initEnvCommon(int requestCode) throws Exception {
        resetAndMockStaticContextOfDependencies();

        whenNew(Intent.class).withAnyArguments().thenReturn(mIntentMock);

        when(mIntentMock.getIntExtra(EXTRA_REQUEST_CODE, 0)).thenReturn(requestCode);
        when(mIntentMock.getParcelableExtra(EXTRA_CALLBACK)).thenReturn(mMessengerMock);

        when(SuspendToRamController.getInstance()).thenReturn(mStrControllerMock);

        when(Executors.newSingleThreadExecutor()).thenReturn(mThreadPoolMock);
        doAnswer(new Answer<Void>() {
            @Override
            public Void answer(InvocationOnMock invocation) {
                // This trick is needed to pass the mocked environment to the lambda's context.
                // Mocked environment cannot be passed if lambda is invoked in a background thread
                // (that is created as a result of real code execution of ExecutorService.
                mExecuteRtnRunnable = invocation.getArgument(0, Runnable.class);
                return null;
            }
        }).when(mThreadPoolMock).execute(any());
    }

    private void initEnvCheckLastTimestamp(long retrievedTimestamp) throws Exception {
        whenNew(RtnSaver.class).withArguments(any()).thenReturn(mRtnSaverMock);
        whenNew(Bundle.class).withNoArguments().thenReturn(mBundleMock);
        when(mRtnSaverMock.loadRtnTime()).thenReturn(retrievedTimestamp);
    }

    private void initEnvRestore(boolean isRestoreInterrupted, long restoreTimestamp)
            throws Exception {
        whenNew(Uninstaller.class).withNoArguments().thenReturn(mUninstallerMock);
        whenNew(AppManagerDRM.class).withArguments(any()).thenReturn(mAppManagerDrmMock);
        whenNew(RestoreApplication.class).withArguments(any())
                .thenReturn(mRestoreApplicationMock);
        whenNew(RtnSaver.class).withArguments(any()).thenReturn(mRtnSaverMock);
        whenNew(FirstBootSaver.class).withAnyArguments().thenReturn(mFirstBootSaverMock);
        whenNew(ConfigurationSaver.class).withAnyArguments().thenReturn(mConfigurationSaverMock);

        when(mStrControllerMock.isRestoreMustBeInterrupted()).thenReturn(isRestoreInterrupted);
        when(FcaSecureTime.getTimeMilli()).thenReturn(restoreTimestamp);
    }

    private void initEnvTbmComm(boolean isCommEstablished) throws Exception {
        whenNew(TbmControllerManager.class).withNoArguments().thenReturn(mTbmControllerMock);

        doAnswer(inv -> {
            mResetCb = inv.getArgument(0, ITBMController.FcaResetCallBack.class);
            return isCommEstablished;
        }).when(mTbmControllerMock).registerResetCallback(any());
    }

    /** Must be invoked AFTER all others checks */
    private void verifyCommon(ERequestType requestType, int requestCode) throws Exception {
        // verify that a response message is ALWAYS sent to a user
        // using the previously passed messenger and requestCode
        verifyStatic(Utils.class);
        Utils.sendMessage(eq(mMessengerMock), any(), eq(requestCode), anyInt(), anyInt(),
                eq(Utils.CREATE_MESSAGE));

        // reset all the mocks (in the meanwhile, static mocks seems to be reset
        // every time when mockStaticIsInvoked)
        resetNonStaticMocks();
    }

    /** Must be invoked BEFORE any custom verification cases */
    private void verifyCheckLastTimestamp(long retrievedTimestamp) throws Exception {

        // unit must NOT indicate start of the restore process
        // once CHECK_LAST_RTN_TIMESTAMP is requested
        verify(mStrControllerMock, never()).setRestoreStarted();

        // verify that the value returned from RtnSaver.loadRtnTime is put to data bundle
        // and sent to a client
        verify(mBundleMock).putLong(EXTRA_TIME, retrievedTimestamp);
        verifyStatic(Utils.class);
        Utils.sendMessage(any(), eq(mBundleMock), anyInt(), anyInt(), anyInt(), anyInt());
    }

    private void verifyRestoreCommon() throws Exception {
        // restore process must be started (and related routines) in all cases
        // regardless of the result of HMI_RTN, or APP_RTN, or CPD_RTN.
        verify(mUninstallerMock).uninstallAll(true);
        verify(mAppManagerDrmMock).deleteDRMProperties();
        verify(mRestoreApplicationMock).restore();
    }

    /** Must be invoked BEFORE any custom verification cases */
    private void verifyNotInterruptedRestore(long timestamp) throws Exception {
        verifyRestoreCommon();

        // if the restore has been completed, timestamp must be stored
        verify(mRtnSaverMock).saveRtnTime(timestamp);
        // firstBoot flag should be cleared prior to the Restore
        verify(mFirstBootSaverMock).clearData();
        // saved LID data also should be cleared before the Restore
        verify(mConfigurationSaverMock).clearData();
    }

    /** Must be invoked BEFORE any custom verification cases */
    private void verifyInterruptedRestore() throws Exception {
        verifyRestoreCommon();
    }

    /** Must be invoked BEFORE any custom verification cases */
    private void verifyTbmEstablishedComm(boolean commResult, int[] tbmResetRequestTypeArr,
            Thread tbmResponseThread)
                    throws Exception {
        // verify that tbmReset has been requested if communication has been established
        for (int tbmResetType : tbmResetRequestTypeArr) {
            verify(mTbmControllerMock).tbmReset(tbmResetType);
        }

        // verify that a message that corresponds to the result of tbm comm is sent to a user
        verifyStatic(Utils.class);
        Utils.sendMessage(any(), any(), anyInt(),
                commResult ? eq(AppManager.RESULT_OK) : eq(AppManager.RESULT_NOK),
                commResult ? eq(AppManager.ERROR_NONE) : eq(AppManager.ERROR_INTENT_FAILURE),
                eq(Utils.CREATE_MESSAGE));

        // verify that the communication channel with TBM is closed
        // once the rtn request has been processed (regardless of its result)
        verify(mTbmControllerMock).unregisterResetCallback(mResetCb);

        // wait for completion of the thread that is responsible for sending responses from the TBM
        // not to interfere with execution of next tests
        tbmResponseThread.join();
    }

    private RtnExecutor createInstance() {
        try {
            Constructor<RtnExecutor> constructor = RtnExecutor.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Exception e) {
            Assert.fail("Exception has been thrown during creation of "
                    + "an object of the RtnExecutor");
        }

        return null;
    }

    private void invokeExecuteRtnMethod(ERequestType requestType) throws Exception {
        invokeExecuteRtnMethod(requestType, mIntentMock);
    }

    // mThreadPoolExecutor and TbmControllerManager require being mocked to properly execute
    // unit tests and the constructor of the RtnExecutor is invoked only once in the static context
    // (that is unreachable for Mockito/PowerMockito) because RtnExecutor is an early
    // initializing singleton. It means that we need to use Reflection API to create the instance
    // in runtime to get the mentioned dependencies mocked.
    private void invokeExecuteRtnMethod(ERequestType requestType, Intent intent) throws Exception {
        RtnExecutor instance = createInstance();

        instance.execute(intent, requestType);
        try {
            mExecuteRtnRunnable.run();
        } catch (ClassCastException e) {
            Assert.fail("Invalid extras are put to an input intent."
                    + " \"AppManager.EXTRA_CALLBACK\" cannot be cast to Messenger");
        } catch (NullPointerException e) {
            Assert.fail("Input intent must not be null.");
        }
        instance.terminate();
    }

    @Test
    public void REF_8356_UT_001_cancelAllRtns_allScheduledRtnsMustBeCancelled() throws Exception {
        mockStatic(Executors.class);
        when(Executors.newSingleThreadExecutor()).thenReturn(mThreadPoolMock);

        createInstance().cancelAllRtns();

        verify(mThreadPoolMock).shutdownNow();
    }

    @Test
    public void REF_8356_UT_002_getInstance_nonNullInstanceIsReturned() throws Exception {
        RtnExecutor instance = RtnExecutor.getInstance();

        Assert.assertNotNull(instance);
    }

    @Test
    public void REF_8356_UT_003_execute_invalidIntentIsPassedWhichDoesNotHaveRequiredExtras()
            throws Exception {
        // this test case is relevant for every type of ERequestType, but CHECK_LAST_RTN_TIMESTAMP
        // is chosen as the easiest to verify this test case
        ERequestType requestType = ERequestType.CHECK_LAST_RTN_TIMESTAMP;

        initEnvCommon(0);
        initEnvCheckLastTimestamp(0);

        // override behavior defined in the "initEnvCommon"
        // no need in additional checking because "getIntExtra" forces users to specify default
        // value that is considered valid
        // when(initEnvCommon_intentMock.getIntExtra(AppManager.EXTRA_REQUEST_CODE, 0)).thenReturn(0);
        // "null" objects are returned if extras are not found
        // (according to the reference docs of android.os.Intent)
        when(mIntentMock.getParcelableExtra(EXTRA_CALLBACK)).thenReturn(null);

        invokeExecuteRtnMethod(requestType);

        // verify that this unit is resistant against invalid input
        // and does not transfer invalid data to other units
        verifyStatic(Utils.class, never());
        Utils.sendMessage(any(), any(), anyInt(), anyInt(), anyInt(), anyInt());
    }

    @Test
    public void REF_8356_UT_004_execute_invalidIntentIsPassedWhichEqualsNull()
            throws Exception {
        // this test case is relevant for every type of ERequestType,
        // but CHECK_LAST_RTN_TIMESTAMP is chosen as the easiest to verify this test case
        ERequestType requestType = ERequestType.CHECK_LAST_RTN_TIMESTAMP;

        initEnvCommon(0);
        initEnvCheckLastTimestamp(0);

        invokeExecuteRtnMethod(requestType, null);

        // verify that this unit is resistant against invalid input and does not transfer
        // invalid data to other units
        verifyStatic(Utils.class, never());
        Utils.sendMessage(any(), any(), anyInt(), anyInt(), anyInt(), anyInt());
    }

    @Test
    public void REF_8356_UT_005_execute_invalidIntentIsPassedWhichIsNotMessengerObject()
            throws Exception {
        // this test case is relevant for every type of ERequestType,
        // but CHECK_LAST_RTN_TIMESTAMP is chosen as the easiest to verify this test case
        ERequestType requestType = ERequestType.CHECK_LAST_RTN_TIMESTAMP;

        initEnvCommon(0);
        initEnvCheckLastTimestamp(0);

        // override behavior defined in the "initEnvCommon"
        // Bundle implements Parcelable interface, so, can be put to extras.
        // In this case, Bundle is considered as an invalid input
        // since only Messenger objects are expected.
        when(mIntentMock.getParcelableExtra(EXTRA_CALLBACK)).thenReturn(mBundleMock);

        invokeExecuteRtnMethod(requestType);

        // verify that this unit is resistant against invalid input
        // and does not transfer invalid data to other units
        verifyStatic(Utils.class, never());
        Utils.sendMessage(any(), any(), anyInt(), anyInt(), anyInt(), anyInt());
    }

    @Test
    public void REF_8356_UT_006_checkLastRtnTimestamp_validTimestampWhichIsPositiveNumIsRetrieved()
            throws Exception {
        ERequestType requestType = ERequestType.CHECK_LAST_RTN_TIMESTAMP;
        long retrievedTimestamp = 75558;

        initEnvCommon(REQUEST_CODE);
        initEnvCheckLastTimestamp(retrievedTimestamp);

        invokeExecuteRtnMethod(requestType);

        verifyCheckLastTimestamp(retrievedTimestamp);

        // verify that the successful status is set for a response
        // if valid timestamp has been retrieved
        verifyStatic(Utils.class);
        Utils.sendMessage(any(), any(), anyInt(), eq(RESULT_OK), eq(ERROR_NONE), anyInt());

        verifyCommon(requestType, REQUEST_CODE);
    }

    @Test
    public void REF_8356_UT_007_checkLastRtnTimestamp_invalidTimestampWhichEqualsZeroIsRetrieved()
            throws Exception {
        ERequestType requestType = ERequestType.CHECK_LAST_RTN_TIMESTAMP;
        long retrievedTimestamp = 0;

        initEnvCommon(REQUEST_CODE);
        initEnvCheckLastTimestamp(retrievedTimestamp);

        invokeExecuteRtnMethod(requestType);

        verifyCheckLastTimestamp(retrievedTimestamp);

        // verify that the failure status is set for a response
        // if invalid timestamp has been retrieved
        verifyStatic(Utils.class);
        Utils.sendMessage(any(), any(), anyInt(), eq(RESULT_NOK), eq(ERROR_INTENT_FAILURE),
                anyInt());

        verifyCommon(requestType, REQUEST_CODE);
    }

    @Test
    public void REF_8356_UT_008_checkLastRtnTimestamp_invalidTimestampWhichIsNegativeNumIsRetrieved()
            throws Exception {
        ERequestType requestType = ERequestType.CHECK_LAST_RTN_TIMESTAMP;
        long retrievedTimestamp = -76;

        initEnvCommon(REQUEST_CODE);
        initEnvCheckLastTimestamp(retrievedTimestamp);

        invokeExecuteRtnMethod(requestType);

        verifyCheckLastTimestamp(retrievedTimestamp);

        // verify that the failure status is set for a response
        // if invalid timestamp has been retrieved
        verifyStatic(Utils.class);
        Utils.sendMessage(any(), any(), anyInt(), eq(RESULT_NOK), eq(ERROR_INTENT_FAILURE),
                anyInt());

        verifyCommon(requestType, REQUEST_CODE);
    }

    @Test
    public void REF_8356_UT_009_hmiRtn_restoreIsNotInterrupted() throws Exception {
        ERequestType requestType = ERequestType.HMI_RTN;

        initEnvCommon(REQUEST_CODE);
        initEnvRestore(false, RTN_TIMESTAMP);

        invokeExecuteRtnMethod(requestType);

        verifyNotInterruptedRestore(RTN_TIMESTAMP);

        // verify that OK status has been notified to users
        // if HMI_RTN has been finished successfully
        verifyStatic(Utils.class);
        Utils.sendMessage(any(), any(), anyInt(), eq(RESULT_OK), eq(ERROR_NONE), anyInt());

        verifyCommon(requestType, REQUEST_CODE);
    }

    @Test
    public void REF_8356_UT_010_hmiRtn_restoreIsInterrupted() throws Exception {
        ERequestType requestType = ERequestType.HMI_RTN;

        initEnvCommon(REQUEST_CODE);
        initEnvRestore(true, RTN_TIMESTAMP);

        invokeExecuteRtnMethod(requestType);

        verifyInterruptedRestore();

        // verify that NOK status has been notified to users if HMI_RTN has been suspended
        // (restore procedure, specifically)
        verifyStatic(Utils.class);
        Utils.sendMessage(any(), any(), anyInt(), eq(RESULT_NOK), eq(ERROR_INTENT_FAILURE),
                anyInt());

        verifyCommon(requestType, REQUEST_CODE);
    }

    @Test
    public void REF_8356_UT_011_appRtn_connectionIsNotEstablished_restoreIsNotInterrupted()
            throws Exception {
        ERequestType requestType = ERequestType.APP_RTN;

        initEnvCommon(REQUEST_CODE);
        initEnvRestore(false, RTN_TIMESTAMP);
        initEnvTbmComm(false);

        invokeExecuteRtnMethod(requestType);

        // verify that apps restore process has been initiated and successfully finished even
        // if communication has not been established
        verifyNotInterruptedRestore(RTN_TIMESTAMP);

        verifyCommon(requestType, REQUEST_CODE);
    }

    @Test
    public void REF_8356_UT_012_appRtn_connectionIsNotEstablished_restoreIsInterrupted()
            throws Exception {
        ERequestType requestType = ERequestType.APP_RTN;

        initEnvCommon(REQUEST_CODE);
        initEnvRestore(true, RTN_TIMESTAMP);
        initEnvTbmComm(false);

        invokeExecuteRtnMethod(requestType);

        // verify that apps restore process has been initiated and successfully finished
        // even if communication has not been established
        verifyInterruptedRestore();

        verifyCommon(requestType, REQUEST_CODE);
    }

    @Test
    public void REF_8356_UT_013_appRtn_connectionIsNotEstablishedDueToPropertyNotSupportedException_restoreIsNotInterrupted()
            throws Exception {
        ERequestType requestType = ERequestType.APP_RTN;

        initEnvCommon(REQUEST_CODE);
        initEnvRestore(false, RTN_TIMESTAMP);
        initEnvTbmComm(false);

        // override behavior of initEnvTbmComm
        doThrow(PropertyNotSupported.class).when(mTbmControllerMock)
                .registerResetCallback(any());

        invokeExecuteRtnMethod(requestType);

        // verify that apps restore process has been initiated and successfully finished
        // even if communication has not been established
        verifyNotInterruptedRestore(RTN_TIMESTAMP);

        verifyCommon(requestType, REQUEST_CODE);
    }

    @Test
    public void REF_8356_UT_014_appRtn_connectionIsEstablished_tbmRespondedSuccess_connectionIsNotClosedDueToPropertyNotSupportedException_restoreIsNotInterrupted()
            throws Exception {
        ERequestType requestType = ERequestType.APP_RTN;

        initEnvCommon(REQUEST_CODE);
        initEnvRestore(false, RTN_TIMESTAMP);
        initEnvTbmComm(true);

        doThrow(PropertyNotSupported.class).when(mTbmControllerMock)
                .unregisterResetCallback(any());

        when(mTbmControllerMock.tbmReset(ITBMController.TYPE_RESET_RESTORE_APP)).thenReturn(true);

        Thread tbmResponseThread = new Thread(() -> {
            try {
                // emulates an asynchronous response from the TBM.
                // This value must be less than TBM_COMM_TIMEOUT.
                Thread.sleep(ACCEPTABLE_RESPONSE_TIME);
                mResetCb.onResetAckReceived(TYPE_RESET_RESTORE_APP);
            } catch (Exception e) {
                Assert.fail("Something very bad happened...");
            }
        });
        tbmResponseThread.start();
        invokeExecuteRtnMethod(requestType);

        // verify that TYPE_RESET_RESTORE_APP has been requested and successful
        // response was obtained from TBM.
        // As a result, "true" must be notified to a user.
        verifyTbmEstablishedComm(true, new int[] {TYPE_RESET_RESTORE_APP},
                tbmResponseThread);

        // verify that apps restore process has been initiated and successfully finished
        verifyNotInterruptedRestore(RTN_TIMESTAMP);

        verifyCommon(requestType, REQUEST_CODE);
    }

    @Test
    public void REF_8356_UT_015_appRtn_connectionIsEstablished_tbmRespondedSuccess_restoreIsNotInterrupted()
            throws Exception {
        ERequestType requestType = ERequestType.APP_RTN;

        initEnvCommon(REQUEST_CODE);
        initEnvRestore(false, RTN_TIMESTAMP);
        initEnvTbmComm(true);

        when(mTbmControllerMock.tbmReset(ITBMController.TYPE_RESET_RESTORE_APP)).thenReturn(true);

        Thread tbmResponseThread = new Thread(() -> {
            try {
                // emulates an asynchronous response from the TBM.
                // This value must be less than TBM_COMM_TIMEOUT.
                Thread.sleep(ACCEPTABLE_RESPONSE_TIME);
                mResetCb.onResetAckReceived(TYPE_RESET_RESTORE_APP);
            } catch (Exception e) {
                Assert.fail("Something very bad happened...");
            }
        });
        tbmResponseThread.start();
        invokeExecuteRtnMethod(requestType);

        // verify that TYPE_RESET_RESTORE_APP has been requested
        // and successful response was obtained from TBM.
        // As a result, "true" must be notified to a user.
        verifyTbmEstablishedComm(true, new int[] {TYPE_RESET_RESTORE_APP},
                tbmResponseThread);

        // verify that apps restore process has been initiated and successfully finished
        verifyNotInterruptedRestore(RTN_TIMESTAMP);

        verifyCommon(requestType, REQUEST_CODE);
    }

    @Test
    public void REF_8356_UT_016_appRtn_connectionIsEstablished_InterruptedExceptionOccurredWhileWaitingForTbmResponse_restoreIsNotInterrupted()
            throws Exception {
        // Since Thread.currentThread().interrupt(); is invoked inside this test case,
        // it must be run in a separate thread not to interfere main thread of this test suit
        Thread t = new Thread(() -> {
            try {
                ERequestType requestType = ERequestType.APP_RTN;

                initEnvCommon(REQUEST_CODE);
                initEnvRestore(false, RTN_TIMESTAMP);
                initEnvTbmComm(true);

                when(mTbmControllerMock.tbmReset(ITBMController.TYPE_RESET_RESTORE_APP)).thenReturn(true);

                CountDownLatch countDownLatchSpy = spy(new CountDownLatch(1));
                whenNew(CountDownLatch.class).withArguments(1)
                        .thenReturn(countDownLatchSpy);
                doThrow(InterruptedException.class).when(countDownLatchSpy)
                        .await(anyLong(), any());

                Thread tbmResponseThread = new Thread(() -> {
                    try {
                        // we do not expect response from TBM once InterruptedException
                        // has occurred indeed, the response is still can be received
                        // since callback is valid, but timings are tight
                        // and we do not consider it as a use case
                    } catch (Exception e) {
                        Assert.fail("Something very bad happened...");
                    }
                });
                tbmResponseThread.start();

                invokeExecuteRtnMethod(requestType);

                // verify that apps restore process has been initiated and successfully finished
                // despite the result of TBM comm
                verifyNotInterruptedRestore(RTN_TIMESTAMP);

                verifyCommon(requestType, REQUEST_CODE);

                MockRepository.remove(CountDownLatch.class);
            } catch (Exception e) {
                Assert.fail("Something very bad happened...");
            }
        });

        t.start();
        t.join();
    }

    @Test
    public void REF_8356_UT_017_appRtn_connectionIsEstablished_tbmRespondedFailure_and_restore_is_not_interrupted()
            throws Exception {
        ERequestType requestType = ERequestType.APP_RTN;

        initEnvCommon(REQUEST_CODE);
        initEnvRestore(false, RTN_TIMESTAMP);
        initEnvTbmComm(true);

        Thread tbmResponseThread = new Thread(() -> {
            try {
                // emulates an asynchronous response from the TBM.
                // This value must be lesser than TBM_COMM_TIMEOUT.
                Thread.sleep(ACCEPTABLE_RESPONSE_TIME);
                mResetCb.onResetFail(TYPE_RESET_RESTORE_APP);
            } catch (Exception e) {
                Assert.fail("Something very bad happened...");
            }
        });
        tbmResponseThread.start();
        invokeExecuteRtnMethod(requestType);

        // verify that TYPE_RESET_RESTORE_APP has been requested
        // but failure result was obtained from TBM.
        // As a result, "false" must be notified to a user.
        verifyTbmEstablishedComm(false, new int[] {TYPE_RESET_RESTORE_APP},
                tbmResponseThread);

        // verify that apps restore process has been initiated and successfully finished
        verifyNotInterruptedRestore(RTN_TIMESTAMP);

        verifyCommon(requestType, REQUEST_CODE);
    }

    @Test
    public void REF_8356_UT_018_appRtn_connectionIsEstablished_tbmNotResponded_restoreIsNotInterrupted()
            throws Exception {
        ERequestType requestType = ERequestType.APP_RTN;

        initEnvCommon(REQUEST_CODE);
        initEnvRestore(false, RTN_TIMESTAMP);
        initEnvTbmComm(true);

        Thread tbmResponseThread = new Thread(() -> {
            try {
                // emulates an asynchronous response from the TBM.
                // This value must be greater than TBM_COMM_TIMEOUT to trigger timeout.
                Thread.sleep(UNACCEPTABLE_RESPONSE_TIME);
                mResetCb.onResetAckReceived(TYPE_RESET_RESTORE_APP);
            } catch (Exception e) {
                Assert.fail("Something very bad happened...");
            }
        });
        tbmResponseThread.start();
        invokeExecuteRtnMethod(requestType);

        // verify that apps restore process has been initiated and successfully finished
        verifyNotInterruptedRestore(RTN_TIMESTAMP);

        // verify that TYPE_RESET_RESTORE_APP has been requested but
        // no response from TBM was obtained.
        // As a result, "false" must be notified to a user.
        verifyTbmEstablishedComm(false, new int[] {TYPE_RESET_RESTORE_APP},
                tbmResponseThread);

        verifyCommon(requestType, REQUEST_CODE);
    }

    @Test
    public void REF_8356_UT_019_appRtn_connectionIsEstablished_tbmNotRespondedDueToPropertyNotSupportedExceptionOnTbmResetRequest_restoreIsNotInterrupted()
            throws Exception {
        ERequestType requestType = ERequestType.APP_RTN;

        initEnvCommon(REQUEST_CODE);
        initEnvRestore(false, RTN_TIMESTAMP);
        initEnvTbmComm(true);

        doThrow(PropertyNotSupported.class).when(mTbmControllerMock).tbmReset(anyInt());

        Thread tbmResponseThread = new Thread(() -> {
            try {
                // TBM will not respond due to PropertyNotSupportedException
            } catch (Exception e) {
                Assert.fail("Something very bad happened...");
            }
        });
        tbmResponseThread.start();
        invokeExecuteRtnMethod(requestType);

        // verify that apps restore process has been initiated and successfully finished
        verifyNotInterruptedRestore(RTN_TIMESTAMP);

        verifyCommon(requestType, REQUEST_CODE);
    }

    @Test
    public void REF_8356_UT_020_cpdRtn_connectionIsNotEstablished_restoreIsNotInterrupted()
            throws Exception {
        ERequestType requestType = ERequestType.CLEAR_PERSONAL_DATA_RTN;

        initEnvCommon(REQUEST_CODE);
        initEnvRestore(false, RTN_TIMESTAMP);
        initEnvTbmComm(false);

        invokeExecuteRtnMethod(requestType);

        // verify that apps restore process has been initiated and successfully finished even
        // if communication has not been established
        verifyNotInterruptedRestore(RTN_TIMESTAMP);

        verifyCommon(requestType, REQUEST_CODE);
    }

    @Test
    public void REF_8356_UT_021_cpdRtn_connectionIsNotEstablished_restoreIsInterrupted()
            throws Exception {
        ERequestType requestType = ERequestType.CLEAR_PERSONAL_DATA_RTN;

        initEnvCommon(REQUEST_CODE);
        initEnvRestore(true, RTN_TIMESTAMP);
        initEnvTbmComm(false);

        invokeExecuteRtnMethod(requestType);

        // verify that apps restore process has been initiated and successfully finished
        // even if communication has not been established
        verifyInterruptedRestore();

        verifyCommon(requestType, REQUEST_CODE);
    }

    @Test
    public void REF_8356_UT_022_cpdRtn_connectionIsEstablished_tbmRespondedSuccessForCpdResetRequest_tbmRespondedSuccessForAppResetRequest_restoreIsNotInterrupted()
            throws Exception {
        ERequestType requestType = ERequestType.CLEAR_PERSONAL_DATA_RTN;

        initEnvCommon(REQUEST_CODE);
        initEnvRestore(false, RTN_TIMESTAMP);
        initEnvTbmComm(true);

        when(mTbmControllerMock.tbmReset(ITBMController.TYPE_RESET_RESTORE_APP)).thenReturn(true);
        when(mTbmControllerMock.tbmReset(ITBMController.TYPE_RESET_CLEAR_PERSONAL_DATA))
                .thenReturn(true);

        Thread tbmResponseThread = new Thread(() -> {
            try {
                // emulates an asynchronous response from the TBM.
                Thread.sleep(ACCEPTABLE_RESPONSE_TIME);
                mResetCb.onResetAckReceived(TYPE_RESET_CLEAR_PERSONAL_DATA);

                Thread.sleep(ACCEPTABLE_RESPONSE_TIME);
                mResetCb.onResetAckReceived(TYPE_RESET_RESTORE_APP);
            } catch (Exception e) {
                Assert.fail("Something very bad happened...");
            }
        });
        tbmResponseThread.start();
        invokeExecuteRtnMethod(requestType);

        // verify that both TYPE_RESET_CLEAR_PERSONAL_DATA and TYPE_RESET_RESTORE_APP
        // have been requested and successful responses have
        // been obtained from TBM for both requests.
        // As a result, "true" must be notified to a user.
        verifyTbmEstablishedComm(true,
                new int[] {TYPE_RESET_CLEAR_PERSONAL_DATA, TYPE_RESET_RESTORE_APP},
                        tbmResponseThread);

        // verify that apps restore process has been initiated and successfully finished
        verifyNotInterruptedRestore(RTN_TIMESTAMP);

        verifyCommon(requestType, REQUEST_CODE);
    }

    @Test
    public void REF_8356_UT_023_cpdRtn_connectionIsEstablished_tbmRespondedSuccessForCpdResetRequest_tbmRespondedWithUnknownResetCode_restoreIsNotInterrupted()
            throws Exception {
        ERequestType requestType = ERequestType.CLEAR_PERSONAL_DATA_RTN;

        initEnvCommon(REQUEST_CODE);
        initEnvRestore(false, RTN_TIMESTAMP);
        initEnvTbmComm(true);

        Thread tbmResponseThread = new Thread(() -> {
            try {
                // emulates an asynchronous response from the TBM.
                Thread.sleep(ACCEPTABLE_RESPONSE_TIME);
                mResetCb.onResetAckReceived(TYPE_RESET_UNKNOWN);
            } catch (Exception e) {
                Assert.fail("Something very bad happened...");
            }
        });
        tbmResponseThread.start();
        invokeExecuteRtnMethod(requestType);

        // verify that TYPE_RESET_CLEAR_PERSONAL_DATA has been requested
        // and successful responses have been obtained from TBM.
        // But since TBM has passed unknown tbmReset code in the response
        // for TYPE_RESET_CLEAR_PERSONAL_DATA request, TYPE_RESET_RESTORE_APP was not requested
        // and "false" must be notified to a user.
        verifyTbmEstablishedComm(false,
                new int[] {TYPE_RESET_CLEAR_PERSONAL_DATA}, tbmResponseThread);

        // verify that apps restore process has been initiated and successfully finished
        verifyNotInterruptedRestore(RTN_TIMESTAMP);

        verifyCommon(requestType, REQUEST_CODE);
    }

    @Test
    public void REF_8356_UT_024_cpdRtn_connectionIsEstablished_tbmRespondedFailureForCpdResetRequest_tbmRespondedWithUnknownResetCode_restoreIsNotInterrupted()
            throws Exception {
        ERequestType requestType = ERequestType.CLEAR_PERSONAL_DATA_RTN;

        initEnvCommon(REQUEST_CODE);
        initEnvRestore(false, RTN_TIMESTAMP);
        initEnvTbmComm(true);

        Thread tbmResponseThread = new Thread(() -> {
            try {
                // emulates an asynchronous response from the TBM.
                Thread.sleep(ACCEPTABLE_RESPONSE_TIME);
                mResetCb.onResetFail(TYPE_RESET_UNKNOWN);
            } catch (Exception e) {
                Assert.fail("Something very bad happened...");
            }
        });
        tbmResponseThread.start();
        invokeExecuteRtnMethod(requestType);

        // verify that TYPE_RESET_CLEAR_PERSONAL_DATA has been requested and failure responses have
        // been obtained from TBM. But since TBM has passed unknown tbmReset code
        // in the response for TYPE_RESET_CLEAR_PERSONAL_DATA request,
        // TYPE_RESET_RESTORE_APP was not requested and "false" must be notified to a user.
        verifyTbmEstablishedComm(false,
                new int[] {TYPE_RESET_CLEAR_PERSONAL_DATA}, tbmResponseThread);

        // verify that apps restore process has been initiated and successfully finished
        verifyNotInterruptedRestore(RTN_TIMESTAMP);

        verifyCommon(requestType, REQUEST_CODE);
    }

    @Test
    public void REF_8356_UT_025_cpdRtn_connectionIsEstablished_tbmRespondedFailureForCpdResetRequest_tbmRespondedFailureForAppResetRequest_restoreIsNotInterrupted()
            throws Exception {
        ERequestType requestType = ERequestType.CLEAR_PERSONAL_DATA_RTN;

        initEnvCommon(REQUEST_CODE);
        initEnvRestore(false, RTN_TIMESTAMP);
        initEnvTbmComm(true);

        when(mTbmControllerMock.tbmReset(ITBMController.TYPE_RESET_RESTORE_APP)).thenReturn(true);
        when(mTbmControllerMock.tbmReset(ITBMController.TYPE_RESET_CLEAR_PERSONAL_DATA))
                .thenReturn(true);

        Thread tbmResponseThread = new Thread(() -> {
            try {
                // emulates an asynchronous response from the TBM.
                Thread.sleep(ACCEPTABLE_RESPONSE_TIME);
                mResetCb.onResetFail(TYPE_RESET_CLEAR_PERSONAL_DATA);

                Thread.sleep(ACCEPTABLE_RESPONSE_TIME);
                mResetCb.onResetFail(TYPE_RESET_RESTORE_APP);
            } catch (Exception e) {
                Assert.fail("Something very bad happened...");
            }
        });
        tbmResponseThread.start();
        invokeExecuteRtnMethod(requestType);

        // verify that both TYPE_RESET_CLEAR_PERSONAL_DATA and TYPE_RESET_RESTORE_APP have been
        // but failure responses were obtained for both of them.
        // As a result, "false" must be notified to a user.
        verifyTbmEstablishedComm(false,
                new int[] {TYPE_RESET_CLEAR_PERSONAL_DATA, TYPE_RESET_RESTORE_APP},
                        tbmResponseThread);

        // verify that apps restore process has been initiated and successfully finished
        verifyNotInterruptedRestore(RTN_TIMESTAMP);

        verifyCommon(requestType, REQUEST_CODE);
    }

    @Test
    public void REF_8356_UT_026_cpdRtn_connectionIsEstablished_tbmRespondedSuccessForCpdResetRequest_tbmRespondedFailureForAppResetRequest_restoreIsNotInterrupted()
            throws Exception {
        ERequestType requestType = ERequestType.CLEAR_PERSONAL_DATA_RTN;

        initEnvCommon(REQUEST_CODE);
        initEnvRestore(false, RTN_TIMESTAMP);
        initEnvTbmComm(true);

        when(mTbmControllerMock.tbmReset(ITBMController.TYPE_RESET_RESTORE_APP)).thenReturn(true);
        when(mTbmControllerMock.tbmReset(ITBMController.TYPE_RESET_CLEAR_PERSONAL_DATA))
                .thenReturn(true);

        Thread tbmResponseThread = new Thread(() -> {
            try {
                // emulates an asynchronous response from the TBM.
                Thread.sleep(ACCEPTABLE_RESPONSE_TIME);
                mResetCb.onResetAckReceived(TYPE_RESET_CLEAR_PERSONAL_DATA);

                Thread.sleep(ACCEPTABLE_RESPONSE_TIME);
                mResetCb.onResetFail(TYPE_RESET_RESTORE_APP);
            } catch (Exception e) {
                Assert.fail("Something very bad happened...");
            }
        });
        tbmResponseThread.start();
        invokeExecuteRtnMethod(requestType);

        // verify that both TYPE_RESET_CLEAR_PERSONAL_DATA and TYPE_RESET_RESTORE_APP have been
        // but failure response was obtained for TYPE_RESET_RESTORE_APP.
        // As a result, "false" must be notified to a user.
        verifyTbmEstablishedComm(false,
                new int[] {TYPE_RESET_CLEAR_PERSONAL_DATA, TYPE_RESET_RESTORE_APP},
                        tbmResponseThread);

        // verify that apps restore process has been initiated and successfully finished
        verifyNotInterruptedRestore(RTN_TIMESTAMP);

        verifyCommon(requestType, REQUEST_CODE);
    }

    @Test
    public void REF_8356_UT_027_cpdRtn_connectionIsEstablished_tbmRespondedFailureForCpdResetRequest_tbmRespondedSuccessForAppResetRequest_restoreIsNotInterrupted()
            throws Exception {
        ERequestType requestType = ERequestType.CLEAR_PERSONAL_DATA_RTN;

        initEnvCommon(REQUEST_CODE);
        initEnvRestore(false, RTN_TIMESTAMP);
        initEnvTbmComm(true);

        when(mTbmControllerMock.tbmReset(ITBMController.TYPE_RESET_RESTORE_APP)).thenReturn(true);
        when(mTbmControllerMock.tbmReset(ITBMController.TYPE_RESET_CLEAR_PERSONAL_DATA))
                .thenReturn(true);

        Thread tbmResponseThread = new Thread(() -> {
            try {
                // emulates an asynchronous response from the TBM.
                Thread.sleep(ACCEPTABLE_RESPONSE_TIME);
                mResetCb.onResetFail(TYPE_RESET_CLEAR_PERSONAL_DATA);

                Thread.sleep(ACCEPTABLE_RESPONSE_TIME);
                mResetCb.onResetAckReceived(TYPE_RESET_RESTORE_APP);
            } catch (Exception e) {
                Assert.fail("Something very bad happened...");
            }
        });
        tbmResponseThread.start();
        invokeExecuteRtnMethod(requestType);

        // verify that both TYPE_RESET_CLEAR_PERSONAL_DATA and TYPE_RESET_RESTORE_APP have been
        // but failure response was obtained for TYPE_RESET_CLEAR_PERSONAL_DATA.
        // As a result, "false" must be notified to a user.
        verifyTbmEstablishedComm(false,
                new int[] {TYPE_RESET_CLEAR_PERSONAL_DATA, TYPE_RESET_RESTORE_APP},
                        tbmResponseThread);

        // verify that apps restore process has been initiated and successfully finished
        verifyNotInterruptedRestore(RTN_TIMESTAMP);

        verifyCommon(requestType, REQUEST_CODE);
    }

    @Test
    public void REF_8356_UT_028_cpdRtn_connectionIsEstablished_tbmNotRespondedForCpdResetRequest_restoreIsNotInterrupted()
            throws Exception {
        ERequestType requestType = ERequestType.CLEAR_PERSONAL_DATA_RTN;

        initEnvCommon(REQUEST_CODE);
        initEnvRestore(false, RTN_TIMESTAMP);
        initEnvTbmComm(true);

        Thread tbmResponseThread = new Thread(() -> {
            try {
                // emulates an asynchronous response from the TBM.
                // This value must be greater than TBM_COMM_TIMEOUT to trigger timeout.
                Thread.sleep(UNACCEPTABLE_RESPONSE_TIME);
                mResetCb.onResetAckReceived(TYPE_RESET_CLEAR_PERSONAL_DATA);
            } catch (Exception e) {
                Assert.fail("Something very bad happened...");
            }
        });
        tbmResponseThread.start();
        invokeExecuteRtnMethod(requestType);

        // verify that apps restore process has been initiated and successfully finished
        verifyNotInterruptedRestore(RTN_TIMESTAMP);

        // verify that TYPE_RESET_CLEAR_PERSONAL_DATA has been requested
        // but TYPE_RESET_RESTORE_APP has not been requested
        // since no response was obtained from TBM for TYPE_RESET_CLEAR_PERSONAL_DATA request.
        // As a result, "false" must be notified to a user.
        verifyTbmEstablishedComm(false, new int[] {TYPE_RESET_CLEAR_PERSONAL_DATA},
                tbmResponseThread);

        verifyCommon(requestType, REQUEST_CODE);
    }

    @Test
    public void REF_8356_UT_029_cpdRtn_connectionIsEstablished_tbmRespondedForCpdResetRequest_tbmNotRespondedForAppResetRequest_restoreIsNotInterrupted()
            throws Exception {
        ERequestType requestType = ERequestType.CLEAR_PERSONAL_DATA_RTN;

        initEnvCommon(REQUEST_CODE);
        initEnvRestore(false, RTN_TIMESTAMP);
        initEnvTbmComm(true);

        when(mTbmControllerMock.tbmReset(ITBMController.TYPE_RESET_RESTORE_APP)).thenReturn(true);
        when(mTbmControllerMock.tbmReset(ITBMController.TYPE_RESET_CLEAR_PERSONAL_DATA))
                .thenReturn(true);

        Thread tbmResponseThread = new Thread(() -> {
            try {
                // emulates an asynchronous response from the TBM.
                Thread.sleep(ACCEPTABLE_RESPONSE_TIME);
                mResetCb.onResetAckReceived(TYPE_RESET_CLEAR_PERSONAL_DATA);

                Thread.sleep(UNACCEPTABLE_RESPONSE_TIME);
                mResetCb.onResetAckReceived(TYPE_RESET_RESTORE_APP);
            } catch (Exception e) {
                Assert.fail("Something very bad happened...");
            }
        });
        tbmResponseThread.start();
        invokeExecuteRtnMethod(requestType);

        // verify that apps restore process has been initiated and successfully finished
        verifyNotInterruptedRestore(RTN_TIMESTAMP);

        // verify that both TYPE_RESET_CLEAR_PERSONAL_DATA and TYPE_RESET_RESTORE_APP
        // have been requested but TBM has not responded for TYPE_RESET_RESTORE_APP
        // (and did response for TYPE_RESET_CLEAR_PERSONAL_DATA).
        // As a result, "false" must be notified to a user.
        verifyTbmEstablishedComm(false,
                new int[] {TYPE_RESET_CLEAR_PERSONAL_DATA, TYPE_RESET_RESTORE_APP},
                        tbmResponseThread);

        verifyCommon(requestType, REQUEST_CODE);
    }

    @Test
    public void REF_8356_UT_030_threadPool_reset() throws Exception {
        ERequestType requestType = ERequestType.APP_RTN;

        initEnvCommon(REQUEST_CODE);
        initEnvRestore(false, RTN_TIMESTAMP);
        initEnvTbmComm(true);

        when(mThreadPoolMock.isShutdown()).thenReturn(true);

        invokeExecuteRtnMethod(requestType);

        // First time is in the static context of during the early loading singleton init
        // (if this method is invoked not first, the number of invocations should be 2,
        // otherwise, it is excepted to be 3)
        // Second time is in the createInstance method.
        // Third time is in the execute method as we expect.
        verifyStatic(Executors.class, atMost(3));
        Executors.newSingleThreadExecutor();
    }

}
