package android.os;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

public interface Parcelable {
    int PARCELABLE_WRITE_RETURN_VALUE = 1;
    int PARCELABLE_ELIDE_DUPLICATES = 2;
    int CONTENTS_FILE_DESCRIPTOR = 1;

    int describeContents();

    void writeToParcel(Parcel out, int flags);

    interface ClassLoaderCreator<T> extends Parcelable.Creator<T> {
        T createFromParcel(Parcel var1, ClassLoader var2);
    }

    interface Creator<T> {
        T createFromParcel(Parcel in);

        T[] newArray(int size);
    }

    @Retention(RetentionPolicy.SOURCE)
    @interface ContentsFlags {}

    @Retention(RetentionPolicy.SOURCE)
    @interface WriteFlags {}
}
