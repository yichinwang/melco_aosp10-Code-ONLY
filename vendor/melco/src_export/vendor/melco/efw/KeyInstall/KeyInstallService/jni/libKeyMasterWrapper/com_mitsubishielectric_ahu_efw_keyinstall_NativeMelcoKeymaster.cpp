/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "com_mitsubishielectric_ahu_efw_keyinstall_NativeMelcoKeymaster.h"

#include <string>
#include <iostream>
#include <iterator>

#include "KeyMasterWrapper.h"

using com::mitsubishielectric::ahu::libkeymasterwrapper::KeyMasterWrapper;
using com::mitsubishielectric::ahu::libkeymasterwrapper::Purpose;
using com::mitsubishielectric::ahu::libkeymasterwrapper::Algorithm;

namespace {
    const std::string OK_JAVA_RET_CODE = "OK";
    const std::string INTERNAL_KEYMASTER_ERROR_JAVA_RET_CODE = "INTERNAL_KEYMASTER_ERROR";

    const std::string javaKeyMasterClass{"com/mitsubishielectric/ahu/efw/keyinstall/NativeMelcoKeymaster"};
    const std::string javaKeyMasterReturnCode{javaKeyMasterClass + "$ReturnCode"};
    const std::string javaKeyMasterReturnCodeStatic{"L" + javaKeyMasterReturnCode + ";"};

    const std::string javaKeyMasterState{javaKeyMasterClass + "$State"};
    const std::string javaKeyMasterPurpose{javaKeyMasterClass + "$Purpose"};
    const std::string javaKeyMasterAlgorithm{javaKeyMasterClass + "$Algorithm"};

    const std::string javaKeyMasterConstructor{"(L" + javaKeyMasterClass + ";" +
                "JL" + javaKeyMasterClass + "$ReturnCode;[B)V"};

    const char *initSignature = "<init>";
    const char *ordinalName = "ordinal";
    const char *ordinalCode = "()I";
}

static const std::string getJavaReturnCodeField(const uint32_t retcode)
{
    std::string javaRetCode = INTERNAL_KEYMASTER_ERROR_JAVA_RET_CODE;
    switch (retcode)
    {
        case 0U:
            javaRetCode = OK_JAVA_RET_CODE;
        break;
        default:
            javaRetCode = INTERNAL_KEYMASTER_ERROR_JAVA_RET_CODE;
        break;
    }
    return javaRetCode;
}

static jobject constructJavaReturnCode(JNIEnv* env, const uint32_t retcode)
{
    const jclass cls = env->FindClass(javaKeyMasterReturnCode.c_str());
    const jfieldID fid = env->GetStaticFieldID(cls, getJavaReturnCodeField(retcode).c_str(),
                                               javaKeyMasterReturnCodeStatic.c_str());
    jobject obj = env->GetStaticObjectField(cls, fid);
    return obj;
}

static jobject constructJavaObj(JNIEnv* env, jobject jthis, const int64_t operationHandle,
                       const uint32_t retcode, const std::vector<int8_t>& data)
{
    const jclass cls = env->FindClass(javaKeyMasterState.c_str());
    const jmethodID con = env->GetMethodID(cls, initSignature, javaKeyMasterConstructor.c_str());

    jbyteArray outputData = nullptr;
    if (!data.empty())
    {
        outputData = env->NewByteArray(static_cast<jsize>(data.size()));
        env->SetByteArrayRegion(outputData, 0U, static_cast<jsize>(data.size()),
                                reinterpret_cast<const jbyte*>(data.data()));
    }

    jobject obj = env->NewObject(cls, con, jthis, static_cast<jlong>(operationHandle),
                                 constructJavaReturnCode(env, retcode), outputData);
    return obj;
}

JNIEXPORT jobject JNICALL Java_com_mitsubishielectric_ahu_efw_keyinstall_NativeMelcoKeymaster_n_1begin
    (JNIEnv* env, jclass object, jobject jalgorithm, jbyteArray jkblob, jobject jpurpose,
     jbyteArray jnonce)
{
    int64_t operationHandle = 0;
    std::vector<int8_t> kblob;
    std::vector<int8_t> nonce;
    jbyte* kbmem = nullptr;
    jbyte* noncemem = nullptr;
    jsize noncemem_len = 0U;
    jsize kbmem_len = 0U;
    uint32_t returnCode = 0U;
    KeyMasterWrapper keyMasterWrapper;

    if ((jalgorithm != nullptr) && (jpurpose != nullptr))
    {
        const jmethodID midOrdinal = env->GetMethodID(env->FindClass(javaKeyMasterPurpose.c_str()),
                                                      ordinalName, ordinalCode);
        const jint purpose =  env->CallIntMethod(jpurpose, midOrdinal);

        const jmethodID alOrdinal = env->GetMethodID(env->FindClass(javaKeyMasterAlgorithm.c_str()),
                                                     ordinalName, ordinalCode);
        const jint algorithm = env->CallIntMethod(jalgorithm, alOrdinal);

        if (jkblob != nullptr)
        {
            kbmem = env->GetByteArrayElements(jkblob, NULL);
            kbmem_len = env->GetArrayLength(jkblob);
            kblob.insert(kblob.begin(), &kbmem[0U], &kbmem[static_cast<uint32_t>(kbmem_len)]);
        }

        if (jnonce != nullptr)
        {
            noncemem_len = env->GetArrayLength(jnonce);
            noncemem = env->GetByteArrayElements(jnonce, NULL);
            nonce.insert(nonce.begin(), &noncemem[0U],
                    &noncemem[static_cast<uint32_t>(noncemem_len)]);
        }

        returnCode = keyMasterWrapper.begin(static_cast<Algorithm>(algorithm),
                                            static_cast<Purpose>(purpose),
                                            kblob, nonce, operationHandle);
    }

    if (kbmem != nullptr)
    {
        env->ReleaseByteArrayElements(jkblob, kbmem, JNI_ABORT);
    }
    if (noncemem != nullptr)
    {
        env->ReleaseByteArrayElements(jnonce, noncemem, JNI_ABORT);
    }

    return constructJavaObj(env, object, operationHandle, returnCode, nonce);
}

JNIEXPORT jobject JNICALL Java_com_mitsubishielectric_ahu_efw_keyinstall_NativeMelcoKeymaster_n_1update
    (JNIEnv* env, jclass object, jlong jkmhandle, jbyteArray jinputData)
{
    std::vector<int8_t> inputData;
    std::vector<int8_t> outputData;
    size_t inputdatamem_len = 0U;
    jbyte* inputdatamem = nullptr;
    uint32_t returnCode = 0U;
    int64_t inputConsumed = 0;
    KeyMasterWrapper keyMasterWrapper;

    if (jinputData != nullptr)
    {
        inputdatamem_len = env->GetArrayLength(jinputData);
        inputdatamem = env->GetByteArrayElements(jinputData, NULL);
        inputData.insert(inputData.begin(), &inputdatamem[0U],
                &inputdatamem[static_cast<uint32_t>(inputdatamem_len)]);
    }

    returnCode = keyMasterWrapper.update(static_cast<int64_t>(jkmhandle), inputData,
                                         inputConsumed, outputData);

    if (inputdatamem != nullptr)
    {
        env->ReleaseByteArrayElements(jinputData, inputdatamem, JNI_ABORT);
    }

    return constructJavaObj(env, object, 0, returnCode, outputData);
}

JNIEXPORT jobject JNICALL Java_com_mitsubishielectric_ahu_efw_keyinstall_NativeMelcoKeymaster_n_1finish
    (JNIEnv* env, jclass object, jlong jkmhandle, jbyteArray jsignature)
{

    std::vector<int8_t> inputData;
    std::vector<int8_t> signature;
    std::vector<int8_t> outputData;
    size_t signaturemem_len = 0U;
    jbyte* signaturemem = nullptr;
    uint32_t returnCode = 0U;
    KeyMasterWrapper keyMasterWrapper;

    if (jsignature != nullptr)
    {
        signaturemem_len = env->GetArrayLength(jsignature);
        signaturemem = env->GetByteArrayElements(jsignature, NULL);
        signature.insert(signature.begin(), &signaturemem[0U],
                &signaturemem[static_cast<uint32_t>(signaturemem_len)]);
    }

    returnCode = keyMasterWrapper.finish(static_cast<int64_t>(jkmhandle), inputData,
                                         signature, outputData);

    if (signaturemem != nullptr)
    {
        env->ReleaseByteArrayElements(jsignature, signaturemem, JNI_ABORT);
    }

    return constructJavaObj(env, object, 0, returnCode, outputData);
}

JNIEXPORT jobject JNICALL Java_com_mitsubishielectric_ahu_efw_keyinstall_NativeMelcoKeymaster_n_1abort
  (JNIEnv* env, jclass object, jlong jkmhandle)
{
    std::vector<int8_t> outputData;
    KeyMasterWrapper keyMasterWrapper;
    uint32_t returnCode = keyMasterWrapper.abort(static_cast<int64_t>(jkmhandle));
    return constructJavaObj(env, object, 0, returnCode, outputData);
}
