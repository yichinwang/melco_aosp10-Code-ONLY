package com.mitsubishielectric.ahu.efw.extnetservice.connectivity.adapters;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.R;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.TypeResult;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.interfaces.ResultCallback;
import java.util.ArrayList;
import java.util.List;

public class BaseTextAdapter extends RecyclerView.Adapter<BaseTextAdapter.ViewHolder> {

    private Context mContext;
    private List<String> mLogs = new ArrayList<>();
    private ResultCallback mResultCallback;
    private TypeResult mTypeResult;

    public BaseTextAdapter(Context context, TypeResult typeResult) {
        mContext = context;
        mTypeResult = typeResult;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View itemView =
                LayoutInflater.from(viewGroup.getContext())
                        .inflate(R.layout.item_recyclerview_base_text, viewGroup, false);
        return new ViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int i) {
        String text = mLogs.get(i);
        holder.textView.setText(Html.fromHtml(text, Html.FROM_HTML_MODE_COMPACT));
        holder.itemView.setBackgroundColor(
                mContext.getResources()
                        .getColor(
                                i % 2 == 0 ? R.color.row_bg_color_even : R.color.row_bg_color_odd));
    }

    @Override
    public int getItemCount() {
        return mLogs.size();
    }

    public void updateList(List<String> logs) {
        this.mLogs = logs;
        mResultCallback.listIsEmpty(mLogs.isEmpty(), mTypeResult);
        notifyDataSetChanged();
    }

    public void setResultCallback(ResultCallback resultCallback) {
        mResultCallback = resultCallback;
    }

    class ViewHolder extends RecyclerView.ViewHolder {

        TextView textView;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            textView = itemView.findViewById(R.id.text_view);
        }
    }
}
