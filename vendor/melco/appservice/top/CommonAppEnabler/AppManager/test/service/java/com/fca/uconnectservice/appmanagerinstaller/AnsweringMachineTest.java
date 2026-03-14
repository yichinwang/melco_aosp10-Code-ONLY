/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.appmanagerinstaller;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.pm.PackageInstaller;
import android.os.Bundle;
import android.os.Messenger;
import android.util.SparseArray;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.Utils;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;

@PrepareForTest({MLog.class, AnsweringMachine.class, Messenger.class, Utils.class, Bundle.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
public class AnsweringMachineTest {

    private static final int REQUEST_CODE = 1;
    private static final int ZERO_AMOUNT_OF_APK = 0;
    private static final int NON_ZERO_AMOUNT_OF_APK = 2;
    private static final int SESSION_ID = 3;
    private static final int STATE = 7;
    private static final float PROGRESS_0 = 0.0f;
    private static final float PROGRESS_1 = 1f;
    private static final float PROGRESS_0_5 = 0.5f;
    private static final int ANY_ERROR = -100;

    private static final String PACKAGE_NAME = "com.fca.package";

    @Mock private SparseArray mSparseArrayMock;
    @Mock private Messenger mMessengerMock;
    @Mock private Bundle mBundleMock;

    private final static ArrayList<Integer> ERROR_CODES = new ArrayList<>();

    static {
        ERROR_CODES.add(PackageInstaller.STATUS_FAILURE);
        ERROR_CODES.add(PackageInstaller.STATUS_FAILURE_BLOCKED);
        ERROR_CODES.add(PackageInstaller.STATUS_FAILURE_ABORTED);
        ERROR_CODES.add(PackageInstaller.STATUS_FAILURE_INVALID);
        ERROR_CODES.add(PackageInstaller.STATUS_FAILURE_CONFLICT);
        ERROR_CODES.add(PackageInstaller.STATUS_FAILURE_STORAGE);
        ERROR_CODES.add(PackageInstaller.STATUS_FAILURE_INCOMPATIBLE);

        ERROR_CODES.add(AppManager.ERROR_NO_APPS_LISTED);
        ERROR_CODES.add(AppManager.ERROR_SIGNATURE);
        ERROR_CODES.add(AppManager.ERROR_NO_DRM);
        ERROR_CODES.add(AppManager.ERROR_DRM_GRANTLIST);
        ERROR_CODES.add(AppManager.ERROR_DRM_EXPIRY);
        ERROR_CODES.add(AppManager.ERROR_VEH_NOT_REGISTERED);
        ERROR_CODES.add(AppManager.ERROR_NO_ACTIVE_SUBSCRIPTION);
        ERROR_CODES.add(AppManager.ERROR_PARSE_FILE);
        ERROR_CODES.add(AppManager.ERROR_APK_NOT_FOUND);
        ERROR_CODES.add(AppManager.ERROR_APK_NOT_SIGNED);
        ERROR_CODES.add(AppManager.ERROR_FILESIZE);
        ERROR_CODES.add(AppManager.ERROR_IO);
        ERROR_CODES.add(AppManager.ERROR_INSTALL_CONDITION);
        ERROR_CODES.add(AppManager.ERROR_INTENT_FAILURE);
    };

    @Before
    public void setup() throws Exception {
        mockStatic(Utils.class);
        mockStatic(MLog.class);

        whenNew(Bundle.class).withAnyArguments().thenReturn(mBundleMock);
        whenNew(SparseArray.class).withAnyArguments().thenReturn(mSparseArrayMock);

        when(mSparseArrayMock.get(anyInt())).thenReturn(PACKAGE_NAME);
    }

    @Test
    public void REF_30661_UT_001_addSession() {
        new AnsweringMachine(mMessengerMock, REQUEST_CODE, NON_ZERO_AMOUNT_OF_APK).
                addSession(SESSION_ID, PACKAGE_NAME);

        verify(mSparseArrayMock).append(SESSION_ID, PACKAGE_NAME);
    }

    @Test
    public void REF_30661_UT_002_addSession_packageNull() {
        new AnsweringMachine(mMessengerMock, REQUEST_CODE, NON_ZERO_AMOUNT_OF_APK).
                addSession(SESSION_ID, null);

        verify(mSparseArrayMock).append(SESSION_ID, null);
    }

    @Test
    public void REF_30661_UT_003_onSessionComplete_statusSuccess_nonZeroApkCount()
            throws Exception {
        new AnsweringMachine(mMessengerMock, REQUEST_CODE, NON_ZERO_AMOUNT_OF_APK).
                onSessionComplete(SESSION_ID, STATE, PackageInstaller.STATUS_SUCCESS);

        verifyBundleContent(STATE, new float[]{PROGRESS_0_5, PROGRESS_1}, PACKAGE_NAME);
        verifySendMessage(mMessengerMock, AppManager.RESULT_OK, PackageInstaller.STATUS_SUCCESS);
    }

    @Test
    public void REF_30661_UT_004_onSessionComplete_statusSuccess_zeroApkCount() throws Exception {
        new AnsweringMachine(mMessengerMock, REQUEST_CODE, ZERO_AMOUNT_OF_APK).
                onSessionComplete(SESSION_ID, STATE, PackageInstaller.STATUS_SUCCESS);

        verifyBundleContent(STATE, new float[]{PROGRESS_0, PROGRESS_1}, PACKAGE_NAME);
        verifySendMessage(mMessengerMock, AppManager.RESULT_OK, PackageInstaller.STATUS_SUCCESS);
    }

    @Test
    public void REF_30661_UT_005_onSessionComplete_supportedErrors() throws Exception {
        AnsweringMachine answMachine =
                new AnsweringMachine(mMessengerMock, REQUEST_CODE, ZERO_AMOUNT_OF_APK);

        for (Integer errorCode : ERROR_CODES) {
            answMachine.onSessionComplete(SESSION_ID, STATE, errorCode);
            verifyBundleContent(STATE, new float[]{PROGRESS_0, PROGRESS_1}, PACKAGE_NAME);
            verifySendMessage(mMessengerMock, AppManager.RESULT_NOK, errorCode);

            reset(mBundleMock);
        }
    }

    @Test
    public void REF_30661_UT_006_onSessionComplete_anyError() throws Exception {
        new AnsweringMachine(mMessengerMock, REQUEST_CODE, ZERO_AMOUNT_OF_APK).
                onSessionComplete(SESSION_ID, STATE, ANY_ERROR);

        verifyBundleContent(
                AppManager.STATE_UNKNOWN, new float[]{PROGRESS_0, PROGRESS_1}, PACKAGE_NAME);
        verifySendMessage(mMessengerMock, AppManager.RESULT_UNKNOWN, ANY_ERROR);
    }

    @Test
    public void REF_30661_UT_007_onProgressChanged() throws Exception {
        new AnsweringMachine(mMessengerMock, REQUEST_CODE, ZERO_AMOUNT_OF_APK).
                onProgressChanged(SESSION_ID, STATE, (double)PROGRESS_0);

        verifyBundleContent(STATE, new float[]{PROGRESS_0, PROGRESS_0}, PACKAGE_NAME);
        verifySendMessage(mMessengerMock, AppManager.RESULT_OK, AppManager.ERROR_NONE);
    }

    private void verifySendMessage(Messenger callback, int result, int errorCode) {
        verifyStatic(Utils.class);
        Utils.sendMessage(callback, mBundleMock,
                REQUEST_CODE, result, errorCode, Utils.CREATE_MESSAGE);
    }

    private void verifyBundleContent(int status, float[] progress, String packageName) {
        verify(mBundleMock).putInt(AppManager.EXTRA_STATE, status);
        verify(mBundleMock).putFloatArray(AppManager.EXTRA_PROGRESS, progress);
        verify(mBundleMock).putString(AppManager.EXTRA_PACKAGE_NAME, packageName);
    }
}
