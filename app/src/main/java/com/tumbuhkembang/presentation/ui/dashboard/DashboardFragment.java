package com.tumbuhkembang.presentation.ui.dashboard;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.RadioButton;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import com.tumbuhkembang.R;
import com.tumbuhkembang.data.local.dao.*;
import com.tumbuhkembang.data.local.entity.ChildEntity;
import com.tumbuhkembang.data.local.entity.MeasurementEntity;
import com.tumbuhkembang.data.local.entity.MilestoneProgressEntity;
import com.tumbuhkembang.data.local.entity.VaccineRecordEntity;
import com.tumbuhkembang.databinding.DialogAddChildBinding;
import com.tumbuhkembang.databinding.DialogAddMeasurementBinding;
import com.tumbuhkembang.databinding.FragmentDashboardBinding;
import com.tumbuhkembang.util.ZScoreCalculator;
import dagger.hilt.android.AndroidEntryPoint;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import javax.inject.Inject;

@AndroidEntryPoint
public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private long activeUserId;
    private long activeChildId = -1L;
    private ChildEntity activeChild;

    @Inject
    public ChildDao childDao;

    @Inject
    public MeasurementDao measurementDao;

    @Inject
    public MilestoneProgressDao milestoneProgressDao;

    @Inject
    public MilestoneMasterDao milestoneMasterDao;

    @Inject
    public VaccineRecordDao vaccineRecordDao;

    @Inject
    public VaccineMasterDao vaccineMasterDao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Retrieve active user from preferences
        SharedPreferences sharedPref = requireActivity().getSharedPreferences("TumbuhKembangPref", Context.MODE_PRIVATE);
        activeUserId = sharedPref.getLong("ACTIVE_USER_ID", -1L);
        activeChildId = sharedPref.getLong("ACTIVE_CHILD_ID", -1L);

        loadDashboardData();

        // Dialog edit/manage child profile when profile card is clicked
        binding.cardChildProfile.setOnClickListener(v -> {
            if (activeChild != null) {
                showManageChildDialog();
            }
        });

        // Logout Button click listener
        binding.btnLogout.setOnClickListener(v -> {
            showLogoutConfirmDialog();
        });

        // Print PDF Button click listener
        binding.btnExportPdf.setOnClickListener(v -> {
            if (activeChild != null) {
                exportChildReportPdf();
            }
        });

        // Add measurement button click listener
        binding.fabAddMeasurement.setOnClickListener(v -> {
            if (activeChild != null) {
                showAddMeasurementDialog();
            } else {
                Toast.makeText(getContext(), "Silakan daftarkan profil anak terlebih dahulu!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadDashboardData() {
        new Thread(() -> {
            List<ChildEntity> children = childDao.getChildrenByUserId(activeUserId);
            if (children.isEmpty()) {
                // If there are no children, force the user to add the first child profile on UI thread
                requireActivity().runOnUiThread(() -> {
                    showAddChildDialog(true); // Is force-fill mode
                });
                return;
            }

            // Set active child id
            if (activeChildId == -1L || !childExistsInList(children, activeChildId)) {
                activeChild = children.get(0);
                activeChildId = activeChild.id;
                SharedPreferences sharedPref = requireActivity().getSharedPreferences("TumbuhKembangPref", Context.MODE_PRIVATE);
                sharedPref.edit().putLong("ACTIVE_CHILD_ID", activeChildId).apply();
            } else {
                for (ChildEntity child : children) {
                    if (child.id == activeChildId) {
                        activeChild = child;
                        break;
                    }
                }
            }

            // Fetch measurement stats for calculations
            MeasurementEntity latestMeasure = measurementDao.getLatestMeasurement(activeChildId);
            double ageInMonths = calculateAgeInMonths(activeChild.birthDate);

            // Fetch milestones progress details
            int completedMilestones = milestoneProgressDao.getCompletedMilestoneCount(activeChildId);
            int totalMilestones = milestoneProgressDao.getMilestonesWithProgress(activeChildId).size();

            List<com.tumbuhkembang.data.local.dao.VaccineWithRecord> vaccines = vaccineRecordDao.getVaccinesWithRecords(activeChildId);
            int remainingVaccines = 0;
            String nextVaccineName = "Tidak ada";
            long nextVaccineDays = 0;

            for (com.tumbuhkembang.data.local.dao.VaccineWithRecord vac : vaccines) {
                if ("TERJADWAL".equals(vac.status)) {
                    remainingVaccines++;
                    // Estimate remaining days
                    double vaccineTargetMonth = vac.vaccineId == null ? vac.customAgeMonth : vac.masterAgeMonth;
                    double remainingMonths = vaccineTargetMonth - ageInMonths;
                    if (remainingMonths > 0 && nextVaccineDays == 0) {
                        nextVaccineName = vac.vaccineId == null ? vac.customName : vac.masterName;
                        nextVaccineDays = Math.round(remainingMonths * 30.4375);
                    }
                }
            }

            // Update UI elements on UI Thread
            final MeasurementEntity measure = latestMeasure;
            final int completedM = completedMilestones;
            final int totalM = totalMilestones;
            final String vaccineName = nextVaccineName;
            final long vaccineDays = nextVaccineDays;

            requireActivity().runOnUiThread(() -> {
                binding.tvChildName.setText(activeChild.name);
                binding.tvChildAge.setText(formatAge(ageInMonths));
                binding.tvChildGender.setText("L".equals(activeChild.gender) ? "Laki-laki" : "Perempuan");
                binding.tvChildGender.setBackgroundResource("L".equals(activeChild.gender) ? R.drawable.badge_background : R.drawable.badge_background);
                
                // Show latest measurements
                if (measure != null) {
                    binding.tvLatestWeight.setText(String.format(Locale.US, "%.1f kg", measure.weight));
                    binding.tvLatestHeight.setText(String.format(Locale.US, "%.1f cm", measure.height));

                    // Calculate dynamically using WHO LMS engine
                    double weightZ = ZScoreCalculator.calculateZScore(getContext(), ageInMonths, activeChild.gender, ZScoreCalculator.MeasurementType.WFA, measure.weight);
                    double heightZ = ZScoreCalculator.calculateZScore(getContext(), ageInMonths, activeChild.gender, ZScoreCalculator.MeasurementType.LHFA, measure.height);

                    binding.tvWeightStatus.setText(ZScoreCalculator.getWfaInterpretation(weightZ));
                    binding.tvHeightStatus.setText(ZScoreCalculator.getLhfaInterpretation(heightZ));
                } else {
                    binding.tvLatestWeight.setText(String.format(Locale.US, "%.1f kg", activeChild.birthWeight / 1000.0));
                    binding.tvLatestHeight.setText(String.format(Locale.US, "%.1f cm", activeChild.birthHeight));
                    binding.tvWeightStatus.setText("Berat Lahir");
                    binding.tvHeightStatus.setText("Panjang Lahir");
                }

                // Show milestones count
                binding.tvMilestoneDesc.setText(String.format(Locale.US, "%s telah menyelesaikan %d dari %d milestone.", activeChild.name, completedM, totalM));
                if (totalM > 0) {
                    binding.pbMilestoneDashboard.setMax(totalM);
                    binding.pbMilestoneDashboard.setProgress(completedM);
                }

                // Show vaccine alert banner
                if (vaccineDays > 0) {
                    binding.cardImmunizationAlert.setVisibility(View.VISIBLE);
                    binding.tvImunisasiAlert.setText(String.format(Locale.US, "Pengingat: %s target %d hari lagi.", vaccineName, vaccineDays));
                } else {
                    binding.cardImmunizationAlert.setVisibility(View.GONE);
                }
            });

        }).start();
    }

    private boolean childExistsInList(List<ChildEntity> list, long childId) {
        for (ChildEntity c : list) {
            if (c.id == childId) return true;
        }
        return false;
    }

    // Modal dialogue form for registering child profiles
    private void showAddChildDialog(boolean isForceFill) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        DialogAddChildBinding dialogBinding = DialogAddChildBinding.inflate(getLayoutInflater());
        builder.setView(dialogBinding.getRoot());
        builder.setCancelable(!isForceFill);

        AlertDialog dialog = builder.create();
        dialog.show();

        // Setup Datepicker Dialog on birthDate field
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

        dialogBinding.etBirthDate.setOnClickListener(v -> {
            DatePickerDialog datePicker = new DatePickerDialog(requireContext(), (view, year, month, dayOfMonth) -> {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, month);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                dialogBinding.etBirthDate.setText(dateFormat.format(calendar.getTime()));
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
            datePicker.show();
        });

        dialogBinding.btnSaveChild.setOnClickListener(v -> {
            String name = dialogBinding.etChildName.getText().toString().trim();
            String birthDate = dialogBinding.etBirthDate.getText().toString().trim();
            String weightStr = dialogBinding.etBirthWeight.getText().toString().trim();
            String heightStr = dialogBinding.etBirthHeight.getText().toString().trim();
            String headStr = dialogBinding.etBirthHead.getText().toString().trim();
            String doctor = dialogBinding.etDoctor.getText().toString().trim();

            int checkedGenderId = dialogBinding.rgGender.getCheckedRadioButtonId();

            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(birthDate) || TextUtils.isEmpty(weightStr) ||
                    TextUtils.isEmpty(heightStr) || TextUtils.isEmpty(headStr) || checkedGenderId == -1) {
                Toast.makeText(getContext(), "Mohon isi semua bidang formulir dengan lengkap!", Toast.LENGTH_SHORT).show();
                return;
            }

            String gender = checkedGenderId == dialogBinding.rbBoy.getId() ? "L" : "P";
            double weight = ZScoreCalculator.parseDoubleSafely(weightStr);
            double height = ZScoreCalculator.parseDoubleSafely(heightStr);
            double head = ZScoreCalculator.parseDoubleSafely(headStr);

            if (weight <= 0 || height <= 0 || head <= 0) {
                Toast.makeText(getContext(), "Mohon masukkan format angka yang valid (contoh: 3.2 atau 3200)!", Toast.LENGTH_SHORT).show();
                return;
            }

            final double savedWeight = (weight < 50.0) ? weight * 1000.0 : weight;

            new Thread(() -> {
                // Save child
                ChildEntity newChild = new ChildEntity(activeUserId, name, birthDate, gender, savedWeight, height, head, "", doctor);
                long childId = childDao.insert(newChild);

                // Autogenerate milestone progress and immunization records
                seedChildChecklists(childId);

                SharedPreferences sharedPref = requireActivity().getSharedPreferences("TumbuhKembangPref", Context.MODE_PRIVATE);
                sharedPref.edit().putLong("ACTIVE_CHILD_ID", childId).apply();
                activeChildId = childId;

                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Profil " + name + " berhasil disimpan!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    loadDashboardData();
                });
            }).start();
        });
    }

    private void seedChildChecklists(long childId) {
        // Seed milestone progresses with status 'BELUM'
        List<com.tumbuhkembang.data.local.entity.MilestoneMasterEntity> masterMilestones = milestoneMasterDao.getAll();
        List<MilestoneProgressEntity> progressEntities = new java.util.ArrayList<>();
        for (com.tumbuhkembang.data.local.entity.MilestoneMasterEntity mm : masterMilestones) {
            progressEntities.add(new MilestoneProgressEntity(childId, mm.id, "BELUM", "", null));
        }
        milestoneProgressDao.insertAll(progressEntities);

        // Seed vaccine records with status 'TERJADWAL'
        List<com.tumbuhkembang.data.local.entity.VaccineMasterEntity> masterVaccines = vaccineMasterDao.getAll();
        List<VaccineRecordEntity> recordEntities = new java.util.ArrayList<>();
        for (com.tumbuhkembang.data.local.entity.VaccineMasterEntity vm : masterVaccines) {
            recordEntities.add(new VaccineRecordEntity(childId, vm.id, "TERJADWAL", null, "", "", "", "", 0));
        }
        vaccineRecordDao.insertAll(recordEntities);
    }

    private void showManageChildDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Manajemen Profil Anak");

        // Options: Switch Child, Edit Active Child, Delete Active Child, Add New Child
        String[] options = {"Ganti Profil Anak Pasif", "Edit Profil Anak Aktif", "Hapus Profil Anak Aktif (Cascade)", "Tambah Profil Anak Baru"};
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                showSwitchChildSelector();
            } else if (which == 1) {
                showEditChildDialog();
            } else if (which == 2) {
                showDeleteChildConfirm();
            } else if (which == 3) {
                showAddChildDialog(false);
            }
        });
        builder.show();
    }

    private void showSwitchChildSelector() {
        new Thread(() -> {
            List<ChildEntity> children = childDao.getChildrenByUserId(activeUserId);
            String[] names = new String[children.size()];
            for (int i = 0; i < children.size(); i++) {
                names[i] = children.get(i).name;
            }

            requireActivity().runOnUiThread(() -> {
                AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
                builder.setTitle("Pilih Profil Anak Aktif");
                builder.setItems(names, (dialog, which) -> {
                    ChildEntity selected = children.get(which);
                    activeChildId = selected.id;
                    activeChild = selected;

                    SharedPreferences sharedPref = requireActivity().getSharedPreferences("TumbuhKembangPref", Context.MODE_PRIVATE);
                    sharedPref.edit().putLong("ACTIVE_CHILD_ID", activeChildId).apply();

                    Toast.makeText(getContext(), "Beralih profil ke " + selected.name, Toast.LENGTH_SHORT).show();
                    loadDashboardData();
                });
                builder.show();
            });
        }).start();
    }

    private void showEditChildDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        DialogAddChildBinding dialogBinding = DialogAddChildBinding.inflate(getLayoutInflater());
        builder.setView(dialogBinding.getRoot());

        dialogBinding.tvDialogTitle.setText("Edit Profil Anak");
        dialogBinding.etChildName.setText(activeChild.name);
        dialogBinding.etBirthDate.setText(activeChild.birthDate);
        dialogBinding.etBirthWeight.setText(String.valueOf(activeChild.birthWeight));
        dialogBinding.etBirthHeight.setText(String.valueOf(activeChild.birthHeight));
        dialogBinding.etBirthHead.setText(String.valueOf(activeChild.birthHeadCirc));
        dialogBinding.etDoctor.setText(activeChild.doctorName);
        
        if ("L".equals(activeChild.gender)) {
            dialogBinding.rbBoy.setChecked(true);
        } else {
            dialogBinding.rbGirl.setChecked(true);
        }

        // Setup Datepicker on birthDate field
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        dialogBinding.etBirthDate.setOnClickListener(v -> {
            DatePickerDialog datePicker = new DatePickerDialog(requireContext(), (view, year, month, dayOfMonth) -> {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, month);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                dialogBinding.etBirthDate.setText(dateFormat.format(calendar.getTime()));
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
            datePicker.show();
        });

        AlertDialog dialog = builder.create();
        dialog.show();

        dialogBinding.btnSaveChild.setOnClickListener(v -> {
            String name = dialogBinding.etChildName.getText().toString().trim();
            String birthDate = dialogBinding.etBirthDate.getText().toString().trim();
            String weightStr = dialogBinding.etBirthWeight.getText().toString().trim();
            String heightStr = dialogBinding.etBirthHeight.getText().toString().trim();
            String headStr = dialogBinding.etBirthHead.getText().toString().trim();
            String doctor = dialogBinding.etDoctor.getText().toString().trim();

            int checkedGenderId = dialogBinding.rgGender.getCheckedRadioButtonId();

            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(birthDate) || TextUtils.isEmpty(weightStr) ||
                    TextUtils.isEmpty(heightStr) || TextUtils.isEmpty(headStr) || checkedGenderId == -1) {
                Toast.makeText(getContext(), "Mohon isi semua bidang dengan lengkap!", Toast.LENGTH_SHORT).show();
                return;
            }

            String gender = checkedGenderId == dialogBinding.rbBoy.getId() ? "L" : "P";
            double weight = ZScoreCalculator.parseDoubleSafely(weightStr);
            double height = ZScoreCalculator.parseDoubleSafely(heightStr);
            double head = ZScoreCalculator.parseDoubleSafely(headStr);

            if (weight <= 0 || height <= 0 || head <= 0) {
                Toast.makeText(getContext(), "Mohon masukkan format angka yang valid (contoh: 3.2 atau 3200)!", Toast.LENGTH_SHORT).show();
                return;
            }

            final double savedWeight = (weight < 50.0) ? weight * 1000.0 : weight;

            new Thread(() -> {
                activeChild.name = name;
                activeChild.birthDate = birthDate;
                activeChild.gender = gender;
                activeChild.birthWeight = savedWeight;
                activeChild.birthHeight = height;
                activeChild.birthHeadCirc = head;
                activeChild.doctorName = doctor;

                childDao.update(activeChild);
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Profil berhasil diupdate!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    loadDashboardData();
                });
            }).start();
        });
    }

    private void showDeleteChildConfirm() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Hapus Profil Anak?");
        builder.setMessage("Tindakan ini akan menghapus profil " + activeChild.name + " beserta seluruh data pengukuran dan riwayat rekam medisnya secara permanen. Tindakan ini tidak dapat dibatalkan!");
        builder.setPositiveButton("Hapus", (dialog, which) -> {
            new Thread(() -> {
                childDao.delete(activeChild);
                
                // Clear active child session key
                SharedPreferences sharedPref = requireActivity().getSharedPreferences("TumbuhKembangPref", Context.MODE_PRIVATE);
                sharedPref.edit().putLong("ACTIVE_CHILD_ID", -1L).apply();
                activeChildId = -1L;
                activeChild = null;

                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Profil berhasil dihapus!", Toast.LENGTH_SHORT).show();
                    loadDashboardData();
                });
            }).start();
        });
        builder.setNegativeButton("Batal", null);
        builder.show();
    }

    // Modal dialog form for recording new growth measurement details
    private void showAddMeasurementDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        DialogAddMeasurementBinding dialogBinding = DialogAddMeasurementBinding.inflate(getLayoutInflater());
        builder.setView(dialogBinding.getRoot());

        AlertDialog dialog = builder.create();
        dialog.show();

        // Setup Datepicker
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        dialogBinding.etMeasureDate.setText(dateFormat.format(calendar.getTime()));

        dialogBinding.etMeasureDate.setOnClickListener(v -> {
            DatePickerDialog datePicker = new DatePickerDialog(requireContext(), (view, year, month, dayOfMonth) -> {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, month);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                dialogBinding.etMeasureDate.setText(dateFormat.format(calendar.getTime()));
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
            datePicker.show();
        });

        dialogBinding.btnSaveMeasurement.setOnClickListener(v -> {
            String date = dialogBinding.etMeasureDate.getText().toString().trim();
            String weightStr = dialogBinding.etWeight.getText().toString().trim();
            String heightStr = dialogBinding.etHeight.getText().toString().trim();
            String headStr = dialogBinding.etHead.getText().toString().trim();

            if (TextUtils.isEmpty(weightStr) || TextUtils.isEmpty(heightStr) || TextUtils.isEmpty(headStr)) {
                Toast.makeText(getContext(), "Mohon isi semua bidang dengan lengkap!", Toast.LENGTH_SHORT).show();
                return;
            }

            double weight = ZScoreCalculator.parseDoubleSafely(weightStr);
            double height = ZScoreCalculator.parseDoubleSafely(heightStr);
            double head = ZScoreCalculator.parseDoubleSafely(headStr);

            if (weight <= 0 || height <= 0 || head <= 0) {
                Toast.makeText(getContext(), "Mohon masukkan format angka yang valid (contoh: 10.5 atau 10)!", Toast.LENGTH_SHORT).show();
                return;
            }

            new Thread(() -> {
                MeasurementEntity measurement = new MeasurementEntity(activeChildId, date, weight, height, head, "", System.currentTimeMillis());
                measurementDao.insert(measurement);

                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Data pertumbuhan berhasil dicatat!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    loadDashboardData();
                });
            }).start();
        });
    }

    private double calculateAgeInMonths(String birthDateStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            Date birthDate = sdf.parse(birthDateStr);
            long diff = System.currentTimeMillis() - birthDate.getTime();
            double days = diff / (1000.0 * 60 * 60 * 24);
            return days / 30.4375;
        } catch (Exception e) {
            return 0.0;
        }
    }

    private String formatAge(double ageInMonths) {
        int years = (int) (ageInMonths / 12);
        int months = (int) (ageInMonths % 12);
        if (years > 0) {
            return String.format(Locale.US, "%d Tahun %d Bulan", years, months);
        } else {
            return String.format(Locale.US, "%d Bulan", months);
        }
    }

    private void exportChildReportPdf() {
        if (activeChild == null) return;
        
        Toast.makeText(getContext(), "Sedang memproses dokumen PDF...", Toast.LENGTH_SHORT).show();
        
        new Thread(() -> {
            try {
                // Fetch measurements from database
                List<MeasurementEntity> entities = measurementDao.getMeasurementsByChild(activeChildId);
                
                // Map local database entities to domain entities as expected by PDFGenerator
                com.tumbuhkembang.domain.model.Child domainChild = new com.tumbuhkembang.domain.model.Child(
                    activeChild.id,
                    activeChild.userId,
                    activeChild.name,
                    activeChild.birthDate,
                    activeChild.gender,
                    activeChild.birthWeight,
                    activeChild.birthHeight,
                    activeChild.birthHeadCirc,
                    activeChild.photoPath,
                    activeChild.doctorName
                );
                
                java.util.List<com.tumbuhkembang.domain.model.Measurement> domainMeasurements = new java.util.ArrayList<>();
                for (MeasurementEntity m : entities) {
                    domainMeasurements.add(new com.tumbuhkembang.domain.model.Measurement(
                        m.id,
                        m.childId,
                        m.date,
                        m.weight,
                        m.height,
                        m.headCirc,
                        m.notes,
                        m.createdAt
                    ));
                }
                
                // Call PDFGenerator utility
                com.tumbuhkembang.util.PDFGenerator generator = new com.tumbuhkembang.util.PDFGenerator(requireContext());
                java.io.File pdfFile = generator.generateChildReport(domainChild, domainMeasurements);
                
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Laporan PDF berhasil disimpan di Folder Downloads!", Toast.LENGTH_LONG).show();
                    // Trigger native share intent
                    generator.sharePdfReport(pdfFile);
                });
            } catch (Exception e) {
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Gagal mencetak PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }

    private void showLogoutConfirmDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Keluar Aplikasi?");
        builder.setMessage("Apakah Anda yakin ingin keluar dari akun TumbuhKembang Anda?");
        builder.setPositiveButton("Keluar", (dialog, which) -> {
            // Sign out from Firebase
            com.google.firebase.auth.FirebaseAuth.getInstance().signOut();
            
            // Clear local session keys in SharedPreferences
            SharedPreferences sharedPref = requireActivity().getSharedPreferences("TumbuhKembangPref", Context.MODE_PRIVATE);
            sharedPref.edit()
                .putLong("ACTIVE_USER_ID", -1L)
                .putLong("ACTIVE_CHILD_ID", -1L)
                .apply();
                
            Toast.makeText(getContext(), "Anda telah keluar.", Toast.LENGTH_SHORT).show();
            
            // Route back to Auth screen and clear backstack
            Intent intent = new Intent(requireActivity(), com.tumbuhkembang.presentation.ui.auth.AuthActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            requireActivity().finish();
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
