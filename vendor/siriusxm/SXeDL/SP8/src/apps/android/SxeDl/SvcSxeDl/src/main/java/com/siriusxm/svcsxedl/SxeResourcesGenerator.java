package com.siriusxm.svcsxedl;

import android.content.Context;
import android.util.Log;

import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.lang.UnsatisfiedLinkError;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class SxeResourcesGenerator {
    private static final String TAG = "SxeDlService";
    private static final boolean PRINT_OUTPUT = true;

    public enum State {
        IDLE,
        EXTRACTING,
        GENERATING,
        READY,
        UP_TO_DATE,
        ERROR
    }

    private final Context mContext;
    private final String mTmpDir;
    private final String mTargetSxeVersion;
    private final String mOutputDir;
    private StateListener mStateListener;
    private AtomicBoolean mInterrupted = new AtomicBoolean(false);
    private State mState = State.IDLE;

    public interface StateListener {
        void onStateChange(State state, String info);
    }

    public SxeResourcesGenerator(Context ctx, String tmpDir, String outputDir, String targetSxeVersion) {
        if (tmpDir == null || targetSxeVersion == null || outputDir == null) {
            throw new IllegalArgumentException();
        }
        mContext = ctx;
        mTmpDir = tmpDir;
        mOutputDir = outputDir;
        mTargetSxeVersion = targetSxeVersion;
    }

    public void setStateListener(StateListener l) {
        mStateListener = l;
    }

    private void notifyStateChange(State state, String info) {
        StateListener l = mStateListener;
        synchronized (this) {
            mState = state;
        }
        if (l != null) {
            l.onStateChange(state, info);
        }
    }

    private String getSxeBaselinesDir() {
        return mTmpDir + "sxebaselines";
    }

    private class GenerationInterruptedException extends Exception {
        public GenerationInterruptedException(String msg) {
            super(msg);
        }
    }

    private void safeClose(Closeable c) {
        if(c != null) {
            try {
                c.close();
            }catch(IOException e) {
                Log.w(TAG, "Exception while closing " + c, e);
            }
        }
    }

    private String getSxeBaselinesVersion(String assetFileName) {
        InputStream in = null;
        String result = "na";
        try {
            in = mContext.getAssets().open(assetFileName);
            byte[] buffer = new byte[in.available()];
            int length = in.read(buffer);
            in.close();
            if (length > 0) {
                String versionStr = new String(buffer, 0, length);
                String[] versionPair = versionStr.split("=");
                if (versionPair.length > 1) {
                    result = versionPair[1];
                } else {
                    result = versionStr;
                }
            }
        } catch(IOException e) {
            Log.w(TAG, "Exception reading version asset", e);
        }
        return result;
    }

    private void unzipSxeBaselines(String assetFileName, String destPath) throws IOException, GenerationInterruptedException {
        InputStream in = null;
        ZipInputStream zin = null;
        Log.v(TAG, "Extracting asset " + assetFileName + " into " + destPath);
        try {
            in = mContext.getAssets().open(assetFileName);
            zin = new ZipInputStream(in);
            ZipEntry ze = null;
            byte[] buf = new byte[32 * 1024];
            new File(destPath).mkdirs();
            while ((ze = zin.getNextEntry()) != null) {
                if(mInterrupted.get()) {
                    throw new GenerationInterruptedException("SXe resources extraction interrupted");
                }
                String path = destPath + File.separator + ze.getName();
                if (ze.isDirectory()) {
                    new File(path).mkdirs();
                    notifyStateChange(State.EXTRACTING, ze.getName());
                    Log.v(TAG, "Extracting " + ze.getName());
                } else {
                    FileOutputStream fout = new FileOutputStream(path);
                    int len;
                    while ((len = zin.read(buf)) != -1) {
                        if(mInterrupted.get()) {
                            throw new GenerationInterruptedException("SXe resources extraction interrupted");
                        }
                        fout.write(buf, 0, len);
                    }
                    fout.close();
                }
                zin.closeEntry();
            }
        } finally {
            safeClose(zin);
            safeClose(in);
        }
    }

    private void copyAssets() throws IOException, GenerationInterruptedException {
        // copy sxebaselines
        notifyStateChange(State.EXTRACTING, "sxebaselines");
        unzipSxeBaselines("sxebaselines.zip", getSxeBaselinesDir());
    }

    private void removeTmpFiles() {
        Log.v(TAG, "Removing folder and files from " + getSxeBaselinesDir());
        deleteFile(new File(getSxeBaselinesDir()));
    }

    private void deleteFile(File f) {
        if (f.isDirectory()) {
            for (File sub : f.listFiles()) {
                deleteFile(sub);
            }
        }
        f.delete();
    }

    private String getCurrentSxeResourcesVersion(String dir) {
        if (dir.endsWith(File.separator) == false) {
            dir += File.separator;
        }
        File versionFile = new File(dir + "version.txt");
        if (versionFile.exists() == false) {
            Log.i(TAG, "No SXe resources version file found");
        } else {
            try {
                FileInputStream fileInputStream = new FileInputStream(versionFile);
                byte[] buffer = new byte[fileInputStream.available()];
                int length = fileInputStream.read(buffer);
                fileInputStream.close();
                if (length >= 0) {
                    return new String(buffer, 0, length);
                }
            } catch(IOException e) {
                Log.w(TAG, "Exception reading version file", e);
            }
        }
        return "";
    }

    private void saveSxeResourcesVersion(String ver, String dir) {
        try {
            if(dir.endsWith(File.separator) == false) {
                dir += File.separator;
            }
            FileWriter pw = new FileWriter(dir + "version.txt");
            pw.write(ver);
            pw.close();
        } catch (IOException e) {
            Log.w(TAG, "Exception writing version file", e);
        }
    }

    public boolean generate(String dataServices, boolean forceGen) {
        final String composedTargetSxeVersion = mTargetSxeVersion + "|" + getSxeBaselinesVersion("sxebaselinesver.txt");
        final String currentResourcesVer = getCurrentSxeResourcesVersion(mOutputDir);
        Log.i(TAG, "SXe baselines version " + composedTargetSxeVersion + " current version " + currentResourcesVer);

        if (composedTargetSxeVersion.compareTo(currentResourcesVer) == 0) {
            if (forceGen) {
                Log.i(TAG, "SXe resources since version is not changed, but force-generation is requested");
            } else {
                Log.i(TAG, "Using existing SXe resources since version is not changed. Version=" + composedTargetSxeVersion);
                notifyStateChange(State.UP_TO_DATE, null);
                removeTmpFiles();
                return true;
            }
        }

        try {
            System.loadLibrary("sdkfiles_jni");
        } catch ( UnsatisfiedLinkError e ) {
            Log.e(TAG,"Native code library failed to load." + e) ;
            return false;
        }

        notifyStateChange(State.EXTRACTING, null);

        long t = System.currentTimeMillis();
        try {
            copyAssets();
            t = System.currentTimeMillis() - t;
            Log.d(TAG, "copyAssets took " + t);
        } catch(Exception e) {
            notifyStateChange(State.ERROR, null);
            Log.e(TAG, "copyAssets failed", e);
            removeTmpFiles();
            return false;
        }

        notifyStateChange(State.GENERATING, null);

        t  = System.currentTimeMillis();
        try {
            /* Due to the internal race conditions the mkdirs may fail, while the folder
             * is created. Thus, let's just do the creation and let the sdkfiles
             * generation code fails if it's not so.
             */
            Log.v(TAG, "Making sure the output folder " + mOutputDir + " exists");
            new File(mOutputDir).mkdirs();
            if (runSdkFiles("all", "android.psv", getSxeBaselinesDir(), mOutputDir, "")) {
                t = System.currentTimeMillis() - t;
                Log.i(TAG, "sdkfiles took " + t);
                saveSxeResourcesVersion(composedTargetSxeVersion, mOutputDir);
                notifyStateChange(State.READY, null);
            } else {
                notifyStateChange(State.ERROR, null);
                return false;
            }
        } catch(Exception e) {
            Log.e(TAG, "sdkfiles exception", e);
            notifyStateChange(State.ERROR, null);
            return false;
        } finally {
            removeTmpFiles();
        }
        return true;
    }

    public void interrupt() {
        mInterrupted.set(true);
        synchronized (this) {
            if ((mState != State.IDLE) && (mState != State.UP_TO_DATE)) {
                /* Makes sense to interrupt the only if anything is happenings */
                interruptSdkFiles();
            }
        }
    }

    private native boolean runSdkFiles(String services, String input, String baseDir, String outputDir, String params);
    private native boolean interruptSdkFiles();
}
