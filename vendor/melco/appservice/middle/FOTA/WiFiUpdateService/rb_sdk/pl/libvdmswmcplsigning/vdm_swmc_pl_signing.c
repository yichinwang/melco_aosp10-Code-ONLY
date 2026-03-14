/*
 *******************************************************************************
 *
 * vdm_swmc_pl_signing.c
 *
 * Copyright (c) 1999-2018 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*!
 *******************************************************************************
 * \file vdm_swmc_pl_signing.c
 *
 * \brief stub implementation of inventory signing function
 *******************************************************************************
 */
#include <android/log.h>
#include <libxml/parser.h>
#include <libxml/tree.h>
#include <vdm_pl_alloc.h>
#include <vdm_pl_string.h>
#include <vdm_pl_string_utils.h>
#include "vdm_swmc_pl_signing.h"
#include "vdm_utl_logger.h"
#include "vdm_components.h"
#include <jni.h>
#include <jni/vdm_jni_utils.h>
#include <jni/vdm_jni_logcat.h>
#include <string.h>

#define VDM_COMPONENT_ID (E_VDM_COMPONENT_CLIENT_PL)

#define DIGEST_LEN 45       // Expected size 44 + 1
#define SIGNATURE_LEN 345   // Expected size 344 + 1
#define CERTIFICATE_LEN 2000

void getSignatureSHA256withRSA(JNIEnv *env, jclass IPLclass, const char *inInventoryData, const xmlChar *out) {
    jmethodID mid = (*env)->GetStaticMethodID(env, IPLclass, "signatureSHA256withRSA", "([B)Ljava/lang/String;");

    // Create byte array for method parameter
    jbyteArray jbIn = (*env)->NewByteArray(env, strlen(inInventoryData));

    // Copy data to jbIn
    (*env)->SetByteArrayRegion(env, jbIn, 0, strlen(inInventoryData), (jbyte*)inInventoryData);

    // Calling getSignatureSHA256withRSA() method
    jstring javastring = (*env)->CallStaticObjectMethod(env, IPLclass, mid, jbIn);

    const char *cstring = (*env)->GetStringUTFChars(env, javastring, JNI_FALSE);

    if (cstring == NULL) {
        LOGV("*cstring is null");
        VDM_logError("getSignatureSHA256withRSA: *cstring is null");
    } else {
        LOGV("Signature is %s", cstring);
        VDM_logNotice("getSignatureSHA256withRSA: Signature is %s", cstring);
        strcpy((char *)out, cstring);
    }

    // Releasing resources
    (*env)->DeleteLocalRef(env, jbIn);
    (*env)->ReleaseStringUTFChars(env, javastring, cstring);
}

void getDigestSHA256(JNIEnv *env, jclass IPLclass, const char *inInventoryData, const xmlChar *out) {
    jmethodID mid = (*env)->GetStaticMethodID(env, IPLclass, "digestSHA256", "([B)Ljava/lang/String;");

    // Create byte array for method parameter
    jbyteArray jbIn = (*env)->NewByteArray(env, strlen(inInventoryData));

    // Copy data to jbIn
    (*env)->SetByteArrayRegion(env, jbIn, 0, strlen(inInventoryData), (jbyte*)inInventoryData);

    // Calling digestSHA256() method
    jstring javastring = (*env)->CallStaticObjectMethod(env, IPLclass, mid, jbIn);

    const char *cstring = (*env)->GetStringUTFChars(env, javastring, JNI_FALSE);

    if (cstring == NULL) {
        LOGV("*cstring is null");
        VDM_logError("getDigestSHA256: *cstring is null");
    } else {
        LOGV("Digest is %s", cstring);
        VDM_logNotice("getDigestSHA256: Digest is %s", cstring);
        strcpy((char *)out, cstring);
    }

    // Releasing resources
    (*env)->DeleteLocalRef(env, jbIn);
    (*env)->ReleaseStringUTFChars(env, javastring, cstring);
}

void getX509Certificate(JNIEnv *env, jclass IPLclass, int index, const xmlChar *out) {
    jmethodID mid = (*env)->GetStaticMethodID(env, IPLclass, "getX509Certificate", "(I)Ljava/lang/String;");

    // Calling getX509Certificate() method
    jstring javastring = (*env)->CallStaticObjectMethod(env, IPLclass, mid, index);

    const char *cstring = (*env)->GetStringUTFChars(env, javastring, JNI_FALSE);

    if (cstring == NULL) {
        LOGV("*cstring is null");
        VDM_logError("getX509Certificate checkAlias: *cstring is null");
    } else {
        LOGV("X509Certificate is %s", cstring);
        VDM_logNotice("X509Certificate: Certificate is %s", cstring);
        strcpy((char *)out, cstring);
    }

    // Releasing resources
    (*env)->ReleaseStringUTFChars(env, javastring, cstring);
}

int checkAlias(char *data) {
    if (((data == NULL) || (data[0] == '\0'))) {
        LOGV("checkAlias() data sting null or empty");
        VDM_logError("checkAlias: data sting null or empty");
        return 0;
    } else return 1;
}

int  getX509CertificateChainSize(JNIEnv *env, jclass IPLclass) {
    int size = 0;
    jmethodID mid = (*env)->GetStaticMethodID(env, IPLclass, "getX509CertificateChainSize", "()I");

    if (mid != NULL) {
        // Calling getX509CertificatesLength() method
        jint jsize = (*env)->CallStaticIntMethod(env, IPLclass, mid, JNI_FALSE);
        size = jsize;
    } else {
        LOGV("getX509CertificateChainSize mid is null");
        VDM_logError("getX509CertificateChainSize: getX509CertificateChainSize mid is null");
    }

    LOGV("getX509CertificateChainSize size = %d", size);
    VDM_logNotice("getX509CertificateChainSize: size = %d", size);

    return size;
}

VDM_Error VDM_SWMC_PL_Signing_signInventory(unsigned char *inInventoryData,
        unsigned char **outXMLSignature,
        IU32 *outLength)
{
    int x509CertificateChainSize = 0;
    int resultOutLength;
    unsigned char *resultOutXMLSignature;

    xmlDocPtr doc = xmlNewDoc(BAD_CAST "1.0");
    xmlNodePtr manifest = NULL;
    const xmlChar digestStr[DIGEST_LEN];
    const xmlChar signatureStr[SIGNATURE_LEN];
    const xmlChar x509DataCertificate[CERTIFICATE_LEN];

    JNIEnv *env = JNI_Utils_GetEnv();
    jclass IPLclass = JNI_Utils_GetIplCls();

    if (!inInventoryData) {
        LOGW("Wrong input, inInventoryData passed");
        VDM_logError("VDM_SWMC_PL_Signing_signInventory: Wrong input, inInventoryData passed");
        return VDM_ERR_BAD_INPUT;
    }
    if (!outXMLSignature) {
        LOGW("Wrong input, outXMLSignature passed");
        VDM_logError("VDM_SWMC_PL_Signing_signInventory: Wrong input, outXMLSignature passed");
        return VDM_ERR_BAD_INPUT;
    }
    if (!outLength) {
        LOGW("Wrong input, outLength data passed");
        VDM_logError("VDM_SWMC_PL_Signing_signInventory: Wrong input, outLength data passed");
        return VDM_ERR_BAD_INPUT;
    }

    LOGV("inInventoryData %s", inInventoryData);
    VDM_logNotice("VDM_SWMC_PL_Signing_signInventory: inInventoryData = %s", inInventoryData);
    if (env != NULL) {
        LOGV("env not null");
        VDM_logNotice("VDM_SWMC_PL_Signing_signInventory: env not null");
    } else {
        LOGV("env is null");
        VDM_logError("VDM_SWMC_PL_Signing_signInventory: env is null");
    }
    if (IPLclass != NULL) {
        LOGV("IPLclass not null");
        VDM_logNotice("VDM_SWMC_PL_Signing_signInventory: IPLclass not null");
    } else {
        LOGV("IPLclass is null");
        VDM_logError("VDM_SWMC_PL_Signing_signInventory: IPLclass not null");
    }

    char * rawSWDataTag = "<SWMANIFEST xmlns:ds=\"http://www.w3.org/2000/09/xmldsig#\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:noNamespaceSchemaLocation=\"\"><InventoryData>";
    char * rawSWDataTagEnd = "</InventoryData></SWMANIFEST>";
    char * rawHWDataTag = "<HWMANIFEST xmlns:ds=\"http://www.w3.org/2000/09/xmldsig#\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:noNamespaceSchemaLocation=\"\"><InventoryData>";
    char * rawHWDataTagEnd = "</InventoryData></HWMANIFEST>";

    char * rawSignBeg = "<ds:SignedInfo xmlns:ds=\"http://www.w3.org/2000/09/xmldsig#\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"><ds:CanonicalizationMethod Algorithm=\"http://www.w3.org/TR/2001/REC-xml-c14n-20010315\"></ds:CanonicalizationMethod><ds:SignatureMethod Algorithm=\"http://www.w3.org/2001/04/xmldsig-more#rsa-sha256\"></ds:SignatureMethod><ds:Reference URI=\"\"><ds:Transforms><ds:Transform Algorithm=\"http://www.w3.org/2000/09/xmldsig#enveloped-signature\"></ds:Transform></ds:Transforms><ds:DigestMethod Algorithm=\"http://www.w3.org/2001/04/xmlenc#sha256\"></ds:DigestMethod><ds:DigestValue>";
    char * rawSignEnd = "</ds:DigestValue></ds:Reference></ds:SignedInfo>";

    char * rawDigestag = "</InventoryData><ds:Signature><ds:SignedInfo><ds:CanonicalizationMethod Algorithm=\"http://www.w3.org/TR/2001/REC-xml-c14n-20010315\"/><ds:SignatureMethod Algorithm=\"http://www.w3.org/2001/04/xmldsig-more#rsa-sha256\"/><ds:Reference URI=\"\"><ds:Transforms><ds:Transform Algorithm=\"http://www.w3.org/2000/09/xmldsig#enveloped-signature\"/></ds:Transforms><ds:DigestMethod Algorithm=\"http://www.w3.org/2001/04/xmlenc#sha256\"/><ds:DigestValue>";
    char * rawDigestagEnd ="</ds:DigestValue></ds:Reference></ds:SignedInfo><ds:SignatureValue>";
    char * rawDSigntagEnd = "</ds:SignatureValue><ds:KeyInfo><ds:X509Data>";
    char * rawCertTag = "<ds:X509Certificate>";
    char * rawCertTagEnd = "</ds:X509Certificate>";
    char * endHWTag = "</ds:X509Data></ds:KeyInfo></ds:Signature></HWMANIFEST>";
    char * endSWTag = "</ds:X509Data></ds:KeyInfo></ds:Signature></SWMANIFEST>";

     // Find "RB_AUTO" substring in *inInventoryData and create corresponding manifest
    if (strstr((const char *)inInventoryData, "RB_AUTO") != NULL) {
        LOGV("SW inInventoryData %s", inInventoryData);
        VDM_logError("VDM_SWMC_PL_Signing_signInventory: IPLclass not null");
        char * invData = VDM_PL_strjoin(NULL, rawSWDataTag, inInventoryData, rawSWDataTagEnd, NULL);
        // DigestValue
        getDigestSHA256(env, IPLclass, (const char*)invData, digestStr);

        char * inSignData = VDM_PL_strjoin(NULL, rawSignBeg, digestStr, rawSignEnd, NULL);
        // SignatureValue
        getSignatureSHA256withRSA(env, IPLclass, (const char *)inSignData, signatureStr);
        if (!checkAlias(signatureStr)) {
            LOGV("getSignatureSHA256withRSA return null or empty");
            VDM_logError("VDM_SWMC_PL_Signing_signInventory: getSignatureSHA256withRSA return null or empty");
            return VDM_ERR_INTERNAL;
        }
        char * invDigestData = VDM_PL_strjoin(NULL, rawSWDataTag, inInventoryData, rawDigestag, NULL);
        char * invSignData = VDM_PL_strjoin(NULL, invDigestData, digestStr, rawDigestagEnd, NULL);
        char * invSignInData = VDM_PL_strjoin(NULL, invSignData, signatureStr, rawDSigntagEnd, NULL);

        x509CertificateChainSize = getX509CertificateChainSize(env, IPLclass);
        if (x509CertificateChainSize == 0) {
            LOGV("XMLDSIGN certificate chain size is not valid");
            VDM_logError("VDM_SWMC_PL_Signing_signInventory: XMLDSIGN certificate chain size is not valid");
            return VDM_ERR_INTERNAL;
        }

        char *certChain = NULL;
        for (int i = 0; i < x509CertificateChainSize; i++) {
            getX509Certificate(env, IPLclass, i, x509DataCertificate);
            if (!checkAlias(x509DataCertificate)) {
                LOGV("getX509Certificate return null or empty");
                VDM_logError("VDM_SWMC_PL_Signing_signInventory: getX509Certificate return null or empty");
                return VDM_ERR_INTERNAL;
            }
            char * certData = VDM_PL_strjoin(NULL, rawCertTag, x509DataCertificate, rawCertTagEnd, NULL);
            if (certChain == NULL) {
               certChain = VDM_PL_strjoin(NULL, certData, NULL);
            } else {
                certChain = VDM_PL_strjoin(NULL, certData, certChain, NULL);
            }
        }
        resultOutXMLSignature = VDM_PL_strjoin(NULL, invSignInData, certChain, endSWTag, NULL);
    } else {
        LOGV("HW inInventoryData %s", inInventoryData);
        char * invData = VDM_PL_strjoin(NULL, rawHWDataTag, inInventoryData, rawHWDataTagEnd, NULL);
        // DigestValue
        getDigestSHA256(env, IPLclass, (const char*)invData, digestStr);
        char * inSignData = VDM_PL_strjoin(NULL, rawSignBeg, digestStr, rawSignEnd, NULL);
        // SignatureValue
        getSignatureSHA256withRSA(env, IPLclass, (const char *)inSignData, signatureStr);
        if (!checkAlias(signatureStr)) {
            LOGV("getSignatureSHA256withRSA return null or empty");
            VDM_logError("VDM_SWMC_PL_Signing_signInventory: getSignatureSHA256withRSA return null or empty");
            return VDM_ERR_INTERNAL;
        }
        char * invDigestData = VDM_PL_strjoin(NULL, rawHWDataTag, inInventoryData, rawDigestag, NULL);
        char * invSignData = VDM_PL_strjoin(NULL, invDigestData, digestStr, rawDigestagEnd, NULL);
        char * invSignInData = VDM_PL_strjoin(NULL, invSignData, signatureStr, rawDSigntagEnd, NULL);
        char * certData[3];
        x509CertificateChainSize = getX509CertificateChainSize(env, IPLclass);
        if (x509CertificateChainSize == 0) {
            LOGV("XMLDSIGN certificate chain size is not valid");
            VDM_logError("VDM_SWMC_PL_Signing_signInventory: XMLDSIGN certificate chain size is not valid");
            return VDM_ERR_INTERNAL;
        }
        char *certChain = NULL;
        for (int i = 0; i < x509CertificateChainSize; i++) {
            getX509Certificate(env, IPLclass, i, x509DataCertificate);
            if (!checkAlias(x509DataCertificate)) {
                LOGV("getX509Certificate return null or empty");
                VDM_logError("VDM_SWMC_PL_Signing_signInventory: getX509Certificate return null or empty");
                return VDM_ERR_INTERNAL;
            }
            char * certData = VDM_PL_strjoin(NULL, rawCertTag, x509DataCertificate, rawCertTagEnd, NULL);
            if (certChain == NULL) {
                certChain = VDM_PL_strjoin(NULL, certData, NULL);
            } else {
                certChain = VDM_PL_strjoin(NULL, certData, certChain, NULL);
            }
        }
        resultOutXMLSignature = VDM_PL_strjoin(NULL, invSignInData, certChain, endHWTag, NULL);
    }

    *outXMLSignature = resultOutXMLSignature;
    *outLength = VDM_PL_strlen((const char *)*outXMLSignature);

    LOGV("outXMLSignature: %s", ((char*)(*outXMLSignature)));
    LOGV("outLength: %d", (int)*outLength);

    return VDM_ERR_OK;
}
