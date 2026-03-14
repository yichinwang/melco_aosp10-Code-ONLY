/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.common.fragment;

import android.content.Context;
import android.util.Log;

import java.lang.reflect.Field;

public class MeaaClassLoaderWrapper extends ClassLoader {
    private static final String TAG = MeaaClassLoader.class.getSimpleName();
    private ClassLoader mCallerClassLoader;
    private ClassLoader mMeaaClassLoader;

    public MeaaClassLoaderWrapper(ClassLoader parent, ClassLoader meaaClassLoader) {
        super(parent);
        if (Log.isLoggable(TAG, Log.VERBOSE)) {
            Log.v(TAG, "Creating MeaaClassLoaderWrapper. parent =  " + parent + " , meaaClassLoader = " + meaaClassLoader);
        }
        mMeaaClassLoader = meaaClassLoader;
    }

    private static boolean isRclass(String canonicalClassName) {
        String simpleClassName = canonicalClassName.substring(canonicalClassName.lastIndexOf(".") + 1);
        return simpleClassName.equals("R") || simpleClassName.startsWith("R$");
    }

    public void inject(Context context) {
        ClassLoader classLoader = context.getClassLoader();
        ClassLoader parent;
        if (Log.isLoggable(TAG, Log.VERBOSE)) {
            Log.v(TAG, "Injecting  MeaaClassLoaderWrapper into context: " + context);
            parent = classLoader;
            Log.v(TAG, "Context classLoader parents: ");
            while (parent != null) {
                Log.v(TAG, "\t" + parent);
                parent = parent.getParent();
            }
            parent = this;
            Log.v(TAG, "MeaaClassLoaderWrapper parents: ");
            while (parent != null) {
                Log.v(TAG, "\t" + parent);
                parent = parent.getParent();
            }
        }
        parent = this.getParent();
        if (parent != null) {
            if (parent instanceof MeaaClassLoader) {
                parent = parent.getParent();
            }
        }
        if (parent != classLoader) {
            Field parentField = MeaaClassLoader.findField(classLoader, "parent");
            mCallerClassLoader = classLoader;
            MeaaClassLoader.setField(parentField, classLoader, this);
        }
    }

    @Override
    protected Class<?> findClass(String name) throws ClassNotFoundException {
        return super.findClass(name);
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        return loadClass(name);//NOSONAR
    }

    @Override
    public Class<?> loadClass(String name)
            throws ClassNotFoundException {

        if (Log.isLoggable(TAG, Log.VERBOSE)) {
            Log.v(TAG, "loadClass: " + name);
        }

        if ( name.startsWith("androidx.fragment") ||
             name.startsWith("androidx.lifecycle") ||
             name.startsWith("com.mitsubishielectric.ahu.hmi.common")
        ) {
            try {
                Class<?> clazz = mMeaaClassLoader.loadClass(name);//NOSONAR
                if (clazz != null) {
                    return clazz;
                }
            } catch (ClassNotFoundException e) {
            }
        }

        boolean hasWrapperParent = false;
        ClassLoader parent = getParent();
        while (parent != null) {
            if (parent instanceof MeaaClassLoaderWrapper) {
                hasWrapperParent = true;
                break;
            }
            parent = parent.getParent();
        }
        if (!hasWrapperParent) {
            if (isRclass(name)) {
                if (mCallerClassLoader != null) {
                    try {
                        Class<?> clazz = (Class<?>) MeaaClassLoader.invoke(mCallerClassLoader, "findClass", name);
                        if (clazz != null) {
                            return clazz;
                        }
                    } catch (Exception e) {
                    }
                }
            }

            try {
                Class<?> clazz = (Class<?>) MeaaClassLoader.invoke(mCallerClassLoader, "findLoadedClass", name);
                if (clazz != null) {
                    return clazz;
                }
            } catch (Exception e) {
            }
        }

        try {
            parent = getParent();
            if (parent != null) {
                Class<?> clazz = parent.loadClass(name);//NOSONAR
                if (clazz != null) {
                    return clazz;
                }
            }
        } catch (ClassNotFoundException e) {
        }

        try {
            Class<?> clazz = findClass(name);
            if (clazz != null) {
                return clazz;
            }
        } catch (ClassNotFoundException e) {
        }

        if (Log.isLoggable(TAG, Log.VERBOSE)) {
            Log.v(TAG, "========= Prior to ClassNotFoundException ==========");
            Log.v(TAG, "MeaaClassLoaderWrapper: " + this);
            Log.v(TAG, "mCallerClassLoader: " + mCallerClassLoader);
            Log.v(TAG, "mMeaaClassLoader: " + mMeaaClassLoader);
            parent = getParent();
            Log.v(TAG, "MeaaClassLoaderWrapper parents: ");
            while (parent != null) {
                Log.v(TAG, "\t" + parent);
                parent = parent.getParent();
            }
            if (mCallerClassLoader != null) {
                parent = mCallerClassLoader.getParent();
                Log.v(TAG, "mCallerClassLoader parents: ");
                while (parent != null) {
                    Log.v(TAG, "\t" + parent);
                    parent = parent.getParent();
                }
            }
            if (mMeaaClassLoader != null) {
                parent = mMeaaClassLoader.getParent();
                Log.v(TAG, "mCallerClassLoader parents: ");
                while (parent != null) {
                    Log.v(TAG, "\t" + parent);
                    parent = parent.getParent();
                }
            }
            Log.v(TAG, "getPackages: ");
            Package[] packages = getPackages();
            for(Package pkg : packages) {
                String pkgName = pkg.getName();
                Log.v(TAG, "\t" + pkgName);
            }

        }

        throw new ClassNotFoundException(name);
    }
}
