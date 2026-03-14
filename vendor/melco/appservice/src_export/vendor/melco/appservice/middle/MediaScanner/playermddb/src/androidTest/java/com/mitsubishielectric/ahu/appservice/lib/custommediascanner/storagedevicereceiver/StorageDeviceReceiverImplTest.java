/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagedevicereceiver;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyObject;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.UserHandle;
import android.os.storage.StorageVolume;
import androidx.annotation.NonNull;
import androidx.test.InstrumentationRegistry;
import androidx.test.runner.AndroidJUnit4;

import com.mitsubishielectric.ahu.lib.TestUtil;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.MediaKind;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

@RunWith(AndroidJUnit4.class)
public class StorageDeviceReceiverImplTest {

    Context mAppContext;
    StorageDeviceReceiverImpl mReceiver;
    private Handler mMddbMainThreadHandler;

    public static Intent createIntent(String action, String mountPath, String uuid) throws Exception {
        Uri uri = Uri.fromFile(new File(mountPath));
        Intent intent = new Intent(action, uri);

        StorageVolume storageVolume = StorageVolume.class.getConstructor(
                String.class, int.class, File.class, String.class, boolean.class,
                boolean.class, boolean.class, long.class, boolean.class,
                long.class, UserHandle.class, String.class, String.class
        ).newInstance(
                "id", 0, new File(mountPath), "desc", false,
                true, false, 0, true, 1024, UserHandle.getUserHandleForUid(0), uuid, "state"
        );
        intent.putExtra(StorageVolume.EXTRA_STORAGE_VOLUME, storageVolume);
        return intent;
    }

    public static void setUsbMountPath(StorageDeviceReceiverImpl receiver, String mountPath) {
        receiver.setUsbMountPath(mountPath);
    }

    public static BroadcastReceiver getReceiver(StorageDeviceReceiverImpl receiver) {
        return receiver.getReceiver();
    }

    @Before
    public void setUp() throws Exception {
        HandlerThread handlerThread = new HandlerThread("MddbMainThreadHandler");
        handlerThread.start();
        Handler mMddbMainThreadHandler = new Handler(handlerThread.getLooper());

        mAppContext = InstrumentationRegistry.getTargetContext();
        mReceiver = new StorageDeviceReceiverImpl();
        mReceiver.setMainThreadHandler(mMddbMainThreadHandler);
    }

    @After
    public void tearDown() throws Exception {
    }

    @Test
    public void start() throws Exception {
        mReceiver.start(mAppContext);

        boolean isStart = (boolean) TestUtil.getPrivateField(mReceiver, "mIsStart");
        assertEquals(true, isStart);
    }

    // 要メンテ  @Test
    public void stop() throws Exception {
        mReceiver.start(mAppContext);
        mReceiver.stop();

        boolean isStart = (boolean) TestUtil.getPrivateField(mReceiver, "mIsStart");
        assertEquals(false, isStart);
    }

    @Test
    public void subscribeMountListener_start() {
    }

    @Test
    public void subscribeMountListener_stop() {
    }

    @Test
    public void unsubscribeMountListener() {
    }

    @Test
    public void mountUsb_normal() throws Exception {
        mReceiver.start(mAppContext);

        mReceiver.subscribeMountListener(new StorageDeviceReceiverInnerInterface.MountListener() {
            @Override
            public void onMounted(
                    String uuid,
                    String name,
                    int kind,
                    String mountPath,
                    String portNo,
                    String serialNo) {
                if (name.equals("SDCARD")) return;
                assertEquals("uuid1", uuid);
                assertEquals("", name);
                assertEquals(MediaKind.USB, kind);
                assertEquals("/storage/abc", mountPath);
            }

            @Override
            public void onUnmounted(String uuid, int kind) {
                fail();
            }
        });
        Intent intent = createIntent(Intent.ACTION_MEDIA_MOUNTED, "/storage/abc", "uuid1");

        BroadcastReceiver intentReceiver = (BroadcastReceiver) TestUtil.getPrivateField(mReceiver, "mReceiver");
        intentReceiver.onReceive(mAppContext, intent);
    }

    // 要メンテ @Test
    public void mountUsb_not_start() throws Exception {
        mReceiver.subscribeMountListener(new StorageDeviceReceiverInnerInterface.MountListener() {
            @Override
            public void onMounted(
                    String uuid,
                    String name,
                    int kind,
                    String mountPath,
                    String portNo,
                    String serialNo) {
                if (name.equals("SDCARD")) return;
                fail();
            }

            @Override
            public void onUnmounted(String uuid, int kind) {
                fail();
            }
        });
        Intent intent = createIntent(Intent.ACTION_MEDIA_MOUNTED, "/storage/abc", "uuid1");

        BroadcastReceiver intentReceiver = (BroadcastReceiver) TestUtil.getPrivateField(mReceiver, "mReceiver");
        intentReceiver.onReceive(mAppContext, intent);
    }

    // 要メンテ @Test
    public void mountUsb_stopped() throws Exception {
        mReceiver.start(mAppContext);
        mReceiver.stop();

        mReceiver.subscribeMountListener(new StorageDeviceReceiverInnerInterface.MountListener() {
            @Override
            public void onMounted(
                    String uuid,
                    String name,
                    int kind,
                    String mountPath,
                    String portNo,
                    String serialNo) {
                if (name.equals("SDCARD")) return;
                fail();
            }

            @Override
            public void onUnmounted(String uuid, int kind) {
                fail();
            }
        });
        Intent intent = createIntent(Intent.ACTION_MEDIA_MOUNTED, "/storage/abc", "uuid1");

        BroadcastReceiver intentReceiver = (BroadcastReceiver) TestUtil.getPrivateField(mReceiver, "mReceiver");
        intentReceiver.onReceive(mAppContext, intent);
    }

    @Test
    public void mountUsb_same() throws Exception {
        mReceiver.start(mAppContext);

        mReceiver.subscribeMountListener(new StorageDeviceReceiverInnerInterface.MountListener() {
            private int count = 0;

            @Override
            public void onMounted(
                    String uuid,
                    String name,
                    int kind,
                    String mountPath,
                    String portNo,
                    String serialNo) {
                if (name.equals("SDCARD")) return;
                assertEquals("uuid01", uuid);
                assertEquals("", name);
                assertEquals(MediaKind.USB, kind);
                assertEquals("/storage/abc", mountPath);
                assertEquals(0, count);
                count++;
            }

            @Override
            public void onUnmounted(String uuid, int kind) {
                fail();
            }
        });
        Intent intent01 = createIntent(Intent.ACTION_MEDIA_MOUNTED, "/storage/abc", "uuid01");
        Intent intent02 = createIntent(Intent.ACTION_MEDIA_MOUNTED, "/storage/abc", "uuid01");

        BroadcastReceiver intentReceiver = (BroadcastReceiver) TestUtil.getPrivateField(mReceiver, "mReceiver");

        intentReceiver.onReceive(mAppContext, intent01);
        intentReceiver.onReceive(mAppContext, intent02);
    }

    @Test
    public void unmountUsb_same() throws Exception {
        mReceiver.start(mAppContext);

        mReceiver.subscribeMountListener(new StorageDeviceReceiverInnerInterface.MountListener() {
            private int count = 0;

            @Override
            public void onMounted(
                    String uuid,
                    String name,
                    int kind,
                    String mountPath,
                    String portNo,
                    String serialNo) {
            }

            @Override
            public void onUnmounted(String uuid, int kind) {
                assertEquals("uuid01", uuid);
                assertEquals(MediaKind.USB, kind);
                assertEquals(0, count);
                count++;
            }
        });
        Intent intent01 = createIntent(Intent.ACTION_MEDIA_MOUNTED, "/storage/abc", "uuid01");
        Intent intent02 = createIntent(Intent.ACTION_MEDIA_MOUNTED, "/storage/abc", "uuid01");
        Intent intent11 = createIntent(Intent.ACTION_MEDIA_UNMOUNTED, "/storage/abc", "uuid01");
        Intent intent12 = createIntent(Intent.ACTION_MEDIA_UNMOUNTED, "/storage/abc", "uuid01");

        BroadcastReceiver intentReceiver = (BroadcastReceiver) TestUtil.getPrivateField(mReceiver, "mReceiver");

        intentReceiver.onReceive(mAppContext, intent01);
        intentReceiver.onReceive(mAppContext, intent02);
        intentReceiver.onReceive(mAppContext, intent11);
        intentReceiver.onReceive(mAppContext, intent12);
    }

    @Test
    public void mountUsb_many() throws Exception {
        mReceiver.start(mAppContext);

        mReceiver.subscribeMountListener(new StorageDeviceReceiverInnerInterface.MountListener() {
            @Override
            public void onMounted(
                    String uuid,
                    String name,
                    int kind,
                    String mountPath,
                    String portNo,
                    String serialNo) {
                if (name.equals("SDCARD")) return;
                assertNotEquals("uuid11", uuid);
                assertEquals("", name);
                assertEquals(MediaKind.USB, kind);
                assertEquals("/storage/abc", mountPath);
            }

            @Override
            public void onUnmounted(String uuid, int kind) {
                fail();
            }
        });
        Intent intent01 = createIntent(Intent.ACTION_MEDIA_MOUNTED, "/storage/abc", "uuid01");
        Intent intent02 = createIntent(Intent.ACTION_MEDIA_MOUNTED, "/storage/abc", "uuid02");
        Intent intent03 = createIntent(Intent.ACTION_MEDIA_MOUNTED, "/storage/abc", "uuid03");
        Intent intent04 = createIntent(Intent.ACTION_MEDIA_MOUNTED, "/storage/abc", "uuid04");
        Intent intent05 = createIntent(Intent.ACTION_MEDIA_MOUNTED, "/storage/abc", "uuid05");
        Intent intent06 = createIntent(Intent.ACTION_MEDIA_MOUNTED, "/storage/abc", "uuid06");
        Intent intent07 = createIntent(Intent.ACTION_MEDIA_MOUNTED, "/storage/abc", "uuid07");
        Intent intent08 = createIntent(Intent.ACTION_MEDIA_MOUNTED, "/storage/abc", "uuid08");
        Intent intent09 = createIntent(Intent.ACTION_MEDIA_MOUNTED, "/storage/abc", "uuid09");
        Intent intent10 = createIntent(Intent.ACTION_MEDIA_MOUNTED, "/storage/abc", "uuid10");
        Intent intent11 = createIntent(Intent.ACTION_MEDIA_MOUNTED, "/storage/abc", "uuid11");

        BroadcastReceiver intentReceiver = (BroadcastReceiver) TestUtil.getPrivateField(mReceiver, "mReceiver");

        intentReceiver.onReceive(mAppContext, intent01);
        intentReceiver.onReceive(mAppContext, intent02);
        intentReceiver.onReceive(mAppContext, intent03);
        intentReceiver.onReceive(mAppContext, intent04);
        intentReceiver.onReceive(mAppContext, intent05);
        intentReceiver.onReceive(mAppContext, intent06);
        intentReceiver.onReceive(mAppContext, intent07);
        intentReceiver.onReceive(mAppContext, intent08);
        intentReceiver.onReceive(mAppContext, intent09);
        intentReceiver.onReceive(mAppContext, intent10);
        intentReceiver.onReceive(mAppContext, intent11);
    }

    @Test
    public void mountSd_normal() throws Exception {
        mReceiver.start(mAppContext);

        mReceiver.subscribeMountListener(new StorageDeviceReceiverInnerInterface.MountListener() {
            @Override
            public void onMounted(
                    String uuid,
                    String name,
                    int kind,
                    String mountPath,
                    String portNo,
                    String serialNo) {
                if (name.equals("SDCARD")) return; // 実行時に取れてしまうので対策
                assertEquals("uuid2", uuid);
                assertEquals("", name);
                assertEquals(MediaKind.UNKNOWN, kind);
                assertEquals("\\sd\\abc", mountPath);
            }

            @Override
            public void onUnmounted(String uuid, int kind) {
                fail();
            }
        });
        Intent intent = createIntent(Intent.ACTION_MEDIA_MOUNTED, "\\sd\\abc", "uuid2");

        BroadcastReceiver intentReceiver = (BroadcastReceiver) TestUtil.getPrivateField(mReceiver, "mReceiver");
        intentReceiver.onReceive(mAppContext, intent);
    }

    @Test
    public void unmountUsb_normal() throws Exception {
        mReceiver.start(mAppContext);

        mReceiver.subscribeMountListener(new StorageDeviceReceiverInnerInterface.MountListener() {
            @Override
            public void onMounted(
                    String uuid,
                    String name,
                    int kind,
                    String mountPath,
                    String portNo,
                    String serialNo) {
            }

            @Override
            public void onUnmounted(String uuid, int kind) {
                assertEquals("uuid1", uuid);
                assertEquals(MediaKind.USB, kind);
            }
        });
        Intent intent1 = createIntent(Intent.ACTION_MEDIA_MOUNTED, "/storage/abc", "uuid1");
        Intent intent2 = createIntent(Intent.ACTION_MEDIA_UNMOUNTED, "/storage/abc", "uuid1");

        BroadcastReceiver intentReceiver = (BroadcastReceiver) TestUtil.getPrivateField(mReceiver, "mReceiver");
        intentReceiver.onReceive(mAppContext, intent1);
        intentReceiver.onReceive(mAppContext, intent2);
    }



    @Test
    public void unmountEjectUsb_normal() throws Exception {
        mReceiver.start(mAppContext);


        final CountDownLatch mountCounter = new CountDownLatch(1);

        mReceiver.subscribeMountListener(new StorageDeviceReceiverInnerInterface.MountListener() {
            @Override
            public void onMounted(
                String uuid,
                String name,
                int kind,
                String mountPath,
                String portNo,
                String serialNo)
            {
            }

            @Override
            public void onUnmounted(String uuid, int kind) {
                assertEquals("uuid1", uuid);
                assertEquals(MediaKind.USB, kind);
                mountCounter.countDown();
            }
        });
        Intent intent1 = createIntent(Intent.ACTION_MEDIA_MOUNTED, "/storage/abc", "uuid1");
        Intent intent2 = createIntent(Intent.ACTION_MEDIA_EJECT, "/storage/abc", "uuid1");

        BroadcastReceiver intentReceiver = (BroadcastReceiver) TestUtil.getPrivateField(mReceiver, "mReceiver");
        intentReceiver.onReceive(mAppContext, intent1);
        intentReceiver.onReceive(mAppContext, intent2);
        mountCounter.await();
    }


    @Test
    public void unmountEjectUnmountUsb_normal() throws Exception {
        mReceiver.start(mAppContext);


        final CountDownLatch mountCounter = new CountDownLatch(1);
        final CountDownLatch unmountWait = new CountDownLatch(1);

        mReceiver.subscribeMountListener(new StorageDeviceReceiverInnerInterface.MountListener() {
            @Override
            public void onMounted(
                String uuid,
                String name,
                int kind,
                String mountPath,
                String portNo,
                String serialNo)
            {
            }

            @Override
            public void onUnmounted(String uuid, int kind) {
                assertEquals("uuid1", uuid);
                assertEquals(MediaKind.USB, kind);
                mountCounter.countDown();

            }
        });
        Intent intent1 = createIntent(Intent.ACTION_MEDIA_MOUNTED, "/storage/abc", "uuid1");
        Intent intent2 = createIntent(Intent.ACTION_MEDIA_EJECT, "/storage/abc", "uuid1");
        Intent intent3 = createIntent(Intent.ACTION_MEDIA_UNMOUNTED, "/storage/abc", "uuid1");

        BroadcastReceiver intentReceiver = (BroadcastReceiver) TestUtil.getPrivateField(mReceiver, "mReceiver");
        intentReceiver.onReceive(mAppContext, intent1);
        intentReceiver.onReceive(mAppContext, intent2);
        intentReceiver.onReceive(mAppContext, intent3);
        mountCounter.await();

        unmountWait.await(2000, TimeUnit.MILLISECONDS);

    }

    @Test
    public void unmountSd_normal() throws Exception {
        mReceiver.start(mAppContext);

        mReceiver.subscribeMountListener(new StorageDeviceReceiverInnerInterface.MountListener() {
            @Override
            public void onMounted(
                    String uuid,
                    String name,
                    int kind,
                    String mountPath,
                    String portNo,
                    String serialNo) {
            }

            @Override
            public void onUnmounted(String uuid, int kind) {
                assertEquals("uuid2", uuid);
                assertEquals(MediaKind.UNKNOWN, kind);
            }
        });
        Intent intent1 = createIntent(Intent.ACTION_MEDIA_MOUNTED, "\\sd\\abc", "uuid2");
        Intent intent2 = createIntent(Intent.ACTION_MEDIA_UNMOUNTED, "\\sd\\abc", "uuid2");

        BroadcastReceiver intentReceiver = (BroadcastReceiver) TestUtil.getPrivateField(mReceiver, "mReceiver");
        intentReceiver.onReceive(mAppContext, intent1);
        intentReceiver.onReceive(mAppContext, intent2);
    }

    static class JUnitThreadExecutor implements Executor {
        @Override
        public void execute(@NonNull Runnable command) {
            command.run();
        }
    }
}