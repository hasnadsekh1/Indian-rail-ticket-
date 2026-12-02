package com.example.data

object RailDataRepository {

    val stationCodes: List<StationCodeEntry> = listOf(
        StationCodeEntry("NMKA", "Namkhana", "নামখানা", "Eastern Railway (SDAH)", "Sealdah South Terminus"),
        StationCodeEntry("SDAH", "Sealdah", "শিয়ালদহ", "Eastern Railway (SDAH)", "Main Kolkata Suburban Hub"),
        StationCodeEntry("HWH", "Howrah Junction", "হাওড়া জংশন", "Eastern / SE Railway", "Busiest Rail Terminal in India"),
        StationCodeEntry("NJP", "New Jalpaiguri", "নিউ জলপাইগুড়ি", "Northeast Frontier (NFR)", "North Bengal & Darjeeling Gateway"),
        StationCodeEntry("KWDP", "Kakdwip", "কাকদ্বীপ", "Eastern Railway (SDAH)", "Sealdah South • Sagar Island Ferry"),
        StationCodeEntry("DH", "Diamond Harbour", "ডায়মন্ড হারবার", "Eastern Railway (SDAH)", "Sealdah South Branch Terminus"),
        StationCodeEntry("CG", "Canning", "ক্যানিং", "Eastern Railway (SDAH)", "Sundarbans Gateway • Sealdah South"),
        StationCodeEntry("LKPR", "Lakshmikantapur", "লক্ষ্মীকান্তপুর", "Eastern Railway (SDAH)", "Sealdah South Junction"),
        StationCodeEntry("BRP", "Baruipur Junction", "বারুইপুর জংশন", "Eastern Railway (SDAH)", "Sealdah South Major Junction"),
        StationCodeEntry("SPR", "Sonarpur Junction", "সোনারপুর জংশন", "Eastern Railway (SDAH)", "Canning / Baruipur Split"),
        StationCodeEntry("BLN", "Ballygunge Junction", "বালিগঞ্জ জংশন", "Eastern Railway (SDAH)", "South Kolkata Interchange"),
        StationCodeEntry("JDP", "Jadavpur", "যাদবপুর", "Eastern Railway (SDAH)", "Sealdah South Urban Stop"),
        StationCodeEntry("RHA", "Ranaghat Junction", "রানাঘাট জংশন", "Eastern Railway (SDAH)", "Sealdah North Main Junction"),
        StationCodeEntry("KNJ", "Krishnanagar City", "কৃষ্ণনগর সিটি", "Eastern Railway (SDAH)", "Sealdah North Nadia Hub"),
        StationCodeEntry("BNJ", "Bangaon Junction", "বনগাঁ জংশন", "Eastern Railway (SDAH)", "Sealdah North Border Terminus"),
        StationCodeEntry("BT", "Barasat Junction", "বারাসাত জংশন", "Eastern Railway (SDAH)", "Sealdah North • Hasnabad Split"),
        StationCodeEntry("DDJ", "Dum Dum Junction", "দমদম জংশন", "Eastern Railway (SDAH)", "Metro Blue Line Interchange"),
        StationCodeEntry("BDC", "Bandel Junction", "ব্যান্ডেল জংশন", "Eastern Railway (HWH)", "Howrah Main / Katwa Junction"),
        StationCodeEntry("BWN", "Barddhaman Junction", "বর্ধমান জংশন", "Eastern Railway (HWH)", "Howrah Main & Chord Junction"),
        StationCodeEntry("TAK", "Tarakeswar", "তারকেশ্বর", "Eastern Railway (HWH)", "Howrah–Sheoraphuli Branch"),
        StationCodeEntry("KGP", "Kharagpur Junction", "খড়গপুর জংশন", "South Eastern Railway", "Major Junction • Longest Platform"),
        StationCodeEntry("SGUJ", "Siliguri Junction", "শিলিগুড়ি জংশন", "Northeast Frontier (NFR)", "North Bengal DEMU & Toy Train"),
        StationCodeEntry("APDJ", "Alipurduar Junction", "আলিপুরদুয়ার জংশন", "Northeast Frontier (NFR)", "Dooars Corridor"),
        StationCodeEntry("MLDT", "Malda Town", "মালদা টাউন", "Eastern Railway", "North-South Bengal Rail Bridge"),
        StationCodeEntry("KOAA", "Kolkata Terminal", "কলকাতা স্টেশন", "Eastern Railway", "Chitpur Terminal"),
        StationCodeEntry("NDLS", "New Delhi", "নয়াদিল্লি", "Northern Railway", "National Capital Hub"),
        StationCodeEntry("CSMT", "Chhatrapati Shivaji Maharaj T.", "মুম্বাই সিএসএমটি", "Central Railway", "Mumbai Heritage Terminal"),
        StationCodeEntry("MAS", "MGR Chennai Central", "চেন্নাই সেন্ট্রাল", "Southern Railway", "South India Hub")
    )

    val localTrains: List<LocalTrain> = listOf(
        // SEALDAH SOUTH: Namkhana & Kakdwip
        LocalTrain(
            id = "loc_34792",
            number = "34792",
            nameEn = "Sealdah – Namkhana Local",
            nameBn = "শিয়ালদহ – নামখানা লোকাল",
            corridor = LocalCorridor.SEALDAH_SOUTH,
            southBranch = SealdahSouthBranch.NAMKHANA,
            departureTime = "05:32",
            arrivalTime = "08:05",
            frequency = "Daily",
            coaches = "12-Car EMU",
            platform = "PF 16",
            fareInr = 25,
            stops = listOf(
                RouteStop("Sealdah", "শিয়ালদহ", "SDAH", "05:32", 0.0, 22.5656, 88.3705, "PF 16"),
                RouteStop("Ballygunge Jn", "বালিগঞ্জ জংশন", "BLN", "05:44", 6.0, 22.5269, 88.3688, "PF 3"),
                RouteStop("Jadavpur", "যাদবপুর", "JDP", "05:51", 9.5, 22.4966, 88.3746, "PF 2"),
                RouteStop("Sonarpur Jn", "সোনারপুর জংশন", "SPR", "06:04", 16.5, 22.4439, 88.4267, "PF 2"),
                RouteStop("Baruipur Jn", "বারুইপুর জংশন", "BRP", "06:16", 24.5, 22.3596, 88.4317, "PF 3"),
                RouteStop("Lakshmikantapur", "লক্ষ্মীকান্তপুর", "LKPR", "07:02", 61.0, 22.1098, 88.3228, "PF 2"),
                RouteStop("Nischintapur", "নিশ্চিন্তপুর", "NCP", "07:28", 80.0, 21.9585, 88.2412, "PF 1"),
                RouteStop("Kakdwip", "কাকদ্বীপ", "KWDP", "07:45", 94.0, 21.8763, 88.1852, "PF 1"),
                RouteStop("Namkhana", "নামখানা", "NMKA", "08:05", 108.0, 21.7689, 88.2314, "PF 1")
            )
        ),
        LocalTrain(
            id = "loc_34791",
            number = "34791",
            nameEn = "Namkhana – Sealdah Local",
            nameBn = "নামখানা – শিয়ালদহ লোকাল",
            corridor = LocalCorridor.SEALDAH_SOUTH,
            southBranch = SealdahSouthBranch.NAMKHANA,
            departureTime = "06:18",
            arrivalTime = "08:52",
            frequency = "Daily",
            coaches = "12-Car EMU",
            platform = "PF 1",
            fareInr = 25,
            stops = listOf(
                RouteStop("Namkhana", "নামখানা", "NMKA", "06:18", 0.0, 21.7689, 88.2314, "PF 1"),
                RouteStop("Kakdwip", "কাকদ্বীপ", "KWDP", "06:36", 14.0, 21.8763, 88.1852, "PF 2"),
                RouteStop("Kulpi", "কুলপি", "KLP", "06:58", 35.0, 22.0752, 88.2446, "PF 1"),
                RouteStop("Lakshmikantapur", "লক্ষ্মীকান্তপুর", "LKPR", "07:18", 47.0, 22.1098, 88.3228, "PF 1"),
                RouteStop("Baruipur Jn", "বারুইপুর জংশন", "BRP", "08:04", 83.5, 22.3596, 88.4317, "PF 2"),
                RouteStop("Sonarpur Jn", "সোনারপুর জংশন", "SPR", "08:16", 91.5, 22.4439, 88.4267, "PF 1"),
                RouteStop("Ballygunge Jn", "বালিগঞ্জ জংশন", "BLN", "08:38", 102.0, 22.5269, 88.3688, "PF 2"),
                RouteStop("Sealdah", "শিয়ালদহ", "SDAH", "08:52", 108.0, 22.5656, 88.3705, "PF 17")
            )
        ),
        LocalTrain(
            id = "loc_34744",
            number = "34744",
            nameEn = "Sealdah – Kakdwip Galloping Local",
            nameBn = "শিয়ালদহ – কাকদ্বীপ লোকাল",
            corridor = LocalCorridor.SEALDAH_SOUTH,
            southBranch = SealdahSouthBranch.KAKDWIP,
            departureTime = "13:20",
            arrivalTime = "15:25",
            frequency = "Daily",
            coaches = "12-Car EMU",
            platform = "PF 18",
            fareInr = 25,
            stops = listOf(
                RouteStop("Sealdah", "শিয়ালদহ", "SDAH", "13:20", 0.0, 22.5656, 88.3705, "PF 18"),
                RouteStop("Ballygunge Jn", "বালিগঞ্জ জংশন", "BLN", "13:32", 6.0, 22.5269, 88.3688, "PF 3"),
                RouteStop("Sonarpur Jn", "সোনারপুর জংশন", "SPR", "13:50", 16.5, 22.4439, 88.4267, "PF 2"),
                RouteStop("Baruipur Jn", "বারুইপুর জংশন", "BRP", "14:02", 24.5, 22.3596, 88.4317, "PF 3"),
                RouteStop("Joynagar Majilpur", "জয়নগর মজিলপুর", "JNM", "14:32", 49.0, 22.1772, 88.4258, "PF 2"),
                RouteStop("Lakshmikantapur", "লক্ষ্মীকান্তপুর", "LKPR", "14:48", 61.0, 22.1098, 88.3228, "PF 2"),
                RouteStop("Kakdwip", "কাকদ্বীপ", "KWDP", "15:25", 94.0, 21.8763, 88.1852, "PF 1")
            )
        ),
        LocalTrain(
            id = "loc_34826",
            number = "34826",
            nameEn = "Sealdah – Diamond Harbour Local",
            nameBn = "শিয়ালদহ – ডায়মন্ড হারবার লোকাল",
            corridor = LocalCorridor.SEALDAH_SOUTH,
            southBranch = SealdahSouthBranch.DIAMOND_HARBOUR,
            departureTime = "08:12",
            arrivalTime = "09:42",
            frequency = "Daily",
            coaches = "12-Car EMU",
            platform = "PF 15",
            fareInr = 15,
            stops = listOf(
                RouteStop("Sealdah", "শিয়ালদহ", "SDAH", "08:12", 0.0, 22.5656, 88.3705, "PF 15"),
                RouteStop("Ballygunge Jn", "বালিগঞ্জ জংশন", "BLN", "08:23", 6.0, 22.5269, 88.3688, "PF 3"),
                RouteStop("Sonarpur Jn", "সোনারপুর জংশন", "SPR", "08:41", 16.5, 22.4439, 88.4267, "PF 2"),
                RouteStop("Baruipur Jn", "বারুইপুর জংশন", "BRP", "08:53", 24.5, 22.3596, 88.4317, "PF 4"),
                RouteStop("Magrahat", "মগরাহাট", "MGT", "09:14", 40.0, 22.2443, 88.3689, "PF 2"),
                RouteStop("Diamond Harbour", "ডায়মন্ড হারবার", "DH", "09:42", 60.0, 22.1927, 88.1895, "PF 1")
            )
        ),
        LocalTrain(
            id = "loc_34518",
            number = "34518",
            nameEn = "Sealdah – Canning Local",
            nameBn = "শিয়ালদহ – ক্যানিং লোকাল",
            corridor = LocalCorridor.SEALDAH_SOUTH,
            southBranch = SealdahSouthBranch.CANNING,
            departureTime = "07:05",
            arrivalTime = "08:18",
            frequency = "Daily",
            coaches = "12-Car EMU",
            platform = "PF 19",
            fareInr = 15,
            stops = listOf(
                RouteStop("Sealdah", "শিয়ালদহ", "SDAH", "07:05", 0.0, 22.5656, 88.3705, "PF 19"),
                RouteStop("Ballygunge Jn", "বালিগঞ্জ জংশন", "BLN", "07:16", 6.0, 22.5269, 88.3688, "PF 3"),
                RouteStop("Sonarpur Jn", "সোনারপুর জংশন", "SPR", "07:34", 16.5, 22.4439, 88.4267, "PF 4"),
                RouteStop("Ghutiari Sharif", "ঘুটিয়ারি শরিফ", "GOF", "07:54", 31.0, 22.3623, 88.5504, "PF 2"),
                RouteStop("Taldi", "তালদি", "TLX", "08:06", 39.0, 22.3369, 88.6105, "PF 1"),
                RouteStop("Canning", "ক্যানিং", "CG", "08:18", 45.0, 22.3106, 88.6656, "PF 1")
            )
        ),
        LocalTrain(
            id = "loc_34721_ladies",
            number = "34721",
            nameEn = "Lakshmikantapur – Sealdah Matribhumi Ladies",
            nameBn = "লক্ষ্মীকান্তপুর – শিয়ালদহ মাতৃভূমি লেডিস",
            corridor = LocalCorridor.SEALDAH_SOUTH,
            southBranch = SealdahSouthBranch.LAKSHMIKANTAPUR,
            departureTime = "08:25",
            arrivalTime = "10:02",
            frequency = "Mon–Sat",
            coaches = "12-Car Matribhumi",
            isLadiesSpecial = true,
            platform = "PF 1",
            fareInr = 15,
            stops = listOf(
                RouteStop("Lakshmikantapur", "লক্ষ্মীকান্তপুর", "LKPR", "08:25", 0.0, 22.1098, 88.3228, "PF 1"),
                RouteStop("Dakshin Barasat", "দক্ষিণ বারাসাত", "DBT", "08:47", 19.0, 22.2266, 88.4426, "PF 1"),
                RouteStop("Baruipur Jn", "বারুইপুর জংশন", "BRP", "09:12", 36.5, 22.3596, 88.4317, "PF 1"),
                RouteStop("Sonarpur Jn", "সোনারপুর জংশন", "SPR", "09:24", 44.5, 22.4439, 88.4267, "PF 1"),
                RouteStop("Ballygunge Jn", "বালিগঞ্জ জংশন", "BLN", "09:47", 55.0, 22.5269, 88.3688, "PF 2"),
                RouteStop("Sealdah", "শিয়ালদহ", "SDAH", "10:02", 61.0, 22.5656, 88.3705, "PF 16")
            )
        ),

        // SEALDAH NORTH
        LocalTrain(
            id = "loc_31615",
            number = "31615",
            nameEn = "Sealdah – Ranaghat Local",
            nameBn = "শিয়ালদহ – রানাঘাট লোকাল",
            corridor = LocalCorridor.SEALDAH_NORTH,
            departureTime = "06:45",
            arrivalTime = "08:25",
            frequency = "Daily",
            coaches = "12-Car EMU",
            platform = "PF 4",
            fareInr = 20,
            stops = listOf(
                RouteStop("Sealdah", "শিয়ালদহ", "SDAH", "06:45", 0.0, 22.5656, 88.3705, "PF 4"),
                RouteStop("Dum Dum Jn", "দমদম জংশন", "DDJ", "06:58", 7.0, 22.6214, 88.3929, "PF 2"),
                RouteStop("Barrackpore", "ব্যারাকপুর", "BP", "07:21", 22.0, 22.7606, 88.3702, "PF 2"),
                RouteStop("Naihati Jn", "নৈহাটি জংশন", "NH", "07:42", 38.0, 22.8931, 88.4197, "PF 3"),
                RouteStop("Kalyani", "কল্যাণী", "KYI", "07:56", 48.0, 22.9747, 88.4488, "PF 2"),
                RouteStop("Ranaghat Jn", "রানাঘাট জংশন", "RHA", "08:25", 74.0, 23.1782, 88.5673, "PF 1")
            )
        ),
        LocalTrain(
            id = "loc_33817",
            number = "33817",
            nameEn = "Sealdah – Bangaon Local",
            nameBn = "শিয়ালদহ – বনগাঁ লোকাল",
            corridor = LocalCorridor.SEALDAH_NORTH,
            departureTime = "09:10",
            arrivalTime = "10:58",
            frequency = "Daily",
            coaches = "12-Car EMU",
            platform = "PF 2",
            fareInr = 20,
            stops = listOf(
                RouteStop("Sealdah", "শিয়ালদহ", "SDAH", "09:10", 0.0, 22.5656, 88.3705, "PF 2"),
                RouteStop("Dum Dum Jn", "দমদম জংশন", "DDJ", "09:22", 7.0, 22.6214, 88.3929, "PF 4"),
                RouteStop("Barasat Jn", "বারাসাত জংশন", "BT", "09:48", 23.0, 22.7248, 88.4810, "PF 3"),
                RouteStop("Habra", "হাবড়া", "HB", "10:19", 45.0, 22.8427, 88.6531, "PF 2"),
                RouteStop("Bangaon Jn", "বনগাঁ জংশন", "BNJ", "10:58", 77.0, 23.0435, 88.8318, "PF 1")
            )
        ),
        LocalTrain(
            id = "loc_31819",
            number = "31819",
            nameEn = "Sealdah – Krishnanagar City Local",
            nameBn = "শিয়ালদহ – কৃষ্ণনগর সিটি লোকাল",
            corridor = LocalCorridor.SEALDAH_NORTH,
            departureTime = "17:20",
            arrivalTime = "19:48",
            frequency = "Daily",
            coaches = "12-Car EMU",
            platform = "PF 5",
            fareInr = 25,
            stops = listOf(
                RouteStop("Sealdah", "শিয়ালদহ", "SDAH", "17:20", 0.0, 22.5656, 88.3705, "PF 5"),
                RouteStop("Dum Dum Jn", "দমদম জংশন", "DDJ", "17:32", 7.0, 22.6214, 88.3929, "PF 2"),
                RouteStop("Naihati Jn", "নৈহাটি জংশন", "NH", "18:16", 38.0, 22.8931, 88.4197, "PF 2"),
                RouteStop("Ranaghat Jn", "রানাঘাট জংশন", "RHA", "19:05", 74.0, 23.1782, 88.5673, "PF 4"),
                RouteStop("Krishnanagar City", "কৃষ্ণনগর সিটি", "KNJ", "19:48", 100.0, 23.4013, 88.5021, "PF 1")
            )
        ),

        // HOWRAH DIVISION
        LocalTrain(
            id = "loc_37221",
            number = "37221",
            nameEn = "Howrah – Bandel Local",
            nameBn = "হাওড়া – ব্যান্ডেল লোকাল",
            corridor = LocalCorridor.HOWRAH,
            departureTime = "07:40",
            arrivalTime = "08:42",
            frequency = "Daily",
            coaches = "12-Car EMU",
            platform = "PF 3",
            fareInr = 10,
            stops = listOf(
                RouteStop("Howrah Jn", "হাওড়া জংশন", "HWH", "07:40", 0.0, 22.5839, 88.3426, "PF 3"),
                RouteStop("Bally", "বালি", "BLY", "07:55", 10.0, 22.6517, 88.3401, "PF 2"),
                RouteStop("Serampore", "শ্রীরামপুর", "SRP", "08:11", 20.0, 22.7525, 88.3421, "PF 2"),
                RouteStop("Chandannagar", "চন্দননগর", "CGR", "08:27", 33.0, 22.8669, 88.3672, "PF 2"),
                RouteStop("Bandel Jn", "ব্যান্ডেল জংশন", "BDC", "08:42", 40.0, 22.9234, 88.3782, "PF 2")
            )
        ),
        LocalTrain(
            id = "loc_37819",
            number = "37819",
            nameEn = "Howrah – Barddhaman Main Local",
            nameBn = "হাওড়া – বর্ধমান মেইন লোকাল",
            corridor = LocalCorridor.HOWRAH,
            departureTime = "10:15",
            arrivalTime = "12:38",
            frequency = "Daily",
            coaches = "12-Car EMU",
            platform = "PF 6",
            fareInr = 25,
            stops = listOf(
                RouteStop("Howrah Jn", "হাওড়া জংশন", "HWH", "10:15", 0.0, 22.5839, 88.3426, "PF 6"),
                RouteStop("Sheoraphuli", "শেওড়াফুলি", "SHE", "10:48", 23.0, 22.7715, 88.3274, "PF 2"),
                RouteStop("Bandel Jn", "ব্যান্ডেল জংশন", "BDC", "11:12", 40.0, 22.9234, 88.3782, "PF 4"),
                RouteStop("Memari", "মেমারি", "MYM", "12:08", 82.0, 23.1753, 88.1072, "PF 2"),
                RouteStop("Barddhaman Jn", "বর্ধমান জংশন", "BWN", "12:38", 107.0, 23.2505, 87.8700, "PF 2")
            )
        ),
        LocalTrain(
            id = "loc_38707",
            number = "38707",
            nameEn = "Howrah – Kharagpur Local",
            nameBn = "হাওড়া – খড়গপুর লোকাল",
            corridor = LocalCorridor.HOWRAH,
            departureTime = "06:25",
            arrivalTime = "09:10",
            frequency = "Daily",
            coaches = "12-Car SER EMU",
            platform = "PF 19",
            fareInr = 30,
            stops = listOf(
                RouteStop("Howrah Jn", "হাওড়া জংশন", "HWH", "06:25", 0.0, 22.5839, 88.3426, "PF 19"),
                RouteStop("Santragachi", "সাঁতরাগাছি", "SRC", "06:41", 8.0, 22.5825, 88.2842, "PF 4"),
                RouteStop("Uluberia", "উলুবেড়িয়া", "ULB", "07:18", 33.0, 22.4682, 88.1066, "PF 2"),
                RouteStop("Mecheda", "মেচেদা", "MCA", "07:55", 59.0, 22.4114, 87.8617, "PF 2"),
                RouteStop("Panskura Jn", "পাঁশকুড়া জংশন", "PKU", "08:16", 71.0, 22.3979, 87.7418, "PF 3"),
                RouteStop("Kharagpur Jn", "খড়গপুর জংশন", "KGP", "09:10", 116.0, 22.3396, 87.3250, "PF 4")
            )
        ),

        // NORTH BENGAL
        LocalTrain(
            id = "loc_07525",
            number = "07525",
            nameEn = "Siliguri – New Bongaigaon DEMU",
            nameBn = "শিলিগুড়ি – আলিপুরদুয়ার ডেমু",
            corridor = LocalCorridor.NORTH_BENGAL,
            departureTime = "06:10",
            arrivalTime = "10:15",
            frequency = "Daily",
            coaches = "8-Car DEMU",
            platform = "PF 2",
            fareInr = 35,
            stops = listOf(
                RouteStop("Siliguri Jn", "শিলিগুড়ি জংশন", "SGUJ", "06:10", 0.0, 26.7310, 88.4234, "PF 2"),
                RouteStop("New Mal Jn", "নিউ মাল জংশন", "NMZ", "07:35", 52.0, 26.8669, 88.7429, "PF 1"),
                RouteStop("Hasimara", "হাসিমারা", "HSA", "09:05", 119.0, 26.7327, 89.3547, "PF 1"),
                RouteStop("Alipurduar Jn", "আলিপুরদুয়ার জংশন", "APDJ", "10:15", 162.0, 26.5262, 89.5413, "PF 2")
            )
        ),
        LocalTrain(
            id = "loc_05750",
            number = "05750",
            nameEn = "NJP – Haldibari Passenger DEMU",
            nameBn = "নিউ জলপাইগুড়ি – হলদিবাড়ি ডেমু",
            corridor = LocalCorridor.NORTH_BENGAL,
            departureTime = "08:30",
            arrivalTime = "10:00",
            frequency = "Daily",
            coaches = "8-Car DEMU",
            platform = "PF 1A",
            fareInr = 20,
            stops = listOf(
                RouteStop("New Jalpaiguri", "নিউ জলপাইগুড়ি", "NJP", "08:30", 0.0, 26.6845, 88.4426, "PF 1A"),
                RouteStop("Ambari Falakata", "আম্বারি ফালাকাটা", "ABFC", "08:46", 11.0, 26.6121, 88.5162, "PF 1"),
                RouteStop("Jalpaiguri", "জলপাইগুড়ি", "JPG", "09:20", 37.0, 26.5276, 88.7204, "PF 1"),
                RouteStop("Haldibari", "হলদিবাড়ি", "HDB", "10:00", 59.0, 26.3324, 88.7717, "PF 1")
            )
        ),

        // MIDDAY, EVENING & LATE-NIGHT COMMUTER COVERAGE (Sealdah South, North, Howrah & North Bengal)
        LocalTrain(
            id = "loc_34796",
            number = "34796",
            nameEn = "Sealdah – Namkhana Midday Local",
            nameBn = "শিয়ালদহ – নামখানা দুপুরের লোকাল",
            corridor = LocalCorridor.SEALDAH_SOUTH,
            southBranch = SealdahSouthBranch.NAMKHANA,
            departureTime = "10:50",
            arrivalTime = "13:28",
            frequency = "Daily",
            coaches = "12-Car EMU",
            platform = "PF 16",
            fareInr = 25,
            stops = listOf(
                RouteStop("Sealdah", "শিয়ালদহ", "SDAH", "10:50", 0.0, 22.5656, 88.3705, "PF 16"),
                RouteStop("Ballygunge Jn", "বালিগঞ্জ জংশন", "BLN", "11:02", 6.0, 22.5269, 88.3688, "PF 3"),
                RouteStop("Sonarpur Jn", "সোনারপুর জংশন", "SPR", "11:21", 16.5, 22.4439, 88.4267, "PF 2"),
                RouteStop("Baruipur Jn", "বারুইপুর জংশন", "BRP", "11:34", 24.5, 22.3596, 88.4317, "PF 3"),
                RouteStop("Lakshmikantapur", "লক্ষ্মীকান্তপুর", "LKPR", "12:22", 61.0, 22.1098, 88.3228, "PF 2"),
                RouteStop("Kakdwip", "কাকদ্বীপ", "KWDP", "13:05", 94.0, 21.8763, 88.1852, "PF 1"),
                RouteStop("Namkhana", "নামখানা", "NMKA", "13:28", 108.0, 21.7689, 88.2314, "PF 1")
            )
        ),
        LocalTrain(
            id = "loc_34840",
            number = "34840",
            nameEn = "Sealdah – Diamond Harbour Afternoon Local",
            nameBn = "শিয়ালদহ – ডায়মন্ড হারবার বিকেলের লোকাল",
            corridor = LocalCorridor.SEALDAH_SOUTH,
            southBranch = SealdahSouthBranch.DIAMOND_HARBOUR,
            departureTime = "15:10",
            arrivalTime = "16:46",
            frequency = "Daily",
            coaches = "12-Car EMU",
            platform = "PF 15",
            fareInr = 15,
            stops = listOf(
                RouteStop("Sealdah", "শিয়ালদহ", "SDAH", "15:10", 0.0, 22.5656, 88.3705, "PF 15"),
                RouteStop("Ballygunge Jn", "বালিগঞ্জ জংশন", "BLN", "15:22", 6.0, 22.5269, 88.3688, "PF 3"),
                RouteStop("Sonarpur Jn", "সোনারপুর জংশন", "SPR", "15:40", 16.5, 22.4439, 88.4267, "PF 2"),
                RouteStop("Baruipur Jn", "বারুইপুর জংশন", "BRP", "15:52", 24.5, 22.3596, 88.4317, "PF 4"),
                RouteStop("Magrahat", "মগরাহাট", "MGT", "16:15", 40.0, 22.2443, 88.3689, "PF 2"),
                RouteStop("Diamond Harbour", "ডায়মন্ড হারবার", "DH", "16:46", 60.0, 22.1927, 88.1895, "PF 1")
            )
        ),
        LocalTrain(
            id = "loc_34798",
            number = "34798",
            nameEn = "Sealdah – Namkhana Evening Local",
            nameBn = "শিয়ালদহ – নামখানা সন্ধ্যার লোকাল",
            corridor = LocalCorridor.SEALDAH_SOUTH,
            southBranch = SealdahSouthBranch.NAMKHANA,
            departureTime = "18:30",
            arrivalTime = "21:08",
            frequency = "Daily",
            coaches = "12-Car EMU",
            platform = "PF 17",
            fareInr = 25,
            stops = listOf(
                RouteStop("Sealdah", "শিয়ালদহ", "SDAH", "18:30", 0.0, 22.5656, 88.3705, "PF 17"),
                RouteStop("Ballygunge Jn", "বালিগঞ্জ জংশন", "BLN", "18:43", 6.0, 22.5269, 88.3688, "PF 3"),
                RouteStop("Sonarpur Jn", "সোনারপুর জংশন", "SPR", "19:02", 16.5, 22.4439, 88.4267, "PF 2"),
                RouteStop("Baruipur Jn", "বারুইপুর জংশন", "BRP", "19:15", 24.5, 22.3596, 88.4317, "PF 3"),
                RouteStop("Lakshmikantapur", "লক্ষ্মীকান্তপুর", "LKPR", "20:04", 61.0, 22.1098, 88.3228, "PF 2"),
                RouteStop("Kakdwip", "কাকদ্বীপ", "KWDP", "20:46", 94.0, 21.8763, 88.1852, "PF 1"),
                RouteStop("Namkhana", "নামখানা", "NMKA", "21:08", 108.0, 21.7689, 88.2314, "PF 1")
            )
        ),
        LocalTrain(
            id = "loc_34546",
            number = "34546",
            nameEn = "Sealdah – Canning Late Evening Local",
            nameBn = "শিয়ালদহ – ক্যানিং রাতের লোকাল",
            corridor = LocalCorridor.SEALDAH_SOUTH,
            southBranch = SealdahSouthBranch.CANNING,
            departureTime = "21:15",
            arrivalTime = "22:32",
            frequency = "Daily",
            coaches = "12-Car EMU",
            platform = "PF 19",
            fareInr = 15,
            stops = listOf(
                RouteStop("Sealdah", "শিয়ালদহ", "SDAH", "21:15", 0.0, 22.5656, 88.3705, "PF 19"),
                RouteStop("Ballygunge Jn", "বালিগঞ্জ জংশন", "BLN", "21:27", 6.0, 22.5269, 88.3688, "PF 3"),
                RouteStop("Sonarpur Jn", "সোনারপুর জংশন", "SPR", "21:46", 16.5, 22.4439, 88.4267, "PF 4"),
                RouteStop("Ghutiari Sharif", "ঘুটিয়ারি শরিফ", "GOF", "22:07", 31.0, 22.3623, 88.5504, "PF 2"),
                RouteStop("Canning", "ক্যানিং", "CG", "22:32", 45.0, 22.3106, 88.6656, "PF 1")
            )
        ),
        LocalTrain(
            id = "loc_37845",
            number = "37845",
            nameEn = "Howrah – Barddhaman Evening Local",
            nameBn = "হাওড়া – বর্ধমান সন্ধ্যার লোকাল",
            corridor = LocalCorridor.HOWRAH,
            departureTime = "19:45",
            arrivalTime = "22:15",
            frequency = "Daily",
            coaches = "12-Car EMU",
            platform = "PF 6",
            fareInr = 25,
            stops = listOf(
                RouteStop("Howrah Jn", "হাওড়া জংশন", "HWH", "19:45", 0.0, 22.5839, 88.3426, "PF 6"),
                RouteStop("Sheoraphuli", "শেওড়াফুলি", "SHE", "20:18", 23.0, 22.7715, 88.3274, "PF 2"),
                RouteStop("Bandel Jn", "ব্যান্ডেল জংশন", "BDC", "20:42", 40.0, 22.9234, 88.3782, "PF 4"),
                RouteStop("Memari", "মেমারি", "MYM", "21:42", 82.0, 23.1753, 88.1072, "PF 2"),
                RouteStop("Barddhaman Jn", "বর্ধমান জংশন", "BWN", "22:15", 107.0, 23.2505, 87.8700, "PF 2")
            )
        ),
        LocalTrain(
            id = "loc_31631",
            number = "31631",
            nameEn = "Sealdah – Ranaghat Last Local",
            nameBn = "শিয়ালদহ – রানাঘাট শেষ লোকাল",
            corridor = LocalCorridor.SEALDAH_NORTH,
            departureTime = "22:45",
            arrivalTime = "00:30",
            frequency = "Daily",
            coaches = "12-Car EMU",
            platform = "PF 4",
            fareInr = 20,
            stops = listOf(
                RouteStop("Sealdah", "শিয়ালদহ", "SDAH", "22:45", 0.0, 22.5656, 88.3705, "PF 4"),
                RouteStop("Dum Dum Jn", "দমদম জংশন", "DDJ", "22:58", 7.0, 22.6214, 88.3929, "PF 2"),
                RouteStop("Barrackpore", "ব্যারাকপুর", "BP", "23:22", 22.0, 22.7606, 88.3702, "PF 2"),
                RouteStop("Naihati Jn", "নৈহাটি জংশন", "NH", "23:44", 38.0, 22.8931, 88.4197, "PF 3"),
                RouteStop("Kalyani", "কল্যাণী", "KYI", "23:59", 48.0, 22.9747, 88.4488, "PF 2"),
                RouteStop("Ranaghat Jn", "রানাঘাট জংশন", "RHA", "00:30", 74.0, 23.1782, 88.5673, "PF 1")
            )
        )
    )

    private val vandeBharatCoaches = listOf(
        CoachUnit("C1", CoachType.CHAIR_CAR, "AC Chair Car (Driving Trailer • 44 seats)"),
        CoachUnit("C2", CoachType.CHAIR_CAR, "AC Chair Car (78 seats • Charging Points)"),
        CoachUnit("C3", CoachType.CHAIR_CAR, "AC Chair Car (78 seats • Bio-Vacuum Toilet)"),
        CoachUnit("C4", CoachType.CHAIR_CAR, "AC Chair Car (78 seats • Wi-Fi Infotainment)"),
        CoachUnit("E1", CoachType.EXEC_CHAIR, "Executive Chair Car (52 Rotating Seats • Meals)"),
        CoachUnit("C5", CoachType.CHAIR_CAR, "AC Chair Car (78 seats)"),
        CoachUnit("C6", CoachType.CHAIR_CAR, "AC Chair Car (78 seats)"),
        CoachUnit("C7", CoachType.CHAIR_CAR, "AC Chair Car (78 seats)"),
        CoachUnit("E2", CoachType.EXEC_CHAIR, "Executive Chair Car (52 Rotating Seats)"),
        CoachUnit("C8", CoachType.CHAIR_CAR, "AC Chair Car (End Driving Trailer)")
    )

    private val rajdhaniCoaches = listOf(
        CoachUnit("ENG", CoachType.ENGINE, "WAP-7 Electric Locomotive (6000 HP)"),
        CoachUnit("EOG", CoachType.GENERATOR, "End-On Generator Power Car"),
        CoachUnit("B1", CoachType.AC_3, "AC 3-Tier (72 Berths • Linen Included)"),
        CoachUnit("B2", CoachType.AC_3, "AC 3-Tier (72 Berths)"),
        CoachUnit("B3", CoachType.AC_3, "AC 3-Tier (72 Berths)"),
        CoachUnit("B4", CoachType.AC_3, "AC 3-Tier (72 Berths)"),
        CoachUnit("B5", CoachType.AC_3, "AC 3-Tier (72 Berths)"),
        CoachUnit("PC", CoachType.PANTRY, "Hot Pantry Car • Rajdhani Catering"),
        CoachUnit("A1", CoachType.AC_2, "AC 2-Tier (52 Berths • Privacy Curtains)"),
        CoachUnit("A2", CoachType.AC_2, "AC 2-Tier (52 Berths)"),
        CoachUnit("H1", CoachType.AC_1, "First AC Cabin & Coupe (24 Berths)"),
        CoachUnit("EOG", CoachType.GENERATOR, "Rear Power & Guard Van")
    )

    private val standardExpressCoaches = listOf(
        CoachUnit("ENG", CoachType.ENGINE, "WAP-7 / WAP-4 Electric Locomotive"),
        CoachUnit("GEN", CoachType.GENERAL, "Unreserved General Sitting (Front)"),
        CoachUnit("S1", CoachType.SLEEPER, "Sleeper Class (72 Berths • Non-AC)"),
        CoachUnit("S2", CoachType.SLEEPER, "Sleeper Class (72 Berths)"),
        CoachUnit("S3", CoachType.SLEEPER, "Sleeper Class (72 Berths)"),
        CoachUnit("S4", CoachType.SLEEPER, "Sleeper Class (72 Berths)"),
        CoachUnit("PC", CoachType.PANTRY, "Pantry Car / On-Board Meals"),
        CoachUnit("B1", CoachType.AC_3, "AC 3-Tier (72 Berths)"),
        CoachUnit("B2", CoachType.AC_3, "AC 3-Tier (72 Berths)"),
        CoachUnit("B3", CoachType.AC_3, "AC 3-Tier (72 Berths)"),
        CoachUnit("A1", CoachType.AC_2, "AC 2-Tier (52 Berths)"),
        CoachUnit("H1", CoachType.AC_1, "First AC (18-24 Berths)"),
        CoachUnit("GEN", CoachType.GENERAL, "Unreserved General & Ladies Quota (Rear)")
    )

    val expressTrains: List<ExpressTrain> = listOf(
        ExpressTrain(
            id = "exp_22301",
            number = "22301",
            nameEn = "Howrah – NJP Vande Bharat Express",
            nameBn = "হাওড়া – এনজেপি বন্দে ভারত এক্সপ্রেস",
            category = "Vande Bharat",
            fromStation = "Howrah Jn",
            fromCode = "HWH",
            toStation = "New Jalpaiguri",
            toCode = "NJP",
            departureTime = "05:55",
            arrivalTime = "13:25",
            duration = "7h 30m",
            runningDays = listOf(true, true, false, true, true, true, true), // Except Wed
            platform = "PF 9",
            classes = listOf("CC", "EC"),
            hasPantry = true,
            stateTags = listOf("WB"),
            coaches = vandeBharatCoaches,
            stops = listOf(
                RouteStop("Howrah Jn", "হাওড়া জংশন", "HWH", "05:55", 0.0, 22.5839, 88.3426, "PF 9"),
                RouteStop("Bolpur Shantiniketan", "বোলপুর শান্তিনিকেতন", "BHP", "07:43", 146.0, 23.6562, 87.7014, "PF 1"),
                RouteStop("Malda Town", "মালদা টাউন", "MLDT", "10:32", 328.0, 25.0044, 88.1332, "PF 2"),
                RouteStop("Barsoi Jn", "বারসই জংশন", "BOE", "11:50", 418.0, 25.6384, 87.9347, "PF 1"),
                RouteStop("New Jalpaiguri", "নিউ জলপাইগুড়ি", "NJP", "13:25", 561.0, 26.6845, 88.4426, "PF 1")
            )
        ),
        ExpressTrain(
            id = "exp_12301",
            number = "12301",
            nameEn = "Howrah – New Delhi Rajdhani Express",
            nameBn = "হাওড়া – নয়াদিল্লি রাজধানী এক্সপ্রেস",
            category = "Rajdhani",
            fromStation = "Howrah Jn",
            fromCode = "HWH",
            toStation = "New Delhi",
            toCode = "NDLS",
            departureTime = "16:50",
            arrivalTime = "10:05",
            duration = "17h 15m",
            runningDays = listOf(true, true, true, true, true, true, false), // Mon-Sat via Gaya
            platform = "PF 9",
            classes = listOf("3A", "2A", "1A"),
            hasPantry = true,
            stateTags = listOf("WB", "DL"),
            coaches = rajdhaniCoaches,
            stops = listOf(
                RouteStop("Howrah Jn", "হাওড়া জংশন", "HWH", "16:50", 0.0, 22.5839, 88.3426, "PF 9"),
                RouteStop("Asansol Jn", "আসানসোল জংশন", "ASN", "19:16", 200.0, 23.6915, 86.9765, "PF 2"),
                RouteStop("Dhanbad Jn", "ধানবাদ জংশন", "DHN", "20:05", 259.0, 23.7905, 86.4290, "PF 3"),
                RouteStop("Gaya Jn", "গয়া জংশন", "GAYA", "22:32", 458.0, 24.8035, 84.9994, "PF 1"),
                RouteStop("Pt. DD Upadhyaya", "ডিডিইউ জংশন", "DDU", "00:55", 661.0, 25.2808, 83.1190, "PF 4"),
                RouteStop("Kanpur Central", "কানপুর সেন্ট্রাল", "CNB", "04:50", 1007.0, 26.4539, 80.3512, "PF 5"),
                RouteStop("New Delhi", "নয়াদিল্লি", "NDLS", "10:05", 1447.0, 28.6428, 77.2197, "PF 3")
            )
        ),
        ExpressTrain(
            id = "exp_12313",
            number = "12313",
            nameEn = "Sealdah – New Delhi Rajdhani Express",
            nameBn = "শিয়ালদহ – নয়াদিল্লি রাজধানী এক্সপ্রেস",
            category = "Rajdhani",
            fromStation = "Sealdah",
            fromCode = "SDAH",
            toStation = "New Delhi",
            toCode = "NDLS",
            departureTime = "16:50",
            arrivalTime = "10:50",
            duration = "18h 00m",
            runningDays = listOf(true, true, true, true, true, true, true),
            platform = "PF 9A",
            classes = listOf("3A", "2A", "1A"),
            hasPantry = true,
            stateTags = listOf("WB", "DL"),
            coaches = rajdhaniCoaches,
            stops = listOf(
                RouteStop("Sealdah", "শিয়ালদহ", "SDAH", "16:50", 0.0, 22.5656, 88.3705, "PF 9A"),
                RouteStop("Durgapur", "দুর্গাপুর", "DGR", "18:55", 163.0, 23.4956, 87.3173, "PF 2"),
                RouteStop("Asansol Jn", "আসানসোল জংশন", "ASN", "19:31", 205.0, 23.6915, 86.9765, "PF 5"),
                RouteStop("Gaya Jn", "গয়া জংশন", "GAYA", "23:02", 463.0, 24.8035, 84.9994, "PF 1"),
                RouteStop("Kanpur Central", "কানপুর সেন্ট্রাল", "CNB", "05:20", 1012.0, 26.4539, 80.3512, "PF 5"),
                RouteStop("New Delhi", "নয়াদিল্লি", "NDLS", "10:50", 1453.0, 28.6428, 77.2197, "PF 5")
            )
        ),
        ExpressTrain(
            id = "exp_12343",
            number = "12343",
            nameEn = "Darjeeling Mail",
            nameBn = "দার্জিলিং মেল",
            category = "Superfast",
            fromStation = "Sealdah",
            fromCode = "SDAH",
            toStation = "Haldibari (via NJP)",
            toCode = "HDB",
            departureTime = "22:05",
            arrivalTime = "09:40",
            duration = "11h 35m",
            runningDays = listOf(true, true, true, true, true, true, true),
            platform = "PF 9B",
            classes = listOf("GN", "SL", "3A", "2A", "1A"),
            hasPantry = false,
            stateTags = listOf("WB"),
            coaches = standardExpressCoaches,
            stops = listOf(
                RouteStop("Sealdah", "শিয়ালদহ", "SDAH", "22:05", 0.0, 22.5656, 88.3705, "PF 9B"),
                RouteStop("Barddhaman Jn", "বর্ধমান জংশন", "BWN", "23:44", 101.0, 23.2505, 87.8700, "PF 2"),
                RouteStop("Bolpur", "বোলপুর", "BHP", "00:36", 152.0, 23.6562, 87.7014, "PF 1"),
                RouteStop("Malda Town", "মালদা টাউন", "MLDT", "04:10", 334.0, 25.0044, 88.1332, "PF 1"),
                RouteStop("Kishanganj", "কিষাণগঞ্জ", "KNE", "06:30", 479.0, 26.1016, 87.9344, "PF 1"),
                RouteStop("New Jalpaiguri", "নিউ জলপাইগুড়ি", "NJP", "08:00", 566.0, 26.6845, 88.4426, "PF 2"),
                RouteStop("Haldibari", "হলদিবাড়ি", "HDB", "09:40", 625.0, 26.3324, 88.7717, "PF 1")
            )
        ),
        ExpressTrain(
            id = "exp_22895",
            number = "22895",
            nameEn = "Howrah – Puri Vande Bharat Express",
            nameBn = "হাওড়া – পুরী বন্দে ভারত এক্সপ্রেস",
            category = "Vande Bharat",
            fromStation = "Howrah Jn",
            fromCode = "HWH",
            toStation = "Puri",
            toCode = "PURI",
            departureTime = "06:10",
            arrivalTime = "12:35",
            duration = "6h 25m",
            runningDays = listOf(true, true, true, false, true, true, true), // Except Thu
            platform = "PF 21",
            classes = listOf("CC", "EC"),
            hasPantry = true,
            stateTags = listOf("WB", "OD"),
            coaches = vandeBharatCoaches,
            stops = listOf(
                RouteStop("Howrah Jn", "হাওড়া জংশন", "HWH", "06:10", 0.0, 22.5839, 88.3426, "PF 21"),
                RouteStop("Kharagpur Jn", "খড়গপুর জংশন", "KGP", "07:40", 116.0, 22.3396, 87.3250, "PF 5"),
                RouteStop("Balasore", "বালেশ্বর", "BLS", "09:03", 232.0, 21.4942, 86.9212, "PF 1"),
                RouteStop("Cuttack Jn", "কটক জংশন", "CTC", "11:02", 409.0, 20.4638, 85.8995, "PF 2"),
                RouteStop("Bhubaneswar", "ভুবনেশ্বর", "BBS", "11:25", 437.0, 20.2665, 85.8434, "PF 1"),
                RouteStop("Puri", "পুরী", "PURI", "12:35", 500.0, 19.8095, 85.8390, "PF 4")
            )
        ),
        ExpressTrain(
            id = "exp_12841",
            number = "12841",
            nameEn = "Shalimar – Chennai Coromandel Express",
            nameBn = "শালিমার – চেন্নাই করমণ্ডল এক্সপ্রেস",
            category = "Superfast",
            fromStation = "Shalimar",
            fromCode = "SHM",
            toStation = "MGR Chennai Central",
            toCode = "MAS",
            departureTime = "15:20",
            arrivalTime = "16:50",
            duration = "25h 30m",
            runningDays = listOf(true, true, true, true, true, true, true),
            platform = "PF 2",
            classes = listOf("GN", "SL", "3A", "2A", "1A"),
            hasPantry = true,
            stateTags = listOf("WB", "OD", "TN"),
            coaches = standardExpressCoaches,
            stops = listOf(
                RouteStop("Shalimar", "শালিমার", "SHM", "15:20", 0.0, 22.5637, 88.3168, "PF 2"),
                RouteStop("Kharagpur Jn", "খড়গপুর জংশন", "KGP", "17:05", 111.0, 22.3396, 87.3250, "PF 5"),
                RouteStop("Bhubaneswar", "ভুবনেশ্বর", "BBS", "21:30", 432.0, 20.2665, 85.8434, "PF 3"),
                RouteStop("Visakhapatnam", "বিশাখাপত্তনম", "VSKP", "04:10", 875.0, 17.7221, 83.2896, "PF 1"),
                RouteStop("Vijayawada Jn", "বিজয়ওয়াড়া", "BZA", "09:50", 1225.0, 16.5186, 80.6199, "PF 1"),
                RouteStop("MGR Chennai Central", "চেন্নাই সেন্ট্রাল", "MAS", "16:50", 1656.0, 13.0827, 80.2755, "PF 6")
            )
        ),
        ExpressTrain(
            id = "exp_12345",
            number = "12345",
            nameEn = "Saraighat Superfast Express",
            nameBn = "সরাইঘাট সুপারফাস্ট এক্সপ্রেস",
            category = "Superfast",
            fromStation = "Howrah Jn",
            fromCode = "HWH",
            toStation = "Guwahati",
            toCode = "GHY",
            departureTime = "15:55",
            arrivalTime = "10:05",
            duration = "18h 10m",
            runningDays = listOf(true, true, true, true, true, true, true),
            platform = "PF 10",
            classes = listOf("GN", "SL", "3A", "2A", "1A"),
            hasPantry = true,
            stateTags = listOf("WB", "AS"),
            coaches = standardExpressCoaches,
            stops = listOf(
                RouteStop("Howrah Jn", "হাওড়া জংশন", "HWH", "15:55", 0.0, 22.5839, 88.3426, "PF 10"),
                RouteStop("Malda Town", "মালদা টাউন", "MLDT", "21:40", 328.0, 25.0044, 88.1332, "PF 2"),
                RouteStop("New Jalpaiguri", "নিউ জলপাইগুড়ি", "NJP", "01:40", 561.0, 26.6845, 88.4426, "PF 2"),
                RouteStop("New Cooch Behar", "নিউ কোচবিহার", "NCB", "03:50", 687.0, 26.3578, 89.4614, "PF 2"),
                RouteStop("Kamakhya", "কামাখ্যা", "KYQ", "09:35", 988.0, 26.1539, 91.6968, "PF 1"),
                RouteStop("Guwahati", "গুয়াহাটি", "GHY", "10:05", 995.0, 26.1822, 91.7510, "PF 1")
            )
        ),
        ExpressTrain(
            id = "exp_12951",
            number = "12951",
            nameEn = "Mumbai – New Delhi Tejas Rajdhani",
            nameBn = "মুম্বাই – নয়াদিল্লি তেজস রাজধানী",
            category = "Rajdhani",
            fromStation = "Mumbai Central",
            fromCode = "MMCT",
            toStation = "New Delhi",
            toCode = "NDLS",
            departureTime = "17:00",
            arrivalTime = "08:32",
            duration = "15h 32m",
            runningDays = listOf(true, true, true, true, true, true, true),
            platform = "PF 1",
            classes = listOf("3A", "2A", "1A"),
            hasPantry = true,
            stateTags = listOf("MH", "DL"),
            coaches = rajdhaniCoaches,
            stops = listOf(
                RouteStop("Mumbai Central", "মুম্বাই সেন্ট্রাল", "MMCT", "17:00", 0.0, 18.9712, 72.8197, "PF 1"),
                RouteStop("Surat", "সুরাট", "ST", "19:43", 263.0, 21.2049, 72.8411, "PF 2"),
                RouteStop("Vadodara Jn", "বদোদরা", "BRC", "21:06", 392.0, 22.3107, 73.1812, "PF 2"),
                RouteStop("Kota Jn", "কোটা জংশন", "KOTA", "03:15", 920.0, 25.2233, 75.8819, "PF 1"),
                RouteStop("New Delhi", "নয়াদিল্লি", "NDLS", "08:32", 1386.0, 28.6428, 77.2197, "PF 3")
            )
        ),
        ExpressTrain(
            id = "exp_20607",
            number = "20607",
            nameEn = "Chennai – Bengaluru – Mysuru Vande Bharat",
            nameBn = "চেন্নাই – বেঙ্গালুরু বন্দে ভারত",
            category = "Vande Bharat",
            fromStation = "MGR Chennai Central",
            fromCode = "MAS",
            toStation = "Mysuru Jn",
            toCode = "MYS",
            departureTime = "05:50",
            arrivalTime = "12:20",
            duration = "6h 30m",
            runningDays = listOf(true, true, false, true, true, true, true),
            platform = "PF 5",
            classes = listOf("CC", "EC"),
            hasPantry = true,
            stateTags = listOf("TN", "KA"),
            coaches = vandeBharatCoaches,
            stops = listOf(
                RouteStop("MGR Chennai Central", "চেন্নাই সেন্ট্রাল", "MAS", "05:50", 0.0, 13.0827, 80.2755, "PF 5"),
                RouteStop("Katpadi Jn", "কাটপাডি", "KPD", "07:23", 130.0, 12.9719, 79.1382, "PF 2"),
                RouteStop("KSR Bengaluru", "বেঙ্গালুরু সিটি", "SBC", "10:15", 358.0, 12.9781, 77.5695, "PF 7"),
                RouteStop("Mysuru Jn", "মাইসুরু", "MYS", "12:20", 497.0, 12.3159, 76.6453, "PF 1")
            )
        )
    )
}
