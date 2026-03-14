/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.view.notificationlist;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Resources;
import android.database.ContentObserver;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProviders;
import android.text.TextUtils;
import android.text.format.DateUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.SystemUIApplication;
import com.android.systemui.service.navigationbar.utils.TaskNotificationProvider;
import com.android.systemui.service.navigationbar.utils.TaskNotificationProvider.TopPackageChangeListener;
import com.android.systemui.service.statusbar.Starter;
import com.android.systemui.service.statusbar.controller.ISMServiceConnection;
import com.android.systemui.service.statusbar.controller.ItemIteratorController;
import com.android.systemui.service.statusbar.controller.KnobServiceConnection;
import com.android.systemui.service.statusbar.data.group.ITimeStampItem;
import com.android.systemui.service.statusbar.data.group.NotifyProvider;
import com.android.systemui.service.statusbar.notification.ClearNotificationsConfirmationFragment;
import com.android.systemui.service.statusbar.notification.MeaaNotification;
import com.android.systemui.service.statusbar.notification.MeaaNotificationClickListener;
import com.android.systemui.service.statusbar.notification.MeaaNotificationDialog;
import com.android.systemui.service.statusbar.notification.MeaaNotificationListener;
import com.android.systemui.service.statusbar.notification.MeaaNotificationManager;
import com.android.systemui.service.statusbar.notification.NotificationMenuDialogListener;
import com.android.systemui.service.statusbar.notification.decoration.RecyclerItemTouchHelper;
import com.android.systemui.service.statusbar.utils.Utils;
import com.android.systemui.service.statusbar.view.NotificationsRecyclerView;
import com.android.systemui.service.statusbar.view.OutsideAreaFrameLayout;
import com.android.systemui.service.statusbar.view.notificationlist.viewparts.scrollview.NotificationScrollViewPart;
import com.android.systemui.service.statusbar.view.utils.AudioManager;
import com.android.systemui.util.NotificationChannels;
import com.android.systemui.util.leak.LeakDetector;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.utils.VehiclePowerServiceManagerHelper;
import com.mitsubishielectric.ahu.hmi.common.utils.VehiclePowerServiceManagerHelper.VehiclePowerServiceListener;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import static com.android.systemui.service.statusbar.Constants.DISPLAY_TYPE_10_1_INCH_LAND;
import static com.android.systemui.service.statusbar.Constants.DISPLAY_TYPE_10_1_INCH_PORT;
import static com.android.systemui.service.statusbar.Constants.DISPLAY_TYPE_8_4_INCH;
import static com.android.systemui.service.statusbar.Constants.DISPLAY_TYPE_7_INCH;
import static com.android.systemui.service.statusbar.notification.NotificationPopupManager.ACTION_POPUP_CLOSE;
import static com.mitsubishielectric.ahu.hmi.common.utils.VehiclePowerServiceManagerHelper.VehiclePowerServiceState.VPM_ON_APP_STOP;
import static com.mitsubishielectric.ahu.hmi.support.apps.ApplicationSupport.STARTED_FROM_APP_DRAWER;
import static com.android.systemui.service.statusbar.view.notificationlist.EssentialConstants.ACTION_UNDO_CLEAR_NOTIFICATION;
import static com.android.systemui.service.statusbar.view.notificationlist.EssentialConstants.ACTION_UNDO_CLEAR_NOTIFICATIONS;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com)
 */
public class MeaaNotificationActivity extends FragmentActivity implements MeaaNotificationClickListener, View.OnClickListener, MeaaNotificationListener, RecyclerItemTouchHelper.OnSwipedListener {
    public static final String EXTRA_SELECT_NOTIFICATION_SETTINGS_TAB = "extra_select_trip_or_settings_shortcut";
    public static final String EMPTY_FIELD = " ";
    private static final String TAG = MeaaNotificationActivity.class.getSimpleName();
    private static final String SETTINGS_PACKAGE_NAME = "com.mitsubishielectric.ahu.app.vehicle";
    private static final int NOTIFICATION_SETTINGS_TAB_NUMBER = 6;
    static final String NOTIFICATION_SHUTDOWN_EXTRA_KEY = "com.android.systemui" +
            ".NOTIFICATION_SHUTDOWN_EXTRA_KEY";

    private static final String mNotificationChannelId = "SYS";
    private static final String SEPARATOR = " ";
    private NotificationsRecyclerView mNotificationsView;

    private String mDateFormatDigitsPartString;
    private String mDateFormatDayOfWeekString;
    private static final String DEFAULT_FORMAT_24_HOUR = "H:mm";
    private static final String DEFAULT_FORMAT_12_HOUR = "h:mm a";

    private MeaaNotificationAdapter mNotificationAdapter;
    private MeaaNotificationManager mNotificationManager;
    private TextView mDateView;
    private TextView mReminderTextView;
    private Button mClearAllButton;
    private Button mNotificationSettingsButton;
    private UndoDeletionPopupHelper mUndoPopupHelper;
    private BroadcastReceiver mUndoClearNotificationsReceiver;
    private List<MeaaNotification> mSavedNotifications;
    private OutsideAreaFrameLayout mRootView;

    private NotifyProvider mUpdateProvider;
    private NotificationScrollViewPart mViewPart = new NotificationScrollViewPart();
    private BroadcastReceiver mTimeChangedReceiver;
    private DateFormat mDateFormatNotificationItem;
    private boolean mIs24timeFormat;
    private boolean mIsReceiverRegistered;
    private FormatChangeObserver mFormatChangeObserver;
    private MeaaNotificationDialog mMenuDialog;
    private ConfigurationChangedViewModel mConfigurationChangedViewModel;
    private KnobServiceConnection mKnobServiceConnection;
    private ItemIteratorController mIteratorController;
    private KnobServiceConnection.KnobListener mKnobListener;
    private ISMServiceConnection mISMServiceConnection;
    private TopPackageChangeListener mTopPackageChangeListener = (topPackage, topActivity) -> {
        if (!getPackageName().equals(topPackage)) {
            mNotificationsView.setScrollBlockable(false);
            mViewPart.updateScrollViewState();
            mNotificationsView.smoothScrollToPosition(0);
        } else {
            mNotificationsView.setScrollBlockable(true);
            mViewPart.updateScrollViewState();
        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        GLog.d(TAG, "onCreate");
        mRootView = (OutsideAreaFrameLayout) LayoutInflater.from(this).inflate(R.layout.notification_layout, null);
        mDateFormatDigitsPartString = getString(R.string.notification_title_date_format_pattern_digits_part);
        mDateFormatDayOfWeekString = getString(R.string.notification_title_date_format_pattern_day_of_week_part);
        NotificationActivityToggle starter = SysUiServiceProvider
                .getComponent(this, NotificationActivityToggle.class);
        if (starter != null) {
            starter.setNotificationActivityLifecycle(getLifecycle());
        }

        // In Android 10 an Activity's lifecycle callback sequence has been changed when an overlay is
        // applied. Before that, whenever an overlay was applied a background activity was not recreated
        // until it became foreground. As soon as it became visible the callback sequence was
        // onPause() -> onStop() -> onDestroy() -> onCreate() -> onStart() -> onResume().

        // In Android 10 even if an Activity is background it is recreated with the callback sequence:
        // onDestroy()  -> onCreate() ->  onStart() -> onResume() -> onPause() -> onStop().

        // Since we update a notification icon state in MeaaNotificationActivity in its onPause() and
        // onResume() callbacks we observe some side effects when an overlay is applied.
        // The solution is not to update a notification icon when an overlay is changed by using ViewModel.
        mConfigurationChangedViewModel = ViewModelProviders.of(this).get(ConfigurationChangedViewModel.class);
        setContentView(mRootView);
        init();
        registerTimeChangedReceiver();
        registerFormatChangeObserver();
        subscribeTopPackageChanged(getApplicationContext());
        VehiclePowerServiceManagerHelper.getInstance()
                .subscribeVehiclePowerService(mVehiclePowerServiceListener);
        mRootView.getRootView().setOnApplyWindowInsetsListener((v, insets) -> insets.replaceSystemWindowInsets(
                0, 0, 0, 0));

        View contentView = findViewById(R.id.content_container);
        contentView.setOnApplyWindowInsetsListener((v, insets) -> {
            final FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) v.getLayoutParams();
            layoutParams.setMargins(insets.getStableInsetLeft(),
                    insets.getStableInsetTop(),
                    insets.getStableInsetRight(),
                    insets.getStableInsetBottom());
            v.setLayoutParams(layoutParams);
            return insets.consumeStableInsets();
        });
    }

    private void subscribeTopPackageChanged(Context context) {
        SystemUIApplication systemUIApplication =
                (SystemUIApplication) context.getApplicationContext();
        TaskNotificationProvider taskNotificationProvider =
                systemUIApplication.getComponent(TaskNotificationProvider.class);
        taskNotificationProvider.subscribeTopPackageChange(mTopPackageChangeListener);
    }

    @Override
    protected void onResume() {
        super.onResume();
        GLog.d(TAG, "onResume");
        updateDate();
        mViewPart.getLifecycleListener().onResume();

        if (mNotificationManager.hasNotifications()) {
            mNotificationAdapter.updateDataSet(mNotificationManager.getAllNotifications());
        }

        initKnobListener();
        subscribeOnKnobService();
    }

    @Override
    protected void onPause() {
        super.onPause();
        GLog.d(TAG, "onPause");
        unsubscribeFromKnobService();

        if (mMenuDialog != null) {
            mMenuDialog.dismiss();
        }

        mViewPart.getLifecycleListener().onPause();
    }

    @Override
    protected void onStart() {
        super.onStart();
        GLog.d(TAG, "onStart");
    }


    private void init() {
        mDateView = findViewById(R.id.notifications_title);
        mReminderTextView = findViewById(R.id.notification_list_reminder);
        mClearAllButton = findViewById(R.id.notification_clear_all_button);
        mClearAllButton.setOnClickListener(this);
        mNotificationSettingsButton = findViewById(R.id.notification_settings_button);
        mNotificationSettingsButton.setOnClickListener(this);
        DateFormat dateFormat = new SimpleDateFormat(mDateFormatDigitsPartString, getCurrentLocale(getApplicationContext()));

        mNotificationAdapter = new MeaaNotificationAdapter(this);
        mNotificationAdapter.setDateFormat(dateFormat);
        mNotificationAdapter.setNotificationListener(this);

        mNotificationAdapter.registerAdapterDataObserver(new RecyclerView.AdapterDataObserver() {
            @Override
            public void onChanged() {
                super.onChanged();
                handlerVisibilityReminderAndButtons();
            }

            @Override
            public void onItemRangeChanged(int positionStart, int itemCount) {
                super.onItemRangeChanged(positionStart, itemCount);
                handlerVisibilityReminderAndButtons();
            }

            @Override
            public void onItemRangeRemoved(int positionStart, int itemCount) {
                super.onItemRangeRemoved(positionStart, itemCount);
                handlerVisibilityReminderAndButtons();
            }

            @Override
            public void onItemRangeInserted(int positionStart, int itemCount) {
                super.onItemRangeInserted(positionStart, itemCount);
                handlerVisibilityReminderAndButtons();
            }
        });

        mNotificationsView = findViewById(R.id.notifications_list);
        mNotificationsView.setAdapter(mNotificationAdapter);
        mNotificationsView.setScrollBlockable(true);

        mNotificationManager = MeaaNotificationManager.getInstance();
        mNotificationManager.addListener(this);
        if (mNotificationManager.hasNotifications()) {
            mNotificationAdapter.updateDataSet(mNotificationManager.getAllNotifications());
        }

        mUndoPopupHelper = new UndoDeletionPopupHelper(getApplicationContext());

        RecyclerItemTouchHelper itemTouchHelperCallback = new RecyclerItemTouchHelper();
        itemTouchHelperCallback.setOnSwipedListener(this);
        new ItemTouchHelper(itemTouchHelperCallback).attachToRecyclerView(mNotificationsView);

        mUndoClearNotificationsReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                final String action = intent.getAction();

                if (action != null) {
                    switch (action) {
                        case ACTION_UNDO_CLEAR_NOTIFICATIONS:
                        case ACTION_UNDO_CLEAR_NOTIFICATION:
                            restoreNotifications(intent);
                            break;
                        case ACTION_POPUP_CLOSE:
                            mUndoPopupHelper.closePopup(intent);
                            break;

                    }
                }
            }
        };

        registerUndoNotificationReceiver();

        initUpdater();
        initializeViewParts();
        updateDateFormat();
        mISMServiceConnection = new ISMServiceConnection(getApplicationContext());
        initKnobController();
    }

    private void registerUndoNotificationReceiver() {
        if (!mIsReceiverRegistered) {
            mIsReceiverRegistered = true;
            GLog.d(TAG, "RegisterUndoNotificationReceiver and mIsReceiverRegistered = " + mIsReceiverRegistered);
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction(ACTION_UNDO_CLEAR_NOTIFICATIONS);
            intentFilter.addAction(ACTION_UNDO_CLEAR_NOTIFICATION);
            registerReceiver(mUndoClearNotificationsReceiver,
                    intentFilter);
        } else {
            GLog.d(TAG, "mUndoClearNotificationsReceiver already registered  ");
        }
    }

    private void unregisterUndoNotificationReceiver() {
        if (mIsReceiverRegistered) {
            GLog.d(TAG, "unregisterUndoNotificationReceiver ");
            unregisterReceiver(mUndoClearNotificationsReceiver);
            mIsReceiverRegistered = false;
        } else {
            GLog.d(TAG, "mUndoClearNotificationsReceiver not yet registered ");
        }
    }

    private Locale getCurrentLocale(Context context) {
        Locale locale = Locale.ENGLISH;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            locale = context.getResources().getConfiguration().getLocales().get(0);
        } else {
            //noinspection deprecation
            locale = context.getResources().getConfiguration().locale;
        }
        if (locale.getLanguage().equals("ar")) {
            locale = Locale.ENGLISH;
        }
        GLog.d(TAG, "locale=" + locale.getLanguage());
        return locale;
    }

    private void registerTimeChangedReceiver() {
        mTimeChangedReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                GLog.d(TAG, "TimeChangedReceive: " + intent);
                updateDateFormat();
            }
        };
        IntentFilter timeSetFilter = new IntentFilter(Intent.ACTION_TIME_CHANGED);
        timeSetFilter.addAction(Intent.ACTION_LOCALE_CHANGED);
        registerReceiver(mTimeChangedReceiver, timeSetFilter);
    }

    private void registerFormatChangeObserver() {
        if (mFormatChangeObserver == null) {
            Handler handler = mRootView.getHandler();
            mFormatChangeObserver = new FormatChangeObserver(handler);
            final ContentResolver resolver = getContentResolver();
            Uri uri = Settings.System.getUriFor(Settings.System.TIME_12_24);
            resolver.registerContentObserver(uri, true, mFormatChangeObserver);
        }
    }

    private void unregisterObserver(ContentObserver observer) {
        if (observer != null) {
            final ContentResolver resolver = getContentResolver();
            resolver.unregisterContentObserver(observer);
        }
    }

    private void updateDateFormat() {
        boolean is24timeFormat = android.text.format.DateFormat.is24HourFormat(this);
        if (mDateFormatNotificationItem != null && mIs24timeFormat == is24timeFormat) {
            return;
        }
        mIs24timeFormat = is24timeFormat;
        String pattern = mIs24timeFormat ? DEFAULT_FORMAT_24_HOUR : DEFAULT_FORMAT_12_HOUR;
        mDateFormatNotificationItem = new SimpleDateFormat(pattern, Locale.ENGLISH);
        if (mNotificationAdapter != null && mRootView != null) {
            mRootView.post(() -> mNotificationAdapter.
                    updateItemDateFormat(mDateFormatNotificationItem));
        }
    }

    private void initializeViewParts() {
        GLog.d(TAG, "initializeViewParts() called");
        mViewPart.initialize(mRootView);
    }

    private void initUpdater() {
        long delay = DateUtils.DAY_IN_MILLIS;
        long currentTimeMillis = System.currentTimeMillis();

        long initialDelay = delay - (currentTimeMillis % delay);
        GLog.d(TAG, "initUpdater: current " + Utils.convertedTime(currentTimeMillis));
        GLog.d(TAG, "initUpdater: initialDelay " + Utils.convertedTime(initialDelay));
        mUpdateProvider = new NotifyProvider(initialDelay, delay, new NotifyProvider.NotifyListener() {
            @Override
            public void onUpdate() {
                mNotificationAdapter.onNewDay();
            }
        });
    }

    private void initKnobController() {
        if (mKnobServiceConnection == null) {
            ItemIteratorController.SelectableItemsIterator itemsIterator =
                    new ItemIteratorController.SelectableItemsIterator() {
                        @Override
                        public int getNextIndex(int currentIndex) {
                            if (checkAndShowCarInMotion()) {
                                return currentIndex;
                            }
                            if (isOutOfBounds(currentIndex)) {
                                currentIndex = ItemIteratorController.UNDEFINED;
                            }

                            int newIndex = currentIndex + 1;
                            if (isOutOfBounds(currentIndex)) {
                                newIndex = 0;
                            }
                            while (!isValid(newIndex)) {
                                newIndex++;
                                if (!isValid(newIndex)) {
                                    return currentIndex;
                                }
                            }
                            return newIndex;
                        }

                        @Override
                        public int getPreviousIndex(int currentIndex) {
                            if (checkAndShowCarInMotion()) {
                                return currentIndex;
                            }
                            if (isOutOfBounds(currentIndex)) {
                                // Return first valid index if currentIndex is invalid
                                return getNextIndex(currentIndex);
                            }

                            int newIndex = currentIndex - 1;
                            while (!isValid(newIndex)) {
                                newIndex--;
                                if (isOutOfBounds(newIndex)) {
                                    return currentIndex;
                                }
                            }
                            return newIndex;
                        }

                        private boolean isValid(int index) {
                            return mNotificationAdapter != null &&
                                    mNotificationAdapter.get(index) != null &&
                                    mNotificationAdapter.get(index).getType() != ITimeStampItem.HEADER;
                        }

                        private boolean isOutOfBounds(int index) {
                            return index < 0 || index >= mNotificationAdapter.getItemCount();
                        }

                        private boolean checkAndShowCarInMotion() {
                            boolean isBlockedByCarInMotion = mNotificationsView != null &&
                                    mNotificationsView.isScrollBlockedByCarInMotion();
                            if (isBlockedByCarInMotion) {
                                mNotificationsView.showDriverDistractionPopup();
                            }
                            return isBlockedByCarInMotion;
                        }
                    };
            mIteratorController = new ItemIteratorController(mRootView, mNotificationsView,
                    itemsIterator, false);
            mNotificationAdapter.setItemIteratorController(mIteratorController);
            mKnobServiceConnection = KnobServiceConnection.getInstance();
            subscribeOnKnobService();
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

            @Override
            public void onReleaseEnter() {
                if (mISMServiceConnection.isScreenVisible()) {
                    mIteratorController.releaseEnter();
                }
            }
        };
    }

    private void restoreNotifications(@NonNull Intent intent) {
        GLog.d(TAG, "restoreNotifications: " + mSavedNotifications);
        GLog.d(TAG, "mSavedTempNotifications : " + mConfigurationChangedViewModel.mSavedTempNotifications);
        if (mSavedNotifications == null) {
            mSavedNotifications = mConfigurationChangedViewModel.mSavedTempNotifications;
            mConfigurationChangedViewModel.mSavedTempNotifications = null;
        }
        mNotificationManager.handleNotificationPosted(mSavedNotifications);
        mUndoPopupHelper.closePopup(intent);
        if (mIteratorController != null) {
            mIteratorController.unSelectAndUnsubscribe();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        GLog.d(TAG, "onStop");
        mUpdateProvider.stop();
        // Reset state
        mConfigurationChangedViewModel.mIsConfigurationChanged = false;
    }

    @Override
    protected void onDestroy() {
        GLog.d(TAG, "onDestroy");
        Dependency.get(LeakDetector.class).trackGarbage(this);
        Dependency.get(LeakDetector.class).trackGarbage(mNotificationAdapter);
        super.onDestroy();
        mNotificationManager.removeListener(this);
        unregisterUndoNotificationReceiver();
        unregisterReceiver(mTimeChangedReceiver);
        unregisterObserver(mFormatChangeObserver);
        VehiclePowerServiceManagerHelper.getInstance()
                .unsubscribeVehiclePowerService(mVehiclePowerServiceListener);

        mViewPart.destroy();
        mConfigurationChangedViewModel.mIsConfigurationChanged = isChangingConfigurations();

        if (mKnobServiceConnection != null) {
            mKnobServiceConnection = null;
        }

        if (mISMServiceConnection != null) {
            mISMServiceConnection.destroy();
            mISMServiceConnection = null;
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        GLog.d(TAG, "onNewIntent");
        if(intent.getBooleanExtra(STARTED_FROM_APP_DRAWER, false)) {
            GLog.d(TAG, "becomes foreground on click from AppDrawer");
            setIntent(intent);
            super.onNewIntent(intent);
        } else {
            boolean shouldShutdown = intent.getBooleanExtra(NOTIFICATION_SHUTDOWN_EXTRA_KEY, false);
            if (shouldShutdown) {
                GLog.d(TAG, "finishing on second tap from StatusBar");
                finish();
                overridePendingTransition(R.anim.activity_close_enter, R.anim.activity_close_exit);
            }
        }
        // Reset state
        mConfigurationChangedViewModel.mIsConfigurationChanged = false;
    }

    private void updateDate() {
        Date date = new Date();
        DateFormat digitsDateFormat = new SimpleDateFormat(mDateFormatDigitsPartString, getCurrentLocale(getApplicationContext()));
        DateFormat dayOfWeekDateFormat = new SimpleDateFormat(mDateFormatDayOfWeekString, Locale.getDefault());
        String dateString = String.format("%s %s", dayOfWeekDateFormat.format(date),digitsDateFormat.format(date));
        String prefix = getResources().getString(hmi.common.resources.R.string.date_prefix_today);
        String currentDate = prefix.concat(SEPARATOR + dateString);
        mDateView.setText(currentDate);
    }

    @Override
    public void onItemClick(MeaaNotification notification) {
        try {
            PendingIntent pi = notification.getPendingIntent();
            if (pi != null) {
                pi.send();
            }
        } catch (PendingIntent.CanceledException e) {
            GLog.w(TAG, "sent pending intent failed...", e);
        }
    }

    @Override
    public void onActionItemClick(MeaaNotification notification, Rect rect) {
        GLog.i(TAG, "onMenuItemClick: " + notification);

        if (MeaaNotificationManager.getInstance().isSupportUpdateSettings(notification)) {
            showMenuDialog(notification, rect);
        } else {
            removeNotification(notification);
        }
    }

    private void showMenuDialog(MeaaNotification notification, Rect rect) {
        mMenuDialog = new MeaaNotificationDialog(this, notification);

        final Resources resources = getApplicationContext().getResources();
        Point displaySize = new Point();
        getWindowManager().getDefaultDisplay().getRealSize(displaySize);
        String displayType = resources.getString(R.string.display_type);
        int rightOffset = displaySize.x - rect.right;
        final int offsetY =  resources.getDimensionPixelSize(R.dimen.
                notification_menu_dialog_offsetY);

        int topOffset = (int) (rect.top - rect.height() * 0.5f) + offsetY;

        if (displayType.equals(DISPLAY_TYPE_8_4_INCH) || displayType.equals(DISPLAY_TYPE_7_INCH)) {
            rightOffset = resources.getDimensionPixelSize(R.dimen.notification_menu_dialog_offsetX);
        }

        Window window = mMenuDialog.getWindow();
        WindowManager.LayoutParams wlp = window.getAttributes();

        boolean isLayoutRTL = resources.getConfiguration().getLayoutDirection()
                == View.LAYOUT_DIRECTION_RTL;
        wlp.gravity = isLayoutRTL ? (Gravity.TOP | Gravity.LEFT) : (Gravity.TOP | Gravity.RIGHT);

        wlp.x = rightOffset;
        wlp.y = topOffset;
        window.setAttributes(wlp);

        mMenuDialog.setOnDismissListener(dialog -> {
            if (mNotificationManager.hasNotifications()) {
                mNotificationAdapter.updateDataSet(mNotificationManager.getAllNotifications());
            }
        });

        mMenuDialog.setMenuDialogListener(new NotificationMenuDialogListener() {
            @Override
            public void onDeleteClick(MeaaNotification notification) {
                removeNotification(notification);
            }

            @Override
            public void onIgnoreClick(MeaaNotification notification) {
                GLog.d(TAG, "onIgnoreClick: " + notification);
                mSavedNotifications = mNotificationManager.getAllNotifications();
                mConfigurationChangedViewModel.mSavedTempNotifications = mSavedNotifications;
                mNotificationManager.removeAllNotificationsByChannelId(notification.getChannelId());
                MeaaNotificationManager.getInstance().updateNotificationSettings(notification);

                showIgnoreNotification();
            }
        });
        mMenuDialog.show();
    }


    private void handlerVisibilityReminderAndButtons() {
        boolean isNotificationListEmpty = mNotificationAdapter.getItemCount() == 0;
        mClearAllButton.setEnabled(!isNotificationListEmpty);
        if (mReminderTextView != null) {
            mReminderTextView.setVisibility(isNotificationListEmpty ? View.VISIBLE : View.GONE);
        }
    }

    private void showIgnoreNotification() {
        final String title = getResources().getString(hmi.common.resources.R.string.notification_ignore_popup);
        showNotification(getApplicationContext(), NotificationChannels.GENERAL, title);
    }

    private void showNotification(Context context, String channelName,
                                  String notificationTitle) {

        NotificationChannel channel = new NotificationChannel(mNotificationChannelId, channelName,
                NotificationManager.IMPORTANCE_HIGH);

        int popupNoLongerSeeNotificationDurationSec = getResources().getInteger(R.integer.notification_no_longer_see_it_duration_sec);

        Bitmap icon = getBitmapFromVectorDrawable(context,
                hmi.common.resources.R.drawable.ic_popup_notification_notification);

        final Bundle bundle = new Bundle();
        bundle.putBoolean(StatusBarSupport.EXTRA_NOTIFICATION_NO_HISTORY, true);
        bundle.putInt(StatusBarSupport.EXTRA_NOTIFICATION_DURATION_IN_SECONDS, popupNoLongerSeeNotificationDurationSec);

        String notificationText = EMPTY_FIELD;
        String displayType = getString(R.string.display_type);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context,
                mNotificationChannelId)
                .setSmallIcon(R.mipmap.ic_daydreams)
                .setLargeIcon(icon)
                .setAutoCancel(true)
                .addExtras(bundle)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        if (displayType.equals(DISPLAY_TYPE_8_4_INCH) || displayType.equals(DISPLAY_TYPE_10_1_INCH_LAND)) {
            notificationText = notificationTitle;
            notificationTitle = EMPTY_FIELD;
            builder.setContentTitle(notificationText);
            builder.setContentText(notificationTitle);
        } else {
            builder.setContentTitle(notificationTitle);
            builder.setContentText(notificationText);
        }

        NotificationManager notificationManager =
                context.getSystemService(NotificationManager.class);
        if (notificationManager != null) {
            notificationManager.createNotificationChannel(channel);
            notificationManager.notify(Long.hashCode(System.currentTimeMillis()),
                    builder.build());
        }
    }

    private Bitmap getBitmapFromVectorDrawable(Context context, int drawableId) {
        Drawable drawable = ContextCompat.getDrawable(context, drawableId);
        Bitmap bitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(),
                drawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        return bitmap;
    }

    private void removeNotification(MeaaNotification notification) {
        GLog.d(TAG, "removeNotification: " + notification);
        mSavedNotifications = mNotificationManager.getAllNotifications();
        mConfigurationChangedViewModel.mSavedTempNotifications = mSavedNotifications;
        mNotificationManager.removeNotification(notification);

        final String title = getResources().getString(hmi.common.resources.R.string.notification_deleted_popup);
        // empty quotes should be replaced with the text of removing of a single notification
        mUndoPopupHelper.showUndoDeletionNotificationPopUp(title, ACTION_UNDO_CLEAR_NOTIFICATION);
        if (mIteratorController != null) {
            mIteratorController.unSelectAndUnsubscribe();
        }
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.notification_clear_all_button:
                showClearNotificationsConfirmationView();
                break;
            case R.id.notification_settings_button:
                openNotificationSettings();
                break;
        }
    }

    private void showClearNotificationsConfirmationView() {
        String displayType = getResources().getString(R.string.display_type);
        boolean showAsDialog = TextUtils.equals(displayType, DISPLAY_TYPE_10_1_INCH_PORT);

        ClearNotificationsConfirmationFragment clearNotificationsConfirmationFragment =
                ClearNotificationsConfirmationFragment.newInstance(showAsDialog);
        if (showAsDialog) {
            clearNotificationsConfirmationFragment.show(getFragmentManager(),
                    ClearNotificationsConfirmationFragment.class.getCanonicalName());
        } else {
            getFragmentManager()
                    .beginTransaction()
                    .add(R.id.content_container, clearNotificationsConfirmationFragment)
                    .addToBackStack(null)
                    .commit();
        }
        clearNotificationsConfirmationFragment.setOnConfirmListener(() -> {
            mSavedNotifications = mNotificationManager.getAllNotifications();
            mConfigurationChangedViewModel.mSavedTempNotifications = mSavedNotifications;
            removeAllNotifications();


            String title = getResources().getString(hmi.common.resources.R.string
                    .notification_clear_all_label);
            String text = getResources().getString(hmi.common.resources.R.string
                    .status_bar_clear_all_notification_content);
            mUndoPopupHelper.showUndoDeletionNotificationPopUp(text, ACTION_UNDO_CLEAR_NOTIFICATIONS);
        });
    }

    private void removeAllNotifications() {
        mNotificationAdapter.removeAll();
        mNotificationManager.removeUserNotifications();
    }

    private void openNotificationSettings() {
        final Intent launchSettingsIntent = getPackageManager().getLaunchIntentForPackage(SETTINGS_PACKAGE_NAME);
        if (launchSettingsIntent != null) {
            launchSettingsIntent.putExtra(EXTRA_SELECT_NOTIFICATION_SETTINGS_TAB, NOTIFICATION_SETTINGS_TAB_NUMBER);
            Starter.getInstance().startActivity(getApplicationContext(), launchSettingsIntent);
        } else {
            GLog.w(TAG, "Launch intent for package " + SETTINGS_PACKAGE_NAME + " is NULL");
        }
    }

    @Override
    public void onNotificationPosted(@NonNull MeaaNotification meaaNotification) {
        mNotificationAdapter.updateDataSet(mNotificationManager.getAllNotifications());
    }

    @Override
    public void onNotificationRemoved(@NonNull MeaaNotification meaaNotification) {
        mNotificationAdapter.remove(meaaNotification);
        if (mMenuDialog != null) {
            mMenuDialog.dismiss();
        }
    }

    @Override
    public void onNotificationUpdated(@NonNull MeaaNotification meaaNotification) {
        mNotificationAdapter.remove(meaaNotification);
        onNotificationPosted(meaaNotification);
    }

    @Override
    public void onNotificationChanges() {
        mNotificationAdapter.notifyDataSetChanged();
    }

    @Override
    public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
        removeNotification(mNotificationAdapter.get(viewHolder.getAdapterPosition()));
    }

    @Override
    public boolean availableSwipe(RecyclerView.ViewHolder viewHolder) {
        final int position = mNotificationsView.getLayoutManager().getPosition(viewHolder.itemView);
        return mNotificationAdapter.getItemViewType(position) == ITimeStampItem.CHILD;
    }

    private void unsubscribeFromKnobService() {
        if (mIteratorController != null) {
            mIteratorController.unSelectAndUnsubscribe();
        }

        if (mKnobServiceConnection != null) {
            mKnobServiceConnection.unsubscribe(mKnobListener);
        }
        mKnobListener = null;
    }

    private void subscribeOnKnobService() {
        if (mKnobServiceConnection != null && mKnobListener != null) {
            mKnobServiceConnection.subscribe(mKnobListener);
        }
    }

    private class FormatChangeObserver extends ContentObserver {

        public FormatChangeObserver(Handler handler) {
            super(handler);
        }

        @Override
        public void onChange(boolean selfChange) {
            updateDateFormat();
        }

        @Override
        public void onChange(boolean selfChange, Uri uri) {
            updateDateFormat();
        }
    }

    public static class ConfigurationChangedViewModel extends ViewModel {
        private boolean mIsConfigurationChanged;
        private List<MeaaNotification> mSavedTempNotifications;
    }

    private final VehiclePowerServiceListener mVehiclePowerServiceListener = state -> {
        if (state == VPM_ON_APP_STOP) {
            GLog.d(TAG, "mVehiclePowerServiceListener: " + state);
            finish();
        }
    };
}
