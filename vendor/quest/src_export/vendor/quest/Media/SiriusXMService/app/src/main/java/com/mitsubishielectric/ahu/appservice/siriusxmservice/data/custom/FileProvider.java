/*
 * @file      FileProvider.java
 * @brief     This is the file provider for sharing files saved in files directory.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.custom;

import static org.xmlpull.v1.XmlPullParser.END_DOCUMENT;
import static org.xmlpull.v1.XmlPullParser.START_TAG;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.content.res.XmlResourceParser;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.Environment;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import android.text.TextUtils;
import android.util.Log;
import android.webkit.MimeTypeMap;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.xmlpull.v1.XmlPullParserException;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @brief This is the file provider for sharing files saved in files directory.
 */
public class FileProvider extends ContentProvider {

    /**
     * Constant for keeping standard columns for openable URIs.
     */
    private static final String[] COLUMNS = {OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE};

    /**
     * Constant for keeping meta data file provider path.
     */
    private static final String META_DATA_FILE_PROVIDER_PATHS = "android.support.FILE_PROVIDER_PATHS";

    /**
     * Constant for keeping root path tag.
     */
    private static final String TAG_ROOT_PATH = "root-path";

    /**
     * Constant for keeping file path tag.
     */
    private static final String TAG_FILES_PATH = "files-path";

    /**
     * Constant for keeping cache path tag.
     */
    private static final String TAG_CACHE_PATH = "cache-path";

    /**
     * Constant for keeping external path tag.
     */
    private static final String TAG_EXTERNAL = "external-path";

    /**
     * Constant for keeping attribute name.
     */
    private static final String ATTR_NAME = "name";

    /**
     * Constant for keeping attribute path.
     */
    private static final String ATTR_PATH = "path";

    /**
     * Constant for keeping device root file object.
     */
    private static final File DEVICE_ROOT = new File("/");

    /**
     * Variable for keeping PathStrategy cache.
     */
    private static HashMap<String, PathStrategy> sCache = new HashMap<>();

    /**
     * Variable for keeping object of PathStrategy.
     */
    private PathStrategy mStrategy;

    /**
     * @brief  The default FileProvider implementation does not need to be initialized. If you
     *         want to override this method, you must provide your own subclass of FileProvider.
     * @return boolean : Returns whether or not function is called.
     */
    @Override
    public boolean onCreate() {
        return true;
    }

    /**
     * @brief After the FileProvider is instantiated, this method is called to provide the system with
     *        information about the provider.
     * @param context : A Context for the current component.
     * @param info    : A ProviderInfo for the new provider.
     */
    @Override
    public void attachInfo(Context context, ProviderInfo info) {
        super.attachInfo(context, info);
        // Sanity check our security
        if (!info.exported) {
            throw new SecurityException("Provider must be exported");
        }
        if (!info.grantUriPermissions) {
            throw new SecurityException("Provider must grant uri permissions");
        }
        mStrategy = getPathStrategy(context, info.authority);
    }

    /**
     * @brief  Return a content URI for a given file with specific temporary
     *         permissions for the content URI.
     * @param  context   : A Context for the current component.
     * @param  authority : The authority of a file provider defined in a
     *                     provider element in your app's manifest.
     * @param  file      : A file pointing to the filename for which you want a content uri.
     * @return Uri       : A content URI for the file.
     */
    public static Uri getUriForFile(Context context, String authority, File file) {
        final PathStrategy strategy = getPathStrategy(context, authority);
        return strategy.getUriForFile(file);
    }

    /**
     * @brief  Use a content URI returned by to get information about a file
     *         managed by the FileProvider.
     * @param  uri           : A content URI returned by getUriForFile method.
     * @param  projection    : The list of columns to put into the Cursor.
     * @param  selection     : Selection criteria to apply. If null then all data that matches
     *                         the content URI is returned.
     * @param  selectionArgs : An array of String, containing arguments to bind to
     *                         the selection parameter.
     * @param  sortOrder     : A String containing the column name(s) on which to sort
     *                         the resulting Cursor.
     * @return Cursor        : A Cursor containing the results of the query.
     */
    @Override
    public Cursor query(@NonNull Uri uri, String[] projection, String selection,
                        String[] selectionArgs, String sortOrder) {
        // ContentProvider has already checked granted permissions
        final File file = mStrategy.getFileForUri(uri);
        if (projection == null) {
            projection = COLUMNS;
        }
        String[] cols = new String[projection.length];
        Object[] values = new Object[projection.length];
        int i = SiriusxmConstants.ZERO_VALUE;
        for (String col : projection) {
            if (OpenableColumns.DISPLAY_NAME.equals(col)) {
                cols[i] = OpenableColumns.DISPLAY_NAME;
                values[i] = file.getName();
                i++;
            } else if (OpenableColumns.SIZE.equals(col)) {
                cols[i] = OpenableColumns.SIZE;
                values[i] = file.length();
                i++;
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "query");
            }
        }
        cols = copyOf(cols, i);
        values = copyOf(values, i);
        final MatrixCursor cursor = new MatrixCursor(cols, SiriusxmConstants.ZERO_VALUE);
        cursor.addRow(values);
        return cursor;
    }

    /**
     * @brief  Returns the MIME type of a content URI returned by getUriForFile() method.
     * @param  uri    : A content URI returned by getUriForFile() method.
     * @return String : If the associated file has an extension, the MIME type associated with that
     *                  extension.
     */
    @Override
    public String getType(@NonNull Uri uri) {
        // ContentProvider has already checked granted permissions
        final File file = mStrategy.getFileForUri(uri);
        final int lastDot = file.getName().lastIndexOf('.');
        String mime = null;
        if (lastDot >= SiriusxmConstants.ZERO_VALUE) {
            final String extension = file.getName().substring(lastDot + SiriusxmConstants.ONE_VALUE);
            mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension);
        }
        if (mime == null) {
            mime = "application/octet-stream";
        }
        return mime;
    }

    /**
     * @brief  By default, this method throws an UnsupportedOperationException. You must
     *         subclass FileProvider if you want to provide different functionality.
     */
    @Override
    public Uri insert(@NonNull Uri uri, ContentValues values) {
        throw new UnsupportedOperationException("No external inserts");
    }

    /**
     * @brief By default, this method throws an UnsupportedOperationException. You must
     *        subclass FileProvider if you want to provide different functionality.
     */
    @Override
    public int update(@NonNull Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException("No external updates");
    }

    /**
     * @brief  Deletes the file associated with the specified content URI, as getUriForFile() method.
     * @param  uri           : A content URI for a file, as returned by getUriForFile().
     * @param  selection     : Ignored. Set to null.
     * @param  selectionArgs : Ignored. Set to null.
     * @return int           : Returns 1 if the delete succeeds; otherwise, 0.
     */
    @Override
    public int delete(@NonNull Uri uri, String selection, String[] selectionArgs) {
        // ContentProvider has already checked granted permissions
        final File file = mStrategy.getFileForUri(uri);
        boolean isDeleted = false;
        try {
            Files.delete(file.toPath());
            isDeleted = true;
        } catch (IOException e) {
            TraceLog.exceptionLog("Files.delete", e);
        }
        return isDeleted ? SiriusxmConstants.ONE_VALUE : SiriusxmConstants.ZERO_VALUE;
    }

    /**
     * @brief     By default, FileProvider automatically returns the ParcelFileDescriptor for a file
     *            associated with a content Uri.
     * @param     uri  : A content URI associated with a file, as returned by getUriForFile().
     * @param     mode : Access mode for the file. May be "r" for read-only access, "rw" for read
     *                   and write access, or "rwt" for read and write access that truncates
     *                   any existing file.
     * @return    ParcelFileDescriptor : A new ParcelFileDescriptor with which you can access the file.
     * @exception FileNotFoundException : File not found exception.
     */
    @Override
    public ParcelFileDescriptor openFile(@NonNull Uri uri, @NonNull String mode) throws FileNotFoundException {
        // ContentProvider has already checked granted permissions
        final File file = mStrategy.getFileForUri(uri);
        final int fileMode = modeToMode(mode);
        return ParcelFileDescriptor.open(file, fileMode);
    }

    /**
     * @brief Return PathStrategy for given authority, either by parsing or returning from cache.
     * @param context : Context object.
     * @param authority : String authority.
     */
    private static PathStrategy getPathStrategy(Context context, String authority) {
        PathStrategy strat;
        synchronized (sCache) {
            strat = sCache.get(authority);
            if (strat == null) {
                try {
                    strat = parsePathStrategy(context, authority);
                } catch (IOException | XmlPullParserException e) {
                    throw new IllegalArgumentException(
                            "Failed to parse " + META_DATA_FILE_PROVIDER_PATHS + " meta-data", e);
                }
                sCache.put(authority, strat);
            }
        }
        return strat;
    }

    /**
     * @brief     Parse and return PathStrategy for given authority as defined in
     *            META_DATA_FILE_PROVIDER_PATHS.
     * @param     context : Context object.
     * @param     authority : String authority.
     * @return    PathStrategy : Object of PathStrategy.
     * @exception IOException : IO exception.
     * @exception XmlPullParserException : XmlPullParser exception.
     */
    private static PathStrategy parsePathStrategy(Context context, String authority)
            throws IOException, XmlPullParserException {

        final SimplePathStrategy strat = new SimplePathStrategy(authority);
        final ProviderInfo info = context.getPackageManager()
                .resolveContentProvider(authority, PackageManager.GET_META_DATA);
        final XmlResourceParser in = info.loadXmlMetaData(
                context.getPackageManager(), META_DATA_FILE_PROVIDER_PATHS);
        if (in == null) {
            throw new IllegalArgumentException(
                    "Missing " + META_DATA_FILE_PROVIDER_PATHS + " meta-data");
        }
        int type;
        while ((type = in.next()) != END_DOCUMENT) {
            if (type == START_TAG) {
                final String tag = in.getName();
                final String name = in.getAttributeValue(null, ATTR_NAME);
                String path = in.getAttributeValue(null, ATTR_PATH);
                File target = null;
                if (TAG_ROOT_PATH.equals(tag)) {
                    target = buildPath(DEVICE_ROOT, path);
                } else if (TAG_FILES_PATH.equals(tag)) {
                    target = buildPath(context.getFilesDir(), path);
                } else if (TAG_CACHE_PATH.equals(tag)) {
                    target = buildPath(context.getCacheDir(), path);
                } else if (TAG_EXTERNAL.equals(tag)) {
                    target = buildPath(Environment.getExternalStorageDirectory(), path);
                } else {
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "parsePathStrategy");
                }
                if (target != null) {
                    strat.addRoot(name, target);
                }
            }
        }
        return strat;
    }

    /**
     * @brief Interface for mapping between file and Uri.
     */
    interface PathStrategy {

        /**
         * @brief  Return a Uri that represents the given File.
         * @param  file : Object of File.
         * @return Uri : Uri of a particular file.
         */
        Uri getUriForFile(File file);

        /**
         * @brief  Return a File that represents the given Uri.
         * @param  uri : Uri of a particular file.
         * @return File : Object of File.
         */
        File getFileForUri(Uri uri);
    }

    /**
     * @brief Strategy that provides access to files living under a narrow whitelist of
     *        filesystem roots.
     */
    static class SimplePathStrategy implements PathStrategy {

        /**
         * Variable to keep authority string.
         */
        private final String mAuthority;

        /**
         * Variable to keep hash map of root tag and file object.
         */
        private final HashMap<String, File> mRoots = new HashMap<>();

        /**
         * @brief Constructor for SimplePathStrategy.
         * @param authority : String authority.
         */
        SimplePathStrategy(String authority) {
            mAuthority = authority;
        }

        /**
         * @brief Add a mapping from a name to a filesystem root. The provider only offers
         *        access to files that live under configured roots.
         * @param name :  Name to a filesystem root.
         * @param root :  Object of file root.
         */
        void addRoot(String name, File root) {
            if (TextUtils.isEmpty(name)) {
                throw new IllegalArgumentException("Name must not be empty");
            }
            try {
                // Resolve to canonical path to keep path checking fast
                root = root.getCanonicalFile();
            } catch (IOException e) {
                throw new IllegalArgumentException(
                        "addRoot :Failed to resolve canonical path for " + root, e);
            }
            mRoots.put(name, root);
        }

        /**
         * @brief  Return a Uri that represents the given File.
         * @param  file : Object of File.
         * @return Uri : Uri of a particular file.
         */
        @Override
        public Uri getUriForFile(File file) {
            String path;
            try {
                path = file.getCanonicalPath();
            } catch (IOException e) {
                throw new IllegalArgumentException("getUriForFile : "
                        + "Failed to resolve canonical path for " + file, e);
            }
            // Find the most-specific root path
            Map.Entry<String, File> mostSpecific = null;
            for (Map.Entry<String, File> root : mRoots.entrySet()) {
                final String rootPath = root.getValue().getPath();
                if (path.startsWith(rootPath) && (mostSpecific == null
                        || rootPath.length() > mostSpecific.getValue().getPath().length())) {
                    mostSpecific = root;
                }
            }
            if (mostSpecific == null) {
                throw new IllegalArgumentException(
                        "Failed to find configured root that contains " + path);
            }
            // Start at first char of path under root
            final String rootPath = mostSpecific.getValue().getPath();
            if (rootPath.endsWith("/")) {
                path = path.substring(rootPath.length());
            } else {
                path = path.substring(rootPath.length() + 1);
            }
            // Encode the tag and path separately
            path = Uri.encode(mostSpecific.getKey()) + '/' + Uri.encode(path, "/");
            return new Uri.Builder().scheme("content")
                    .authority(mAuthority).encodedPath(path).build();
        }

        /**
         * @brief  Return a File that represents the given Uri.
         * @param  uri : Uri of a particular file.
         * @return File : Object of File.
         */
        @Override
        public File getFileForUri(Uri uri) {
            String path = uri.getEncodedPath();
            final int splitIndex = Objects.requireNonNull(path).indexOf('/',
                    SiriusxmConstants.ONE_VALUE);
            final String tag = Uri.decode(path.substring(SiriusxmConstants.ONE_VALUE, splitIndex));
            path = Uri.decode(path.substring(splitIndex + SiriusxmConstants.ONE_VALUE));
            final File root = mRoots.get(tag);
            if (root == null) {
                throw new IllegalArgumentException("Unable to find configured root for " + uri);
            }
            File file = new File(root, path);
            try {
                file = file.getCanonicalFile();
            } catch (IOException e) {
                throw new IllegalArgumentException("Failed to resolve canonical path for " + file, e);
            }
            if (!file.getPath().startsWith(root.getPath())) {
                throw new SecurityException("Resolved path jumped beyond configured root");
            }
            return file;
        }
    }

    /**
     * @brief Method to convert mode to Parcel file descriptor mode.
     * @param mode : Access mode for the file. May be "r" for read-only access, "rw" for read
     *               and write access, or "rwt" for read and write access that truncates
     *               any existing file.
     * @return int : Returns ParcelFileDescriptor mode
     */
    private static int modeToMode(String mode) {
        int modeBits;
        if ("r".equals(mode)) {
            modeBits = ParcelFileDescriptor.MODE_READ_ONLY;
        } else if ("w".equals(mode) || "wt".equals(mode)) {
            modeBits = ParcelFileDescriptor.MODE_WRITE_ONLY
                    | ParcelFileDescriptor.MODE_CREATE
                    | ParcelFileDescriptor.MODE_TRUNCATE;
        } else if ("wa".equals(mode)) {
            modeBits = ParcelFileDescriptor.MODE_WRITE_ONLY
                    | ParcelFileDescriptor.MODE_CREATE
                    | ParcelFileDescriptor.MODE_APPEND;
        } else if ("rw".equals(mode)) {
            modeBits = ParcelFileDescriptor.MODE_READ_WRITE
                    | ParcelFileDescriptor.MODE_CREATE;
        } else if ("rwt".equals(mode)) {
            modeBits = ParcelFileDescriptor.MODE_READ_WRITE
                    | ParcelFileDescriptor.MODE_CREATE
                    | ParcelFileDescriptor.MODE_TRUNCATE;
        } else {
            throw new IllegalArgumentException("Invalid mode: " + mode);
        }
        return modeBits;
    }

    /**
     * @brief  Method to build path from file.
     * @param  base : Object of File.
     * @param  segment : File path.
     * @return File : Returns object of file.
     */
    private static File buildPath(File base, String segment) {
        File cur = base;
        if (segment != null) {
            cur = new File(cur, segment);
        }
        return cur;
    }

    /**
     * @brief  Method to take copy of string array.
     * @param  original : Array of String.
     * @param  newLength : Length of array.
     * @return String[] : Returns array of String.
     */
    private static String[] copyOf(String[] original, int newLength) {
        final String[] result = new String[newLength];
        System.arraycopy(original, SiriusxmConstants.ZERO_VALUE,
                result, SiriusxmConstants.ZERO_VALUE, newLength);
        return result;
    }

    /**
     * @brief  Method to take copy of object array.
     * @param  original : Array of Object.
     * @param  newLength : Length of array.
     * @return Object[] : Returns array of object.
     */
    private static Object[] copyOf(Object[] original, int newLength) {
        final Object[] result = new Object[newLength];
        System.arraycopy(original, SiriusxmConstants.ZERO_VALUE, result,
                SiriusxmConstants.ZERO_VALUE, newLength);
        return result;
    }

    /**
     * @brief  Return a content URI for a given file with specific temporary
     *         permissions for the content URI.
     * @param  context   : A Context for the current component.
     * @param  authority : The authority of a file provider defined in a
     *                     provider element in your app's manifest.
     * @param  uri       : A Uri pointing to the filename for which you want a file.
     * @return File      : Object of the file.
     */
    public static File getFileForUri(Context context, String authority, Uri uri) {
        final PathStrategy strategy = getPathStrategy(context, authority);
        return strategy.getFileForUri(uri);
    }
}