package com.siriusxm.emma;

import android.content.Context;
import android.util.Log;

import java.io.IOException;
import java.util.Enumeration;

import dalvik.system.DexFile;
import dalvik.system.PathClassLoader;

public abstract class CCLGeneratedClassScanner {

    public static final String TAG = CCLGeneratedClassScanner.class.getSimpleName();
    private Context mContext;

    CCLGeneratedClassScanner(Context context) {
        mContext = context;
    }

    public Context getContext() {
        return mContext;
    }

    void searchAndInvoke() throws IOException, ClassNotFoundException, NoSuchMethodException {
        long timeBegin = System.currentTimeMillis();
        PathClassLoader classLoader = (PathClassLoader) Thread.currentThread().getContextClassLoader();
        DexFile dexFile = new DexFile(getContext().getPackageCodePath());
        Enumeration<String> classNames = dexFile.entries();
        while (classNames.hasMoreElements()) {
            String className = classNames.nextElement();
            if (isCCLGeneratedClassName(className)) {
                Class<?> aClass = classLoader.loadClass(className);
                if (isCCLGeneratedClass(aClass)) {
                    onSearchResult(aClass);
                }
            }
        }
        long timeEnd = System.currentTimeMillis();
        long timeElapsed = timeEnd - timeBegin;
        Log.d(TAG, "searchAndInvoke() cost " + timeElapsed + "ms");
    }

    protected abstract void onSearchResult(Class clazz);

    protected abstract boolean isCCLGeneratedClassName(String className);

    protected abstract boolean isCCLGeneratedClass(Class clazz);
}
