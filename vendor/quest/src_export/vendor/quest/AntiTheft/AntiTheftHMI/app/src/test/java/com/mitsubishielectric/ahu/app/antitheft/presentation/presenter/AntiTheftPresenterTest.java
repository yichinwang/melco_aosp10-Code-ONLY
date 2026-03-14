package com.mitsubishielectric.ahu.app.antitheft.presentation.presenter;

import android.content.Context;
import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.app.antitheft.AntiTheftService;
import com.mitsubishielectric.ahu.app.antitheft.common.constant.AntiTheftConstants;
import com.mitsubishielectric.ahu.app.antitheft.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.app.antitheft.data.cpucom.AntiTheftManager;
import com.mitsubishielectric.ahu.app.antitheft.domain.model.AntiTheftModel;
import com.mitsubishielectric.ahu.app.antitheft.presentation.view.IAntiTheftView;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(RobolectricTestRunner.class)
@PrepareForTest({TraceLog.class,
        LogUtility.class,
        AntiTheftManager.class})
/**
 * @brief Test class for AntiTheftPresenter.class
 */
public class AntiTheftPresenterTest {

    /**
     * Instance of mock object of AntiTheftModel.
     */
    @Mock
    private AntiTheftModel mAntiTheftModel;

    /**
     * Instance of IAntiTheftView.
     */
    @Mock
    private IAntiTheftView mAntiTheftView;

    /**
     * variable to store mock object of Context
     */
    @Mock
    private Context mContext;

    /**
     * variable to store mock object of AntiTheftPresenter
     */
    @InjectMocks
    private AntiTheftPresenter mAntiTheftPresenter;

    /**
     * Variable to hold antitheft code value with manual id.
     */
    private static final String MANUAL_ID_VALUE= "1234";

    /**
     * Variable to hold antitheft code value with ok id.
     */
    private static final String OK_ID_VALUE = "123";

    /**
     * Variable to hold antitheft code value which is empty.
     */
    private static final String EMPTY = "";

    /**
     * Variable to hold valid invocation value.
     */
    private static final int VALID_INVOCATION = 1;

    /**
     * Variable to hold invalid invocation value.
     */
    private static final int INVALID_INVOCATION = 0;

    /**
     * Variable to store the object of TraceLog.
     **/
    protected TraceLog mTraceLog;


    /**
     * Variable to store the object of LogUtility.
     **/
    protected LogUtility mLogUtility;


    /**
     * Variable to store the object of AntiTheftManager.
     **/
    protected AntiTheftManager mAntiTheftManager;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
    }


    /**
     * Method to test antitheft code empty value.
     */
    @Test
    public void test_checkAntiTheftCodeEmpty() {
        mAntiTheftPresenter.checkAntiTheftCode(EMPTY);
        verify(mAntiTheftModel, times(INVALID_INVOCATION)).
                checkAntiTheftCode(AntiTheftConstants.AntiTheftManualId.ZERO_ID, EMPTY);
    }


    /**
     * Method to test antitheft code with length four.
     */
    @Test
    public void test_checkAntiTheftCodeManualId() {
        mAntiTheftPresenter.checkAntiTheftCode(MANUAL_ID_VALUE);
    }

    /**
     * Method to test antitheft code with which is lesser then four.
     */
    @Test
    public void test_checkAntiTheftCode_OkId() {
        mAntiTheftPresenter.checkAntiTheftCode(OK_ID_VALUE);
        verify(mAntiTheftModel, times(INVALID_INVOCATION)).
                checkAntiTheftCode(AntiTheftConstants.ResultId.OK_ID, OK_ID_VALUE);
    }

    /**
     * Method to test initialization of service
     */
    @Test
    public void test_initialize() {
        mAntiTheftPresenter.initialize(mContext);
    }

    /**
     * Method to test service Unbind
     */
    @Test
    public void test_serviceUnbind() {
        mAntiTheftPresenter.initialize(mContext);
        mAntiTheftPresenter.serviceUnbind();
    }

    /**
     * Method to test when antitheft state off is notified
     */
    @Test
    public void test_notifyAntiTheftStateOff() {
        mAntiTheftPresenter.notifyAntiTheftStateOff();
        verify(mAntiTheftView, times(VALID_INVOCATION)).finishAntiTheftView();
    }

    /**
     * @brief Method to test launchAppDrawer
     */
    @Test
    public void test_launchAppDrawer() {
        mAntiTheftPresenter.launchAppDrawer();
    }

    /**
     * @brief Method to test launchAppDrawer
     */
    @Test
    public void test_reInitiateUiComponents() {
        mAntiTheftPresenter.reInitiateUiComponents();
    }

}