package com.mitsubishielectric.ahu.app.antitheft.domain.model;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.app.antitheft.AntiTheftService;
import com.mitsubishielectric.ahu.app.antitheft.common.components.Util;
import com.mitsubishielectric.ahu.app.antitheft.common.constant.AntiTheftConstants;
import com.mitsubishielectric.ahu.app.antitheft.data.cpucom.AntiTheftManager;
import com.mitsubishielectric.ahu.app.antitheft.data.cpucom.AntiTheftResponseStructure;
import com.mitsubishielectric.ahu.app.antitheft.data.hmisupport.IHmiSupportManager;
import com.mitsubishielectric.ahu.app.antitheft.presentation.presenter.AntiTheftPresenter;
import com.mitsubishielectric.ahu.app.antitheft.presentation.presenter.IAntiTheftPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.nio.ByteBuffer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(PowerMockRunner.class)
@PrepareForTest({AntiTheftManager.class,
                 TraceLog.class, Log.class, LogUtility.class})
public class AntiTheftModelTest {

    /**
     * Instance of mock object of AntiTheftService.
     */
    @Mock
    private AntiTheftService mAntiTheftService;

    /**
     * Instance of  mock object of AntiTheftPresenter
     */
    @Mock
    private IAntiTheftPresenter mAntiTheftPresenter;

    /**
     * Instance of mock object of AntiTheftModel.
     */
    @InjectMocks
    private AntiTheftModel antiTheftModel;

    /**
     * Instance of mock object of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Variable to hold valid invocation value.
     */
    private static final int VALID_INVOCATION = 1;

    /**
     * Variable to hold antitheft code value with manual id.
     */
    private static final String MANUAL_ID_VALUE= "1234";

    /**
     * Variable to store the object of AntiTheftManager.
     **/
    protected AntiTheftManager mAntiTheftManager;


    /**
     * Variable to store the object of TraceLog.
     **/
    protected TraceLog mTraceLog;


    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);
    }

    /*
     * Method to check if entered anti-theft code is correct or not.
     */
    @Test
    public void test_checkAntiTheftCode() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        antiTheftModel.checkAntiTheftCode(AntiTheftConstants. AntiTheftManualId.ONE_ID,MANUAL_ID_VALUE);
        verify(mAntiTheftService,times(VALID_INVOCATION)).
                checkEnteredCode(AntiTheftConstants. AntiTheftManualId.ONE_ID,MANUAL_ID_VALUE);
    }

    /**
     * Method to add presenter.
     */
    @Test
    public void test_addAntiTheftPresenter() {
        antiTheftModel.addAntiTheftPresenter(mAntiTheftPresenter);
        Field mAntiTheftPresenterField = null;
        Object value = null;
        try {
            mAntiTheftPresenterField = AntiTheftModel.class
                    .getDeclaredField("mAntiTheftPresenter");
            mAntiTheftPresenterField.setAccessible(true);
            value = mAntiTheftPresenterField.get(antiTheftModel);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        Assert.assertEquals(mAntiTheftPresenter, (IAntiTheftPresenter) value);
    }

    /**
     * Method to test bind service.
     */
    @Test
    public void test_bindService() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.mockStatic(AntiTheftManager.class);
        mAntiTheftManager = mock(AntiTheftManager.class);
        PowerMockito.when(AntiTheftManager.getInstance()).thenReturn(mAntiTheftManager);
        antiTheftModel.initializeService(mContext);
    }

    /**
     * @brief Method to test unbindService()
     */
    @Test
    public void test_unbindService() {
        PowerMockito.mockStatic(AntiTheftManager.class);
        mAntiTheftManager = mock(AntiTheftManager.class);
        PowerMockito.when(AntiTheftManager.getInstance()).thenReturn(mAntiTheftManager);
        antiTheftModel.initializeService(mContext);
        antiTheftModel.unbindAntiTheftService();
    }

    /**
     * Method to test when antitheft state off is notified
     */
    @Test
    public void test_notifyAntiTheftStateOff() {
        antiTheftModel.notifyAntiTheftStateOff();
        verify(mAntiTheftPresenter,times(VALID_INVOCATION)).notifyAntiTheftStateOff();
    }

    /**
     * Method to launch ap drawer
     */
    @Test
    public void test_launchAppDrawer() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "info", int.class, String.class));
        antiTheftModel.launchAppDrawer();
    }

    /**
     * Method to launch ap drawer
     */
    @Test
    public void test_onServiceConnected() {
        ComponentName name = mock(ComponentName.class);
        IBinder service = mock(AntiTheftService.AntiTheftBinder.class);
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        antiTheftModel.onServiceConnected(name, service);
    }

    /**
     * Method to launch ap drawer
     */
    @Test
    public void test_onServiceDisconnected() {
        ComponentName name = mock(ComponentName.class);
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        antiTheftModel.onServiceDisconnected(name);
    }

}
