package com.mitsubishielectric.ahu.efw.extnetservice.connectivity.adapters;

import static android.content.Context.CONNECTIVITY_SERVICE;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.R;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.TypeResult;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.Utils;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.interfaces.ResultCallback;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class NetworkInterfaceAdapter
        extends RecyclerView.Adapter<NetworkInterfaceAdapter.ViewHolder> {

    private Context mContext;
    private List<NetworkInterface> mNetworksInfo = new ArrayList<>();
    private List<Network> mNetworks = new ArrayList<>();
    private ResultCallback mResultCallback;
    private ConnectivityManager mConManager;
    private TypeResult mTypeResult;

    public NetworkInterfaceAdapter(Context context, TypeResult typeResult) {
        mContext = context;
        mConManager = (ConnectivityManager) context.getSystemService(CONNECTIVITY_SERVICE);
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
        NetworkInterface network = mNetworksInfo.get(i);
        StringBuilder sb = new StringBuilder();
        if (network != null) {
            String mtu = "<b>MTU: </b>?";
            try {
                mtu = "MTU: " + network.getMTU();
            } catch (SocketException e) {
                e.printStackTrace();
            }
            sb.append("<b>Name:</b> " + network.getName())
                    .append(" <b>Display Name:</b> " + network.getDisplayName())
                    .append(" <b>Index:</b> " + network.getIndex())
                    .append(" <b>MTU:</b> " + mtu)
                    .append(" <b>Caps:</b> " + getCapabilities(network.getName()));
            ;

            holder.textView.setText(network.getName());
        }
        holder.itemView.setOnClickListener(v -> Utils.showDialog(mContext, sb.toString()));
        holder.itemView.setBackgroundColor(
                mContext.getResources()
                        .getColor(
                                i % 2 == 0 ? R.color.row_bg_color_even : R.color.row_bg_color_odd));
    }

    @Override
    public int getItemCount() {
        return mNetworksInfo.size();
    }

    public void updateList(List<NetworkInterface> networks) {
        this.mNetworksInfo = networks;
        updateNetworks();
        mResultCallback.listIsEmpty(networks.isEmpty(), mTypeResult);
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

    private String getCapabilities(@NonNull String ifname) {
        return mNetworks.stream()
                .filter(net -> ifname.equals(mConManager.getLinkProperties(net).getInterfaceName()))
                .findAny()
                .map(net -> mConManager.getNetworkCapabilities(net).toString())
                .orElse("");
    }

    private void updateNetworks() {
        mNetworks = Arrays.asList(mConManager.getAllNetworks());
    }
}
