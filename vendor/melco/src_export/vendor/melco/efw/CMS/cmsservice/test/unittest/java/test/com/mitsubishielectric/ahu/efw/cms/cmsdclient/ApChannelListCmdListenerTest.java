package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

import static org.junit.Assert.assertArrayEquals;

import junit.framework.TestCase;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class ApChannelListCmdListenerTest extends TestCase {

    private static final int TIMEOUT = 100;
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
        ApChannelListCmdListener listener = new ApChannelListCmdListener();

        int[] result = listener.getResult(-5);

        assertEquals(0, result.length);
    }

    public void testGetResultTimeout()
            throws ExecutionException, InterruptedException, TimeoutException {
        ApChannelListCmdListener listener = new ApChannelListCmdListener();

        Future<int[]> futureResult = mExecutor.submit(() -> listener.getResult(TIMEOUT));
        // Interrupt thread to avoid waiting for timeout
        mExecutor.shutdownNow();

        assertEquals(0,
                futureResult.get(10, TimeUnit.MILLISECONDS).length);
    }

    public void testGetResultSucceed()
            throws ExecutionException, InterruptedException, TimeoutException {
        ApChannelListCmdListener listener = new ApChannelListCmdListener();

        Future<int[]> futureResult = mExecutor.submit(() -> listener.getResult(TIMEOUT));
        // Simulate response
        listener.handleMessage(new CmsSocketMessage(new byte[]{
                0, 0, 0, 5,
                CmsMsgType.GET_AP_CHANNEL_LIST_MSG.toByte(),
                CommandExecutionStatus.OK.toByte(), 1, 2, 3
        }));

        assertArrayEquals(new int[]{1, 2, 3}, futureResult.get(10, TimeUnit.MILLISECONDS));
    }

    public void testGetResultFail()
            throws ExecutionException, InterruptedException, TimeoutException {
        ApChannelListCmdListener listener = new ApChannelListCmdListener();

        Future<int[]> futureResult = mExecutor.submit(() -> listener.getResult(TIMEOUT));
        // Simulate response
        listener.handleMessage(new CmsSocketMessage(new byte[]{
                0, 0, 0, 2,
                CmsMsgType.GET_AP_CURRENT_CHANNEL_MSG.toByte(),
                CommandExecutionStatus.FAIL.toByte(),
        }));

        assertArrayEquals(new int[0], futureResult.get(10, TimeUnit.MILLISECONDS));
    }
}
