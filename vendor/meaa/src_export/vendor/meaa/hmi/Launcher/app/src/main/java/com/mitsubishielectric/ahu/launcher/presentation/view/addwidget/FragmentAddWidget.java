/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.addwidget;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.presentation.model.CarInMotionManager;
import com.mitsubishielectric.ahu.launcher.presentation.navigation.Navigator;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.customview.R1ConstraintLayout;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.customview.R1ImageView;

/**
 * Created by artur.menchenko@globallogic.com on 26.07.18.
 */
public class FragmentAddWidget extends Fragment {

    public static final String LOG_TAG = FragmentAddWidget.class.getSimpleName();

    private final View.OnClickListener mCarInMotionClickListener =
            view -> Navigator.getInstance().showDdcPopup(getContext());
    private final CarInMotionManager.Listener mCarInMotionListener = isCarInMotion ->
            carInMotionUpdateUi();

    private R1ConstraintLayout mRootView;
    private R1ImageView mAddWidgetIconView;
    private TextView mAddWidgetDescriptionView;

    private IOnAddFragmentClickListener mOnAddFragmentClickListener;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    private void carInMotionUpdateUi() {
        if (getView() != null) {
            getView().post(FragmentAddWidget.this::refreshWidgets);
        }
    }

    private void refreshWidgets() {
        GLog.d(LOG_TAG, "refreshWidgets()");
        if (CarInMotionManager.getInstance().isCarInMotion()) {
            mRootView.setEnabled(false);
            mAddWidgetIconView.setEnabled(false);
            mAddWidgetDescriptionView.setVisibility(View.GONE);
        } else {
            mRootView.setPressed(false);
            mRootView.setSelected(false);
            mRootView.setEnabled(true);
            mAddWidgetIconView.setEnabled(true);
            mAddWidgetDescriptionView.setVisibility(View.VISIBLE);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        mRootView = (R1ConstraintLayout) inflater.inflate(R.layout.fragment_add_widget, container, false);
        mAddWidgetIconView = mRootView.findViewById(R.id.add_widget_icon);
        mAddWidgetDescriptionView = mRootView.findViewById(R.id.add_widget_label);

        mRootView.findViewById(R.id.add_widget_clickable_layout)
                .setOnClickListener(mOnEditClickListener);

        // todo find a better way to pass a long click event
        mRootView.setOnLongClickListener(v -> {
            ((View) mRootView.getParent().getParent()).performLongClick();
            return true;
        });

        mRootView.setOnClickListener(mOnEditClickListener);
        mRootView.setOnDisabledStateClickListener(mCarInMotionClickListener);
        mAddWidgetIconView.setOnDisabledStateClickListener(mCarInMotionClickListener);

        return mRootView;
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        GLog.d(LOG_TAG, "onViewCreated(); mCarInMotionListener = " + mCarInMotionListener);
        CarInMotionManager.getInstance().add(mCarInMotionListener);
        refreshWidgets();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        GLog.d(LOG_TAG, "onDestroyView(); mCarInMotionListener = " + mCarInMotionListener);
        CarInMotionManager.getInstance().remove(mCarInMotionListener);
    }

    private View.OnClickListener mOnEditClickListener = v -> {
        if (mOnAddFragmentClickListener != null) {
            mOnAddFragmentClickListener.onAddClick();
        }
    };

    public void setOnAddFragmentClickListener(IOnAddFragmentClickListener onAddFragmentClickListener) {
        mOnAddFragmentClickListener = onAddFragmentClickListener;
    }

    public interface IOnAddFragmentClickListener {
        void onAddClick();
    }
}
