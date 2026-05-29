package com.tumbuhkembang.presentation.ui.immunization;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.tumbuhkembang.R;
import com.tumbuhkembang.data.local.dao.VaccineRecordDao;
import com.tumbuhkembang.data.local.dao.VaccineWithRecord;
import com.tumbuhkembang.data.local.entity.VaccineRecordEntity;
import com.tumbuhkembang.databinding.FragmentImmunizationBinding;
import com.tumbuhkembang.databinding.ItemVaccineBinding;
import dagger.hilt.android.AndroidEntryPoint;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import javax.inject.Inject;

@AndroidEntryPoint
public class ImmunizationFragment extends Fragment {

    private FragmentImmunizationBinding binding;
    private long activeChildId = -1L;
    private VaccineAdapter adapter;
    private List<VaccineWithRecord> allVaccines = new ArrayList<>();
    private String currentFilter = "ALL"; // "ALL", "SCHEDULED", "COMPLETED"

    @Inject
    public VaccineRecordDao vaccineRecordDao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentImmunizationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SharedPreferences sharedPref = requireActivity().getSharedPreferences("TumbuhKembangPref", Context.MODE_PRIVATE);
        activeChildId = sharedPref.getLong("ACTIVE_CHILD_ID", -1L);

        binding.rvVaccines.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new VaccineAdapter();
        binding.rvVaccines.setAdapter(adapter);

        // Filter chip listeners
        binding.cgVaccineFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.contains(binding.chipAll.getId())) {
                currentFilter = "ALL";
            } else if (checkedIds.contains(binding.chipScheduled.getId())) {
                currentFilter = "SCHEDULED";
            } else if (checkedIds.contains(binding.chipCompleted.getId())) {
                currentFilter = "COMPLETED";
            }
            applyFilter();
        });

        loadVaccineTimeline();
    }

    private void loadVaccineTimeline() {
        if (activeChildId == -1L) {
            return;
        }

        new Thread(() -> {
            allVaccines = vaccineRecordDao.getVaccinesWithRecords(activeChildId);
            requireActivity().runOnUiThread(this::applyFilter);
        }).start();
    }

    private void applyFilter() {
        List<VaccineWithRecord> filteredList = new ArrayList<>();
        for (VaccineWithRecord item : allVaccines) {
            String status = item.status;
            if ("ALL".equals(currentFilter)) {
                filteredList.add(item);
            } else if ("SCHEDULED".equals(currentFilter) && "TERJADWAL".equals(status)) {
                filteredList.add(item);
            } else if ("COMPLETED".equals(currentFilter) && "SUDAH_DIBERIKAN".equals(status)) {
                filteredList.add(item);
            }
        }
        adapter.submitList(filteredList);
    }

    private class VaccineAdapter extends RecyclerView.Adapter<VaccineAdapter.ViewHolder> {
        private List<VaccineWithRecord> items = new ArrayList<>();

        public void submitList(List<VaccineWithRecord> newList) {
            this.items = newList;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemVaccineBinding itemBinding = ItemVaccineBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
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
            private final ItemVaccineBinding itemBinding;

            public ViewHolder(ItemVaccineBinding itemBinding) {
                super(itemBinding.getRoot());
                this.itemBinding = itemBinding;
            }

            public void bind(VaccineWithRecord item) {
                boolean isCompleted = "SUDAH_DIBERIKAN".equals(item.status);
                String name = item.vaccineId == null ? item.customName : item.masterName;
                int ageMonth = item.vaccineId == null ? item.customAgeMonth : item.masterAgeMonth;
                String desc = item.vaccineId == null ? "Vaksin Kustom" : item.masterDescription;

                itemBinding.tvVaccineName.setText(name);
                itemBinding.tvVaccineTargetAge.setText("Target Usia: " + ageMonth + " Bulan");
                itemBinding.tvVaccineDesc.setText(desc);

                itemBinding.tvVaccineStatus.setText(isCompleted ? "Selesai" : "Terjadwal");
                itemBinding.ivTimelineDot.setImageResource(isCompleted ? android.R.drawable.checkbox_on_background : android.R.drawable.checkbox_off_background);

                // Show footer details if vaccine is completed
                if (isCompleted) {
                    itemBinding.layoutVaccineFooter.setVisibility(View.VISIBLE);
                    SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy", new Locale("id", "ID"));
                    String givenDateStr = item.givenDate != null ? sdf.format(new Date(item.givenDate)) : "-";
                    
                    itemBinding.tvVaccineRecordDetail.setText(String.format(Locale.US,
                        "Diberikan pada: %s\nFaskes: %s\nNo. Batch: %s",
                        givenDateStr,
                        item.facility.isEmpty() ? "-" : item.facility,
                        item.batchNumber.isEmpty() ? "-" : item.batchNumber
                    ));
                    itemBinding.btnActionVaccine.setVisibility(View.GONE);
                } else {
                    itemBinding.layoutVaccineFooter.setVisibility(View.GONE);
                    itemBinding.btnActionVaccine.setVisibility(View.VISIBLE);
                    itemBinding.btnActionVaccine.setText("Tandai Selesai");
                }

                // Tandai Selesai Action click listener
                itemBinding.btnActionVaccine.setOnClickListener(v -> showVaccineDetailDialog(item));
            }
        }
    }

    private void showVaccineDetailDialog(VaccineWithRecord item) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Catat Detail Vaksinasi");

        // Dynamic views inside a layout programmatically
        LinearLayout container = new LinearLayout(getContext());
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(48, 24, 48, 24);

        final EditText etDate = new EditText(getContext());
        etDate.setHint("Tanggal Pemberian (yyyy-MM-dd)");
        etDate.setFocusable(false);
        etDate.setClickable(true);
        container.addView(etDate);

        final EditText etFacility = new EditText(getContext());
        etFacility.setHint("Nama Klinik / Posyandu / RS");
        container.addView(etFacility);

        final EditText etBatch = new EditText(getContext());
        etBatch.setHint("Nomor Batch Vaksin (Opsional)");
        container.addView(etBatch);

        builder.setView(container);

        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        etDate.setText(dateFormat.format(calendar.getTime()));

        etDate.setOnClickListener(v -> {
            DatePickerDialog datePicker = new DatePickerDialog(requireContext(), (view, year, month, dayOfMonth) -> {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, month);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                etDate.setText(dateFormat.format(calendar.getTime()));
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
            datePicker.show();
        });

        builder.setPositiveButton("Simpan", (dialog, which) -> {
            String dateStr = etDate.getText().toString();
            String facility = etFacility.getText().toString().trim();
            String batch = etBatch.getText().toString().trim();

            if (TextUtils.isEmpty(dateStr)) {
                Toast.makeText(getContext(), "Tanggal pemberian harus diisi!", Toast.LENGTH_SHORT).show();
                return;
            }

            new Thread(() -> {
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                    Date parsedDate = sdf.parse(dateStr);
                    long millis = parsedDate.getTime();

                    VaccineRecordEntity record = new VaccineRecordEntity(
                        item.childId,
                        item.vaccineId,
                        "SUDAH_DIBERIKAN",
                        millis,
                        facility,
                        batch,
                        item.notes,
                        item.customName,
                        item.customAgeMonth
                    );
                    record.id = item.recordId;

                    vaccineRecordDao.update(record);

                    requireActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "Catatan vaksinasi berhasil disimpan!", Toast.LENGTH_SHORT).show();
                        loadVaccineTimeline();
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();
        });

        builder.setNegativeButton("Batal", null);
        builder.show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
