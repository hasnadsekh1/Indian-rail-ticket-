package com.example.data

enum class ExpenseCategory(val label: String) {
    TRAIN("Train"),
    BUS("Bus"),
    FERRY("Ferry"),
    CAB_AUTO("Cab/Auto"),
    FOOD("Food"),
    HOTEL("Hotel")
}

data class TripExpense(
    val id: String,
    val category: ExpenseCategory,
    val amountInr: Double,
    val note: String,
    val timestamp: String
)

data class VaultPhotoItem(
    val id: String,
    val title: String,
    val filePath: String,
    val addedAt: String
)

data class PhrasebookEntry(
    val id: String,
    val bengali: String,
    val hindi: String,
    val hindiTranslit: String,
    val english: String
)

enum class CommunityCategory(val label: String) {
    ALL("All"),
    HOSPITAL_HELP("Hospital Help"),
    CROWD_JAM("Live Crowd / Jam"),
    CARPOOL("Shared Toto / Carpool"),
    LOST_FOUND("Lost & Found"),
    ROUTE_FEEDBACK("Route Request / Feedback")
}

enum class CrowdLevel(val id: String, val label: String) {
    NONE("NONE", ""),
    EMPTY("EMPTY", "🟢 Empty"),
    MODERATE("MODERATE", "🟡 Moderate"),
    HEAVY("HEAVY", "🔴 Heavy Crowd")
}

data class CommunityPostV2(
    val id: String,
    val author: String,
    val category: CommunityCategory,
    val crowdLevel: CrowdLevel = CrowdLevel.NONE,
    val message: String,
    val photoPath: String? = null,
    val gpsLabel: String = "",
    val timestamp: String,
    val isUserCreated: Boolean = false
)

object ToolsAndCommunityData {

    val packingChecklistItems: List<PackingItem> = listOf(
        PackingItem("pack_charger", "Phone Charger & Adapter", "মোবাইল চার্জার"),
        PackingItem("pack_powerbank", "Power Bank (10,000mAh+)", "পাওয়ার ব্যাংক"),
        PackingItem("pack_medicines", "Personal Medicines & ORS", "প্রয়োজনীয় ওষুধ ও ওআরএস"),
        PackingItem("pack_id", "Aadhaar / Voter ID (Original + Vault)", "আধার / ভোটার আইডি"),
        PackingItem("pack_ticket", "Train / Bus / Ferry Ticket (UTS/IRCTC)", "টিকিট ও স্ক্রিনশট"),
        PackingItem("pack_water", "Water Bottle (1L+)", "জলের বোতল"),
        PackingItem("pack_cash", "Small Cash Change (₹10/₹20/₹50)", "খুচরো টাকা (টোটো ও ফেরি)"),
        PackingItem("pack_rain", "Umbrella / Light Raincoat", "ছাতা বা রেনকোট")
    )

    val voicePhrasebook: List<PhrasebookEntry> = listOf(
        PhrasebookEntry(
            id = "ph_1",
            bengali = "এই ট্রেনটি কি হাওড়া / শিয়ালদহ যাবে?",
            hindi = "क्या यह ट्रेन हावड़ा / सियालदह जाएगी?",
            hindiTranslit = "Kya yeh train Howrah / Sealdah jayegi?",
            english = "Does this train go to Howrah or Sealdah?"
        ),
        PhrasebookEntry(
            id = "ph_2",
            bengali = "প্ল্যাটফর্ম নম্বর কত?",
            hindi = "प्लेटफॉर्म नंबर क्या है?",
            hindiTranslit = "Platform number kya hai?",
            english = "Which platform number is it?"
        ),
        PhrasebookEntry(
            id = "ph_3",
            bengali = "দয়া করে একটি টিকিট দিন।",
            hindi = "कृपया एक टिकट दीजिए।",
            hindiTranslit = "Kripya ek ticket dijiye.",
            english = "Please give me one ticket."
        ),
        PhrasebookEntry(
            id = "ph_4",
            bengali = "ওখানে যাওয়ার ভাড়া কত হবে?",
            hindi = "वहाँ जाने का किराया कितना होगा?",
            hindiTranslit = "Wahan jaane ka kiraya kitna hoga?",
            english = "How much is the fare to go there?"
        ),
        PhrasebookEntry(
            id = "ph_5",
            bengali = "নিকটতম সরকারি হাসপাতাল কোথায়?",
            hindi = "सबसे नज़दीकी सरकारी अस्पताल कहाँ है?",
            hindiTranslit = "Sabse nazdeeki sarkari aspatal kahan hai?",
            english = "Where is the nearest government hospital?"
        ),
        PhrasebookEntry(
            id = "ph_6",
            bengali = "পানীয় জল ও শৌচাগার কোথায়?",
            hindi = "पीने का पानी और शौचालय कहाँ है?",
            hindiTranslit = "Peene ka paani aur shauchalaya kahan hai?",
            english = "Where are drinking water and toilets?"
        ),
        PhrasebookEntry(
            id = "ph_7",
            bengali = "জরুরি সাহায্য প্রয়োজন, পুলিশ ডাকুন।",
            hindi = "आपातकालीन मदद चाहिए, कृपया पुलिस बुलाइए।",
            hindiTranslit = "Aapatkaalin madad chahiye, kripya police bulaiye.",
            english = "I need emergency help, please call the police."
        ),
        PhrasebookEntry(
            id = "ph_8",
            bengali = "এই স্টেশনে নামার সময় আমাকে জানাবেন।",
            hindi = "यह स्टेशन आने पर कृपया मुझे बता दीजिए।",
            hindiTranslit = "Yeh station aane par kripya mujhe bata dijiye.",
            english = "Please let me know when this station arrives."
        )
    )

    val defaultCommunityFeed: List<CommunityPostV2> = listOf(
        CommunityPostV2(
            id = "feed_tip_1",
            author = "Sealdah South Commuter",
            category = CommunityCategory.CROWD_JAM,
            crowdLevel = CrowdLevel.MODERATE,
            message = "Namkhana & Kakdwip local boarding at SDAH PF 16–17 is moving smoothly. Ladies coach at 2nd from front.",
            gpsLabel = "Sealdah (22.5656°N, 88.3705°E)",
            timestamp = "Offline Guide"
        ),
        CommunityPostV2(
            id = "feed_tip_2",
            author = "Kakdwip Ferry Desk",
            category = CommunityCategory.CARPOOL,
            crowdLevel = CrowdLevel.EMPTY,
            message = "Shared Totos available outside Kakdwip Station Gate 1 to Lot 8 Jetty at ₹20–₹25 per passenger.",
            gpsLabel = "Kakdwip (21.8763°N, 88.1852°E)",
            timestamp = "Offline Guide"
        ),
        CommunityPostV2(
            id = "feed_tip_3",
            author = "Howrah Help Desk",
            category = CommunityCategory.HOSPITAL_HELP,
            crowdLevel = CrowdLevel.NONE,
            message = "For medical emergencies near Sealdah, NRS Medical College emergency gate is 300m south on AJC Bose Road.",
            gpsLabel = "Kolkata (22.5618°N, 88.3702°E)",
            timestamp = "Offline Guide"
        )
    )
}
