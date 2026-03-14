/**
 * @file        DealerModeDetailsFragment.java
 * @brief       DealerModeDetailsFragment loads view for DealerMode detail.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.presentation.view;

import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.dealermode.R;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeLogIds;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.DealerModeListItem;
import com.mitsubishielectric.ahu.app.dealermode.ecucert.EcucertManager;
import com.mitsubishielectric.ahu.app.dealermode.presentation.presenter.DealerModeDetailPresenter;

import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.DetailErrorCode;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.ExportDetailErrorCode;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief DealerModeDetailsFragment loads view for DealerMode detail.
 */
public class DealerModeDetailsFragment extends Fragment implements IDealerModeDetailView,
        DealerModeDetailAdapter.ItemClickListener, ListPageScrollerFragment.ScrollFragmentInteractionListener,
        View.OnClickListener {

    /**
     * Instance of DealerModeDetailPresenter.
     */
    private DealerModeDetailPresenter mDealerModeDetailPresenter =
            new DealerModeDetailPresenter(this);

    /**
     * Instance of the layout where the recycler view is displayed.
     */
    private FrameLayout mFrameLayoutDealerModeDetailView;

    /**
     * Reference to DealerMode Detail List Items.
     */
    private List<DealerModeListItem> mDealerModeDetailListItems = new ArrayList<>();

    /**
     * Instance of Recycler View where the DealerMode Item list are listed.
     */
    private FastScrollRecyclerView mDealerModeDetailsRecyclerView;

    /*
     * Instance of List Page Scroller fragment.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Instance of layout where the scroll fragment is placed.
     */
    private FrameLayout mScrollLayout;
    /**
     * Instance of relative layout for ecu export.
     */
    private RelativeLayout mRelativeLayoutEcuStatus;


    /**
     * Variable to hold scroll displacement.
     */
    private int mDisplacement = DealerModeHmiConstants.DISPLACEMENT;

    /**
     * Instance of DealerModeDetailAdapter.
     */
    private DealerModeDetailAdapter mDealerModeDetailAdapter;

    /**
     * Variable to hold View change state.
     */
    private boolean mViewChange = false;

    /**
     * Instance of ImageView for BackArrow.
     */
    private ImageView mImageViewBackArrow;

    /**
     * Instance of ImageView for CloseIcon.
     */
    private ImageView mImageViewClose;

    /**
     * Instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Reference to ProgressBar.
     */
    private ProgressBar mProgressBar;

    /**
     * Instance variable for EcucertManager.
     */
    private EcucertManager mEcucertManager;

    /**
     * Text view for displaying Ecu export.
     */
    private TextView mTextViewEcuStatus;

    /**
     * @brief Method invokes when view is created.
     * @param inflater           LayoutInflater object that can be used to inflate any views
     *                           in the fragment.
     * @param container          Contains the view to be attached.
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle).
     * @return View : DealerModeDetailsFragmentView.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);
        // View to inflate the layout for this fragment.
        View dealerModeDetailsFragmentView = inflater.inflate(R.layout
                .fragment_dealermode_detail, container, false);
        mFrameLayoutDealerModeDetailView = dealerModeDetailsFragmentView.findViewById(R.id
                .dealer_mode_frame_layout_details_list);
        mScrollLayout = dealerModeDetailsFragmentView.findViewById(R.id
                .dealer_mode_frame_layout_scroll_bar_detail);
        mRelativeLayoutEcuStatus = dealerModeDetailsFragmentView.findViewById(R.id
                .relative_export_ecu);
        mTextViewEcuStatus = dealerModeDetailsFragmentView.findViewById(R.id
                .text_start_export);
        mRelativeLayoutEcuStatus.setVisibility(View.GONE);
        mEcucertManager = EcucertManager.getInstance();
        initializeScrollView();
        mDealerModeDetailPresenter.loadDealerModeDetailList(getActivity());
        mImageViewClose = getActivity().findViewById(R.id.dealermode_image_close);
        mImageViewBackArrow = getActivity().findViewById(R.id.dealermode_image_back_arrow);
        mImageViewBackArrow.setOnClickListener(this);
        mProgressBar = dealerModeDetailsFragmentView.findViewById(R.id.progressBar);
        mProgressBar.setVisibility(View.INVISIBLE);
        TraceLog.exitLog();
        return dealerModeDetailsFragmentView;
    }

    /**
     * @brief Method to Initialize Scroll View.
     */
    private void initializeScrollView() {
        TraceLog.entryLog();

        mListPageScrollerFragment = new ListPageScrollerFragment();
        getChildFragmentManager().beginTransaction().replace(R.id.dealer_mode_frame_layout_scroll_bar_detail,
                mListPageScrollerFragment).commit();
        mListPageScrollerFragment.addScrollFragmentInteractionListener(this);

        TraceLog.exitLog();
    }

    /**
     * @brief Method to listen Scroll.
     * @param verticalDisplacement : vertical displacement
     */
    @Override
    public void onScrollDone(int verticalDisplacement) {
        TraceLog.entryLog();

        mDealerModeDetailsRecyclerView.stopScroll();
        mDealerModeDetailsRecyclerView.scrollBy(mDisplacement, verticalDisplacement);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Update DealerMode Details list.
     * @param dealerModeListItems : Dealer mode list items.
     */
    @Override
    public void updateDealerModeDetailList(ArrayList<DealerModeListItem> dealerModeListItems) {
        TraceLog.entryLog();

        mDealerModeDetailsRecyclerView = new FastScrollRecyclerView(getContext());

        mDealerModeDetailsRecyclerView.setPopupBgColor(ContextCompat.getColor(getContext(), R.color.color_selected));
        mDealerModeDetailsRecyclerView.setPopupTextColor(ContextCompat.getColor(getContext(), R.color.color_base));
        mDealerModeDetailsRecyclerView.setThumbColor(ContextCompat.getColor(getContext(), R.color.color_base));
        mDealerModeDetailsRecyclerView.setThumbInactiveColor(ContextCompat.getColor(getContext(), R.color.color_base));
        mDealerModeDetailsRecyclerView.setTrackColor(ContextCompat.getColor(getContext(), R.color.color_divider));


        mFrameLayoutDealerModeDetailView.addView(mDealerModeDetailsRecyclerView);

        mDealerModeDetailsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        mDealerModeDetailListItems.clear();
        mDealerModeDetailListItems.addAll(dealerModeListItems);
        mDealerModeDetailAdapter = new DealerModeDetailAdapter(
                mDealerModeDetailListItems, this, true);
        mDealerModeDetailsRecyclerView.setAdapter(mDealerModeDetailAdapter);
        mDealerModeDetailsRecyclerView.addOnScrollListener(new RecyclerView
                .OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                mDisplacement += dy;
                mListPageScrollerFragment.updateUpDownVisibility((LinearLayoutManager) mDealerModeDetailsRecyclerView

                                .getLayoutManager(),

                        mDealerModeDetailAdapter.getItemCount());
            }
        });

        mDealerModeDetailsRecyclerView.getViewTreeObserver()
                .addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        if (getContext() != null) {
                            mListPageScrollerFragment.initialize(mDealerModeDetailsRecyclerView.getHeight());


                        }
                    }
                });
        showScrollButton(dealerModeListItems);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show/hide scroll button in Detail List in Dealer Mode Screen
     * @param dealerModeListItems : Dealer mode list items.
     */
    private void showScrollButton(ArrayList<DealerModeListItem> dealerModeListItems) {
        TraceLog.entryLog();
        if (dealerModeListItems != null) {
            if (dealerModeListItems.size()
                    <= DealerModeHmiConstants.CURRENT_DEALER_MODE_LIST_VERTICAL_SPAN) {
                mScrollLayout.setVisibility(View.GONE);
            } else {
                RelativeLayout.LayoutParams recyclerViewParams = (RelativeLayout.LayoutParams)
                        mFrameLayoutDealerModeDetailView.getLayoutParams();
                recyclerViewParams.setMargins(
                        DealerModeHmiConstants.DealerModeDetailListParam.MARGIN_LEFT,
                        DealerModeHmiConstants.DealerModeDetailListParam.MARGIN_TOP,
                        DealerModeHmiConstants.DealerModeDetailListParam.MARGIN_RIGHT,
                        DealerModeHmiConstants.VIEW_ZERO_MARGIN);
                mFrameLayoutDealerModeDetailView.setLayoutParams(recyclerViewParams);
                mScrollLayout.setVisibility(View.VISIBLE);
            }
        } else {
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_DETAIL_FR_SHOW_SCROLL_BUTTON);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update dealer mode details list.
     * @param dealerModeListItems : Dealer mode list items.
     */
    @Override
    public void updateChangedDealerModeDetails(List<DealerModeListItem> dealerModeListItems) {
        TraceLog.entryLog();

        if (dealerModeListItems != null) {
            mDealerModeDetailListItems.clear();
            mDealerModeDetailListItems.addAll(dealerModeListItems);
            mDealerModeDetailAdapter.setDealerModeDetailList(mDealerModeDetailListItems);
            mDealerModeDetailAdapter.notifyDataSetChanged();
        } else {
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_DETAIL_FR_UPDATE_CHANGED_DETAILS);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to update dealer mode details list.
     * @param dealerModeDetailList : Dealer mode list items.
     */
    @Override
    public void updateListDetails(ArrayList<DealerModeListItem> dealerModeDetailList) {
        TraceLog.entryLog();

        if (dealerModeDetailList != null) {
            mDealerModeDetailListItems.clear();
            mDealerModeDetailListItems.addAll(dealerModeDetailList);
            mDealerModeDetailAdapter.setDealerModeDetailList(mDealerModeDetailListItems);
            mDealerModeDetailAdapter.notifyDataSetChanged();
            mViewChange = !mViewChange;
        } else {
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_DETAIL_FR_UPDATE_LIST_DETAILS);
        }
        showScrollButton(dealerModeDetailList);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for onClick action of View.
     * @param view : clicked view
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        if (view.getId() == R.id.dealermode_image_back_arrow) {
            if (mViewChange) {
                mDealerModeDetailPresenter.loadDealerModeSubList(getActivity());
            } else {
                getFragmentManager().popBackStackImmediate();
                mImageViewBackArrow.setVisibility(View.INVISIBLE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for onClick action of Recycler View.
     * @param v : clicked view
     * @param position : Item Position.
     */
    @Override
    public void onListClick(View v, int position) {
        TraceLog.entryLog();
        if (position < DealerModeHmiConstants.ZERO_VALUE) {
            return;
        }
        int selectedId = mDealerModeDetailListItems.get(position).getPropertyId();
        if (selectedId == DealerModeHmiConstants.DealerModeMainList.EXPORT_ECU_ID_CER_TO_USB) {
            mFrameLayoutDealerModeDetailView.setVisibility(View.GONE);
            mRelativeLayoutEcuStatus.setVisibility(View.VISIBLE);
            mImageViewBackArrow.setVisibility(View.GONE);
            mImageViewClose.setVisibility(View.GONE);
            mTextViewEcuStatus.setText(R.string.start_ecu_export);
            new Thread(new Runnable() {
                @Override
                public void run() {
                    ExportDetailErrorCode exportDetailErrorCode = mEcucertManager.exportCertificateToUsb();
                    runUiThreadExport(exportDetailErrorCode);

                }
            }).start();
            onDismissEcuStatusView();
        } else if (selectedId == DealerModeHmiConstants.DealerModeMainList.IMPORT_ECU_ID_CER_FROM_USB) {
            mFrameLayoutDealerModeDetailView.setVisibility(View.GONE);
            mRelativeLayoutEcuStatus.setVisibility(View.VISIBLE);
            mImageViewBackArrow.setVisibility(View.GONE);
            mImageViewClose.setVisibility(View.GONE);
            mTextViewEcuStatus.setText(R.string.start_ecu_import);
            new Thread(new Runnable() {
                @Override
                public void run() {
                    DetailErrorCode importDetailErrorCode = mEcucertManager.importCertificateFromUsb();
                    runUiThreadImport(importDetailErrorCode);

                }
            }).start();
            onDismissEcuStatusView();
        } else if (selectedId == DealerModeHmiConstants.DealerModeMainList.DOWNLOAD_ECU_ID_CER_FROM_SERVER) {
            mFrameLayoutDealerModeDetailView.setVisibility(View.GONE);
            mRelativeLayoutEcuStatus.setVisibility(View.VISIBLE);
            mImageViewBackArrow.setVisibility(View.GONE);
            mImageViewClose.setVisibility(View.GONE);
            mTextViewEcuStatus.setText(R.string.start_ecu_downloading);
            new Thread(new Runnable() {
                @Override
                public void run() {
                    DetailErrorCode downloadDetailErrorCode = mEcucertManager.downloadCertificate();
                    runUiThreadDownload(downloadDetailErrorCode);
                }
            }).start();
        } else {
            if (mDealerModeDetailPresenter.loadDealerModeDetailSubList(position, getActivity())) {
                mRelativeLayoutEcuStatus.setVisibility(View.GONE);
                mFrameLayoutDealerModeDetailView.setVisibility(View.VISIBLE);
                mImageViewBackArrow.setVisibility(View.VISIBLE);
                mImageViewClose.setVisibility(View.VISIBLE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to dismiss Ecu Status view.
     */
    private void onDismissEcuStatusView() {
        final Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                mFrameLayoutDealerModeDetailView.setVisibility(View.VISIBLE);
                mRelativeLayoutEcuStatus.setVisibility(View.GONE);
                mImageViewBackArrow.setVisibility(View.VISIBLE);
                mImageViewClose.setVisibility(View.VISIBLE);
            }
        }, 2000);
    }

    /**
     * @brief Method for onClick action of toogle button.
     * @param view : clicked view
     * @param adapterPosition : Item Position.
     */
    @Override
    public void onToggleClick(View view, int adapterPosition) {
        TraceLog.entryLog();
        mDealerModeDetailPresenter.loadDealerModeDetailListToggle(adapterPosition, getActivity());
        TraceLog.exitLog();
    }

    /**
     * @brief Method to invoke onResume fragment.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        mDealerModeDetailPresenter.startObserver();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to invoke onPause fragment.
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        super.onPause();
        mDealerModeDetailPresenter.stopObserver();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Show Toast Message.
     * @param message : Toast Message
     */
    @Override
    public void showToastMessage(final String message) {
        TraceLog.entryLog();
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(getActivity(), message, Toast.LENGTH_SHORT).show();
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief method used to notify total count of next data.
     * @param nextDataCount : Next Data Count.
     */
    @Override
    public void notifyResultCountToProgress(int nextDataCount) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    @Override
    public void onBackButtonPressed() {
        mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_DETAIL_FR_EXT_BACK_BTN_PRESSED, mViewChange);
        if (mViewChange) {
            mDealerModeDetailPresenter.loadDealerModeSubList(getActivity());
        } else {
            getFragmentManager().popBackStackImmediate();
            mImageViewBackArrow.setVisibility(View.INVISIBLE);
        }
    }

    /**
     * @brief Method to dismiss progress Bar.
     * @param message : Toast Message
     */
    @Override
    public void dismissProgressBar(final String message) {
        TraceLog.entryLog();
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mProgressBar.setVisibility(View.INVISIBLE);
                getActivity().getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
                Toast.makeText(getActivity(), message, Toast.LENGTH_SHORT).show();
            }
        });
        TraceLog.exitLog();
    }

    private void runUiThreadExport(final ExportDetailErrorCode exportDetailErrorCode) {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (exportDetailErrorCode == ExportDetailErrorCode.CERTIFICATE_EXPORT_SUCCESS) {
                    mTextViewEcuStatus.setText(R.string.ecu_export_success);
                } else {
                    mTextViewEcuStatus.setText(R.string.ecu_export_failed);
                }

            }
        });
    }

    private void runUiThreadImport(final DetailErrorCode detailErrorCode) {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    if (detailErrorCode == DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS) {
                        mTextViewEcuStatus.setText(R.string.ecu_import_success);
                    } else {
                        mTextViewEcuStatus.setText(R.string.ecu_import_failed);
                    }
                } catch (NoClassDefFoundError error) {
                    error.printStackTrace();
                }
            }
        });
    }

    private void runUiThreadDownload(final DetailErrorCode downloadDetailErrorCode) {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (downloadDetailErrorCode!=null&&
                        downloadDetailErrorCode == DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS) {
                    mTextViewEcuStatus.setText(R.string.ecu_download_success);
                } else {
                    mTextViewEcuStatus.setText(R.string.ecu_download_failed);
                }
                onDismissEcuStatusView();
            }
        });
    }

}