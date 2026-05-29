package com.tumbuhkembang.util;

import com.tumbuhkembang.data.local.dao.MilestoneMasterDao;
import com.tumbuhkembang.data.local.dao.VaccineMasterDao;
import com.tumbuhkembang.data.local.entity.MilestoneMasterEntity;
import com.tumbuhkembang.data.local.entity.VaccineMasterEntity;
import java.util.ArrayList;
import java.util.List;

public class DatabaseSeeder {

    public static void seedIfNeeded(MilestoneMasterDao milestoneDao, VaccineMasterDao vaccineDao) {
        new Thread(() -> {
            try {
                // 1. Seed Milestones Master
                int milestoneCount = milestoneDao.getAll().size();
                if (milestoneCount == 0) {
                    List<MilestoneMasterEntity> milestones = new ArrayList<>();
                    
                    // 1 Month Milestones
                    milestones.add(new MilestoneMasterEntity(1, 1, "Motorik Kasar", "Menggerakkan tangan dan kaki secara aktif saat terlentang.", "Move arms and legs actively."));
                    milestones.add(new MilestoneMasterEntity(2, 1, "Motorik Halus", "Menatap wajah orang tua dan mengikuti gerakan benda.", "Stare at parents face and follow moving objects."));
                    milestones.add(new MilestoneMasterEntity(3, 1, "Bahasa", "Bereaksi terhadap suara bel/suara keras dengan menangis.", "React to sounds."));
                    milestones.add(new MilestoneMasterEntity(4, 1, "Kognitif/Sosial", "Menatap mata orang yang mengajaknya berbicara.", "Make eye contact."));

                    // 3 Months Milestones
                    milestones.add(new MilestoneMasterEntity(5, 3, "Motorik Kasar", "Mengangkat kepala tegak secara mandiri saat tengkurap.", "Lift head when on stomach."));
                    milestones.add(new MilestoneMasterEntity(6, 3, "Motorik Halus", "Memegang mainan atau menggenggam benda kecil.", "Hold a rattle or grasp fingers."));
                    milestones.add(new MilestoneMasterEntity(7, 3, "Bahasa", "Tertawa keras dan mengeluarkan suara gembira.", "Laugh aloud."));
                    milestones.add(new MilestoneMasterEntity(8, 3, "Kognitif/Sosial", "Tersenyum responsif saat diajak tersenyum.", "Smile responsively."));

                    // 6 Months Milestones
                    milestones.add(new MilestoneMasterEntity(9, 6, "Motorik Kasar", "Dapat balik badan dari terlentang ke tengkurap sendiri.", "Roll over from back to stomach."));
                    milestones.add(new MilestoneMasterEntity(10, 6, "Motorik Halus", "Memindahkan benda dari satu tangan ke tangan lainnya.", "Pass objects from hand to hand."));
                    milestones.add(new MilestoneMasterEntity(11, 6, "Bahasa", "Mengoceh satu suku kata tunggal (ma, pa, ba).", "Babble single syllables."));
                    milestones.add(new MilestoneMasterEntity(12, 6, "Kognitif/Sosial", "Tersenyum senang melihat dirinya di cermin.", "Smile at self in mirror."));

                    // 9 Months Milestones
                    milestones.add(new MilestoneMasterEntity(13, 9, "Motorik Kasar", "Dapat duduk sendiri secara kokoh tanpa bantuan.", "Sit without support."));
                    milestones.add(new MilestoneMasterEntity(14, 9, "Motorik Halus", "Menjumput remah makanan/benda kecil dengan dua jari.", "Pick up tiny objects with index and thumb."));
                    milestones.add(new MilestoneMasterEntity(15, 9, "Bahasa", "Mengucapkan kata ganda tanpa arti spesifik (mama, dada).", "Say mama/dada double words."));
                    milestones.add(new MilestoneMasterEntity(16, 9, "Kognitif/Sosial", "Bermain petak umpet (peek-a-boo) dengan ceria.", "Play peek-a-boo."));

                    // 12 Months Milestones
                    milestones.add(new MilestoneMasterEntity(17, 12, "Motorik Kasar", "Berdiri tegak tanpa berpegangan atau berjalan ditatih.", "Stand alone or walk with support."));
                    milestones.add(new MilestoneMasterEntity(18, 12, "Motorik Halus", "Memasukkan kubus/benda kecil ke dalam wadah.", "Put objects in a container."));
                    milestones.add(new MilestoneMasterEntity(19, 12, "Bahasa", "Menyebutkan 2-3 kata bermakna (mama, papa, minta).", "Say 2-3 meaningful words."));
                    milestones.add(new MilestoneMasterEntity(20, 12, "Kognitif/Sosial", "Melambaikan tangan melambangkan dadah (bye-bye).", "Wave bye-bye."));

                    milestoneDao.insertAll(milestones);
                }

                // 2. Seed Vaccines Master
                int vaccineCount = vaccineDao.getAll().size();
                if (vaccineCount == 0) {
                    List<VaccineMasterEntity> vaccines = new ArrayList<>();
                    
                    // Wajib (Kemenkes Program Nasional)
                    vaccines.add(new VaccineMasterEntity(1, "Hepatitis B (HB-0)", 0, "WAJIB", "Mencegah penularan Hepatitis B dari ibu ke bayi baru lahir."));
                    vaccines.add(new VaccineMasterEntity(2, "BCG", 1, "WAJIB", "Mencegah tuberkulosis (TBC) berat seperti meningitis TBC."));
                    vaccines.add(new VaccineMasterEntity(3, "Polio 1 (OPV-1)", 1, "WAJIB", "Vaksin tetes polio untuk perlindungan awal polio tipe 1, 2, 3."));
                    vaccines.add(new VaccineMasterEntity(4, "DPT-HB-Hib 1", 2, "WAJIB", "Mencegah Difteri, Pertusis, Tetanus, Hepatitis B, dan Hib."));
                    vaccines.add(new VaccineMasterEntity(5, "Polio 2 (OPV-2)", 2, "WAJIB", "Dosis polio tetes kedua."));
                    vaccines.add(new VaccineMasterEntity(6, "PCV 1", 2, "WAJIB", "Mencegah radang paru (pneumonia) akibat bakteri pneumokokus."));
                    vaccines.add(new VaccineMasterEntity(7, "Rotavirus 1", 2, "WAJIB", "Mencegah diare parah akibat rotavirus pada bayi."));
                    vaccines.add(new VaccineMasterEntity(8, "DPT-HB-Hib 2", 3, "WAJIB", "Dosis DPT-HB-Hib kedua."));
                    vaccines.add(new VaccineMasterEntity(9, "Polio 3 (OPV-3)", 3, "WAJIB", "Dosis polio tetes ketiga."));
                    vaccines.add(new VaccineMasterEntity(10, "PCV 2", 3, "WAJIB", "Dosis PCV kedua."));
                    vaccines.add(new VaccineMasterEntity(11, "DPT-HB-Hib 3", 4, "WAJIB", "Dosis DPT-HB-Hib ketiga."));
                    vaccines.add(new VaccineMasterEntity(12, "Polio 4 (OPV-4)", 4, "WAJIB", "Dosis polio tetes keempat."));
                    vaccines.add(new VaccineMasterEntity(13, "Rotavirus 2", 4, "WAJIB", "Dosis Rotavirus kedua."));
                    vaccines.add(new VaccineMasterEntity(14, "Polio Suntik (IPV-1)", 4, "WAJIB", "Dosis polio suntik untuk kekebalan polio ekstra."));
                    vaccines.add(new VaccineMasterEntity(15, "MR (Campak-Rubella)", 9, "WAJIB", "Mencegah campak dan rubella yang memicu stunting & kecacatan bawaan."));
                    vaccines.add(new VaccineMasterEntity(16, "JE (Japanese Encephalitis)", 10, "WAJIB", "Mencegah radang otak akibat virus JE (daerah endemis)."));
                    vaccines.add(new VaccineMasterEntity(17, "PCV 3", 12, "WAJIB", "Dosis penguat PCV ketiga."));
                    vaccines.add(new VaccineMasterEntity(18, "DPT-HB-Hib Lanjutan", 18, "WAJIB", "Dosis penguat DPT-HB-Hib di usia balita."));
                    vaccines.add(new VaccineMasterEntity(19, "MR Lanjutan", 18, "WAJIB", "Dosis penguat Campak-Rubella kedua."));

                    // Tambahan (IDAI Rekomendasi)
                    vaccines.add(new VaccineMasterEntity(20, "Influenza", 6, "TAMBAHAN", "Mencegah flu musiman parah (diberikan berkala setahun sekali)."));
                    vaccines.add(new VaccineMasterEntity(21, "Hepatitis A", 12, "TAMBAHAN", "Mencegah radang hati akut tipe A (2 dosis dengan selang 6-12 bulan)."));
                    vaccines.add(new VaccineMasterEntity(22, "Varisela (Cacar Air)", 18, "TAMBAHAN", "Mencegah cacar air (diberikan 2 dosis dengan selang 6 minggu)."));

                    vaccineDao.insertAll(vaccines);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}
