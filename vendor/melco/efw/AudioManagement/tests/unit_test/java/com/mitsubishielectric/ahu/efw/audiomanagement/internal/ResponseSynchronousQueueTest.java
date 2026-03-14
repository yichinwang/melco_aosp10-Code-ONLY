package com.mitsubishielectric.ahu.efw.audiomanagement.internal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

import com.mitsubishielectric.ahu.efw.audiomanagement.AudioModeService;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VolumeChangeNotification;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AbstractCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.concurrent.TimeUnit;

@RunWith(PowerMockRunner.class)
@PrepareForTest({DLog.class})
public class ResponseSynchronousQueueTest {
    ResponseSynchronousQueue<AbstractCommand> mResponseSynchronousQueue;

    @Mock
    DLog mDLog;

    @Before
    public void setUp() {
        mockStatic(DLog.class);
        when(DLog.getInstanceForAudModeSrv()).thenReturn(mDLog);
        mResponseSynchronousQueue = new ResponseSynchronousQueue<>(true);
    }

    @Test
    public void MRL_59983_UT_001_pollCorrectCommand() throws InterruptedException {
        AbstractCommand offerCmd = new VolumeChangeNotification();
        Thread offerThread = new Thread(() -> {
            try {
                Thread.sleep(15);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            mResponseSynchronousQueue.offer(offerCmd);
        });
        offerThread.start();
        AbstractCommand pollCmd = mResponseSynchronousQueue.poll(
                AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        assertEquals(pollCmd,
                offerCmd);
        offerThread.join();
    }

    @Test
    public void MRL_59983_UT_002_pollInvalidCommand() throws InterruptedException {
        AbstractCommand offerCmd = new VolumeChangeNotification(new CpuCommand());
        Thread offerThread = new Thread(() -> {
            try {
                Thread.sleep(15);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            mResponseSynchronousQueue.offer(offerCmd);
        });
        offerThread.start();
        AbstractCommand pollCmd = mResponseSynchronousQueue.poll(
                AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        assertNull(pollCmd);
        verify(mDLog, times(1)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21EF), anyString(), anyString());
        offerThread.join();
    }

    @Test
    public void MRL_59983_UT_003_pollCommandTimeout() throws InterruptedException {

        AbstractCommand pollCmd = mResponseSynchronousQueue.poll(
                AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.MILLISECONDS);
        assertNull(pollCmd);
        verify(mDLog, times(1)).w(eq(DLog.LOG_ID_AUDIOMODESERVICE_21F0), anyString());
    }


}