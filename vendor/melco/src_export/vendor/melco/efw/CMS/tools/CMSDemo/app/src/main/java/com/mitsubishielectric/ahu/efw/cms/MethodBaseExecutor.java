package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.Error.NO_ERROR;

import android.content.Intent;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;

import org.json.JSONObject;

public abstract class MethodBaseExecutor<T, E> implements IMethodExecuteCommand {

    @Override
    public final Intent execute(IConnectionManagementService iCms, JSONObject params, int id) {
        JSONObject result = null;
        Error error;

        Status<T> parseStatus = parse(params);
        if (parseStatus.getError() == NO_ERROR) {

            Status<E> invokeCmsMethodStatus = invokeCmsMethod(iCms, parseStatus.getData());
            if (invokeCmsMethodStatus.getError() == NO_ERROR) {

                Status<JSONObject> wrapStatus = wrap(invokeCmsMethodStatus.getData());
                result = wrapStatus.getData();
                error = wrapStatus.getError();
            } else {
                error = invokeCmsMethodStatus.getError();
            }
        } else {
            error = parseStatus.getError();
        }

        return new ResponseIntentProvider().getResponseIntent(result, error, id);
    }

    protected abstract Status<T> parse(@NonNull JSONObject params);

    protected abstract Status<E> invokeCmsMethod(
            @NonNull IConnectionManagementService iCms,
            @Nullable T data
    );

    protected abstract Status<JSONObject> wrap(@Nullable E data);
}
