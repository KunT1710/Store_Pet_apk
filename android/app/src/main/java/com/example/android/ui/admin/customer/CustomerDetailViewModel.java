package com.example.android.ui.admin.customer;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.data.model.user.Customer;
import com.example.android.data.model.user.User;
import com.example.android.data.model.pet.Pet;

import java.util.ArrayList;
import java.util.List;

public class CustomerDetailViewModel extends ViewModel {
    private final MutableLiveData<Customer> customer = new MutableLiveData<>();
    private final MutableLiveData<List<Pet>> pets = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<CustomerStats> stats = new MutableLiveData<>();

    public LiveData<Customer> getCustomer() { return customer; }
    public LiveData<List<Pet>> getPets() { return pets; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<CustomerStats> getStats() { return stats; }

    public void loadCustomer(String customerId) {
        isLoading.setValue(true);
        new android.os.Handler().postDelayed(() -> {
            Customer c = new Customer();
            c.setId(customerId != null ? customerId : "CUST001");
            
            // Thiết lập thông tin User (Cách làm này rất chuẩn)
            User u = new User();
            u.setName("Nguyễn Văn A");
            u.setEmail("nguyenvana@email.com");
            u.setPhone("0912345678");
            c.setUser(u);
            
            c.setAddress("123 Đường ABC, Quận 1");
            c.setCreatedAt("15/01/2024");
            customer.setValue(c);
            stats.setValue(new CustomerStats(12, 3));
            pets.setValue(generateMockPets());
            isLoading.setValue(false);
        }, 500);
    }

    private List<Pet> generateMockPets() {
        List<Pet> list = new ArrayList<>();
        Pet p = new Pet();
        p.setId("PET1");
        p.setName("Buddy");
        list.add(p);
        return list;
    }

    public static class CustomerStats {
        public final int orderCount;
        public final int petCount;
        public CustomerStats(int orderCount, int petCount) { this.orderCount = orderCount; this.petCount = petCount; }
    }
}
