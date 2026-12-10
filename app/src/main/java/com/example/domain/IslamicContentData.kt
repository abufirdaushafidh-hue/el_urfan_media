package com.example.domain

import com.example.data.model.DhikrItem
import com.example.data.model.DhikrPeriod
import com.example.data.model.HadithItem

object IslamicContentData {

    val dailyHadiths: List<HadithItem> = listOf(
        HadithItem(
            id = "hadith_01",
            topic = "Niat",
            title = "Setiap Amal Tergantung Niatnya",
            arabic = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
            translation = "Sesungguhnya setiap amal perbuatan tergantung pada niatnya, dan sesungguhnya setiap orang akan mendapatkan balasan sesuai dengan apa yang ia niatkan.",
            narrator = "HR. Bukhari & Muslim",
            reflection = "Perbarui niat sebelum memulai aktivitas hari ini agar setiap langkah menjadi bernilai ibadah di sisi Allah."
        ),
        HadithItem(
            id = "hadith_02",
            topic = "Dzikir",
            title = "Dua Kalimat Ringan di Lisan, Berat di Timbangan",
            arabic = "كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي الْمِيزَانِ، حَبِيبَتَانِ إِلَى الرَّحْمَنِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
            translation = "Dua kalimat yang ringan di lisan, namun berat di timbangan amal, dan sangat dicintai oleh Ar-Rahman: Subhanallahi wa bihamdihi, Subhanallahil 'Azhim.",
            narrator = "HR. Bukhari & Muslim",
            reflection = "Basahi lisan dengan tasbih di sela kesibukan untuk menenangkan hati dan memberatkan timbangan kebaikan."
        ),
        HadithItem(
            id = "hadith_03",
            topic = "Sholat",
            title = "Sholat Tepat Waktu Sebagai Amal Terbaik",
            arabic = "أَيُّ الْعَمَلِ أَحَبُّ إِلَى اللَّهِ؟ قَالَ: الصَّلَاةُ عَلَى وَقْتِهَا",
            translation = "Amal apakah yang paling dicintai oleh Allah? Beliau bersabda: Sholat pada waktunya.",
            narrator = "HR. Bukhari & Muslim",
            reflection = "Menjawab panggilan adzan di awal waktu melatih disiplin ruhani sekaligus menjaga ketenangan jiwa."
        ),
        HadithItem(
            id = "hadith_04",
            topic = "Akhlak",
            title = "Senyum adalah Sedekah",
            arabic = "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ",
            translation = "Senyummu di hadapan saudaramu adalah sedekah bagimu.",
            narrator = "HR. Tirmidzi",
            reflection = "Kebaikan tidak selalu membutuhkan harta; wajah yang ramah dan tutur kata lembut sudah menghadirkan pahala sedekah."
        ),
        HadithItem(
            id = "hadith_05",
            topic = "Syukur",
            title = "Keajaiban Urusan Orang Beriman",
            arabic = "عَجَبًا لِأَمْرِ الْمُؤْمِنِ، إِنَّ أَمْرَهُ كُلَّهُ خَيْرٌ، إِنْ أَصَابَتْهُ سَرَّاءُ شَكَرَ فَكَانَ خَيْرًا لَهُ، وَإِنْ أَصَابَتْهُ ضَرَّاءُ صَبَرَ فَكَانَ خَيْرًا لَهُ",
            translation = "Sungguh menakjubkan urusan seorang mukmin. Semua urusannya baik baginya: jika mendapat kelapangan ia bersyukur, dan jika tertimpa kesempitan ia bersabar.",
            narrator = "HR. Muslim",
            reflection = "Dua sayap ketenangan hidup adalah syukur ketika lapang dan sabar ketika diuji."
        ),
        HadithItem(
            id = "hadith_06",
            topic = "Ilmu",
            title = "Kemudahan Jalan Menuju Surga",
            arabic = "مَنْ سَلَكَ طَرِيقًا يَلْتَمِسُ فِيهِ عِلْمًا، سَهَّلَ اللَّهُ لَهُ بِهِ طَرِيقًا إِلَى الْجَنَّةِ",
            translation = "Barang siapa menempuh jalan untuk mencari ilmu, maka Allah akan mudahkan baginya jalan menuju surga.",
            narrator = "HR. Muslim",
            reflection = "Luangkan beberapa menit setiap hari untuk membaca Al-Qur'an, memahami hadits, atau mempelajari ilmu yang bermanfaat."
        ),
        HadithItem(
            id = "hadith_07",
            topic = "Sedekah",
            title = "Harta Tidak Berkurang Karena Sedekah",
            arabic = "مَا نَقَصَتْ صَدَقَةٌ مِنْ مَالٍ، وَمَا زَادَ اللَّهُ عَبْدًا بِعَفْوٍ إِلَّا عِزًّا",
            translation = "Sedekah tidak akan mengurangi harta sedikit pun, dan tidaklah Allah menambah bagi seorang hamba yang pemaaf melainkan kemuliaan.",
            narrator = "HR. Muslim",
            reflection = "Berbagi sebagian rezeki dan memaafkan kesalahan sesama membuka pintu keberkahan yang tak terduga."
        ),
        HadithItem(
            id = "hadith_08",
            topic = "Doa",
            title = "Waktu Mustajab Antara Adzan dan Iqamah",
            arabic = "الدُّعَاءُ لَا يُرَدُّ بَيْنَ الأَذَانِ وَالإِقَامَةِ",
            translation = "Doa tidak akan ditolak di antara waktu adzan dan iqamah.",
            narrator = "HR. Abu Dawud & Tirmidzi",
            reflection = "Manfaatkan jeda singkat setelah mendengar adzan untuk memanjatkan doa terbaik bagi diri, keluarga, dan umat."
        ),
        HadithItem(
            id = "hadith_09",
            topic = "Dzikir",
            title = "Perumpamaan Orang yang Berdzikir",
            arabic = "مَثَلُ الَّذِي يَذْكُرُ رَبَّهُ وَالَّذِي لَا يَذْكُرُ رَبَّهُ، مَثَلُ الْحَيِّ وَالْمَيِّتِ",
            translation = "Perumpamaan orang yang berdzikir mengingat Rabb-nya dengan orang yang tidak berdzikir adalah seperti orang yang hidup dan orang yang mati.",
            narrator = "HR. Bukhari",
            reflection = "Dzikir pagi dan sore menjaga hati tetap hidup, terjaga dari kelalaian, dan berada dalam lindungan Allah."
        ),
        HadithItem(
            id = "hadith_10",
            topic = "Istiqamah",
            title = "Amalan Rutin yang Paling Dicintai",
            arabic = "أَحَبُّ الأَعْمَالِ إِلَى اللَّهِ أَدْوَمُهَا وَإِنْ قَلَّ",
            translation = "Amalan yang paling dicintai oleh Allah adalah amalan yang terus-menerus dikerjakan meskipun sedikit.",
            narrator = "HR. Bukhari & Muslim",
            reflection = "Lebih baik menjaga dzikir ringan, tilawah setengah halaman, atau sholat sunnah rutin setiap hari daripada sesekali dalam jumlah besar."
        )
    )

    val morningDhikr: List<DhikrItem> = listOf(
        DhikrItem(
            id = "pagi_01",
            period = DhikrPeriod.PAGI,
            title = "Ayat Kursi",
            arabic = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ",
            transliteration = "Allahu laa ilaaha illaa huwal hayyul qayyuum, laa ta'khudzuhu sinatuw wa laa nauum...",
            translation = "Allah, tidak ada tuhan selain Dia. Yang Mahahidup, Yang terus menerus mengurus makhluk-Nya, tidak mengantuk dan tidak tidur...",
            benefit = "Barang siapa membacanya di waktu pagi, ia dilindungi dari gangguan jin hingga sore hari (HR. Hakim).",
            targetCount = 1
        ),
        DhikrItem(
            id = "pagi_02",
            period = DhikrPeriod.PAGI,
            title = "Al-Ikhlas, Al-Falaq & An-Nas",
            arabic = "قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ ۝ لَمْ يَلِدْ وَلَمْ يُولَدْ ۝ وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ",
            transliteration = "Qul huwallahu ahad, Allahush shamad, lam yalid wa lam yuulad, wa lam yakul lahu kufuwan ahad (lalu Al-Falaq & An-Nas).",
            translation = "Katakanlah (Muhammad), Dialah Allah Yang Maha Esa. Allah tempat meminta segala sesuatu...",
            benefit = "Membaca tiga surah pelindung masing-masing 3 kali di pagi hari mencukupi perlindungan dari segala keburukan (HR. Abu Dawud).",
            targetCount = 3
        ),
        DhikrItem(
            id = "pagi_03",
            period = DhikrPeriod.PAGI,
            title = "Sayyidul Istighfar",
            arabic = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَىٰ عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            transliteration = "Allahumma anta rabbi laa ilaaha illaa anta, khalaqtani wa ana 'abduka, wa ana 'ala 'ahdika wa wa'dika mastatha'tu...",
            translation = "Ya Allah, Engkau adalah Rabb-ku, tiada tuhan selain Engkau. Engkau menciptakanku dan aku adalah hamba-Mu. Aku memohon ampunan-Mu karena tiada yang mengampuni dosa selain Engkau.",
            benefit = "Penghulu istighfar yang menjanjikan surga bagi pembacanya dengan penuh keyakinan di pagi hari (HR. Bukhari).",
            targetCount = 1
        ),
        DhikrItem(
            id = "pagi_04",
            period = DhikrPeriod.PAGI,
            title = "Dzikir Memasuki Waktu Pagi",
            arabic = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
            transliteration = "Ashbahnaa wa ashbahal mulku lillaah, walhamdulillah, laa ilaaha illallahu wahdahu laa syariikalah...",
            translation = "Kami telah memasuki waktu pagi dan kerajaan hanya milik Allah, segala puji bagi Allah. Tiada tuhan selain Allah Yang Maha Esa, tiada sekutu bagi-Nya.",
            benefit = "Memohon kebaikan hari ini dan berlindung dari kemalasan serta keburukan hari (HR. Muslim).",
            targetCount = 1
        ),
        DhikrItem(
            id = "pagi_05",
            period = DhikrPeriod.PAGI,
            title = "Perlindungan dengan Nama Allah",
            arabic = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            transliteration = "Bismillahilladzii laa yadhurru ma'asmihi syai'un fil ardhi wa laa fis samaa'i wa huwas samii'ul 'aliim.",
            translation = "Dengan nama Allah yang tidak ada sesuatu pun di bumi dan di langit yang dapat memberi mudharat bersama nama-Nya, dan Dialah Yang Maha Mendengar lagi Maha Mengetahui.",
            benefit = "Siapa yang membacanya 3 kali di pagi hari tidak akan tertimpa musibah mendadak hingga sore (HR. Abu Dawud & Tirmidzi).",
            targetCount = 3
        ),
        DhikrItem(
            id = "pagi_06",
            period = DhikrPeriod.PAGI,
            title = "Ridha dengan Islam",
            arabic = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا",
            transliteration = "Radhiitu billahi rabbaa, wa bil islaami diinaa, wa bi Muhammadin shallallahu 'alaihi wa sallama nabiyyaa.",
            translation = "Aku ridha Allah sebagai Rabb-ku, Islam sebagai agamaku, dan Muhammad SAW sebagai nabiku.",
            benefit = "Allah pasti meridhai hamba yang membacanya 3 kali di pagi dan sore hari (HR. Ahmad & Abu Dawud).",
            targetCount = 3
        ),
        DhikrItem(
            id = "pagi_07",
            period = DhikrPeriod.PAGI,
            title = "Tasbih & Tahmid 100x",
            arabic = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            transliteration = "Subhaanallaahi wa bihamdih.",
            translation = "Mahasuci Allah dan segala puji bagi-Nya.",
            benefit = "Diampuni dosa-dosanya meskipun sebanyak buih di lautan dan tidak ada yang membawa amal lebih utama darinya kecuali yang membaca lebih banyak (HR. Muslim).",
            targetCount = 100
        )
    )

    val eveningDhikr: List<DhikrItem> = listOf(
        DhikrItem(
            id = "sore_01",
            period = DhikrPeriod.SORE,
            title = "Ayat Kursi",
            arabic = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ",
            transliteration = "Allahu laa ilaaha illaa huwal hayyul qayyuum, laa ta'khudzuhu sinatuw wa laa nauum...",
            translation = "Allah, tidak ada tuhan selain Dia. Yang Mahahidup, Yang terus menerus mengurus makhluk-Nya, tidak mengantuk dan tidak tidur...",
            benefit = "Barang siapa membacanya di waktu sore, ia dijaga Allah hingga pagi hari (HR. Hakim).",
            targetCount = 1
        ),
        DhikrItem(
            id = "sore_02",
            period = DhikrPeriod.SORE,
            title = "Al-Ikhlas, Al-Falaq & An-Nas",
            arabic = "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ ۝ مِن شَرِّ مَا خَلَقَ",
            transliteration = "Qul huwallahu ahad, Qul a'uudzu birabbil falaq, Qul a'uudzu birabbin naas.",
            translation = "Katakanlah: Aku berlindung kepada Tuhan yang menguasai subuh dari kejahatan makhluk-Nya...",
            benefit = "Dibaca masing-masing 3 kali di waktu sore sebagai penjagaan menyeluruh sepanjang malam (HR. Abu Dawud).",
            targetCount = 3
        ),
        DhikrItem(
            id = "sore_03",
            period = DhikrPeriod.SORE,
            title = "Dzikir Memasuki Waktu Sore",
            arabic = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
            transliteration = "Amsainaa wa amsal mulku lillaah, walhamdulillah, laa ilaaha illallahu wahdahu laa syariikalah...",
            translation = "Kami telah memasuki waktu sore dan kerajaan hanya milik Allah, segala puji bagi Allah. Tiada tuhan selain Allah Yang Maha Esa.",
            benefit = "Memohon kebaikan malam ini dan perlindungan dari keburukan yang ada di dalamnya (HR. Muslim).",
            targetCount = 1
        ),
        DhikrItem(
            id = "sore_04",
            period = DhikrPeriod.SORE,
            title = "Sayyidul Istighfar",
            arabic = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي",
            transliteration = "Allahumma anta rabbi laa ilaaha illaa anta, khalaqtani wa ana 'abduka, abuu'u laka bini'matika 'alayya wa abuu'u bidzanbi faghfirlii...",
            translation = "Ya Allah, Engkau adalah Rabb-ku, tiada tuhan selain Engkau. Aku mengakui nikmat-Mu atasku dan mengakui dosaku, maka ampunilah aku.",
            benefit = "Penutup hari yang penuh taubat dan pengharapan rahmat Allah sebelum beristirahat (HR. Bukhari).",
            targetCount = 1
        ),
        DhikrItem(
            id = "sore_05",
            period = DhikrPeriod.SORE,
            title = "Berlindung dengan Kalimat Sempurna",
            arabic = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ",
            transliteration = "A'uudzu bikalimaatillaahit taammaati min syarri maa khalaq.",
            translation = "Aku berlindung dengan kalimat-kalimat Allah yang sempurna dari kejahatan makhluk yang Dia ciptakan.",
            benefit = "Dibaca 3 kali di waktu sore untuk melindungi diri dan keluarga dari bahaya di malam hari (HR. Muslim).",
            targetCount = 3
        ),
        DhikrItem(
            id = "sore_06",
            period = DhikrPeriod.SORE,
            title = "Hasbiyallahu (Cukuplah Allah Bagiku)",
            arabic = "حَسْبِيَ اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ ۖ عَلَيْهِ تَوَكَّلْتُ ۖ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ",
            transliteration = "Hasbiyallahu laa ilaaha illaa huwa 'alaihi tawakkaltu wa huwa rabbul 'arsyil 'azhiim.",
            translation = "Cukuplah Allah bagiku; tidak ada tuhan selain Dia. Hanya kepada-Nya aku bertawakal, dan Dia adalah Tuhan pemilik 'Arsy yang agung.",
            benefit = "Dibaca 7 kali pada waktu pagi dan sore, Allah akan mencukupi segala urusan dunia dan akhiratnya (HR. Abu Dawud).",
            targetCount = 7
        ),
        DhikrItem(
            id = "sore_07",
            period = DhikrPeriod.SORE,
            title = "Sholawat Nabi 10x",
            arabic = "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ",
            transliteration = "Allahumma shalli wa sallim 'alaa nabiyyinaa Muhammad.",
            translation = "Ya Allah, limpahkanlah sholawat dan salam kepada Nabi kami Muhammad.",
            benefit = "Barang siapa bersholawat 10 kali di pagi dan sore hari, ia akan memperoleh syafaat Nabi SAW di hari kiamat (HR. Thabrani).",
            targetCount = 10
        )
    )

    fun hadithForDayOfYear(dayOfYear: Int): HadithItem {
        val index = ((dayOfYear - 1).coerceAtLeast(0)) % dailyHadiths.size
        return dailyHadiths[index]
    }
}
