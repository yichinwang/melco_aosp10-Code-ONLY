package com.mitsubishielectric.ahu.efw.cms;

import static org.mockito.ArgumentMatchers.any;

import android.os.Handler;

import org.mockito.Mockito;

public class CmsHandlerTest extends BaseLogCompareTest {

    private Handler mHandler = Mockito.spy(Handler.class);

    @Override
    protected Handler createHandler() {
        return mHandler;
    }

    public void testStop() {
        ConnectionManagementServiceImpl service = getService();
        service.stop();
        Mockito.verify(mHandler, Mockito.times(1)).removeCallbacksAndMessages(any());
    }
}
