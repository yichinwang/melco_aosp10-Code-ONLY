package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Parcel;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.assertArrayEquals;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;
import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@PrepareForTest({android.os.Bundle.class, Parcel.class})
@Config(sdk = 27)
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
public class RadioMetadata_UnitTest {

    RadioMetadata mRadioMetadata = new RadioMetadata();

    /*
     * UnitTest_RadioMetadata_1
     */

    @Test
    public void UnitTest_RadioMetadata_1() throws Exception {

        Field field = RadioMetadata.class.getDeclaredField("mBundle");
        field.setAccessible(true);
        Bundle bundle = (Bundle) field.get(mRadioMetadata);
        boolean ans = bundle instanceof Bundle;
        assertEquals(true, ans);
    }

    /*
     * UnitTest_RadioMetadata_2
     */

    @Test
    public void UnitTest_RadioMetadata_2() throws Exception {

        Bundle bundleMock = PowerMockito.mock(Bundle.class);
        Class<?> cls = RadioMetadata.class;
        Class<?>[] constructorParameterTypes = new Class[]{Bundle.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioMetadata bundleRadioMetadata = (RadioMetadata)cnst.newInstance(bundleMock);
        Field field = RadioMetadata.class.getDeclaredField("mBundle");
        field.setAccessible(true);
        Bundle bundle = (Bundle) field.get(bundleRadioMetadata);
        boolean ans = bundle instanceof Bundle;
        assertEquals(true, ans);
    }

    /*
     * UnitTest_RadioMetadata_3
     */

    @Test
    public void UnitTest_RadioMetadata_3() throws Exception {

        Parcel parcel = Parcel.obtain();
        mRadioMetadata.writeToParcel(parcel, 0);
        Class<?> cls = RadioMetadata.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioMetadata parcelRadioMetadata = (RadioMetadata) cnst.newInstance(parcel);

        Field field = RadioMetadata.class.getDeclaredField("mBundle");
        field.setAccessible(true);
        Bundle bundle = (Bundle) field.get(parcelRadioMetadata);
        boolean ans = bundle instanceof Bundle;
        assertEquals(true, ans);
    }

    /*
     * UnitTest_containsKey_1
     */

    @Test
    public void UnitTest_containsKey_1() throws Exception {

        Bundle bundleMock = PowerMockito.mock(Bundle.class);
        PowerMockito.when(bundleMock.containsKey("com.mitsubishielectric.ahu.fw.hardware.radio.ALBUM")).thenReturn(true);

        Field field = RadioMetadata.class.getDeclaredField("mBundle");
        field.setAccessible(true);
        field.set(mRadioMetadata, bundleMock);

        assertEquals(true, mRadioMetadata.containsKey(RadioMetadata.METADATA_KEY_ALBUM));
    }

    /*
     * UnitTest_getString_1
     */

    @Test
    public void UnitTest_getString_1() throws Exception {

        Bundle bundleMock = PowerMockito.mock(Bundle.class);
        PowerMockito.when(bundleMock.getString("com.mitsubishielectric.ahu.fw.hardware.radio.RDS_PS")).thenReturn("getString is Called");

        Field field = RadioMetadata.class.getDeclaredField("mBundle");
        field.setAccessible(true);
        field.set(mRadioMetadata, bundleMock);

        assertEquals("getString is Called", mRadioMetadata.getString(RadioMetadata.METADATA_KEY_RDS_PS));
    }

    /*
     * UnitTest_putInt_1
     */

    @Test
    public void UnitTest_putInt_1() throws Exception {

        Bundle bundleMock = PowerMockito.mock(Bundle.class);
        PowerMockito.doNothing().when(bundleMock).putInt("android.hardware.radio.metadata.RDS_PTY", 1);

        Field field = RadioMetadata.class.getDeclaredField("mBundle");
        field.setAccessible(true);
        field.set(mRadioMetadata, bundleMock);

        Method method = RadioMetadata.class.getDeclaredMethod("putInt", Bundle.class, String.class, int.class);
        method.setAccessible(true);
        method.invoke(mRadioMetadata, bundleMock, RadioMetadata.METADATA_KEY_RDS_PTY, 1);
    }

    /*
     * UnitTest_putInt_2
     */

    @Test(expected = IllegalArgumentException.class)
    public void UnitTest_putInt_2() throws Exception {

        Bundle bundleMock = PowerMockito.mock(Bundle.class);
        PowerMockito.doThrow(new RuntimeException(("ITuner.closed is called"))).when(bundleMock).putInt("android.hardware.radio.metadata.ALBUM", 1);

        Field field = RadioMetadata.class.getDeclaredField("mBundle");
        field.setAccessible(true);
        field.set(mRadioMetadata, bundleMock);

        try {
            Method method = RadioMetadata.class.getDeclaredMethod("putInt", Bundle.class, String.class, int.class);
            method.setAccessible(true);
            method.invoke(mRadioMetadata, bundleMock, RadioMetadata.METADATA_KEY_ALBUM, 1);
        }catch (InvocationTargetException e){
            //TODO: handle exception
            final Throwable throwable = e.getCause();
            if (throwable instanceof IllegalArgumentException) {
                throw (IllegalArgumentException) throwable;
            } else {
                Assert.fail();
            }
        }
    }

    /*
     * UnitTest_getInt_1
     */

    @Test
    public void UnitTest_getInt_1() throws Exception {

        Bundle bundleMock = PowerMockito.mock(Bundle.class);
        PowerMockito.when(bundleMock.getInt("com.mitsubishielectric.ahu.fw.hardware.radio.ALBUM", 0)).thenReturn(0);

        Field field = RadioMetadata.class.getDeclaredField("mBundle");
        field.setAccessible(true);
        field.set(mRadioMetadata, bundleMock);

        assertEquals(0, mRadioMetadata.getInt(RadioMetadata.METADATA_KEY_ALBUM));
    }

    /*
     * UnitTest_getBitmapId_1
     */

    @Test
    @Ignore("たどりつかない条件式")
    public void UnitTest_getBitmapId_1() throws Exception{

        Bundle bundleMock = PowerMockito.mock(Bundle.class);
        PowerMockito.when(bundleMock.getInt("android.hardware.radio.metadata.ALBUM", 0)).thenReturn(1);

        Field field = RadioMetadata.class.getDeclaredField("mBundle");
        field.setAccessible(true);
        field.set(mRadioMetadata, bundleMock);

        int ans = mRadioMetadata.getBitmapId(RadioMetadata.METADATA_KEY_RDS_PS);
        assertEquals(0, mRadioMetadata.getBitmapId(RadioMetadata.METADATA_KEY_ART));
    }

    /*
     * UnitTest_getBitmapId_2
     */

    @Test
    public void UnitTest_getBitmapId_2() {

        assertEquals(0, mRadioMetadata.getBitmapId(RadioMetadata.METADATA_KEY_ALBUM));
    }

    /*
     * UnitTest_describeContents_2
     */

    @Test
    public void UnitTest_describeContents_2() {

        assertEquals(0, mRadioMetadata.describeContents());
    }

    /*
     * UnitTest_writeToParcel_3
     */

    @Test
    public void UnitTest_writeToParcel_3() {

        Parcel parcel = Parcel.obtain();
        mRadioMetadata.writeToParcel(parcel, 0);
        RadioMetadata testRadioMetadata = RadioMetadata.CREATOR.createFromParcel(parcel);
        boolean ans = testRadioMetadata instanceof RadioMetadata;
        assertEquals(true, ans);
    }

    /*
     * UnitTest_size_1
     */

    @Test
    public void UnitTest_size_1() throws Exception {

        Bundle bundleMock = PowerMockito.mock(Bundle.class);
        PowerMockito.when(bundleMock.size()).thenReturn(1);

        Field field = RadioMetadata.class.getDeclaredField("mBundle");
        field.setAccessible(true);
        field.set(mRadioMetadata, bundleMock);

        assertEquals(1, mRadioMetadata.size());
    }

    /*
     * UnitTest_keySet_1
     */

    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_keySet_1() throws Exception {

        Set<String> keySet = new HashSet<>();
        keySet.add(RadioMetadata.METADATA_KEY_RDS_PI);
        keySet.add(RadioMetadata.METADATA_KEY_RDS_PS);

        Bundle bundleMock = PowerMockito.mock(Bundle.class);
        PowerMockito.when(bundleMock.keySet()).thenReturn(keySet);

        Field field = RadioMetadata.class.getDeclaredField("mBundle");
        field.setAccessible(true);
        field.set(mRadioMetadata, bundleMock);

        Set<String> testKey = mRadioMetadata.keySet();
        assertEquals(true, testKey.equals(keySet));
    }

    /*
     * UnitTest_getKeyFromNativeKey_1
     */

    @Test
    public void UnitTest_getKeyFromNativeKey_1() {

        String testNativeKey = mRadioMetadata.getKeyFromNativeKey(RadioMetadata.NATIVE_KEY_ALBUM);
        assertEquals(RadioMetadata.METADATA_KEY_ALBUM, testNativeKey);
    }

    /*
     * UnitTest_createFromParcel_2
     */

    @Test
    public void UnitTest_createFromParcel_2() {

        Parcel parcel = Parcel.obtain();
        mRadioMetadata.writeToParcel(parcel, 0);
        RadioMetadata testRadioMatadata = RadioMetadata.CREATOR.createFromParcel(parcel);
        assertEquals(true, testRadioMatadata instanceof RadioMetadata);
    }

    /*
     * UnitTest_newArray_2
     */

    @Test
    public void UnitTest_newArray_2() {

        int size = 1;
        RadioMetadata radioMetadata[] = RadioMetadata.CREATOR.newArray(size);
        RadioMetadata testRadioMetadata[] = new RadioMetadata[size];
        assertArrayEquals(radioMetadata, testRadioMetadata);
    }

    /*
     * UnitTest_Builder_1
     */

    @Test
    public void UnitTest_Builder_1() throws Exception {

        RadioMetadata.Builder builder = new RadioMetadata.Builder();
        Field field = RadioMetadata.Builder.class.getDeclaredField("mBundle");
        field.setAccessible(true);
        Bundle bundle = (Bundle) field.get(builder);
        boolean ans = bundle instanceof Bundle;
        assertEquals(true, ans);
    }

    /*
     * UnitTest_Builder_2
     */

    @Test
    public void UnitTest_Builder_2() throws Exception {

        RadioMetadata.Builder builder = new RadioMetadata.Builder(mRadioMetadata);
        Field field = RadioMetadata.Builder.class.getDeclaredField("mBundle");
        field.setAccessible(true);
        Bundle bundle = (Bundle) field.get(builder);
        boolean ans = bundle instanceof Bundle;
        assertEquals(true, ans);
    }

    /*
     * UnitTest_putString_1
     */

    @Test
    public void UnitTest_putString_1() {

        RadioMetadata.Builder builder = new RadioMetadata.Builder();
        RadioMetadata.Builder testBuilder = builder.putString(RadioMetadata.METADATA_KEY_ARTIST, "test");
        boolean ans = testBuilder instanceof RadioMetadata.Builder;
        assertEquals(true, ans);
    }

    /*
     * UnitTest_putString_2
     */

    @Test(expected = IllegalArgumentException.class)
    @SuppressWarnings("deprecation")
    public void UnitTest_putString_2() {

        RadioMetadata.Builder builder = new RadioMetadata.Builder();
        RadioMetadata.Builder testBuilder = builder.putString(RadioMetadata.METADATA_KEY_RDS_PI, "test");
        boolean ans = testBuilder instanceof RadioMetadata.Builder;
        assertEquals(true, ans);
    }

    /*
     * UnitTest_putInt_3
     */

    @Test
    public void UnitTest_putInt_3() {

        RadioMetadata.Builder builder = new RadioMetadata.Builder();
        RadioMetadata.Builder testBuilder = builder.putInt(RadioMetadata.METADATA_KEY_RDS_PTY, RadioMetadata.NATIVE_KEY_RDS_PTY);
        boolean ans = testBuilder instanceof RadioMetadata.Builder;
        assertEquals(true, ans);
    }

    /*
     * UnitTest_build_1
     */

    @Test
    public void UnitTest_build_1() {

        RadioMetadata.Builder builder = new RadioMetadata.Builder();
        RadioMetadata radioMetadata = builder.build();
        boolean ans = radioMetadata instanceof RadioMetadata;
        assertEquals(true, ans);
    }

    /*
     * UnitTest_putIntFromNative_1
     */

    @Test
    public void UnitTest_putIntFromNative_1() {

        assertEquals(0, mRadioMetadata.putIntFromNative(RadioMetadata.NATIVE_KEY_RDS_PTY, 1));
    }

    /*
     * UnitTest_putIntFromNative_2
     */

    @Test
    public void UnitTest_putIntFromNative_2() {

        assertEquals(-1, mRadioMetadata.putIntFromNative(100, 1));
    }

    /*
     * UnitTest_putStringFromNative_1
     */

    @Test
    public void UnitTest_putStringFromNative_1() {

        assertEquals(0, mRadioMetadata.putStringFromNative(RadioMetadata.NATIVE_KEY_ARTIST, RadioMetadata.METADATA_KEY_ARTIST));
    }

    /*
     * UnitTest_putStringFromNative_2
     */

    @Test
    public void UnitTest_putStringFromNative_2() {

        assertEquals(-1, mRadioMetadata.putStringFromNative(RadioMetadata.NATIVE_KEY_RDS_PTY, RadioMetadata.METADATA_KEY_ARTIST));
    }
}
