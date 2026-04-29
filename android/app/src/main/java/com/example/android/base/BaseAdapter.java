package com.example.android.base;

import android.annotation.SuppressLint;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewbinding.ViewBinding;

import java.util.ArrayList;
import java.util.List;

/**
 * Base Adapter tái sử dụng cao cho RecyclerView, tích hợp ViewBinding, 
 * Generics và các hàm thao tác List cơ bản.
 *
 * @param <T>  Kiểu dữ liệu của model (Ví dụ: Pet, Product)
 * @param <B>  Kiểu ViewBinding (Ví dụ: ItemPetBinding)
 * @param <VH> Kiểu ViewHolder extend từ BaseViewHolder
 */
public abstract class BaseAdapter<T, B extends ViewBinding, VH extends BaseViewHolder<T, B>> 
        extends RecyclerView.Adapter<VH> {

    protected List<T> items = new ArrayList<>();
    protected OnItemClickListener<T> listener;

    /**
     * Interface bắt sự kiện click item
     */
    public interface OnItemClickListener<T> {
        void onItemClick(T item, int position);
    }

    public void setOnItemClickListener(OnItemClickListener<T> listener) {
        this.listener = listener;
    }

    /**
     * Set danh sách mới và refresh (Dành cho load lần đầu hoặc refresh toàn bộ)
     */
    @SuppressLint("NotifyDataSetChanged")
    public void setItems(List<T> newItems) {
        this.items.clear();
        if (newItems != null) {
            this.items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    /**
     * Thêm danh sách vào cuối (Dành cho Load More / Pagination)
     */
    public void addItems(List<T> newItems) {
        if (newItems != null && !newItems.isEmpty()) {
            int startPos = this.items.size();
            this.items.addAll(newItems);
            notifyItemRangeInserted(startPos, newItems.size());
        }
    }

    /**
     * Thêm 1 item vào cuối
     */
    public void addItem(T item) {
        if (item != null) {
            this.items.add(item);
            notifyItemInserted(this.items.size() - 1);
        }
    }

    /**
     * Xóa toàn bộ dữ liệu
     */
    @SuppressLint("NotifyDataSetChanged")
    public void clearItems() {
        this.items.clear();
        notifyDataSetChanged();
    }

    /**
     * Lấy item tại vị trí cụ thể
     */
    public T getItem(int position) {
        if (position >= 0 && position < items.size()) {
            return items.get(position);
        }
        return null;
    }

    public List<T> getItems() {
        return items;
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        T item = items.get(position);
        
        // Gọi hàm bind dữ liệu trong ViewHolder
        holder.bind(item, position);
        
        // Lắng nghe sự kiện click chung cho cả Item
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                int pos = holder.getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    listener.onItemClick(item, pos);
                }
            }
        });
    }

    // Class con sẽ bắt buộc phải implement onCreateViewHolder để tạo ra ViewHolder phù hợp
    // abstract VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType);
}
