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
import com.google.android.gms.analytics.ecommerce.Product;

import java.util.ArrayList;
import java.util.List;

public class CategoryProductAdapter extends RecyclerView.Adapter<CategoryProductAdapter.ProductViewHolder> {

    private List<Products> productList;
    private OnItemSelect onItemSelect;
    private List<Products> filteredList; // For filtering


    // Constructor to initialize the list and the callback
    public CategoryProductAdapter(List<Products> productList, OnItemSelect onItemSelect) {
        this.productList = productList;
        this.onItemSelect = onItemSelect;
        this.filteredList = new ArrayList<>(productList); // Copy original list
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product_menu, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Products model = filteredList.get(position);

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
        return filteredList.size();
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

    public void filter(String query) {
        if (query == null || query.isEmpty()) {
            // If query is empty, reset the filtered list to the original list
            filteredList = new ArrayList<>(productList);
        } else {
            List<Products> tempList = new ArrayList<>();
            for (Products product : productList) {
                if (product.getProductName().toLowerCase().contains(query.toLowerCase())) {
                    tempList.add(product); // Add matching products to temp list
                }
            }
            filteredList = tempList;
        }
        notifyDataSetChanged(); // Notify the adapter to refresh the list
    }

}
