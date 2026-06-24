package com.example.bidzoneapp.adapter;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bidzoneapp.R;
import com.example.bidzoneapp.model.Bidding;

import java.util.List;

public class BiddingAdapter extends RecyclerView.Adapter<BiddingAdapter.BiddingViewHolder> {
    private final List<Bidding> biddingList;
    public BiddingAdapter(List<Bidding> biddingList) {
        this.biddingList = biddingList;
    }
    @NonNull
    @Override
    public BiddingAdapter.BiddingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.bid_layout, parent, false);
        return new BiddingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BiddingAdapter.BiddingViewHolder holder, int position) {
        Bidding bid = biddingList.get(position);
        holder.tvUserName.setText( bid.getUserName());
        holder.tvUserEmail.setText( bid.getUserEmail());
        holder.tvBiddingPrice.setText(  bid.getPrice());
    }

    @Override
    public int getItemCount() {
        return biddingList.size();
    }

    public static class BiddingViewHolder extends RecyclerView.ViewHolder {
        TextView tvProductName, tvUserName, tvUserEmail, tvBiddingPrice;
        public BiddingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvUserEmail = itemView.findViewById(R.id.tvUserEmail);
            tvBiddingPrice = itemView.findViewById(R.id.tvBiddingPrice);
        }
        }
    }

