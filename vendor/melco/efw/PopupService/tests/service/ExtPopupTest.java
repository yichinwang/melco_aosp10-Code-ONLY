/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.popupservice;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;

import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.RemoteException;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ArrayAdapter;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.RemoteViews;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.RelativeLayout;
import android.graphics.Point;

import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupSeekBar;
import com.mitsubishielectric.ahu.efw.popupservice.utils.Logger;

import java.lang.RuntimeException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

import java.lang.reflect.Method;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

public final class ExtPopupTest {

    private ExtPopup popup = null;

    private ExtPopup.PopupListener mListener = new ExtPopup.PopupListener() {
        @Override
        public void onTimeout(int receiptNumber) {}
        @Override
        public void onMinDispTimeout() {}
        @Override
        public void onLayout(int x, int y, int width, int height) {}
        @Override
        public void onTotalLayout(int x, int y, int width, int height) {}
        @Override
        public void setWindowBackground(int windowBackground) {}
        @Override
        public void onTouchOutside() {}
   };

    @Test
    void UT_001_create() {
        Context context = new ContextWrapper();
        popup = new ExtPopup(context);
    }

    @BeforeEach
    void init() {
        Context context = new ContextWrapper();
        popup = new ExtPopup(context);
    }

    @Test
    void UT_002_getView() {
        popup.getView();
    }

    @Test
    void UT_003_setPopupListener() {
        popup.setPopupListener(mListener);
    }

    @Test
    void UT_004_build() {
        popup.setPopupListener(mListener);
        popup.build(null, 0, null);

        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        RemoteViews remoteviews = new RemoteViews();
        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();
        ViewTreeObserver treeobserver = new ViewTreeObserver();

        View.TEST_getViewTreeObserver_ret = treeobserver;

        popup.build(reqInfo, 0, listener);

        RemoteViews.TEST_apply_ret = null;
        View.TEST_inflate_ret = new View();
        View.TEST_findViewById_ret = new RelativeLayout();
        reqInfo.setContent(remoteviews);
        popup.build(reqInfo, 0, listener);

        RemoteViews.TEST_apply_ret = new View();
        reqInfo.setContent(remoteviews);
        popup.build(reqInfo, 0, listener);

        reqInfo.setConsumeOutsideTouches(true);
        popup.build(reqInfo, 0, listener);

        reqInfo.setCanceledOnTouchOutside(true);
        popup.build(reqInfo, 0, listener);

        Point point = new Point(0, 0);
        reqInfo.setDisplayPosition(point);
        reqInfo.setConsumeOutsideTouches(true);
        View.TEST_getLayoutParams_ret = 1;
        popup.build(reqInfo, 0, listener);

        View.TEST_getLayoutParams_ret = -1;
        popup.build(reqInfo, 0, listener);
    }

    @Test
    void UT_005_startTimer() {
        popup.startTimer(1);
    }

    @Test
    void UT_006_stopTimer() {
        popup.stopTimer();
    }

    @Test
    void UT_007_startMinDispTimer() {
        popup.startMinDispTimer(1);
    }

    @Test
    void UT_008_stopMinDispTimer() {
        popup.stopMinDispTimer();
    }

    @Test
    void UT_009_setupListView() {
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        RemoteViews remoteviews = new RemoteViews();
        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();
        Bundle listinfo = new Bundle();
        HashSet<String> set = new HashSet();
        set.add("1");
        set.add("2");
        set.add("3");
        listinfo.setKeySet(set);

        View.TEST_findViewById_ret = new ListView();
        RemoteViews.TEST_apply_ret = new View();
        reqInfo.setContent(remoteviews);
        reqInfo.setListInfo(listinfo);
        popup.build(reqInfo, 0, listener);
    }

    @Test
    void UT_010_setupSeekBar() {
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        RemoteViews remoteviews = new RemoteViews();
        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();
        Bundle listinfo = new Bundle();
        int[] resourceId = { 1, 2, 3 };
        reqInfo.setSeekBarInfo(resourceId);

        Context context = new ContextWrapper();
        View.TEST_findViewById_ret = new PopupSeekBar(context);
        RemoteViews.TEST_apply_ret = new View();
        reqInfo.setContent(remoteviews);
        reqInfo.setListInfo(listinfo);
        popup.build(reqInfo, 0, listener);
    }

    @Test
    void UT_011_update() {
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        RemoteViews remoteviews = new RemoteViews();
        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();

        RemoteViews.TEST_apply_ret = new View();
        reqInfo.setContent(remoteviews);
        popup.build(reqInfo, 0, listener);

        reqInfo.setOperationEnabled(true);
        reqInfo.setCanceledOnTouchOutside(true);
        popup.update(reqInfo);
    }

    @Test
    void UT_012_isChecked() {
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        RemoteViews remoteviews = new RemoteViews();
        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();

        RemoteViews.TEST_apply_ret = new View();
        View.TEST_findViewById_ret = new ListView();
        reqInfo.setContent(remoteviews);
        popup.build(reqInfo, 0, listener);

        popup.isChecked(0);

        View.TEST_findViewById_ret = new CompoundButton() {

        };
        popup.isChecked(0);
    }

    @Test
    void UT_013_setDisplayStrings() {
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        RemoteViews remoteviews = new RemoteViews();
        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();

        RemoteViews.TEST_apply_ret = new View();
        View.TEST_findViewById_ret = new TextView();
        reqInfo.setContent(remoteviews);

        Bundle displayStrings = new Bundle();
        HashSet<String> set = new HashSet();
        set.add("1");
        set.add("2");
        set.add("3");
        displayStrings.setKeySet(set);
        reqInfo.setDisplayStrings(displayStrings);

        popup.build(reqInfo, 0, listener);
    }

    @Test
    void UT_014_setDisplayImages() {
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        RemoteViews remoteviews = new RemoteViews();
        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();

        RemoteViews.TEST_apply_ret = new View();
        View.TEST_findViewById_ret = new ImageView();
        Bundle.TEST_getParcelable_ret = new Bitmap();
        reqInfo.setContent(remoteviews);

        Bundle displayImages = new Bundle();
        HashSet<String> set = new HashSet();
        set.add("1");
        set.add("2");
        set.add("3");
        displayImages.setKeySet(set);
        reqInfo.setDisplayImages(displayImages);

        popup.build(reqInfo, 0, listener);
    }

    @Test
    void UT_015_setDisplayBackgroundImages() {
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        RemoteViews remoteviews = new RemoteViews();
        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();

        RemoteViews.TEST_apply_ret = new View();
        View.TEST_findViewById_ret = new ImageView();
        Bundle.TEST_getParcelable_ret = new Bitmap();
        reqInfo.setContent(remoteviews);

        Bundle displayBackgroundImages = new Bundle();
        HashSet<String> set = new HashSet();
        set.add("1");
        set.add("2");
        set.add("3");
        displayBackgroundImages.setKeySet(set);
        reqInfo.setDisplayBackgroundImages(displayBackgroundImages);

        popup.build(reqInfo, 0, listener);
    }

    @Test
    void UT_016_setProgress() {
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        RemoteViews remoteviews = new RemoteViews();
        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();

        RemoteViews.TEST_apply_ret = new View();
        View.TEST_findViewById_ret = new ProgressBar();
        Bundle.TEST_getParcelable_ret = new Bitmap();
        reqInfo.setContent(remoteviews);

        Bundle progress = new Bundle();
        HashSet<String> set = new HashSet();
        set.add("1");
        set.add("2");
        set.add("3");
        progress.setKeySet(set);
        reqInfo.setProgress(progress);

        popup.build(reqInfo, 0, listener);
    }

    @Test
    void UT_017_setTextColors() {
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        RemoteViews remoteviews = new RemoteViews();
        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();

        RemoteViews.TEST_apply_ret = new View();
        View.TEST_findViewById_ret = new TextView();
        Bundle.TEST_getParcelable_ret = new Bitmap();
        reqInfo.setContent(remoteviews);

        Bundle colors = new Bundle();
        HashSet<String> set = new HashSet();
        set.add("1");
        set.add("2");
        set.add("3");
        colors.setKeySet(set);
        reqInfo.setTextColor(colors);

        popup.build(reqInfo, 0, listener);
    }

    @Test
    void UT_018_setVisibilityInfos() {
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        RemoteViews remoteviews = new RemoteViews();
        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();

        RemoteViews.TEST_apply_ret = new View();
        View.TEST_findViewById_ret = new ListView();
        Bundle.TEST_getParcelable_ret = new Bitmap();
        reqInfo.setContent(remoteviews);

        Bundle visibility = new Bundle();
        HashSet<String> set = new HashSet();
        set.add("1");
        set.add("2");
        set.add("3");
        visibility.setKeySet(set);
        reqInfo.setVisibility(visibility);

        int enabledParts[] = { 1, 2, 3 };
        reqInfo.setOperationEnabledParts(enabledParts);
        reqInfo.setOperationEnabled(true);

        //popup.update(reqInfo);
        popup.build(reqInfo, 0, listener);
    }

    @Test
    void UT_019_isUserOperation() {
        popup.isUserOperation();
    }

    @Test
    void UT_020_setEnabledView() {
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        RemoteViews remoteviews = new RemoteViews();
        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();

        RemoteViews.TEST_apply_ret = new ListView();
        ListView listview = new ListView();
        ArrayAdapter adapter = new ArrayAdapter(new ContextWrapper(), 0, new ArrayList());
        ArrayAdapter.TEST_getCount_ret = 1;
        listview.setAdapter(adapter);

        View.TEST_findViewById_ret = listview;
        Bundle.TEST_getParcelable_ret = new Bitmap();
        reqInfo.setContent(remoteviews);

        Bundle visibility = new Bundle();
        HashSet<String> set = new HashSet();
        set.add("1");
        set.add("2");
        set.add("3");
        visibility.setKeySet(set);
        reqInfo.setVisibility(visibility);

        int enabledParts[] = { 1, 2, 3 };
        reqInfo.setOperationEnabledParts(enabledParts);
        reqInfo.setOperationEnabled(true);

        popup.build(reqInfo, 0, listener);
        popup.update(reqInfo);
    }

    @Test
    void UT_021_PopupListAdapter() {
        List<Object> list = new ArrayList();
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        RemoteViews remoteviews = new RemoteViews();
        Context context = new ContextWrapper();

        IPopupNotificationListener listener = new IPopupNotificationListener.Stub();
        IPopupNotificationListener.Stub.TEST_onListViewGetView_ret =
            new PopupListItemViewInfo(remoteviews, context);

        View view = new View();
        ViewGroup viewGroup = new ListView();

        RemoteViews.TEST_apply_ret = new View();
        reqInfo.setContent(remoteviews);
        popup.build(reqInfo, 0, listener);

        try {
            Method getViewMethod = ExtPopup.PopupListAdapter.class.
                getDeclaredMethod("getView", int.class,  View.class, ViewGroup.class);
            getViewMethod.setAccessible(true);

            Constructor adapterConstructor =
                ExtPopup.PopupListAdapter.class.getDeclaredConstructors()[0];
                Class[] parameterTypes = adapterConstructor.getParameterTypes();

            ExtPopup.PopupListAdapter adapter =
                (ExtPopup.PopupListAdapter)adapterConstructor.newInstance(popup, 0, list);

            getViewMethod.invoke(adapter, 0, view, viewGroup);
        } catch (NoSuchMethodException | IllegalAccessException |
              InvocationTargetException | InstantiationException e) {

        }
    }
}
