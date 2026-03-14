package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import android.os.Parcel;
import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.lang.reflect.*;

@RunWith(RobolectricTestRunner.class )
@Config(sdk = 27)
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
public class ProgramSelector_Identifier_UnitTest {

    ProgramSelector.Identifier mIdentifier = createFrequencyIdentifier();

    /*
     * UnitTest_Identifier_1
     */

    @Test
    public void UnitTest_Identifier_1() throws Exception {

        int type = 0;
        Field field = mIdentifier.getClass().getDeclaredField("mType");
        field.setAccessible(true);
        type = (int)field.get(mIdentifier);

        assertEquals(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, type);
    }

    /*
     * UnitTest_Identifier_2
     */

    @Test
    public void UnitTest_Identifier_2() throws Exception {

        long value = 0;
        Field field = mIdentifier.getClass().getDeclaredField("mValue");
        field.setAccessible(true);
        value = (long)field.get(mIdentifier);

        assertEquals(87500, value);
    }

    /*
     * UnitTest_getType_1
     */

    @Test
    public void UnitTest_getType_1(){

        int type = mIdentifier.getType();
        assertEquals(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, type);
    }

    /*
     * UnitTest_getValue_1
     */

    @Test
    public void UnitTest_getValue_1(){

        long value = mIdentifier.getValue();
        assertEquals(87500, value);
    }

    /*
     * UnitTest_toString_2
     */

    @Test
    public void UnitTest_toString_2(){

        String str = mIdentifier.toString();
        boolean flgNotEqual = !str.equals("");

        // 空文字以外の文字列返却をOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_hashCode_2
     */

    @Test
    public void UnitTest_hashCode_2(){

        int hash = mIdentifier.hashCode();
        boolean flgNotEqual = false;
        if(hash != 0) {
            flgNotEqual = true;
        }

        // 0でなければをOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_equals_7
     */

    @Test
    public void UnitTest_equals_7(){

        boolean flgEqual = mIdentifier.equals(mIdentifier);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_equals_8
     */

    @Test
    public void UnitTest_equals_8(){

        boolean flgEqual = mIdentifier.equals(createFrequencyIdentifier());

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_equals_9
     */

    @Test
    public void UnitTest_equals_9(){

        Object target = new Object();
        boolean flgEqual = mIdentifier.equals(target);

        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_10
     */

    @Test
    public void UnitTest_equals_10(){
        // TODO この試験はUnitTest_equals_9と同じため不要

        Object target = new Object();
        boolean flgEqual = mIdentifier.equals(target);

        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_11
     */

    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_equals_11(){

        ProgramSelector.Identifier identifierDest = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_HD_SUBCHANNEL, 87500);
        boolean flgEqual = mIdentifier.equals(identifierDest);

        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_12
     */

    @Test
    public void UnitTest_equals_12(){

        ProgramSelector.Identifier identifierDest = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 8800);
        boolean flgEqual = mIdentifier.equals(identifierDest);

        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_Identifier_3
     */

    @Test
    public void UnitTest_Identifier_3() throws Exception {

        Parcel parcel = Parcel.obtain();
        mIdentifier.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = ProgramSelector.Identifier.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        ProgramSelector.Identifier parcelIdentifier = (ProgramSelector.Identifier)cnst.newInstance(parcel);

        assertEquals(mIdentifier.getType(), parcelIdentifier.getType());
    }

    /*
     * UnitTest_Identifier_4
     */

    @Test
    public void UnitTest_Identifier_4() throws Exception {

        Parcel parcel = Parcel.obtain();
        mIdentifier.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = ProgramSelector.Identifier.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        ProgramSelector.Identifier parcelIdentifier = (ProgramSelector.Identifier)cnst.newInstance(parcel);

        assertEquals(mIdentifier.getValue(), parcelIdentifier.getValue());
    }

    /*
     * UnitTest_writeToParcel_4
     */

    @Test
    public void UnitTest_writeToParcel_4(){

        Parcel parcel = Parcel.obtain();
        mIdentifier.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        ProgramSelector.Identifier testIdentifier =
                ProgramSelector.Identifier.CREATOR.createFromParcel(parcel);

        assertEquals(mIdentifier.getType(), testIdentifier.getType());
    }

    /*
     * UnitTest_writeToParcel_5
     */

    @Test
    public void UnitTest_writeToParcel_5(){

        Parcel parcel = Parcel.obtain();
        mIdentifier.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        ProgramSelector.Identifier testIdentifier =
                ProgramSelector.Identifier.CREATOR.createFromParcel(parcel);

        assertEquals(mIdentifier.getValue(), testIdentifier.getValue());
    }

    /*
     * UnitTest_describeContents_2
     */

    @Test
    public void UnitTest_describeContents_2(){

        int contents = mIdentifier.describeContents();

        assertEquals(0, contents);
    }

    /*
     * UnitTest_createFromParcel_2
     */

    @Test
    public void UnitTest_createFromParcel_2(){

        Parcel parcel = Parcel.obtain();
        mIdentifier.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        ProgramSelector.Identifier testIdentifier = ProgramSelector.Identifier.CREATOR.createFromParcel(parcel);

        assertEquals(mIdentifier, testIdentifier);
    }

    /*
     * UnitTest_newArray_2
     */

    @Test
    public void UnitTest_newArray_2(){

        int size = 1;
        ProgramSelector.Identifier[] identifiers = ProgramSelector.Identifier.CREATOR.newArray(size);
        ProgramSelector.Identifier[] testIdentifier = new ProgramSelector.Identifier[size];

        assertArrayEquals(identifiers, testIdentifier);
    }


    public static ProgramSelector.Identifier createFrequencyIdentifier() {
        return new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
    }
}
