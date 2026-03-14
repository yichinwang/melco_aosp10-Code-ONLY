package com.mitsubishielectric.ahu.appservice.epm.service.fota;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.fota.IFotaTaskCreator;
import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateRequestResult;
import com.mitsubishielectric.ahu.appservice.lib.epm.IUpdateResultCallback;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.concurrent.Executor;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({UpdateRequestHandler.class, UpdateRequestChecker.class, FotaCallback.class})
public class UpdateRequestHandlerTest {
    @Mock private UpdateRequestChecker mUpdateRequestCheckerMock;

    @Mock private FotaCallback mFotaCallbackMock;

    @Mock private Executor mExecutorMock;

    @Mock private IFotaTaskCreator mTaskCreatorMock;

    @Mock private IUpdateResultCallback mIUpdateResultCallbackMock;

    private UpdateRequestHandler mUpdateRequestHandler;

    private static final String path = "path";

    @Before
    public void setUp() {
        PowerMockito.mockStatic(MLog.class);
        mUpdateRequestHandler =
                new UpdateRequestHandler(
                        mUpdateRequestCheckerMock,
                        mFotaCallbackMock,
                        mExecutorMock,
                        mTaskCreatorMock);
    }

    @Test(expected = NullPointerException.class)
    public void UpdateRequestCheckerIsNull() {
        new UpdateRequestHandler(null, mFotaCallbackMock, mExecutorMock, mTaskCreatorMock);
    }

    @Test(expected = NullPointerException.class)
    public void FotaCallbackIsNull() {
        new UpdateRequestHandler(mUpdateRequestCheckerMock, null, mExecutorMock, mTaskCreatorMock);
    }

    @Test(expected = NullPointerException.class)
    public void mExecutorIsNull() {
        new UpdateRequestHandler(
                mUpdateRequestCheckerMock, mFotaCallbackMock, null, mTaskCreatorMock);
    }

    @Test(expected = NullPointerException.class)
    public void FotaTaskCreatorIsNull() {
        new UpdateRequestHandler(mUpdateRequestCheckerMock, mFotaCallbackMock, mExecutorMock, null);
    }

    @Test
    public void update_success() {

        when(mUpdateRequestCheckerMock.checkUpdateRequest(path))
                .thenReturn(EUpdateRequestResult.NO_ERROR);
        mUpdateRequestHandler.update(path, mIUpdateResultCallbackMock);

        verify(mFotaCallbackMock, times(1)).registerCallback(mIUpdateResultCallbackMock);
        verify(mExecutorMock, times(1)).execute(mTaskCreatorMock.create(path));
    }

    @Test
    public void update_app_error() {

        when(mUpdateRequestCheckerMock.checkUpdateRequest(path))
                .thenReturn(EUpdateRequestResult.APP_ERROR);
        mUpdateRequestHandler.update(path, mIUpdateResultCallbackMock);

        verify(mFotaCallbackMock, times(0)).registerCallback(mIUpdateResultCallbackMock);
        verify(mExecutorMock, times(0)).execute(mTaskCreatorMock.create(path));
    }
}
