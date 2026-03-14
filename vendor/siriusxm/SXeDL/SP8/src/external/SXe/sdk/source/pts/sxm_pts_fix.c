#include <sxm_build.h>
#if SXM_USE_FISHMAP
#include "sxm_pts_fix.h"
#if !SXM_USE_FIX
#include <math.h>
#endif
int sxm_fix_clog2_fix(long long int x) {
    int log = -1;
    long long int shift_x = x;
    if (x < 1)
        return 1;
    while (shift_x != 0) {
        log++;
        shift_x = shift_x >> 1;
    }
    if ((x & (x - 1)) == 0)
        return log;
    else
        return log + 1;
}

SXMFLOAT sxm_fix_granularity_apply(SXM_INT64 value, int granularity) {
#if SXM_USE_FIX
    SXMFLOAT result;
    SXMFLOAT fix_value = sxm_fix_int(value);

    if (granularity == 0)
        return fix_value;
    if (granularity > 0) {
        result = sxm_fix_int(value << granularity);
    }
    else {
        int div = 1 << (granularity * (-1) - 1);
        int fix_div = sxm_fix_int(div);
        result = sxm_fix_div(fix_value, fix_div);
    }
    return result;
#else
    SXMFLOAT granularity_pow;
    if (granularity == 0)
        return (SXMFLOAT)value;
    granularity_pow = (SXMFLOAT)pow(2.0, granularity);
    return (SXMFLOAT)value * granularity_pow;
#endif // SXM_USE_FIX

}
#endif