/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.common.fragment;

import android.content.Context;
import android.content.Intent;
import android.content.IntentSender;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;

import androidx.annotation.CallSuper;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentController;
import androidx.fragment.app.FragmentHostCallback;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.LifecycleRegistry;

import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MeaaFragmentActivity extends FragmentActivity {
    private static final String TAG = MeaaFragmentActivity.class.getSimpleName();
    private final Map<String, Context> mPackageContexts = new ConcurrentHashMap<>();

    FragmentController mFragmentController;
    LifecycleRegistry mFragmentLifecycleRegistry;
    boolean mCreated;
    boolean mResumed;
    boolean mStopped = true;

    public Context getPackageContext(String packageName) {
        return mPackageContexts.get(packageName);
    }

    public void putPackageContext(String fragmentName, Context context) {
        mPackageContexts.put(fragmentName, context);
    }

    @Override
    public ClassLoader getClassLoader() {
        ClassLoader cl = MeaaClassLoader.getClassLoader();
        if (cl == null) {
            cl = getApplicationContext().getClassLoader();
        }
        if (cl == null) {
            cl = super.getClassLoader();
        }
        return cl;
    }

/*
    public MeaaFragmentActivity() {
        super();
        Field mFragmentsField = MeaaClassLoader.findFieldExact(this, "mFragments", "FragmentActivity");
        Field mHandlerField = MeaaClassLoader.findFieldExact(this, "mHandler", "FragmentActivity");
        MeaaHostCallbacks callbacks = new MeaaHostCallbacks((Handler)MeaaClassLoader.getField(mHandlerField, this));
        mFragmentController = FragmentController.createController(callbacks);
        mFragmentLifecycleRegistry = new LifecycleRegistry(callbacks);
        MeaaClassLoader.setField(mFragmentsField, this, mFragmentController);
    }

    @Override
    public final FragmentManager getSupportFragmentManager() {
        return mFragmentController.getSupportFragmentManager();
    }

    public class MeaaHostCallbacks extends
            FragmentHostCallback<FragmentActivity> implements LifecycleOwner {

        public MeaaHostCallbacks(Handler handler) {
            super(MeaaFragmentActivity.this, handler, 0);
            Field mActivityField = MeaaClassLoader.findField(this.getClass().getSuperclass(), "mActivity");
            MeaaClassLoader.setField(mActivityField, this, MeaaFragmentActivity.this);
        }

        @Override
        public Lifecycle getLifecycle() {
            return mFragmentLifecycleRegistry;
        }

        @Override
        public void onDump(String prefix, FileDescriptor fd, PrintWriter writer, String[] args) {
            MeaaFragmentActivity.this.dump(prefix, fd, writer, args);
        }

        @Override
        public boolean onShouldSaveFragmentState(Fragment fragment) {
            return !isFinishing();
        }

        @Override
        public LayoutInflater onGetLayoutInflater() {
            return MeaaFragmentActivity.this.getLayoutInflater().cloneInContext(MeaaFragmentActivity.this);
        }

        @Override
        public FragmentActivity onGetHost() {
            return MeaaFragmentActivity.this;
        }

        @Override
        public void onSupportInvalidateOptionsMenu() {
            MeaaFragmentActivity.this.invalidateOptionsMenu();
        }

        @Override
        public void onStartActivityFromFragment(Fragment fragment, Intent intent, int requestCode) {
            MeaaFragmentActivity.this.startActivityFromFragment(fragment, intent, requestCode);
        }

        @Override
        public void onStartActivityFromFragment(
                Fragment fragment, Intent intent, int requestCode, @Nullable Bundle options) {
            MeaaFragmentActivity.this.startActivityFromFragment(fragment, intent, requestCode, options);
        }

        @Override
        public void onStartIntentSenderFromFragment(Fragment fragment, IntentSender intent,
                                                    int requestCode, @Nullable Intent fillInIntent, int flagsMask, int flagsValues,
                                                    int extraFlags, Bundle options) throws IntentSender.SendIntentException {
            MeaaFragmentActivity.this.startIntentSenderFromFragment(fragment, intent, requestCode,
                    fillInIntent, flagsMask, flagsValues, extraFlags, options);
        }

        @Override
        public boolean onShouldShowRequestPermissionRationale(@NonNull String permission) {
            return ActivityCompat.shouldShowRequestPermissionRationale(
                    MeaaFragmentActivity.this, permission);
        }

        @Override
        public boolean onHasWindowAnimations() {
            return getWindow() != null;
        }

        @Override
        public int onGetWindowAnimations() {
            final Window w = getWindow();
            return (w == null) ? 0 : w.getAttributes().windowAnimations;
        }

        @Nullable
        @Override
        public View onFindViewById(int id) {
            return MeaaFragmentActivity.this.findViewById(id);
        }

        @Override
        public boolean onHasView() {
            final Window w = getWindow();
            return (w != null && w.peekDecorView() != null);
        }
    }

    protected void onStartController() {
        if (!mCreated) {
            mCreated = true;
            try {
                mFragmentController.dispatchActivityCreated();
            } catch (Exception e) {
                Log.e(TAG, e.getMessage(), e);
            }
        }

        noteStateNotSavedController();
        execPendingActionsController();

        try {
            mFragmentLifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START);
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }

        try {
            mFragmentController.dispatchStart();
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
    }

    @Override
    protected void onStart() {
        try {
            super.onStart();
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }

        mStopped = false;
        onStartController();
    }

    public void execPendingActionsController() {
        try {
            mFragmentController.execPendingActions();
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
    }

    public void noteStateNotSavedController() {
        try {
            mFragmentController.noteStateNotSaved();
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
    }

    @Override
    public void onStateNotSaved() {
        try {
            super.onStateNotSaved();
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
        noteStateNotSavedController();
    }

    protected void onResumeController() {
        noteStateNotSavedController();
        execPendingActionsController();
    }

    @Override
    protected void onResume() {
        try {
            super.onResume();
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
        super.onResume();
        mResumed = true;
        onResumeController();
    }

    protected void onPostResumeController() {
        try {
            mFragmentLifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME);
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
        try {
            mFragmentController.dispatchResume();
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
    }

    @Override
    protected void onPostResume(){
        try {
            super.onPostResume();
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
        onPostResumeController();
    }

    protected void onPauseController() {
        try {
            mFragmentController.dispatchPause();
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
        try {
            mFragmentLifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE);
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
    }

    @Override
    protected void onPause() {
        try {
            super.onPause();
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
        mResumed = false;
        onPauseController();
    }

    private void markFragmentsCreated() {
        boolean reiterate;
        try {
            do {
                reiterate = markState(mFragmentController.getSupportFragmentManager(), Lifecycle.State.CREATED);
            } while (reiterate);
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
    }

    private static boolean markState(FragmentManager manager, Lifecycle.State state) {
        boolean hadNotMarked = false;
        Collection<Fragment> fragments = manager.getFragments();
        for (Fragment fragment : fragments) {
            if (fragment == null) {
                continue;
            }
            if (fragment.getLifecycle().getCurrentState().isAtLeast(Lifecycle.State.STARTED)) {
                ((LifecycleRegistry)fragment.getLifecycle()).setCurrentState(state);
                hadNotMarked = true;
            }

            if (fragment.getHost() != null) {
                FragmentManager childFragmentManager = fragment.getChildFragmentManager();
                hadNotMarked |= markState(childFragmentManager, state);
            }
        }
        return hadNotMarked;
    }

    protected void onStopController() {
        markFragmentsCreated();
        try {
            mFragmentController.dispatchStop();
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
        try {
            mFragmentLifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP);
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
    }

    @Override
    protected void onStop() {
        try {
            super.onStop();
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }

        mStopped = true;
        onStopController();
    }

    protected void onDestroyController() {
        try {
            mFragmentController.dispatchDestroy();
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
        try {
            mFragmentLifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY);
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
    }

    @Override
    protected void onDestroy() {
        try {
            super.onDestroy();
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
        onDestroyController();
    }

    public void onLowMemoryController() {
        try {
            mFragmentController.dispatchLowMemory();
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
    }

    @Override
    public void onLowMemory() {
        try {
            super.onLowMemory();
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
        onLowMemoryController();
    }

    @Override
    @Nullable
    public View onCreateView(@NonNull String name, @NonNull Context context,
                             @NonNull AttributeSet attrs) {
        View v = mFragmentController.onCreateView(null, name, context, attrs);
        if (v == null) {
            return super.onCreateView(name, context, attrs);
        }
        return v;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        try {
            super.onActivityResult(requestCode, resultCode, data);
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
    }

    @Override
    public void onBackPressed() {
        try {
            super.onBackPressed();
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
    }

    @Override
    @CallSuper
    public void onMultiWindowModeChanged(boolean isInMultiWindowMode) {
        try {
            super.onMultiWindowModeChanged(isInMultiWindowMode);
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
    }

    @Override
    @CallSuper
    public void onPictureInPictureModeChanged(boolean isInPictureInPictureMode) {
        try {
            super.onPictureInPictureModeChanged(isInPictureInPictureMode);
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        try {
            super.onConfigurationChanged(newConfig);
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        mPackageContexts.put(getPackageName(), this);
        try {
            super.onCreate(savedInstanceState);
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
    }

    @Override
    public boolean onCreatePanelMenu(int featureId, Menu menu) {
        try {
            return super.onCreatePanelMenu(featureId, menu);
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
        return false;
    }

    @Override
    public boolean onMenuItemSelected(int featureId, MenuItem item) {
        try {
            return super.onMenuItemSelected(featureId, item);
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
        return false;
    }

    @Override
    public void onPanelClosed(int featureId, Menu menu) {
        try {
            super.onPanelClosed(featureId, menu);
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        try {
            super.onNewIntent(intent);
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
    }

    @Override
    public boolean onPreparePanel(int featureId, View view, Menu menu) {
        try {
            return super.onPreparePanel(featureId, view, menu);
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
        return false;
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        try {
            super.onSaveInstanceState(outState);
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
    }

    @Override
    public void dump(String prefix, FileDescriptor fd, PrintWriter writer, String[] args) {
        try {
            super.dump(prefix, fd, writer,args);
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        try {
            super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
    }

    @Override
    public View dispatchFragmentsOnCreateView(View parent, String name, Context context,
            AttributeSet attrs) {
        try {
            return super.dispatchFragmentsOnCreateView(parent, name, context, attrs);
        } catch (Exception e) {
            Log.e(TAG, e.getMessage(), e);
        }
        return null;
    }*/
}
