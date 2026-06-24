package com.example.bidzoneapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.bidzoneapp.R;
import com.example.bidzoneapp.model.Products;
import com.example.bidzoneapp.util.OnItemSelect;

import java.util.List;



public class WinsBiddingAdapter extends RecyclerView.Adapter<WinsBiddingAdapter.ProductViewHolder> {

    private List<Products> productList;
    private OnItemSelect onItemSelect;

    // Constructor to initialize the list and the callback
    public WinsBiddingAdapter(List<Products> productList, OnItemSelect onItemSelect) {
        this.productList = productList;
        this.onItemSelect = onItemSelect;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product_menu, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Products model = productList.get(position);

        holder.tvProductPrice.setText(model.getProductPrice());
        holder.tvProductTitle.setText(model.getProductName());

        Glide.with(holder.imageView.getContext())
                .load(model.getImageUri())
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.error)
                .into(holder.imageView);

        holder.itemView.setOnClickListener(v -> onItemSelect.onSelect(model));
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    // ViewHolder class
    class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView tvProductTitle, tvProductPrice;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProductTitle = itemView.findViewById(R.id.item_title);
            tvProductPrice = itemView.findViewById(R.id.item_price);
            imageView = itemView.findViewById(R.id.item_image);
        }
    }

    // Method to update the product list (for dynamic updates)
    public void updateProductList(List<Products> updatedList) {
        productList = updatedList;
        notifyDataSetChanged();
    }
}