package com.tumbuhkembang.presentation.ui.milestone;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.tumbuhkembang.R;
import com.tumbuhkembang.data.local.dao.MilestoneProgressDao;
import com.tumbuhkembang.data.local.dao.MilestoneWithProgress;
import com.tumbuhkembang.data.local.entity.MilestoneProgressEntity;
import com.tumbuhkembang.databinding.FragmentMilestoneBinding;
import com.tumbuhkembang.databinding.ItemMilestoneBinding;
import dagger.hilt.android.AndroidEntryPoint;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.inject.Inject;

@AndroidEntryPoint
public class MilestoneFragment extends Fragment {

    private FragmentMilestoneBinding binding;
    private long activeChildId = -1L;
    private MilestoneAdapter adapter;

    @Inject
    public MilestoneProgressDao milestoneProgressDao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMilestoneBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SharedPreferences sharedPref = requireActivity().getSharedPreferences("TumbuhKembangPref", Context.MODE_PRIVATE);
        activeChildId = sharedPref.getLong("ACTIVE_CHILD_ID", -1L);

        binding.rvMilestones.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new MilestoneAdapter();
        binding.rvMilestones.setAdapter(adapter);

        loadMilestones();
    }

    private void loadMilestones() {
        if (activeChildId == -1L) {
            binding.tvMilestoneRatio.setText("0 / 0");
            binding.pbMilestoneOverall.setProgress(0);
            return;
        }

        new Thread(() -> {
            List<MilestoneWithProgress> list = milestoneProgressDao.getMilestonesWithProgress(activeChildId);
            int completed = milestoneProgressDao.getCompletedMilestoneCount(activeChildId);

            requireActivity().runOnUiThread(() -> {
                adapter.submitList(list);
                int total = list.size();
                binding.tvMilestoneRatio.setText(String.format(Locale.US, "%d / %d", completed, total));
                if (total > 0) {
                    binding.pbMilestoneOverall.setMax(total);
                    binding.pbMilestoneOverall.setProgress(completed);
                }
            });
        }).start();
    }

    private class MilestoneAdapter extends RecyclerView.Adapter<MilestoneAdapter.ViewHolder> {
        private List<MilestoneWithProgress> items = new ArrayList<>();

        public void submitList(List<MilestoneWithProgress> newList) {
            this.items = newList;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemMilestoneBinding itemBinding = ItemMilestoneBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
            return new ViewHolder(itemBinding);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            holder.bind(items.get(position));
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            private final ItemMilestoneBinding itemBinding;

            public ViewHolder(ItemMilestoneBinding itemBinding) {
                super(itemBinding.getRoot());
                this.itemBinding = itemBinding;
            }

            public void bind(MilestoneWithProgress item) {
                itemBinding.tvMilestoneDomain.setText(String.format(Locale.US, "%s (%d Bln)", item.domain, item.ageMonth));
                itemBinding.tvMilestoneTitle.setText(item.description);
                itemBinding.cbMilestoneStatus.setChecked("SUDAH".equals(item.status));

                // Media Attachment UI
                if (item.mediaPath != null && !item.mediaPath.isEmpty()) {
                    itemBinding.layoutMilestoneMedia.setVisibility(View.VISIBLE);
                    itemBinding.tvMediaStatus.setText("Foto terunggah");
                } else {
                    itemBinding.layoutMilestoneMedia.setVisibility(View.GONE);
                }

                // Checkbox status change click listener
                itemBinding.cbMilestoneStatus.setOnCheckedChangeListener(null);
                itemBinding.cbMilestoneStatus.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    String newStatus = isChecked ? "SUDAH" : "BELUM";
                    Long achievedDate = isChecked ? System.currentTimeMillis() : null;

                    new Thread(() -> {
                        MilestoneProgressEntity progress = new MilestoneProgressEntity(item.childId, item.milestoneId, newStatus, item.mediaPath, achievedDate);
                        progress.id = item.progressId;
                        milestoneProgressDao.update(progress);

                        requireActivity().runOnUiThread(() -> {
                            loadMilestones();
                        });
                    }).start();
                });

                // "+ Media" button listener
                itemBinding.btnUploadMedia.setOnClickListener(v -> {
                    Toast.makeText(getContext(), "Fitur upload media milestone diaktifkan!", Toast.LENGTH_SHORT).show();
                });
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
