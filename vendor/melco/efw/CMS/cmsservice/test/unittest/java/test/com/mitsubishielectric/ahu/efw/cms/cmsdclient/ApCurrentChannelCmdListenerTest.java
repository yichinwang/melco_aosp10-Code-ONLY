package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

import static com.mitsubishielectric.ahu.efw.cms.cmsdclient.ApCurrentChannelCmdListener.INVALID_AP_CHANNEL_NUMBER;

import junit.framework.TestCase;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class ApCurrentChannelCmdListenerTest extends TestCase {

    private static final int TIMEOUT = 100;
    private static final int AP_CHANNEL_NUMBER = 1;

    private ExecutorService mExecutor;

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mExecutor = Executors.newSingleThreadExecutor();
    }

    @Override
    protected void tearDown() throws Exception {
        mExecutor.shutdownNow();
        super.tearDown();
    }

    public void testGetResultInstant() {
        ApCurrentChannelCmdListener listener = new ApCurrentChannelCmdListener();

        int result = listener.getResult(-5);

        assertEquals(INVALID_AP_CHANNEL_NUMBER, result);
    }

    public void testGetResultTimeout()
            throws ExecutionException, InterruptedException, TimeoutException {
        ApCurrentChannelCmdListener listener = new ApCurrentChannelCmdListener();
        Future<Integer> futureResult = mExecutor.submit(() -> listener.getResult(TIMEOUT));
        // Interrupt thread to avoid waiting for timeout
        mExecutor.shutdownNow();
        assertEquals(INVALID_AP_CHANNEL_NUMBER,
                futureResult.get(10, TimeUnit.MILLISECONDS).intValue());
    }

    public void testGetResultSucceed()
            throws ExecutionException, InterruptedException, TimeoutException {
        ApCurrentChannelCmdListener listener = new ApCurrentChannelCmdListener();

        Future<Integer> futureResult = mExecutor.submit(() -> listener.getResult(TIMEOUT));
        // Simulate response
        listener.handleMessage(new CmsSocketMessage(new byte[]{
                0, 0, 0, 3,
                CmsMsgType.GET_AP_CURRENT_CHANNEL_MSG.toByte(),
                CommandExecutionStatus.OK.toByte(),
                AP_CHANNEL_NUMBER,
        }));

        assertEquals(AP_CHANNEL_NUMBER, futureResult.get(10, TimeUnit.MILLISECONDS).intValue());
    }

    public void testGetResultFail()
            throws ExecutionException, InterruptedException, TimeoutException {
        ApCurrentChannelCmdListener listener = new ApCurrentChannelCmdListener();

        Future<Integer> futureResult = mExecutor.submit(() -> listener.getResult(TIMEOUT));
        // Simulate response
        listener.handleMessage(new CmsSocketMessage(new byte[]{
                0, 0, 0, 2,
                CmsMsgType.GET_AP_CURRENT_CHANNEL_MSG.toByte(),
                CommandExecutionStatus.FAIL.toByte(),
        }));

        assertEquals(INVALID_AP_CHANNEL_NUMBER,
                futureResult.get(10, TimeUnit.MILLISECONDS).intValue());
    }

    public void testGetResultExcessPayload()
            throws ExecutionException, InterruptedException, TimeoutException {
        ApCurrentChannelCmdListener listener = new ApCurrentChannelCmdListener();

        Future<Integer> futureResult = mExecutor.submit(() -> listener.getResult(TIMEOUT));
        // Simulate response
        listener.handleMessage(new CmsSocketMessage(new byte[]{
                0, 0, 0, 6,
                CmsMsgType.GET_AP_CURRENT_CHANNEL_MSG.toByte(),
                CommandExecutionStatus.OK.toByte(),
                AP_CHANNEL_NUMBER, 1, 2, 3,
        }));

        assertEquals(INVALID_AP_CHANNEL_NUMBER,
                futureResult.get(10, TimeUnit.MILLISECONDS).intValue());
    }
}
