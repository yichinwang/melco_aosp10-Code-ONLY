/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.connections.variantinfo;

import static com.fca.uconnect.managers.IVariantInfo.VALUE_STATE_OFF;
import static com.fca.uconnect.managers.IVariantInfo.VALUE_STATE_ON;
import static com.fca.uconnect.managers.IVariantInfo.VALUE_STATE_SNA;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.fca.uconnectservice.connections.AppManagerLoader;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        VariantInfoConnectionEstablisher.class,
        VarianInfoManager.class,
        AppManagerLoader.class,
        MLog.class})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.fca.uconnectservice.connections.variantinfo.VarianInfoManager"})
public class VariantInfoConnectionEstablisherTest {

    /**
     * Constant copied from the
     * {@link com.fca.uconnectservice.connections.variantinfo.VariantInfoConnectionEstablisher}.
     */
    private static final long ESTABLISHER_REPEAT_ITERVAL_MS = 1000;

    /**
     * Constant copied from the
     * {@link com.fca.uconnectservice.connections.variantinfo.VariantInfoConnectionEstablisher}.
     */
    private static final int ESTABLISHER_MAX_REPEATS = 30;

    /**
     * The maximum amout of time declared in the VariantInfoConnectionEstablisher
     * plus one second just to be sure.
     */
    private static final long WAIT_FOR_FINISH_TIME_MS =
            (ESTABLISHER_MAX_REPEATS + 1) * ESTABLISHER_REPEAT_ITERVAL_MS;

    private static final long TWO_ESTABLISHER_CYCLES = 2 * ESTABLISHER_REPEAT_ITERVAL_MS;

    private static final long FIVE_ESTABLISHER_CYCLES = 5 * ESTABLISHER_REPEAT_ITERVAL_MS;

    private static final int ESTABLISHER_THREAD_POOL_SIZE = 1;

    private VariantInfoConnectionEstablisher mEstablisher;

    private AppManagerLoader mLoaderMock;

    private VarianInfoManager mManagerMock;

    private ScheduledThreadPoolExecutor mRepeaterSpy;

    private void waitForFinish() {
        try {
            Thread.sleep(WAIT_FOR_FINISH_TIME_MS);
        } catch (InterruptedException ex) {
            throw new RuntimeException(ex);
        }
    }

    @Before
    public void createInstance() throws Exception {
        mLoaderMock = mock(AppManagerLoader.class);
        mManagerMock = mock(VarianInfoManager.class);
        mRepeaterSpy = spy(new ScheduledThreadPoolExecutor(ESTABLISHER_THREAD_POOL_SIZE));
        mockStatic(MLog.class);
        mockStatic(AppManagerLoader.class);
        mockStatic(VarianInfoManager.class);

        when(AppManagerLoader.getInstance()).thenReturn(mLoaderMock);
        when(VarianInfoManager.getInstance()).thenReturn(mManagerMock);

        whenNew(ScheduledThreadPoolExecutor.class)
                .withArguments(ESTABLISHER_THREAD_POOL_SIZE).thenReturn(mRepeaterSpy);

        mEstablisher = new VariantInfoConnectionEstablisher();
    }

    @Test
    public void REF_30806_UT_001_run_5_seconds() throws Exception {
        when(mManagerMock.getTBMPresentAvoidingCache())
                .thenReturn(VALUE_STATE_SNA);

        mEstablisher.start();
        try {
            Thread.sleep(FIVE_ESTABLISHER_CYCLES);
        } catch (InterruptedException ex) {
            assertTrue(false);
        }

        verify(mManagerMock, never()).setCachedTBMPresent(anyInt());
        verify(mLoaderMock, never()).launch();

        waitForFinish();
    }

    @Test
    public void REF_30806_UT_002_run_max_repeats() {
        when(mManagerMock.getTBMPresentAvoidingCache()).thenReturn(VALUE_STATE_SNA);

        mEstablisher.start();
        waitForFinish();

        verify(mManagerMock).setCachedTBMPresent(VALUE_STATE_SNA);
        verify(mLoaderMock).launch();
    }

    @Test
    public void REF_30806_UT_003_run_successful_VALUE_STATE_ON() {
        when(mManagerMock.getTBMPresentAvoidingCache()).thenReturn(VALUE_STATE_SNA);

        mEstablisher.start();
        try {
            Thread.sleep(TWO_ESTABLISHER_CYCLES);
        } catch (InterruptedException ex) {
            assertTrue(false);
        }

        when(mManagerMock.getTBMPresentAvoidingCache()).thenReturn(VALUE_STATE_ON);
        try {
            Thread.sleep(TWO_ESTABLISHER_CYCLES);
        } catch (InterruptedException ex) {
            assertTrue(false);
        }

        verify(mManagerMock).setCachedTBMPresent(VALUE_STATE_ON);
        verify(mLoaderMock).launch();

        waitForFinish();
    }

    @Test
    public void REF_30806_UT_004_run_successful_VALUE_STATE_OFF() {
        when(mManagerMock.getTBMPresentAvoidingCache()).thenReturn(VALUE_STATE_SNA);

        mEstablisher.start();
        try {
            Thread.sleep(TWO_ESTABLISHER_CYCLES);
        } catch (InterruptedException ex) {
            assertTrue(false);
        }

        when(mManagerMock.getTBMPresentAvoidingCache()).thenReturn(VALUE_STATE_OFF);
        try {
            Thread.sleep(TWO_ESTABLISHER_CYCLES);
        } catch (InterruptedException ex) {
            assertTrue(false);
        }

        verify(mManagerMock).setCachedTBMPresent(VALUE_STATE_OFF);
        verify(mLoaderMock).launch();

        waitForFinish();
    }

    @Test
    public void REF_30806_UT_005_stop_running() {
        when(mManagerMock.getTBMPresentAvoidingCache()).thenReturn(VALUE_STATE_SNA);

        mEstablisher.start();
        try {
            Thread.sleep(TWO_ESTABLISHER_CYCLES);
        } catch (InterruptedException ex) {
            assertTrue(false);
        }
        mEstablisher.stop();

        verify(mManagerMock, never()).setCachedTBMPresent(anyInt());
        verify(mLoaderMock, never()).launch();
    }

    @Test
    public void REF_30806_UT_006_stop_not_running() {
        mEstablisher.stop();

        verify(mManagerMock, never()).setCachedTBMPresent(anyInt());
        verify(mLoaderMock, never()).launch();
    }

    @Test
    public void REF_30806_UT_007_stop_interruptedException() throws Exception {
        when(mRepeaterSpy.awaitTermination(TWO_ESTABLISHER_CYCLES, TimeUnit.MILLISECONDS))
                .thenThrow(InterruptedException.class);
        when(mManagerMock.getTBMPresentAvoidingCache()).thenReturn(VALUE_STATE_SNA);
        mEstablisher.start();

        mEstablisher.stop();

        assertTrue(Thread.interrupted());

        waitForFinish();
    }

}
