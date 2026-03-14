/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecucertservice;

import static org.powermock.api.mockito.PowerMockito.whenNew;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({CountDownLatch.class, ResettableCountDownLatch.class})
public class ResetableCountDownLatchUnitTest {
    private ResettableCountDownLatch resettableCountDownLatch;
    @Mock private CountDownLatch mCountDownLatch;

    @Before
    public void init() throws Exception {
        whenNew(CountDownLatch.class).withAnyArguments().thenReturn(mCountDownLatch);
        resettableCountDownLatch = new ResettableCountDownLatch(1);
    }

    @Test
    public void reset() {
        resettableCountDownLatch.reset();
    }

    @Test
    public void countDown() {
        resettableCountDownLatch.countDown();
    }

    @Test
    public void await() throws InterruptedException {
        resettableCountDownLatch.await();
    }

    @Test
    public void awaitWithArgumenst() throws InterruptedException {
        resettableCountDownLatch.await(1, TimeUnit.MILLISECONDS);
    }
}
