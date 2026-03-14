package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.statemachine.DeferredActionsHandler.FOR_ALL_DEVICES;
import static com.mitsubishielectric.ahu.efw.cms.statemachine.StateMachineNotifier.notifyBtDeviceAddForUsbConnectedDevice;
import static com.mitsubishielectric.ahu.efw.cms.statemachine.StateMachineNotifier.unknown;

import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.efw.cms.statemachine.IStateMachine;
import com.mitsubishielectric.ahu.efw.cms.statemachine.DeferredActionsHandler;

public class DeferredActionsHandlerTest extends BaseLogCompareTest {

    private final static String mac = "00:00:00:01:00:00";

    public void testAddActionAndRemoveAfterRun() {
        DeferredActionsHandler tst = getContext().getLocalService(IStateMachine.class).getDeferredHandler();
        Counter cnt = new Counter();
        tst.addAction(cnt::increment, notifyBtDeviceAddForUsbConnectedDevice, 0);
        tst.notifyBtDeviceAddForUsbConnectedDevice(mac, 0);

        assertEquals(1, cnt.getCounter());
        verify(tst, ONCE).removeAction(notifyBtDeviceAddForUsbConnectedDevice, 0);
    }

    public void testAddInvalidAction() {
        DeferredActionsHandler tst = getContext().getLocalService(IStateMachine.class).getDeferredHandler();
        Counter cnt = new Counter();
        tst.addAction(cnt::increment, unknown, 0);
        tst.notifyBtDeviceAddForUsbConnectedDevice(mac, 0);

        assertEquals(0, cnt.getCounter());
    }

    public void testFailSafeRemoveAction() {
        DeferredActionsHandler tst = getContext().getLocalService(IStateMachine.class).getDeferredHandler();
        Counter cnt = new Counter();
        try {
            tst.addAction(cnt::increment, unknown, 0);
            tst.removeAction(notifyBtDeviceAddForUsbConnectedDevice, 0);
            tst.removeAction(notifyBtDeviceAddForUsbConnectedDevice, 1);
            tst.removeAction(unknown, 1);
            tst.removeAction(unknown, 0);
        } catch (Exception e) {
            cnt.increment();
        }

        assertEquals(0, cnt.getCounter());
    }

    public void testKeepActionForOtherDevices() {
        DeferredActionsHandler tst = getContext().getLocalService(IStateMachine.class).getDeferredHandler();
        Counter cnt = new Counter();

        tst.addAction(cnt::increment, notifyBtDeviceAddForUsbConnectedDevice, 0);
        tst.removeAction(notifyBtDeviceAddForUsbConnectedDevice, 1);
        tst.removeAction(unknown, FOR_ALL_DEVICES);

        tst.notifyBtDeviceAddForUsbConnectedDevice(mac, 0);
        assertEquals(1, cnt.getCounter());

        tst.addAction(cnt::increment, notifyBtDeviceAddForUsbConnectedDevice, 0);
        tst.removeAction(notifyBtDeviceAddForUsbConnectedDevice, FOR_ALL_DEVICES);
        tst.notifyBtDeviceAddForUsbConnectedDevice(mac, 0);

        assertEquals(1, cnt.getCounter());
    }

    public void testDoNtNotifyWithIncorrectDevice() {
        DeferredActionsHandler tst = getContext().getLocalService(IStateMachine.class).getDeferredHandler();
        Counter cnt = new Counter();
        tst.addAction(cnt::increment, notifyBtDeviceAddForUsbConnectedDevice, 0);
        tst.notifyBtDeviceAddForUsbConnectedDevice(mac, 1);

        assertEquals(0, cnt.getCounter());
    }

    static final class Counter {
        private int mCounter;
        Counter() {mCounter = 0;}

        void increment() {
            mCounter ++;
        }

        int getCounter() { return mCounter; }
    }
}
