package android.os;

public class Message {
    public int arg1 = 0;

    public int arg2 = 0;

    public int what = 0;

    public Object obj = null;

    public static Message obtain() {
        return new Message();
    }
}
