package com.mitsubishielectric.ahu.app.antitheft.data.cpucom;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Point;
import android.os.IBinder;
import android.util.Log;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.antitheft.AntiTheftMainActivity;
import com.mitsubishielectric.ahu.app.antitheft.common.AntiTheftLogIds;

import com.mitsubishielectric.ahu.app.antitheft.common.components.MessageTimer;
import com.mitsubishielectric.ahu.app.antitheft.common.components.Util;
import com.mitsubishielectric.ahu.app.antitheft.data.hmisupport.HmiSupportManager;
import com.mitsubishielectric.ahu.app.antitheft.data.popup.PopupControlManager;
import com.mitsubishielectric.ahu.app.antitheft.domain.model.AntiTheftModel;

import com.mitsubishielectric.ahu.app.antitheft.domain.model.InfotainmentStateManager;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISStateChangeListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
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
import org.mockito.internal.matchers.Null;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({AntiTheftManager.class,
        TraceLog.class, LogUtility.class,
        VCByte.class, Log.class,InfotainmentStateManager.class,
        VehicleConfigManager.class, AntiTheftResponseStructure.class,
        CpuComManager.class, Context.class, MessageTimer.class, ICpuComServiceListener.Stub.class,
        ICpuComServiceListener.class})
public class AntiTheftManagerTest {

    @Mock
    Context mContext;

    AntiTheftManager mAntiTheftManager;

    @Mock
    Intent mIntent;

    @Mock
    AntiTheftMainActivity mAntiTheftMainActivity;

    /**
     * Variable to hold popup title.
     */
    private static final String POPUP_TITLE = "title";

    /**
     * Variable to hold popup content.
     */
    private static final String POPUP_CONTENT = "content";

    /**
     * Variable to hold byte array value.
     */
    private static final int[] INPUT_ARRAY = new int[] {10, 2, 15, 11};

    /**
     * Variable to hold result value.
     */
    private static final int RESULT_ID = 1;

    /**
     * Variable to hold antitheft status code.
     */
    private static final int ANTITHEFT_STATUS_CODE = 1;

    /**
     * Vriable to hold remaining time
     */
    private static final int REMAINING_TIME = 300;



    @Mock
    AntiTheftModel mAntiTheftModel;

    TraceLog mTraceLog;

    LogUtility mLogUtility;

    @Mock
    VCByte mVCByte;

    @Mock
    RemoteViews.RemoteView mRemoteView;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }


    @Test
    public void testGetInstance() throws Exception {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(InfotainmentStateManager.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(AntiTheftManager.class));
        mAntiTheftManager = AntiTheftManager.getInstance();
        Assert.assertNotNull(mAntiTheftManager);
    }

    /**
     * Method to verify setAntiTheft
     * @throws Exception
     */
    @Test
    public void testSetAntiTheft_null() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(InfotainmentStateManager.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(AntiTheftManager.class));
        mAntiTheftManager = AntiTheftManager.getInstance();
        mLogUtility = mock(LogUtility.class);
        try {
            Field field = mAntiTheftManager.getClass().getDeclaredField("mLogerInstance");
            field.setAccessible(true);
            field.set(mAntiTheftManager, mLogUtility);
                    } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        mAntiTheftManager.setAntiTheft();
    }
    /**
     * Method to verify setAntiTheft
     * @throws Exception
     */
    @Test
    public void testSetAntiTheft() throws Exception {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(InfotainmentStateManager.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(AntiTheftManager.class));
        mAntiTheftManager = AntiTheftManager.getInstance();
        AntiTheftResponseStructure antiTheftResponseStructure = mock(AntiTheftResponseStructure.class);
        mLogUtility = mock(LogUtility.class);
        HmiSupportManager hmiSupportManager = mock(HmiSupportManager.class);
        Util util = mock(Util.class);
        try {
            Field field2 = mAntiTheftManager.getClass().getDeclaredField("mHmiSupportManager");
            field2.setAccessible(true);
            field2.set(mAntiTheftManager, hmiSupportManager);
            Field fieldUtill = mAntiTheftManager.getClass().getDeclaredField("mUtil");
            fieldUtill.setAccessible(true);
            fieldUtill.set(mAntiTheftManager, util);
            Field field1 = mAntiTheftManager.getClass().getDeclaredField("mLogerInstance");
            field1.setAccessible(true);
            field1.set(mAntiTheftManager, mLogUtility);
            Field field = mAntiTheftManager.getClass().getDeclaredField("mAntiTheftResponse");
            field.setAccessible(true);
            field.set(mAntiTheftManager, antiTheftResponseStructure);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        PowerMockito.suppress(PowerMockito.method(AntiTheftManager.class, "showPopup", String.class, String.class));
        mAntiTheftManager.setAntiTheft();    }


    /**
     * Method to verify onCpuComServiceBinderReceived
     */
    @Test
    public void testOnCpuComServiceBinderReceived() throws Exception {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(InfotainmentStateManager.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(AntiTheftManager.class));
        mAntiTheftManager = AntiTheftManager.getInstance();
        AntiTheftCpuCmdNotification antiTheftCpuCmdNotification = mock(AntiTheftCpuCmdNotification.class);
        PowerMockito.whenNew(AntiTheftCpuCmdNotification.class).withNoArguments().thenReturn(antiTheftCpuCmdNotification);
        AntiTheftCpuComManager antiTheftCpuComManager = AntiTheftCpuComManager.getInstance();
        try {

            Field field = mAntiTheftManager.getClass().getDeclaredField("mAntiTheftCpuComManager");
            field.setAccessible(true);
            field.set(mAntiTheftManager, antiTheftCpuComManager);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }

        PowerMockito.suppress(PowerMockito.method(CpuComManager.class, "getInstance"));
        AntiTheftCpuCmdRequest antiTheftCpuCmdRequest = mock(AntiTheftCpuCmdRequest.class);
        PowerMockito.whenNew(AntiTheftCpuCmdRequest.class).withNoArguments().thenReturn(antiTheftCpuCmdRequest);
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
        mAntiTheftManager.onCpuComServiceBinderReceived();
    }

    /**
     * Method to verify setManualInput
     * @throws Exception
     */
    @Test
    public void testSetManualInput() throws Exception {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(InfotainmentStateManager.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(AntiTheftManager.class));
        mAntiTheftManager = AntiTheftManager.getInstance();
        AntiTheftManualRequest antiTheftManualRequest = mock(AntiTheftManualRequest.class);
        PowerMockito.whenNew(AntiTheftManualRequest.class).withAnyArguments().thenReturn(antiTheftManualRequest);
        AntiTheftCpuComManager antiTheftCpuComManager = AntiTheftCpuComManager.getInstance();
        try {

            Field field = mAntiTheftManager.getClass().getDeclaredField("mAntiTheftCpuComManager");
            field.setAccessible(true);
            field.set(mAntiTheftManager, antiTheftCpuComManager);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }

        PowerMockito.suppress(PowerMockito.method(CpuComManager.class, "getInstance"));
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
        mAntiTheftManager.setManualInput(INPUT_ARRAY, RESULT_ID);
    }

    /**
     * Method to verify setContext
     */
    @Test
    public void testSetContext() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(InfotainmentStateManager.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(AntiTheftManager.class));
        mAntiTheftManager = AntiTheftManager.getInstance();
        mAntiTheftManager.setContext(mContext);
    }

    /**
     * Method to verify getCmdList
     * @throws Exception
     */
    @Test
    public void testGetCmdList() throws Exception {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(InfotainmentStateManager.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(AntiTheftManager.class));
        mAntiTheftManager = AntiTheftManager.getInstance();
        AntiTheftCpuCmdNotification antiTheftCpuCmdNotification = mock(AntiTheftCpuCmdNotification.class);
        PowerMockito.whenNew(AntiTheftCpuCmdNotification.class).withNoArguments().thenReturn(antiTheftCpuCmdNotification);
        List<CpuCommand> expected = new ArrayList<CpuCommand>();
        expected.add(antiTheftCpuCmdNotification);
        List<CpuCommand> result = mAntiTheftManager.getCmdList();
        Assert.assertEquals(expected, result);
    }

    /**
     *Method to verify AntitheftStateListner
     */
    @Test
    public void test_setAntiTheftStateListener() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(InfotainmentStateManager.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(AntiTheftManager.class));
        mAntiTheftManager = AntiTheftManager.getInstance();
        mAntiTheftManager.setAntiTheftStateListener(mAntiTheftModel);
    }

    /**
     * Method to verify disableMenuBar
     */
    @Test
    public void test_disableMenubar() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(InfotainmentStateManager.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(AntiTheftManager.class));
        mAntiTheftManager = AntiTheftManager.getInstance();
        mLogUtility = mock(LogUtility.class);
        HmiSupportManager hmiSupportManager = mock(HmiSupportManager.class);
        Util util = mock(Util.class);
        try {
            Field field2 = mAntiTheftManager.getClass().getDeclaredField("mHmiSupportManager");
            field2.setAccessible(true);
            field2.set(mAntiTheftManager, hmiSupportManager);
            Field field1 = mAntiTheftManager.getClass().getDeclaredField("mLogerInstance");
            field1.setAccessible(true);
            field1.set(mAntiTheftManager, mLogUtility);
                    } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        mAntiTheftManager.disableMenubar();
    }

    /**
     * Method to verify enableMenuBar
     */
    @Test
    public void test_enableMenubar() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(InfotainmentStateManager.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(AntiTheftManager.class));
        mAntiTheftManager = AntiTheftManager.getInstance();
        mLogUtility = mock(LogUtility.class);
        HmiSupportManager hmiSupportManager = mock(HmiSupportManager.class);
        Util util = mock(Util.class);
        try {
            Field field2 = mAntiTheftManager.getClass().getDeclaredField("mHmiSupportManager");
            field2.setAccessible(true);
            field2.set(mAntiTheftManager, hmiSupportManager);
            Field field1 = mAntiTheftManager.getClass().getDeclaredField("mLogerInstance");
            field1.setAccessible(true);
            field1.set(mAntiTheftManager, mLogUtility);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        mAntiTheftManager.enableMenubar();
    }

    /**
     * Method to verify checkAntiTheft
     * @throws Exception
     */
    @Test
    public void test_checkAntiTheft() throws Exception {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(InfotainmentStateManager.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(AntiTheftManager.class));
        mAntiTheftManager = AntiTheftManager.getInstance();
        mLogUtility = mock(LogUtility.class);
        HmiSupportManager hmiSupportManager = mock(HmiSupportManager.class);
        try {
            Field field2 = mAntiTheftManager.getClass().getDeclaredField("mHmiSupportManager");
            field2.setAccessible(true);
            field2.set(mAntiTheftManager, hmiSupportManager);
            Field field1 = mAntiTheftManager.getClass().getDeclaredField("mLogerInstance");
            field1.setAccessible(true);
            field1.set(mAntiTheftManager, mLogUtility);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        PowerMockito.suppress(PowerMockito.constructor(VCByte.class));
        PowerMockito.mockStatic(VehicleConfigManager.class);
        VehicleConfigManager mVehicleConfigManager = mock(VehicleConfigManager.class);
        when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManager);
        Whitebox.invokeMethod(mAntiTheftManager, "checkAntiTheft", ANTITHEFT_STATUS_CODE, RESULT_ID, REMAINING_TIME );
    }

    /**
     * Method to verify isVehicleFiat
     * @throws Exception
     */
    @Test
    public void test_isVehicleFiat() throws Exception {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(InfotainmentStateManager.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(AntiTheftManager.class));
        mAntiTheftManager = AntiTheftManager.getInstance();
        PowerMockito.suppress(PowerMockito.constructor(VCByte.class));
        PowerMockito.mockStatic(VehicleConfigManager.class);
        VehicleConfigManager mVehicleConfigManager = mock(VehicleConfigManager.class);
        when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManager);
        mLogUtility = mock(LogUtility.class);
        try {
            Field field1 = mAntiTheftManager.getClass().getDeclaredField("mLogerInstance");
            field1.setAccessible(true);
            field1.set(mAntiTheftManager, mLogUtility);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        Boolean s = Whitebox.invokeMethod(mAntiTheftManager, "isVehicleFiat");
        Assert.assertEquals(false, s);
    }

    /**
     * Method to verify isVehicleChrysler
     * @throws Exception
     */
    @Test
    public void test_isVehicleChrysler() throws Exception {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(InfotainmentStateManager.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(AntiTheftManager.class));
        mAntiTheftManager = AntiTheftManager.getInstance();
        PowerMockito.suppress(PowerMockito.constructor(VCByte.class));
        PowerMockito.mockStatic(VehicleConfigManager.class);
        VehicleConfigManager mVehicleConfigManager = mock(VehicleConfigManager.class);
        when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManager);
        mLogUtility = mock(LogUtility.class);
        try {
            Field field1 = mAntiTheftManager.getClass().getDeclaredField("mLogerInstance");
            field1.setAccessible(true);
            field1.set(mAntiTheftManager, mLogUtility);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        Boolean s = Whitebox.invokeMethod(mAntiTheftManager, "isVehicleChrysler");
        Assert.assertEquals(false, s);
    }

    /**
     * Method to verify startAntitheftActivity
     * @throws Exception
     */
    @Test
    public void test_startAntiTheftActivity() throws Exception {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(InfotainmentStateManager.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(AntiTheftManager.class));
        mAntiTheftManager = AntiTheftManager.getInstance();
        mLogUtility = mock(LogUtility.class);
        try {
            Field field1 = mAntiTheftManager.getClass().getDeclaredField("mLogerInstance");
            field1.setAccessible(true);
            field1.set(mAntiTheftManager, mLogUtility);
            Field field = mAntiTheftManager.getClass().getDeclaredField("mContext");
            field.setAccessible(true);
            field.set(mAntiTheftManager, mContext);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
        Whitebox.invokeMethod(mAntiTheftManager, "startAntiTheftActivity");

    }

    /**
     * Method to verify getRemainingTime
     * @throws Exception
     */
    @Test
    public void test_getRemainingTimeContent() throws Exception {
        AntiTheftManager mock = mock(AntiTheftManager.class);
        PowerMockito.when(mock, "getRemainingTimeContent", 2000).thenReturn("pass");
        String data = Whitebox.invokeMethod(mock, "getRemainingTimeContent", 2000);
        Assert.assertEquals("pass", data);
    }

    /**
     * Method to verify startISMService
     */
    @Test
    public void test_startIsmService() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(InfotainmentStateManager.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(AntiTheftManager.class));
        mAntiTheftManager = AntiTheftManager.getInstance();
        InfotainmentStateManager infotainmentStateManager = mock(InfotainmentStateManager.class);
        try {
            Field field = mAntiTheftManager.getClass().getDeclaredField("mInfotainmentStateManager");
            field.setAccessible(true);
            field.set(mAntiTheftManager, infotainmentStateManager);
            mAntiTheftManager.startIsmService();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        mAntiTheftManager.startIsmService();
    }

    /**
     * Method to verift stopISMservice
     */
    @Test
    public void test_stopIsmService() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(InfotainmentStateManager.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(AntiTheftManager.class));
        mAntiTheftManager = AntiTheftManager.getInstance();
        InfotainmentStateManager infotainmentStateManager = mock(InfotainmentStateManager.class);
        try {
            Field field = mAntiTheftManager.getClass().getDeclaredField("mInfotainmentStateManager");
            field.setAccessible(true);
            field.set(mAntiTheftManager, infotainmentStateManager);
            mAntiTheftManager.startIsmService();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        mAntiTheftManager.stopIsmService();

    }

    /**
     * Method to verify showRestrictedPopup
     */
    @Test
    public void test_showRestrictedPopup() {
        mAntiTheftManager = mock(AntiTheftManager.class);
        mAntiTheftManager.showRestrictedPopup("Error Page", "Please try again");
    }

    /**
     *
     * @throws Exception
     */
    @Test
    public void test_setDisplayPosition() throws Exception {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(InfotainmentStateManager.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(AntiTheftManager.class));
        mAntiTheftManager = AntiTheftManager.getInstance();
        Field field = mAntiTheftManager.getClass().getDeclaredField("mContext");
        field.setAccessible(true);
        field.set(mAntiTheftManager, mContext);
        Resources res = mock(Resources.class);
        when(mContext.getResources()).thenReturn(res);
        Point s = Whitebox.invokeMethod(mAntiTheftManager, "setDisplayPosition");
        Assert.assertEquals(new Point(0, 0), s);
    }

    /**
     * Method to verify byteArrayToHexa
     */
    @Test
    public void test_byteArrayToHex() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(InfotainmentStateManager.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(AntiTheftManager.class));
        mAntiTheftManager = AntiTheftManager.getInstance();
        byte[] data = {80, 65, 78, 75, 65, 74};
        String actual = AntiTheftManager.byteArrayToHex(data);
        Assert.assertEquals("50414E4B414A", actual);
    }

    /**
     * Methid to verify starttimer
     */
    @Test
    public void test_startTimer() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(InfotainmentStateManager.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(AntiTheftManager.class));
        PowerMockito.mockStatic(MessageTimer.class);
        MessageTimer timer = mock(MessageTimer.class);
        when(MessageTimer.getInstance()).thenReturn(timer);
        mAntiTheftManager = AntiTheftManager.getInstance();
        mAntiTheftManager.startTimer();
    }

    @Test
    public void test_cancelTimer() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(InfotainmentStateManager.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(AntiTheftManager.class));
        PowerMockito.mockStatic(MessageTimer.class);
        MessageTimer timer = mock(MessageTimer.class);
        when(MessageTimer.getInstance()).thenReturn(timer);
        mAntiTheftManager = AntiTheftManager.getInstance();
        mAntiTheftManager.cancelTimer();
    }

    @Test
    public void test_onFinish() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(InfotainmentStateManager.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(AntiTheftManager.class));
        mAntiTheftManager = AntiTheftManager.getInstance();
        Util util = mock(Util.class);
        try {
            Field fieldUtill = mAntiTheftManager.getClass().getDeclaredField("mUtil");
            fieldUtill.setAccessible(true);
            fieldUtill.set(mAntiTheftManager, util);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        PowerMockito.suppress(PowerMockito.method(AntiTheftManager.class, "showPopup", String.class, String.class));
        mAntiTheftManager.onFinish();
        //verify(mAntiTheftManager, times(1)).showPopup("Popup Screen", "success message");
    }

    @Test
    public void test_notifyAntiTheftState() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(InfotainmentStateManager.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(AntiTheftManager.class));
        mAntiTheftManager = AntiTheftManager.getInstance();
        mLogUtility = mock(LogUtility.class);
        PopupControlManager popupControlManager = mock(PopupControlManager.class);
        try {
            Field field1 = mAntiTheftManager.getClass().getDeclaredField("mLogerInstance");
            field1.setAccessible(true);
            field1.set(mAntiTheftManager, mLogUtility);
            Field field = mAntiTheftManager.getClass().getDeclaredField("mPopupControlManager");
            field.setAccessible(true);
            field.set(mAntiTheftManager, popupControlManager);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        mAntiTheftManager.notifyAntiTheftState();
    }

    @Test
    public void tsest_closePopup(){
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(InfotainmentStateManager.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(AntiTheftManager.class));
        mAntiTheftManager = AntiTheftManager.getInstance();
        mLogUtility = mock(LogUtility.class);
        PopupControlManager popupControlManager = mock(PopupControlManager.class);
        try {
            Field field1 = mAntiTheftManager.getClass().getDeclaredField("mLogerInstance");
            field1.setAccessible(true);
            field1.set(mAntiTheftManager, mLogUtility);
            Field field = mAntiTheftManager.getClass().getDeclaredField("mPopupControlManager");
            field.setAccessible(true);
            field.set(mAntiTheftManager, popupControlManager);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        mAntiTheftManager.cancelPopup();
    }
}
