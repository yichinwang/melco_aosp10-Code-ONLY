package com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu;

import android.os.Parcel;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static junit.framework.Assert.assertTrue;
import static junit.framework.Assert.fail;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({CpuCommand.class,
                 CpuNotificationTask.class})
public class CpuNotificationTaskTest {
    private static ICpuComServiceListener mICpuComServiceListener;
    private ICpuComServiceErrorListener mICpuComServiceErrorListener;
    CpuCommand mSendCommand;
    CpuCommand mRecvCommand;

    private CpuNotificationTask mCpuNotificationTask;

    @Before
    public void init() {
        mICpuComServiceListener = new ICpuComServiceListener.Stub() {
            @Override
            public void onReceiveCmd(CpuCommand command) throws RemoteException {}
        };

        mICpuComServiceErrorListener = new ICpuComServiceErrorListener.Stub() {
            @Override
            public void onError(int i, CpuCommand cpuCommand) throws RemoteException {}
        };

        try {
            PowerMockito.whenNew(ICpuComServiceListener.Stub.class).withNoArguments().
                    thenReturn((ICpuComServiceListener.Stub)mICpuComServiceListener);
            PowerMockito.whenNew(ICpuComServiceErrorListener.Stub.class).withNoArguments().
                    thenReturn((ICpuComServiceErrorListener.Stub)mICpuComServiceErrorListener);
        } catch (Exception e) {
            fail("init(): ICpuComServiceListener or ICpuComServiceErrorListener not found. Failed to start.");
        }

        mSendCommand = mock(CpuCommand.class);
        mRecvCommand = mock(CpuCommand.class);
        mCpuNotificationTask = new CpuNotificationTask(mSendCommand, mRecvCommand);
    }

    @Test
    public void copyConstructorTest() {
        CpuNotificationTask task = new CpuNotificationTask(mCpuNotificationTask);
        boolean done = task.isDone();
        assertFalse(done);
    }

    @Test
    public void isDone() {
        boolean done = mCpuNotificationTask.isDone();
        assertFalse(done);

        int replies = 0;
        CpuNotificationTask task = new CpuNotificationTask(mSendCommand, Arrays.asList(mRecvCommand), replies);
        done = task.isDone();
        assertTrue(done);
    }

    @Test
    public void isCancelled() {
        boolean cancelled = mCpuNotificationTask.isCancelled();
        assertFalse(cancelled);
    }

    @Test
    public void cancel() {
        boolean result = mCpuNotificationTask.cancel(true);
        assertTrue(result);

        int replies = 0;
        CpuNotificationTask task = new CpuNotificationTask(mSendCommand, Arrays.asList(mRecvCommand), replies);
        result = task.cancel(true);
        assertFalse(result);
    }

    @Test
    public void get() {
        int replies = 0;
        CpuNotificationTask task = new CpuNotificationTask(mSendCommand, Arrays.asList(mRecvCommand), replies);
        try {
            Boolean result = task.get();
            assertFalse(result);
        } catch (InterruptedException iException) {
            fail("get(): InterruptedException");
        }
    }

    @Test
    public void getWithTimeUnit() {
        int replies = 0;
        long timeout = 0;
        TimeUnit tUnit = mock(TimeUnit.class);
        CpuNotificationTask task = new CpuNotificationTask(mSendCommand, Arrays.asList(mRecvCommand), replies);
        try {
            Boolean result = task.get(timeout, tUnit);
            assertFalse(result);
        } catch (InterruptedException iException) {
            fail("getWithTimeUnit(): InterruptedException");
        } catch (TimeoutException tException) {
            fail("getWithTimeUnit(): TimeoutException");
        }

        replies = 1;
        timeout = 2;
        CpuNotificationTask task2 = new CpuNotificationTask(mSendCommand, Arrays.asList(mRecvCommand), replies);
        try {
            Boolean result = task2.get(timeout, tUnit);
            assertFalse(result);
        } catch (InterruptedException iException) {
            fail("getWithTimeUnit(): InterruptedException");
        } catch (TimeoutException tException) {
            assertEquals(TimeoutException.class, tException.getClass());
        }
    }

    @Test
    public void getResponseCommand() {
        CpuCommand command = mCpuNotificationTask.getResponseCommand();
        assertNull(command);
    }
}
