package com.mitsubishielectric.ahu.app.climate.presentation.presenter.shortcut;

import android.content.Context;

import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ClimateSeatServiceListener;
import com.mitsubishielectric.ahu.app.climate.domain.model.shortcut.ComfortShortcutModel;
import com.mitsubishielectric.ahu.app.climate.presentation.view.shortcut.ComfortShortcutListItem;
import com.mitsubishielectric.ahu.app.climate.presentation.view.shortcut.IComfortShortcutView;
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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ComfortShortcutModel.class, ComfortShortcutPresenter.class})
public class ComfortShortcutPresenterTest {
    @Mock
    IComfortShortcutView mComfortShortcutView;
    @Mock
    LogUtility mLoggerInstance;
    @Mock
    Context mContext;
    @Mock
    ArrayList<ComfortShortcutListItem> mComfortShortcutListItems;
    @Mock
    ComfortShortcutModel mComfortShortcutModel;

    ComfortShortcutPresenter comfortShortcutPresenter;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.whenNew(ComfortShortcutModel.class).withNoArguments()
                .thenReturn(mComfortShortcutModel);
        comfortShortcutPresenter = new ComfortShortcutPresenter(mComfortShortcutView);
    }

    @Test
    public void test_initialize() throws Exception {
        comfortShortcutPresenter.initialize(null);
    }

    @Test
    public void test_getComfortShortcutItems() throws Exception {
        List<ComfortShortcutListItem> result = comfortShortcutPresenter.getComfortShortcutItems();
        Assert.assertNotNull(result);
    }

    @Test
    public void test_saveComfortShortCutOnClick() throws Exception {
        comfortShortcutPresenter.saveComfortShortCutOnClick(0, 0);
    }

    @Test
    public void test_getAllInitialProperty() throws Exception {
        comfortShortcutPresenter.getAllInitialProperty();
    }

    @Test
    public void test_getCurrentComfortStatus() throws Exception {
        when(mComfortShortcutModel.getCurrentComfortStatus(anyInt())).thenReturn(0);
        int result = comfortShortcutPresenter.getCurrentComfortStatus(0);
        Assert.assertEquals(0, result);
    }

    @Test
    public void test_loadComfortShortcuts() throws Exception {
        when(mComfortShortcutModel.getComfortShortcutItems()).thenReturn(new ArrayList<ComfortShortcutListItem>(Arrays.asList(new ComfortShortcutListItem(0, "title", 0, true, 0,0,""))));
        comfortShortcutPresenter.loadComfortShortcuts();
    }

    @Test
    public void test_unbindService() throws Exception {
        comfortShortcutPresenter.unbindService();
    }

    @Test
    public void test_getScreenTitle() throws Exception {
        comfortShortcutPresenter.getScreenTitle();
    }

    @Test
    public void test_subscribeBackButtonHk() throws Exception {
        comfortShortcutPresenter.subscribeBackButtonHk();
    }

    @Test
    public void test_unSubscribeBackButtonHk() throws Exception {
        comfortShortcutPresenter.unSubscribeBackButtonHk();
    }

    @Test
    public void test_startObserver() throws Exception {
        comfortShortcutPresenter.startObserver();
    }

    @Test
    public void test_stopObserver() throws Exception {
        comfortShortcutPresenter.stopObserver();
    }

    @Test
    public void test_onBackButtonPressed() throws Exception {
        comfortShortcutPresenter.onBackButtonPressed();
    }

    @Test
    public void test_getDriverDistractionStatus() throws Exception {
        comfortShortcutPresenter.getDriverDistractionStatus();
    }

    @Test
    public void test_notifyDriverDistraction() throws Exception {
        comfortShortcutPresenter.notifyDriverDistraction();
    }

    @Test
    public void test_registerObserver() throws Exception {
        comfortShortcutPresenter.registerObserver();
    }

    @Test
    public void test_unRegisterObserver() throws Exception {
        comfortShortcutPresenter.unRegisterObserver();
    }

    @Test
    public void test_setShortcutScreenVisible_true() throws Exception {
        comfortShortcutPresenter.setShortcutScreenVisible(true);
    }

    @Test
    public void test_setShortcutScreenVisible_false() throws Exception {
        comfortShortcutPresenter.setShortcutScreenVisible(false);
    }
}
