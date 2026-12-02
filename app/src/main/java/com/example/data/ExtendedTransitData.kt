package com.example.data

object ExtendedTransitData {

    val ferryRoutes: List<FerryRouteDetailed> = listOf(
        // WEST BENGAL FERRIES
        FerryRouteDetailed(
            id = "ferry_wb_kakdwip",
            region = FerryRegion.WEST_BENGAL,
            ghatFrom = "Kakdwip (Lot 8 / Harwood Point)",
            ghatTo = "Kachuberia (Sagar Island)",
            routeBn = "কাকদ্বীপ লট ৮ ↔ কচুবেড়িয়া (গঙ্গাসাগর)",
            fareInr = "₹10 (Govt Vessel)",
            crossingDuration = "35–40 min",
            firstVessel = "06:00 AM",
            lastVessel = "07:30 PM",
            frequency = "Every 30–45 min",
            tidalAdvisory = "Muriganga channel dredging pauses possible during extreme low tide. Arrive 20 min prior.",
            stops = listOf(
                RouteStop("Lot 8 Jetty (Kakdwip)", "লট ৮ জেটি (কাকদ্বীপ)", "LOT8", "06:00", 0.0, 21.8834, 88.1518),
                RouteStop("Muriganga Mid-Channel", "মুড়িগঙ্গা মাঝনদী", "MRG", "06:18", 2.1, 21.8705, 88.1445),
                RouteStop("Kachuberia Jetty (Sagar)", "কচুবেড়িয়া ঘাট", "KCB", "06:38", 4.3, 21.8568, 88.1362)
            )
        ),
        FerryRouteDetailed(
            id = "ferry_wb_namkhana",
            region = FerryRegion.WEST_BENGAL,
            ghatFrom = "Namkhana Ghat",
            ghatTo = "Narayanpur / Mousuni Island",
            routeBn = "নামখানা ঘাট ↔ নারায়ণপুর / মৌসুনী",
            fareInr = "₹8 – ₹20",
            crossingDuration = "15–25 min",
            firstVessel = "05:45 AM",
            lastVessel = "08:00 PM",
            frequency = "Every 20 min",
            tidalAdvisory = "Hatania-Doania river & Bagdanga crossing for Mousuni Island tourists. Check evening tide.",
            stops = listOf(
                RouteStop("Namkhana Ferry Ghat", "নামখানা ঘাট", "NMKG", "06:00", 0.0, 21.7662, 88.2328),
                RouteStop("Hatania-Doania Channel", "হাতানিয়া-দোয়ানিয়া", "HDC", "06:10", 1.2, 21.7555, 88.2345),
                RouteStop("Narayanpur / Bagdanga", "নারায়ণপুর / বাগডাঙা", "NRP", "06:22", 2.8, 21.7418, 88.2389)
            )
        ),
        FerryRouteDetailed(
            id = "ferry_wb_howrah",
            region = FerryRegion.WEST_BENGAL,
            ghatFrom = "Howrah Ferry Ghat",
            ghatTo = "Babughat / Fairlie Place",
            routeBn = "হাওড়া ঘাট ↔ বাবুঘাট / ফেয়ারলি প্লেস",
            fareInr = "₹6 (WBTC Launch)",
            crossingDuration = "8–10 min",
            firstVessel = "07:00 AM",
            lastVessel = "08:30 PM",
            frequency = "Every 10 min",
            tidalAdvisory = "High-frequency Hooghly commuter launch. Fastest bypass during Howrah Bridge congestion.",
            stops = listOf(
                RouteStop("Howrah Station Jetty", "হাওড়া জেটি", "HWHG", "07:00", 0.0, 22.5831, 88.3444),
                RouteStop("Hooghly Mid-Stream", "হুগলি নদী মাঝপথ", "HGLY", "07:04", 0.5, 22.5770, 88.3455),
                RouteStop("Fairlie / Babughat", "ফেয়ারলি / বাবুঘাট", "FRBG", "07:09", 1.1, 22.5707, 88.3422)
            )
        ),
        FerryRouteDetailed(
            id = "ferry_wb_dh",
            region = FerryRegion.WEST_BENGAL,
            ghatFrom = "Diamond Harbour (Noorpur)",
            ghatTo = "Kukrahati (Haldia)",
            routeBn = "ডায়মন্ড হারবার ↔ কুকড়াহাটি (হলদিয়া)",
            fareInr = "₹15 (Vessel)",
            crossingDuration = "25 min",
            firstVessel = "06:30 AM",
            lastVessel = "06:45 PM",
            frequency = "Every 30 min",
            tidalAdvisory = "Wide Hooghly estuary crossing. Avoid open deck during coastal squalls.",
            stops = listOf(
                RouteStop("Noorpur / Diamond Harbour", "নূরপুর / ডায়মন্ড হারবার", "DHG", "06:30", 0.0, 22.2010, 88.1112),
                RouteStop("Estuary Mid-Channel", "নদী চ্যানেল", "EST", "06:42", 2.0, 22.1920, 88.0950),
                RouteStop("Kukrahati Ghat", "কুকড়াহাটি ঘাট", "KKH", "06:55", 4.1, 22.1815, 88.0785)
            )
        ),
        FerryRouteDetailed(
            id = "ferry_wb_gadiara",
            region = FerryRegion.WEST_BENGAL,
            ghatFrom = "Gadiara Ghat",
            ghatTo = "Nurpur / Geonkhali",
            routeBn = "গাদিয়াড়া ↔ নূরপুর / গেঁওখালি",
            fareInr = "₹15 – ₹20",
            crossingDuration = "30 min",
            firstVessel = "06:45 AM",
            lastVessel = "06:00 PM",
            frequency = "Every 40 min",
            tidalAdvisory = "Confluence of Rupnarayan, Damodar & Hooghly rivers — strong tidal currents during full moon.",
            stops = listOf(
                RouteStop("Gadiara Ferry Ghat", "গাদিয়াড়া ঘাট", "GDR", "06:45", 0.0, 22.2121, 88.0468),
                RouteStop("Triveni Confluence", "ত্রিবেণী সঙ্গম", "TRV", "07:00", 2.5, 22.2072, 88.0780),
                RouteStop("Nurpur / Geonkhali", "নূরপুর / গেঁওখালি", "GNK", "07:15", 5.0, 22.2010, 88.1112)
            )
        ),
        FerryRouteDetailed(
            id = "ferry_wb_sundarbans",
            region = FerryRegion.WEST_BENGAL,
            ghatFrom = "Gadkhali (Sundarbans)",
            ghatTo = "Gosaba / Sajnekhali",
            routeBn = "গদখালি ↔ গোসাবা / সজনেখালি (সুন্দরবন)",
            fareInr = "₹8 (Gosaba) / ₹50 (Launch)",
            crossingDuration = "20 min",
            firstVessel = "06:00 AM",
            lastVessel = "06:30 PM",
            frequency = "Every 20 min",
            tidalAdvisory = "Sundarbans tiger reserve gateway. Forest permit required beyond Gosaba creeks.",
            stops = listOf(
                RouteStop("Gadkhali Jetty", "গদখালি ঘাট", "GDK", "06:00", 0.0, 22.1642, 88.7848),
                RouteStop("Bidya River Channel", "বিদ্যা নদী", "BDY", "06:10", 1.1, 22.1645, 88.7955),
                RouteStop("Gosaba Jetty", "গোসাবা ঘাট", "GSB", "06:20", 2.2, 22.1650, 88.8065)
            )
        ),

        // PAN-INDIA FERRIES
        FerryRouteDetailed(
            id = "ferry_mumbai",
            region = FerryRegion.MUMBAI,
            ghatFrom = "Bhaucha Dhakka / Gateway of India",
            ghatTo = "Mandwa (Alibaug) Ro-Ro",
            routeBn = "মুম্বাই ↔ মান্ডওয়া (আলিবাগ রো-রো)",
            fareInr = "₹200 – ₹450 (M2M Ro-Ro)",
            crossingDuration = "45–60 min",
            firstVessel = "06:30 AM",
            lastVessel = "06:45 PM",
            frequency = "Every 60–90 min",
            tidalAdvisory = "Year-round Ro-Ro ferry carrying passengers, bikes & cars across Mumbai Harbour.",
            stops = listOf(
                RouteStop("Ferry Wharf (Bhaucha Dhakka)", "ভাউচা ধাক্কা", "BHD", "07:00", 0.0, 18.9548, 72.8492),
                RouteStop("Mumbai Harbour Channel", "মুম্বাই হারবার", "MBH", "07:25", 9.0, 18.8810, 72.8720),
                RouteStop("Mandwa Jetty (Alibaug)", "মান্ডওয়া জেটি", "MND", "07:55", 18.0, 18.8066, 72.8886)
            )
        ),
        FerryRouteDetailed(
            id = "ferry_kerala",
            region = FerryRegion.KERALA,
            ghatFrom = "High Court Terminal (Kochi)",
            ghatTo = "Vypin / Fort Kochi (Water Metro)",
            routeBn = "কোচি ওয়াটার মেট্রো (হাইকোর্ট ↔ ভাইপিন)",
            fareInr = "₹20 – ₹40",
            crossingDuration = "15–20 min",
            firstVessel = "07:00 AM",
            lastVessel = "08:00 PM",
            frequency = "Every 15 min",
            tidalAdvisory = "India's 1st electric AC hybrid Water Metro with Kochi1 Smart Card & QR entry.",
            stops = listOf(
                RouteStop("High Court Water Metro", "হাইকোর্ট টার্মিনাল", "KHC", "07:00", 0.0, 9.9835, 76.2718),
                RouteStop("Bolgatty Backwater", "বোলগাট্টি চ্যানেল", "BLG", "07:08", 1.8, 9.9810, 76.2610),
                RouteStop("Vypin Terminal", "ভাইপিন টার্মিনাল", "VYP", "07:18", 3.5, 9.9788, 76.2442)
            )
        ),
        FerryRouteDetailed(
            id = "ferry_goa",
            region = FerryRegion.GOA,
            ghatFrom = "Ribandar / Panaji Jetty",
            ghatTo = "Chorao / Betim (Mandovi Ro-Ro)",
            routeBn = "গোয়া পানাজি ↔ চোরাও / বেটিম ফেরি",
            fareInr = "Free (Passengers) / ₹10 (Bike)",
            crossingDuration = "12 min",
            firstVessel = "06:00 AM",
            lastVessel = "11:00 PM",
            frequency = "Every 15 min",
            tidalAdvisory = "Goa River Navigation Dept free foot-passenger ferries across Mandovi River.",
            stops = listOf(
                RouteStop("Ribandar Ferry Ramp", "রিবান্দার ঘাট", "RBD", "07:00", 0.0, 15.5028, 73.8615),
                RouteStop("Mandovi River Mid", "মান্ডবী নদী", "MNV", "07:06", 0.7, 15.5072, 73.8625),
                RouteStop("Chorao Island Jetty", "চোরাও দ্বীপ", "CHR", "07:12", 1.4, 15.5117, 73.8634)
            )
        ),
        FerryRouteDetailed(
            id = "ferry_assam",
            region = FerryRegion.ASSAM,
            ghatFrom = "Neamati Ghat (Jorhat)",
            ghatTo = "Kamalabari (Majuli Island)",
            routeBn = "নিমাতী ঘাট ↔ মাজুলী দ্বীপ (ব্রহ্মপুত্র)",
            fareInr = "₹25 (Govt) / ₹120 (Ro-Pax)",
            crossingDuration = "60–75 min",
            firstVessel = "07:30 AM",
            lastVessel = "03:30 PM",
            frequency = "Every 90 min",
            tidalAdvisory = "Brahmaputra river crossing to world's largest river island. Suspended during monsoon floods.",
            stops = listOf(
                RouteStop("Neamati Ghat", "নিমাতী ঘাট", "NMT", "08:00", 0.0, 26.8615, 94.2478),
                RouteStop("Brahmaputra Main Stream", "ব্রহ্মপুত্র নদ", "BRM", "08:35", 7.0, 26.9050, 94.2220),
                RouteStop("Kamalabari Ghat (Majuli)", "কমলাবাড়ি ঘাট (মাজুলী)", "MJL", "09:10", 14.0, 26.9498, 94.2010)
            )
        ),
        FerryRouteDetailed(
            id = "ferry_andaman",
            region = FerryRegion.ANDAMAN,
            ghatFrom = "Haddo Jetty (Port Blair)",
            ghatTo = "Swaraj Dweep (Havelock Island)",
            routeBn = "পোর্ট ব্লেয়ার ↔ হ্যাভলক দ্বীপ (আন্দামান)",
            fareInr = "₹550 (Govt) / ₹1,550 (Makruzz)",
            crossingDuration = "90 min",
            firstVessel = "06:30 AM",
            lastVessel = "02:00 PM",
            frequency = "5–6 Sailings Daily",
            tidalAdvisory = "Open Andaman Sea crossing. Carry photo ID & book DSS / private catamaran 2 days ahead.",
            stops = listOf(
                RouteStop("Haddo Wharf (Port Blair)", "হ্যাডো জেটি (পোর্ট ব্লেয়ার)", "PBL", "08:00", 0.0, 11.6820, 92.7254),
                RouteStop("Andaman Sea Channel", "আন্দামান সাগর", "AND", "08:45", 26.0, 11.8500, 92.8600),
                RouteStop("Swaraj Dweep Jetty", "হ্যাভলক জেটি", "HVL", "09:30", 52.0, 12.0330, 92.9810)
            )
        )
    )

    val staysAndSpots: List<StayOrSpotItem> = listOf(
        // FEATURED / VERIFIED
        StayOrSpotItem(
            id = "stay_kol_peerless",
            nameEn = "The Peerless Inn Esplanade",
            nameBn = "পিয়ারলেস ইন ধর্মতলা",
            category = HotelCategory.FEATURED,
            cityRegion = "Kolkata (Esplanade)",
            stateId = "WB",
            tariffRange = "₹3,800 – ₹6,200 / night",
            phone = "03344003900",
            nearestHub = "Esplanade Metro (200m)",
            highlights = "Verified central Kolkata landmark hotel, Aaheli Bengali dining, direct access to buses & metro.",
            latitude = 22.5624,
            longitude = 88.3526
        ),
        StayOrSpotItem(
            id = "stay_digha_sea",
            nameEn = "Sea Hawk Resort & Verified Beach Stay",
            nameBn = "সি হক রিসর্ট দীঘা",
            category = HotelCategory.FEATURED,
            cityRegion = "Digha",
            stateId = "WB",
            tariffRange = "₹1,800 – ₹3,500 / night",
            phone = "03220266235",
            nearestHub = "Digha Rail Stn (1.8 km)",
            highlights = "Verified family beach hotel with backup power, parking & walkable access to Old/New Digha seafront.",
            latitude = 21.6278,
            longitude = 87.5234
        ),
        StayOrSpotItem(
            id = "stay_darj_mayfair",
            nameEn = "Cedar Inn / Mall Road Verified Heritage",
            nameBn = "মল রোড ভেরিফায়েড হোটেল (দার্জিলিং)",
            category = HotelCategory.FEATURED,
            cityRegion = "Darjeeling",
            stateId = "WB",
            tariffRange = "₹2,800 – ₹5,500 / night",
            phone = "03542254446",
            nearestHub = "Darjeeling Toy Train Stn (1.2 km)",
            highlights = "Kanchenjunga sunrise balcony views, heated rooms & curated Tiger Hill cab desk.",
            latitude = 27.0432,
            longitude = 88.2684
        ),

        // GOVT TOURIST LODGES & IRCTC RETIRING ROOMS
        StayOrSpotItem(
            id = "stay_irctc_hwh",
            nameEn = "IRCTC Executive Lounge & Retiring Rooms (Howrah)",
            nameBn = "আইআরসিটিসি রিটায়ারিং রুম (হাওড়া)",
            category = HotelCategory.GOVT_IRCTC,
            cityRegion = "Kolkata / Howrah",
            stateId = "WB",
            tariffRange = "₹350 (Dorm) – ₹1,400 (AC Room)",
            phone = "139",
            nearestHub = "Inside Howrah Jn Old & New Complex",
            highlights = "Official Indian Railways PNR-based hourly/24h stay right inside station premises.",
            latitude = 22.5839,
            longitude = 88.3426
        ),
        StayOrSpotItem(
            id = "stay_wbtdc_bakkhali",
            nameEn = "WBTDCL Balutot Tourism Property (Bakkhali)",
            nameBn = "সরকারি বালুতট ট্যুরিজম লজ (বকখালি)",
            category = HotelCategory.GOVT_IRCTC,
            cityRegion = "Bakkhali",
            stateId = "WB",
            tariffRange = "₹1,200 – ₹2,600 / night",
            phone = "03322436440",
            nearestHub = "Namkhana Rail (24 km) / Bakkhali Bus Stand",
            highlights = "West Bengal Govt Tourism Lodge steps from Bakkhali beach with secure family cottages.",
            latitude = 21.5618,
            longitude = 88.2584
        ),
        StayOrSpotItem(
            id = "stay_wbtdc_santiniketan",
            nameEn = "WBTDCL Rangabitan Tourism Property",
            nameBn = "রাঙাবিতান সরকারি লজ (শান্তিনিকেতন)",
            category = HotelCategory.GOVT_IRCTC,
            cityRegion = "Santiniketan",
            stateId = "WB",
            tariffRange = "₹1,400 – ₹2,800 / night",
            phone = "03463262699",
            nearestHub = "Bolpur Shantiniketan Stn (3.5 km)",
            highlights = "Govt resort near Sonajhuri Haat & Visva-Bharati campus.",
            latitude = 23.6814,
            longitude = 87.6762
        ),
        StayOrSpotItem(
            id = "stay_irctc_ndls",
            nameEn = "IRCTC Retiring Rooms & Pod Hotel (New Delhi / CSMT)",
            nameBn = "আইআরসিটিসি পড ও রিটায়ারিং রুম (দিল্লি/মুম্বাই)",
            category = HotelCategory.GOVT_IRCTC,
            cityRegion = "New Delhi / Mumbai",
            stateId = "DL",
            tariffRange = "₹500 – ₹1,800 / 12–24 hrs",
            phone = "139",
            nearestHub = "New Delhi PF 1 / Mumbai CSMT",
            highlights = "Safe AC sleeping pods & retiring rooms for transit passengers with valid PNR.",
            latitude = 28.6428,
            longitude = 77.2197
        ),

        // PRIVATE BUDGET HOTELS
        StayOrSpotItem(
            id = "stay_budget_sdah",
            nameEn = "Sealdah & Park Circus Budget Lodges",
            nameBn = "শিয়ালদহ বাজেট হোটেল জোন",
            category = HotelCategory.BUDGET,
            cityRegion = "Kolkata (Sealdah)",
            stateId = "WB",
            tariffRange = "₹650 – ₹1,400 / night",
            phone = "03323502211",
            nearestHub = "Sealdah Station (350m)",
            highlights = "Clean Non-AC & AC budget rooms ideal for early morning South/North Bengal train travelers.",
            latitude = 22.5642,
            longitude = 88.3688
        ),
        StayOrSpotItem(
            id = "stay_budget_sundarban",
            nameEn = "Sundarban Mangrove Eco-Cottages (Gosaba)",
            nameBn = "সুন্দরবন ইকো কটেজ (গোসাবা/পাখিরালয়)",
            category = HotelCategory.BUDGET,
            cityRegion = "Sundarbans",
            stateId = "WB",
            tariffRange = "₹900 – ₹2,000 / night",
            phone = "03218255210",
            nearestHub = "Canning Stn + Gadkhali Ferry",
            highlights = "Local eco-stays at Pakhiralay & Dayapur offering guided boat safaris.",
            latitude = 22.1422,
            longitude = 88.8315
        ),
        StayOrSpotItem(
            id = "stay_budget_puri",
            nameEn = "Puri Swargadwar & Chakra Tirtha Budget Stays",
            nameBn = "পুরী স্বর্গদ্বার বাজেট হোটেল",
            category = HotelCategory.BUDGET,
            cityRegion = "Puri (Odisha)",
            stateId = "OD",
            tariffRange = "₹800 – ₹1,800 / night",
            phone = "06752222664",
            nearestHub = "Puri Railway Station (2.5 km)",
            highlights = "Bengali holiday homes & sea-facing budget hotels close to Jagannath Temple.",
            latitude = 19.7982,
            longitude = 85.8249
        ),

        // NIGHT SHELTERS / DHARMASHALAS
        StayOrSpotItem(
            id = "stay_shelter_bss_kol",
            nameEn = "Bharat Sevashram Sangha Guest House (Ballygunge)",
            nameBn = "ভারত সেবাশ্রম সঙ্ঘ ধর্মশালা (বালিগঞ্জ)",
            category = HotelCategory.NIGHT_SHELTER,
            cityRegion = "Kolkata",
            stateId = "WB",
            tariffRange = "₹150 – ₹500 (Donation / Low Cost)",
            phone = "03324405178",
            nearestHub = "Ballygunge Jn (700m)",
            highlights = "Clean, safe pilgrim & medical-traveler dharmashala with affordable sattvik meals.",
            latitude = 22.5234,
            longitude = 88.3642
        ),
        StayOrSpotItem(
            id = "stay_shelter_sagar",
            nameEn = "Gangasagar Youth Hostel & Bharat Sevashram Shelter",
            nameBn = "গঙ্গাসাগর ধর্মশালা ও নাইট শেল্টার",
            category = HotelCategory.NIGHT_SHELTER,
            cityRegion = "Sagar Island (Bakkhali/Kakdwip)",
            stateId = "WB",
            tariffRange = "₹100 – ₹450 / night",
            phone = "03210240225",
            nearestHub = "Kachuberia Ferry + 30 km Bus",
            highlights = "Pilgrim dormitories & emergency night shelters near Kapil Muni Ashram.",
            latitude = 21.6378,
            longitude = 88.0749
        ),
        StayOrSpotItem(
            id = "stay_shelter_kmc",
            nameEn = "KMC Urban Night Shelter (Howrah / Sealdah / Esplanade)",
            nameBn = "সরকারি নাইট শেল্টার (হাওড়া ও শিয়ালদহ)",
            category = HotelCategory.NIGHT_SHELTER,
            cityRegion = "Kolkata",
            stateId = "WB",
            tariffRange = "Free – ₹50 / night (Govt SUH)",
            phone = "18003453375",
            nearestHub = "Near Howrah & Sealdah Transit Hubs",
            highlights = "24x7 Municipal Shelter for Urban Travelers with drinking water & separate women's wing.",
            latitude = 22.5726,
            longitude = 88.3639
        ),

        // MUST-VISIT TOURIST SPOTS
        StayOrSpotItem(
            id = "spot_bakkhali_v2",
            nameEn = "Bakkhali Beach, Fraserganj & Henry Island",
            nameBn = "বকখালি সমুদ্র সৈকত ও হেনরি আইল্যান্ড",
            category = HotelCategory.TOURIST_SPOT,
            cityRegion = "Bakkhali",
            stateId = "WB",
            tariffRange = "Free Entry • Watchtower ₹20",
            phone = "18002121655",
            nearestHub = "Namkhana (NMKA) – 24 km",
            highlights = "Crescent beach, red crabs, mangrove watchtower & Crocodile Park.",
            latitude = 21.5632,
            longitude = 88.2590
        ),
        StayOrSpotItem(
            id = "spot_santiniketan_v2",
            nameEn = "Santiniketan (Visva-Bharati & Sonajhuri Haat)",
            nameBn = "শান্তিনিকেতন ও সোনাঝুরি হাট",
            category = HotelCategory.TOURIST_SPOT,
            cityRegion = "Santiniketan",
            stateId = "WB",
            tariffRange = "UNESCO Heritage • Free / ₹50 Museum",
            phone = "18002121655",
            nearestHub = "Bolpur (BHP) – 3 km",
            highlights = "Rabindranath Tagore's Ashram, Baul folk music at Sonajhuri forest market.",
            latitude = 23.6798,
            longitude = 87.6852
        ),
        StayOrSpotItem(
            id = "spot_sundarbans_v2",
            nameEn = "Sundarbans National Park (Sajnekhali & Dobanki)",
            nameBn = "সুন্দরবন জাতীয় উদ্যান (সজনেখালি)",
            category = HotelCategory.TOURIST_SPOT,
            cityRegion = "Sundarbans",
            stateId = "WB",
            tariffRange = "Forest Permit ₹120 • Boat ₹1,500+",
            phone = "03218255280",
            nearestHub = "Canning (CG) + Gadkhali Ferry",
            highlights = "World's largest mangrove forest, Royal Bengal Tiger habitat, canopy walk at Dobanki.",
            latitude = 22.1246,
            longitude = 88.8295
        ),
        StayOrSpotItem(
            id = "spot_digha_v2",
            nameEn = "New Digha, Shankarpur & Udaipur Beach",
            nameBn = "নিউ দীঘা, শঙ্করপুর ও উদয়পুর সৈকত",
            category = HotelCategory.TOURIST_SPOT,
            cityRegion = "Digha",
            stateId = "WB",
            tariffRange = "Free Beach • Marine Aquarium ₹25",
            phone = "18002121655",
            nearestHub = "Digha Station (1 km)",
            highlights = "Direct Tamralipta Express & SBSTC AC buses from Kolkata.",
            latitude = 21.6226,
            longitude = 87.5065
        ),
        StayOrSpotItem(
            id = "spot_darjeeling_v2",
            nameEn = "Darjeeling Tiger Hill, Batasia Loop & Toy Train",
            nameBn = "দার্জিলিং টাইগার হিল ও বাতাসিয়া লুপ",
            category = HotelCategory.TOURIST_SPOT,
            cityRegion = "Darjeeling",
            stateId = "WB",
            tariffRange = "Batasia ₹20 • Joy Ride ₹1,000+",
            phone = "18002121655",
            nearestHub = "New Jalpaiguri (NJP) – 72 km",
            highlights = "Golden Kanchenjunga sunrise, UNESCO Himalayan Railway, tea gardens.",
            latitude = 27.0410,
            longitude = 88.2663
        ),
        StayOrSpotItem(
            id = "spot_delhi_india_gate",
            nameEn = "India Gate, Red Fort & Qutab Minar Circuit",
            nameBn = "ইন্ডিয়া গেট ও লালকেল্লা (দিল্লি)",
            category = HotelCategory.TOURIST_SPOT,
            cityRegion = "New Delhi",
            stateId = "DL",
            tariffRange = "Free – ₹50 Monument Entry",
            phone = "1363",
            nearestHub = "Central Secretariat / Lal Qila Metro",
            highlights = "National capital heritage landmarks connected by Delhi Metro.",
            latitude = 28.6129,
            longitude = 77.2295
        )
    )

    val hospitalsDetailed: List<HospitalDetail> = listOf(
        HospitalDetail(
            id = "hosp_sskm_v2",
            nameEn = "SSKM / IPGMER Govt Medical College & Trauma",
            nameBn = "এসএসকেএম হাসপাতাল ও ট্রমা সেন্টার",
            cityState = "Kolkata, West Bengal",
            stateId = "WB",
            typeBadge = "24x7 Govt Trauma & Blood Bank",
            emergencyPhone = "03322041101",
            bloodGroupsAvailable = listOf("A+", "B+", "O+", "AB+", "O-"),
            bloodBankInfo = "Central Govt Blood Bank • All Groups 24x7",
            address = "244 AJC Bose Rd, Bhowanipore, Kolkata",
            latitude = 22.5396,
            longitude = 88.3424
        ),
        HospitalDetail(
            id = "hosp_nrs_v2",
            nameEn = "NRS Medical College & Hospital (Sealdah)",
            nameBn = "এনআরএস মেডিক্যাল কলেজ (শিয়ালদহ)",
            cityState = "Kolkata, West Bengal",
            stateId = "WB",
            typeBadge = "24x7 Govt Medical College",
            emergencyPhone = "03322860033",
            bloodGroupsAvailable = listOf("A+", "B+", "O+", "AB+"),
            bloodBankInfo = "24x7 Blood Centre • 300m from Sealdah Stn",
            address = "138 AJC Bose Rd, Sealdah, Kolkata",
            latitude = 22.5618,
            longitude = 88.3702
        ),
        HospitalDetail(
            id = "hosp_cmch_v2",
            nameEn = "Calcutta Medical College & Central Blood Bank",
            nameBn = "কলকাতা মেডিক্যাল কলেজ ও সেন্ট্রাল ব্লাড ব্যাংক",
            cityState = "Kolkata, West Bengal",
            stateId = "WB",
            typeBadge = "24x7 Govt Medical College",
            emergencyPhone = "03322123853",
            bloodGroupsAvailable = listOf("A+", "B+", "O+", "AB+", "O-"),
            bloodBankInfo = "WB State Central Blood Bank (Manicktala/CMC)",
            address = "88 College Street, Kolkata",
            latitude = 22.5736,
            longitude = 88.3627
        ),
        HospitalDetail(
            id = "hosp_kakdwip_v2",
            nameEn = "Kakdwip Sub-Divisional Govt Hospital",
            nameBn = "কাকদ্বীপ মহকুমা হাসপাতাল",
            cityState = "South 24 Parganas, WB",
            stateId = "WB",
            typeBadge = "24x7 Sub-Divisional Trauma",
            emergencyPhone = "03210255025",
            bloodGroupsAvailable = listOf("A+", "B+", "O+"),
            bloodBankInfo = "Govt Blood Storage Unit • Anti-Venom Stocked",
            address = "NH 117, Kakdwip, South 24 Parganas",
            latitude = 21.8794,
            longitude = 88.1872
        ),
        HospitalDetail(
            id = "hosp_dh_v2",
            nameEn = "Diamond Harbour Govt Medical College",
            nameBn = "ডায়মন্ড হারবার মেডিক্যাল কলেজ",
            cityState = "South 24 Parganas, WB",
            stateId = "WB",
            typeBadge = "24x7 Govt Medical College",
            emergencyPhone = "03174255250",
            bloodGroupsAvailable = listOf("A+", "B+", "O+", "AB+", "O-"),
            bloodBankInfo = "24x7 Blood Bank & Snakebite ICU",
            address = "Harindanga, Diamond Harbour",
            latitude = 22.1920,
            longitude = 88.1912
        ),
        HospitalDetail(
            id = "hosp_nbmc_v2",
            nameEn = "North Bengal Medical College (Siliguri)",
            nameBn = "উত্তরবঙ্গ মেডিক্যাল কলেজ (শিলিগুড়ি)",
            cityState = "Darjeeling / Siliguri, WB",
            stateId = "WB",
            typeBadge = "24x7 Regional Trauma Hub",
            emergencyPhone = "03532585478",
            bloodGroupsAvailable = listOf("A+", "B+", "O+", "AB+", "O-"),
            bloodBankInfo = "24x7 Regional Blood Centre • All Groups",
            address = "Sushrutanagar, Siliguri",
            latitude = 26.6968,
            longitude = 88.3849
        ),
        HospitalDetail(
            id = "hosp_aiims_kalyani",
            nameEn = "AIIMS Kalyani Emergency & Blood Centre",
            nameBn = "এইমস কল্যাণী হাসপাতাল",
            cityState = "Nadia, West Bengal",
            stateId = "WB",
            typeBadge = "AIIMS Tertiary Center",
            emergencyPhone = "03329516004",
            bloodGroupsAvailable = listOf("A+", "B+", "O+", "AB+", "O-"),
            bloodBankInfo = "24x7 Modern Blood Component Bank",
            address = "NH 34 Connector, Basantapur, Kalyani",
            latitude = 22.9660,
            longitude = 88.5245
        ),
        HospitalDetail(
            id = "hosp_aiims_delhi",
            nameEn = "AIIMS New Delhi & JPN Apex Trauma Center",
            nameBn = "এইমস নয়াদিল্লি ও ট্রমা সেন্টার",
            cityState = "New Delhi",
            stateId = "DL",
            typeBadge = "National Apex Trauma",
            emergencyPhone = "01126588500",
            bloodGroupsAvailable = listOf("A+", "B+", "O+", "AB+", "O-"),
            bloodBankInfo = "24x7 National Blood Bank & Rare O- Support",
            address = "Ansari Nagar, Ring Road, New Delhi",
            latitude = 28.5672,
            longitude = 77.2100
        ),
        HospitalDetail(
            id = "hosp_kem_mumbai",
            nameEn = "KEM Municipal Hospital & Trauma (Mumbai)",
            nameBn = "কেইএম হাসপাতাল মুম্বাই",
            cityState = "Mumbai, Maharashtra",
            stateId = "MH",
            typeBadge = "24x7 Municipal Trauma",
            emergencyPhone = "02224107000",
            bloodGroupsAvailable = listOf("A+", "B+", "O+", "AB+", "O-"),
            bloodBankInfo = "24x7 Blood Centre & Rail Accident Trauma",
            address = "Acharya Donde Marg, Parel, Mumbai",
            latitude = 19.0024,
            longitude = 72.8414
        )
    )

    val pharmacies24x7: List<PharmacyItem> = listOf(
        PharmacyItem("ph_1", "WB Govt Fair Price Medicine Shop (SSKM)", "সরকারি ন্যায্যমূল্যের ওষুধের দোকান (SSKM)", "Bhowanipore, Kolkata", "Open 24x7 • Up to 65% Off", "03322041101", 22.5398, 88.3429),
        PharmacyItem("ph_2", "NRS Fair Price & Apollo 24x7 Sealdah", "শিয়ালদহ ২৪x৭ মেডিক্যাল স্টোর", "Near Sealdah Station", "Open 24x7", "03322860033", 22.5625, 88.3701),
        PharmacyItem("ph_3", "Howrah Station Jan Aushadhi & 24x7 Pharmacy", "হাওড়া জন ঔষধি ও ২৪x৭ ফার্মেসি", "Howrah Station Complex", "Open 24x7", "18001808080", 22.5835, 88.3420),
        PharmacyItem("ph_4", "Kakdwip Hospital Gate 24x7 Medical Hall", "কাকদ্বীপ হাসপাতাল গেট ফার্মেসি", "Kakdwip NH 117", "Open 24x7", "03210255025", 21.8790, 88.1870),
        PharmacyItem("ph_5", "NBMC Fair Price Pharmacy (Siliguri)", "উত্তরবঙ্গ মেডিক্যাল ন্যায্যমূল্যের ফার্মেসি", "Sushrutanagar, Siliguri", "Open 24x7", "03532585478", 26.6970, 88.3851)
    )

    val bengaliFirstAidTopics: List<FirstAidTopic> = listOf(
        FirstAidTopic(
            id = "fa_snake",
            titleEn = "Snakebite Emergency",
            titleBn = "সাপে কামড়ালে প্রাথমিক চিকিৎসা",
            urgencyBadge = "CRITICAL • CALL 108",
            doStepsBn = listOf(
                "১. রোগীকে শান্ত রাখুন এবং একদম নড়াচড়া করতে দেবেন না (ভয় পেলে বিষ দ্রুত ছড়ায়)।",
                "২. কামড়ানো হাত বা পা হার্টের লেভেলের নিচে স্থির রাখুন; কাঠের পাত দিয়ে হালকা স্প্লিন্ট দিন।",
                "৩. আংটি, ঘড়ি বা টাইট চুড়ি দ্রুত খুলে ফেলুন কারণ জায়গাটি ফুলতে পারে।",
                "৪. অবিলম্বে নিকটতম সরকারি হাসপাতালে (AVS - Anti-Venom Serum) নিয়ে যান।"
            ),
            doStepsEn = listOf(
                "Keep the victim calm and completely still; immobilize the bitten limb below heart level.",
                "Remove rings, watches, or tight clothing before swelling begins.",
                "Rush immediately to the nearest Govt Hospital stocked with Anti-Venom Serum (AVS)."
            ),
            avoidWarning = "কখনও কাটবেন না, মুখ দিয়ে বিষ চুষবেন না, শক্ত করে দড়ি বাঁধবেন না এবং ওঝার কাছে সময় নষ্ট করবেন না। (Never cut, suck venom, tie tight tourniquet, or delay hospital care.)"
        ),
        FirstAidTopic(
            id = "fa_bleeding",
            titleEn = "Accident & Heavy Bleeding",
            titleBn = "দুর্ঘটনা ও অতিরিক্ত রক্তপাত",
            urgencyBadge = "TRAUMA • CALL 112 / 108",
            doStepsBn = listOf(
                "১. পরিষ্কার কাপড় বা গজ দিয়ে ক্ষতস্থানে টানা ১০-১৫ মিনিট শক্ত করে চেপে ধরুন।",
                "২. সম্ভব হলে আহত হাত বা পা হার্টের লেভেলের উপরে তুলে ধরুন।",
                "৩. প্রথম কাপড় ভিজে গেলে সেটি না খুলে তার উপরেই আরেকটি পরিষ্কার কাপড় চেপে ধরুন।",
                "৪. রোগীকে উষ্ণ রাখুন ও দ্রুত ট্রমা সেন্টারে নিন।"
            ),
            doStepsEn = listOf(
                "Apply firm, continuous direct pressure with a clean cloth or sterile gauze for 10–15 min.",
                "Elevate the injured limb above heart level if no fracture is suspected.",
                "If soaked, stack fresh cloth on top without removing the first bandage."
            ),
            avoidWarning = "ক্ষতে কোনো কাঁচ বা লোহা আটকে থাকলে নিজে টেনে বের করবেন না। (Never pull out embedded glass/metal objects.)"
        ),
        FirstAidTopic(
            id = "fa_fainting",
            titleEn = "Fainting / Unconsciousness",
            titleBn = "অজ্ঞান হয়ে গেলে করণীয়",
            urgencyBadge = "URGENT • AIRWAY CHECK",
            doStepsBn = listOf(
                "১. ভিড় সরিয়ে বাতাস চলাচলের ব্যবস্থা করুন এবং গলার বোতাম/বেল্ট ঢিলে করে দিন।",
                "২. রোগীকে চিত করে শুইয়ে পা দুটি প্রায় ১ ফুট (৩০ সেমি) উপরে তুলে ধরুন।",
                "৩. শ্বাস-প্রশ্বাস ঠিক আছে কি না দেখুন; বমি ভাব থাকলে একপাশে কাত করে (Recovery Position) শুইয়ে দিন।",
                "৪. ২ মিনিটের মধ্যে জ্ঞান না ফিরলে ১০৮-এ কল করুন।"
            ),
            doStepsEn = listOf(
                "Clear the crowd for fresh air and loosen tight collar/belt.",
                "Lay the person flat and elevate legs ~30 cm to restore brain blood flow.",
                "Check breathing; turn to side recovery position if vomiting. Call 108 if no recovery in 2 min."
            ),
            avoidWarning = "অজ্ঞান অবস্থায় মুখে জোর করে জল বা খাবার দেবেন না। (Never pour water or food into an unconscious person's mouth.)"
        ),
        FirstAidTopic(
            id = "fa_heatstroke",
            titleEn = "Heatstroke & Severe Dehydration",
            titleBn = "হিটস্ট্রোক / রোদে লু লাগলে",
            urgencyBadge = "HIGH TEMP • COOL FAST",
            doStepsBn = listOf(
                "১. রোগীকে দ্রুত ছায়ায় বা এসি/পাখার নিচে নিয়ে আসুন।",
                "২. ঘাড়, বগল ও কুঁচকিতে ভিজে কাপড় বা বরফ প্যাক দিয়ে শরীর দ্রুত ঠান্ডা করুন।",
                "৩. জ্ঞান থাকলে অল্প অল্প করে ওআরএস (ORS) বা নুন-চিনির জল পান করান।",
                "৪. প্রচণ্ড জ্বর, বমি বা বিভ্রান্তি হলে দ্রুত হাসপাতালে নিয়ে যান।"
            ),
            doStepsEn = listOf(
                "Move immediately to shade or cool airflow; remove excess outer layers.",
                "Cool rapidly with wet towels/ice packs on neck, armpits, and groin.",
                "If alert, give sips of ORS / salted lemon water; seek hospital care if confused or >40°C."
            ),
            avoidWarning = "অতিরিক্ত ঠান্ডা বরফ জল একসাথে ঢালবেন না এবং চা/কফি দেবেন না। (Avoid caffeine or forcing fluids if drowsy.)"
        )
    )

    val offlineStationAmenities: List<MapAmenityPin> = listOf(
        // Toilets
        MapAmenityPin("am_t1", "Sealdah Sulabh Pay & Use Toilet", "Main Concourse & South PF 16", AmenityCategory.TOILET, 22.5659, 88.3709),
        MapAmenityPin("am_t2", "Howrah New Complex Executive Washroom", "Near PF 18–21 Concourse", AmenityCategory.TOILET, 22.5844, 88.3420),
        MapAmenityPin("am_t3", "Kakdwip Station & Lot 8 Ferry Toilet", "Near Booking Counter", AmenityCategory.TOILET, 21.8768, 88.1856),
        // Drinking Water
        MapAmenityPin("am_w1", "Sealdah Water Vending Machine (₹5/L)", "PF 1, PF 9A & PF 15", AmenityCategory.WATER, 22.5653, 88.3701),
        MapAmenityPin("am_w2", "Howrah Chilled RO Water Booth", "Old Complex Central Hall", AmenityCategory.WATER, 22.5835, 88.3430),
        MapAmenityPin("am_w3", "NJP Station RO Water Kiosk", "PF 1 & Main Waiting Hall", AmenityCategory.WATER, 26.6848, 88.4429),
        // Mobile Charging / RailWire Wi-Fi
        MapAmenityPin("am_c1", "Sealdah Free RailWire Wi-Fi & Charging Point", "AC Waiting Hall & PF 9A–14", AmenityCategory.CHARGING_WIFI, 22.5660, 88.3698),
        MapAmenityPin("am_c2", "Howrah RailWire High-Speed Wi-Fi Zone", "All Platforms & Executive Lounge", AmenityCategory.CHARGING_WIFI, 22.5841, 88.3429),
        MapAmenityPin("am_c3", "Namkhana & Kakdwip RailWire Wi-Fi", "Station Concourse (30 min Free)", AmenityCategory.CHARGING_WIFI, 21.7691, 88.2317),
        // Bike / Car Parking
        MapAmenityPin("am_p1", "Sealdah Multi-Level Bike & Car Parking", "South Gate • ₹20/6h Bike", AmenityCategory.PARKING, 22.5648, 88.3714),
        MapAmenityPin("am_p2", "Howrah Station Prepaid Parking Zone", "Near Cab Way & Subway", AmenityCategory.PARKING, 22.5829, 88.3418),
        MapAmenityPin("am_p3", "Esplanade Underground & Bus Stand Parking", "Dharmatala Crossing", AmenityCategory.PARKING, 22.5649, 88.3522),
        // Budget Govt Canteens
        MapAmenityPin("am_f1", "IRCTC Jan Aahar & Maa Canteen (₹5 Meal)", "Sealdah South Approach & PF 9", AmenityCategory.CANTEEN, 22.5651, 88.3693),
        MapAmenityPin("am_f2", "Howrah IRCTC Jan Aahar Food Plaza", "Old Complex • Budget Thali ₹50", AmenityCategory.CANTEEN, 22.5846, 88.3432),
        MapAmenityPin("am_f3", "Esplanade WB Govt Maa Canteen", "Near Bus Terminus (12–3 PM)", AmenityCategory.CANTEEN, 22.5639, 88.3510),
        // Petrol Pumps / Mechanics
        MapAmenityPin("am_g1", "IndianOil 24x7 Fuel & Tyre Air (AJC Bose)", "500m from Sealdah Flyover", AmenityCategory.PETROL_MECHANIC, 22.5610, 88.3685),
        MapAmenityPin("am_g2", "HPCL Petrol Pump & Highway Mechanic", "Kakdwip NH 117 Crossing", AmenityCategory.PETROL_MECHANIC, 21.8808, 88.1885),
        MapAmenityPin("am_g3", "BPCL Fuel Station (Diamond Harbour Rd)", "Amtala – Diamond Harbour Highway", AmenityCategory.PETROL_MECHANIC, 22.1965, 88.1940),
        // Police / GRP Stations
        MapAmenityPin("am_pol1", "Sealdah GRP & RPF Thana (24x7)", "PF 1 Entrance • Dial 139 / 112", AmenityCategory.POLICE_GRP, 22.5663, 88.3706),
        MapAmenityPin("am_pol2", "Howrah GRP Police Station & Women Desk", "Howrah Old Complex • 24x7", AmenityCategory.POLICE_GRP, 22.5837, 88.3415),
        MapAmenityPin("am_pol3", "Kakdwip & Namkhana Coastal Police Station", "NH 117 • 24x7 Patrol", AmenityCategory.POLICE_GRP, 21.8775, 88.1840),
        MapAmenityPin("am_pol4", "NJP GRP Police Station", "NJP PF 1 Main Gate", AmenityCategory.POLICE_GRP, 26.6840, 88.4420)
    )
}
