package com.mitsubishielectric.ahu.efw.extnetservice.connectivity.adapters;

import android.content.Context;
import android.net.NetworkInfo;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.R;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.TypeResult;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.Utils;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.interfaces.ResultCallback;
import java.util.ArrayList;
import java.util.List;

public class NetworkAdapter extends RecyclerView.Adapter<NetworkAdapter.ViewHolder> {

    private Context mContext;
    private List<NetworkInfo> networks = new ArrayList<>();
    private ResultCallback mResultCallback;
    private TypeResult mTypeResult;

    public NetworkAdapter(Context context, TypeResult typeResult) {
        mContext = context;
        mTypeResult = typeResult;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View itemView =
                LayoutInflater.from(viewGroup.getContext())
                        .inflate(R.layout.item_recyclerview_network, viewGroup, false);
        return new ViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int i) {
        NetworkInfo info = networks.get(i);
        StringBuffer sb = new StringBuffer();
        if (info != null) {
            NetworkInfo.DetailedState detailedState = info.getDetailedState();
            sb.append("<b>ExtraInfo:</b> " + info.getExtraInfo())
                    .append(" <b>SubtypeName:</b> " + info.getSubtypeName())
                    .append(" <b>Reason:</b> " + info.getReason())
                    .append(" <b>Type:</b> " + info.getType())
                    .append(" <b>Subtype:</b> " + info.getSubtype())
                    .append(" <b>DetailedState:</b> " + detailedState.name());
            holder.textView.setText(Html.fromHtml(sb.toString(), Html.FROM_HTML_MODE_COMPACT));
        }
        holder.itemView.setOnClickListener(v -> Utils.showDialog(mContext, sb.toString()));
        holder.itemView.setBackgroundColor(
                mContext.getResources()
                        .getColor(
                                i % 2 == 0 ? R.color.row_bg_color_even : R.color.row_bg_color_odd));
    }

    @Override
    public int getItemCount() {
        return networks.size();
    }

    public void setResultCallback(ResultCallback resultCallback) {
        mResultCallback = resultCallback;
    }

    public void updateList(List<NetworkInfo> networks) {
        this.networks = networks;
        mResultCallback.listIsEmpty(networks.isEmpty(), mTypeResult);
        notifyDataSetChanged();
    }

    class ViewHolder extends RecyclerView.ViewHolder {

        TextView textView;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            textView = itemView.findViewById(R.id.text_view);
        }
    }
}
