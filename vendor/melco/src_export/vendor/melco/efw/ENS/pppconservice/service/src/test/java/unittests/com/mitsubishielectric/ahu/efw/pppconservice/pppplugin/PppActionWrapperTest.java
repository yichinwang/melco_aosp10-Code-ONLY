package com.mitsubishielectric.ahu.efw.pppconservice.pppplugin;

import static com.mitsubishielectric.ahu.efw.pppconservice.Constants.PROP_PPP_ON_OFF_ACTION_TIMEOUT_MS;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;

import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerBinderAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.PppConnectionCommand;
import com.mitsubishielectric.ahu.efw.pppconservice.Properties;
import java.util.UUID;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

public class PppActionWrapperTest {

    private PppActionWrapper mWrapper;
    private PppConnectionCommand mCommand;
    private int resultToSend;
    private String parameterToSend;
    private ExtNetworkControllerBinderAdapter mBinder;

    @Before
    public void setUp() {
        Properties.set(PROP_PPP_ON_OFF_ACTION_TIMEOUT_MS, 100);
        mBinder = spy(new ExtNetworkControllerBinderAdapter());
        ExtNetworkControllerManager.setBinder(mBinder);
        Answer<Void> cbAnswer =
                invocation -> {
                    IResultCallback resultCallback = invocation.getArgument(1);
                    resultCallback.onFinish(resultToSend, parameterToSend);
                    return null;
                };
        Mockito.doAnswer(cbAnswer).when(mBinder).addPpp(any(), any());
        Mockito.doAnswer(cbAnswer).when(mBinder).removePpp(anyInt(), any());
        mCommand = mock(PppConnectionCommand.class);

        mWrapper = new PppActionWrapper();
    }

    @Test
    public void doActionEnableSuccess() {
        resultToSend = ResultCode.RC_OK.getCode();
        parameterToSend = "1";
        assertTrue(mWrapper.doAction(new ParcelUuid(UUID.randomUUID()), true, mCommand));
    }

    @Test
    public void doActionDisableSuccess() {
        resultToSend = ResultCode.RC_OK.getCode();
        parameterToSend = "1";
        assertTrue(mWrapper.doAction(new ParcelUuid(UUID.randomUUID()), false, mCommand));
    }

    @Test
    public void doActionFailure() {
        resultToSend = ResultCode.RC_BINDER_IS_NULL.getCode();
        assertFalse(mWrapper.doAction(new ParcelUuid(UUID.randomUUID()), true, mCommand));
    }

    @Test
    public void doActionTimeout() {
        Mockito.doAnswer(invocation -> null).when(mBinder).addPpp(any(), any());
        assertFalse(mWrapper.doAction(new ParcelUuid(UUID.randomUUID()), true, mCommand));
    }
}
