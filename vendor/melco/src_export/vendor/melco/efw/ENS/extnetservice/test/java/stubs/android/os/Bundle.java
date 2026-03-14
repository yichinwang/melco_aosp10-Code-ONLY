package android.os;

public final class Bundle extends BaseBundle implements Cloneable, Parcelable {

    public IBinder getBinder(String name) {
        return new Binder();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {}
}
