/**
 * @file EngModeMainFragment.java
 * @brief EngModeMainFragment to show view of engineering mode menu list.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.presentation.view;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.engmode.R;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.app.engmode.domain.model.siriusxm.SiriusxmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.engmode.presentation.presenter.EngModeMainPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @brief EngModeMainFragment to show view of Engineering Mode Menu List.
 */
public class EngModeMainFragment extends Fragment implements IEngModeMainView,
        View.OnClickListener {

    /**
     * Variable to hold timer value in ms.
     */
    private static final int DISPATCH_START_THRESHOLD = 5000; //ms

    /**
     * Instance of ImageView for BackArrow.
     */
    private ImageView mImageViewBackArrow;

    /**
     * Instance of EngModeMainPresenter.
     */
    private EngModeMainPresenter mEngModeMainPresenter =
            new EngModeMainPresenter(this);

    /**
     * Instance of Handler.
     */
    private final Handler mHandler = new Handler(Looper.getMainLooper());

    /**
     * Instance of AtomicBoolean value for top left view.
     */
    private final AtomicBoolean mTopLeftActive = new AtomicBoolean(false);

    /**
     * Instance of AtomicBoolean value for top right view.
     */
    private final AtomicBoolean mTopRightActive = new AtomicBoolean(false);


    /**
     * Instance of AtomicBoolean value for bottom right view.
     */
    private final AtomicBoolean mBottomRightActive = new AtomicBoolean(false);


    /**
     * Instance of AtomicBoolean value for bottom left view.
     */
    private final AtomicBoolean mBottomLeftActive = new AtomicBoolean(false);

    /**
     * Instance of FrameLayout.
     */
    private FrameLayout mFrameLayout;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Instance of Application exit value.
     */
    private boolean mAppExited = false;

    /**
     * Instance of On Touch Invalid Msg value.
     */
    private String mOnTouchInvalidMsg = "OnTouch : invalid";



    private final Runnable mEngModeRunnable = new Runnable() {
        @Override
        public void run() {
            mEngModeMainPresenter.resetScreenToMainList();
            getActivity().finish();
            mAppExited = true;
        }
    };

    /**
     * @brief Method to Create Fragment.
     *@param savedInstanceState : Contains the data that most recently supplied in
     *                          onSaveInstanceState(Bundle).
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
        TraceLog.entryLog();
        mLogerInstance.info(EngModeLogIds.ENG_MODE_MAIN_FRAGMENT_ONCREATE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method invokes when view is created.
     *
     * @param inflater : LayoutInflater object that can be used to inflate any views
     *                           in the fragment.
     * @param container : Contains the view to be attached.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle).
     * @return View : EngModeListFragmentView.
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        // Inflate the layout for this fragment.
        View engModeListFragmentView = inflater.inflate(
                R.layout.fragment_engmode_base, container, false);
        mFrameLayout = engModeListFragmentView.findViewById(R.id.FrMain);
        TraceLog.exitLog();
        return engModeListFragmentView;
    }

    /**
     * @brief Method invokes after view is created.
     *
     * @param view : Contains the view attached.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle).
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TraceLog.entryLog();
        // Back to previous
        mImageViewBackArrow = getActivity().findViewById(R.id.image_back_arrow);
        mImageViewBackArrow.setOnClickListener(this);
        ImageView imageViewExit = getActivity().findViewById(R.id.image_close);
        imageViewExit.setOnClickListener(this);
        mEngModeMainPresenter.loadEngModeListView();
        mContext = getContext();
        addCornerViews();
        TraceLog.exitLog();
    }

    @Override
    public void onStart() {
        super.onStart();
        mEngModeMainPresenter.initialize(getContext());
        mLogerInstance.info(EngModeLogIds.ENG_MODE_MAIN_FRAGMENT_ONSTART);
    }

    /**
     * @brief Method to change the view to EngModeDetailsFragment.
     */
    @Override
    public void updateEngModeDetailsView() {
        TraceLog.entryLog();
        mImageViewBackArrow.setVisibility(View.VISIBLE);
        Fragment fragment = new EngModeDetailsFragment();
        String backStateName = fragment.getClass().getName();
        FragmentManager manager = getChildFragmentManager();
        boolean fragmentPopped = manager.popBackStackImmediate(backStateName, 0);

        if (!fragmentPopped) { //fragment not in back stack, create it.
            FragmentTransaction ft = manager.beginTransaction();
            ft.replace(R.id.frame_container, fragment);
            ft.addToBackStack(backStateName);
            ft.commitAllowingStateLoss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to change the view to EngModeListFragment.
     */
    @Override
    public void updateEngModeListView() {
        TraceLog.entryLog();
        mImageViewBackArrow.setVisibility(View.GONE);
        Fragment fragment = new EngModeListFragment();
        String backStateName = fragment.getClass().getName();
        FragmentManager manager = getChildFragmentManager();
        boolean fragmentPopped = manager.popBackStackImmediate(backStateName, 0);
        if (!fragmentPopped) { //fragment not in back stack, create it.
            FragmentTransaction ft = manager.beginTransaction();
            ft.replace(R.id.frame_container, fragment);
            ft.addToBackStack(backStateName);
            ft.commitAllowingStateLoss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for handling click event.
     * @param v : view clicked
     */
    @Override
    public void onClick(View v) {
        TraceLog.entryLog();
        if (v.getId() == R.id.image_close) {
            if (EngModeHmiConstants.getAmSignalStrengthRequest()) {
                EngModeHmiConstants.setAmSignalStrengthRequest(false);
            }

            if (EngModeHmiConstants.getFmSignalStrengthRequest()) {
                EngModeHmiConstants.setFmSignalStrengthRequest(false);
            }

            if (EngModeHmiConstants.getDabTunerReq()) {
                EngModeHmiConstants.setDabTunerReq(false);
            }
            SiriusxmServiceInterfaceManager.getInstance().stopEngMode();
            exitEngMode();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to invoke onResume fragment.
     */
    @Override
    public void onResume() {
        super.onResume();
        mEngModeMainPresenter.initializePerAccService(getContext());
        mEngModeMainPresenter.startObserver();
    }

    /**
     * @brief Method to invoke onPause fragment.
     */
    @Override
    public void onPause() {
        super.onPause();
        mEngModeMainPresenter.stopObserver();
    }

    /**
     * @brief Method to add views on four corners.
     */
    private void addCornerViews() {

        /**
         * Instance of top left view.
         */
        final View topLeft = new View(mContext);

        /**
         * Instance of top right view.
         */
        final View topRight = new View(mContext);

        /**
         * Instance of bottom left view.
         */
        final View bottomLeft = new View(mContext);

        /**
         * Instance of bottom right view.
         */
        final View bottomRight = new View(mContext);


        mFrameLayout.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        FrameLayout.LayoutParams topLeftLayoutParams = new FrameLayout.LayoutParams(
                mContext.getResources().getDimensionPixelSize(R.dimen.black_screen_eng_mode_button_size),
                mContext.getResources().getDimensionPixelSize(R.dimen.black_screen_eng_mode_button_size));
        topLeftLayoutParams.gravity = Gravity.TOP | Gravity.START;
        topLeft.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                TraceLog.entryLog();
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    mTopLeftActive.set(true);
                    mLogerInstance.info(EngModeLogIds.ENG_MODE_TOP_LEFT_DOWN);
                    exitEngModeCornerPress();
                } else if (event.getAction() == MotionEvent.ACTION_CANCEL
                        || event.getAction() == MotionEvent.ACTION_UP) {
                    mLogerInstance.info(EngModeLogIds.ENG_MODE_TOP_LEFT_UP);
                    mTopLeftActive.set(false);
                    mHandler.removeCallbacks(mEngModeRunnable);
                } else {
                    mLogerInstance.info(EngModeLogIds.ENG_MODE_TOP_INVALID_TOUCH);
                }
                TraceLog.exitLog();
                return true;
            }
        });

        FrameLayout.LayoutParams topRightLayoutParams = new FrameLayout.LayoutParams(
                mContext.getResources().getDimensionPixelSize(R.dimen.black_screen_eng_mode_button_size),
                mContext.getResources().getDimensionPixelSize(R.dimen.black_screen_eng_mode_button_size));
        topRightLayoutParams.gravity = Gravity.TOP | Gravity.END;
        topRight.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                TraceLog.entryLog();
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    mLogerInstance.info(EngModeLogIds.ENG_MODE_TOP_RIGHT_DOWN);
                    mTopRightActive.set(true);
                    exitEngModeCornerPress();
                } else if (event.getAction() == MotionEvent.ACTION_CANCEL
                        || event.getAction() == MotionEvent.ACTION_UP) {
                    mLogerInstance.info(EngModeLogIds.ENG_MODE_TOP_RIGHT_UP);
                    mTopRightActive.set(false);
                    mHandler.removeCallbacks(mEngModeRunnable);
                } else {
                    mLogerInstance.info(EngModeLogIds.ENG_MODE_TOP_INVALID_TOUCH);
                }
                TraceLog.exitLog();
                return true;
            }
        });

        FrameLayout.LayoutParams bottomLeftLayoutParams = new FrameLayout.LayoutParams(
                mContext.getResources().getDimensionPixelSize(R.dimen.black_screen_eng_mode_button_size),
                mContext.getResources().getDimensionPixelSize(R.dimen.black_screen_eng_mode_button_size));
        bottomLeftLayoutParams.gravity = Gravity.BOTTOM | Gravity.START;

        bottomLeft.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                TraceLog.entryLog();
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    mLogerInstance.info(EngModeLogIds.ENG_MODE_BOTTOM_LEFT_DOWN);
                    mBottomLeftActive.set(true);
                    exitEngModeCornerPress();
                } else if (event.getAction() == MotionEvent.ACTION_CANCEL
                        || event.getAction() == MotionEvent.ACTION_UP) {
                    mLogerInstance.info(EngModeLogIds.ENG_MODE_BOTTOM_LEFT_UP);
                    mBottomLeftActive.set(false);
                    mHandler.removeCallbacks(mEngModeRunnable);
                } else {
                    mLogerInstance.info(EngModeLogIds.ENG_MODE_TOP_INVALID_TOUCH);
                }
                TraceLog.exitLog();
                return true;
            }
        });

        FrameLayout.LayoutParams bottomRightLayoutParams = new FrameLayout.LayoutParams(
                mContext.getResources().getDimensionPixelSize(R.dimen.black_screen_eng_mode_button_size),
                mContext.getResources().getDimensionPixelSize(R.dimen.black_screen_eng_mode_button_size));
        bottomRightLayoutParams.gravity = Gravity.BOTTOM | Gravity.END;
        bottomRight.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                TraceLog.entryLog();
                mLogerInstance.info(EngModeLogIds.ENG_MODE_BOTTOM_RIGHT_DOWN);
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    mBottomRightActive.set(true);
                    exitEngModeCornerPress();
                } else if (event.getAction() == MotionEvent.ACTION_CANCEL
                        || event.getAction() == MotionEvent.ACTION_UP) {
                    mLogerInstance.info(EngModeLogIds.ENG_MODE_BOTTOM_RIGHT_UP);
                    mBottomRightActive.set(false);
                    mHandler.removeCallbacks(mEngModeRunnable);
                } else {
                    mLogerInstance.info(EngModeLogIds.ENG_MODE_TOP_INVALID_TOUCH);
                }
                TraceLog.exitLog();
                return true;
            }
        });
        mFrameLayout.addView(topLeft, topLeftLayoutParams);
        mFrameLayout.addView(topRight, topRightLayoutParams);
        mFrameLayout.addView(bottomLeft, bottomLeftLayoutParams);
        mFrameLayout.addView(bottomRight, bottomRightLayoutParams);
    }

    /**
     * @brief Method to exit Eng Mode.
     */
    private void exitEngModeCornerPress() {
        TraceLog.entryLog();
        if (mAppExited) {
            mLogerInstance.info(EngModeLogIds.ENG_MODE_APP_ALREADY_EXIT);
            return;
        }
        if (mTopRightActive.get() && mBottomLeftActive.get()) {
            // EngMode Exit
        } else if (mTopLeftActive.get() && mBottomRightActive.get()) {
            mHandler.postDelayed(mEngModeRunnable, DISPATCH_START_THRESHOLD);
            mLogerInstance.info(EngModeLogIds.ENG_MODE_EXIT);
        } else {
            mLogerInstance.info(EngModeLogIds.ENG_MODE_TOP_INVALID_TOUCH);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to exit Eng Mode.
     */
    @Override
    public void exitEngMode() {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mEngModeMainPresenter.resetScreenToMainList();
                getActivity().finish();
            }
        });
    }

    @Override
    public void onStop() {
        super.onStop();
        mLogerInstance.info(EngModeLogIds.ENG_MODE_MAIN_FRAGMENT_ONSTOP);
        mEngModeMainPresenter.unBindService(getContext());
        mEngModeMainPresenter.resetScreenToMainList();
    }

    /**
     * @brief Method to onDestroy Fragment.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mEngModeMainPresenter.deInitializePerAccService(getContext());
    }
}


