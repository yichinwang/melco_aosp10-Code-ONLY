package com.mitsubishielectric.ahu.appservice.ota.arbiter.sm;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.ota.arbiter.IUSBListener;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.UPDATE_TYPE;
import com.mitsubishielectric.ahu.appservice.ota.common.usb.UsbUpdateFileChecker;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.HashMap;

import static com.mitsubishielectric.ahu.appservice.ota.arbiter.UPDATE_TYPE.OTA_TBM;
import static com.mitsubishielectric.ahu.appservice.ota.arbiter.UPDATE_TYPE.USB_MAPS;
import static com.mitsubishielectric.ahu.appservice.ota.arbiter.UPDATE_TYPE.USB_SYSTEM;
import static com.mitsubishielectric.ahu.appservice.ota.common.usb.UsbUpdateFileChecker.USB_MAPS_UPDATE_FILE_REGEX;
import static com.mitsubishielectric.ahu.appservice.ota.common.usb.UsbUpdateFileChecker.USB_SYSTEM_UPDATE_FILE_REGEX;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.verifyPrivate;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"android.os.Bundle",
        "android.os.Binder"})
@PrepareForTest({
        USBController.class,
        UsbUpdateFileChecker.class
})
public class USBControllerTest {
    @Mock
    private ArbiterAbstractSM mockArbiterAbstractSM;
    @Mock
    private Context mockContext;
    @Mock
    private USBListenerProxy mockUsbListenerProxy;

    private USBController usbController;
    private UPDATE_TYPE testType = UPDATE_TYPE.ROV;

    @Before
    public void init() throws Exception {
        whenNew(USBListenerProxy.class).withAnyArguments().thenReturn(mockUsbListenerProxy);
        usbController = spy(new USBController(mockContext, mockArbiterAbstractSM));
    }

    @Test
    public void addUSBListener() throws Exception {
        IUSBListener mockIusbListener = mock(IUSBListener.class);
        ASMMessage mockMessage = any(ASMMessage.class);
        when(usbController, "getUSBAddListenerMessage", testType).thenReturn(mockMessage);
        usbController.addUSBListener(testType, mockIusbListener);
        verify(mockArbiterAbstractSM).sendSMMessage(mockMessage);
    }

    @Test
    public void notifyESMConnectionStateChangeded_true() throws Exception {
        Whitebox.setInternalState(usbController, "mEsmConnected", false);
        Whitebox.setInternalState(usbController, "mIsSystemUpdateFileExistCheckRequired", true);
        usbController.notifyESMConnectionStateChangeded(true);
        assertTrue(Whitebox.getInternalState(usbController, "mEsmConnected"));
        assertFalse(Whitebox.getInternalState(usbController, "mIsSystemUpdateFileExistCheckRequired"));
        verifyPrivate(usbController).invoke("checkISSystemUpdateFileExistInternal");
    }

    @Test
    public void notifyESMConnectionStateChangeded_false() throws Exception {
        Whitebox.setInternalState(usbController, "mEsmConnected", true);
        Whitebox.setInternalState(usbController, "mIsSystemUpdateFileExistCheckRequired", true);
        usbController.notifyESMConnectionStateChangeded(false);
        assertFalse(Whitebox.getInternalState(usbController, "mEsmConnected"));
        assertTrue(Whitebox.getInternalState(usbController, "mIsSystemUpdateFileExistCheckRequired"));
        verifyPrivate(usbController, never()).invoke("checkISSystemUpdateFileExistInternal");
    }

    @Test
    public void checkISSystemUpdateFileExist_EsmConnected_true() throws Exception {
        Whitebox.setInternalState(usbController, "mEsmConnected", true);
        usbController.checkISSystemUpdateFileExist();
        verifyPrivate(usbController).invoke("checkISSystemUpdateFileExistInternal");
    }

    @Test
    public void checkISSystemUpdateFileExist_EsmConnected_false() throws Exception {
        Whitebox.setInternalState(usbController, "mEsmConnected", false);
        Whitebox.setInternalState(usbController, "mIsSystemUpdateFileExistCheckRequired", false);
        usbController.checkISSystemUpdateFileExist();
        verifyPrivate(usbController, never()).invoke("checkISSystemUpdateFileExistInternal");
        assertTrue(Whitebox.getInternalState(usbController, "mIsSystemUpdateFileExistCheckRequired"));

    }

    @Test
    public void checkISSystemUpdateFileExistInternal_true() throws Exception {
        when(usbController, "isUpdateFileExist", USB_SYSTEM_UPDATE_FILE_REGEX).thenReturn(true);
        Whitebox.invokeMethod(usbController, "checkISSystemUpdateFileExistInternal");
        verify(mockArbiterAbstractSM).sendSMMessage(ASMMessage.SM_SYSTEM_UPDATE_FILE_FOUND);
    }

    @Test
    public void checkISSystemUpdateFileExistInternal_false() throws Exception {
        when(usbController, "isUpdateFileExist", USB_SYSTEM_UPDATE_FILE_REGEX).thenReturn(false);
        Whitebox.invokeMethod(usbController, "checkISSystemUpdateFileExistInternal");
        verify(mockArbiterAbstractSM).sendSMMessage(ASMMessage.SM_SYSTEM_UPDATE_FILE_NOT_FOUND);
    }

    @Test
    public void checkIsMapsUpdateExist_USB_SYSTEM_UPDATE_FILE_REGEX() throws Exception {
        when(usbController, "isUpdateFileExist", USB_SYSTEM_UPDATE_FILE_REGEX).thenReturn(true);
        usbController.checkIsMapsUpdateExist();
        verify(mockArbiterAbstractSM).sendSMMessage(ASMMessage.SM_SYSTEM_UPDATE_FILE_FOUND_DURING_CHECK_MAPS_UPDATE_EXIST);
    }

    @Test
    public void checkIsMapsUpdateExist_USB_MAPS_UPDATE_FILE_REGEX() throws Exception {
        when(usbController, "isUpdateFileExist", USB_MAPS_UPDATE_FILE_REGEX).thenReturn(true);
        usbController.checkIsMapsUpdateExist();
        verify(mockArbiterAbstractSM).sendSMMessage(ASMMessage.SM_MAPS_UPDATE_FILE_FOUND);
    }

    @Test
    public void checkIsMapsUpdateExist_else() throws Exception {
        when(usbController, "isUpdateFileExist", USB_SYSTEM_UPDATE_FILE_REGEX).thenReturn(false);
        when(usbController, "isUpdateFileExist", USB_MAPS_UPDATE_FILE_REGEX).thenReturn(false);
        usbController.checkIsMapsUpdateExist();
        verify(mockArbiterAbstractSM).sendSMMessage(ASMMessage.SM_MAPS_UPDATE_FILE_NOT_FOUND);
    }

    @Test
    public void notifyUSBListenerStorageAttached_containsKey() throws Exception {
        HashMap<UPDATE_TYPE, IUSBListener> usbListeners = new HashMap<>();
        usbListeners.put(testType, mock(IUSBListener.class));
        when(usbController, "getUSBAttachListenersCopy").thenReturn(usbListeners);
        when(usbController.getPathToUsb()).thenReturn("test");
        PowerMockito.doNothing().when(usbController, "usbAttached", eq(testType), anyString(), any(IUSBListener.class));
        usbController.notifyUSBListenerStorageAttached(testType);
        verifyPrivate(usbController).invoke("usbAttached", eq(testType), anyString(), any(IUSBListener.class));
    }

    @Test
    public void notifyUSBListenerStorageAttached_NOT_containsKey() throws Exception {
        HashMap<UPDATE_TYPE, IUSBListener> usbListeners = new HashMap<>();
        when(usbController, "getUSBAttachListenersCopy").thenReturn(usbListeners);
        when(usbController.getPathToUsb()).thenReturn("test");
        PowerMockito.doNothing().when(usbController, "usbAttached", eq(testType), anyString(), any(IUSBListener.class));
        usbController.notifyUSBListenerStorageAttached(testType);
        verifyPrivate(usbController, never()).invoke("usbAttached", eq(testType), anyString(), any(IUSBListener.class));
    }


    @Test
    public void notifyUSBDetached() throws Exception {
        HashMap<UPDATE_TYPE, IUSBListener> usbListeners = new HashMap<>();
        usbListeners.put(testType, mock(IUSBListener.class));
        when(usbController, "getUSBAttachListenersCopy").thenReturn(usbListeners);
        PowerMockito.doNothing().when(usbController, "usbDetached", eq(testType), any(IUSBListener.class));
        usbController.notifyUSBDetached();
        verifyPrivate(usbController).invoke("usbDetached", eq(testType), any(IUSBListener.class));
    }

    @Test
    public void isUpdateFileExist_true() throws Exception {
        mockStatic(UsbUpdateFileChecker.class);
        when(UsbUpdateFileChecker.checkUSBUpdateFile("test", "test")).thenReturn("test");
        when(usbController.getPathToUsb()).thenReturn("test");
        PowerMockito.doNothing().when(usbController, "usbDetached", eq(testType), any(IUSBListener.class));
        assertTrue(Whitebox.invokeMethod(usbController, "isUpdateFileExist", "test"));
    }

    @Test
    public void isUpdateFileExist_false() throws Exception {
        mockStatic(UsbUpdateFileChecker.class);
        when(UsbUpdateFileChecker.checkUSBUpdateFile("test", "test")).thenReturn(null);
        when(usbController.getPathToUsb()).thenReturn("test");
        PowerMockito.doNothing().when(usbController, "usbDetached", eq(testType), any(IUSBListener.class));
        assertFalse(Whitebox.invokeMethod(usbController, "isUpdateFileExist", "test"));
    }

    @Test
    public void getUSBAddListenerMessage() throws Exception {
        assertEquals(ASMMessage.SM_USB_SYSTEM_LISTENER_ADD, Whitebox.invokeMethod(usbController, "getUSBAddListenerMessage", USB_SYSTEM));

        assertEquals(ASMMessage.SM_USB_MAPS_LISTENER_ADD, Whitebox.invokeMethod(usbController, "getUSBAddListenerMessage", USB_MAPS));

        assertEquals(ASMMessage.SM_NO_MESSAGE_FOUND, Whitebox.invokeMethod(usbController, "getUSBAddListenerMessage", OTA_TBM));
    }

    @Test
    public void getUSBNotifyUpdateFoundMessage() throws Exception {
        assertEquals(ASMMessage.SM_NOTIFY_SYSTEM_UPDATE_FILE_FOUND, Whitebox.invokeMethod(usbController, "getUSBNotifyUpdateFoundMessage", USB_SYSTEM));

        assertEquals(ASMMessage.SM_NOTIFY_MAPS_UPDATE_FILE_FOUND, Whitebox.invokeMethod(usbController, "getUSBNotifyUpdateFoundMessage", USB_MAPS));

        assertEquals(ASMMessage.SM_NO_MESSAGE_FOUND, Whitebox.invokeMethod(usbController, "getUSBNotifyUpdateFoundMessage", OTA_TBM));
    }

    @Test
    public void usbAttached_listener_null() throws Exception {
        Whitebox.invokeMethod(usbController, "usbAttached", testType, "test", null);
        verify(mockArbiterAbstractSM).sendSMMessage(ASMMessage.SM_CANNOT_NOTIFY_LISTENER_IS_NULL);
    }

    @Test
    public void usbAttached_listener() throws Exception {
        IUSBListener mockListener = mock(IUSBListener.class);
        Whitebox.invokeMethod(usbController, "usbAttached", testType, "test", mockListener);
        verify(mockArbiterAbstractSM).sendSMMessage(any(ASMMessage.class));
        verify(mockListener).onUSBAttached("test");
    }

    @Test(expected = RuntimeException.class)
    public void usbAttached_listener_catch() throws Exception {
        IUSBListener mockListener = mock(IUSBListener.class);
        PowerMockito.doThrow(new RuntimeException()).when(mockListener, "onUSBAttached", "test");
        Whitebox.invokeMethod(usbController, "usbAttached", testType, "test", mockListener);
        verify(mockArbiterAbstractSM).sendSMMessage(any(ASMMessage.class));
        verify(mockListener).onUSBAttached("test");
        verify(mockArbiterAbstractSM).sendSMMessage(ASMMessage.SM_LISTENER_NOTIFY_REMOTE_EXCEPTION);
    }

    @Test
    public void usbDetached_listener_null() throws Exception {
        Whitebox.invokeMethod(usbController, "usbDetached", testType, null);
        verify(mockArbiterAbstractSM).sendSMMessage(ASMMessage.SM_CANNOT_NOTIFY_LISTENER_IS_NULL);
    }

    @Test
    public void usbDetached_listener() throws Exception {
        IUSBListener mockListener = mock(IUSBListener.class);
        Whitebox.invokeMethod(usbController, "usbDetached", testType, mockListener);
        verify(mockListener).onUSBDetached();
    }

    @Test(expected = RuntimeException.class)
    public void usbDetached_listener_catch() throws Exception {
        IUSBListener mockListener = mock(IUSBListener.class);
        PowerMockito.doThrow(new RuntimeException()).when(mockListener, "onUSBDetached");
        Whitebox.invokeMethod(usbController, "usbDetached", testType, mockListener);
        verify(mockListener).onUSBDetached();
        verify(mockArbiterAbstractSM).sendSMMessage(ASMMessage.SM_LISTENER_NOTIFY_REMOTE_EXCEPTION);
    }

    @Test
    public void getUSBAttachListenersCopy() throws Exception {
        HashMap<UPDATE_TYPE, IUSBListener> usbListeners = new HashMap<>();
        usbListeners.put(testType, mock(IUSBListener.class));
        Whitebox.setInternalState(usbController, "mUSBAttachListeners", usbListeners);
        assertEquals(usbListeners.get(testType), ((HashMap<UPDATE_TYPE, IUSBListener>)Whitebox.invokeMethod(usbController, "getUSBAttachListenersCopy")).get(testType));
    }

}
