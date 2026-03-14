/**
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "KeyParamBuilder.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace libkeymasterwrapper {

using ::android::hardware::keymaster::V4_0::KeyParameter;
using ::android::hardware::keymaster::V4_0::Tag;
using ::android::hardware::keymaster::V4_0::PaddingMode;
using ::android::hardware::keymaster::V4_0::Digest;
using ::android::hardware::keymaster::V4_0::BlockMode;
using ::android::hardware::hidl_vec;

namespace {
void setBeginAESEncDecParam(const std::vector<uint8_t>& nonce, hidl_vec<KeyParameter>& beginParams)
{
    std::vector<KeyParameter> params;

    KeyParameter paramPadding;
    paramPadding.tag = Tag::PADDING;
    paramPadding.f.paddingMode = PaddingMode::PKCS7;
    params.push_back(paramPadding);

    KeyParameter paramBlockMode;
    paramBlockMode.tag = Tag::BLOCK_MODE;
    paramBlockMode.f.blockMode = BlockMode::CBC;
    params.push_back(paramBlockMode);

    if (!nonce.empty())
    {
        KeyParameter paramIV;
        paramIV.tag = Tag::NONCE;
        paramIV.blob = hidl_vec<uint8_t>(nonce);
        paramIV.f.paddingMode = PaddingMode::NONE;
        params.push_back(paramIV);
    }

    beginParams = hidl_vec<KeyParameter>(params);
}

void setBeginRSAEncDecParam(hidl_vec<KeyParameter>& beginParams)
{
    std::vector<KeyParameter> params;

    KeyParameter paramPadding;
    paramPadding.tag = Tag::PADDING;
    paramPadding.f.paddingMode = PaddingMode::RSA_PKCS1_1_5_ENCRYPT;
    params.push_back(paramPadding);

    beginParams = hidl_vec<KeyParameter>(params);
}

void setBeginRSASignVerifyParam(hidl_vec<KeyParameter>& beginParams)
{
    std::vector<KeyParameter> params;

    KeyParameter paramPadding;
    paramPadding.tag = Tag::PADDING;
    paramPadding.f.paddingMode = PaddingMode::RSA_PKCS1_1_5_SIGN;
    params.push_back(paramPadding);

    KeyParameter paramDigest;
    paramDigest.tag = Tag::DIGEST;
    paramDigest.f.digest = Digest::SHA_2_256;
    params.push_back(paramDigest);

    beginParams = hidl_vec<KeyParameter>(params);
}
}

void KeyParamBuilder::initOperationParam(const Algorithm algorithm, const Purpose purpose,
                                         const std::vector<uint8_t>& nonce,
                                         hidl_vec<KeyParameter>& beginParams) const
{
    switch (algorithm) {
    case Algorithm::AES:
        switch (purpose) {
        case Purpose::ENCRYPT:
        case Purpose::DECRYPT:
            setBeginAESEncDecParam(nonce, beginParams);
            break;
        default:
            break;
        }
        break;
    case Algorithm::RSA:
        switch (purpose) {
        case Purpose::ENCRYPT:
        case Purpose::DECRYPT:
            setBeginRSAEncDecParam(beginParams);
            break;
        case Purpose::SIGN:
        case Purpose::VERIFY:
            setBeginRSASignVerifyParam(beginParams);
            break;
        default:
            break;
        }
        break;
    default:
        break;
    }
}

} // namespace libkeymasterwrapper
} // namespace ahu
} // namespace mitsubishielectric
} // namespace com
