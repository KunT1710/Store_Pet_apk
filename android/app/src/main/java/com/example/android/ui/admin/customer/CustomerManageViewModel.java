package com.example.android.ui.admin.customer;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.android.core.ui.UiState;
import com.example.android.data.model.user.Customer;
import com.example.android.data.model.user.User;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel for Customer Management - Admin
 */
public class CustomerManageViewModel extends ViewModel {

    private final MutableLiveData<UiState<List<Customer>>> customersState = new MutableLiveData<>(UiState.idle());
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    private List<Customer> allCustomers = new ArrayList<>();
    private String currentSearch = "";

    public LiveData<UiState<List<Customer>>> getCustomersState() {
        return customersState;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public void loadCustomers() {
        customersState.setValue(UiState.loading());
        
        // In a real app, this would call a repository
        new android.os.Handler().postDelayed(() -> {
            try {
                allCustomers = generateMockCustomers();
                applySearch();
            } catch (Exception e) {
                customersState.setValue(UiState.error("error_loading_customers"));
            }
        }, 800);
    }

    public void search(String query) {
        this.currentSearch = query.toLowerCase().trim();
        applySearch();
    }

    private void applySearch() {
        if (allCustomers == null) {
            customersState.setValue(UiState.empty());
            return;
        }

        List<Customer> filtered = new ArrayList<>();
        for (Customer customer : allCustomers) {
            if (currentSearch.isEmpty() || 
                (customer.getDisplayName() != null && customer.getDisplayName().toLowerCase().contains(currentSearch)) ||
                (customer.getPhone() != null && customer.getPhone().contains(currentSearch)) ||
                (customer.getEmail() != null && customer.getEmail().toLowerCase().contains(currentSearch))) {
                filtered.add(customer);
            }
        }

        if (filtered.isEmpty()) {
            customersState.setValue(UiState.empty());
        } else {
            customersState.setValue(UiState.success(filtered));
        }
    }

    public void refresh() {
        loadCustomers();
    }

    private List<Customer> generateMockCustomers() {
        List<Customer> customers = new ArrayList<>();
        
        Customer c1 = new Customer();
        c1.setId("1");
        User u1 = new User();
        u1.setName("Nguyễn Văn A");
        u1.setEmail("vana@example.com");
        u1.setPhone("0901234567");
        c1.setUser(u1);
        customers.add(c1);

        Customer c2 = new Customer();
        c2.setId("2");
        User u2 = new User();
        u2.setName("Trần Thị B");
        u2.setEmail("thib@example.com");
        u2.setPhone("0987654321");
        c2.setUser(u2);
        customers.add(c2);

        Customer c3 = new Customer();
        c3.setId("3");
        User u3 = new User();
        u3.setName("Lê Văn C");
        u3.setEmail("vanc@example.com");
        u3.setPhone("0912345678");
        c3.setUser(u3);
        customers.add(c3);

        return customers;
    }
}
