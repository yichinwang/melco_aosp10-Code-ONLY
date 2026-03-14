/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package jp.co.omronsoft.openwnncn;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.FrameLayout;
import android.widget.RadioButton;

import static android.view.Gravity.BOTTOM;
import static android.view.Gravity.END;
import static android.view.Gravity.START;
import static android.view.Gravity.TOP;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 *
 * RadioGroup which uses GridLayout as a parent instead of LinearLayout
 */
public final class LanguagePopupView extends FrameLayout implements OnClickListener {

    interface OnSelectedListener {
        void onSelected(int radioButtonId);
    }

    private static final int[] CHILD_GRAVITY = {START | TOP, END | TOP, START | BOTTOM, END | BOTTOM};
    private int mVisibleChildCount;
    private RadioButton mCheckedRadioButton;

    private OnSelectedListener mOnSelectedListener;


    public LanguagePopupView(Context context) {
        super(context);
    }

    public LanguagePopupView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    public void onClick(View view) {
        final RadioButton radioButton = (RadioButton) view;
        if (mCheckedRadioButton != null) {
            mCheckedRadioButton.setChecked(false);
        }

        radioButton.setChecked(true);
        mCheckedRadioButton = radioButton;

        if (mOnSelectedListener != null) {
            mOnSelectedListener.onSelected(mCheckedRadioButton.getId());
        }
    }

    @Override
    public void addView(View child, int index, android.view.ViewGroup.LayoutParams params) {
        super.addView(child, index, params);
        setChildrenClickListener((RadioButton) child);
    }

    @Override
    public void addView(View child, android.view.ViewGroup.LayoutParams params) {
        super.addView(child, params);
        setChildrenClickListener((RadioButton) child);
    }

    private void setChildrenClickListener(RadioButton radioButton) {
        radioButton.setOnClickListener(this);
    }

    void updateViewLayout() {
        mVisibleChildCount = 0;
        for (int i = 0; i < getChildCount(); i++) {
            RadioButton radioButton = (RadioButton) getChildAt(i);
            if (radioButton == null) {
                continue;
            }

            if (radioButton.isEnabled()) {
                radioButton.setVisibility(VISIBLE);

                LayoutParams layoutParams = (LayoutParams) radioButton.getLayoutParams();
                layoutParams.gravity = CHILD_GRAVITY[mVisibleChildCount];
                radioButton.setLayoutParams(layoutParams);
                mVisibleChildCount++;
            } else {
                radioButton.setVisibility(GONE);
            }
        }

        RadioButton editButton = findViewById(R.id.rbEdit);
        if (editButton != null) {
            LayoutParams layoutParams = (LayoutParams) editButton.getLayoutParams();
            layoutParams.gravity = mVisibleChildCount == 2 ? START | BOTTOM : END | BOTTOM;
            editButton.setLayoutParams(layoutParams);
        }
    }

    void clearSelection() {
        for (int i = 0; i < getChildCount(); i++) {
            RadioButton radioButton = (RadioButton) getChildAt(i);
            radioButton.setChecked(false);
        }
    }

    int calculateTotalWidth() {
        int width = getPaddingStart() + getPaddingEnd();

        int widthLeft = 0;
        int widthRight = 0;

        int visibleButtonIndex = 0;
        for (int i = 0; i < getChildCount(); i++) {
            RadioButton radioButton = (RadioButton) getChildAt(i);
            if (radioButton == null || !radioButton.isEnabled()) {
                continue;
            }

            radioButton.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
            int radioButtonWidth = radioButton.getMeasuredWidth();
            if (visibleButtonIndex % 2 == 0) {
                widthLeft = Math.max(widthLeft, radioButtonWidth);
            } else {
                widthRight = Math.max(widthRight, radioButtonWidth);
            }
            visibleButtonIndex++;
        }

        if (mVisibleChildCount == 2) {
            width += Math.max(widthLeft, widthRight);
        } else {
            width += widthLeft + widthRight + getPaddingStart();
        }

        return width;
    }

    int calculateTotalHeight() {
        int totalHeight = 2 * getPaddingTop() + getPaddingBottom();

        for (int i = 0; i < getChildCount(); i++) {
            RadioButton radioButton = (RadioButton) getChildAt(i);
            if (radioButton != null && radioButton.isEnabled()) {
                radioButton.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
                totalHeight += 2 * radioButton.getMeasuredHeight();
                break;
            }
        }

        return totalHeight;
    }

    void setOnSelectedListener(OnSelectedListener onSelectedListener) {
        mOnSelectedListener = onSelectedListener;
    }
}
