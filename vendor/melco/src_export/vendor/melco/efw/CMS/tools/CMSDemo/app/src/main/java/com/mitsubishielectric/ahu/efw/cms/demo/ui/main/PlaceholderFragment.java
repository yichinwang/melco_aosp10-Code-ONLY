/*
 * COPYRIGHT (c) 2021. MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.demo.ui.main;

import static com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.MainMenuTabIndex.BT_API;
import static com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.MainMenuTabIndex.GENERAL_API;
import static com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.MainMenuTabIndex.DEVICE_INFORMATION;
import static com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.MainMenuTabIndex.USB_API;
import static com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.MainMenuTabIndex.WIFI_API;

import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.efw.cms.demo.R;
import com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.MainMenuTabItem;
import com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.TabBtCmsApi;
import com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.TabGeneralCmsApi;
import com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.TabDeviceInformation;
import com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.TabUsbCmsApi;
import com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.TabWiFiCmsApi;

/**
 * A placeholder fragment containing a simple view.
 */
public class PlaceholderFragment extends Fragment {

    private static final String ARG_SECTION_NUMBER = "section_number";

    private MainMenuTabItem mMainMenuTabItem;

    public static com.mitsubishielectric.ahu.efw.cms.demo.ui.main.PlaceholderFragment newInstance(
            int index) {

        com.mitsubishielectric.ahu.efw.cms.demo.ui.main.PlaceholderFragment
                fragment =
                new com.mitsubishielectric.ahu.efw.cms.demo.ui.main.PlaceholderFragment();
        Bundle bundle = new Bundle();
        bundle.putInt(ARG_SECTION_NUMBER, index);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        int index = getArguments().getInt(ARG_SECTION_NUMBER, -1);
        assert index != -1 : "Index is invalid";
        mMainMenuTabItem = makeViewModelProvider(index);
    }

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        int index = 1;
        if (getArguments() != null) {
            index = getArguments().getInt(ARG_SECTION_NUMBER);
        }

        View root = makeView(index, inflater, container);

        prepareViewToShow(root, index);

        return root;
    }

    @NonNull
    public MainMenuTabItem getMainMenuTabItem() {
        return mMainMenuTabItem;
    }

    @NonNull
    private View makeView(int index, @NonNull LayoutInflater inflater, ViewGroup container) {
        View view;
        if (GENERAL_API.getIndex() == index) {
            view = inflater.inflate(
                    R.layout.tab_general_api,
                    container,
                    false);
        } else if (WIFI_API.getIndex() == index) {
            view = inflater.inflate(
                    R.layout.tab_wifi_api,
                    container,
                    false);
        } else if (BT_API.getIndex() == index) {
            view = inflater.inflate(
                    R.layout.tab_bt_api,
                    container,
                    false);
        } else if (USB_API.getIndex() == index) {
            view = inflater.inflate(
                    R.layout.tab_usb_api,
                    container,
                    false);
        } else if (DEVICE_INFORMATION.getIndex() == index) {
            view = inflater.inflate(
                    R.layout.tab_device_information,
                    container,
                    false);
        } else {
            view = inflater.inflate(R.layout.fragment_main, container, false);
        }
        return view;
    }

    @NonNull
    private MainMenuTabItem makeViewModelProvider(int index) {
        MainMenuTabItem mainMenuTabItem;
        if (GENERAL_API.getIndex() == index) {
            mainMenuTabItem = new TabGeneralCmsApi();
        } else if (WIFI_API.getIndex() == index) {
            mainMenuTabItem = new TabWiFiCmsApi();
        } else if (BT_API.getIndex() == index) {
            mainMenuTabItem = new TabBtCmsApi();
        } else if (USB_API.getIndex() == index) {
            mainMenuTabItem = new TabUsbCmsApi();
        } else if (DEVICE_INFORMATION.getIndex() == index) {
            mainMenuTabItem = new TabDeviceInformation();
        } else {
            mainMenuTabItem = new TabDeviceInformation();
        }
        return mainMenuTabItem;
    }

    private void prepareViewToShow(@NonNull View view, int index) {
        if (DEVICE_INFORMATION.getIndex() == index) {
            mMainMenuTabItem.prepareTabToShow(view, getContext());
        } else if (GENERAL_API.getIndex() == index) {
            mMainMenuTabItem.prepareTabToShow(view, getContext());
        } else if (BT_API.getIndex() == index) {
            mMainMenuTabItem.prepareTabToShow(view, getContext());
        } else if (USB_API.getIndex() == index) {
            mMainMenuTabItem.prepareTabToShow(view, getContext());
        } else if (WIFI_API.getIndex() == index) {
            mMainMenuTabItem.prepareTabToShow(view, getContext());
        } else {
            prepareDefaultView();
        }
    }

    private void prepareDefaultView() {
        // do nothing
    }
}
