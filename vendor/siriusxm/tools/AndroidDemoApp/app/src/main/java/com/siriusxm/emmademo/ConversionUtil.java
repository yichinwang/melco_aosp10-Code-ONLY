package com.siriusxm.emmademo;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import androidx.appcompat.app.AlertDialog;
import android.util.Log;
import android.net.Uri;
import android.os.Build;
import androidx.annotation.RequiresApi;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.siriusxm.emma.generated.AccountLogIn;
import com.siriusxm.emma.generated.AccountSettings;
import com.siriusxm.emma.generated.AsyncStatus;
import com.siriusxm.emma.generated.AvailableSubscriptionPackage;
import com.siriusxm.emma.generated.BillingAddress;
import com.siriusxm.emma.generated.Bool;
import com.siriusxm.emma.generated.ChoosePaymentMethod;
import com.siriusxm.emma.generated.ClientSessionStateWrapper;
import com.siriusxm.emma.generated.ComparePackagesPage;
import com.siriusxm.emma.generated.ConfirmInfo;
import com.siriusxm.emma.generated.ConfirmPurchase;
import com.siriusxm.emma.generated.Conversion;
import com.siriusxm.emma.generated.ConversionModal;
import com.siriusxm.emma.generated.ConversionModalEnum;
import com.siriusxm.emma.generated.ConversionPage;
import com.siriusxm.emma.generated.ConversionPageEnum;
import com.siriusxm.emma.generated.ConversionProvince;
import com.siriusxm.emma.generated.ConversionQuoteItem;
import com.siriusxm.emma.generated.ConversionQuoteItemDetail;
import com.siriusxm.emma.generated.ConversionTerm;
import com.siriusxm.emma.generated.CreateBillingCredentials;
import com.siriusxm.emma.generated.DetailsOfCharges;
import com.siriusxm.emma.generated.EditAccountInformation;
import com.siriusxm.emma.generated.EditBillingAddress;
import com.siriusxm.emma.generated.EditBillingInformation;
import com.siriusxm.emma.generated.IConversionPage;
import com.siriusxm.emma.generated.IConversionService;
import com.siriusxm.emma.generated.Int;
import com.siriusxm.emma.generated.LPZ;
import com.siriusxm.emma.generated.MissingPreset;
import com.siriusxm.emma.generated.MissingPresetsPage;
import com.siriusxm.emma.generated.PlanHeaders;
import com.siriusxm.emma.generated.ProvinceSelectionPage;
import com.siriusxm.emma.generated.SecureStringWrapper;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.StringType;
import com.siriusxm.emma.generated.SupportConfig;
import com.siriusxm.emma.generated.TermSelectionPage;
import com.siriusxm.emma.generated.UInt;
import com.siriusxm.emma.generated.VectorAvailableSubscriptionPackage;
import com.siriusxm.emma.generated.VectorConversionTerm;
import com.siriusxm.emma.generated.VectorConversionQuoteItem;
import com.siriusxm.emma.generated.VectorConversionQuoteItemDetail;
import com.siriusxm.emma.generated.VectorMissingPreset;
import com.siriusxm.emma.generated.VectorUserProfile;
import com.siriusxm.emma.utils.SecureCharSequence;
import com.siriusxm.emmademo.util.EmmaFormCreator;
import com.siriusxm.emma.platform.clientinfo.ClientInfo;

import java.util.HashMap;
import java.util.Map;

public class ConversionUtil {
    private static final String TAG = ConversionUtil.class.getSimpleName();

    private static ConversionUtil sInstance;
    private ServiceManager mServiceManager;
    private MainViewCallback mMainViewCallback;
    private ConversionPage mCurrentPage = null;
    private SupportConfig mSupportConfig = null;
    private ClientSessionStateWrapper mClientSession = null;

    private Context mContext;

    private boolean mIsProvinceSelectionAvail = false;

    enum ConversionFormFields {
        FIRST_NAME (0),
        LAST_NAME (1),
        PHONE_NUMBER (2),
        EMAIL (3),
        ADDRESS_LINE (4),
        CITY (5),
        STATE (6),
        POSTAL_CODE (7),
        CREDIT_CARD_FIRST_NAME(8),
        CREDIT_CARD_LAST_NAME(9),
        CREDIT_CARD_DIGITS(10),
        HAS_CREDIT_CARD(11);

        private final int value;

        ConversionFormFields(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }
    };

    private Object mSupportConfigLock = new Object();

    public static ConversionUtil getInstance(ServiceManager serviceManager, MainViewCallback cb, Context context) {
        if(sInstance == null) {
            sInstance = new ConversionUtil(serviceManager, cb, context);
        } else {
            sInstance.updateInstance(serviceManager, cb, context);
        }
        return sInstance;
    }
    private ConversionUtil(ServiceManager serviceManager, MainViewCallback cb, Context context) {
        mServiceManager = serviceManager;
        mMainViewCallback = cb;
        mContext = context;
        mClientSession = new ClientSessionStateWrapper();
    }

    private void updateInstance(ServiceManager serviceManager, MainViewCallback cb, Context context) {
        mServiceManager = serviceManager;
        mMainViewCallback = cb;
        mContext = context;
    }


    public void getFirstPage() {
        IConversionService conversionService = new IConversionService();
        if (!mServiceManager.getConversionService(conversionService).isSuccessful()) {
            mMainViewCallback.displayError(TAG, "Failed to getConversionService");
            return;
        }

        SecureStringWrapper publicKey = new SecureStringWrapper();
        Int keyIndex = new Int();
        if (!conversionService.getPublicEncryptionKey(publicKey, keyIndex).isSuccessful()) {
            mMainViewCallback.displayError(TAG, "Failed to getPublicEncryptionKey");
            return;
        }

        SecureStringWrapper sessionKey = mClientSession.getEncryptSessionKeys(publicKey);

        mCurrentPage = new ConversionPage(){
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();

                if(this.status() != AsyncStatus.OK) {
                    mMainViewCallback.displayError(TAG, "Failed to getFirstPageAsync");
                    return;
                }

                handleConversionPage(this);
            }
        };
        mCurrentPage.swigReleaseOwnership();
        conversionService.getFirstPageAsync(sessionKey, keyIndex, mCurrentPage);

        SupportConfig supportConfig = new SupportConfig(){
            @Override
            public void onResult() {
                swigTakeOwnership();
                super.onResult();

                if (status() != AsyncStatus.OK) {
                    mMainViewCallback.displayError(TAG, "SupportConfig returned with failure status");
                }

                synchronized(mSupportConfigLock) {
                    mSupportConfig = this;
                }
            }
        };
        supportConfig.swigReleaseOwnership();
        conversionService.getSupportConfigAsync(supportConfig);
        //display spinner to prevent further action until loaded
    }

    public void getNextPage() {
        Log.d(TAG, "getNextPage");
        if (mCurrentPage == null) {
            getFirstPage();
            return;
        }

        IConversionService conversionService = new IConversionService();
        if (!mServiceManager.getConversionService(conversionService).isSuccessful()) {
            mMainViewCallback.displayError(TAG, "Failed to getConversionService");
            return;
        }

        ConversionPage nextPage = new ConversionPage(){
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();

                Log.d(TAG, "ConversionPage onResult called");
                if(this.status() != AsyncStatus.OK) {
                    mMainViewCallback.displayError(TAG, "Failed to getNextPageAsync");
                    return;
                }

                mCurrentPage = this;
                handleConversionPage(this);
            }
        };

        nextPage.swigReleaseOwnership();
        conversionService.getNextPageAsync(mCurrentPage, nextPage);
    }

    private void handleConversionPage(ConversionPage conversionPage) {
        Log.d(TAG, "handleConversionPage");

        if (conversionPage == null || conversionPage.isNull()) {
            mMainViewCallback.appendInfo("ConversionPage was null");
            return;
        }

        ConversionPageEnum type = conversionPage.getConversionPageType().get();
        Log.d(TAG, "handleConversionPage: PageType: " + type.toString());
        if (type == ConversionPageEnum.NoPage) {
            mMainViewCallback.displayError(TAG, "Conversion Page type \"No Page\" received");
            //displayNoPage();
        } else if (type == ConversionPageEnum.ProvinceSelection) {
            ProvinceSelectionPage page = new ProvinceSelectionPage();
            if (conversionPage.getProvinceSelectionPage(page) != Status.OK) {
                mMainViewCallback.appendInfo("Failed to getProvinceSelectionPage");
                return;
            }
            displayProvinceSelection(page);
            handleConversionModal(page);
        } else if (type == ConversionPageEnum.ComparePackages) {
            ComparePackagesPage page = new ComparePackagesPage();
            if (conversionPage.getComparePackagesPage(page) != Status.OK) {
                mMainViewCallback.appendInfo("Failed to getComparePackagesPage");
                return;
            }
            displayComparePackages(page);
            handleConversionModal(page);
        } else if (type == ConversionPageEnum.MissingPresets) {
            MissingPresetsPage page = new MissingPresetsPage();
            if (conversionPage.getMissingPresetsPage(page) != Status.OK) {
                mMainViewCallback.appendInfo("Failed to getMissingPresetsPage");
                return;
            }
            displayMissingPresets(page);
            handleConversionModal(page);
        } else if (type == ConversionPageEnum.TermSelection) {
            TermSelectionPage page = new TermSelectionPage();
            if (conversionPage.getTermSelectionPage(page) != Status.OK) {
                mMainViewCallback.displayError(TAG, "Failed to TermSelectionPage");
                return;
            }
            displayTermSelection(page);
            handleConversionModal(page);
        } else if (type == ConversionPageEnum.Upsell) {
            //displayNoPage();
            return;
        } else if (type == ConversionPageEnum.LPZAuthentiation) {
            LPZ page = new LPZ();
            if (conversionPage.getLPZPage(page) != Status.OK) {
                mMainViewCallback.displayError(TAG, "Failed to getLPZPage");
                return;
            }
            displayLPZAuthentication(page);
            handleConversionModal(page);
            return;
        } else if (type == ConversionPageEnum.ConfirmInfo) {
            ConfirmInfo page = new ConfirmInfo();
            if (conversionPage.getConfirmInfoPage(page) != Status.OK) {
                mMainViewCallback.displayError(TAG, "Failed to getConfirmInfoPage");
                return;
            }
            displayConfirmInfo(page);
            handleConversionModal(page);
            return;
        } else if (type == ConversionPageEnum.ChoosePaymentMethod) {
            ChoosePaymentMethod page = new ChoosePaymentMethod();
            if (conversionPage.getChoosePaymentMethodPage(page) != Status.OK) {
                mMainViewCallback.displayError(TAG, "Failed to getChoosePaymentMethodPage");
                return;
            }
            displayChoosePaymentMethod(page);
            handleConversionModal(page);
            return;
        } else if (type == ConversionPageEnum.BillingAddress) {
            BillingAddress page = new BillingAddress();
            if (conversionPage.getBillingAddressPage(page) != Status.OK) {
                mMainViewCallback.displayError(TAG, "Failed to getBillingAddressPage");
                return;
            }
            displayBillingAddress(page);
            handleConversionModal(page);
            return;
        } else if (type == ConversionPageEnum.ConfirmPurchase) {
            ConfirmPurchase page = new ConfirmPurchase();
            if (conversionPage.getConfirmPurchasePage(page) != Status.OK) {
                mMainViewCallback.displayError(TAG, "Failed to getConfirmPurchasePage");
                return;
            }
            ConversionModalEnum pageType = handleConversionModal(page);
            if ((pageType != ConversionModalEnum.Error) && (pageType != ConversionModalEnum.ConfirmationModal)
                && (pageType != ConversionModalEnum.PricingUpdate)) {
                displayConfirmPurchase(page);
            }
            return;
        } else if (type == ConversionPageEnum.DetailsOfCharges) {
            DetailsOfCharges page = new DetailsOfCharges();
            if (conversionPage.getDetailsOfChargesPage(page) != Status.OK) {
                mMainViewCallback.displayError(TAG, "Failed to getDetailsOfChargesPage");
                return;
            }
            displayDetailOfCharges(page);
            handleConversionModal(page);
            return;
        } else if (type == ConversionPageEnum.CreateBillingCredentials) {
            CreateBillingCredentials page = new CreateBillingCredentials();
            if (conversionPage.getCreateBillingCredentialsPage(page) != Status.OK) {
                mMainViewCallback.displayError(TAG, "Failed to getCreateBillingCredentialsPage");
                return;
            }
            displayCreateBillingCredentials(page);
            handleConversionModal(page);
            return;
        } else if (type == ConversionPageEnum.AccountLogIn) {
        //account management
            AccountLogIn page = new AccountLogIn();
            if (conversionPage.getAccountLogInPage(page) != Status.OK) {
                mMainViewCallback.displayError(TAG, "Failed to getAccountLogInPage");
                return;
            }
            displayAccountLogInPage(page);
            handleConversionModal(page);
            return;
        } else if (type == ConversionPageEnum.AccountSettings) {
            AccountSettings page = new AccountSettings();
            if (conversionPage.getAccountSettingsPage(page) != Status.OK) {
                mMainViewCallback.displayError(TAG, "Failed to getAccountSettingsPage");
                return;
            }
            displayAccountSettingsPage(page);
            handleConversionModal(page);
            return;
        } else if (type == ConversionPageEnum.EditAccountInformation) {
            EditAccountInformation page = new EditAccountInformation();
            if (conversionPage.getEditAccountInformationPage(page) != Status.OK) {
                mMainViewCallback.displayError(TAG, "Failed to getEditAccountInformationPage");
                return;
            }
            displayEditAccountInformationPage(page);
            handleConversionModal(page);
            return;
        } else if (type == ConversionPageEnum.EditBillingInformation) {
            EditBillingInformation page = new EditBillingInformation();
            if (conversionPage.getEditBillingInformationPage(page) != Status.OK) {
                mMainViewCallback.displayError(TAG, "Failed to getEditBillingInformationPage");
                return;
            }
            displayEditBillingInformationPage(page);
            handleConversionModal(page);
            return;
        } else if (type == ConversionPageEnum.EditBillingAddress) {
            EditBillingAddress page = new EditBillingAddress();
            if (conversionPage.getEditBillingAddressPage(page) != Status.OK) {
                mMainViewCallback.displayError(TAG, "Failed to getEditBillingAddressPage");
                return;
            }
            displayEditBillingAddressPage(page);
            handleConversionModal(page);
            return;
        }
    }

    private ConversionModalEnum handleConversionModal(IConversionPage conversionPage) {

        IConversionService conversionService = new IConversionService();
        if (!mServiceManager.getConversionService(conversionService).isSuccessful()) {
            mMainViewCallback.appendInfo("handleConversionModal: Failed to getConversionService");
            return ConversionModalEnum.NoMessage;
        }

        ConversionModal conversionModal = new ConversionModal();
        if (conversionPage.getConversionModal(conversionModal) != Status.OK) {
            mMainViewCallback.appendInfo("handleConversionModal: Failed to getConversionModal");
            return ConversionModalEnum.NoMessage;
        }

        Log.d(TAG, "ConversionModal ErrorType: " + conversionModal.getModalType().get());
        if (conversionModal.getModalType().get() == ConversionModalEnum.AccountNotFound) {
            mMainViewCallback.appendInfo("handleConversionModal: conversionModal.getModalType() returned AccountNotFound");
            //sign up failure
            showAccountNotFoundModal();
        } else if (conversionModal.getModalType().get() == ConversionModalEnum.ConfirmationModal) {
            mMainViewCallback.appendInfo("handleConversionModal: conversionModal.getModalType() returned ConfirmationModal");
            String title = new String();
            String message = new String();

            ConversionPageEnum pageType = mCurrentPage.getConversionPageType().get();
            if (pageType == ConversionPageEnum.ConfirmPurchase) {
                title = mContext.getString(R.string.id_modal_confirm_purchase_title);
                message = mContext.getString(R.string.id_modal_confirm_purchase_sub_text1);
            } else if (pageType == ConversionPageEnum.AccountSettings) {
                title = mContext.getString(R.string.id_modal_account_updated_title);
                message = mContext.getString(R.string.id_modal_account_updated_desc);
            }
            showAccountCredentialsUpdatedModal(title, message);
            //confirmation
        } else if (conversionModal.getModalType().get() == ConversionModalEnum.PricingUpdate) {
            String title = new String();
            String message = new String();

            ConversionPageEnum pageType = mCurrentPage.getConversionPageType().get();
            title = mContext.getString(R.string.id_modal_pricing_update_title);
            message = mContext.getString(R.string.id_modal_pricing_update_sub_text1);
            showPricingUpdatedModal(title, message);
        } else if (conversionModal.getModalType().get() == ConversionModalEnum.Processing) {
            mMainViewCallback.appendInfo("handleConversionModal: conversionModal.getModalType() returned Processing");
            showGeneralFailureModal();
            //general failure
        } else if (conversionModal.getModalType().get() == ConversionModalEnum.IncompleteInformation) {
            mMainViewCallback.appendInfo("handleConversionModal: conversionModal.getModalType() returned IncompleteInformation");
            showGeneralFailureModal();
            //general failure
        } else if (conversionModal.getModalType().get() == ConversionModalEnum.Error) {
            mMainViewCallback.appendInfo("handleConversionModal: conversionModal.getModalType() returned Error");
            showGeneralFailureModal();
            //general failure
        } else if (conversionModal.getModalType().get() == ConversionModalEnum.NoMessage) {
            mMainViewCallback.appendInfo("handleConversionModal: conversionModal.getModalType() returned NoMessage");
            //not an error
        } else if (conversionModal.getModalType().get() == ConversionModalEnum.NotAllowedWhileDriving) {
            showLockoutStateDialog();
            mMainViewCallback.appendInfo("handleConversionModal: conversionModal.getModalType() returned NotAllowedWhileDriving");
        } else if (conversionModal.getModalType().get() == ConversionModalEnum.NoIPConnection) {
            mMainViewCallback.appendInfo("handleConversionModal: conversionModal.getModalType() returned NoIPConnection");

        } else {
            //invalid
            mMainViewCallback.appendInfo("handleConversionModal: conversionModal.getModalType() returned invalid type, report as ccl bug");
        }
        return conversionModal.getModalType().get();
    }

    /*
     * Show a dialog "Conversion not allowed while driving"
     */
    private void showLockoutStateDialog() {
        String number = "";
        synchronized (mSupportConfigLock) {
            if (mSupportConfig != null) {
                number = mSupportConfig.getNoInternetNumber();
            } else {
                mMainViewCallback.appendInfo("SupportConfig is currently null, cannot retrieve error number");
            }
        }

        String msg = mContext.getString(R.string.conversion_denied_msg1);
        if (!number.isEmpty()) {
            msg += " " + mContext.getString(R.string.conversion_denied_msg2, number);
        }

        final String message = msg;
        final String internetNum = number;
        ((Activity) mContext).runOnUiThread(new Runnable() {
            @RequiresApi(api = Build.VERSION_CODES.M)
            @Override
            public void run() {
                // Use the Builder class for convenient dialog construction
                AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
                builder.setIcon(android.R.drawable.ic_dialog_alert)
                        .setTitle(R.string.conversion_denied_title)
                        .setMessage(message)
                        .setPositiveButton(R.string.ok_btn, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                mCurrentPage = null;
                            }
                        });

                if (!internetNum.isEmpty()) {
                    builder.setNeutralButton(R.string.call_btn, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            Intent launchIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + internetNum));
                            mContext.startActivity(launchIntent);
                        }
                    });
                }
                builder.show();
            }
        });
    }

    private void showAccountNotFoundModal() {
        String errorNum = "";
        synchronized(mSupportConfigLock) {
            if (mSupportConfig != null) {
                errorNum = mSupportConfig.getSignUpErrorNumber();
            } else {
                mMainViewCallback.appendInfo("SupportConfig is currently null, cannot retrieve error number");
            }
        }

        final String signUpErrorNumber = errorNum;

        ((Activity)mContext).runOnUiThread(new Runnable() {
            @Override
            public void run() {
                AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
                builder.setCancelable(false);
                builder.setTitle("Account not Found")
                        .setMessage("Invalid LPZ or Username/Password: Call " + signUpErrorNumber)
                        .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                dialog.dismiss();
                            }
                        }).show();
            }
        });
    }

    private void showGeneralFailureModal() {
        String internetNum = "";
        synchronized(mSupportConfigLock) {
            if (mSupportConfig != null) {
                internetNum = mSupportConfig.getNoInternetNumber();
            } else {
                mMainViewCallback.appendInfo("SupportConfig is currently null, cannot retrieve error number");
            }
        }

        final String noInternetNumber = internetNum;

        ((Activity)mContext).runOnUiThread(new Runnable() {
            @Override
            public void run() {
                AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
                builder.setCancelable(false);
                builder.setTitle("General Failure")
                        .setMessage("Signup Fail, Call number: " + noInternetNumber)
                        .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                dialog.dismiss();
                            }
                        }).show();
            }
        });
    }

    private void showAccountCredentialsUpdatedModal(String title, String message) {
        ((Activity)mContext).runOnUiThread(new Runnable() {
            @Override
            public void run() {
                AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
                builder.setCancelable(false);
                builder.setTitle(title)
                       .setMessage(message)
                        .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                dialog.dismiss();
                            }
                        }).show();
            }
        });
    }

    private String convertState(SecureStringWrapper addressState) {
        String state = "";
        SecureCharSequence secureState = decrypt(addressState);
        Log.d(TAG, "State is " + secureState + ", length is:" + secureState.length());
        for (int i = 0; i < secureState.length(); i++) {
            state += secureState.charAt(i);
        }
        return state;
    }

    private boolean isPackageUpdateNeeded(ConversionProvince province, String state) {
        Log.d(TAG, "isProvinceSelectionAvailable is " + mIsProvinceSelectionAvail);
        if (mIsProvinceSelectionAvail) {
            Log.d(TAG, "Province is " + province);
            Log.d(TAG, "State is " + state);
            if (province == ConversionProvince.Quebec) {
                Log.d(TAG, "Get Province and compare whether the state is QC or not");
                if (!state.equals("QC")) {
                    Log.d(TAG, "State doesn't match the province QC");
                    return true;
                }
            } else if (province == ConversionProvince.RestOfCanada) {
                Log.d(TAG, "Get Province and compare whether the state is NOT QC");
                if (state.equals("QC")) {
                    Log.d(TAG, "State should not match the province QC");
                    return true;
                }
            }
        }
        return false;
    }

    private void showPricingUpdatedModal(String title, String message) {
        ((Activity)mContext).runOnUiThread(new Runnable() {
            @Override
            public void run() {
                AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
                builder.setCancelable(false);
                builder.setTitle(title)
                        .setMessage(message)
                        .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                dialog.dismiss();
                                ConfirmPurchase page = new ConfirmPurchase();
                                mCurrentPage.getConfirmPurchasePage(page);
                                displayConfirmPurchase(page);
                            }
                        }).show();
            }
        });
    }

    private SecureCharSequence decrypt(SecureStringWrapper ss) {
        return new SecureCharSequence(mClientSession.decryptData(ss));
    }

    private SecureStringWrapper encrypt(CharSequence ss) {
        return mClientSession.encryptData(SecureCharSequence.toSecureString(ss));
    }

    private void displayProvinceSelection(final ProvinceSelectionPage page) {
        mIsProvinceSelectionAvail = true;
        StringBuilder msg = new StringBuilder();
        msg.append("*****Displaying displayProvinceSelection Info*****\n");

        final String[] choice = new String[2];
        choice[0] = "I live outside the privince of Quebec(1)";
        choice[1] = "I live in the province of Quebec(2): ";

        mMainViewCallback.appendInfo(msg.toString());
        //create dialog with the options

        ((Activity)mContext).runOnUiThread(new Runnable() {
            @Override
            public void run() {
                showProvinceSelectionDialog(page, choice);
            }
        });
    }

    private void showProvinceSelectionDialog(final ProvinceSelectionPage page, String[] choice) {
        final AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
        builder.setTitle("Province Selection")
                .setItems(choice, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int item) {
                        //go to next screen
                        ConversionProvince province = ConversionProvince.Unknown;
                        if (item == 0) {
                            province = ConversionProvince.RestOfCanada;
                        } else if (item == 1) {
                            province = ConversionProvince.Quebec;
                        }

                        page.setProvince(province);
                        mCurrentPage = new ConversionPage(page);
                        dialog.dismiss();
                        getNextPage();
                    }
                });

        builder.show();
    }

    private void displayComparePackages(final ComparePackagesPage page) {
        StringBuilder msg = new StringBuilder();
        msg.append("*****Displaying ComparePackagesPage Info*****\n");

        VectorAvailableSubscriptionPackage vectorAvailableSubscriptionPackage = new VectorAvailableSubscriptionPackage();
        if (page.getPackages(vectorAvailableSubscriptionPackage) != Status.OK) {
            msg.append("Failed to get AvailableSubscriptionPackage");
            mMainViewCallback.appendInfo(msg.toString());
            return;
        }

        String province = getProvinceString(page.getProvince().get());
        msg.append("Retrieved Province was ")
                .append(province)
                .append("\n");

        PlanHeaders planHeaders = new PlanHeaders();
        page.getPlanHeaders(planHeaders);

        final String[] headers = new String[3];
        headers[0] = planHeaders.planHeaderText();
        headers[1] = planHeaders.planSubheaderText();
        headers[2] = planHeaders.planAdvisoryText();

        final PackageInfo[] packageInfo = new PackageInfo[(int)vectorAvailableSubscriptionPackage.size()];
        for (int i = 0; i < vectorAvailableSubscriptionPackage.size(); i++) {
            AvailableSubscriptionPackage availableSubscriptionPackage = vectorAvailableSubscriptionPackage.at(i);
            msg.append("packageName: ")
                    .append(availableSubscriptionPackage.packageName())
                    .append("\n");
            msg.append("packageId: ")
                    .append(availableSubscriptionPackage.packageId())
                    .append("\n");
            msg.append("getPricePerMonth: ")
                    .append(availableSubscriptionPackage.getPricePerMonth())
                    .append("\n");
            msg.append("packageDescription: ")
                    .append(availableSubscriptionPackage.packageDescription())
                    .append("\n");
            msg.append("countOfMissingPresetChannels: ")
                    .append(availableSubscriptionPackage.countOfMissingPresetChannels())
                    .append("\n");
            msg.append("missingPresetText: ")
                    .append(availableSubscriptionPackage.missingPresetText())
                    .append("\n\n");

            vectorAvailableSubscriptionPackage.status();

            packageInfo[i] = new PackageInfo();
            packageInfo[i].packageId = availableSubscriptionPackage.packageId();
            packageInfo[i].packageText = availableSubscriptionPackage.packageName()
                    + "\n" + availableSubscriptionPackage.packageDescription()
                    + "\nPrice: " + availableSubscriptionPackage.getPricePerMonth();
        }
        mMainViewCallback.appendInfo(msg.toString());
        //create dialog with the options

        ((Activity)mContext).runOnUiThread(new Runnable() {
            @Override
            public void run() {
                showPackageDialog(page, packageInfo, headers);
            }
        });

    }

    //holder for package info
    private class PackageInfo{
        String packageId;
        String packageText;
    }

    private void showPackageDialog(final ComparePackagesPage page, final PackageInfo[] packageInfo, final String[] headerInfo) {

        Log.d(TAG, "showPackageDialog");
        String[] itemList = new String[packageInfo.length];
        for (int i = 0; i < itemList.length; i++) {
            itemList[i] = packageInfo[i].packageText;
            Log.d(TAG, itemList[i]);
        }

        final String[] items = itemList;
        final AlertDialog.Builder builder = new AlertDialog.Builder(mContext);

        String headerMessage = "";
        for (int i = 0; i < 3; i++) {
            if (headerInfo[i] != null && !headerInfo[i].isEmpty()){
                headerMessage += "\n";
                headerMessage += headerInfo[i];
            }
        }

        Log.d(TAG, "items list item count = " + items.length);
        builder.setTitle("Package Details: " + headerMessage)
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int item) {
                        //go to next screen
                        page.selectPackage(new StringType(packageInfo[item].packageId));
                        mCurrentPage = new ConversionPage(page);
                        dialog.dismiss();
                        getNextPage();
                    }
                });

        builder.show();
    }

    private void displayMissingPresets(final MissingPresetsPage page) {
        final StringBuilder msg = new StringBuilder();
        msg.append("*****Displaying MissingPresets Info*****\n");

        final VectorMissingPreset channels = new VectorMissingPreset() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                Log.d(TAG,"MissingPreset onResult called with status: " + status().toString());
                mMainViewCallback.appendInfo("displayMissingPresets onResult called"  + status().toString());
                if (status() != AsyncStatus.OK) {
                    msg.append("Failed to get MissingPreset channels");
                    mMainViewCallback.appendInfo(msg.toString());
                    return;
                }

                final StringBuilder info = new StringBuilder();
                for (int i = 0; i < this.size(); i++) {
                    MissingPreset preset = this.at(i);
                    StringBuilder missingPresetInfo = new StringBuilder();
                    missingPresetInfo.append("Missing channel: ")
                            .append(preset.getChannelName().get())
                            .append(" from profile(s): ");

                    VectorUserProfile profiles = preset.getProfiles();
                    for (int j = 0; j < profiles.size(); j++) {
                        missingPresetInfo.append(profiles.at(j).name());
                        if (profiles.size() != j) {
                            missingPresetInfo.append(", ");
                        }
                    }
                    mMainViewCallback.appendInfo(missingPresetInfo.toString());
                    info.append(missingPresetInfo.toString())
                            .append("\n");
                }

                ((Activity)mContext).runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        showMissingPresetsDialog(page, info);
                    }
                });
            }
        };
        channels.swigReleaseOwnership();
        AsyncStatus statusCode = page.getMissingPresetsAsync(channels);
        Log.d(TAG, "getMissingPresetsAsync call statusCode: " + statusCode.toString());
    }

    private void showMissingPresetsDialog(final MissingPresetsPage page, StringBuilder items) {
        AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
        builder.setTitle("Missing Presets")
                .setMessage(items.toString())
                .setPositiveButton("Choose Anyways", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        page.setSelectedOption(MissingPresetsPage.Option.ChooseAnyway);
                        mCurrentPage = new ConversionPage(page);
                        dialog.dismiss();
                        getNextPage();
                    }
                })
                .setNegativeButton("Change Package", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        mMainViewCallback.appendInfo("Pressed \"back\"/\"change package\" on Missing Presets Page");
                        page.setSelectedOption(MissingPresetsPage.Option.ChangePackage);
                        mCurrentPage = new ConversionPage(page);
                        dialog.dismiss();
                        getNextPage();
                    }
                })
                .setOnCancelListener(new DialogInterface.OnCancelListener() {
                    @Override
                    public void onCancel(DialogInterface dialog) {
                        mMainViewCallback.appendInfo("Cancelled Conversion Process!");
                        mCurrentPage = null;
                    }
                }).show();
    }

    private void displayTermSelection(final TermSelectionPage page) {
        StringBuilder msg = new StringBuilder();
        msg.append("*****Displaying TermSelectionPage Info*****\n");

        VectorConversionTerm vectorConversionTerm = new VectorConversionTerm();
        if (page.getTerms(vectorConversionTerm) != Status.OK) {
            msg.append("Failed to get ConversionTerm");
            mMainViewCallback.appendInfo(msg.toString());
            return;
        }

        final String[] items = new String[(int)vectorConversionTerm.size()];
        for (int i = 0; i < vectorConversionTerm.size(); i++) {
            ConversionTerm conversionTerm = vectorConversionTerm.at(i);
            StringBuilder item = new StringBuilder();
            item.append("Description: ")
                    .append(conversionTerm.getDescription().get())
                    .append("\n");
            item.append("Price: ")
                    .append(conversionTerm.getPrice().get())
                    .append("\n");
            item.append("Term: ")
                    .append(conversionTerm.getTermLength().get());
            items[i] = item.toString();

            msg.append(item.toString())
                    .append("\n\n");

            vectorConversionTerm.status();
        }

        mMainViewCallback.appendInfo(msg.toString());
        //create dialog with the options
        ((Activity)mContext).runOnUiThread(new Runnable() {
            @Override
            public void run() {
                showTermSelectionDialog(page, items);
            }
        });
    }

    private void showTermSelectionDialog(final TermSelectionPage page, String[] items) {
        AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
        builder.setTitle("Term Selection")
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int item) {
                        //go to next screen
                        page.setSelectedPlan(new UInt(item));
                        page.setSelectedButton(TermSelectionPage.Option.CHOOSE_PLAN);
                        mCurrentPage = new ConversionPage(page);
                        dialog.dismiss();
                        getNextPage();
                    }
                });

        builder.setNegativeButton("Back", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                mMainViewCallback.appendInfo("Pressed back on Term Selection");
                page.setSelectedButton(TermSelectionPage.Option.BACK);
                mCurrentPage = new ConversionPage(page);
                dialog.dismiss();
                getNextPage();
            }
        });

        builder.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                mMainViewCallback.appendInfo("Cancelled Conversion Process!");
                mCurrentPage = null;
            }
        });

        builder.show();
    }

    private void displayLPZAuthentication(final LPZ page) {
        StringBuilder msg = new StringBuilder();
        msg.append("*****Displaying LPZAuthentication Info*****\n");

        mMainViewCallback.appendInfo(msg.toString());
        //create dialog with the options
        ((Activity)mContext).runOnUiThread(new Runnable() {
            @Override
            public void run() {
                showLPZAuthenticationDialog(page);
            }
        });
    }

    private void showLPZAuthenticationDialog(final LPZ page) {
        final EditText lastNameEditText = EmmaFormCreator.getLastNameEditText(mContext, null);
        final EditText phoneNumberEditText = EmmaFormCreator.getPhoneNumberEditText(mContext, null);
        final EditText zipCodeEditText = EmmaFormCreator.getZipCodeEditText(mContext, null);

        LinearLayout layout = new LinearLayout(mContext);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.addView(lastNameEditText);
        layout.addView(phoneNumberEditText);
        layout.addView(zipCodeEditText);

        AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
        builder.setTitle("LPZ Authentication");
        builder.setView(layout);
        builder.setPositiveButton("Submit", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                SecureStringWrapper lastNameWrapper = encrypt(lastNameEditText.getText());
                SecureStringWrapper phoneNumberWrapper = encrypt(phoneNumberEditText.getText());
                SecureStringWrapper zipCodeWrapper = encrypt(zipCodeEditText.getText());

                page.setLastName(lastNameWrapper);
                page.setPhoneNumber(phoneNumberWrapper);
                page.setZipCode(zipCodeWrapper);

                page.setSelectedButton(LPZ.Option.NEXT);
                mCurrentPage = new ConversionPage(page);

                dialog.dismiss();
                getNextPage();
            }
        });

        builder.setNegativeButton("Back", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                mMainViewCallback.appendInfo("Pressed back on LPZ Authentication");
                page.setSelectedButton(LPZ.Option.BACK);
                mCurrentPage = new ConversionPage(page);
                dialog.dismiss();
                getNextPage();
            }
        });

        builder.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                mMainViewCallback.appendInfo("Cancelled Conversion Process!");
                mCurrentPage = null;
            }
        });

        builder.show();
    }

    private void displayConfirmInfo(final ConfirmInfo page) {
        StringBuilder msg = new StringBuilder();
        msg.append("*****Displaying Confirm Info*****\n");

        final Map<Integer, SecureStringWrapper> items = new HashMap<>();
        items.put(ConversionFormFields.FIRST_NAME.getValue(), page.getFirstName());
        items.put(ConversionFormFields.LAST_NAME.getValue(), page.getLastName());
        items.put(ConversionFormFields.PHONE_NUMBER.getValue(), page.getPhoneNumber());
        items.put(ConversionFormFields.EMAIL.getValue(), page.getEmailAddress());
        items.put(ConversionFormFields.ADDRESS_LINE.getValue(), page.getAddressLine1And2());
        items.put(ConversionFormFields.CITY.getValue(), page.getCity());
        items.put(ConversionFormFields.STATE.getValue(), page.getState());
        items.put(ConversionFormFields.POSTAL_CODE.getValue(), page.getPostalCode());

        msg.append("First Name: ")
                .append(page.getFirstName())
                .append("\n");
        msg.append("Last Name: ")
                .append(page.getLastName())
                .append("\n");
        msg.append("Phone Number: ")
                .append(page.getPhoneNumber())
                .append("\n");
        msg.append("Email: ")
                .append(page.getEmailAddress())
                .append("\n");
        msg.append("Address Line: ")
                .append(page.getAddressLine1And2())
                .append("\n");
        msg.append("City: ")
                .append(page.getCity())
                .append("\n");
        msg.append("State: ")
                .append(page.getState())
                .append("\n");
        msg.append("Zip Code: ")
                .append(page.getPostalCode())
                .append("\n");

        mMainViewCallback.appendInfo(msg.toString());
        //create dialog with the options
        ((Activity)mContext).runOnUiThread(new Runnable() {
            @Override
            public void run() {
                showConfirmInfoDialog(page, items);
            }
        });
    }

    private void showConfirmInfoDialog(final ConfirmInfo page, Map<Integer, SecureStringWrapper> items) {
        final EditText firstNameEditText = EmmaFormCreator.getFirstNameEditText(mContext, decrypt(items.get(ConversionFormFields.FIRST_NAME.getValue())));
        final EditText lastNameEditText = EmmaFormCreator.getLastNameEditText(mContext, decrypt(items.get(ConversionFormFields.LAST_NAME.getValue())));
        final EditText phoneNumberEditText = EmmaFormCreator.getPhoneNumberEditText(mContext, decrypt(items.get(ConversionFormFields.PHONE_NUMBER.getValue())));
        final EditText emailEditText = EmmaFormCreator.getEmailEditText(mContext, decrypt(items.get(ConversionFormFields.EMAIL.getValue())));
        final EditText addressLineEditText = EmmaFormCreator.getAddressLine1EditText(mContext, decrypt(items.get(ConversionFormFields.ADDRESS_LINE.getValue())));
        final EditText cityEditText = EmmaFormCreator.getCityEditText(mContext, decrypt(items.get(ConversionFormFields.CITY.getValue())));
        final EditText stateEditText = EmmaFormCreator.getStateEditText(mContext, decrypt(items.get(ConversionFormFields.STATE.getValue())));
        final EditText zipCodeEditText = EmmaFormCreator.getZipCodeEditText(mContext, decrypt(items.get(ConversionFormFields.POSTAL_CODE.getValue())));

        LinearLayout layout = new LinearLayout(mContext);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.addView(firstNameEditText);
        layout.addView(lastNameEditText);
        layout.addView(phoneNumberEditText);
        layout.addView(emailEditText);
        layout.addView(addressLineEditText);
        layout.addView(cityEditText);
        layout.addView(stateEditText);
        layout.addView(zipCodeEditText);

        AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
        builder.setTitle("Confirm Info");
        builder.setView(layout);
        builder.setPositiveButton("Submit", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                SecureStringWrapper firstNameWrapper = encrypt(firstNameEditText.getText());
                SecureStringWrapper lastNameWrapper = encrypt(lastNameEditText.getText());
                SecureStringWrapper phoneNumberWrapper = encrypt(phoneNumberEditText.getText());
                SecureStringWrapper emailWrapper = encrypt(emailEditText.getText());
                SecureStringWrapper addressLineWrapper = encrypt(addressLineEditText.getText());
                SecureStringWrapper cityWrapper = encrypt(cityEditText.getText());
                SecureStringWrapper stateWrapper = encrypt(stateEditText.getText());
                SecureStringWrapper zipCodeWrapper = encrypt(zipCodeEditText.getText());
                SecureStringWrapper countryWrapper = encrypt(ClientInfo.INSTANCE.appRegion());

                page.setFirstName(firstNameWrapper);
                page.setLastName(lastNameWrapper);
                page.setPhoneNumber(phoneNumberWrapper);
                page.setEmailAddress(emailWrapper);
                page.setAddressLine1And2(addressLineWrapper);
                page.setCity(cityWrapper);
                page.setState(stateWrapper);
                page.setPostalCode(zipCodeWrapper);
                page.setCountry(countryWrapper);
                page.setSelectedButton(ConfirmInfo.Option.NEXT);
                mCurrentPage = new ConversionPage(page);
                dialog.dismiss();
                getNextPage();
            }
        });

        builder.setNegativeButton("Back", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                mMainViewCallback.appendInfo("Pressed back on Confirm Info");
                page.setSelectedButton(ConfirmInfo.Option.BACK);
                mCurrentPage = new ConversionPage(page);
                dialog.dismiss();
                getNextPage();
            }
        });

        builder.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                mMainViewCallback.appendInfo("Cancelled Conversion Process!");
                mCurrentPage = null;
            }
        });

        builder.show();
    }

    private void displayChoosePaymentMethod(final ChoosePaymentMethod page) {
        StringBuilder msg = new StringBuilder();
        msg.append("*****Displaying Choose Payment*****\n");

        boolean hasExistingCard = page.hasExistingCard();


        if (hasExistingCard) {
            //show dialog choice to use existing card
            ((Activity)mContext).runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    showChoosePaymentMethodExistingCardDialog(page);
                }
            });
        } else {
            ((Activity)mContext).runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    showChoosePaymentMethodNewCardDialog(page);
                }
            });
        }
    }

    private void showChoosePaymentMethodExistingCardDialog(final ChoosePaymentMethod page) {
        AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
        builder.setTitle("Use Existing Card?");
        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                page.setBillingAddressOption(ChoosePaymentMethod.BillingAddressOption.USE_EXISTING_CARD);
                page.setIsPackageUpdateNeeded(isPackageUpdateNeeded(page.getProvince().get(),
                                                                    convertState(page.getAddressState())));
                page.setSelectedButton(ChoosePaymentMethod.Option.NEXT);
                mCurrentPage = new ConversionPage(page);
                dialog.dismiss();
                getNextPage();
            }
        });

        builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                ((Activity)mContext).runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        showChoosePaymentMethodNewCardDialog(page);
                    }
                });
                dialog.dismiss();
            }
        });

        builder.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                mMainViewCallback.appendInfo("Cancelled Conversion Process!");
                mCurrentPage = null;
            }
        });

        builder.show();
    }

    private void showChoosePaymentMethodNewCardDialog(final ChoosePaymentMethod page) {
        final EditText fullNameEditText = EmmaFormCreator.getFullNameEditText(mContext, null);
        final EditText creditCardNumberEditText = EmmaFormCreator.getCreditCardNumberEditText(mContext, null);
        final EditText creditCardMonthEditText = EmmaFormCreator.getCreditCardMonthEditText(mContext, null);
        final EditText creditCardYearEditText = EmmaFormCreator.getCreditCardYearEditText(mContext, null);
        final CheckBox useExistingAddressCheckBox = EmmaFormCreator.getUseExistingAddressCheckBox(mContext, "Use Existing Address", false);

        LinearLayout layout = new LinearLayout(mContext);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.addView(fullNameEditText);
        layout.addView(creditCardNumberEditText);
        layout.addView(creditCardMonthEditText);
        layout.addView(creditCardYearEditText);
        layout.addView(useExistingAddressCheckBox);

        AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
        builder.setTitle("Choose Payment Method");
        builder.setView(layout);
        builder.setPositiveButton("Submit", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                SecureStringWrapper fullNameWrapper = encrypt(fullNameEditText.getText());
                SecureStringWrapper creditCardNumberWrapper = encrypt(creditCardNumberEditText.getText());
                SecureStringWrapper creditCardMonthWrapper = encrypt(creditCardMonthEditText.getText());
                SecureStringWrapper creditCardYearWrapper = encrypt(creditCardYearEditText.getText());

                page.setCardName(fullNameWrapper);
                page.setCardNumber(creditCardNumberWrapper);
                page.setExpiryMonth(creditCardMonthWrapper);
                page.setExpiryYear(creditCardYearWrapper);
                if (useExistingAddressCheckBox.isChecked()) {
                    page.setBillingAddressOption(ChoosePaymentMethod.BillingAddressOption.USE_SERVICE_ADDRESS);
                    page.setIsPackageUpdateNeeded(isPackageUpdateNeeded(page.getProvince().get(),
                                                                        convertState(page.getAddressState())));
                } else {
                    page.setBillingAddressOption(ChoosePaymentMethod.BillingAddressOption.NEW_BILLING_ADDRESS);
                }

                page.setSelectedButton(ChoosePaymentMethod.Option.NEXT);
                mCurrentPage = new ConversionPage(page);
                dialog.dismiss();
                getNextPage();
            }
        });

        builder.setNegativeButton("Back", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                mMainViewCallback.appendInfo("Pressed back on Choose Payment Method");
                page.setSelectedButton(ChoosePaymentMethod.Option.BACK);
                mCurrentPage = new ConversionPage(page);
                dialog.dismiss();
                getNextPage();
            }
        });

        builder.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                mMainViewCallback.appendInfo("Cancelled Conversion Process!");
                mCurrentPage = null;
            }
        });

        builder.show();
    }

    private void displayBillingAddress(final BillingAddress page) {
        StringBuilder msg = new StringBuilder();
        msg.append("*****Displaying Billing Address*****\n");

        final Map<Integer, SecureStringWrapper> items = new HashMap<>();
        items.put(ConversionFormFields.ADDRESS_LINE.getValue(), page.getAddressLine1And2());
        items.put(ConversionFormFields.CITY.getValue(), page.getCity());
        items.put(ConversionFormFields.STATE.getValue(), page.getState());
        items.put(ConversionFormFields.POSTAL_CODE.getValue(), page.getPostalCode());

        msg.append("Address Line: ")
                .append(page.getAddressLine1And2())
                .append("\n");
        msg.append("City: ")
                .append(page.getCity())
                .append("\n");
        msg.append("State: ")
                .append(page.getState())
                .append("\n");
        msg.append("Zip Code: ")
                .append(page.getPostalCode())
                .append("\n");

        mMainViewCallback.appendInfo(msg.toString());
        //create dialog with the options
        ((Activity)mContext).runOnUiThread(new Runnable() {
            @Override
            public void run() {
                showBillingAddressDialog(page, items);
            }
        });
    }

    private void showBillingAddressDialog(final BillingAddress page, Map<Integer, SecureStringWrapper> items) {
        final EditText addressLineEditText = EmmaFormCreator.getAddressLine1EditText(mContext, decrypt(items.get(ConversionFormFields.ADDRESS_LINE.getValue())));
        final EditText cityEditText = EmmaFormCreator.getCityEditText(mContext, decrypt(items.get(ConversionFormFields.CITY.getValue())));
        final EditText stateEditText = EmmaFormCreator.getStateEditText(mContext, decrypt(items.get(ConversionFormFields.STATE.getValue())));
        final EditText zipCodeEditText = EmmaFormCreator.getZipCodeEditText(mContext, decrypt(items.get(ConversionFormFields.POSTAL_CODE.getValue())));

        LinearLayout layout = new LinearLayout(mContext);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.addView(addressLineEditText);
        layout.addView(cityEditText);
        layout.addView(stateEditText);
        layout.addView(zipCodeEditText);

        AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
        builder.setTitle("Billing Address");
        builder.setView(layout);

        builder.setPositiveButton("Submit", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                SecureStringWrapper addressLineWrapper = encrypt(addressLineEditText.getText());
                SecureStringWrapper cityWrapper = encrypt(cityEditText.getText());
                SecureStringWrapper stateWrapper = encrypt(stateEditText.getText());
                SecureStringWrapper zipCodeWrapper = encrypt(zipCodeEditText.getText());
                SecureStringWrapper countryWrapper = encrypt(ClientInfo.INSTANCE.appRegion());

                page.setAddressLine1And2(addressLineWrapper);
                page.setCity(cityWrapper);
                page.setState(stateWrapper);
                page.setPostalCode(zipCodeWrapper);
                page.setIsPackageUpdateNeeded(isPackageUpdateNeeded(page.getProvince().get(),
                                                                    stateEditText.getText().toString()));
                page.setSelectedButton(BillingAddress.Option.NEXT);
                page.setCountry(countryWrapper);
                mCurrentPage = new ConversionPage(page);
                dialog.dismiss();
                getNextPage();
            }
        });

        builder.setNegativeButton("Back", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                mMainViewCallback.appendInfo("Pressed back on Billing Address");
                page.setSelectedButton(BillingAddress.Option.BACK);
                mCurrentPage = new ConversionPage(page);
                dialog.dismiss();
                getNextPage();
            }
        });

        builder.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                mMainViewCallback.appendInfo("Cancelled Conversion Process!");
                mCurrentPage = null;
            }
        });

        builder.show();
    }

    private void displayConfirmPurchase(final ConfirmPurchase page) {
        StringBuilder msg = new StringBuilder();
        msg.append("*****Displaying Confirm Purchase*****\n");

        msg.append("Advisory Text: ")
                .append(page.quoteAdvisoryText())
                .append("\n");
        msg.append("Description Text: ")
                .append(page.quoteDescription())
                .append("\n");
        msg.append("last4DigitsOfCc: xxxx-xxxx-xxxx-")
                .append(page.last4DigitsOfCc())
                .append("\n");

        final String[] details = new String[2];
        details[0] = page.quoteAdvisoryText();
        details[1] = page.quoteDescription();

        final SecureStringWrapper secureDetails = page.last4DigitsOfCc();

        mMainViewCallback.appendInfo(msg.toString());
        //create dialog with the options
        ((Activity)mContext).runOnUiThread(new Runnable() {
            @Override
            public void run() {
                showConfirmPurchaseDialog(page, details, secureDetails);
            }
        });
    }

    private void showConfirmPurchaseDialog(final ConfirmPurchase page, String[] items, SecureStringWrapper secureItems) {
        AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
        builder.setTitle("Confirm Purchase");
        builder.setMessage(items[0] + "\n\n" + items[1] + "\n\n" + "last4DigitsOfCc: xxxx-xxxx-xxxx-" + decrypt(secureItems).toString());
        //NOTE: we would need a separate textview to use with the last4DigitsOfCc field if we want it secure,
        //ie TextView1.setText(xxxx-xxxx-xxxx-) and TextView2.setText(decrypt(secureItems))
        //for the purpose of this demo app, we are using the alertbuilder and are skipping this step
        builder.setPositiveButton("Continue", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                page.setSelectedButton(ConfirmPurchase.Option.NEXT);
                mCurrentPage = new ConversionPage(page);
                dialog.dismiss();
                getNextPage();
            }
        });

        builder.setNegativeButton("Back", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                mMainViewCallback.appendInfo("Pressed back on Confirm Purchase");
                page.setSelectedButton(ConfirmPurchase.Option.BACK);
                mCurrentPage = new ConversionPage(page);
                dialog.dismiss();
                getNextPage();
            }
        });

        builder.setNeutralButton("Details", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                page.setSelectedButton(ConfirmPurchase.Option.DETAILS);
                mCurrentPage = new ConversionPage(page);
                dialog.dismiss();
                getNextPage();
            }
        });

        builder.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                mMainViewCallback.appendInfo("Cancelled Conversion Process!");
                mCurrentPage = null;
            }
        });

        builder.show();
    }

    private void displayDetailOfCharges(final DetailsOfCharges page) {
        final StringBuilder msg = new StringBuilder();
        msg.append("*****Displaying Detail of Charges*****\n");

        VectorConversionQuoteItem quoteItems = new VectorConversionQuoteItem();
        VectorConversionQuoteItemDetail quoteItemDetails = new VectorConversionQuoteItemDetail();
        if (page.getQuoteList(quoteItems) == Status.OK) {
            for (int i = 0; i < quoteItems.size(); i++) {
                msg.append(quoteItems.at(i).getHeadline())
                        .append("\n");
                if (quoteItems.at(i).getDetailsList(quoteItemDetails) == Status.OK) {
                    for (int j = 0; j < quoteItemDetails.size(); j++) {
                        msg.append(quoteItemDetails.at(j).getQuoteItemDetailLabel())
                                .append("\t\t")
                                .append(quoteItemDetails.at(j).getQuoteItemDetailValue());
                    }
                } else {
                    msg.append("Failed to get details for current quote item\n");
                }
                msg.append("-------------------------------------\n");
            }
        } else {
            msg.append("Failed to get quote items\n");
        }

        mMainViewCallback.appendInfo(msg.toString());
        //create dialog with the options
        ((Activity)mContext).runOnUiThread(new Runnable() {
            @Override
            public void run() {
                showDetailOfChargesDialog(page, msg.toString());
            }
        });
    }

    private void showDetailOfChargesDialog(final DetailsOfCharges page, String msg) {
        AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
        builder.setTitle("Details of Charge");
        builder.setMessage(msg);
        builder.setPositiveButton("Close", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                mCurrentPage = new ConversionPage(page);
                dialog.dismiss();
                getNextPage();
            }
        });

        builder.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                mCurrentPage = new ConversionPage(page);
                dialog.dismiss();
                getNextPage();
            }
        });

        builder.show();
    }

    private void displayCreateBillingCredentials(final CreateBillingCredentials page) {
        StringBuilder msg = new StringBuilder();
        msg.append("*****Displaying Create Billing Credentials*****\n");

        mMainViewCallback.appendInfo(msg.toString());
        //create dialog with the options
        ((Activity)mContext).runOnUiThread(new Runnable() {
            @Override
            public void run() {
                showCreateBillingCredentialsDialog(page, page.getUserName());
            }
        });
    }

    private void showCreateBillingCredentialsDialog(final CreateBillingCredentials page, SecureStringWrapper username) {
        final EditText userNameEditText = EmmaFormCreator.getUserNameEditText(mContext, decrypt(username));
        final EditText enterPasswordEditText = EmmaFormCreator.getPasswordEditText(mContext, null);
        final EditText reEnterPasswordEditText = EmmaFormCreator.getReEnterPasswordEditText(mContext, null);

        LinearLayout layout = new LinearLayout(mContext);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.addView(userNameEditText);
        layout.addView(enterPasswordEditText);
        layout.addView(reEnterPasswordEditText);

        AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
        builder.setTitle("Create Billing Credentials");
        builder.setView(layout);
        builder.setPositiveButton("Done", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                SecureStringWrapper userNameWrapper = encrypt(userNameEditText.getText());
                SecureStringWrapper enterPasswordWrapper = encrypt(enterPasswordEditText.getText());
                SecureStringWrapper reEnterPasswordWrapper = encrypt(reEnterPasswordEditText.getText());

                page.setUserName(userNameWrapper);
                page.setPassword(enterPasswordWrapper);
                page.setRePassword(reEnterPasswordWrapper);
                page.setSelectedButton(CreateBillingCredentials.Option.DONE);
                mCurrentPage = new ConversionPage(page);
                dialog.dismiss();
                getNextPage();
            }
        });

        builder.setNegativeButton("Skip", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                page.setSelectedButton(CreateBillingCredentials.Option.SKIP);
                mCurrentPage = new ConversionPage(page);
                dialog.dismiss();
                getNextPage();
            }
        });

        builder.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                mMainViewCallback.appendInfo("Cancelled Conversion Process!");
                mCurrentPage = null;
            }
        });

        builder.show();
    }

    private void displayAccountLogInPage(final AccountLogIn page) {
        StringBuilder msg = new StringBuilder();
        msg.append("*****Displaying Account Login*****\n");

        mMainViewCallback.appendInfo(msg.toString());
        //create dialog with the options
        ((Activity)mContext).runOnUiThread(new Runnable() {
            @Override
            public void run() {
                showAccountLogInDialog(page);
            }
        });
    }

    private void showAccountLogInDialog(final AccountLogIn page) {
        //LPZ option
        final EditText lastNameEditText = EmmaFormCreator.getLastNameEditText(mContext, null);
        final EditText phoneNumberEditText = EmmaFormCreator.getPhoneNumberEditText(mContext, null);
        final EditText zipCodeEditText = EmmaFormCreator.getZipCodeEditText(mContext, null);

        LinearLayout lpzLayout = new LinearLayout(mContext);
        lpzLayout.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1));
        lpzLayout.setOrientation(LinearLayout.VERTICAL);
        lpzLayout.addView(lastNameEditText);
        lpzLayout.addView(phoneNumberEditText);
        lpzLayout.addView(zipCodeEditText);

        //Login option
        final EditText userNameEditText = EmmaFormCreator.getUserNameEditText(mContext, null);
        final EditText passwordEditText = EmmaFormCreator.getPasswordEditText(mContext, null);

        LinearLayout loginLayout = new LinearLayout(mContext);
        loginLayout.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1));
        loginLayout.setOrientation(LinearLayout.VERTICAL);
        loginLayout.addView(userNameEditText);
        loginLayout.addView(passwordEditText);

        //Add to main layout
        LinearLayout layout = new LinearLayout(mContext);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.addView(lpzLayout);
        layout.addView(loginLayout);

        AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
        builder.setTitle("Account Login");
        builder.setView(layout);
        builder.setPositiveButton("Done", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                boolean isLPZFilled = !lastNameEditText.getText().toString().isEmpty()
                        && !phoneNumberEditText.getText().toString().isEmpty()
                        && !zipCodeEditText.getText().toString().isEmpty();

                boolean isUsernamePasswordFilled = !userNameEditText.getText().toString().isEmpty()
                        && !passwordEditText.getText().toString().isEmpty();

                if (isUsernamePasswordFilled) {
                    SecureStringWrapper userNameWrapper = encrypt(userNameEditText.getText());
                    SecureStringWrapper passwordWrapper = encrypt(passwordEditText.getText());

                    page.setUsername(userNameWrapper);
                    page.setPassword(passwordWrapper);
                } else if (isLPZFilled) {
                    SecureStringWrapper lastNameWrapper = encrypt(lastNameEditText.getText());
                    SecureStringWrapper phoneNumberWrapper = encrypt(phoneNumberEditText.getText());
                    SecureStringWrapper zipCodeWrapper = encrypt(zipCodeEditText.getText());

                    page.setLastName(lastNameWrapper);
                    page.setPhoneNumber(phoneNumberWrapper);
                    page.setZipCode(zipCodeWrapper);
                } else {
                    //invalid
                    ((Activity)mContext).runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(mContext, "Please fill out only 1 option", Toast.LENGTH_SHORT);
                        }
                    });
                    return;
                }

                page.setSelectedButton(AccountLogIn.Option.NEXT);
                mCurrentPage = new ConversionPage(page);
                dialog.dismiss();
                getNextPage();
            }
        });

        builder.setNegativeButton("Back", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                page.setSelectedButton(AccountLogIn.Option.BACK);
                mCurrentPage = new ConversionPage(page);
                dialog.dismiss();
                getNextPage();
            }
        });

        builder.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                mMainViewCallback.appendInfo("Cancelled Conversion Process!");
                mCurrentPage = null;
            }
        });

        builder.show();
    }

    private void displayAccountSettingsPage(final AccountSettings page) {
        StringBuilder msg = new StringBuilder();
        msg.append("*****Displaying Account Settings*****\n");

        mMainViewCallback.appendInfo(msg.toString());

        final Map<Integer, SecureStringWrapper> items = new HashMap<>();
        items.put(ConversionFormFields.CREDIT_CARD_FIRST_NAME.getValue(), page.getFirstName());
        items.put(ConversionFormFields.CREDIT_CARD_LAST_NAME.getValue(), page.getLastName());
        items.put(ConversionFormFields.CREDIT_CARD_DIGITS.getValue(), page.getLast4DigitsOfCc());

        msg.append("First Name on Card: ")
                .append(items.get(ConversionFormFields.CREDIT_CARD_FIRST_NAME));
        msg.append("Last Name on Card: ")
                .append(items.get(ConversionFormFields.CREDIT_CARD_LAST_NAME));
        msg.append("Last 4 digits of Card: ")
                .append(items.get(ConversionFormFields.CREDIT_CARD_DIGITS));

        mMainViewCallback.appendInfo(msg.toString());

        //create dialog with the options
        ((Activity)mContext).runOnUiThread(new Runnable() {
            @Override
            public void run() {
                showAccountSettingsDialog(page, items);
            }
        });
    }

    private void showAccountSettingsDialog(final AccountSettings page, final Map<Integer, SecureStringWrapper> items) {
        final TextView accountFirstNameTextView = EmmaFormCreator.getAccountNameTextView(mContext, decrypt(items.get(ConversionFormFields.CREDIT_CARD_FIRST_NAME.getValue())));
        final TextView accountLastNameTextView = EmmaFormCreator.getAccountNameTextView(mContext, decrypt(items.get(ConversionFormFields.CREDIT_CARD_LAST_NAME.getValue())));
        final TextView cardDigitsTextView = EmmaFormCreator.getCardDigitsTextView(mContext, decrypt(items.get(ConversionFormFields.CREDIT_CARD_DIGITS.getValue())));

        LinearLayout layout = new LinearLayout(mContext);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.addView(accountFirstNameTextView);
        layout.addView(accountLastNameTextView);
        layout.addView(cardDigitsTextView);

        AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
        builder.setTitle("Account Settings");
        builder.setMessage("Choose to edit account info or go back");
        builder.setView(layout);
        builder.setPositiveButton("Edit Account Info", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                page.setOption(AccountSettings.Option.EDIT_ACCOUNT_INFO);
                mCurrentPage = new ConversionPage(page);
                dialog.dismiss();
                getNextPage();
            }
        });

        builder.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                mMainViewCallback.appendInfo("Cancelled Conversion Process!");
                mCurrentPage = null;
            }
        });

        builder.show();
    }

    private void displayEditAccountInformationPage(final EditAccountInformation page) {
        StringBuilder msg = new StringBuilder();
        msg.append("*****Edit Account Information*****\n");

        mMainViewCallback.appendInfo(msg.toString());

        final Map<Integer, SecureStringWrapper> items = new HashMap<>();
        items.put(ConversionFormFields.FIRST_NAME.getValue(), page.getFirstName());
        items.put(ConversionFormFields.LAST_NAME.getValue(), page.getLastName());
        items.put(ConversionFormFields.PHONE_NUMBER.getValue(), page.getPhoneNumber());
        items.put(ConversionFormFields.EMAIL.getValue(), page.getEmailAddress());
        items.put(ConversionFormFields.ADDRESS_LINE.getValue(), page.getAddressLine1And2());
        items.put(ConversionFormFields.CITY.getValue(), page.getCity());
        items.put(ConversionFormFields.STATE.getValue(), page.getState());
        items.put(ConversionFormFields.POSTAL_CODE.getValue(), page.getPostalCode());

        msg.append("First Name: ")
                .append(page.getFirstName())
                .append("\n");
        msg.append("Last Name: ")
                .append(page.getLastName())
                .append("\n");
        msg.append("Phone Number: ")
                .append(page.getPhoneNumber())
                .append("\n");
        msg.append("Email: ")
                .append(page.getEmailAddress())
                .append("\n");
        msg.append("Address Line: ")
                .append(page.getAddressLine1And2())
                .append("\n");
        msg.append("City: ")
                .append(page.getCity())
                .append("\n");
        msg.append("State: ")
                .append(page.getState())
                .append("\n");
        msg.append("Zip Code: ")
                .append(page.getPostalCode())
                .append("\n");

        mMainViewCallback.appendInfo(msg.toString());

        //create dialog with the options
        ((Activity)mContext).runOnUiThread(new Runnable() {
            @Override
            public void run() {
                showEditAccountInformationDialog(page, items);
            }
        });
    }

    private void showEditAccountInformationDialog(final EditAccountInformation page, final Map<Integer, SecureStringWrapper> items) {
        final EditText firstNameEditText = EmmaFormCreator.getFirstNameEditText(mContext, decrypt(items.get(ConversionFormFields.FIRST_NAME.getValue())));
        final EditText lastNameEditText = EmmaFormCreator.getLastNameEditText(mContext, decrypt(items.get(ConversionFormFields.LAST_NAME.getValue())));
        final EditText phoneNumberEditText = EmmaFormCreator.getPhoneNumberEditText(mContext, decrypt(items.get(ConversionFormFields.PHONE_NUMBER.getValue())));
        final EditText emailEditText = EmmaFormCreator.getEmailEditText(mContext, decrypt(items.get(ConversionFormFields.EMAIL.getValue())));
        final EditText addressLineEditText = EmmaFormCreator.getAddressLine1EditText(mContext, decrypt(items.get(ConversionFormFields.ADDRESS_LINE.getValue())));
        final EditText cityEditText = EmmaFormCreator.getCityEditText(mContext, decrypt(items.get(ConversionFormFields.CITY.getValue())));
        final EditText stateEditText = EmmaFormCreator.getStateEditText(mContext, decrypt(items.get(ConversionFormFields.STATE.getValue())));
        final EditText zipCodeEditText = EmmaFormCreator.getZipCodeEditText(mContext, decrypt(items.get(ConversionFormFields.POSTAL_CODE.getValue())));

        LinearLayout layout = new LinearLayout(mContext);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.addView(firstNameEditText);
        layout.addView(lastNameEditText);
        layout.addView(phoneNumberEditText);
        layout.addView(emailEditText);
        layout.addView(addressLineEditText);
        layout.addView(cityEditText);
        layout.addView(stateEditText);
        layout.addView(zipCodeEditText);

        AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
        builder.setTitle("Edit Account Info");
        builder.setView(layout);
        builder.setPositiveButton("Save", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                SecureStringWrapper firstNameWrapper = encrypt(firstNameEditText.getText());
                SecureStringWrapper lastNameWrapper = encrypt(lastNameEditText.getText());
                SecureStringWrapper phoneNumberWrapper = encrypt(phoneNumberEditText.getText());
                SecureStringWrapper emailWrapper = encrypt(emailEditText.getText());
                SecureStringWrapper addressLineWrapper = encrypt(addressLineEditText.getText());
                SecureStringWrapper cityWrapper = encrypt(cityEditText.getText());
                SecureStringWrapper stateWrapper = encrypt(stateEditText.getText());
                SecureStringWrapper zipCodeWrapper = encrypt(zipCodeEditText.getText());

                page.setFirstName(firstNameWrapper);
                page.setLastName(lastNameWrapper);
                page.setPhoneNumber(phoneNumberWrapper);
                page.setEmailAddress(emailWrapper);
                page.setAddressLine1And2(addressLineWrapper);
                page.setCity(cityWrapper);
                page.setState(stateWrapper);
                page.setPostalCode(zipCodeWrapper);
                page.setSelectedButton(EditAccountInformation.Option.NEXT);
                mCurrentPage = new ConversionPage(page);
                dialog.dismiss();
                getNextPage();
            }
        });

        builder.setNegativeButton("Back", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                mMainViewCallback.appendInfo("Pressed back on Confirm Info");
                page.setSelectedButton(EditAccountInformation.Option.BACK);
                mCurrentPage = new ConversionPage(page);
                dialog.dismiss();
                getNextPage();
            }
        });

        builder.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                mMainViewCallback.appendInfo("Cancelled Conversion Process!");
                mCurrentPage = null;
            }
        });

        builder.show();
    }

    private void displayEditBillingInformationPage(final EditBillingInformation page) {
        StringBuilder msg = new StringBuilder();
        msg.append("*****Edit Account Information*****\n");

        mMainViewCallback.appendInfo(msg.toString());

        final boolean hasExistingCard = page.hasExistingCard();

        ((Activity)mContext).runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(mContext, "Edit Billing Information page has been removed from blueprint", Toast.LENGTH_SHORT);
                if (hasExistingCard) {
                    //show dialog choice to use existing card
                    ((Activity)mContext).runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            showChoosePaymentMethodExistingCardDialog(page);
                        }
                    });
                } else {
                    ((Activity)mContext).runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            showChoosePaymentMethodNewCardDialog(page);
                        }
                    });
                }
            }
        });
    }


    private void displayEditBillingAddressPage(final EditBillingAddress page) {
        StringBuilder msg = new StringBuilder();
        msg.append("*****Displaying Edit Billing Address*****\n");

        final Map<Integer, SecureStringWrapper> items = new HashMap<>();
        items.put(ConversionFormFields.ADDRESS_LINE.getValue(), page.getAddressLine1And2());
        items.put(ConversionFormFields.CITY.getValue(), page.getCity());
        items.put(ConversionFormFields.STATE.getValue(), page.getState());
        items.put(ConversionFormFields.POSTAL_CODE.getValue(), page.getPostalCode());

        msg.append("Address Line: ")
                .append(page.getAddressLine1And2())
                .append("\n");
        msg.append("City: ")
                .append(page.getCity())
                .append("\n");
        msg.append("State: ")
                .append(page.getState())
                .append("\n");
        msg.append("Zip Code: ")
                .append(page.getPostalCode())
                .append("\n");

        mMainViewCallback.appendInfo(msg.toString());
        //create dialog with the options
        ((Activity)mContext).runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(mContext, "Edit Billing Address page has been removed from blueprint", Toast.LENGTH_LONG);
                showBillingAddressDialog(page, items);
            }
        });
    }

    private String getProvinceString(ConversionProvince province) {
        if (province == ConversionProvince.Quebec) {
            return "Quebec";
        } else if (province == ConversionProvince.RestOfCanada) {
            return "Rest Of Canada";
        } else {
            return "US";
        }
    }
}
