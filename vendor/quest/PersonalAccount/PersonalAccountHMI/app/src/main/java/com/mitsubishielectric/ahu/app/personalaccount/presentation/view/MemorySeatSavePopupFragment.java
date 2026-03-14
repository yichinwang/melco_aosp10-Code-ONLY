package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.Objects;



/**
 * @brief MemorySeatSavePopupFragment class loads Memory Seat Save PopupFragment.
 */
public class MemorySeatSavePopupFragment extends PersonalAccountDialogFragment
        implements IPersonalAccountMemorySeatSavePopupView,
        View.OnClickListener {

    /**
     * Application context.
     */
    private Context mContext;

    /**
     * Instance of mHardKeyClickStatus.
     */
    private boolean mHardKeyClickStatus;

    /**
     * active account name
     */
    private String mAccountName;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Decor View for dialog.
     */
    private View mDialogDecorView;


    /**
     * @brief constructor for MemorySeatSavePopupFragment
     */
    public MemorySeatSavePopupFragment() {
        super();
        mLogUtility.info(LogUtilityConstants.PA_DELETE_FRAGMENT_CONSTRUCTOR);
        super.setCancelable(false);
    }

    /**
     * @param inflater           : The LayoutInflater object that can be used to inflate any views
     *                           in the fragment,
     * @param container          : Parent view that the fragment's UI should be attached to.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle).
     * @brief Method to create and returns the view hierarchy associated with the fragment.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        mDialogDecorView = Objects.requireNonNull(getDialog().getWindow()).getDecorView();
        Objects.requireNonNull(getDialog().getWindow()).setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        mDialogDecorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        final View view = inflater.inflate(R.layout.fragment_memory_seat_save_popups, container,
                false);
        mContext = view.getContext();
        return view;
    }

    /**
     * @param view               : Contains the view to be attached.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle).
     * @brief Method invokes when view is created.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            mHardKeyClickStatus = getArguments().getBoolean(UiConstants.HARD_KEY_CLICK_BUNDLE_KEY);
            mAccountName = getArguments().getString(UiConstants.ACCOUNT_NAME_BUNDLE_KEY);
            if (mAccountName != null) {
                if (mAccountName.equalsIgnoreCase(UiConstants.DEFAULT_NAME)) {
                    mAccountName =  mContext.getString(hmi.common.resources.R.string.pa_default_account_name);
                } else if (mAccountName.equalsIgnoreCase(UiConstants.DEFAULT_SECOND_NAME)) {
                    mAccountName =  mContext.getString(hmi.common.resources.R.string.pa_default_second_account_name);

                } else {
                    mLogUtility.info(LogUtilityConstants
                            .MEMORYSEAT_SAVE_POPUP_FRAGMRNT_ONVIEW_CREATED_NOT_A_DEFAULT_PROFILE);
                }
            }
        } else {
            mLogUtility.info(LogUtilityConstants.MEMORYSEAT_SAVE_POPUP_FRAGMRNT_ONVIEW_CREATED_GETARGUMENT_NULL);
        }
        // To load screen components ( Button , Text etc)
        mDialogDecorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE);

        loadComponents(view);
    }

    /**
     * @param view : Clicked view.
     * @brief Method when view clicked.
     */
    @Override
    public void onClick(View view) {
        int clickedView = view.getId();
        switch (clickedView) {

            case R.id.button_memory_seat_save:

            case R.id.button_memory_seat_save_cancel:
            case R.id.image_cancel_btn_layout:
            case R.id.button_memory_seat_save_ok:
                // Action for delete profile no condition.
                // Action for delete profile yes condition.
                dismiss();
                break;

            default:
                mLogUtility.warn(LogUtilityConstants.MEMORYSEAT_SAVE_POPUP_FRAGMRNT_ONCLICK_INVALID);
                break;
        }
    }

    /**
     * @brief Method is called on start
     */
    @Override
    public void onStart() {
        super.onStart();
        mDialogDecorView.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }


    @Override
    public void onMemorySeatSaveSuccess(boolean saveStatus) {
        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof PersonalAccountBaseFragment) {
            dismiss();
        } else {
            mLogUtility.info(LogUtilityConstants
                    .MEMORYSEAT_SAVE_POPUP_FRAGMRNT_ONMEMORYSEAT_SAVE_SUCCESS_ERROR_PARENT_FRAGMENT);
        }
    }

    /**
     * @param view : Current View.
     * @brief Method to load screen components.
     */
    private void loadComponents(@NonNull View view) {
        // Display cancel button image from resource
        LinearLayout linearLayoutCancel = view.findViewById(R.id.image_cancel_btn_layout);
        linearLayoutCancel.setOnClickListener(this);

        // Display YES image from resource.
        Button buttonYes = view.findViewById(R.id.button_memory_seat_save);
        buttonYes.setOnClickListener(this);

        // Display NO Button image from resource
        Button buttonNo = view.findViewById(R.id.button_memory_seat_save_cancel);
        buttonNo.setOnClickListener(this);

        // Display OK Button image from resource
        Button buttonOk = view.findViewById(R.id.button_memory_seat_save_ok);
        buttonOk.setOnClickListener(this);

        TextView textMemorySeatSavePopupSubtitle = view.findViewById(R.id.text_memory_seat_save_popup_subtitle_part1);

        LinearLayout linearLayoutMemorySeatUserPopupInfo = view.findViewById(R.id.linear_layout_dialog_buttons);
        LinearLayout linearLayoutMemorySeatPopupInfo = view.findViewById(R.id.linear_layout_memory_seat_save_popup);

        if (mHardKeyClickStatus) {
            String content = mContext.getString(
                    hmi.common.resources.R.string.pa_memory_seat_new_postion_saved);
            String loadingText = String.format(content, mAccountName);
            linearLayoutMemorySeatUserPopupInfo.setVisibility(View.VISIBLE);
            linearLayoutMemorySeatPopupInfo.setVisibility(View.GONE);
            textMemorySeatSavePopupSubtitle.setText(loadingText);
        } else {

            String content = mContext.getString(
                    hmi.common.resources.R.string.pa_memory_seat_new_postion_text);
            String loadingText = String.format(content, mAccountName);
            linearLayoutMemorySeatUserPopupInfo.setVisibility(View.GONE);
            linearLayoutMemorySeatPopupInfo.setVisibility(View.VISIBLE);
            textMemorySeatSavePopupSubtitle.setText(loadingText);
        }
    }


}
