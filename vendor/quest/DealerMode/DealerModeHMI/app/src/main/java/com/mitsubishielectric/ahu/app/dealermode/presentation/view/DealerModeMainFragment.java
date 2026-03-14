/**
 * @file       DealerModeMainFragment.java
 * @brief      DealerModeMainFragment to show view of Dealer mode menu list.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.presentation.view;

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

import com.mitsubishielectric.ahu.app.dealermode.R;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeLogIds;
import com.mitsubishielectric.ahu.app.dealermode.presentation.presenter.DealerModeMainPresenter;
import com.mitsubishielectric.ahu.app.dealermode.siriusxm.SiriusxmServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @brief DealerModeMainFragment to show view of Dealer Mode Menu List.
 */
public class DealerModeMainFragment extends Fragment implements IDealerModeMainView,
        View.OnClickListener {


    private static final int DISPATCH_START_THRESHOLD = 5000; //ms

    /**
     * Instance of ImageView for BackArrow.
     */
    private ImageView mImageViewBackArrow;

    /**
     * Instance of DealerModeMainPresenter.
     */
    private DealerModeMainPresenter mDealerModeMainPresenter =
            new DealerModeMainPresenter(this);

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
     * Instance of Application exit value.
     */
    private boolean mAppExited = false;

    /* Instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Variable to hold NoAction message.
     */
    private String mNoActionMessage = "OnTouch : No action";

    private final Runnable mDealerModeRunnable = new Runnable() {
        @Override
        public void run() {
            mDealerModeMainPresenter.resetScreenToMainList();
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
        TraceLog.entryLog();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);
        TraceLog.exitLog();
    }

    @Override
    public void onStart() {
        super.onStart();
        mDealerModeMainPresenter.initialize(getContext());
    }

    /**
     * @brief Method invokes when view is created.
     * @param inflater           : LayoutInflater object that can be used to inflate any views
     *                           in the fragment.
     * @param container          : Contains the view to be attached.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle).
     * @return View : DealerModeListFragmentView.
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        // Inflate the layout for this fragment.
        View dealerModeListFragmentView = inflater.inflate(
                R.layout.fragment_dealermode_base, container, false);
        mFrameLayout = dealerModeListFragmentView.findViewById(R.id.FrMain);
        TraceLog.exitLog();
        return dealerModeListFragmentView;
    }

    /**
     * @brief Method invokes after view is created.
     * @param view               : Contains the view attached.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle).
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TraceLog.entryLog();
        // Back to previous
        mImageViewBackArrow = getActivity().findViewById(R.id.dealermode_image_back_arrow);
        ImageView imageViewExit = getActivity().findViewById(R.id.dealermode_image_close);
        imageViewExit.setOnClickListener(this);
        mContext = getContext();
        mDealerModeMainPresenter.loadDealerModeListView();
        addCornerViews();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get instance of DealerModeMainFragment Class.
     * @return DealerModeMainFragment: list of Dealer Mode fragments
     */
    public static DealerModeMainFragment newInstance() {
        TraceLog.entryLog();

        Bundle args = new Bundle();
        DealerModeMainFragment fragment = new DealerModeMainFragment();
        fragment.setArguments(args);

        TraceLog.exitLog();
        return fragment;
    }

    /**
     * @brief Method to change the view to DealerModeDetailsFragment.
     */
    @Override
    public void updateDealerModeDetailsView() {
        TraceLog.entryLog();
        mImageViewBackArrow.setVisibility(View.VISIBLE);
        Fragment fragment = new DealerModeDetailsFragment();
        String backStateName = fragment.getClass().getName();
        FragmentManager manager = getChildFragmentManager();
        boolean fragmentPopped = manager.popBackStackImmediate(backStateName, 0);

        if (!fragmentPopped) { //fragment not in back stack, create it.
            FragmentTransaction ft = manager.beginTransaction();
            ft.replace(R.id.dealermode_frame_container, fragment);
            ft.addToBackStack(backStateName);
            ft.commit();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to change the view to DealerModeListFragment.
     */
    @Override
    public void updateDealerModeListView() {
        TraceLog.entryLog();
        mImageViewBackArrow.setVisibility(View.INVISIBLE);
        Fragment fragment = new DealerModeListFragment();
        String backStateName = fragment.getClass().getName();
        FragmentManager manager = getChildFragmentManager();
        boolean fragmentPopped = manager.popBackStackImmediate(backStateName, 0);
        if (!fragmentPopped) { //fragment not in back stack, create it.
            FragmentTransaction fragmentTransaction = manager.beginTransaction();
            fragmentTransaction.replace(R.id.dealermode_frame_container, fragment);
            fragmentTransaction.addToBackStack(backStateName);
            fragmentTransaction.commit();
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
        if (v.getId() == R.id.dealermode_image_back_arrow) {
            //get count of fragments
            int count = getChildFragmentManager().getBackStackEntryCount();

            if (count > 1) {
                getChildFragmentManager().popBackStackImmediate();
                mImageViewBackArrow.setVisibility(View.INVISIBLE);
            } else if (count == 1) {
                mImageViewBackArrow.setVisibility(View.INVISIBLE);
            } else {
                mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_MAIN_FRAGMENT_ON_CLICKED);
            }
        }

        if (v.getId() == R.id.dealermode_image_close) {
            SiriusxmServiceInterfaceManager.getInstance().stopEngMode();
            exitDealerMode();
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to invoke onResume fragment.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        mDealerModeMainPresenter.startObserver();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to invoke onPause fragment.
     */
    @Override
    public void onPause() {
        super.onPause();
        TraceLog.entryLog();
        mDealerModeMainPresenter.stopObserver();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add views on four corners.
     */
    private void addCornerViews() {
        TraceLog.entryLog();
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
                mContext.getResources().getDimensionPixelSize(R.dimen.black_screen_dealer_mode_button_size),
                mContext.getResources().getDimensionPixelSize(R.dimen.black_screen_dealer_mode_button_size));
        topLeftLayoutParams.gravity = Gravity.TOP | Gravity.START;
        topLeft.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    mTopLeftActive.set(true);
                    mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_TOP_LEFT_DOWN);
                    exitDealerModeCornerPress();
                } else if (event.getAction() == MotionEvent.ACTION_CANCEL
                        || event.getAction() == MotionEvent.ACTION_UP) {
                    mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_TOP_LEFT_UP);
                    mTopLeftActive.set(false);
                    mHandler.removeCallbacks(mDealerModeRunnable);
                } else {
                    mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_TOP_LEFT_UP_NO_ACTION);
                }
                return true;
            }
        });

        FrameLayout.LayoutParams topRightLayoutParams = new FrameLayout.LayoutParams(
                mContext.getResources().getDimensionPixelSize(R.dimen.black_screen_dealer_mode_button_size),
                mContext.getResources().getDimensionPixelSize(R.dimen.black_screen_dealer_mode_button_size));
        topRightLayoutParams.gravity = Gravity.TOP | Gravity.END;
        topRight.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_TOP_RIGHT_DOWN);
                    mTopRightActive.set(true);
                    exitDealerModeCornerPress();
                } else if (event.getAction() == MotionEvent.ACTION_CANCEL
                        || event.getAction() == MotionEvent.ACTION_UP) {
                    mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_TOP_RIGHT_UP);
                    mTopRightActive.set(false);
                    mHandler.removeCallbacks(mDealerModeRunnable);
                } else {
                    mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_TOP_RIGHT_UP_NO_ACTION);
                }
                return true;
            }
        });

        FrameLayout.LayoutParams bottomLeftLayoutParams = new FrameLayout.LayoutParams(
                mContext.getResources().getDimensionPixelSize(R.dimen.black_screen_dealer_mode_button_size),
                mContext.getResources().getDimensionPixelSize(R.dimen.black_screen_dealer_mode_button_size));
        bottomLeftLayoutParams.gravity = Gravity.BOTTOM | Gravity.START;

        bottomLeft.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_BOTTOM_LEFT_DOWN);
                    mBottomLeftActive.set(true);
                    exitDealerModeCornerPress();
                } else if (event.getAction() == MotionEvent.ACTION_CANCEL
                        || event.getAction() == MotionEvent.ACTION_UP) {
                    mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_BOTTOM_LEFT_UP);
                    mBottomLeftActive.set(false);
                    mHandler.removeCallbacks(mDealerModeRunnable);
                } else {
                    mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_BOTTOM_LEFT_UP_NO_ACTION);

                }
                return true;
            }
        });

        FrameLayout.LayoutParams bottomRightLayoutParams = new FrameLayout.LayoutParams(
                mContext.getResources().getDimensionPixelSize(R.dimen.black_screen_dealer_mode_button_size),
                mContext.getResources().getDimensionPixelSize(R.dimen.black_screen_dealer_mode_button_size));
        bottomRightLayoutParams.gravity = Gravity.BOTTOM | Gravity.END;
        bottomRight.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_BOTTOM_RIGHT_DOWN);
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    mBottomRightActive.set(true);
                    exitDealerModeCornerPress();
                } else if (event.getAction() == MotionEvent.ACTION_CANCEL
                        || event.getAction() == MotionEvent.ACTION_UP) {
                    mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_BOTTOM_RIGHT_UP);
                    mBottomRightActive.set(false);
                    mHandler.removeCallbacks(mDealerModeRunnable);
                } else {
                    mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_BOTTOM_RIGHT_UP_NO_ACTION);

                }
                return true;
            }
        });
        mFrameLayout.addView(topLeft, topLeftLayoutParams);
        mFrameLayout.addView(topRight, topRightLayoutParams);
        mFrameLayout.addView(bottomLeft, bottomLeftLayoutParams);
        mFrameLayout.addView(bottomRight, bottomRightLayoutParams);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to exit Dealer Mode.
     */
    private void exitDealerModeCornerPress() {
        TraceLog.entryLog();
        if (mAppExited) {
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_APP_ALREADY_EXIT);
            return;
        }
        if (mTopRightActive.get() && mBottomLeftActive.get()) {
            mHandler.postDelayed(mDealerModeRunnable, DISPATCH_START_THRESHOLD);
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_EXIT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to exit Dealer Mode.
     */
    @Override
    public void exitDealerMode() {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mDealerModeMainPresenter.resetScreenToMainList();
                getActivity().finish();
            }
        });

    }

    @Override
    public void onStop() {
        super.onStop();
        mDealerModeMainPresenter.unBindService(getContext());
        mDealerModeMainPresenter.resetScreenToMainList();


    }

    /**
     * @brief Method to onDestroy Fragment.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
    }
}
