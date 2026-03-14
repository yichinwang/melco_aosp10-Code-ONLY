package com.mitsubishielectric.ahu.hmi.common.fragment;

import android.app.Application;
import android.content.ComponentCallbacks;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class MeaaFragmentWrapper extends Fragment {
    private static final String TAG = MeaaFragment.class.getSimpleName();
    private static final String MEAA_FRAGMENT_CLASS = "MEAA_FRAGMENT_CLASS";
    private static final String MEAA_FRAGMENT_PACKAGE = "MEAA_FRAGMENT_PACKAGE";
    private static final String MEAA_CHILD_FRAGMENT = "MEAA_FRAGMENT_TAG";
    private static ClassLoader sImplClassLoader = null;
    private static final int CONTEXT_REMOTE_VIEWS = 0x00000020;

    private FragmentActivity mRemoteContext = null;
    private Fragment mFragment = null;
    private LoadingFinishedCallback mLoadingFinishedCallback;

    public static MeaaFragmentWrapper newInstance(String fragmentClass) {
        return newInstance(fragmentClass, null, null);
    }
    public static MeaaFragmentWrapper newInstance(String fragmentClass, String fragmentPackage) {
        return newInstance(fragmentClass, fragmentPackage, null);
    }

    public static MeaaFragmentWrapper newInstance(String fragmentClass, String fragmentPackage, Bundle args) {
        if (args == null) {
            args = new Bundle();
        }
        args.putString(MEAA_FRAGMENT_CLASS, fragmentClass);
        args.putString(MEAA_FRAGMENT_PACKAGE, fragmentPackage);
        if (Log.isLoggable(TAG, Log.VERBOSE)) {
            Log.v(TAG, "Creating  MeaaFragmentWrapper with class " + fragmentClass);
        }
        MeaaFragmentWrapper meaaFragmentWrapper = new MeaaFragmentWrapper();
        meaaFragmentWrapper.setArguments(args);
        return meaaFragmentWrapper;
    }

    @Override
    public void setArguments(Bundle args) {
        Bundle currentArgs = getArguments();
        if (currentArgs != null) {
            String fragmentClass = currentArgs.getString(MEAA_FRAGMENT_CLASS);
            String fragmentPackage = currentArgs.getString(MEAA_FRAGMENT_PACKAGE);
            currentArgs = new Bundle(args);
            currentArgs.putString(MEAA_FRAGMENT_CLASS, fragmentClass);
            currentArgs.putString(MEAA_FRAGMENT_PACKAGE, fragmentPackage);
        } else {
            currentArgs = args;
        }
        super.setArguments(currentArgs);
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        Bundle args = getArguments();
        String fragmentClass = args.getString(MEAA_FRAGMENT_CLASS);
        String fragmentPackage = args.getString(MEAA_FRAGMENT_PACKAGE);
        MeaaFragmentActivity activity = (MeaaFragmentActivity) getActivity();
        MeaaClassLoader.initialize(activity.getApplicationContext());
        if (fragmentPackage == null) {
            fragmentPackage = getPackageFromClass(activity, fragmentClass, fragmentClass);
        }
        if (sImplClassLoader == null) {
            sImplClassLoader = activity.getClassLoader();
        }
        try {
            Class<?> fragmentClazz = getFragmentClassFromPackage(activity, fragmentPackage, fragmentClass);
            mRemoteContext = (FragmentActivity) activity.getPackageContext(fragmentPackage);

            mFragment = (Fragment) fragmentClazz.newInstance();//NOSONAR
            Field mForcedContextField = MeaaClassLoader.findFieldExact(mFragment,"mForcedContext", "Fragment");
            MeaaClassLoader.setField(mForcedContextField, mFragment, mRemoteContext);
            mFragment.setArguments(args);
            FragmentManager fm = getChildFragmentManager();
            mForcedContextField = MeaaClassLoader.findFieldExact(fm,"mForcedContext", "FragmentManager");
            MeaaClassLoader.setField(mForcedContextField, fm, mRemoteContext);
        } catch (IllegalAccessException | java.lang.InstantiationException | ClassNotFoundException e) {
            Log.e(TAG, "Fragment not created " + fragmentClass, e);
        }
    }

    @Override
    public final View onCreateView(LayoutInflater inflater, ViewGroup container,
                                   Bundle savedInstanceState) {
        if (mFragment != null) {
            FrameLayout view = new FrameLayout(mRemoteContext);
            view.setId(mFragment.hashCode());
            view.setLayoutParams(new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT));
            FragmentManager fragmentManager = getChildFragmentManager();
            if (fragmentManager.findFragmentByTag(MEAA_CHILD_FRAGMENT) == null) {
                if (Log.isLoggable(TAG, Log.DEBUG)) {
                    Log.d(TAG, "onCreateView: Add meaaFragment");
                }
                LayoutInflater layoutInflater = LayoutInflater.from(getContext());
                if (layoutInflater != null) {
                    layoutInflater = layoutInflater.cloneInContext(mRemoteContext);
                    Field mForcedLayoutInflaterField = MeaaClassLoader.findFieldExact(mFragment, "mForcedLayoutInflater", "Fragment");
                    MeaaClassLoader.setField(mForcedLayoutInflaterField, mFragment, layoutInflater);
                }

                FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.runOnCommit(new Runnable() {
                    @Override
                    public void run() {
                        if (mLoadingFinishedCallback != null) {
                            mLoadingFinishedCallback.onLoadingFinished();
                        }
                    }
                });
                fragmentTransaction.add(mFragment.hashCode(), mFragment, MEAA_CHILD_FRAGMENT)
                        .commitNowAllowingStateLoss();
            } else if (Log.isLoggable(TAG, Log.DEBUG)) {
                Log.d(TAG, "onCreateView: ALREADY PRESENT");
            } else {

            }
            return view;
        } else {
            FrameLayout view = new FrameLayout(getContext());
            view.setBackgroundColor(0xffff00ff);
            view.setLayoutParams(new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT));
            return view;
        }
    }

    @NonNull
    private Class<?> getFragmentClassFromPackage(MeaaFragmentActivity activity, String packageName, String className) throws ClassNotFoundException{
        Class<?> fragmentClass = null;

        Context ctx = loadPackage(activity, packageName);
        if (ctx == null) {
            throw new ClassNotFoundException("failed to load classes for package " + packageName);
        }

        try {
            fragmentClass = ctx.getClassLoader().loadClass(className);
        } catch (ClassNotFoundException e) {
            Log.e(TAG, "class not found: " + e.getMessage());
            throw e;
        }
        return fragmentClass;
    }

    @Nullable
    private Context loadPackage(MeaaFragmentActivity activity, String packageName) {
        FragmentActivity remoteContext = (FragmentActivity)activity.getPackageContext(packageName);
        if (remoteContext != null) {
            return remoteContext;
        }
        // Do not load local package
        if (activity.getPackageName() == packageName) {
            remoteContext = activity;
            activity.putPackageContext(packageName, remoteContext);
            return remoteContext;
        }
        if (Log.isLoggable(TAG, Log.VERBOSE)) {
            Log.v(TAG, "Loading package " + packageName + " with app context " + activity.getApplicationContext());
        }
         try {
            Context pkgContext = activity.getApplicationContext().createPackageContext(packageName, Context.CONTEXT_IGNORE_SECURITY | Context.CONTEXT_INCLUDE_CODE | CONTEXT_REMOTE_VIEWS);
            int themeId = pkgContext.getPackageManager().getPackageInfo(packageName, 0).applicationInfo.theme;
            remoteContext = new WrappedPackageContext(activity, new ContextThemeWrapper(pkgContext, themeId), sImplClassLoader);
            activity.putPackageContext(packageName, remoteContext);
            return remoteContext;
        } catch (IllegalStateException | IllegalAccessException | InvocationTargetException |
                PackageManager.NameNotFoundException e) {
        }
        return null;
    }

    @Nullable
    private String getPackageFromClass(MeaaFragmentActivity activity, String className, String origClassName) {
        int p = className.lastIndexOf(".");
        if (p != -1) {
            String packageName = className.substring(0, p);
            Context ctx = loadPackage(activity, packageName);
            if (null != ctx) {
                return packageName;
            }
            return getPackageFromClass(activity, packageName, origClassName);
        }
        return null;
    }

    public void requestFullscreen() {
        MeaaFragment meaaFragment = getChildFragment();
        if (meaaFragment != null && meaaFragment.isFullScreenSupported()) {
            meaaFragment.onFullScreenMode();
        }
    }

    private MeaaFragment getChildFragment() {
        MeaaFragment meaaFragment = null;
        if (isAdded()) {
            FragmentManager fragmentManager = getChildFragmentManager();
            Fragment fragment = fragmentManager.findFragmentByTag(MEAA_CHILD_FRAGMENT);
            if (fragment instanceof MeaaFragment) {
                meaaFragment = (MeaaFragment) fragment;
            }
        }
        return meaaFragment;
    }

    public void setLoadingFinishedCallback(LoadingFinishedCallback loadingFinishedCallback) {
        mLoadingFinishedCallback = loadingFinishedCallback;
    }

    public boolean isFullScreenSupported() {
        MeaaFragment meaaFragment = getChildFragment();
        return meaaFragment != null && meaaFragment.isFullScreenSupported();
    }

    static class WrappedApplication extends Application {
        private final ApplicationInfo mApplicationInfo;
        private final Application mApplication;
        public WrappedApplication(Context base, Application application, ApplicationInfo applicationInfo) {
            super();
            Field mBaseField = MeaaClassLoader.findField(this, "mBase");//NOSONAR
            MeaaClassLoader.setField(mBaseField, this, base);//NOSONAR
            mApplicationInfo = applicationInfo;
            mApplication = application;
        }

        @Override
        public ApplicationInfo getApplicationInfo() {
            return mApplicationInfo;
        }

        @Override
        public void registerComponentCallbacks(ComponentCallbacks callback) {
            if (mApplication != null) {
                mApplication.registerComponentCallbacks(callback);
            }
        }

        @Override
        public void unregisterComponentCallbacks(ComponentCallbacks callback) {
            if (mApplication != null) {
                mApplication.unregisterComponentCallbacks(callback);
            }
        }

        @Override
        public void registerActivityLifecycleCallbacks(ActivityLifecycleCallbacks callback) {
            if (mApplication != null) {
                mApplication.registerActivityLifecycleCallbacks(callback);
            }
        }

        @Override
        public void unregisterActivityLifecycleCallbacks(ActivityLifecycleCallbacks callback) {
            if (mApplication != null) {
                mApplication.unregisterActivityLifecycleCallbacks(callback);
            }
        }

        @Override
        public void registerOnProvideAssistDataListener(OnProvideAssistDataListener callback) {
            if (mApplication != null) {
                mApplication.registerOnProvideAssistDataListener(callback);
            }
        }

        @Override
        public void unregisterOnProvideAssistDataListener(OnProvideAssistDataListener callback) {
            if (mApplication != null) {
                mApplication.unregisterOnProvideAssistDataListener(callback);
            }
        }
    }

    static class WrappedPackageContext extends FragmentActivity {
        private final Context mPackageContext;
        private final LayoutInflater mInflater;
        private final Application mApplication;
        private final ApplicationInfo mApplicationInfo;
        private final MeaaFragmentActivity mActivity;

        WrappedPackageContext
                (MeaaFragmentActivity activity, Context packageContext, ClassLoader classLoader) throws IllegalStateException, IllegalAccessException, InvocationTargetException {
            super();
            mPackageContext = packageContext;
            mInflater = LayoutInflater.from(mPackageContext);
            mActivity = activity;

            try {
                Object attachMethods[] = MeaaClassLoader.findMethodsByName(this, "attach");//NOSONAR
                if (attachMethods.length > 0) {
                    Method m = (Method)attachMethods[0];

                    ActivityInfo ai = new ActivityInfo();
                    Intent i = new Intent(Intent.ACTION_MAIN);
                    ComponentName cm = new ComponentName(activity.getApplicationContext().getPackageName(),"");
                    i.setComponent(cm);

                    if (packageContext != null) {
                        mApplicationInfo = new ApplicationInfo(packageContext.getApplicationInfo());
                    } else {
                        mApplicationInfo = null;
                    }

                    mApplication = new WrappedApplication(this, (Application) activity.getApplicationContext(), mApplicationInfo);//NOSONAR

                    m.invoke(this,//NOSONAR
                            mPackageContext, //appContext, // Context context
                            null, // ActivityThread aThread
                            null, // Instrumentation instr
                            null, // IBinder token
                            0, // int ident
                            mApplication, // Application application
                            i, // Intent intent
                            ai, // ActivityInfo info
                            null, // CharSequence title
                            activity, // Activity parent
                            "id", // String id
                            null, // NonConfigurationInstances lastNonConfigurationInstances
                            null, // Configuration config
                            "ref", // String referrer
                            null, // IVoiceInteractor voiceInteractor
                            null, // Window window
                            null, // ActivityConfigCallback activityConfigCallback
                            null); // IBinder assistToken
                }
                else {
                    throw new IllegalStateException("Found no 'attach' methods in WrappedPackageContext's hierarchy");
                }
                Method mUpdateDisplay = MeaaClassLoader.findMethod(this, "updateDisplay", int.class);//NOSONAR
                Method mGetDisplayId = MeaaClassLoader.findMethod(activity, "getDisplayId");
                int displayId = (int) mGetDisplayId.invoke(activity);
                mUpdateDisplay.invoke(this, displayId);//NOSONAR
            } catch (IllegalStateException | IllegalAccessException | InvocationTargetException ex) {
                Log.e(TAG, "Failed to attach new WrappedPackageContext instance to appContext: ",
                        ex);
                throw ex;
            }

            MeaaClassLoaderWrapper meaaClassLoaderWrapper = new MeaaClassLoaderWrapper(this.getClassLoader().getParent(), classLoader);
            meaaClassLoaderWrapper.inject(this);//NOSONAR

            if (packageContext != null) {
                setTheme(packageContext.getTheme());
            }
        }

        public Context getPackageContext() {
            return mPackageContext;
        }

        public LayoutInflater getInflater() {
            return mInflater;
        }

        @Override
        public Context getApplicationContext() {
            return mApplication;
        }

        @Override
        public ApplicationInfo getApplicationInfo() {
            return mApplicationInfo;
        }

        public MeaaFragmentActivity getActivity() {
            return mActivity;
        }

        @Override
        public void registerComponentCallbacks(ComponentCallbacks callback) {
            getApplication().registerComponentCallbacks(callback);
        }

        @Override
        public void unregisterComponentCallbacks(ComponentCallbacks callback) {
            getApplication().registerComponentCallbacks(callback);
        }
    }

    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        MeaaFragment childFragment = getChildFragment();
        if (childFragment != null) {
            childFragment.setUserVisibleHint(isVisibleToUser);
        }
    }
}
