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
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.Utils;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.interfaces.ResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;
import java.util.ArrayList;
import java.util.List;

public class NdiAdapter extends RecyclerView.Adapter<NdiAdapter.ViewHolder> {

    private Context mContext;
    private List<NetworkDeviceInformation> networks = new ArrayList<>();
    private ResultCallback mResultCallback;
    private TypeResult mTypeResult;

    public NdiAdapter(Context context, TypeResult typeResult) {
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
        NetworkDeviceInformation ndi = networks.get(i);
        StringBuilder sb = new StringBuilder();
        if (ndi != null) {
            sb.append(" <b>Ifname:</b> " + ndi.getIfname())
                    .append(" <b>DeviceId:</b> " + ndi.getDeviceId())
                    .append(" <b>VendorId:</b> " + ndi.getVendorId())
                    .append(" <b>VlanId:</b> " + ndi.getVlanId())
                    .append(" <b>BusType:</b> " + ndi.getBusType())
                    .append(" <b>SerialNumber:</b> " + ndi.getSerialNumber())
                    .append(" <b>Modalias:</b> " + ndi.getModAlias())
                    .append(" <b>Bus:</b> " + ndi.getBus())
                    .append(" <b>PortNumber:</b> " + ndi.getPortNumber())
                    .append(" <b>InterfaceSubType:</b> " + ndi.getInterfaceSubType())
                    .append(" <b>IfacePath:</b> " + ndi.getIfacePath());
            holder.textView.setText(
                    Html.fromHtml(
                            "<b>Ifname:</b> "
                                    + ndi.getIfname()
                                    + " <b>VendorId:</b> "
                                    + ndi.getVendorId()
                                    + " <b>DeviceId:</b> "
                                    + ndi.getDeviceId(),
                            Html.FROM_HTML_MODE_COMPACT));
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

    public void updateList(List<NetworkDeviceInformation> networks) {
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
