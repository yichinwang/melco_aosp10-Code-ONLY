package com.mitsubishielectric.ahu.app.climate.presentation.presenter;

import com.mitsubishielectric.ahu.app.climate.domain.model.ClimateFrontBaseModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.climate.domain.model.IClimateFrontBaseModelNotify;
import com.mitsubishielectric.ahu.app.climate.presentation.view.IClimateFrontBaseView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import org.mockito.MockitoAnnotations;
import org.powermock.reflect.Whitebox;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import java.lang.reflect.Field;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ClimateFrontBasePresenter.class, ClimateFrontBaseModel.class,
        IClimateFrontBaseView.class, HvacServiceInterfaceManager.class})
public class ClimateFrontBasePresenterTest {

    /**
     * Instance of the ClimateFrontBasePresenter.
     */
    @Mock
    ClimateFrontBasePresenter mClimateFrontBasePresenter;

    /**
     * Instance of the IClimateFrontBaseView.
     */
    @Mock
    IClimateFrontBaseView mClimateFrontBaseFragment;

    /**
     * Instance of the ClimateFrontBaseModel.
     */
    @Mock
    ClimateFrontBaseModel mClimateFrontBaseModel;

    /**
     * Instance of the IClimateFrontBaseModelNotify.
     */
    Object mIClimateFrontBaseModelNotifyObject;


    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(LogUtility.class));
        suppress(constructor(HvacServiceInterfaceManager.class));
        PowerMockito.whenNew(ClimateFrontBaseModel.class).withNoArguments()
                .thenReturn(mClimateFrontBaseModel);
        mClimateFrontBasePresenter = new ClimateFrontBasePresenter(mClimateFrontBaseFragment);
        mIClimateFrontBaseModelNotifyObject = setField();
    }

    /**
     * @brief Private Method used to initialize the data members in Util class
     */
    private Object setField() throws Exception {
        Field privateField = mClimateFrontBasePresenter.getClass().getDeclaredField("mClimateFrontBaseModelNotify");
        privateField.setAccessible(true);
        return privateField.get(mClimateFrontBasePresenter);
    }



    /**
     * @breif Method to test iclimateStatusChanged.
     */
    @Test
    public void test_onClimateStatusChanged() throws Exception {
        Whitebox.invokeMethod(mIClimateFrontBaseModelNotifyObject, "onClimateStatusChanged", 1);
    }

    /**
     * @breif Method to test iclimateStatusChanged.
     */
    @Test
    public void test_climateStatusChanged() {
        int climateStatus[] = {-1, 0, 1, 2, 3, 4, 5, 6, 7};
        for (int i: climateStatus) {
            mClimateFrontBasePresenter.climateStatusChanged(i);
        }

    }

    /**
     * @breif Method to test stopObserving.
     */
    @Test
    public void test_stopClimateStatusObserving() {
        mClimateFrontBasePresenter.stopClimateStatusObserving();
        mClimateFrontBaseModel.stopObserving();
        verify(mClimateFrontBaseModel,times(2)).stopObserving();
    }

    /**
     * @breif Method to test startObserving.
     */
    @Test
    public void test_start() {
        mClimateFrontBasePresenter.start();
        mClimateFrontBaseModel.startObserving();
        verify(mClimateFrontBaseModel,times(2)).startObserving();
    }

    /**
     * @breif Method to test updateInitialClimateStatus.
     */
    @Test
    public void test_loadView() {
        mClimateFrontBasePresenter.loadView();
        mClimateFrontBaseModel.updateInitialClimateStatus();
        verify(mClimateFrontBaseModel,times(2)).updateInitialClimateStatus();
    }

    /**
     * @breif Method to test updateNewPowerChange.
     */
    @Test
    public void test_updateNewPowerChange() {
        mClimateFrontBasePresenter.updateNewPowerChange();
    }

    /**
     * @breif Method to test getPowerStatus.
     */
    @Test
    public void test_getPowerStatus() {
        mClimateFrontBasePresenter.getPowerStatus();
    }

    /**
     * @breif Method to test setClimateVisibility.
     */
    @Test
    public void test_setClimateVisibility() {
        mClimateFrontBasePresenter.setClimateVisibility(true);
    }

    /**
     * @breif Method to test isPowerStatusChanged.
     */
    @Test
    public void test_isPowerStatusChanged() {
        int[] powerStatus ={-1, 0, 1, 2, 3, 4, 5, 6, 7};
        for (int j : powerStatus) {
            when(mClimateFrontBaseModel.getFrontHvacPowerStatus()).thenReturn(j);
            mClimateFrontBasePresenter.isPowerStatusChanged();
        }
    }

}

