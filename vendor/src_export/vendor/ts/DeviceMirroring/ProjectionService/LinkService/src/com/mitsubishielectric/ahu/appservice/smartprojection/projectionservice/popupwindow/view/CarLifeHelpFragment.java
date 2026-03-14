///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    CarLifeHelpFragment.java
/// @brief   The Fragment class
/// @details The Fragment class of showing popup window
/// @version 1.0
/// @author  Dening-Feng
/// @date    2019-08-12
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2019-08-12                  Dening-Feng                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.view;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Button;
import android.widget.ImageView;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.PopupWindowConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.PopupWindowConst.PopupWindowType;
import com.mitsubishielectric.ahu.appservice.smartprojection.R;

public class CarLifeHelpFragment extends BaseFragment {
    private static final String TAG = CarLifeHelpFragment.class.getSimpleName();

    private String mMessageStr = "";
    private TextView mMessageText;
    private Button mReconnectBtn;
    private Button mBackBtn;
    private Button mCloseBtn;

    private PopupWindowType mLastHelpFragmentType = PopupWindowType.POPUP_DEFAULT;

    /**
     * The constructor function.
     *
     * @param type type of popup window.
     */
    public CarLifeHelpFragment(Context context, PopupWindowType type) {
        super(context);
        LogUtil.debug(TAG, "CarLifeHelpFragment --- type: " + type);
        mLastHelpFragmentType = type;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.cl_help_fragment, container, false);
        initView(view);
        return view;
    }

    private void initView(View view) {
        LogUtil.debug(TAG, "initView");
        TextView title = (TextView) view.findViewById(R.id.text_view_title_text);
        title.setText(view.getContext().getString(hmi.common.resources.R.string.smartprojection_button_text_help));
        TextView messageTextOne = (TextView) view.findViewById(R.id.text_view_sub1);
        messageTextOne.setText(view.getContext().getString(
            hmi.common.resources.R.string.smartprojection_textview_popup_cl_help_content_1));
        TextView messageTextTwo = (TextView) view.findViewById(R.id.text_view_sub2);
        messageTextTwo.setText(
            view.getContext().getString(
                hmi.common.resources.R.string.smartprojection_textview_popup_cl_help_content_2));
        TextView messageTextTwoSub = (TextView) view.findViewById(R.id.text_view_sub3);
        messageTextTwoSub.setText(
            view.getContext().getString(
                hmi.common.resources.R.string.smartprojection_textview_popup_cl_help_content_2_sub));
        TextView messageTextThree = (TextView) view.findViewById(R.id.text_view_sub4);
        messageTextThree.setText(
            view.getContext().getString(
                hmi.common.resources.R.string.smartprojection_textview_popup_cl_help_content_3));

        ImageView closeBtn = (ImageView) view.findViewById(R.id.image_button_phone_close);
        closeBtn.setOnClickListener(mOnClickListener);
        ImageView backBtn = (ImageView) view.findViewById(R.id.image_button_phone_back);
        backBtn.setOnClickListener(mOnClickListener);
    }

    View.OnClickListener mOnClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            if (mActivity == null) {
                LogUtil.debug(TAG, "Fragment not attach Activity, so do nothing!");
                return;
            }
            int btnId = v.getId();
            if (btnId == R.id.image_button_phone_back) {
                mActivity.changePopupWindow(mLastHelpFragmentType);
            } else if (btnId == R.id.image_button_phone_close) {
                mActivity.finish();
            }
        }
    };
}
