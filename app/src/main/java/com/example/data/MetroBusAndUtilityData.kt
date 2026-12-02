package com.example.data

import com.example.ui.theme.MetroBlue
import com.example.ui.theme.MetroGreen
import com.example.ui.theme.MetroOrange
import com.example.ui.theme.MetroPurple
import com.example.ui.theme.MetroRed
import com.example.ui.theme.MetroYellow

object MetroBusAndUtilityData {

    val metroSystems: List<MetroSystem> = listOf(
        MetroSystem(
            id = "kolkata",
            cityEn = "Kolkata Metro",
            cityBn = "কলকাতা মেট্রো",
            stateId = "WB",
            smartCardNote = "Smart Card gives 10% bonus • QR Tickets via Metro Ride Kolkata App • India's 1st Underwater Metro (Green Line)",
            lines = listOf(
                MetroLine(
                    id = "kol_blue",
                    nameEn = "Blue Line (North–South)",
                    nameBn = "ব্লু লাইন (দক্ষিণেশ্বর – কবি সুভাষ)",
                    corridorSummary = "Dakshineswar ↔ Kavi Subhash (New Garia)",
                    color = MetroBlue,
                    firstTrain = "06:50 AM",
                    lastTrain = "10:40 PM (Night Special)",
                    headwayMinutes = "5–7 min peak",
                    fareRange = "₹5 – ₹25",
                    interchanges = "Esplanade (Green), Kavi Subhash (Orange), Dum Dum (Rail)",
                    stations = listOf(
                        "Dakshineswar", "Baranagar", "Noapara", "Dum Dum", "Belgachia",
                        "Shyambazar", "Sovabazar Sutanuti", "Girish Park", "Mahatma Gandhi Rd",
                        "Central", "Chandni Chowk", "Esplanade", "Park Street", "Maidan",
                        "Rabindra Sadan", "Netaji Bhavan", "Jatin Das Park", "Kalighat",
                        "Rabindra Sarobar", "Mahanayak Uttam Kumar (Tollygunge)",
                        "Netaji", "Masterda Surya Sen", "Gitanjali", "Kavi Nazrul",
                        "Shahid Khudiram", "Kavi Subhash (New Garia)"
                    )
                ),
                MetroLine(
                    id = "kol_green",
                    nameEn = "Green Line (East–West Underwater)",
                    nameBn = "গ্রিন লাইন (হাওড়া ময়দান – সেক্টর ৫)",
                    corridorSummary = "Howrah Maidan ↔ Esplanade | Sealdah ↔ Salt Lake Sector V",
                    color = MetroGreen,
                    firstTrain = "07:00 AM",
                    lastTrain = "09:45 PM",
                    headwayMinutes = "10–12 min",
                    fareRange = "₹5 – ₹20",
                    interchanges = "Esplanade (Blue), Howrah Station (Rail), Sealdah (Rail)",
                    stations = listOf(
                        "Howrah Maidan", "Howrah (Underwater Tunnel)", "Mahakaran", "Esplanade",
                        "Sealdah", "Phoolbagan", "Salt Lake Stadium", "Bengal Chemical",
                        "City Centre", "Central Park", "Karunamoyee", "Salt Lake Sector V"
                    )
                ),
                MetroLine(
                    id = "kol_purple",
                    nameEn = "Purple Line (Joka–Majerhat)",
                    nameBn = "পার্পল লাইন (জোকা – মাঝেরহাট)",
                    corridorSummary = "Joka ↔ Majerhat (Diamond Harbour Rd)",
                    color = MetroPurple,
                    firstTrain = "08:30 AM",
                    lastTrain = "03:35 PM (Mon–Fri)",
                    headwayMinutes = "22–25 min",
                    fareRange = "₹5 – ₹20",
                    interchanges = "Majerhat (Circular & Budge Budge Rail)",
                    stations = listOf(
                        "Joka", "Thakurpukur", "Sakherbazar", "Behala Chowrasta",
                        "Behala Bazar", "Taratala", "Majerhat"
                    )
                ),
                MetroLine(
                    id = "kol_orange",
                    nameEn = "Orange Line (New Garia–Ruby)",
                    nameBn = "অরেঞ্জ লাইন (কবি সুভাষ – রুবি)",
                    corridorSummary = "Kavi Subhash ↔ Hemanta Mukhopadhyay (Ruby)",
                    color = MetroOrange,
                    firstTrain = "09:00 AM",
                    lastTrain = "04:40 PM (Mon–Fri)",
                    headwayMinutes = "20 min",
                    fareRange = "₹5 – ₹20",
                    interchanges = "Kavi Subhash (Blue Line & New Garia Rail)",
                    stations = listOf(
                        "Kavi Subhash", "Satyajit Ray", "Jyotirindra Nandi",
                        "Kavi Sukanta", "Hemanta Mukhopadhyay (Ruby)"
                    )
                )
            )
        ),
        MetroSystem(
            id = "delhi",
            cityEn = "Delhi Metro (DMRC)",
            cityBn = "দিল্লি মেট্রো",
            stateId = "DL",
            smartCardNote = "10% discount on Smart Card / NCMC • Airport Express runs at 120 km/h",
            lines = listOf(
                MetroLine(
                    id = "del_yellow",
                    nameEn = "Yellow Line",
                    nameBn = "ইয়েলো লাইন (সময়পুর বাদলি – মিলেনিয়াম সিটি)",
                    corridorSummary = "Samaypur Badli ↔ Millennium City Centre Gurugram",
                    color = MetroYellow,
                    firstTrain = "05:30 AM",
                    lastTrain = "11:00 PM",
                    headwayMinutes = "3–5 min",
                    fareRange = "₹10 – ₹60",
                    interchanges = "New Delhi (Airport Exp), Rajiv Chowk (Blue), Kashmere Gate",
                    stations = listOf(
                        "Samaypur Badli", "Vishwavidyalaya", "Kashmere Gate", "Chandni Chowk",
                        "New Delhi", "Rajiv Chowk", "Central Secretariat", "AIIMS",
                        "Hauz Khas", "Qutab Minar", "MG Road", "Millennium City Centre"
                    )
                ),
                MetroLine(
                    id = "del_airport",
                    nameEn = "Airport Express (Orange)",
                    nameBn = "এয়ারপোর্ট এক্সপ্রেস",
                    corridorSummary = "New Delhi ↔ IGI Airport T3 ↔ Yashobhoomi Dwarka",
                    color = MetroOrange,
                    firstTrain = "04:45 AM",
                    lastTrain = "11:30 PM",
                    headwayMinutes = "10 min",
                    fareRange = "₹10 – ₹60",
                    interchanges = "New Delhi (Yellow & Indian Rail), Dhaula Kuan",
                    stations = listOf(
                        "New Delhi", "Shivaji Stadium", "Dhaula Kuan",
                        "Delhi Aerocity", "IGI Airport T3", "Dwarka Sec 21", "Yashobhoomi"
                    )
                )
            )
        ),
        MetroSystem(
            id = "mumbai",
            cityEn = "Mumbai Metro",
            cityBn = "মুম্বাই মেট্রো",
            stateId = "MH",
            smartCardNote = "WhatsApp QR Ticketing & NCMC Card supported across Line 1, 2A, 3 & 7",
            lines = listOf(
                MetroLine(
                    id = "mum_line1",
                    nameEn = "Blue Line 1 (Versova–Ghatkopar)",
                    nameBn = "মুম্বাই ব্লু লাইন ১",
                    corridorSummary = "Versova ↔ Andheri ↔ Ghatkopar",
                    color = MetroBlue,
                    firstTrain = "05:30 AM",
                    lastTrain = "11:45 PM",
                    headwayMinutes = "4 min",
                    fareRange = "₹10 – ₹40",
                    interchanges = "Andheri (Western Rail), Ghatkopar (Central Rail)",
                    stations = listOf(
                        "Versova", "DN Nagar", "Andheri", "Western Express Hwy",
                        "Chakala", "Airport Road", "Marol Naka", "Saki Naka", "Ghatkopar"
                    )
                ),
                MetroLine(
                    id = "mum_line3",
                    nameEn = "Aqua Line 3 (Underground)",
                    nameBn = "মুম্বাই অ্যাকোয়া লাইন ৩",
                    corridorSummary = "Aarey JVLR ↔ BKC ↔ Worli",
                    color = MetroGreen,
                    firstTrain = "06:30 AM",
                    lastTrain = "10:30 PM",
                    headwayMinutes = "6–8 min",
                    fareRange = "₹10 – ₹50",
                    interchanges = "Marol Naka (Line 1), T1 & T2 Airport",
                    stations = listOf(
                        "Aarey JVLR", "SEEPZ", "MIDC", "Marol Naka",
                        "CSMIA T2", "Sahar Road", "CSMIA T1", "Santacruz", "BKC"
                    )
                )
            )
        ),
        MetroSystem(
            id = "bengaluru",
            cityEn = "Namma Metro Bengaluru",
            cityBn = "নাম্মা মেট্রো বেঙ্গালুরু",
            stateId = "KA",
            smartCardNote = "5% discount on Smart Card • Nadaprabhu Kempegowda Majestic is main hub",
            lines = listOf(
                MetroLine(
                    id = "blr_purple",
                    nameEn = "Purple Line (Whitefield–Challaghatta)",
                    nameBn = "পার্পল লাইন (হোয়াইটফিল্ড)",
                    corridorSummary = "Whitefield (Kadugodi) ↔ Majestic ↔ Challaghatta",
                    color = MetroPurple,
                    firstTrain = "05:00 AM",
                    lastTrain = "11:00 PM",
                    headwayMinutes = "5 min",
                    fareRange = "₹10 – ₹60",
                    interchanges = "Majestic (Green Line & KSR Rail)",
                    stations = listOf(
                        "Whitefield", "KR Puram", "Indiranagar", "Trinity",
                        "MG Road", "Cubbon Park", "Majestic", "Kengeri", "Challaghatta"
                    )
                )
            )
        ),
        MetroSystem(
            id = "chennai",
            cityEn = "Chennai Metro (CMRL)",
            cityBn = "চেন্নাই মেট্রো",
            stateId = "TN",
            smartCardNote = "20% discount on QR/Singara Chennai Card • Direct Airport connectivity",
            lines = listOf(
                MetroLine(
                    id = "chn_blue",
                    nameEn = "Blue Line (Wimco Nagar–Airport)",
                    nameBn = "ব্লু লাইন (এয়ারপোর্ট)",
                    corridorSummary = "Wimco Nagar ↔ Central ↔ Chennai Airport",
                    color = MetroBlue,
                    firstTrain = "05:00 AM",
                    lastTrain = "11:00 PM",
                    headwayMinutes = "6 min",
                    fareRange = "₹10 – ₹50",
                    interchanges = "Puratchi Thalaivar Dr. MGR Central (Green & Rail)",
                    stations = listOf(
                        "Wimco Nagar", "Washermenpet", "High Court", "MGR Central",
                        "Thousand Lights", "Saidapet", "Guindy", "Chennai Airport"
                    )
                )
            )
        ),
        MetroSystem(
            id = "hyderabad",
            cityEn = "Hyderabad Metro",
            cityBn = "হায়দরাবাদ মেট্রো",
            stateId = "OD",
            smartCardNote = "10% discount on Smart Card • Connects HITEC City, Secunderabad & LB Nagar",
            lines = listOf(
                MetroLine(
                    id = "hyd_red",
                    nameEn = "Red Line (Miyapur–LB Nagar)",
                    nameBn = "রেড লাইন",
                    corridorSummary = "Miyapur ↔ Ameerpet ↔ LB Nagar",
                    color = MetroRed,
                    firstTrain = "06:00 AM",
                    lastTrain = "11:00 PM",
                    headwayMinutes = "5–7 min",
                    fareRange = "₹10 – ₹60",
                    interchanges = "Ameerpet (Blue), MG Bus Station (Green)",
                    stations = listOf(
                        "Miyapur", "KPHB Colony", "Ameerpet", "Punjagutta",
                        "Nampally", "MG Bus Station", "LB Nagar"
                    )
                )
            )
        )
    )

    val govtBuses: List<GovtBus> = listOf(
        GovtBus(
            id = "bus_bak_hwh",
            routeCode = "SBSTC-BK01",
            nameEn = "Bakkhali – Howrah / Esplanade Express",
            nameBn = "বকখালি – হাওড়া / ধর্মতলা সরকারি বাস",
            operator = BusOperator.SBSTC,
            busType = "Non-AC Express & AC Special",
            departureTimes = "05:30, 06:45, 08:15, 11:30, 14:00, 16:30",
            duration = "4h 15m",
            fareInr = "₹135 (Non-AC) / ₹240 (AC)",
            depot = "Bakkhali / Esplanade L-20 Stand",
            stateId = "WB",
            stops = listOf(
                RouteStop("Bakkhali Bus Stand", "বকখালি বাস স্ট্যান্ড", "BKL", "05:30", 0.0, 21.5632, 88.2590),
                RouteStop("Namkhana Bus Stand", "নামখানা বাস স্ট্যান্ড", "NMKA", "06:15", 24.0, 21.7689, 88.2314),
                RouteStop("Kakdwip Bus Stand", "কাকদ্বীপ বাস স্ট্যান্ড", "KWDP", "06:50", 42.0, 21.8763, 88.1852),
                RouteStop("Kulpi More", "কুলপি মোড়", "KLP", "07:20", 62.0, 22.0752, 88.2446),
                RouteStop("Diamond Harbour", "ডায়মন্ড হারবার", "DH", "07:55", 81.0, 22.1927, 88.1895),
                RouteStop("Amtala More", "আমতলা মোড়", "AMT", "08:30", 103.0, 22.3712, 88.2738),
                RouteStop("Thakurpukur / Behala", "ঠাকুরপুকুর / বেহালা", "BHL", "08:58", 119.0, 22.4647, 88.3056),
                RouteStop("Esplanade (Dharmatala)", "ধর্মতলা (এসপ্ল্যানেড)", "ESP", "09:30", 131.0, 22.5646, 88.3517),
                RouteStop("Howrah Bus Terminus", "হাওড়া বাস টার্মিনাস", "HWH", "09:45", 136.0, 22.5839, 88.3426)
            )
        ),
        GovtBus(
            id = "bus_nmka_hwh",
            routeCode = "WBTC-E14",
            nameEn = "Namkhana – Esplanade – Howrah",
            nameBn = "নামখানা – ধর্মতলা – হাওড়া (WBTC)",
            operator = BusOperator.WBTC,
            busType = "WBTC Non-AC & Electric AC",
            departureTimes = "05:00, 06:00, 07:30, 09:30, 12:30, 15:30",
            duration = "3h 35m",
            fareInr = "₹115 (Non-AC) / ₹195 (AC)",
            depot = "Kakdwip / CSTC Esplanade",
            stateId = "WB",
            stops = listOf(
                RouteStop("Namkhana Ferry & Bus Hub", "নামখানা বাস স্ট্যান্ড", "NMKA", "05:00", 0.0, 21.7689, 88.2314),
                RouteStop("Kakdwip Hospital More", "কাকদ্বীপ মোড়", "KWDP", "05:35", 18.0, 21.8763, 88.1852),
                RouteStop("Diamond Harbour", "ডায়মন্ড হারবার", "DH", "06:35", 57.0, 22.1927, 88.1895),
                RouteStop("Joka Metro", "জোকা মেট্রো", "JOK", "07:30", 92.0, 22.4519, 88.3025),
                RouteStop("Esplanade", "ধর্মতলা", "ESP", "08:15", 107.0, 22.5646, 88.3517),
                RouteStop("Howrah Station", "হাওড়া স্টেশন", "HWH", "08:35", 112.0, 22.5839, 88.3426)
            )
        ),
        GovtBus(
            id = "bus_esp_digha",
            routeCode = "SBSTC-DG04",
            nameEn = "Esplanade – Digha (AC Volvo & Express)",
            nameBn = "ধর্মতলা – দীঘা (এসবিএসটিসি)",
            operator = BusOperator.SBSTC,
            busType = "AC Volvo / Non-AC Express",
            departureTimes = "06:00, 07:00, 08:30, 10:30, 14:30, 22:30",
            duration = "4h 40m",
            fareInr = "₹165 (Non-AC) / ₹380 (AC Volvo)",
            depot = "Esplanade SBSTC Counter",
            stateId = "WB",
            stops = listOf(
                RouteStop("Esplanade Bus Terminus", "ধর্মতলা বাস স্ট্যান্ড", "ESP", "06:00", 0.0, 22.5646, 88.3517),
                RouteStop("Santragachi", "সাঁতরাগাছি", "SRC", "06:35", 14.0, 22.5825, 88.2842),
                RouteStop("Kolaghat", "কোলাঘাট", "KLG", "07:45", 66.0, 22.4271, 87.8685),
                RouteStop("Nandakumar", "নন্দকুমার", "NDK", "08:25", 93.0, 22.2122, 87.9173),
                RouteStop("Contai (Kanthi)", "কাঁথি", "KTH", "09:40", 148.0, 21.7782, 87.7524),
                RouteStop("New Digha", "নিউ দীঘা", "DGA", "10:40", 183.0, 21.6226, 87.5065)
            )
        ),
        GovtBus(
            id = "bus_esp_slg",
            routeCode = "NBSTC-RKT1",
            nameEn = "Esplanade – Siliguri Rocket / Volvo",
            nameBn = "ধর্মতলা – শিলিগুড়ি রকেট (এনবিএসটিসি)",
            operator = BusOperator.NBSTC,
            busType = "AC Volvo / Rocket Sleeper",
            departureTimes = "18:30, 19:30, 20:30, 21:15",
            duration = "12h 30m",
            fareInr = "₹520 (Rocket) / ₹1150 (AC Volvo)",
            depot = "Esplanade NBSTC / Tenzing Norgay Terminus",
            stateId = "WB",
            stops = listOf(
                RouteStop("Esplanade", "ধর্মতলা", "ESP", "19:30", 0.0, 22.5646, 88.3517),
                RouteStop("Krishnanagar", "কৃষ্ণনগর", "KNJ", "22:30", 112.0, 23.4013, 88.5021),
                RouteStop("Berhampore", "বহরমপুর", "BHP", "00:45", 205.0, 24.1047, 88.2515),
                RouteStop("Malda", "মালদা", "MLD", "03:20", 332.0, 25.0044, 88.1332),
                RouteStop("Raiganj", "রায়গঞ্জ", "RGJ", "05:00", 412.0, 25.6129, 88.1245),
                RouteStop("Siliguri Tenzing Norgay", "শিলিগুড়ি বাস টার্মিনাস", "SLG", "08:00", 565.0, 26.7271, 88.4264)
            )
        ),
        GovtBus(
            id = "bus_hwh_air_ac",
            routeCode = "WBTC-VS2",
            nameEn = "Howrah – Airport – Salt Lake Sector V",
            nameBn = "হাওড়া – এয়ারপোর্ট – সেক্টর ৫ (AC বাস)",
            operator = BusOperator.WBTC,
            busType = "WBTC Electric AC",
            departureTimes = "Every 20 min (06:15 – 21:30)",
            duration = "1h 15m",
            fareInr = "₹45 – ₹65",
            depot = "Howrah AC Depot",
            stateId = "WB",
            stops = listOf(
                RouteStop("Howrah Station", "হাওড়া স্টেশন", "HWH", "08:00", 0.0, 22.5839, 88.3426),
                RouteStop("Esplanade", "ধর্মতলা", "ESP", "08:18", 5.0, 22.5646, 88.3517),
                RouteStop("Ultadanga", "উল্টোডাঙা", "ULT", "08:42", 12.0, 22.5937, 88.3894),
                RouteStop("Salt Lake Sector V", "সল্টলেক সেক্টর ৫", "SEC5", "09:00", 18.0, 22.5735, 88.4331),
                RouteStop("Kolkata Airport Gate 1", "কলকাতা এয়ারপোর্ট", "CCU", "09:15", 24.0, 22.6520, 88.4463)
            )
        ),
        GovtBus(
            id = "bus_slg_dj",
            routeCode = "NBSTC-H02",
            nameEn = "Siliguri – Darjeeling / Cooch Behar",
            nameBn = "শিলিগুড়ি – দার্জিলিং / কোচবিহার (NBSTC)",
            operator = BusOperator.NBSTC,
            busType = "Hill Mini / Non-AC Express",
            departureTimes = "06:30, 08:00, 10:00, 13:00, 15:00",
            duration = "3h 15m",
            fareInr = "₹130",
            depot = "Tenzing Norgay Central Bus Terminus",
            stateId = "WB",
            stops = listOf(
                RouteStop("Siliguri Junction Bus Stand", "শিলিগুড়ি জংশন", "SLG", "08:00", 0.0, 26.7271, 88.4264),
                RouteStop("Sukna", "সুকনা", "SKN", "08:25", 11.0, 26.7918, 88.3635),
                RouteStop("Kurseong", "কার্সিয়াং", "KGN", "09:45", 34.0, 26.8821, 88.2789),
                RouteStop("Ghum", "ঘুম", "GHM", "10:50", 57.0, 27.0079, 88.2427),
                RouteStop("Darjeeling Motor Stand", "দার্জিলিং স্ট্যান্ড", "DJ", "11:15", 64.0, 27.0410, 88.2663)
            )
        ),
        GovtBus(
            id = "bus_mh_shivneri",
            routeCode = "MSRTC-SHIV",
            nameEn = "Dadar Mumbai – Pune Station (Shivneri)",
            nameBn = "মুম্বাই দাদর – পুনে (শিবনেরি এসি)",
            operator = BusOperator.OTHER,
            busType = "MSRTC Electric AC",
            departureTimes = "Every 30 min (05:30 – 23:00)",
            duration = "3h 30m",
            fareInr = "₹515",
            depot = "Dadar East / Pune Swargate",
            stateId = "MH",
            stops = listOf(
                RouteStop("Dadar TT Circle", "দাদর", "DDR", "07:00", 0.0, 19.0178, 72.8478),
                RouteStop("Vashi Highway", "ভাশি", "VSH", "07:45", 24.0, 19.0771, 72.9986),
                RouteStop("Lonavala Exit", "লোনাভালা", "LNL", "09:10", 85.0, 18.7557, 73.4091),
                RouteStop("Pune Railway Station", "পুনে স্টেশন", "PUNE", "10:30", 149.0, 18.5289, 73.8744)
            )
        )
    )

    val totoAutoFares: List<TotoAutoFare> = listOf(
        TotoAutoFare("tf_1", "Kakdwip Rail Stn ↔ Lot 8 Ferry Ghat", "কাকদ্বীপ স্টেশন ↔ লট ৮ ঘাট", "Toto / Magic", "₹20 – ₹25", "₹150 – ₹180", "South 24 Parganas"),
        TotoAutoFare("tf_2", "Namkhana Rail Stn ↔ Namkhana Ferry / Bus", "নামখানা স্টেশন ↔ ঘাট", "Toto", "₹15", "₹80", "South 24 Parganas"),
        TotoAutoFare("tf_3", "Bakkhali Bus Stand ↔ Sea Beach / Fraserganj", "বকখালি ↔ ফ্রেজারগঞ্জ", "Toto", "₹20 – ₹30", "₹150", "South 24 Parganas"),
        TotoAutoFare("tf_4", "Diamond Harbour Stn ↔ Jetty Ghat", "ডায়মন্ড হারবার ↔ জেটি ঘাট", "Toto", "₹10 – ₹15", "₹70", "South 24 Parganas"),
        TotoAutoFare("tf_5", "Sealdah ↔ Ultadanga / Phoolbagan", "শিয়ালদহ ↔ উল্টোডাঙা", "Auto", "₹15 – ₹20", "Shared Route", "Kolkata City"),
        TotoAutoFare("tf_6", "Gariahat ↔ Ruby / Jadavpur", "গড়িয়াহাট ↔ যাদবপুর / রুবি", "Auto", "₹15 – ₹20", "Shared Route", "Kolkata City"),
        TotoAutoFare("tf_7", "Baruipur Stn ↔ Baruipur Kachari / Amtala", "বারুইপুর ↔ আমতলা", "Auto / Toto", "₹15 – ₹35", "₹220", "South 24 Parganas"),
        TotoAutoFare("tf_8", "NJP Station ↔ Siliguri Junction / Hill Cart", "এনজেপি ↔ শিলিগুড়ি জংশন", "Toto / Auto", "₹30", "₹180", "North Bengal")
    )

    val ferryRoutes: List<FerryRoute> = listOf(
        FerryRoute(
            id = "ferry_1",
            ghatFrom = "Lot 8 (Harwood Point, Kakdwip)",
            ghatTo = "Kachuberia (Sagar Island)",
            routeBn = "লট ৮ ঘাট ↔ কচুবেড়িয়া (গঙ্গাসাগর)",
            firstVessel = "06:00 AM",
            lastVessel = "07:30 PM (Tide dependent)",
            frequency = "Every 30–45 min",
            fare = "₹10 (Govt Vessel)",
            advisory = "Check low-tide dredging gaps between 11 AM–2 PM. WBTC barges operate from Jetty 1 & 2.",
            latitude = 21.8834,
            longitude = 88.1518
        ),
        FerryRoute(
            id = "ferry_2",
            ghatFrom = "Babughat / Fairlie Place",
            ghatTo = "Howrah Ferry Ghat",
            routeBn = "বাবুঘাট / ফেয়ারলি ↔ হাওড়া ঘাট",
            firstVessel = "07:00 AM",
            lastVessel = "08:30 PM",
            frequency = "Every 10–15 min",
            fare = "₹6 (WBTC Launch)",
            advisory = "Fastest 8-minute Hooghly crossing avoiding Howrah Bridge traffic.",
            latitude = 22.5707,
            longitude = 88.3422
        ),
        FerryRoute(
            id = "ferry_3",
            ghatFrom = "Millennium Park / Dakshineswar",
            ghatTo = "Belur Math Ghat",
            routeBn = "দক্ষিণেশ্বর ↔ বেলুড় মঠ",
            firstVessel = "07:15 AM",
            lastVessel = "07:45 PM",
            frequency = "Every 20 min",
            fare = "₹12",
            advisory = "Scenic Hooghly launch connecting Dakshineswar Temple & Belur Math.",
            latitude = 22.6548,
            longitude = 88.3575
        ),
        FerryRoute(
            id = "ferry_4",
            ghatFrom = "Diamond Harbour (Noorpur)",
            ghatTo = "Kukrahati (Haldia side)",
            routeBn = "ডায়মন্ড হারবার ↔ কুকড়াহাটি",
            firstVessel = "06:30 AM",
            lastVessel = "06:45 PM",
            frequency = "Every 30 min",
            fare = "₹15",
            advisory = "Direct river shortcut from South 24 Parganas to Purba Medinipur / Haldia.",
            latitude = 22.1924,
            longitude = 88.1748
        ),
        FerryRoute(
            id = "ferry_5",
            ghatFrom = "Gadkhali (via Canning)",
            ghatTo = "Gosaba (Sundarbans)",
            routeBn = "গদখালি ↔ গোসাবা (সুন্দরবন)",
            firstVessel = "06:00 AM",
            lastVessel = "06:30 PM",
            frequency = "Every 20 min",
            fare = "₹8",
            advisory = "Main Sundarban Tiger Reserve gateway after Canning Rail + Auto.",
            latitude = 22.1642,
            longitude = 88.7848
        )
    )

    val travelSpots: List<TravelSpot> = listOf(
        TravelSpot(
            id = "spot_bakkhali",
            nameEn = "Bakkhali Sea Beach & Henry Island",
            nameBn = "বকখালি সমুদ্র সৈকত ও হেনরি আইল্যান্ড",
            district = "South 24 Parganas",
            stateId = "WB",
            nearestRail = "Namkhana (NMKA) – 24 km",
            bestSeason = "Oct – Mar",
            budgetStayRange = "₹800 – ₹2,800 / night",
            highlights = "Quiet crescent beach, mangrove watchtower, Fraserganj fishing harbour.",
            latitude = 21.5632,
            longitude = 88.2590
        ),
        TravelSpot(
            id = "spot_sagar",
            nameEn = "Gangasagar (Kapil Muni Ashram)",
            nameBn = "গঙ্গাসাগর (কপিল মুনি আশ্রম)",
            district = "Sagar Island",
            stateId = "WB",
            nearestRail = "Kakdwip (KWDP) + Lot 8 Ferry",
            bestSeason = "Nov – Feb (Makar Sankranti)",
            budgetStayRange = "₹600 – ₹2,000 / night",
            highlights = "Confluence of Ganga & Bay of Bengal, Youth Hostel & Bharat Sevashram stays.",
            latitude = 21.6378,
            longitude = 88.0749
        ),
        TravelSpot(
            id = "spot_digha",
            nameEn = "New Digha & Mandarmani",
            nameBn = "নিউ দীঘা ও মন্দারমণি",
            district = "Purba Medinipur",
            stateId = "WB",
            nearestRail = "Digha (DGHA) – 1 km",
            bestSeason = "Oct – Mar",
            budgetStayRange = "₹900 – ₹3,500 / night",
            highlights = "Digha Marine Aquarium, Udaipur beach, SBSTC direct AC buses from Esplanade.",
            latitude = 21.6226,
            longitude = 87.5065
        ),
        TravelSpot(
            id = "spot_darjeeling",
            nameEn = "Darjeeling & Tiger Hill",
            nameBn = "দার্জিলিং ও টাইগার হিল",
            district = "Darjeeling",
            stateId = "WB",
            nearestRail = "New Jalpaiguri (NJP) – 72 km",
            bestSeason = "Mar – May, Oct – Dec",
            budgetStayRange = "₹1,200 – ₹4,500 / night",
            highlights = "UNESCO Toy Train, Kanchenjunga sunrise, Mall Road & tea estates.",
            latitude = 27.0410,
            longitude = 88.2663
        ),
        TravelSpot(
            id = "spot_victoria",
            nameEn = "Victoria Memorial & Howrah Bridge",
            nameBn = "ভিক্টোরিয়া মেমোরিয়াল ও হাওড়া ব্রিজ",
            district = "Kolkata",
            stateId = "WB",
            nearestRail = "Esplanade / Maidan Metro",
            bestSeason = "Nov – Feb",
            budgetStayRange = "₹1,000 – ₹5,000 / night",
            highlights = "Iconic Kolkata heritage circuit, Prinsep Ghat sunset boat ride.",
            latitude = 22.5448,
            longitude = 88.3426
        )
    )

    val hospitals: List<HospitalInfo> = listOf(
        HospitalInfo(
            id = "hosp_sskm",
            nameEn = "SSKM / IPGMER Hospital & Blood Bank",
            nameBn = "এসএসকেএম হাসপাতাল ও ব্লাড ব্যাংক",
            district = "Kolkata",
            stateId = "WB",
            emergencyPhone = "03322041101",
            bloodBankStatus = "24x7 Govt Blood Bank • All Groups",
            address = "244 AJC Bose Rd, Bhowanipore, Kolkata",
            latitude = 22.5396,
            longitude = 88.3424
        ),
        HospitalInfo(
            id = "hosp_kakdwip",
            nameEn = "Kakdwip Sub-Divisional Hospital",
            nameBn = "কাকদ্বীপ মহকুমা হাসপাতাল",
            district = "South 24 Parganas",
            stateId = "WB",
            emergencyPhone = "03210255025",
            bloodBankStatus = "24x7 Emergency & Blood Storage Unit",
            address = "NH 117, Kakdwip, South 24 Parganas",
            latitude = 21.8794,
            longitude = 88.1872
        ),
        HospitalInfo(
            id = "hosp_dh",
            nameEn = "Diamond Harbour Govt Medical College",
            nameBn = "ডায়মন্ড হারবার মেডিক্যাল কলেজ",
            district = "South 24 Parganas",
            stateId = "WB",
            emergencyPhone = "03174255250",
            bloodBankStatus = "24x7 Trauma & Blood Bank",
            address = "Harindanga, Diamond Harbour",
            latitude = 22.1920,
            longitude = 88.1912
        ),
        HospitalInfo(
            id = "hosp_nrs",
            nameEn = "NRS Medical College (Near Sealdah)",
            nameBn = "এনআরএস মেডিক্যাল কলেজ (শিয়ালদহ)",
            district = "Kolkata",
            stateId = "WB",
            emergencyPhone = "03322860033",
            bloodBankStatus = "24x7 Emergency • 300m from Sealdah Stn",
            address = "138 AJC Bose Rd, Sealdah, Kolkata",
            latitude = 22.5618,
            longitude = 88.3702
        ),
        HospitalInfo(
            id = "hosp_nbmc",
            nameEn = "North Bengal Medical College (Siliguri)",
            nameBn = "উত্তরবঙ্গ মেডিক্যাল কলেজ",
            district = "Darjeeling / Siliguri",
            stateId = "WB",
            emergencyPhone = "03532585478",
            bloodBankStatus = "24x7 Regional Blood Centre",
            address = "Sushrutanagar, Siliguri",
            latitude = 26.6968,
            longitude = 88.3849
        )
    )

    val defaultPackingItems: List<PackingItem> = listOf(
        PackingItem("pack_1", "Original Govt Photo ID (Aadhaar / Voter / DL)", "সরকারি সচিত্র পরিচয়পত্র"),
        PackingItem("pack_2", "UTS / IRCTC Ticket & Offline Screenshot", "টিকিট ও অফলাইন স্ক্রিনশট"),
        PackingItem("pack_3", "Power Bank (10,000mAh+) & Charging Cable", "পাওয়ার ব্যাংক ও চার্জার"),
        PackingItem("pack_4", "Water Bottle & Oral Rehydration (ORS)", "জলের বোতল ও ওআরএস"),
        PackingItem("pack_5", "Cash Change (₹10 / ₹20 / ₹50 for Toto & Ferry)", "খুচরো টাকা (টোটো ও ফেরির জন্য)"),
        PackingItem("pack_6", "Personal Medicines & Band-Aid", "প্রয়োজনীয় ওষুধ ও ফার্স্ট এইড"),
        PackingItem("pack_7", "Light Raincoat / Umbrella (Coastal & Hill Routes)", "ছাতা বা রেনকোট")
    )

    val regionalAdvisories: List<CommunityPost> = listOf(
        CommunityPost(
            id = "tip_1",
            author = "Commuter Desk • Sealdah South",
            category = "Local Rail Tip",
            message = "For Namkhana & Kakdwip 12-car locals, Ladies Coaches are positioned at 2nd from front and 2nd from rear. Arrive 10 mins early at SDAH PF 15–19 during evening peak.",
            timestamp = "Offline Guide"
        ),
        CommunityPost(
            id = "tip_2",
            author = "Sagar Ferry Advisory",
            category = "Ferry Ghat",
            message = "Lot 8 to Kachuberia WBTC vessels follow Hooghly tide timings. Always keep 45 mins buffer when connecting to Namkhana or Kakdwip locals.",
            timestamp = "Offline Guide"
        ),
        CommunityPost(
            id = "tip_3",
            author = "Kolkata Metro Desk",
            category = "Metro Rail",
            message = "Use Esplanade interchange to connect Blue Line (North-South) directly with Green Line Underwater Metro towards Howrah Maidan.",
            timestamp = "Offline Guide"
        )
    )
}
