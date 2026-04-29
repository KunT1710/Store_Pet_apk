package com.example.android.base;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewbinding.ViewBinding;

/**
 * Base ViewHolder sử dụng ViewBinding và Generics.
 * 
 * @param <T> Kiểu dữ liệu của Item (Ví dụ: Pet, Order, Product...)
 * @param <B> Class ViewBinding của layout item (Ví dụ: ItemPetBinding)
 */
public abstract class BaseViewHolder<T, B extends ViewBinding> extends RecyclerView.ViewHolder {
    
    protected final B binding;

    public BaseViewHolder(@NonNull B binding) {
        super(binding.getRoot());
        this.binding = binding;
    }

    /**
     * Hàm dùng để bind dữ liệu từ object vào các View.
     * Adapter sẽ gọi hàm này trong onBindViewHolder.
     * 
     * @param item Dữ liệu cần hiển thị
     * @param position Vị trí của item trong list
     */
    public abstract void bind(T item, int position);
}
