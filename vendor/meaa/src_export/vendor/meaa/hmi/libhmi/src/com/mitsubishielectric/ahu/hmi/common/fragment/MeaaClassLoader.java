/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.common.fragment;

import android.content.Context;
import android.system.ErrnoException;
import android.system.StructStat;
import android.util.Log;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import dalvik.system.PathClassLoader;

import static android.system.Os.stat;
import static android.system.OsConstants.S_ISDIR;

public class MeaaClassLoader extends PathClassLoader {
    private static final String TAG = MeaaClassLoader.class.getSimpleName();
    private static Field sModifiersField = getModifiers();
    private static MeaaClassLoader sMeaaLoader;
    private ClassLoader mCallerClassLoader;
    private Context mContext;
    private ArrayList<Context> mContexts = new ArrayList<>();
    private HashMap<String, Class<?>> mLoadedClasses = new HashMap<>();

    public static MeaaClassLoader initialize(Context context, Context... contexts) {//NOSONAR
        if (sMeaaLoader == null) {
            sMeaaLoader = new MeaaClassLoader(context, contexts);
        }
        return sMeaaLoader;
    }

    public static MeaaClassLoader getClassLoader() {
        return sMeaaLoader;
    }

    private static Field getModifiers() {
        try {
            Field modifiersField = Field.class.getDeclaredField("accessFlags");
            modifiersField.setAccessible(true);
            return modifiersField;
        } catch (NoSuchFieldException e) {

        }
        return null;
    }

    public MeaaClassLoader (Context context, Context... contexts) {
        super(context.getPackageCodePath(), context.getClassLoader());
        mContext = context;
        for (Context ctx: contexts) {
            addWrappedContext(ctx);//NOSONAR
        }
    }

    @Override
    protected Class<?> findClass(String name) throws ClassNotFoundException {
        return super.findClass(name);
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        return loadClass(name);
    }

    @Override
    public Class<?> loadClass(String name)
            throws ClassNotFoundException {

        if (Log.isLoggable(TAG, Log.VERBOSE)) {
            Log.v(TAG, "loadClass: " + name);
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
        try {
            parent = getParent();
            if ((parent != null) && !hasWrapperParent) {
                Class<?> clazz = parent.loadClass(name);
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
            Log.v(TAG, "MeaaClassLoader: " + this);
            Log.v(TAG, "sMeaaLoader: " + sMeaaLoader);
            Log.v(TAG, "mCallerClassLoader: " + mCallerClassLoader);
            Log.v(TAG, "mContext: " + mContext);
            Log.v(TAG, "mContexts: " + mContexts);
            Log.v(TAG, "mLoadedClasses: " + mLoadedClasses);
            parent = getParent();
            Log.v(TAG, "MeaaClassLoader parents: ");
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
            Log.v(TAG, "getPackages: ");
            Package[] packages = getPackages();
            for(Package pkg : packages) {
                String pkgName = pkg.getName();
                Log.v(TAG, "\t" + pkgName);
            }
        }

        throw new ClassNotFoundException(name);
    }

    public static Object invoke(Object obj, String name, Object... args) {//NOSONAR
        ArrayList<Class<?>> parameterTypes = new ArrayList<>();
        for (Object arg: args) {
            parameterTypes.add(arg.getClass());
        }
        for (Class<?> clazz = obj.getClass(); clazz != null; clazz = clazz.getSuperclass()) {
            try {
                Method methods[] = clazz.getDeclaredMethods();
                for (Method method: methods) {
                    if (method.getName().equals(name)) {
                        Class<?> params[] = method.getParameterTypes();
                        if (params.length == parameterTypes.size()) {
                            boolean wrong = false;
                            for (int i = 0; i < params.length; i++) {
                                if (!params[i].isAssignableFrom(parameterTypes.get(i))) {
                                    wrong = true;
                                    break;
                                }
                            }
                            if (!wrong) {
                                if (!method.isAccessible()) {//NOSONAR
                                    method.setAccessible(true);
                                }
                                return method.invoke(obj, args);
                            }
                        }
                    }
                }
            } catch (IllegalAccessException | InvocationTargetException e) {
                // ignore and search next
            }
        }
        return null;
    }

    public static Object getField(Field field, Object object) {
        if (field == null) {
            return null;
        }
        try {
            return field.get(object);
        } catch (IllegalAccessException e) {

        }
        return  null;
    }

    public static boolean setField(Field field, Object object, Object value) {
        if (field == null) {
            return false;
        }
        try {
            int modifier = sModifiersField.getInt(field);
            if ((modifier & Modifier.FINAL) != 0) {
                sModifiersField.setInt(field, sModifiersField.getInt(field) & ~Modifier.FINAL);
            }
            field.set(object, value);
            if ((modifier & Modifier.FINAL) != 0) {
                sModifiersField.setInt(field, modifier);
            }
            return  true;
        } catch (IllegalAccessException e) {

        }
        return  false;
    }

    /**
     * Locates a given field anywhere in the class inheritance hierarchy.
     *
     * @param instance an object to search the field into.
     * @param name field name
     * @return a field object or null
     */
    public static Field findField(Object instance, String name) {
        return findFieldExact(instance, name, "");
    }

    /**
     * Locates a given field anywhere in the class inheritance hierarchy.
     *
     * @param instance an object to search the field into.
     * @param name field name
     * @param className exact class name to find
     * @return a field object or null
     */
    public static Field findFieldExact(Object instance, String name, String className) {
        if (instance != null) {
            return findFieldExact(instance.getClass(), name, className);
        }
        return null;
    }

    /**
     * Locates a given field anywhere in the class inheritance hierarchy.
     *
     * @param cls an object class to search the field into.
     * @param name field name
     * @return a field object or null
     */
    public static Field findField(Class cls, String name) {
        return findFieldExact(cls, name, "");
    }

    /**
     * Locates a given field anywhere in the class inheritance hierarchy.
     *
     * @param cls an object class to search the field into.
     * @param name field name
     * @param className exact class name to find
     * @return a field object or null
     */
    public static Field findFieldExact(Class cls, String name, String className) {
        if (cls != null) {
            for (Class<?> clazz = cls; clazz != null; clazz = clazz.getSuperclass()) {
                if (className != "") {
                    if (!clazz.getSimpleName().equals(className)) {
                        continue;
                    }
                }
                try {
                    Field field = clazz.getDeclaredField(name);

                    if (!field.isAccessible()) {//NOSONAR
                        field.setAccessible(true);
                    }

                    return field;
                } catch (NoSuchFieldException e) {
                    // ignore and search next
                }
            }
        }
        return null;
    }

    /**
     * Locates a given method anywhere in the class inheritance hierarchy.
     *
     * @param cls an class to search the method into.
     * @param name method name
     * @param parameterTypes method parameter types
     * @return a method object or null
     */
    public static Method findMethod(Class cls, String name, Class<?>... parameterTypes) {//NOSONAR
        for (Class<?> clazz = cls; clazz != null; clazz = clazz.getSuperclass()) {
            try {
                Method method = clazz.getDeclaredMethod(name, parameterTypes);

                if (!method.isAccessible()) {//NOSONAR
                    method.setAccessible(true);
                }

                return method;
            } catch (NoSuchMethodException e) {
                // ignore and search next
            }
        }
        return null;
    }

    /**
     * Locates a given method anywhere in the class inheritance hierarchy.
     *
     * @param instance an object to search the method into.
     * @param name method name
     * @param parameterTypes method parameter types
     * @return a method object or null
     */
    public static Method findMethod(Object instance, String name, Class<?>... parameterTypes) {//NOSONAR
        if (instance != null) {
            return findMethod(instance.getClass(), name, parameterTypes);
        }
        return null;
    }

    /**
     * Locates a given method anywhere in the class inheritance hierarchy.
     *
     * @param instance an object to search the method into.
     * @param name method name
     * @return an ArrayList of method objects (already set accesible)
     */
    public static Object[] findMethodsByName(Object instance, String name) {
        ArrayList<Method> ret = new ArrayList<>();
        for (Class<?> clazz = instance.getClass(); clazz != null; clazz = clazz.getSuperclass()) {
            Method methods[] = clazz.getDeclaredMethods();
            for (Method method: methods) {
                if (method.getName().equals(name)) {
                    if (!method.isAccessible()) {//NOSONAR
                        method.setAccessible(true);
                    }
                    ret.add(method);
                }
            }
        }
        return ret.toArray();
    }

    /**
     * Replace the value of a field containing a non null array, by a new array containing the
     * elements of the original array plus the elements of extraElements.
     * @param instance the instance whose field is to be modified.
     * @param fieldName the field to modify.
     * @param extraElements elements to append at the end of the array.
     */
    private static void expandFieldArray(Object instance, String fieldName,
                                         Object[] extraElements) throws NoSuchFieldException, IllegalArgumentException,
            IllegalAccessException {
        Field jlrField = findField(instance, fieldName);
        if (jlrField == null) {
            return;
        }
        Object[] original = (Object[]) jlrField.get(instance);
        Object[] combined = (Object[]) Array.newInstance(
                original.getClass().getComponentType(), original.length + extraElements.length);
        System.arraycopy(extraElements, 0, combined, 0, extraElements.length);
        System.arraycopy(original, 0, combined, extraElements.length, original.length);
        jlrField.set(instance, combined);
    }


    /**
     * A wrapper around
     * {@code private static final dalvik.system.DexPathList#makeDexElements}.
     */
    private static Object[] makeDexElements(
            Object dexPathList, ArrayList<File> files, File optimizedDirectory,
            ArrayList<IOException> suppressedExceptions, ClassLoader classLoader)
            throws IllegalAccessException, InvocationTargetException,
            NoSuchMethodException {
        Method makeDexElements =
                findMethod(dexPathList, "makeDexElements", List.class, File.class,
                        List.class, ClassLoader.class);
        if (makeDexElements == null) {
            return new Object[1];
        }
        return (Object[]) makeDexElements.invoke(dexPathList, files, optimizedDirectory,
                suppressedExceptions, classLoader);
    }

    /**
     * A wrapper around
     * {@code private static final dalvik.system.DexPathList#makePathElements}.
     */
    private static Object[] makePathElements(Object dexPathList, List<File> files)
            throws IllegalAccessException, InvocationTargetException,
            NoSuchMethodException {
        Method makePathElements =
                findMethod(dexPathList, "makePathElements", List.class);
        if (makePathElements == null) {
            return new Object[1];
        }
        return (Object[]) makePathElements.invoke(dexPathList, files);
    }

    /**
     * Splits the given dex path string into elements using the path
     * separator, pruning out any elements that do not refer to existing
     * and readable files.
     */
    private static List<File> splitDexPath(String path) {
        return splitPaths(path, false);
    }

    /**
     * Splits the given path strings into file elements using the path
     * separator, combining the results and filtering out elements
     * that don't exist, aren't readable, or aren't either a regular
     * file or a directory (as specified). Either string may be empty
     * or {@code null}, in which case it is ignored. If both strings
     * are empty or {@code null}, or all elements get pruned out, then
     * this returns a zero-element list.
     */
    private static List<File> splitPaths(String searchPath, boolean directoriesOnly) {
        List<File> result = new ArrayList<>();

        if (searchPath != null) {
            for (String path : searchPath.split(File.pathSeparator)) {
                if (directoriesOnly) {
                    try {
                        StructStat sb = stat(path);
                        if (!S_ISDIR(sb.st_mode)) {
                            continue;
                        }
                    } catch (ErrnoException ignored) {
                        continue;
                    }
                }
                result.add(new File(path));
            }
        }

        return result;
    }

    public void addWrappedContext(Context context) {
        if (!mContexts.contains(context)) {
            Context pkgContext = (Context) invoke(context, "getPackageContext");
            if (pkgContext == null) {
                pkgContext = context;
            }
            try {
                ClassLoader pkgClassLoader = pkgContext.getClassLoader();

                Field pathListField = findField(this, "pathList");
                if (pathListField == null) {
                    return;
                }
                Object dexPathList = pathListField.get(this);
                if (Log.isLoggable(TAG, Log.VERBOSE)) {
                    Log.v(TAG, "-> Before WrappedContext: " + dexPathList.toString());
                }
                Field remotePathListField = findField(pkgClassLoader, "pathList");
                if (remotePathListField == null) {
                    return;
                }
                Object remoteDexPathList = remotePathListField.get(pkgClassLoader);
                if (Log.isLoggable(TAG, Log.VERBOSE)) {
                    Log.v(TAG, "+= Remote WrappedContext: " + remoteDexPathList.toString());
                }
                Field remoteDexElementsField = findField(remoteDexPathList, "dexElements");
                if (remoteDexElementsField == null) {
                    return;
                }
                Object[] remoteDexElements = (Object[])remoteDexElementsField.get(remoteDexPathList);
                ArrayList<File> dexFiles = new ArrayList<File>();
                for (Object element: remoteDexElements) {
                    Field fileField = findField(element, "path");
                    if (fileField == null) {
                        continue;
                    }
                    File file = (File)fileField.get(element);
                    if (Log.isLoggable(TAG, Log.VERBOSE)) {
                        Log.v(TAG, "Remote dex file to add: " + file);
                    }
                    if (!dexFiles.contains(file)) {
                        dexFiles.add(0, file);
                    }
                }

                ArrayList<IOException> suppressedExceptions = new ArrayList<IOException>();
                expandFieldArray(dexPathList, "dexElements", makeDexElements(dexPathList,
                        new ArrayList<File>(dexFiles), null,
                        suppressedExceptions, this));

                Field remoteNativeLibraryPathElementsField = findField(remoteDexPathList, "nativeLibraryPathElements");
                if (remoteNativeLibraryPathElementsField == null) {
                    return;
                }
                Object[] remoteNativeLibraryPathElements = (Object[])remoteNativeLibraryPathElementsField.get(remoteDexPathList);
                List<File> nativeLibraryPaths = new ArrayList<File>();
                for (Object element: remoteNativeLibraryPathElements) {
                    Field fileField = findField(element, "path");
                    if (fileField == null) {
                        continue;
                    }
                    File file = (File)fileField.get(element);
                    if (Log.isLoggable(TAG, Log.VERBOSE)) {
                        Log.v(TAG, "Remote native file to add: " + file);
                    }
                    if (!nativeLibraryPaths.contains(file)) {
                        nativeLibraryPaths.add(file);
                    }
                }
                String path = "/data/data/" + mContext.getPackageName() + "/" + context.getPackageName() + "/lib-main";//NOSONAR
                File libMainFile = new File(path);
                if (!nativeLibraryPaths.contains(libMainFile)) {
                    nativeLibraryPaths.add(libMainFile);
                }

                expandFieldArray(dexPathList, "nativeLibraryPathElements", makePathElements(dexPathList, new ArrayList<File>(nativeLibraryPaths)));

                Field systemNativeLibraryDirectoriesField = findField(dexPathList, "systemNativeLibraryDirectories");
                if (systemNativeLibraryDirectoriesField == null) {
                    return;
                }
                List<File> systemNativeLibraryDirectories = (List<File>)systemNativeLibraryDirectoriesField.get(dexPathList);

                Field nativeLibraryDirectoriesField = findField(dexPathList, "nativeLibraryDirectories");
                if (nativeLibraryDirectoriesField == null) {
                    return;
                }
                List<File> nativeLibraryDirectories = (List<File>)nativeLibraryDirectoriesField.get(dexPathList);

                Field remoteNativeLibraryDirectoriesField = findField(remoteDexPathList, "nativeLibraryDirectories");
                if (remoteNativeLibraryDirectoriesField == null) {
                    return;
                }
                List<File> remoteNativeLibraryDirectories = (List<File>)remoteNativeLibraryDirectoriesField.get(remoteDexPathList);

                for (File f: remoteNativeLibraryDirectories) {
                    if (!nativeLibraryDirectories.contains(f)) {
                        nativeLibraryDirectories.add(f);
                    }
                }

                if (!nativeLibraryDirectories.contains(libMainFile)) {
                    nativeLibraryDirectories.add(libMainFile);
                }

                if (systemNativeLibraryDirectories.get(systemNativeLibraryDirectories.size()-1).getPath().endsWith("64")) {
                    File f = new File(new File(mContext.getPackageCodePath()).getParent() + "/" + context.getPackageName() + "/lib/arm64-v8a");//NOSONAR
                    if (!nativeLibraryDirectories.contains(f)) {
                        nativeLibraryDirectories.add(0, f);
                    }
                    f = new File(new File(mContext.getPackageCodePath()).getParent() + "/" + context.getPackageName() + "/lib/arm64");//NOSONAR
                    if (!nativeLibraryDirectories.contains(f)) {
                        nativeLibraryDirectories.add(0, f);
                    }
                    f = new File(mContext.getPackageCodePath() + "!/lib/arm64-v8a");
                    if (!nativeLibraryDirectories.contains(f)) {
                        nativeLibraryDirectories.add(0, f);
                    }
                    f = new File(new File(mContext.getPackageCodePath()).getParent() + "/lib/arm64");
                    if (!nativeLibraryDirectories.contains(f)) {
                        nativeLibraryDirectories.add(0, f);
                    }
                } else {
                    File f = new File(new File(mContext.getPackageCodePath()).getParent() + "/" + context.getPackageName() + "/lib/armeabi-v7a");//NOSONAR
                    if (!nativeLibraryDirectories.contains(f)) {
                        nativeLibraryDirectories.add(0, f);
                    }
                    f = new File(new File(mContext.getPackageCodePath()).getParent() + "/" + context.getPackageName() + "/lib/arm");//NOSONAR
                    if (!nativeLibraryDirectories.contains(f)) {
                        nativeLibraryDirectories.add(0, f);
                    }
                    f = new File(new File(mContext.getPackageCodePath()).getParent() + "/" + "/lib/armeabi-v7a");//NOSONAR
                    if (!nativeLibraryDirectories.contains(f)) {
                        nativeLibraryDirectories.add(0, f);
                    }
                    f = new File(new File(mContext.getPackageCodePath()).getParent() + "/" + "/lib/arm");//NOSONAR
                    if (!nativeLibraryDirectories.contains(f)) {
                        nativeLibraryDirectories.add(0, f);
                    }
                }

                if (suppressedExceptions.size() > 0) {
                    for (IOException e : suppressedExceptions) {
                        Log.w(TAG, "Exception in makeDexElement", e);
                    }
                    Field suppressedExceptionsField =
                            findField(dexPathList, "dexElementsSuppressedExceptions");
                    if (suppressedExceptionsField == null) {
                        return;
                    }
                    IOException[] dexElementsSuppressedExceptions =
                            (IOException[]) suppressedExceptionsField.get(dexPathList);

                    if (dexElementsSuppressedExceptions == null) {
                        dexElementsSuppressedExceptions =
                                suppressedExceptions.toArray(
                                        new IOException[suppressedExceptions.size()]);
                    } else {
                        IOException[] combined =
                                new IOException[suppressedExceptions.size() +
                                        dexElementsSuppressedExceptions.length];
                        suppressedExceptions.toArray(combined);
                        System.arraycopy(dexElementsSuppressedExceptions, 0, combined,
                                suppressedExceptions.size(), dexElementsSuppressedExceptions.length);
                        dexElementsSuppressedExceptions = combined;
                    }

                    suppressedExceptionsField.set(dexPathList, dexElementsSuppressedExceptions);

                    IOException exception = new IOException("I/O exception during makeDexElement");
                    exception.initCause(suppressedExceptions.get(0));
                    throw exception;
                }

                findField(remoteDexPathList, "definingContext").set(remoteDexPathList, this);//NOSONAR
                mContexts.add(context);
                if (Log.isLoggable(TAG, Log.VERBOSE)) {
                    Log.v(TAG, "<- After WrappedContext: " + dexPathList.toString());
                }

            } catch (IOException | InvocationTargetException | IllegalAccessException | NoSuchMethodException | NoSuchFieldException e) {
                Log.e(TAG, e.getMessage(), e);
            }
        }
    }
}
