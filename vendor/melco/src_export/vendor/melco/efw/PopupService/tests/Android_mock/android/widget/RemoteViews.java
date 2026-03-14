/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.widget;

import android.content.Context;
import android.os.Parcelable;
import android.os.Parcel;
import android.view.LayoutInflater.Filter;
import android.view.View;
import android.view.ViewGroup;

public class RemoteViews implements Parcelable, Filter {

    public static View TEST_apply_ret = new View();

    public @interface RemoteView {

    }

    public View apply(Context context, ViewGroup parent) {
        return TEST_apply_ret;
    }

    public static class ActionException extends RuntimeException {

        public ActionException(Exception ex) {
            super(ex);
        }

        public ActionException(String message) {
            super(message);
        }

        public ActionException(Throwable t) {
            super(t);
        }
    }

    public static final @android.annotation.NonNull Parcelable.Creator<RemoteViews> CREATOR = new Parcelable.Creator<RemoteViews>() {
        public RemoteViews createFromParcel(Parcel parcel) {
            return new RemoteViews();
        }

        public RemoteViews[] newArray(int size) {
            return new RemoteViews[size];
        }
    };

    public int getLayoutId() {
        return 0;
    }
}