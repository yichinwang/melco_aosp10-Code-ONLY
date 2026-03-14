/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.popupservice;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;

import android.os.IBinder;
import android.os.Binder;
import android.os.RemoteException;
import android.content.Intent;
import android.widget.RemoteViews;

import java.util.ArrayList;
import java.util.List;

public final class PopupManagerTest {

    private PopupManager manager;

    private ExtPopupNotificationListener notificationListener = new ExtPopupNotificationListener() {
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {

        }

        public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int resourceId) {
            return null;
        }

        public void onSeekBarProgressChanged(int progress, int receiptNumber, int resourceId) {

        }
    };

    @Test
    void UT_001_getInstance() {
        PopupManager obj = PopupManager.getInstance();
        assertNotNull(obj);
    }

    @BeforeEach
    void init() {
        manager = PopupManager.getInstance();
    }

    @Test
    void UT_002_setBinderNull() {
        IBinder binder = null;

        assertThrows(NullPointerException.class, () -> {
            manager.setBinder(binder);
        });
    }

    @Test
    void UT_003_setBinder() {
        IBinder binder = new Binder();
        manager.setBinder(binder);
    }

    @Test
    void UT_004_cancel() {
        IPopupService.Stub.TEST_asInterface_ret = null;
        IBinder binder = new Binder();
        manager.setBinder(binder);

        assertThrows(RemoteException.class, () -> {
            manager.cancel(0, true);
        });
    }

    @Test
    void UT_005_cancel() {
        IPopupService service = new IPopupService.Stub();
        IPopupService.Stub.TEST_asInterface_ret = service;
        IBinder binder = new Binder();
        manager.setBinder(binder);

        try {
            manager.cancel(0, true);
        } catch (RemoteException e) {

        }
    }

    @Test
    void UT_006_update() {
        IPopupService.Stub.TEST_asInterface_ret = null;
        IBinder binder = new Binder();
        manager.setBinder(binder);
        ExtPopupUpdateInfo info = new ExtPopupUpdateInfo();

        assertThrows(RemoteException.class, () -> {
            manager.update(0, info);
        });
    }

    @Test
    void UT_007_update() {
        IPopupService service = new IPopupService.Stub();
        IPopupService.Stub.TEST_asInterface_ret = service;
        IBinder binder = new Binder();
        manager.setBinder(binder);
        ExtPopupUpdateInfo info = new ExtPopupUpdateInfo();

        try {
            manager.update(0, info);
        } catch (RemoteException e) {

        }
    }

    @Test
    void UT_008_addObserver() {
        IPopupService.Stub.TEST_asInterface_ret = null;
        IBinder binder = new Binder();
        manager.setBinder(binder);
        IPopupObserver observer = null;

        assertThrows(RemoteException.class, () -> {
            manager.addObserver(observer);
        });
    }

    @Test
    void UT_009_addObserver() {
        IPopupService service = new IPopupService.Stub();
        IPopupService.Stub.TEST_asInterface_ret = service;
        IBinder binder = new Binder();
        manager.setBinder(binder);
        IPopupObserver observer = null;

        assertThrows(IllegalArgumentException.class, () -> {
            manager.addObserver(observer);
        });
    }

    @Test
    void UT_010_addObserver() {
        IPopupService service = new IPopupService.Stub();
        IPopupService.Stub.TEST_asInterface_ret = service;
        IBinder binder = new Binder();
        manager.setBinder(binder);
        IPopupObserver observer = new IPopupObserver() {
            public void onChange(PopupStatus popupStatus) throws RemoteException {

            }
            public IBinder asBinder() {
                return null;
            }
        };

        try {
            manager.addObserver(observer);
        } catch (RemoteException e) {

        }
    }

    @Test
    void UT_011_removeObserver() {
        IPopupService.Stub.TEST_asInterface_ret = null;
        IBinder binder = new Binder();
        manager.setBinder(binder);
        IPopupObserver observer = null;

        assertThrows(RemoteException.class, () -> {
            manager.removeObserver(observer);
        });
    }

    @Test
    void UT_012_removeObserver() {
        IPopupService service = new IPopupService.Stub();
        IPopupService.Stub.TEST_asInterface_ret = service;
        IBinder binder = new Binder();
        manager.setBinder(binder);
        IPopupObserver observer = null;

        assertThrows(IllegalArgumentException.class, () -> {
            manager.removeObserver(observer);
        });
    }

    @Test
    void UT_013_removeObserver() {
        IPopupService service = new IPopupService.Stub();
        IPopupService.Stub.TEST_asInterface_ret = service;
        IBinder binder = new Binder();
        manager.setBinder(binder);
        IPopupObserver observer = new IPopupObserver() {
            public void onChange(PopupStatus popupStatus) throws RemoteException {

            }
            public IBinder asBinder() {
                return null;
            }
        };

        try {
            manager.removeObserver(observer);
        } catch (RemoteException e) {

        }
    }

    @Test
    void UT_014_isChecked() {
        IPopupService.Stub.TEST_asInterface_ret = null;
        IBinder binder = new Binder();
        manager.setBinder(binder);

        assertThrows(RemoteException.class, () -> {
            manager.isChecked(0);
        });
    }

    @Test
    void UT_015_isChecked() {
        IPopupService service = new IPopupService.Stub();
        IPopupService.Stub.TEST_asInterface_ret = service;
        IBinder binder = new Binder();
        manager.setBinder(binder);

        try {
            manager.isChecked(0);
        } catch (RemoteException e) {

        }
    }

    @Test
    void UT_016_createIntent() {
        manager.createIntent();
    }

    @Test
    void UT_017_registerIntent() {
        Intent intent = null;
        manager.registerIntent(intent, 0);
    }

    @Test
    void UT_018_registerIntent() {
        Intent intent = new Intent();
        manager.registerIntent(intent, 0);
    }

    @Test
    void UT_019_registerIntents() {
        Intent intents = null;
        manager.registerIntent(intents, 0);
    }

    @Test
    void UT_020_registerIntents() {
        List<Intent> intents = new ArrayList();
        intents.add(new Intent());
        intents.add(new Intent());
        manager.registerIntent(intents, 0);
    }

    @Test
    void UT_021_getReceiptNumber() {
        Intent intent = new Intent();
        manager.getReceiptNumber(intent);
    }

    @Test
    void UT_022_show() {
        IPopupService.Stub.TEST_asInterface_ret = null;
        IBinder binder = new Binder();
        manager.setBinder(binder);

        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();

        assertThrows(RemoteException.class, () -> {
            manager.show(reqInfo, notificationListener);
        });
    }

    @Test
    void UT_023_show() {
        IPopupService service = new IPopupService.Stub();
        IPopupService.Stub.TEST_asInterface_ret = service;
        IBinder binder = new Binder();
        manager.setBinder(binder);

        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        RemoteViews views = new RemoteViews();
        reqInfo.setContent(views);
        reqInfo.setUserOperation(true);

        IPopupService.Stub.TEST_showExt_displayStatus = PopupConstants.DISPLAY_STATUS_DISPOSE;
        List<Intent> intents = new ArrayList();
        intents.add(new Intent());
        intents.add(new Intent());
        manager.registerIntent(intents, 0);

        for (int i = 0; i < 5; ++i) {
            try {
                manager.show(reqInfo, notificationListener);
            } catch (RemoteException | IllegalArgumentException e) {

            }
        }
    }
}