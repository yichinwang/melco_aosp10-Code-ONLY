/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.choosewidget;

import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.lib.common.data.widget.WidgetTypeRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.DisposableContainer;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageLayoutType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.interactor.GetDisabledWidgetTypesInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.Widget;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.SystemWidgetType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.WidgetType;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.LauncherAudioManager;
import com.mitsubishielectric.ahu.launcher.presentation.LauncherApp;
import com.mitsubishielectric.ahu.launcher.presentation.di.DependencyProvider;
import com.mitsubishielectric.ahu.launcher.presentation.model.LauncherExternalInputManager;
import com.mitsubishielectric.ahu.launcher.presentation.view.base.CommonDialogFragment;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.gridpagersnaphelper.GridPagerSnapHelper;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.gridpagersnaphelper.transformdata.TwoRowDataTransform;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.scroll.ArrowScrollView;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.scroll.ItemIteratorController;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.scroll.KnobServiceConnection;
import com.mitsubishielectric.ahu.launcher.presentation.view.homepage.HomePageFragment;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Created by artur.menchenko@globallogic.com on 21.09.18.
 * <p>
 * Fragment with available widgets for placing on the home screen.
 */

public final class ChooseWidgetFragment extends CommonDialogFragment
        implements View.OnClickListener {
    public static final String TAG = ChooseWidgetFragment.class.getSimpleName();
    private static final int SPAN_COUNT = 2;
    private static final String UNKNOWN_PAGE_ID = "";
    private final Handler mUiHandler = new Handler();
    private List<WidgetType> mWidgetTypes;
    private List<WidgetType> mDisabledWidgetTypes;
    private List<WidgetType> mTransformedWidgetTypes;
    private OnChooseWidgetTypeListener mOnChooseWidgetTypeListener;
    private OnItemClickListener mOnItemClickListener;
    private RecyclerView mRecyclerView;
    private String mParentWidgetName;
    private WidgetSize mParentWidgetSize;
    private int mParentWidgetIndex;
    private PageLayoutType mParentLayoutType;
    private WidgetListDecorator mWidgetListDecorator;
    private HorizontalPaginationHolder mHorizontalPaginationHolder;
    private LauncherExternalInputManager mLauncherExternalInputManager;
    private int mColumnCount;
    private boolean mCanListBeScrolled;
    private boolean mIsVerticalScroll;
    private String mPageId;
    private KnobServiceConnection mKnobServiceConnection;
    private KnobServiceConnection.KnobListener mKnobListener;
    private boolean mIsLeftToRight;
    private ItemIteratorController mIteratorController;
    private ISMServiceConnection mISMServiceConnection;
    private DisposableContainer mDisposableContainer;
    private GridPagerSnapHelper mGridPagerSnapHelper;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setCancelable(false);

        mPageId = getArguments().getString(HomePageFragment.KEY_BUNDLE_PAGE_INDEX, UNKNOWN_PAGE_ID);
        GLog.d(TAG, "onCreate: pageId = " + mPageId);
    }

    private void getWidgetTypes() {
        DependencyProvider dependencyProvider = ((LauncherApp) getActivity()
                .getApplicationContext()).getDependencyProvider();
        WidgetTypeRepository widgetTypeRepository =
                dependencyProvider.getWidgetTypeRepositoryProvider().get();
        mWidgetTypes = widgetTypeRepository.getWidgetTypes();
        removeParentWidgetFromList();
        removeUnsupportedTypes();
        sortAlphabetically(mWidgetTypes);
        makeRemoveWidgetLastInList();
    }

    private CompletableFuture<List<WidgetType>> getDisabledWidgetTypes() {
        GLog.v(TAG, "getDisabledWidgetTypes()");
        DependencyProvider dependencyProvider = ((LauncherApp) requireContext()
                .getApplicationContext()).getDependencyProvider();
        GetDisabledWidgetTypesInteractor getDisabledWidgetTypesInteractor =
                dependencyProvider.getDisabledWidgetTypesInteractor().get();
        return getDisabledWidgetTypesInteractor.getDisabledWidgetTypes(mPageId);
    }

    private void removeParentWidgetFromList() {
        Iterator<WidgetType> iterator = mWidgetTypes.iterator();
        while (iterator.hasNext()) {
            WidgetType widgetType = iterator.next();
            String name = widgetType.getName();
            if (name.equals(mParentWidgetName)) {
                iterator.remove();
                break;
            }
        }
    }

    private void removeUnsupportedTypes() {
        mWidgetTypes = mWidgetTypes.stream()
                .filter(widgetType -> {
                    if (widgetType instanceof SystemWidgetType) {
                        List<WidgetSize> supportedSizes = ((SystemWidgetType) widgetType)
                                .getSupportedSizes();
                        return supportedSizes.contains(mParentWidgetSize);
                    }
                    return true;
                }).collect(Collectors.toList());
    }

    private void sortAlphabetically(List<WidgetType> widgetTypes) {
        widgetTypes.sort((o1, o2) -> {
            if (o1 == null || o1.getLabel() == null) {
                return -1;
            } else if (o2 == null || o2.getLabel() == null) {
                return 1;
            } else {
                return o1.getLabel().compareTo(o2.getLabel());
            }
        });
    }

    private void makeRemoveWidgetLastInList() {
        int removeWidgetPosition = -1;
        for (int i = 0; i < mWidgetTypes.size(); i++) {
            if (mWidgetTypes.get(i).getName().equals(DefinedWidgetType.ADD_WIDGET.toString())) {
                removeWidgetPosition = i;
                break;
            }
        }
        if (removeWidgetPosition != -1) {
            mWidgetTypes.add(mWidgetTypes.remove(removeWidgetPosition));
        }
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Dialog dialog = new Dialog(requireContext(), R.style.ChooseWidgetDialogTheme);
        dialog.setCancelable(true);
        setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);
        return dialog;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        mLauncherExternalInputManager = ((LauncherApp) getActivity()
                .getApplicationContext()).getDependencyProvider().getExternalInputManagerProvider().get();
        return inflater.inflate(R.layout.fragment_choose_widget, container, false);
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mIsLeftToRight = getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_LTR;
        initializeCloseButton(view);
        initializePageTypeIcon(view);
        View backButton = view.findViewById(R.id.choose_widget_back);
        backButton.setOnClickListener(this);
        TextView pageTitle = view.findViewById(R.id.choose_widget_title);
        pageTitle.setText(isAddWidget() ?
                hmi.common.resources.R.string.home_widget_select :
                hmi.common.resources.R.string.home_edit_mode);

        mOnItemClickListener = this::dismiss;
        mColumnCount = getContext().getResources().getInteger(R.integer.choose_widget_column_count);

        getWidgetTypes();
        if (!mIsLeftToRight) {
            Collections.reverse(mWidgetTypes);
        }

        mCanListBeScrolled = canListBeScrolled();
        mIsVerticalScroll = getResources().getBoolean(R.bool.choose_widget_vertical_scroll);

        mWidgetListDecorator = new WidgetListDecorator(view, mCanListBeScrolled, mIsVerticalScroll);

        initRecyclerView(view);
        if (mIsVerticalScroll) {
            mIteratorController = new ItemIteratorController(view, mRecyclerView);
        } else {
            mIteratorController = new ItemIteratorController(view, mRecyclerView, getItemsIterator());
            mIteratorController.setScrollEnabled(false);
        }
        mKnobServiceConnection = new KnobServiceConnection(getContext());
        mISMServiceConnection = new ISMServiceConnection(getContext());
        initKnobListener();
        subscribeOnKnobService();
        setInitialPosition();
        mDisposableContainer = new DisposableContainer();
        CompletableFuture<Void> future = getDisabledWidgetTypes().thenAccept(disabledWidgets ->
                mUiHandler.post(() -> {
                    mDisabledWidgetTypes = disabledWidgets;
                    if (getContext() != null) {
                        initListScroll(view);
                    }
                }));
        mDisposableContainer.add(future);
    }

    private ItemIteratorController.SelectableItemsIterator getItemsIterator() {
        return new ItemIteratorController.SelectableItemsIterator() {

            @Override
            public int getNextIndex(int currentIndex) {
                return mIsLeftToRight ? scrollRight(currentIndex) : scrollLeft(currentIndex);
            }

            @Override
            public int getPreviousIndex(int currentIndex) {
                return mIsLeftToRight ? scrollLeft(currentIndex) : scrollRight(currentIndex);
            }

            private int scrollRight(int currentIndex) {
                if (currentIndex == ItemIteratorController.UNDEFINED) {
                    return getCurrentPageFirstIndex();
                }

                int itemsOnPage = SPAN_COUNT * mColumnCount;
                int pageNumber = currentIndex / itemsOnPage;
                int pageLastIndex = (pageNumber + 1) * itemsOnPage - 1;
                int column = currentIndex % SPAN_COUNT;

                int newIndex;
                if (currentIndex == pageLastIndex) {
                    newIndex = currentIndex + 1;
                    if (!isOutOfBounds(newIndex)) {
                        mGridPagerSnapHelper.snapToPosition(newIndex);
                    }
                } else if (currentIndex == getLastColumnStartIndex(itemsOnPage, pageNumber)) {
                    newIndex = pageNumber * itemsOnPage + column + 1;
                } else {
                    newIndex = currentIndex + SPAN_COUNT;
                }

                if (isOutOfBounds(newIndex) || isEmptyItem(newIndex)) {
                    return currentIndex;
                }
                return newIndex;
            }

            private int scrollLeft(int currentIndex) {
                if (currentIndex == ItemIteratorController.UNDEFINED) {
                    return getCurrentPageFirstIndex();
                }

                int itemsOnPage = SPAN_COUNT * mColumnCount;
                int column = currentIndex % SPAN_COUNT;
                int pageNumber = currentIndex / itemsOnPage;
                int newIndex;

                if (currentIndex == getCurrentPageFirstIndex()) {
                    newIndex = currentIndex - 1;
                    if (!isOutOfBounds(newIndex)) {
                        mGridPagerSnapHelper.snapToPosition(newIndex);
                    }
                } else if ((currentIndex - SPAN_COUNT) % SPAN_COUNT != column) {
                    newIndex = getLastColumnStartIndex(itemsOnPage, pageNumber) + column - 1;
                } else {
                    newIndex = currentIndex - SPAN_COUNT;
                }
                if (isOutOfBounds(newIndex) || isEmptyItem(newIndex)) {
                    return currentIndex;
                }
                return newIndex;
            }

            private int getLastColumnStartIndex(int itemsOnPage, int pageNumber) {
                int firstPageLastColumnIndex =
                        (int)Math.ceil(itemsOnPage / ((double) SPAN_COUNT) - 1) * SPAN_COUNT;
                return firstPageLastColumnIndex + itemsOnPage * pageNumber;
            }

            private int getCurrentPageFirstIndex() {
                return mHorizontalPaginationHolder.getSelected() * SPAN_COUNT * mColumnCount;
            }

            private boolean isEmptyItem(int index) {
                return mTransformedWidgetTypes.get(index) == null;
            }

            private boolean isOutOfBounds(int index) {
                return index < 0 || index >= mTransformedWidgetTypes.size();
            }
        };
    }

    private void initializePageTypeIcon(View view) {
        ImageView pageLayoutIcon = view.findViewById(R.id.choose_widget_page_layout);
        if (pageLayoutIcon != null) {
            pageLayoutIcon.setImageResource(PageTypeToWidgetMapper
                    .getIconResource(mParentLayoutType, mParentWidgetIndex));
        }
    }

    private void initializeCloseButton(View view) {
        View closeButton = view.findViewById(R.id.choose_app_close);
        if (closeButton != null) {
            closeButton.setOnClickListener(this);
        }
    }

    private boolean isAddWidget() {
        return DefinedWidgetType.ADD_WIDGET.toString().equals(mParentWidgetName);
    }

    private boolean canListBeScrolled() {
        return mWidgetTypes.size() > getResources()
                .getInteger(R.integer.choose_widget_screen_item_count);
    }

    private void initRecyclerView(View view) {
        mRecyclerView = view.findViewById(R.id.choose_widget_list);
        mRecyclerView.setHasFixedSize(true);

        GridLayoutManager layoutManager = initGridLayoutManager(mIsVerticalScroll);
        mRecyclerView.setLayoutManager(layoutManager);
        mRecyclerView.addItemDecoration(mWidgetListDecorator.getItemDecoration());
    }

    private GridLayoutManager initGridLayoutManager(boolean isVertical) {
        if (isVertical) {
            return new GridLayoutManager(getContext(), mColumnCount);
        } else {
            return new GridLayoutManager(getContext(), SPAN_COUNT,
                    LinearLayoutManager.HORIZONTAL, false);
        }
    }

    private void initListScroll(View view) {
        if (mIsVerticalScroll) {
            initVerticalScroll(view);
        } else {
            initHorizontalScroll(view);
        }
    }

    private void initVerticalScroll(View view) {
        ChooseWidgetAdapter adapter = new ChooseWidgetAdapter(mOnChooseWidgetTypeListener,
                mOnItemClickListener, mWidgetTypes, mDisabledWidgetTypes,
                mWidgetListDecorator.getItemWidth(), mIteratorController);
        mRecyclerView.setAdapter(adapter);

        ArrowScrollView arrowScrollView = view.findViewById(R.id.scroll_bar_layout);
        arrowScrollView.init(mRecyclerView);
        arrowScrollView.setItemRVItemParams(
                getContext().getResources().getInteger(R.integer.choose_widget_screen_item_count),
                getContext().getResources().getDimensionPixelSize(
                        R.dimen.home_choose_widget_page_item_height),
                mWidgetListDecorator.getItemVerticalSpace());
        arrowScrollView.updateScrollVisibility(mCanListBeScrolled);
    }

    private void setInitialPosition() {
        if (mRecyclerView != null) {
            mRecyclerView.getLayoutManager().
                    smoothScrollToPosition(mRecyclerView, null, 0);
        }
    }

    private void initHorizontalScroll(View view) {
        mGridPagerSnapHelper = new GridPagerSnapHelper(mIsLeftToRight);
        mGridPagerSnapHelper.setRow(SPAN_COUNT).setColumn(mColumnCount);
        mGridPagerSnapHelper.attachToRecyclerView(mRecyclerView);

        mTransformedWidgetTypes = GridPagerUtils.transformAndFillEmptyData(
                new TwoRowDataTransform<>(mColumnCount), mWidgetTypes);

        ChooseWidgetAdapter adapter = new ChooseWidgetAdapter(mOnChooseWidgetTypeListener,
                mOnItemClickListener, mTransformedWidgetTypes, mDisabledWidgetTypes,
                mWidgetListDecorator.getItemWidth(), mIteratorController);
        mRecyclerView.setAdapter(adapter);

        mHorizontalPaginationHolder = new HorizontalPaginationHolder(view, pageCount());
        mHorizontalPaginationHolder.updatePaginationVisibility(canListBeScrolled());

        mHorizontalPaginationHolder.setPageIndicators();

        mRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                int position;
                position = ((GridLayoutManager) mRecyclerView.getLayoutManager())
                        .findFirstVisibleItemPosition();
                position = position / (SPAN_COUNT * mColumnCount);
                mHorizontalPaginationHolder.setSelected(position);
            }

            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
            }
        });
    }

    private void unsubscribeFromKnobService() {
        mKnobListener = null;
        if (mKnobServiceConnection != null) {
            mKnobServiceConnection.unsubscribe();
        }
    }

    private void subscribeOnKnobService() {
        if (mKnobServiceConnection != null && mKnobListener != null) {
            mKnobServiceConnection.subscribe(mKnobListener);
        }
    }

    private void initKnobListener() {
        mKnobListener = new KnobServiceConnection.KnobListener() {
            @Override
            public void onMoveRight() {
                if (mISMServiceConnection.isScreenVisible()) {
                    mIteratorController.moveRight();
                }
            }

            @Override
            public void onMoveLeft() {
                if (mISMServiceConnection.isScreenVisible()) {
                    mIteratorController.moveLeft();
                }
            }

            @Override
            public void onPressEnter() {
                if (mISMServiceConnection.isScreenVisible()) {
                    mIteratorController.pressEnter();
                }
            }
        };
    }

    private int pageCount() {
        if (mRecyclerView == null || mRecyclerView.getAdapter() == null) {
            return 0;
        }

        int allItemsCount = mRecyclerView.getAdapter().getItemCount();
        int itemsOnPageCount = SPAN_COUNT * mColumnCount;
        if (itemsOnPageCount <= 0) {
            return 0;
        }

        return allItemsCount % itemsOnPageCount == 0 ?
                (allItemsCount / itemsOnPageCount) : (allItemsCount / itemsOnPageCount + 1);
    }

    @Override
    public void onClick(View v) {
        GLog.v(TAG, "onClick: view = " + v);
        switch (v.getId()) {
            case R.id.choose_widget_back:
            case R.id.choose_app_close:
                dismiss();
                break;
            default:
                break;
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        mLauncherExternalInputManager.setBackExternalButtonCallback(() -> dismiss());
    }

    @Override
    public void onPause() {
        super.onPause();
        mLauncherExternalInputManager.setBackExternalButtonCallback(null);
    }

    @Override
    public void onDismiss(DialogInterface dialog) {
        super.onDismiss(dialog);
        unsubscribeFromKnobService();
        if (mIteratorController != null) {
            mIteratorController.unselectAndUnsubscribe();
            mIteratorController = null;
        }
        if (mOnChooseWidgetTypeListener != null) {
            mOnChooseWidgetTypeListener.onDismiss(this);
            mOnChooseWidgetTypeListener = null;
        }
    }

    @Override
    public void onDestroyView() {
        mDisposableContainer.dispose();
        super.onDestroyView();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mKnobServiceConnection != null) {
            mKnobServiceConnection.destroy();
            mKnobServiceConnection = null;
        }
        if (mISMServiceConnection != null) {
            mISMServiceConnection.destroy();
            mISMServiceConnection = null;
        }
    }

    public void setParams(Widget widget, PageLayoutType layoutType) {
        mParentWidgetName = widget.getType();
        mParentWidgetSize = widget.getWidgetSize();
        mParentWidgetIndex = widget.getWidgetIndex();
        mParentLayoutType = layoutType;
    }

    public void setOnChooseWidgetTypeListener(
            OnChooseWidgetTypeListener onChooseWidgetTypeListener) {
        mOnChooseWidgetTypeListener = onChooseWidgetTypeListener;
    }

    @Override
    protected void carInMotionUpdateUi(boolean isCarInMotion) {
        GLog.d(TAG, "carInMotionUpdateUi(); isCarInMotion = " + isCarInMotion);
        if (isCarInMotion) {
            if (getUserVisibleHint()) {
                GLog.d(TAG, "carInMotionUpdateUi(); show ddc");
                getNavigatorBridge().showDdcPopup(getContext().getApplicationContext());
            }
            getNavigatorBridge().closeAllDialogs();
        }
    }

    public interface OnChooseWidgetTypeListener {
        void onChooseWidgetType(WidgetType widgetType);

        void onDismiss(CommonDialogFragment commonDialogFragment);
    }

    public interface OnItemClickListener {
        void onItemClick();
    }
}
