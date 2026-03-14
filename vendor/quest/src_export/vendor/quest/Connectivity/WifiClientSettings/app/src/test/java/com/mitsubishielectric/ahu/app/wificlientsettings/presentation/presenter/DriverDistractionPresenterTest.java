package com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter;

import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.DdServiceInterface;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.DriverDistractionModel;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.IDriverDistractionModel;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view.IDriverDistractionView;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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
import java.util.HashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.Context;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, DriverDistractionModel.class})
public class DriverDistractionPresenterTest {
    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of DdServiceInterface.
     */
    @Mock
    DdServiceInterface mDdServiceInterface;

    /**
     * Instance of DdServiceInterface.
     */
    ERestrictionState state;


    /**
     * Instance of DriverDistractionModel.
     */
    @Mock
    DriverDistractionPresenter driverDistractionPresenter;

    @Mock
    IDriverDistractionPresenter iDriverDistractionPresenter;


    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = iDriverDistractionPresenter.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(iDriverDistractionPresenter, value);
    }
    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(DriverDistractionModel.class);
        when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        when(LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        iDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
    }

    /**
     * @brief Test Method used to initialize the services.
     */
    @Test
    public void testInitialize() throws Exception {
        iDriverDistractionPresenter.initialize(mock(Context.class));
    }

    @Test
    public void testAddView_if() throws Exception{
        iDriverDistractionPresenter.addView(mock(IDriverDistractionView.class));
    }

    @Test
    public void testAddView_else() throws Exception{
        iDriverDistractionPresenter.addView(null);
    }

    @Test
    public void testRemoteView_if() throws Exception{
        iDriverDistractionPresenter.removeView(mock(IDriverDistractionView.class));
    }

    @Test
    public void testRemoteView_else() throws Exception{
        iDriverDistractionPresenter.removeView(null);
    }

    @Test
    public void testOnVehicleMotionStateChanged() throws Exception{
        CopyOnWriteArrayList<IDriverDistractionView> mDriverDistractionViews = new CopyOnWriteArrayList<>();
        mDriverDistractionViews.add(mock(IDriverDistractionView.class));
        mDriverDistractionViews.add(null);
        setPrivateField("mDriverDistractionViews", mDriverDistractionViews);
        iDriverDistractionPresenter.onVehicleMotionStateChanged(ERestrictionState.NOT_RESTRICTED);
    }

    /**
     * @brief Method to get driver distraction status.
     */
    @Test
    public void testGetDriverDistractionStatus_if() throws Exception {
        setPrivateField("mDriverDistractionModel", mock(DriverDistractionModel.class));
        int result = iDriverDistractionPresenter.getDriverDistractionStatus();
        Assert.assertEquals(0, result);
    }

    @Test
    public void testGetDriverDistractionStatus_else() throws Exception {
        setPrivateField("mDriverDistractionModel", null);
        int result = iDriverDistractionPresenter.getDriverDistractionStatus();
        Assert.assertEquals(0, result);
    }
}
