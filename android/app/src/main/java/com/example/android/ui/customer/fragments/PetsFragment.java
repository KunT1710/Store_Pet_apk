package com.example.android.ui.customer.fragments;

import android.os.Bundle;
import android.widget.Toast;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.android.data.model.pet.Pet;
import com.example.android.data.model.ApiResponse;
import com.example.android.core.network.RetrofitClient;
import com.example.android.core.network.ApiService;
import com.example.android.databinding.FragmentPetListBinding;
import com.example.android.ui.customer.adapters.PetAdapter;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Pets Fragment - Danh sách thú cưng của khách hàng
 */
public class PetsFragment extends Fragment {

    private FragmentPetListBinding binding;
    private ApiService apiService;
    private PetAdapter petAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPetListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Khởi tạo apiService từ RetrofitClient
        apiService = RetrofitClient.getInstance().getApiService();

        setupUI();
        loadPets();
    }

    private void setupUI() {
        // Setup RecyclerView with adapter
        petAdapter = new PetAdapter();
        binding.rvPets.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvPets.setAdapter(petAdapter);

        // Handle pet click
        petAdapter.setOnPetClickListener(new PetAdapter.OnPetClickListener() {
            @Override
            public void onPetClick(Pet pet) {
                showToast("Xem chi tiết: " + pet.getDisplayName());
            }

            @Override
            public void onPetEditClick(Pet pet) {
                showToast("Sửa: " + pet.getDisplayName());
            }

            @Override
            public void onPetDeleteClick(Pet pet) {
                // Thêm logic xóa pet nếu cần
                showToast("Xóa: " + pet.getDisplayName());
            }
        });

        binding.fabAddPet.setOnClickListener(v -> {
            showToast("Thêm thú cưng mới");
        });
    }

    private void loadPets() {
        showLoading(true);

        apiService.getMyPets().enqueue(new Callback<ApiResponse<List<Pet>>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<Pet>>> call,
                                   @NonNull Response<ApiResponse<List<Pet>>> response) {
                showLoading(false);

                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    List<Pet> pets = response.body().getData();
                    updateUI(pets);
                } else {
                    updateUI(new ArrayList<>());
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<List<Pet>>> call, @NonNull Throwable t) {
                showLoading(false);
                showToast("Lỗi: " + t.getMessage());
                updateUI(new ArrayList<>());
            }
        });
    }

    private void updateUI(List<Pet> pets) {
        if (pets == null || pets.isEmpty()) {
            showEmptyState(true);
            petAdapter.submitList(new ArrayList<>());
        } else {
            showEmptyState(false);
            petAdapter.submitList(pets);
        }
    }

    private void showEmptyState(boolean show) {
        binding.emptyState.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.rvPets.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    private void showLoading(boolean show) {
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void showToast(String message) {
        if (getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
