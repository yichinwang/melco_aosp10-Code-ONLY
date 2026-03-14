/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "AudioResampler"
#define LOG_NDEBUG 0

#include "AudioResampler.h"
#include <log/log.h>

//#define VERY_VERY_VERBOSE_LOGGING
#ifdef VERY_VERY_VERBOSE_LOGGING
#define ALOGVV ALOGV
#else
#define ALOGVV(a...) ((void)0)
#endif

//256 is the size in frames of data block for signal processing
const uint16_t AudioResampler::BUFFER_SZ_FLOAT_MONO_16 = 256;
//768 is the size in frames of data block for signal processing converted to 48kHz mono
const uint16_t AudioResampler::BUFFER_SZ_FLOAT_MONO_48 = BUFFER_SZ_FLOAT_MONO_16 * 3;
//1536 is the size in frames of data block for signal processing converted to 48kHz stereo
const uint16_t AudioResampler::BUFFER_SZ_FLOAT_STEREO_48 = BUFFER_SZ_FLOAT_MONO_48 * 2;

void AudioResampler::init() {
    Init_SRC48_16();
}

void AudioResampler::mono16k16bitToStereo48k16bit(short* dst, const short* src) {
    float bufferFloat16Mono[BUFFER_SZ_FLOAT_MONO_16] = {0};
    float bufferFloat48Mono[BUFFER_SZ_FLOAT_MONO_48] = {0};
    float bufferFloat48MonoToStereo[BUFFER_SZ_FLOAT_STEREO_48] = {0};

    ALOGVV(__func__);

    copyFromInt16ToFloat(bufferFloat16Mono, src, BUFFER_SZ_FLOAT_MONO_16);
    UpSample16_48(bufferFloat16Mono, bufferFloat48Mono, ID_US_MICOUT, BUFFER_SZ_FLOAT_MONO_16);
    upmixFloatFromMonoToStereo(bufferFloat48MonoToStereo, bufferFloat48Mono,
                               BUFFER_SZ_FLOAT_MONO_48);
    copyFromFloatToInt16(dst, bufferFloat48MonoToStereo, BUFFER_SZ_FLOAT_STEREO_48);
}

void AudioResampler::stereo48k16bitToMono16k16bit(short* dst, const short* src)
{
    float bufferFloat48Stereo[BUFFER_SZ_FLOAT_STEREO_48] = {0};
    float bufferFloat48Mono[BUFFER_SZ_FLOAT_MONO_48] = {0};
    float bufferFloat16Mono[BUFFER_SZ_FLOAT_MONO_16] = {0};

    ALOGVV(__func__);

    copyFromInt16ToFloat(bufferFloat48Stereo, src, BUFFER_SZ_FLOAT_STEREO_48);
    downmixFloatFromStereoToMono(bufferFloat48Mono, bufferFloat48Stereo,
                                     BUFFER_SZ_FLOAT_MONO_48);

    DownSample48_16(bufferFloat48Mono, bufferFloat16Mono, ID_DS_MIC1, BUFFER_SZ_FLOAT_MONO_48,
                    LIMIT_16BIT);
    copyFromFloatToInt16(dst, bufferFloat16Mono, BUFFER_SZ_FLOAT_MONO_16);
}

void AudioResampler::mono16k16bitToMono48k16bit(short* dst, const short* src) {

    float bufferFloat16Mono[BUFFER_SZ_FLOAT_MONO_16] = {0};
    float bufferFloat48Mono[BUFFER_SZ_FLOAT_MONO_48] = {0};

    ALOGVV(__func__);

    copyFromInt16ToFloat(bufferFloat16Mono, src, BUFFER_SZ_FLOAT_MONO_16);
    UpSample16_48(bufferFloat16Mono, bufferFloat48Mono, ID_US_MICOUT, BUFFER_SZ_FLOAT_MONO_16);
    copyFromFloatToInt16(dst, bufferFloat48Mono, BUFFER_SZ_FLOAT_MONO_48);
}

void AudioResampler::mono48k16bitToMono16k16bit(short* dst, const short* src) {
    float bufferFloat48Mono[BUFFER_SZ_FLOAT_MONO_48] = {0};
    float bufferFloat16Mono[BUFFER_SZ_FLOAT_MONO_16] = {0};

    ALOGVV(__func__);

    copyFromInt16ToFloat(bufferFloat48Mono, src, BUFFER_SZ_FLOAT_MONO_48);

    DownSample48_16(bufferFloat48Mono, bufferFloat16Mono, ID_DS_MIC1, BUFFER_SZ_FLOAT_MONO_48,
                    LIMIT_16BIT);
    copyFromFloatToInt16(dst, bufferFloat16Mono, BUFFER_SZ_FLOAT_MONO_16);
}


void AudioResampler::copyFromFloatToInt16(int16_t* dst, const float* src, size_t count) {
    while (count--) {
        *dst++ = clamp16FromFloat(*src++);
    }
}

void AudioResampler::copyFromInt16ToFloat(float* dst, const int16_t* src, size_t count) {
    while (count--) {
        *dst++ = floatFromInt16(*src++);
    }
}

void AudioResampler::downmixInt16FromStereoToMono(int16_t* dst, const int16_t* src, size_t count) {
    while (count--) {
        *dst++ = (int16_t)(((int32_t)src[0] + (int32_t)src[1]) >> 1);
        src += 2;
    }
}

void AudioResampler::upmixInt16FromMonoToStereo(int16_t* dst, const int16_t* src, size_t count) {
    while (count--) {
        int32_t temp = *src++;
        dst[0] = temp;
        dst[1] = temp;
        dst += 2;
    }
}

void AudioResampler::copyFromFloatToPacked24(uint8_t* dst, const float* src, size_t count) {
    while (count--) {
        int32_t ival = clamp24FromFloat(*src++);
        *dst++ = ival;
        *dst++ = ival >> 8;
        *dst++ = ival >> 16;
    }
}

void AudioResampler::copyFromPacked24ToFloat(float* dst, const uint8_t* src, size_t count) {
    while (count--) {
        *dst++ = floatFromPacked24(src);
        src += 3;
    }
}

void AudioResampler::copyFromInt16ToPacked24(uint8_t* dst, const int16_t* src, size_t count) {
    while (count--) {
        *dst++ = 0;
        *dst++ = *src;
        *dst++ = *src++ >> 8;
    }
}

void AudioResampler::copyFromPacked24ToInt16(int16_t* dst, const uint8_t* src, size_t count) {
    while (count--) {
        *dst++ = src[1] | (src[2] << 8);
        src += 3;
    }
}

void AudioResampler::downmixFloatFromStereoToMono(float* dst, const float* src, size_t frames) {
    while (frames--) {
        *dst++ = (src[0] + src[1]) * 0.5;
        src += 2;
    }
}

void AudioResampler::upmixFloatFromMonoToStereo(float* dst, const float* src, size_t frames) {
    while (frames--) {
        float temp = *src++;
        dst[0] = temp;
        dst[1] = temp;
        dst += 2;
    }
}

inline int32_t AudioResampler::clamp24FromFloat(float f) {
    static const float scale = (float)(1 << 23);
    static const float limpos = 0x7fffff / scale;
    static const float limneg = -0x800000 / scale;

    if (f <= limneg) {
        return -0x800000;
    }
    else if (f >= limpos) {
        return 0x7fffff;
    }
    f *= scale;
    /* integer conversion is through truncation (though int to float is not).
     * ensure that we round to nearest, ties away from 0.
     */
    return f > 0 ? f + 0.5 : f - 0.5;
}

inline int32_t AudioResampler::int32FromPacked24(const uint8_t* packed24) {
    /* convert to 32b */
    return (packed24[0] << 8) | (packed24[1] << 16) | (packed24[2] << 24);
}

inline float AudioResampler::floatFromInt32(int32_t ival) {
    static const float scale = 1. / (float)(1UL << 31);

    return ival * scale;
}

inline float AudioResampler::floatFromPacked24(const uint8_t* packed24) {
    return floatFromInt32(int32FromPacked24(packed24));
}

inline int16_t AudioResampler::clamp16FromFloat(float f) {
    /* Offset is used to expand the valid range of [-1.0, 1.0) into the 16 lsbs of the
     * floating point significand. The normal shift is 3<<22, but the -15 offset
     * is used to multiply by 32768.
     */
    static const float offset = (float)(3 << (22 - 15));
    /* zero = (0x10f << 22) =  0x43c00000 (not directly used) */
    static const int32_t limneg = (0x10f << 22) /*zero*/ - 32768; /* 0x43bf8000 */
    static const int32_t limpos = (0x10f << 22) /*zero*/ + 32767; /* 0x43c07fff */

    union {
        float f;
        int32_t i;
    } u;

    u.f = f + offset; /* recenter valid range */
    /* Now the valid range is represented as integers between [limneg, limpos].
     * Clamp using the fact that float representation (as an integer) is an ordered set.
     */
    if (u.i < limneg)
        u.i = -32768;
    else if (u.i > limpos)
        u.i = 32767;
    return u.i; /* Return lower 16 bits, the part of interest in the significand. */
}

inline float AudioResampler::floatFromInt16(int16_t ival) {
    /* The scale factor is the reciprocal of the nominal 16 bit integer
     * half-sided range (32768).
     *
     * Since the scale factor is a power of 2, the scaling is exact, and there
     * is no rounding due to the multiplication - the bit pattern is preserved.
     */
    static const float scale = 1. / (float)(1UL << 15);

    return ival * scale;
}
