/*
 * Copyright (C) 2019 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.providers.media.scan;

import android.content.Context;
import android.net.Uri;
import android.os.Trace;
import android.provider.MediaStore;

import libcore.net.MimeUtils;

import java.io.File;
import java.util.HashSet;

public class LegacyMediaScanner implements MediaScanner {
    private final Context mContext;
    private final HashSet<android.media.MediaScanner> mScanners = new HashSet();
    private boolean mCancelled = false;

    public LegacyMediaScanner(Context context) {
        mContext = context;
    }

    @Override
    public Context getContext() {
        return mContext;
    }

    @Override
    public void scanDirectory(File file) {
        if (!mCancelled) {
            final String path = file.getAbsolutePath();
            final String volumeName = MediaStore.getVolumeName(file);

            Trace.traceBegin(Trace.TRACE_TAG_DATABASE, "scanDirectory");
            try (android.media.MediaScanner scanner =
                    new android.media.MediaScanner(mContext, volumeName)) {
                synchronized (mScanners) {
                    mScanners.add(scanner);
                }
                scanner.scanDirectories(new String[] { path });
                synchronized (mScanners) {
                    mScanners.remove(scanner);
                }
            } finally {
                Trace.traceEnd(Trace.TRACE_TAG_DATABASE);
            }
        }
    }

    @Override
    public Uri scanFile(File file) {
        if (!mCancelled) {
            final String path = file.getAbsolutePath();
            final String volumeName = MediaStore.getVolumeName(file);

            Trace.traceBegin(Trace.TRACE_TAG_DATABASE, "scanFile");
            try (android.media.MediaScanner scanner =
                    new android.media.MediaScanner(mContext, volumeName)) {
                final String ext = path.substring(path.lastIndexOf('.') + 1);
                synchronized (mScanners) {
                    mScanners.add(scanner);
                }
                Uri uri = scanner.scanSingleFile(path,
                        MimeUtils.guessMimeTypeFromExtension(ext));
                synchronized (mScanners) {
                    mScanners.remove(scanner);
                }
                return uri;
            } finally {
                Trace.traceEnd(Trace.TRACE_TAG_DATABASE);
            }
        } else {
            return null;
        }
    }

    @Override
    public void onDetachVolume(String volumeName) {
        // Ignored
    }

    @Override
    public void cancelScan() {
        mCancelled = true;
        synchronized (mScanners) {
            for (android.media.MediaScanner scanner : mScanners) {
                if (scanner != null) {
                    scanner.cancelScan();
                }
            }
        }
    }
}
