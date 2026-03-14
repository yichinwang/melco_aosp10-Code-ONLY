/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.appmanagerdrm;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Messenger;

import com.fca.uconnectservice.Utils;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;

@PrepareForTest({MLog.class, AsyncTask.class, Messenger.class, Bundle.class, Utils.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "android.os.Bundle"})
public class DrmAsyncTaskBase {

    protected final static int REQUEST_CODE = 1;

    protected final static String DATA = "data";

    @Mock protected AppManagerDRM mAppManagerDrmMock;
    @Mock protected Messenger mMessengerMock;
    @Mock protected Bundle mBundleMock;

    protected void setupBase() {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(AsyncTask.class));

        mockStatic(MLog.class);
        mockStatic(Utils.class);
    }

    protected void verifyOnPostExecute(Answer answer) {
        Bundle bundle = null;
        String data = answer.getData();

        if (data != null) {
            verify(mBundleMock).putString(Intent.EXTRA_TEXT, data);
            bundle = mBundleMock;
        }

        verifyStatic(Utils.class);
        Utils.sendMessage(mMessengerMock, bundle, REQUEST_CODE,
                answer.getResult(), answer.getErrorCode(), Utils.CREATE_HANDLER);
    }

    protected void verifyOnPostExecuteFailed() {
        verifyStatic(Utils.class, never());
        Utils.sendMessage(any(), any(), anyInt(), anyInt(), anyInt(), anyInt());
    }
}
