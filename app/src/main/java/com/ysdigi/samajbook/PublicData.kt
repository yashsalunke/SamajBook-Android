package com.ysdigi.samajbook

/** Website BiodataOptions::states() keys (submitted as-is) with Hindi display labels. */
internal val PubStates = listOf(
    "Maharashtra", "Madhya Pradesh", "Gujarat", "Rajasthan", "Uttar Pradesh",
    "Chhattisgarh", "Karnataka", "Telangana", "Delhi", "Goa",
)

internal val PubStateHindi = mapOf(
    "Maharashtra" to "महाराष्ट्र",
    "Madhya Pradesh" to "मध्य प्रदेश",
    "Gujarat" to "गुजरात",
    "Rajasthan" to "राजस्थान",
    "Uttar Pradesh" to "उत्तर प्रदेश",
    "Chhattisgarh" to "छत्तीसगढ़",
    "Karnataka" to "कर्नाटक",
    "Telangana" to "तेलंगाना",
    "Delhi" to "दिल्ली",
    "Goa" to "गोवा",
)

/** Website App\Support\Districts::BY_STATE (values stored in English). */
internal val PubDistrictsByState: Map<String, List<String>> by lazy {
    mapOf(
        "Maharashtra" to "Ahmednagar,Akola,Amravati,Aurangabad,Beed,Bhandara,Buldhana,Chandrapur,Dhule,Gadchiroli,Gondia,Hingoli,Jalgaon,Jalna,Kolhapur,Latur,Mumbai,Nagpur,Nanded,Nandurbar,Nashik,Osmanabad,Palghar,Parbhani,Pune,Raigad,Ratnagiri,Sangli,Satara,Sindhudurg,Solapur,Thane,Wardha,Washim,Yavatmal",
        "Madhya Pradesh" to "Agar Malwa,Alirajpur,Anuppur,Ashoknagar,Balaghat,Barwani,Betul,Bhind,Bhopal,Burhanpur,Chhatarpur,Chhindwara,Damoh,Datia,Dewas,Dhar,Dindori,Guna,Gwalior,Harda,Indore,Jabalpur,Jhabua,Katni,Khandwa,Khargone,Maihar,Mandla,Mandsaur,Mauganj,Morena,Narmadapuram,Narsinghpur,Neemuch,Niwari,Pandhurna,Panna,Raisen,Rajgarh,Ratlam,Rewa,Sagar,Satna,Sehore,Seoni,Shahdol,Shajapur,Sheopur,Shivpuri,Sidhi,Singrauli,Tikamgarh,Ujjain,Umaria,Vidisha",
        "Gujarat" to "Ahmedabad,Amreli,Anand,Aravalli,Banaskantha,Bharuch,Bhavnagar,Botad,Chhota Udaipur,Dahod,Dang,Devbhumi Dwarka,Gandhinagar,Gir Somnath,Jamnagar,Junagadh,Kheda,Kutch,Mahisagar,Mehsana,Morbi,Narmada,Navsari,Panchmahal,Patan,Porbandar,Rajkot,Sabarkantha,Surat,Surendranagar,Tapi,Vadodara,Valsad",
        "Rajasthan" to "Ajmer,Alwar,Balotra,Banswara,Baran,Barmer,Beawar,Bharatpur,Bhilwara,Bikaner,Bundi,Chittorgarh,Churu,Dausa,Deeg,Dholpur,Didwana-Kuchaman,Dungarpur,Hanumangarh,Jaipur,Jaisalmer,Jalore,Jhalawar,Jhunjhunu,Jodhpur,Karauli,Khairthal-Tijara,Kota,Kotputli-Behror,Nagaur,Pali,Phalodi,Pratapgarh,Rajsamand,Salumbar,Sawai Madhopur,Sikar,Sirohi,Sri Ganganagar,Tonk,Udaipur",
        "Uttar Pradesh" to "Agra,Aligarh,Ambedkar Nagar,Amethi,Amroha,Auraiya,Ayodhya,Azamgarh,Baghpat,Bahraich,Ballia,Balrampur,Banda,Barabanki,Bareilly,Basti,Bhadohi,Bijnor,Budaun,Bulandshahr,Chandauli,Chitrakoot,Deoria,Etah,Etawah,Farrukhabad,Fatehpur,Firozabad,Gautam Buddha Nagar,Ghaziabad,Ghazipur,Gonda,Gorakhpur,Hamirpur,Hapur,Hardoi,Hathras,Jalaun,Jaunpur,Jhansi,Kannauj,Kanpur Dehat,Kanpur Nagar,Kasganj,Kaushambi,Kushinagar,Lakhimpur Kheri,Lalitpur,Lucknow,Maharajganj,Mahoba,Mainpuri,Mathura,Mau,Meerut,Mirzapur,Moradabad,Muzaffarnagar,Pilibhit,Pratapgarh,Prayagraj,Raebareli,Rampur,Saharanpur,Sambhal,Sant Kabir Nagar,Shahjahanpur,Shamli,Shravasti,Siddharthnagar,Sitapur,Sonbhadra,Sultanpur,Unnao,Varanasi",
        "Chhattisgarh" to "Balod,Baloda Bazar,Balrampur,Bastar,Bemetara,Bijapur,Bilaspur,Dantewada,Dhamtari,Durg,Gariaband,Gaurela-Pendra-Marwahi,Janjgir-Champa,Jashpur,Kabirdham,Kanker,Khairagarh-Chhuikhadan-Gandai,Kondagaon,Korba,Koriya,Mahasamund,Manendragarh-Chirmiri-Bharatpur,Mohla-Manpur-Ambagarh Chowki,Mungeli,Narayanpur,Raigarh,Raipur,Rajnandgaon,Sakti,Sarangarh-Bilaigarh,Sukma,Surajpur,Surguja",
        "Karnataka" to "Bagalkot,Ballari,Belagavi,Bengaluru Rural,Bengaluru Urban,Bidar,Chamarajanagar,Chikkaballapur,Chikkamagaluru,Chitradurga,Dakshina Kannada,Davanagere,Dharwad,Gadag,Hassan,Haveri,Kalaburagi,Kodagu,Kolar,Koppal,Mandya,Mysuru,Raichur,Ramanagara,Shivamogga,Tumakuru,Udupi,Uttara Kannada,Vijayanagara,Vijayapura,Yadgir",
        "Telangana" to "Adilabad,Bhadradri Kothagudem,Hanumakonda,Hyderabad,Jagtial,Jangaon,Jayashankar Bhupalpally,Jogulamba Gadwal,Kamareddy,Karimnagar,Khammam,Komaram Bheem,Mahabubabad,Mahabubnagar,Mancherial,Medak,Medchal-Malkajgiri,Mulugu,Nagarkurnool,Nalgonda,Narayanpet,Nirmal,Nizamabad,Peddapalli,Rajanna Sircilla,Rangareddy,Sangareddy,Siddipet,Suryapet,Vikarabad,Wanaparthy,Warangal,Yadadri Bhuvanagiri",
        "Delhi" to "Central Delhi,East Delhi,New Delhi,North Delhi,North East Delhi,North West Delhi,Shahdara,South Delhi,South East Delhi,South West Delhi,West Delhi",
        "Goa" to "North Goa,South Goa",
    ).mapValues { (_, csv) -> csv.split(',') }
}
