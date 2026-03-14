package com.mitsubishielectric.ahu.efw.lib.extnetservice.entity;

import android.annotation.NonNull;
import android.os.MockParcel;
import android.os.Parcel;
import android.os.Parcelable;
import org.mockito.Mockito;

public final class TestUtils {
    public static Parcel createParcel() {
        Parcel result = Mockito.mock(Parcel.class);
        MockParcel proxy = new MockParcel(result);

        // read
        Mockito.when(result.readInt()).then(i -> proxy.readInt());
        Mockito.when(result.readLong()).then(i -> proxy.readLong());
        Mockito.when(result.readString()).then(i -> proxy.readString());

        Mockito.doAnswer(
                        i -> {
                            proxy.readList(i.getArgument(0), i.getArgument(1));
                            return null;
                        })
                .when(result)
                .readList(Mockito.anyList(), Mockito.any());

        Mockito.doAnswer(
                        i -> {
                            proxy.readStringArray(i.getArgument(0));
                            return null;
                        })
                .when(result)
                .readStringArray(Mockito.any());

        Mockito.doAnswer(
                        i -> {
                            proxy.readMap(i.getArgument(0), i.getArgument(1));
                            return null;
                        })
                .when(result)
                .readMap(Mockito.anyMap(), Mockito.any());

        Mockito.doAnswer(
                        i -> {
                            proxy.writeParcelable(i.getArgument(0), i.getArgument(1));
                            return null;
                        })
                .when(result)
                .writeParcelable(Mockito.any(), Mockito.anyInt());

        // write
        Mockito.doAnswer(
                        i -> {
                            proxy.writeInt(i.getArgument(0));
                            return null;
                        })
                .when(result)
                .writeInt(Mockito.anyInt());

        Mockito.doAnswer(
                        i -> {
                            proxy.writeLong(i.getArgument(0));
                            return null;
                        })
                .when(result)
                .writeLong(Mockito.anyLong());

        Mockito.doAnswer(
                        i -> {
                            proxy.writeString(i.getArgument(0));
                            return null;
                        })
                .when(result)
                .writeString(Mockito.isNull());

        Mockito.doAnswer(
                        i -> {
                            proxy.writeString(i.getArgument(0));
                            return null;
                        })
                .when(result)
                .writeString(Mockito.anyString());

        Mockito.doAnswer(
                        i -> {
                            proxy.writeList(i.getArgument(0));
                            return null;
                        })
                .when(result)
                .writeList(Mockito.anyList());

        Mockito.doAnswer(
                        i -> {
                            proxy.writeStringArray(i.getArgument(0));
                            return null;
                        })
                .when(result)
                .writeStringArray(Mockito.any());

        Mockito.doAnswer(
                        i -> {
                            proxy.writeMap(i.getArgument(0));
                            return null;
                        })
                .when(result)
                .writeMap(Mockito.anyMap());

        Mockito.doAnswer(
                        i -> {
                            proxy.setDataPosition(i.getArgument(0));
                            return null;
                        })
                .when(result)
                .setDataPosition(Mockito.anyInt());

        Mockito.when(result.readParcelable(Mockito.any()))
                .then(i -> proxy.readParcelable(i.getArgument(0)));

        return result;
    }

    @NonNull
    public static <T extends Parcelable> T checkWriteAndReadParcelable(@NonNull T parcelable) {
        Parcel p = TestUtils.createParcel();
        p.writeParcelable(parcelable, 0);
        p.setDataPosition(0);
        return p.readParcelable(Thread.currentThread().getContextClassLoader());
    }
}
