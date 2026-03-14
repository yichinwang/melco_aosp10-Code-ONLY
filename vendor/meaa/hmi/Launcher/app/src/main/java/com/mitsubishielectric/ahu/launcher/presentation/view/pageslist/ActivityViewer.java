/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.pageslist;

import android.annotation.SuppressLint;
import androidx.fragment.app.FragmentManager;
import android.content.ComponentName;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.View;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragmentActivity;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragmentWrapper;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.presentation.view.activityviewwidget.FragmentActivityView;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class ActivityViewer extends MeaaFragmentActivity {

    private static final String TAG = ActivityViewer.class.getSimpleName();

    private static final String ACTIVITY_VIEW_CLASS_NAME = "_activity_view_class_name_";
    private static final String ACTIVITY_VIEW_PACKAGE_NAME = "_activity_view_package_name_";

    private static final String DF_CLS_NAME = "com.mitsubishielectric.ahu.appservice.showprojection.DisplayActivity";
    private static final String DF_PKG_NAME = "com.mitsubishielectric.ahu.appservice.showprojection";


    private String mActivityViewClsName = DF_CLS_NAME;
    private String mActivityViewPkgName = DF_PKG_NAME;

    @SuppressLint("NewApi")
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        //Must be null to prevents crash when system locale is changed.
        //Restore fragments from savedInstanceState are not supported.
        super.onCreate(null);

        setContentView(R.layout.activity_activityviewer);

        //read bundle
        if (savedInstanceState != null) {
            mActivityViewClsName = savedInstanceState.getString(ACTIVITY_VIEW_CLASS_NAME, DF_CLS_NAME);
            mActivityViewPkgName = savedInstanceState.getString(ACTIVITY_VIEW_PACKAGE_NAME, DF_PKG_NAME);
        }
        GLog.d(TAG, "onCreate clsName=" + mActivityViewClsName + ",pkgName=" + mActivityViewPkgName);

        getWindow().getDecorView().setOnApplyWindowInsetsListener((v, insets) ->
                insets.replaceSystemWindowInsets(0, 0, 0, 0));

        View innerContent = findViewById(R.id.inner_content);
        innerContent.setOnApplyWindowInsetsListener((v, insets) -> {
            ((ViewGroup.MarginLayoutParams) v.getLayoutParams()).setMargins(
                    insets.getStableInsetLeft(),
                    insets.getStableInsetTop(),
                    insets.getStableInsetRight(),
                    insets.getStableInsetBottom());
            return insets.consumeStableInsets();
        });

        FragmentActivityView fragmentActivityView =  new FragmentActivityView();
        Bundle arguments = new Bundle();
        arguments.putParcelable(FragmentActivityView.ARG_ACTIVITY_VIEW_COMPONENT_NAME,
                new ComponentName(mActivityViewPkgName, mActivityViewClsName));
        fragmentActivityView.setArguments(arguments);

        FragmentManager fragmentManager =  getSupportFragmentManager();
        fragmentManager.beginTransaction().replace(R.id.av_container, fragmentActivityView).commit();

        Fragment meaaFragment = MeaaFragmentWrapper.newInstance(
                "com.mitsubishielectric.ahu.app.climate.ComfortWidgetFragment",
                "com.mitsubishielectric.ahu.app.climate", null);
        fragmentManager.beginTransaction().replace(R.id.av_fragment_container, meaaFragment).commit();
    }
}
