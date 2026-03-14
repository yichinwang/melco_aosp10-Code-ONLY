package com.mitsubishielectric.ahu.app.antitheft.data.popup;

import android.content.Intent;
import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.app.antitheft.common.constant.AntiTheftConstants;
import com.mitsubishielectric.ahu.app.antitheft.data.cpucom.AntiTheftManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupObserver;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Arrays;

import static org.mockito.Mockito.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest({TraceLog.class,
                 LogUtility.class,
                 PopupControlManager.class,
                 PopupManager.class, Log.class})
public class PopupControlManagerAutoTest {

    @Mock
    ExtPopupUpdateInfo mExtPopupUpdateInfo;
    @Mock
    ExtPopupReqInfo mExtPopupReqInfo;
    @Mock
    ExtPopupNotificationListener mExtPopupNotificationListener;
    @Mock
    Intent mClickIntent;
    @Mock
    Intent mCreateIntent;
    @Mock
    IBinder service;

    PopupControlManager mPopupControlManager;


    /**
     * Variable to hold valid receipt no.
     */
    public static final int RECEIPTNO_VALID = 1;

    /**
     * Variable to hold result value.
     */
    private static final int RECIEPT_NO = 1;

    /**
     * Variable to store the object of TraceLog.
     **/
    protected TraceLog mTraceLog;

    /**
     * Variable to store the object of LogUtility.
     **/
    protected LogUtility mLogUtility;

    @Mock
    private IPopupObserver mPopupObserver;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testshow() {
        mPopupControlManager = PopupControlManager.getInstance();
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "info", int.class, String.class));
        PowerMockito.mockStatic(PopupManager.class);
        PopupManager popupManager = mock(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        int result = mPopupControlManager.show(mExtPopupReqInfo,mExtPopupNotificationListener);
        Assert.assertEquals(0, result);
    }

    @Test
    public void testshow_null() {
        mPopupControlManager = PopupControlManager.getInstance();
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "info", int.class, String.class));
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
        int result = mPopupControlManager.show(mExtPopupReqInfo,null);
        Assert.assertEquals(0, result);
    }

     @Test
    public void testCancel() throws Exception {
         mPopupControlManager = PopupControlManager.getInstance();
         PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
         PowerMockito.suppress(PowerMockito.method(LogUtility.class, "info", int.class, String.class));
         PowerMockito.mockStatic(PopupManager.class);
         PopupManager popupManager = mock(PopupManager.class);
         when(PopupManager.getInstance()).thenReturn(popupManager);
         boolean result = mPopupControlManager.cancel(RECEIPTNO_VALID, true);
         Assert.assertEquals(false, result);
     }

    @Test
    public void testUpdate() {
        mPopupControlManager = PopupControlManager.getInstance();
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.mockStatic(PopupManager.class);
        PopupManager popupManager = mock(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        boolean result = mPopupControlManager.update(RECEIPTNO_VALID, mExtPopupUpdateInfo);
        Assert.assertEquals(false, result);
    }

    @Test
    public void testAddObserver() {
        mPopupControlManager = PopupControlManager.getInstance();
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.mockStatic(PopupManager.class);
        PopupManager popupManager = mock(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        boolean result = mPopupControlManager.addObserver(mPopupObserver);
        Assert.assertEquals(false, result);
    }

    @Test
    public void testRemoveObserver() {
        mPopupControlManager = PopupControlManager.getInstance();
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.mockStatic(PopupManager.class);
        PopupManager popupManager = mock(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        boolean result = mPopupControlManager.removeObserver(mPopupObserver);
        Assert.assertEquals(false, result);
    }

    @Test
    public void testGetReceiptNumberIntent() {
        mPopupControlManager = PopupControlManager.getInstance();
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.mockStatic(PopupManager.class);
        PopupManager popupManager = mock(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        int result = mPopupControlManager.getReceiptNumber(mCreateIntent);
        Assert.assertEquals(0, result);
    }

    @Test
    public void testGetReceiptNumber() {
        mPopupControlManager = PopupControlManager.getInstance();
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        int result = mPopupControlManager.getReceiptNumber();
        Assert.assertEquals(0, result);
    }

    @Test
    public void testSetPopupBinder() {
        mPopupControlManager = PopupControlManager.getInstance();
        PowerMockito.suppress(PowerMockito.method(PopupManager.class, "setBinder"));
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "info", int.class, String.class));
        mPopupControlManager.setPopupBinder(service);

    }

    @Test
    public void testSetPopupBinder_null() {
        mPopupControlManager = PopupControlManager.getInstance();
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "info", int.class, String.class));
        mPopupControlManager.setPopupBinder(null);

    }

    @Test
    public void testCreateIntent() {
        mPopupControlManager = PopupControlManager.getInstance();
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.mockStatic(PopupManager.class);
        PopupManager popupManager = mock(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        Intent result = mPopupControlManager.createIntent();
        Assert.assertEquals(null, result);
    }

    @Test
    public void testRegisterIntent() throws Exception {
        mPopupControlManager = PopupControlManager.getInstance();
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.mockStatic(PopupManager.class);
        PopupManager popupManager = mock(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        boolean result = mPopupControlManager.registerIntent(mClickIntent, RECIEPT_NO);
        Assert.assertEquals(false, result);
    }

    @Test
    public void testRegisterIntent2() throws Exception {
        mPopupControlManager = PopupControlManager.getInstance();
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.mockStatic(PopupManager.class);
        PopupManager popupManager = mock(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        boolean result = mPopupControlManager.registerIntent(Arrays.<Intent>asList(), RECIEPT_NO);
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_setReceitNumber() {
        mPopupControlManager = PopupControlManager.getInstance();
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        mPopupControlManager.setReceiptNumber(1);
    }
}
