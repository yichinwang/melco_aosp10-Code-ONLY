package com.siriusxm.emmademo.util;

import android.content.Context;
import android.text.InputType;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.siriusxm.emma.utils.SecureCharSequence;

public class EmmaFormCreator {

    static final LinearLayout.LayoutParams FORM_LAYOUT_PARAMS =
            new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);

    public static EditText getFullNameEditText(Context context, SecureCharSequence text) {

        final EditText fullNameEditText = new EditText(context);
        fullNameEditText.setText(text);
        fullNameEditText.setHint("Full Name");
        fullNameEditText.setInputType(InputType.TYPE_TEXT_VARIATION_PERSON_NAME|InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        fullNameEditText.setLayoutParams(FORM_LAYOUT_PARAMS);

        return fullNameEditText;
    }

    public static EditText getFirstNameEditText(Context context, SecureCharSequence text) {

        final EditText firstNameEditText = new EditText(context);
        firstNameEditText.setText(text);
        firstNameEditText.setHint("First Name");
        firstNameEditText.setInputType(InputType.TYPE_TEXT_VARIATION_PERSON_NAME|InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        firstNameEditText.setLayoutParams(FORM_LAYOUT_PARAMS);

        return firstNameEditText;
    }

    public static EditText getLastNameEditText(Context context, SecureCharSequence text) {

        final EditText lastNameEditText = new EditText(context);
        lastNameEditText.setText(text);
        lastNameEditText.setHint("Last Name");
        lastNameEditText.setInputType(InputType.TYPE_TEXT_VARIATION_PERSON_NAME|InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        lastNameEditText.setLayoutParams(FORM_LAYOUT_PARAMS);

        return lastNameEditText;
    }

    public static EditText getPhoneNumberEditText(Context context, SecureCharSequence text) {

        final EditText phoneNumberEditText = new EditText(context);
        phoneNumberEditText.setText(text);
        phoneNumberEditText.setHint("Phone Number");
        phoneNumberEditText.setInputType(InputType.TYPE_CLASS_PHONE);
        phoneNumberEditText.setLayoutParams(FORM_LAYOUT_PARAMS);

        return phoneNumberEditText;
    }

    public static EditText getEmailEditText(Context context, SecureCharSequence text) {

        final EditText emailEditText = new EditText(context);
        emailEditText.setText(text);
        emailEditText.setHint("Email");
        emailEditText.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        emailEditText.setLayoutParams(FORM_LAYOUT_PARAMS);

        return emailEditText;
    }

    public static EditText getAddressLine1EditText(Context context, SecureCharSequence text) {

        final EditText addressEditText = new EditText(context);
        addressEditText.setText(text);
        addressEditText.setHint("Address Line 1");
        addressEditText.setInputType(InputType.TYPE_TEXT_VARIATION_POSTAL_ADDRESS);
        addressEditText.setLayoutParams(FORM_LAYOUT_PARAMS);

        return addressEditText;
    }

    public static EditText getAddressLine2EditText(Context context, SecureCharSequence text) {

        final EditText addressEditText = new EditText(context);
        addressEditText.setText(text);
        addressEditText.setHint("Address Line 2");
        addressEditText.setInputType(InputType.TYPE_TEXT_VARIATION_POSTAL_ADDRESS);
        addressEditText.setLayoutParams(FORM_LAYOUT_PARAMS);

        return addressEditText;
    }

    public static EditText getCityEditText(Context context, SecureCharSequence text) {

        final EditText cityEditText = new EditText(context);
        cityEditText.setText(text);
        cityEditText.setHint("City");
        cityEditText.setInputType(InputType.TYPE_CLASS_TEXT);
        cityEditText.setLayoutParams(FORM_LAYOUT_PARAMS);

        return cityEditText;
    }

    public static EditText getStateEditText(Context context, SecureCharSequence text) {

        final EditText stateEditText = new EditText(context);
        stateEditText.setText(text);
        stateEditText.setHint("State/Province");
        stateEditText.setInputType(InputType.TYPE_CLASS_TEXT);
        stateEditText.setLayoutParams(FORM_LAYOUT_PARAMS);

        return stateEditText;
    }

    public static EditText getZipCodeEditText(Context context, SecureCharSequence text) {

        final EditText zipCodeEditText = new EditText(context);
        zipCodeEditText.setText(text);
        zipCodeEditText.setHint("Zip Code");
        zipCodeEditText.setInputType(InputType.TYPE_CLASS_TEXT);
        zipCodeEditText.setLayoutParams(FORM_LAYOUT_PARAMS);

        return zipCodeEditText;
    }

    public static EditText getCreditCardNumberEditText(Context context, SecureCharSequence text) {

        final EditText creditCardNumberEditText = new EditText(context);
        creditCardNumberEditText.setText(text);
        creditCardNumberEditText.setHint("Credit Card Number");
        creditCardNumberEditText.setInputType(InputType.TYPE_CLASS_NUMBER);
        creditCardNumberEditText.setLayoutParams(FORM_LAYOUT_PARAMS);

        return creditCardNumberEditText;
    }

    public static EditText getCreditCardMonthEditText(Context context, SecureCharSequence text) {

        final EditText creditCardMonthEditText = new EditText(context);
        creditCardMonthEditText.setText(text);
        creditCardMonthEditText.setHint("Month");
        creditCardMonthEditText.setInputType(InputType.TYPE_CLASS_NUMBER);
        creditCardMonthEditText.setLayoutParams(FORM_LAYOUT_PARAMS);

        return creditCardMonthEditText;
    }

    public static EditText getCreditCardYearEditText(Context context, SecureCharSequence text) {

        final EditText creditCardYearEditText = new EditText(context);
        creditCardYearEditText.setText(text);
        creditCardYearEditText.setHint("Year");
        creditCardYearEditText.setInputType(InputType.TYPE_CLASS_NUMBER);
        creditCardYearEditText.setLayoutParams(FORM_LAYOUT_PARAMS);

        return creditCardYearEditText;
    }

    public static CheckBox getUseExistingAddressCheckBox(Context context, String description, boolean isChecked) {

        final CheckBox useExistingAddressCheckBox = new CheckBox(context);
        useExistingAddressCheckBox.setText(description);
        useExistingAddressCheckBox.setChecked(isChecked);
        useExistingAddressCheckBox.setLayoutParams(FORM_LAYOUT_PARAMS);

        return useExistingAddressCheckBox;
    }

    public static EditText getUserNameEditText(Context context, SecureCharSequence text) {

        final EditText userNameEditText = new EditText(context);
        userNameEditText.setText(text);
        userNameEditText.setHint("Username");
        userNameEditText.setInputType(InputType.TYPE_CLASS_TEXT);
        userNameEditText.setLayoutParams(FORM_LAYOUT_PARAMS);

        return userNameEditText;
    }

    public static EditText getPasswordEditText(Context context, SecureCharSequence text) {

        final EditText passwordEditText = new EditText(context);
        passwordEditText.setText(text);
        passwordEditText.setHint("Password");
        passwordEditText.setInputType(InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
        passwordEditText.setLayoutParams(FORM_LAYOUT_PARAMS);

        return passwordEditText;
    }

    public static EditText getReEnterPasswordEditText(Context context, SecureCharSequence text) {

        final EditText reEnterPasswordEditText = new EditText(context);
        reEnterPasswordEditText.setText(text);
        reEnterPasswordEditText.setHint("Re-Enter Password");
        reEnterPasswordEditText.setInputType(InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
        reEnterPasswordEditText.setLayoutParams(FORM_LAYOUT_PARAMS);

        return reEnterPasswordEditText;
    }

    public static TextView getAccountNameTextView(Context context, SecureCharSequence text) {

        final TextView accountNameTextView = new TextView(context);
        accountNameTextView.setText(text);
        accountNameTextView.setLayoutParams(FORM_LAYOUT_PARAMS);
        accountNameTextView.setPadding(30, 10, 0, 10);

        return accountNameTextView;
    }

    public static TextView getCardDigitsTextView(Context context, SecureCharSequence text) {

        final TextView cardDigitsTextView = new TextView(context);
        cardDigitsTextView.setText(text);
        cardDigitsTextView.setLayoutParams(FORM_LAYOUT_PARAMS);
        cardDigitsTextView.setPadding(30, 10, 0, 10);

        return cardDigitsTextView;
    }
}
