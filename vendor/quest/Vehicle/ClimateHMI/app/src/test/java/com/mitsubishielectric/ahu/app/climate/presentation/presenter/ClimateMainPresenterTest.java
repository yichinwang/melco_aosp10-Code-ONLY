package com.mitsubishielectric.ahu.app.climate.presentation.presenter;

import android.content.Context;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimateMainModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.climate.presentation.view.IClimateBaseView;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ClimateMainPresenter.class, HvacServiceInterfaceManager.class, ClimateMainModel.class})
public class ClimateMainPresenterTest {

    /**
     * Instance for the ClimateDriverPresenter.
     */
    ClimateMainPresenter mClimateMainPresenter;

    /**
     * Instance of the HvacServiceInterfaceManager.
     */
    HvacServiceInterfaceManager mHvacServiceInterfaceManager;

    /**
     * Instance for the IClimateBaseView.
     */
    IClimateBaseView mIClimateBaseView;

    /**
     * Instance of the Context.
     */
    @Mock
    Context mContext;

    /**
     * Instance of Climate Base view interface.
     */
    @Mock
    private IClimateBaseView mClimateBaseFragment;

    /**
     * Variable to store instance of ClimateFrontOffModel.
     */
    @Mock
    ClimateMainModel mClimateMainModel;

    /**
     * Method to be called before a test case
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mClimateMainPresenter.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mClimateMainPresenter, value);
    }

    @Before
    public void setUp() throws Exception  {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(HvacServiceInterfaceManager.class));
        PowerMockito.whenNew(ClimateMainModel.class).withNoArguments()
                .thenReturn(mClimateMainModel);
        mClimateMainPresenter = new ClimateMainPresenter(mIClimateBaseView);
    }

    /**
     * @brief Method to test getInstance() method.
     */
    @Test
    public void test_getInstance() {
        ClimateMainPresenter result = new ClimateMainPresenter(mIClimateBaseView);
        Assert.assertNotNull(result);
    }
    /**
     * @brief Method to test start() method.
     */
    @Test
    public void test_start() {
        mClimateMainPresenter.start();
    }
    /**
     * @brief Method to test stop() method.
     */
    @Test
    public void test_stop() {
        mClimateMainPresenter.stop();
    }

    /**
     * Method to test UnbindService service.
     */
    @Test
    public void test_UnbindService() {
        mClimateMainPresenter.unBindService(mContext);
    }

    /**
     * Method to test isRearTabAvailable service.
     */
    @Test
    public void test_isRearTabAvailable() {
        mClimateMainPresenter.isRearTabAvailable();
    }

    /**
     * Method to test initialize service.
     */
    @Test
    public void test_initialize() {
        mClimateMainPresenter.initialize(mContext);
    }

    /**
     * Method to test onHvacAvailabilityComplete service.
     */
    @Test
    public void test_onHvacAvailabilityComplete() throws Exception{
        setPrivateField("mClimateBaseFragment",mClimateBaseFragment);
        when(mClimateBaseFragment.isPageLoaded()).thenReturn(true);
        when(mClimateMainModel.isRearTabAvailable()).thenReturn(true);
        when(mClimateMainModel.isSeatTabAvailable()).thenReturn(true);
        mClimateMainPresenter.onHvacAvailabilityComplete(Constants.FEATURE_UPDATE_COMPLETED);
    }



    /**
     * Method to test onHvacAvailabilityComplete service.
     */
    @Test
    public void test_onHvacAvailabilityComplete_rear() throws Exception {
        setPrivateField("mClimateBaseFragment",mClimateBaseFragment);
        when(mClimateMainModel.isRearTabAvailable()).thenReturn(true);
        mClimateMainPresenter.onHvacAvailabilityComplete(Constants.FEATURE_UPDATE_COMPLETED);
    }

    /**
     * Method to test onHvacAvailabilityComplete service.
     */
    @Test
    public void test_onHvacAvailabilityComplete_rearlower() throws Exception {
        setPrivateField("mClimateBaseFragment",mClimateBaseFragment);
        when(mClimateMainModel.isRearBlowerTabAvailable()).thenReturn(true);
        mClimateMainPresenter.onHvacAvailabilityComplete(Constants.FEATURE_UPDATE_COMPLETED);
    }
    
    /**
     * Method to test onHvacAvailabilityComplete service.
     */
    @Test
    public void test_onHvacAvailabilityComplete_seat() throws Exception {
        setPrivateField("mClimateBaseFragment",mClimateBaseFragment);
        when(mClimateMainModel.isSeatTabAvailable()).thenReturn(true);
        mClimateMainPresenter.onHvacAvailabilityComplete(Constants.FEATURE_UPDATE_COMPLETED);
    }

    /**
     * Method to test updatePageIndex service.
     */
    @Test
    public void test_updatePageIndex() {
        mClimateMainPresenter.updatePageIndex(0);
    }

    /**
     * Method to test isRearBlowerTabAvailable service.
     */
    @Test
    public void test_isRearBlowerTabAvailable() {
        mClimateMainPresenter.isRearBlowerTabAvailable();
    }

    /**
     * Method to test setClimateVisibility service.
     */
    @Test
    public void test_setClimateVisibility() {
        mClimateMainPresenter.setClimateVisibility(true);
    }

    /**
     * Method to test updateHvacAvailabilityComplete service.
     */
    @Test
    public void test_updateHvacAvailabilityComplete() {
        mClimateMainPresenter.updateHvacAvailabilityComplete();
    }

    /**
     * Method to test onClimateStatusChanged service.
     */
    @Test
    public void test_onClimateStatusChanged() throws Exception{
        when(mClimateMainModel.isRearTabAvailable()).thenReturn(true);
        setPrivateField("mClimateBaseFragment",mClimateBaseFragment);
        mClimateMainPresenter.onClimateStatusChanged(1);
        when(mClimateMainModel.isRearTabAvailable()).thenReturn(false);
        mClimateMainPresenter.onClimateStatusChanged(0);
    }
    /**
     * Method to test getFrontHvacPowerStatus service.
     */
    @Test
    public void test_getFrontHvacPowerStatus() {
        mClimateMainPresenter.getFrontHvacPowerStatus();
    }

    /**
     * Method to test isPowerStatusChanged service.
     */
    @Test
    public void test_isPowerStatusChanged() {
        int[] power = {-1, 0, 1, 2, 3, 4, 7};
        for (int j: power) {
            when(mClimateMainModel.getFrontHvacPowerStatus()).thenReturn(j);
            mClimateMainPresenter.isPowerStatusChanged();
        }
    }

    /**
     * Method to test updateNewPowerChange service.
     */
    @Test
    public void test_updateNewPowerChange() {
        mClimateMainPresenter.updateNewPowerChange();
    }

    /**
     * Method to test isServiceConnected service.
     */
    @Test
    public void test_isServiceConnected() {
        mClimateMainPresenter.isServiceConnected();
    }
}