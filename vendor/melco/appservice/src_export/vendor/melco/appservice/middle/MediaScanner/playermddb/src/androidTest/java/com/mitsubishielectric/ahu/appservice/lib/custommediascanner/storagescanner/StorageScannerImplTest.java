/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import androidx.annotation.NonNull;
import androidx.test.InstrumentationRegistry;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentRegister;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.MediaKind;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagedevicereceiver.StorageDeviceReceiverInnerInterface;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.nio.charset.Charset;
import java.util.ArrayDeque;
import java.util.concurrent.Executor;
import java.util.concurrent.Future;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.*;

public class StorageScannerImplTest {
    static class ManualExecutor implements ScanExecutor {
        private ArrayDeque<Runnable> mTasks = new ArrayDeque<>();

        @Override
        public Future<?> submit(@NonNull Runnable task) {
            mTasks.addLast(task);
            Future<?> f = mock(Future.class);
            when(f.cancel(true)).thenReturn(true);
            return f;
        }

        @Override
        public void stop() {
        }

        void runAndFinishTask() {
            Runnable r = mTasks.getFirst();
            if (r != null) {
                r.run();
            }
        }
    }
    private Context mContext = InstrumentationRegistry.getTargetContext();
    static class JUnitThreadExecutor implements Executor {
        @Override
        public void execute(@NonNull Runnable command) {
            command.run();
        }
    }

    private ContentRegister mContentRegister;
    private StorageScannerImpl mStorageScanner;
    private ManualExecutor mScanExecutor = new ManualExecutor();
    private Handler mMddbMainThreadHandler;

    @Before
    public void setUp() throws Exception {
        mContentRegister = mock(ContentRegister.class);

        HandlerThread handlerThread = new HandlerThread("MddbMainThreadHandler");
        handlerThread.start();
        Handler mMddbMainThreadHandler = new Handler(handlerThread.getLooper());

        StorageDeviceReceiverInnerInterface receiver = mock(StorageDeviceReceiverInnerInterface.class);
        mStorageScanner = new StorageScannerImpl(mContentRegister, receiver);
        mStorageScanner.setMainThreadHandler(mMddbMainThreadHandler);
        mStorageScanner.getScheduler().setExecutor(mScanExecutor);
    }

    @After
    public void tearDown() throws Exception {
    }

    @Test
    public void dummy() {

    }

    // @Test
    public void start() {
        mStorageScanner.start(mContext,Charset.defaultCharset());
        verifyZeroInteractions(mContentRegister);
    }

    // @Test
    public void stop() throws Exception {
        mStorageScanner.start(mContext,Charset.defaultCharset());

        mStorageScanner.onMounted("uuid1", "usb", MediaKind.USB, "\\storage\\abc", "", "");
        mStorageScanner.stop();

        verify(mStorageScanner.getScheduler().getRunningScanItem().getCancelSignal()).cancel(true);

        mScanExecutor.runAndFinishTask();
        mStorageScanner.onMounted("uuid1", "usb", MediaKind.USB, "\\storage\\abc", "", "");

        assertEquals(0, mStorageScanner.getScheduler().getScanQueue().size());
        assertNull(mStorageScanner.getScheduler().getRunningScanItem());
    }

    // @Test
    public void onMounted_usb() throws Exception {
        mStorageScanner.start(mContext,Charset.defaultCharset());

        mStorageScanner.onMounted("uuid1", "usb", MediaKind.USB, "/storage/abc", "", "");
        verify(mContentRegister, times(1)).addVolume("uuid1", "usb", MediaKind.USB, "/storage/abc", "", "");

        assertEquals(0, mStorageScanner.getScheduler().getScanQueue().size());
        assertEquals("uuid1", mStorageScanner.getScheduler().getRunningScanItem().getUuid());
        assertEquals("/storage/abc", mStorageScanner.getScheduler().getRunningScanItem().getMountPath());
    }

    // @Test
    public void onMounted_sd() throws Exception {
        mStorageScanner.start(mContext,Charset.defaultCharset());

        mStorageScanner.onMounted("uuid1", "sd", MediaKind.UNKNOWN, "\\storage\\abc", "", "");
        verifyZeroInteractions(mContentRegister);
        assertEquals(0, mStorageScanner.getScheduler().getScanQueue().size());
        assertNull(mStorageScanner.getScheduler().getRunningScanItem());
    }

    // @Test
    public void onMounted_usb_double() throws Exception {
        mStorageScanner.start(mContext,Charset.defaultCharset());

        mStorageScanner.onMounted("uuid1", "usb", MediaKind.USB, "/storage/abc1", "", "");
        verify(mContentRegister, times(1)).addVolume("uuid1", "usb", MediaKind.USB, "/storage/abc1", "", "");

        mStorageScanner.onMounted("uuid2", "usb", MediaKind.USB, "/storage/abc2", "", "");
        verify(mContentRegister, times(1)).addVolume("uuid2", "usb", MediaKind.USB, "/storage/abc2", "", "");

        assertEquals(1, mStorageScanner.getScheduler().getScanQueue().size());

        mScanExecutor.runAndFinishTask();

        assertEquals(0, mStorageScanner.getScheduler().getScanQueue().size());
        assertEquals("uuid2", mStorageScanner.getScheduler().getRunningScanItem().getUuid());
        assertEquals("/storage/abc2", mStorageScanner.getScheduler().getRunningScanItem().getMountPath());
    }

    // @Test
    public void onUnmounted_usb() throws Exception {
        mStorageScanner.start(mContext,Charset.defaultCharset());

        mStorageScanner.onMounted("uuid1", "usb", MediaKind.USB, "\\storage\\abc", "", "");
        mStorageScanner.onUnmounted("uuid1", MediaKind.USB);

        assertEquals(0, mStorageScanner.getScheduler().getScanQueue().size());
        verify(mStorageScanner.getScheduler().getRunningScanItem().getCancelSignal()).cancel(true);
    }

    // @Test
    public void onUnmounted_sd() throws Exception {
        mStorageScanner.start(mContext,Charset.defaultCharset());

        mStorageScanner.onMounted("uuid1", "sd", MediaKind.UNKNOWN, "\\storage\\abc", "", "");
        mStorageScanner.onUnmounted("uuid1", MediaKind.UNKNOWN);

        verifyZeroInteractions(mContentRegister);
        assertEquals(0, mStorageScanner.getScheduler().getScanQueue().size());
        assertNull(mStorageScanner.getScheduler().getRunningScanItem());
    }

    // @Test
    public void onScanCompleted() throws Exception {
        mStorageScanner.start(mContext,Charset.defaultCharset());

        mStorageScanner.onMounted("uuid1", "usb", MediaKind.USB, "/storage/abc1", "", "");
        mStorageScanner.onMounted("uuid2", "usb", MediaKind.USB, "/storage/abc2", "", "");

        mScanExecutor.runAndFinishTask();
        mScanExecutor.runAndFinishTask();

        assertEquals(0, mStorageScanner.getScheduler().getScanQueue().size());
        assertNull(mStorageScanner.getScheduler().getRunningScanItem());
    }
}
