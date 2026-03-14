package com.mitsubishielectric.ahu.app.wificlientsettings.domain.model;

import android.content.Context;

import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.WifiClientManager;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.IWifiClientPopupPresenter;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.WiFiDetailsPresenter;

import org.junit.Before;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.lang.reflect.Field;

public class WifiClientBasePopupHandlerTest {

    /**
     * Instance of IWifiClientPopupPresenter.
     */
    public IWifiClientPopupPresenter mPopupServicePresenter;

    /**
     * Instance of IPersonalAccountPopupPresenter.
     */
    public IDriverDistractionPresenter mDriverDistractionPresenter;

    /**
     * Instance of Context.
     */
    @Mock
    protected Context mContext;

    /**
     * Variable to store object of ServiceEventHandler
     */
    @Mock
    WifiClientBasePopupHandler mWifiClientBasePopupHandler;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        mWifiClientBasePopupHandler = new WifiClientBasePopupHandler(mContext) {
            @Override
            public void show(Object data) {

            }

            @Override
            public void showPopup(Object data) {

            }

            @Override
            public void dismissPopup() {

            }
        };
    }

}
