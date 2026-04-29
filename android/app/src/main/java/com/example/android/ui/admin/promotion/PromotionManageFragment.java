package com.example.android.ui.admin.promotion;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.android.R;
import com.example.android.data.model.promotion.Promotion;
import com.example.android.data.repository.PromotionRepository;
import com.example.android.databinding.FragmentPromotionManageBinding;
import com.example.android.ui.admin.promotion.PromotionAdapter;

import java.util.ArrayList;
import java.util.List;

public class PromotionManageFragment extends Fragment implements PromotionAdapter.OnPromotionClickListener {

    private FragmentPromotionManageBinding binding;
    private PromotionAdapter adapter;
    private PromotionRepository repository;
    private List<Promotion> promotionList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPromotionManageBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        PromotionRepository.init(requireContext());
        repository = PromotionRepository.getInstance();
        setupViews();
        setupListeners();
        loadPromotions();
    }

    private void setupViews() {
        adapter = new PromotionAdapter();
        adapter.setOnPromotionClickListener(this);
        
        binding.rvPromotions.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvPromotions.setAdapter(adapter);
    }

    private void setupListeners() {
        binding.toolbar.setNavigationIcon(R.drawable.ic_back);
        binding.toolbar.setNavigationOnClickListener(v ->
                Navigation.findNavController(v).navigateUp());

        binding.swipeRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                loadPromotions();
            }
        });
        binding.swipeRefresh.setColorSchemeResources(R.color.primary);

        binding.fabAdd.setOnClickListener(v -> {
            // TODO: Navigate to promotion create screen when nav graph is ready
            Toast.makeText(requireContext(), "Thêm khuyến mãi mới", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadPromotions() {
        showLoading(true);
        repository.getAllPromotions(new PromotionRepository.PromotionListCallback() {
            @Override
            public void onSuccess(List<Promotion> data) {
                showLoading(false);
                promotionList = data;
                adapter.submitList(data);
                updateEmptyState(data.isEmpty());
            }

            @Override
            public void onError(String message) {
                showLoading(false);
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                updateEmptyState(true);
            }
        });
    }

    private void showLoading(boolean isLoading) {
        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        if (!isLoading) {
            binding.swipeRefresh.setRefreshing(false);
        }
    }

    private void updateEmptyState(boolean isEmpty) {
        binding.emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        binding.rvPromotions.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onEditClick(Promotion promotion) {
        Bundle bundle = new Bundle();
        bundle.putString("promotionId", promotion.getId());
        // TODO: Navigate to promotion edit screen when nav graph is ready
        Toast.makeText(requireContext(), "Sửa: " + promotion.getName(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDeleteClick(Promotion promotion) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Xóa khuyến mãi")
                .setMessage("Bạn có chắc muốn xóa khuyến mãi \"" + promotion.getName() + "\" không?")
                .setPositiveButton("Xóa", (dialog, which) -> deletePromotion(promotion))
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void deletePromotion(Promotion promotion) {
        repository.deletePromotion(promotion.getId(), new PromotionRepository.SimpleCallback() {
            @Override
            public void onSuccess() {
                Toast.makeText(requireContext(), "Xóa thành công!", Toast.LENGTH_SHORT).show();
                loadPromotions();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onPromotionClick(Promotion promotion) {
        onEditClick(promotion);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
