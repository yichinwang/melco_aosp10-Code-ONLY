/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.view.contentcapture;

import android.content.ComponentName;

public final class ContentCaptureManager {

    public interface ContentCaptureClient {
        ComponentName contentCaptureClientGetComponentName();
    }
}