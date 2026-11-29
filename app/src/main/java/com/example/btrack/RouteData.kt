
package com.example.btrack

data class BusStop(
    val stopNumber: Int,
    val stopName: String,
    val pickupTime: String? = null,
    val coordinate: StopCoordinate? = null
)

data class StopCoordinate(
    val latitude: Double,
    val longitude: Double
)

data class BusRoute(
    val routeId: String,
    val routeName: String,
    val startingPoint: String,
    val startingTime: String?,
    val campusArrivalTime: String?,
    val stops: List<BusStop>,
    val rosterEffectiveDate: String = "01 January 2025",
    // Illustrative demo path only; these are not verified bus-stop coordinates.
    val demoPath: List<StopCoordinate> = emptyList()
)

object RouteData {

    private fun createRoute(
        id: String,
        startingTime: String?,
        stopData: String
    ): BusRoute {
        val stops = stopData.trimIndent()
            .lines()
            .filter { it.isNotBlank() }
            .mapIndexed { index, line ->
                val parts = line.split("|", limit = 2)

                BusStop(
                    stopNumber = index + 1,
                    stopName = parts[0].trim(),
                    pickupTime = parts.getOrNull(1)?.trim()
                )
            }

        return BusRoute(
            routeId = id,
            routeName = "KRMU Bus Route $id",
            startingPoint = "To be updated",
            startingTime = startingTime,
            campusArrivalTime = null,
            stops = stops,
            demoPath = when (id) {
                "W-1" -> listOf(
                    StopCoordinate(28.2475, 77.0650),
                    StopCoordinate(28.2480, 77.0660),
                    StopCoordinate(28.2490, 77.0670),
                    StopCoordinate(28.2500, 77.0680),
                    StopCoordinate(28.2510, 77.0700)
                )

                "W-2" -> listOf(
                    StopCoordinate(28.2475, 77.0650),
                    StopCoordinate(28.2465, 77.0665),
                    StopCoordinate(28.2480, 77.0680),
                    StopCoordinate(28.2495, 77.0690),
                    StopCoordinate(28.2510, 77.0700)
                )

                else -> emptyList()
            }
        )
    }

    val routes = listOf(

        // ==================================================
        // BATCH 1 — PDF PAGES 1–20
        // ==================================================

        // W SERIES

        createRoute("W-1", "06:40 AM", """
            Madhuban Chowk|06:50 AM
            Deepali Chowk|06:55 AM
            West Enclave (Police Line)|07:00 AM
            Mangolpuri|07:05 AM
            Peera Garhi|07:10 AM
            Bhera Enclave|07:15 AM
            Meera Bagh Red Light|07:20 AM
            Kesho Pur|07:25 AM
            Vikaspuri Mor|07:27 AM
            Delhi Cantt|07:35 AM
            Sadar Bazar|07:40 AM
            KRMU Campus|08:45 AM
        """),

        createRoute("W-2", "06:30 AM", """
            Shastri Nagar Metro|06:50 AM
            Inderlok Metro|06:53 AM
            Kanahaiya Nagar Metro|06:55 AM
            Keshav Puram Metro|06:57 AM
            Shalimar Bagh/Richi Rich|07:10 AM
            Wazirpur Depot/NSP|07:15 AM
            Britania Chowk|07:20 AM
            Rajouri Garden Footover Bridge|07:30 AM
            Naryana|07:35 AM
            Dhaula Kuan|07:45 AM
            KRMU Campus|08:45 AM
        """),

        createRoute("W-3", "06:30 AM", """
            Rohini West Metro|06:55 AM
            Rohini East Metro|07:00 AM
            Pitampura Metro/Madhuban Chowk|07:05 AM
            Kohat Enclave Metro|07:10 AM
            Wazirpur Depot|07:15 AM
            Punjabi Bagh|07:20 AM
            Rajouri Garden|07:25 AM
            Naraina|07:30 AM
            Delhi Cantt Metro/Ring Road|07:35 AM
            KRMU Campus|08:50 AM
        """),

        createRoute("W-4", "06:30 AM", """
            Kohat Enclave Metro|07:00 AM
            Britania Flyover|07:10 AM
            Punjabi Bagh Gol Chakkar|07:12 AM
            Bharat Darshan Park|07:15 AM
            ESI Hospital|07:20 AM
            Rajouri Garden Red Light/Raja|07:25 AM
            Rajouri Garden Foot over Bridge|07:28 AM
            Naraina Kali Mandir|07:35 AM
            Naraina Mandi|07:37 AM
            KRMU Campus|08:50 AM
        """),

        // DW SERIES

        createRoute("DW-1", "06:30 AM", """
            CRPF Camp|07:00 AM
            Vikaspuri Mor/Pastry Palace|07:02 AM
            Janakpuri Metro|07:05 AM
            Tilak Nagar Agrwal|07:07 AM
            Tilak Nagar Haldi Ram Red light|07:10 AM
            Subhash Nagar Metro|07:11 AM
            Cambridge School/MG Flats|07:15 AM
            Subhash nagar Gol Chakkar|07:17 AM
            Subhash nagar Junction|07:18 AM
            Swarag Ashram Bus Stop|07:20 AM
            Din Dayal Hosp.|07:23 AM
            Hari Nagar GhantaGhar|07:25 AM
            Hari Nagar (Depot)|07:30 AM
            Janakpuri D block Red Light|07:35 AM
            KRMU Campus|08:55 AM
        """),

        createRoute("DW-2", "06:20 AM", """
            Vikaspuri/Brotherhood|06:30 AM
            NSIT/Sec 13|07:00 AM
            Dwarka Sector - 3 & 4|07:10 AM
            Kargil Chowk|07:18 AM
            Aashirwad Chowk|07:23 AM
            Dwarka Sector - 6 & 10|07:30 AM
            Ganpati/Ramphal Chowk|07:35 AM
            Queens Velly Sector - 8|07:40 AM
            Sector 23, Metro/Taj Vivanta|07:45 AM
            Pacific Mall|07:48 AM
            Yashobhoomi|07:55 AM
            KRMU Campus|08:55 AM
        """),

        createRoute("DW-3", "06:20 AM", """
            Chanan Devi/C1 Red light|07:00 AM
            Dabri Mor|07:15 AM
            Dada Dev Hospital|07:20 AM
            Power House Road|07:25 AM
            Dwarka Sector-1/Mahavir Enclave|07:27 AM
            Palam/Mother Dairy|07:35 AM
            Palam Flyover Upper|07:40 AM
            KRMU Campus|08:50 AM
        """),

        createRoute("DW-4", "06:20 AM", """
            Vikaspuri/Brotherhood|06:30 AM
            NSIT/Sec 13|07:00 AM
            Dwarka Sector - 3 & 4|07:10 AM
            Secto 3 Red Light, Near Vegas Mall|07:11 AM
            Kargil Chowk|07:18 AM
            Aashirwad Chowk|07:28 AM
            Dwarka Sector - 6 & 10|07:30 AM
            Ganpati/Ramphal Chowk|07:35 AM
            Queens Velly Sector - 8|07:40 AM
            Sector 23, Metro/Taj Vivanta|07:45 AM
            Pacific Mall|07:48 AM
            KRMU Campus|08:55 AM
        """),

        createRoute("DW-5", "06:20 AM", """
            Bharti College|07:00 AM
            Kali Mata mandir|07:10 AM
            Sagar Pur C1|07:12 AM
            Janak Cinema|07:13 AM
            Dabri Mor|07:15 AM
            Dada Dev Hospital|07:20 AM
            Power House Road|07:25 AM
            Dwarka Sector - 1/Mahavir Enclave|07:27 AM
            Palam/Mother Dairy|07:35 AM
            Palam Flyover Upper|07:40 AM
            KRMU Campus|08:50 AM
        """),

        createRoute("DW-6", "06:20 AM", """
            Vikas Puri|06:40 AM
            Dabri Mor|07:10 AM
            Dasrath Puri Metro|07:15 AM
            Power House|07:20 AM
            Sec -1 Red light|07:25 AM
            Palam Fly Over Upper|07:40 AM
            Rajokri|08:10 AM
            KRMU Campus|08:55 AM
        """),

        createRoute("DW7", "06:20 AM", """
            KeshoPur Mandi|07:15 AM
            Pastry Place/Vikaspuri mor|07:18 AM
            Janakpuri East Metro|07:20 AM
            Agarwal Red Light|07:22 AM
            Tilak Nagar Metro|07:25 AM
            Fateh Nagar|07:27 AM
            Hari Nagar Depot|07:30 AM
            Lajwanti Red Light|07:33 AM
            Pankha Road/Peer baba|07:35 AM
            Sadar Bazar|07:45 AM
            Rajokri|08:15 AM
            KRMU Campus|09:00 AM
        """),

        // N SERIES

        createRoute("N-1", "06:30 AM", """
            Vikaspuri|06:25 AM
            Hastsal Road|06:40 AM
            Shiv Vihar|06:45 AM
            Ranhola via Nale wala Road|06:50 AM
            Najafgarh/Nangloi Road|06:52 AM
            Rishal Garden U Turn|06:55 AM
            Kotla Tilangpur|07:00 AM
            Chanchal Park|07:02 AM
            Bakkarwala/Mundka mor|07:05 AM
            Baprola|07:08 AM
            Bani Camp/Air Force Station|07:10 AM
            Jai Vihar|07:12 AM
            Dichau Depot|07:20 AM
            Najafgarh|07:25 AM
            Delhi Gate|07:27 AM
            BDO Roshanpura|07:30 AM
            Goyla Mode/Shyam vihar|07:35 AM
            Deenpur|07:38 AM
            Jhatikra Mor|07:42 AM
            KRMU Campus|08:50 AM
        """),

        createRoute("N-2", "06:30 AM", """
            Uttam Nagar East|06:40 AM
            Uttam Nagar West|06:45 AM
            Nawada Metro|06:50 AM
            Mohan Garden Pillar No-765|06:55 AM
            Dwarka Mor Metro|07:00 AM
            Dwarka Sector 3|07:05 AM
            Rajapuri|07:12 AM
            Sec 05|07:15 AM
            Lovely Chowk|07:17 AM
            Aashirwad Chowk|07:20 AM
            Aman Chowk|07:25 AM
            Sec 21 Metro|07:35 AM
            KRMU Campus|08:50 AM
        """),

        createRoute("N-3", "06:30 AM", """
            Vikaspuri|06:35 AM
            Vikas Nagar Nala Road|06:40 AM
            Najafgarh Circle|06:50 AM
            Najafgarh/Sai Baba|07:10 AM
            BDO Roshanpura|07:15 AM
            Deenpur|07:20 AM
            Jhatikra Mor|07:25 AM
            Chhawla|07:35 AM
            Bijwasan Flyover|07:40 AM
            Samalkha|07:50 AM
            Kapashera Bijwasan Red Light|07:55 AM
            Rajokri|08:00 AM
            KRMU Campus|08:50 AM
        """),

        createRoute("N-4", "06:20 AM", """
            Uttam Nagar East|06:40 AM
            Uttam Nagar West|06:45 AM
            Nawada Metro|06:50 AM
            Dwarka Mor Metro|06:55 AM
            Rajapuri|07:10 AM
            Sec -19 Welcome Hotle|07:25 AM
            Dwarka Sec -21|07:30 AM
            DLF|08:05 AM
            KRMU Campus|08:50 AM
        """),

        createRoute("N-5", "06:30 AM", """
            Nagli Dairy|06:45 AM
            Nagli Dairiy Metro|07:00 AM
            Najafgarh Metro|07:10 AM
            Chhawla Stand|07:15 AM
            BDO Office|07:17 AM
            Jhatikra Mor|07:20 AM
            Chhawla|07:30 AM
            Bijwasan Flyover|07:40 AM
            Golok Dham|07:50 AM
            Samalkha|08:00 AM
            Kapashera Bijwasan Red Light|08:10 AM
            Rajokri|08:15 AM
            KRMU Campus|08:50 AM
        """),

        // U SERIES

        createRoute("U-1", "06:20 AM", """
            Uttam Nagar East/West|06:35 AM
            Nawada Metro|06:40 AM
            Metro Pillar 772|06:45 AM
            Dwarka Mor|06:50 AM
            DPS Matiyala|07:15 AM
            Rajapuri Police Station|07:20 AM
            Dwarka Sec 02|07:25 AM
            Palam Mother Dairy|07:30 AM
            KRMU Campus|08:55 AM
        """),

        createRoute("U-2", "06:20 AM", """
            Uttam Nagar East/West|06:35 AM
            Nawada Metro|06:40 AM
            Metro Pillar 772|06:45 AM
            Dwarka Mor|06:50 AM
            DPS Matiyala|07:15 AM
            Rajapuri Police Station|07:20 AM
            Dwarka Sec 02|07:25 AM
            Palam Mother Dairy|07:30 AM
            KRMU Campus|08:55 AM
        """),

        // BAHADURGARH SERIES

        createRoute("Bahadurgarh 1", "06:20 AM", """
            World School, Bahadurgarh|06:15 AM
            Brig Hoshiar Singh Metro|06:20 AM
            Bahadurgarh CityMetro/Bus Stand|06:25 AM
            Brahm Shakti Hosp|06:25 AM
            Jaatwada Colony|06:30 AM
            Hardyal School Sec 09, Petrol P.P|06:32 AM
            Jharoda Toll/Village|06:38 AM
            Jharoda Village|06:42 AM
            CRPF Camp|06:48 AM
            Navyug School|06:48 AM
            Kali Pyau/Suraj Kunj|06:50 AM
            Anaj Mandi|06:55 AM
            Surakh Pur Mor|06:57 AM
            Holycross Petrol PP|07:00 AM
            Jhatikra Mor|07:15 AM
            Daultapur/Kanganheri Village|07:25 AM
            Matiyala/Jhatikra Village/Toll|07:32 AM
            Dharampur|07:35 AM
            Dharampur Police Post|07:40 AM
            Mohammad Heri|07:45 AM
            Dawarka Expressway|07:50 AM
            KRMU Campus|08:50 AM
        """),

        createRoute("Bahadurgarh 2", "06:20 AM", """
            World School, Bahadurgarh|06:20 AM
            Brig. Hoshiyar Singh Metro|06:35 AM
            Axis Bank|06:40 AM
            Railway Road|06:45 AM
            Bus Stand|06:47 AM
            Ola Showroom|06:50 AM
            Bala Ji Temple|06:52 AM
            HL City|07:00 AM
            Mitrau|07:30 AM
            Surhera village|07:35 AM
            Rawta village|07:40 AM
            Ujjwa Village|07:45 AM
            Daurala border|07:50 AM
            Kaliawas Polic Post|07:55 AM
            SGT College|08:00 AM
            Budhhera|08:05 AM
            Chandu Village|08:10 AM
            Dhankot village|08:12 AM
            Dwarka Express way/SPR Road|08:15 AM
            KRMU Campus|08:50 AM
        """),

        // ==================================================
        // BATCH 2 — PDF PAGES 21–40
        // ==================================================

        createRoute("Karol Bagh", "06:20 AM", """
            Appolo Parking|06:15 AM
            Patel Chowk via India Gate|06:40 AM
            Mandi House Metro|06:45 AM
            RK Ashram Metro via Ashoka Road|07:00 AM
            Jhande Wala Metro|07:05 AM
            Karol Bagh Pusa Road|07:08 AM
            Rajendra Palace Metro|07:10 AM
            Patel nagar Metro|07:15 AM
            Shadipur Metro|07:20 AM
            TodaPur|07:30 AM
            Naraina|07:35 AM
            Naraina Village|07:40 AM
            Ring Road|07:50 AM
            Dhaula Kuan|07:50 AM
            Suburto Park Gate A.F|07:55 AM
            Jhareda Village|08:00 AM
            Shankar Vihar|08:05 AM
            Mahipalpur/Vishal Mega Mart|08:10 AM
            Rangpuri/Shiv Murti|08:15 AM
            KRMU Campus|09:00 AM
        """),

        createRoute("C-1", "06:00 AM", """
            Jangpura Metro Station|06:30 AM
            Lajpat Nagar Metro|06:35 AM
            Nehru Stadium|06:40 AM
            Kotla, Delhi Hatt INA Metro|06:50 AM
            Safdarjung/AIIMS|07:00 AM
            Sarojini Mkt Bus Stand|07:05 AM
            Chanakya puri Leela Hotel|07:07 AM
            Hyatt Hotel|07:09 AM
            Moti Bagh/Nanakpura Gurudwara|07:12 AM
            Dhaula Kuan|07:22 AM
            Jhareda/Air Force Stn Gate|07:25 AM
            Mahipalpur|07:27 AM
            Vasant Kunj Flyover Upper|07:40 AM
            Masudpur Village|07:45 AM
            Church Red Light|07:50 AM
            KRMU Campus|08:50 AM
        """),

        createRoute("C-2", "06:00 AM", """
            Govind Puri/Tara Apartment|06:55 AM
            Sangam Vihar/Batra Hospital|07:10 AM
            Devli Mode|07:15 AM
            Sainik Farm|07:20 AM
            Saket Gurudwara|07:45 AM
            Maidan Garhi/ IGNOU/Saidula Mor|07:48 AM
            Lado Sarai Bus Stand|07:50 AM
            Anhinsa Sathal Bus Stand|07:53 AM
            KRMU CAMPUS|08:55 AM
        """),

        createRoute("C-3", "06:00 AM", """
            Govind Puri Metro|06:40 AM
            Pooja Masala|06:55 AM
            DDA Flat 429 Bus Stop|06:58 AM
            Tara Apartment|07:00 AM
            Sangam Vihar/Batra Hospital|07:05 AM
            Devli Mor|07:15 AM
            Sainik Farm|07:20 AM
            Anhinsa Sathal Bus Stand|07:45 AM
            KRMU|08:50 AM
        """),

        createRoute("C4", "06:35 AM", """
            Chirag Delhi|07:10 AM
            Sekh Sarai|07:13 AM
            Saket Court|07:15 AM
            Saket Select City Mall|07:17 AM
            Max Hospital|07:19 AM
            Malviya Nagar Metro|07:25 AM
            Khoka Market|07:30 AM
            Saket Metro|07:35 AM
            Saidulaja Mor|07:37 AM
            Lado Sarai|07:52 AM
            Ahinsha Sthal|07:55 AM
            Qutab Metro|07:56 AM
            CDR Chowk/ChattarPur Metro|08:00 AM
            New Manglapuri|08:02 AM
            Sultanpur Metro|08:04 AM
            Ghitorni Metro|08:07 AM
            Arjan Garh|08:10 AM
            KRMU CAMPUS|08:55 AM
        """),

        createRoute("C5", "06:35 AM", """
            Apolo Parking|06:15 AM
            Chirag Delhi|07:00 AM
            Khanpur T Point|07:10 AM
            Maidan Garhi|07:30 AM
            Saket Metro|07:40 AM
            Lado Sarai|07:45 AM
            Qutab Minar|07:50 AM
            CDR Chowk/ChattarPur Metro|07:52 AM
            New Manglapuri|07:55 AM
            Sultanpur Metro|08:00 AM
            Ghitorni Metro|08:07 AM
            Aya Nagar|08:10 AM
            KRMU CAMPUS|08:55 AM
        """),

        createRoute("S-1", "06:35 AM", """
            Govind Puri|06:35 AM
            Shri Laal Chowk|06:45 AM
            Jamia Metro (via Modi mill)|07:05 AM
            Nehru Place|07:08 AM
            Chirag Delhi|07:15 AM
            Panchsheel Park Metro|07:18 AM
            R K Puram,Sec 4. Police Post|07:25 AM
            Munirka (Aggarwal Sweets)|07:30 AM
            Vasant Vihar JNU Red Light|07:35 AM
            Vasant Kunj|07:40 AM
            Fortis|07:45 AM
            Vasant Kunj(Church)|07:50 AM
            KRMU CAMPUS|08:55 AM
        """),

        createRoute("S-2", "07:00 AM", """
            Kailash Colony Metro|07:00 AM
            Ansal Plaza Bus Stop|07:05 AM
            Kotla Red Light|07:08 AM
            Siri Fort Auditorium Stand|07:10 AM
            Uday Park|07:12 AM
            Shahpur Jat|07:19 AM
            Vasant Kunj(Church)Red Light|07:40 AM
            KishanGarh Car Market|07:42 AM
            KRMU CAMPUS|08:55 AM
        """),

        createRoute("Vaishali", "06:35 AM", """
            Vaishali School|06:05 AM
            Anand Vihar Bus Stand|06:10 AM
            Dilshad Garden/Jhilmil Metro|06:15 AM
            Sahadra/Welcome Metro|06:20 AM
            Shastri Park|06:30 AM
            Ip College/Civil Lines Metro|06:35 AM
            Vidhan Sabha Metro|06:40 AM
            Vishwavidhalya Metro|06:45 AM
            GTB Nagar Metro|06:50 AM
            Model Town Metro|06:55 AM
            Adarsh Nagar Police Station|07:00 AM
            Shalimar Bagh|07:05 AM
            Krmu Campus|09:00 AM
        """),

        createRoute("Noida", "06:35 AM", """
            Vaishali Metro|06:15 AM
            Noida Wave City Centre Metro|06:45 AM
            Golf Course Metro|06:50 AM
            Sashi Chowk|06:55 AM
            Bird Sanctury Bus Stop|07:00 AM
            Okhla Bird Sanctury Metro|07:03 AM
            MCD/Kalindi Kunj Metro|07:05 AM
            Saheen Bagh Mor|07:07 AM
            Sarita Vihar Metro|07:10 AM
            Mohan Estate Metro|07:15 AM
            Badarpur Border|07:20 AM
            Sec-37 Metro|07:23 AM
            Sarai Metro /MCD Toll|07:25 AM
            NHPC Metro|07:30 AM
            Mewla Maharaj Metro|07:33 AM
            Sec 46 Underpass|07:35 AM
            Asian Hospital|07:40 AM
            Ankhir Chowk|07:43 AM
            Badhkal Chowk|07:50 AM
            Sec 48|07:55 AM
            Pali Village|08:05 AM
            KRMU CAMPUS|08:45 AM
        """),

        createRoute("E-1", "06:00 AM", """
            IP Extension Metro|06:35 AM
            Hasanpur Depot|06:40 AM
            Preet Vihar Metro|06:45 AM
            Nirman Vihar Metro|06:48 AM
            Mother Dairy|06:55 AM
            Sarai Kale Khan|07:00 AM
            Maharani Bagh Gurudwara|07:05 AM
            Lajpat Nagar|07:10 AM
            Moolchand Flyover|07:15 AM
            Kotla Red Light|07:20 AM
            Uday Park|07:25 AM
            Gulmoher Park|07:30 AM
            GhataTurning Point|08:15 AM
            KRMU CAMPUS|08:45 AM
        """),

        createRoute("E-2", "06:00 AM", """
            Panchsheel Park|07:20 AM
            Hauz Khas Metro G.no 1|07:25 AM
            Adchini|07:30 AM
            Lado Sarai Red light|07:45 AM
            Qutub Minar Metro|07:47 AM
            Andheria Mor|07:50 AM
            Chattarpur CDR Chowk|07:55 AM
            Manglapuri|08:00 AM
            Sultanpur|08:03 AM
            Ghitorni|08:05 AM
            SSB Camp Red light|08:05 AM
            Arjan GarhMetro|08:10 AM
            KRMU CAMPUS|08:45 AM
        """),

        // F SERIES

        createRoute("F-1", "06:30 AM", """
            IP Colony/Sec-31|07:00 AM
            Palla Chowk|07:05 AM
            Essar Petrol Pump|07:10 AM
            Badarpur Border|07:15 AM
            Sec 37/Highway|07:18 AM
            NHPC Chowk|07:20 AM
            Mewla Maharajpur Metro|07:22 AM
            Sec 46 Eicher School|07:28 AM
            Ankheer Gol Chakkar|07:35 AM
            Sec 48|07:37 AM
            Sainik Colony Parking|07:40 AM
            KRMU CAMPUS|08:45 AM
        """),

        createRoute("F-2", "07:00 AM", """
            Shriram Millenium School|07:03 AM
            World Street|07:05 AM
            BPTP Bridge|07:10 AM
            Escort Red Light|07:12 AM
            Milan Sweet/Ashwini Hospital|07:17 AM
            YMC Flyover|07:20 AM
            Bata Chowk|07:25 AM
            Sec 22/23 Red Light U turn|07:28 AM
            NIT, Hardware Chowk|07:30 AM
            Baba Deep Singh Chowk/Piyali|07:33 AM
            3 No. Maszid|07:40 AM
            KRMU CAMPUS|08:45 AM
        """),

        createRoute("F-3", "06:40 AM", """
            Jaat Chowk|06:55 AM
            Chandila Chowk|07:05 AM
            Sec 77/78 Pride Chowk|07:08 AM
            Gurjar Chowk|07:12 AM
            Sec 8 Pul|07:15 AM
            Tigaon Road|07:17 AM
            IMT Chowk|07:20 AM
            Chandwali|07:22 AM
            Sec 65|07:25 AM
            Sahapura|07:28 AM
            Jajru|07:33 AM
            Jhadsetli|07:40 AM
            Sikri|07:45 AM
            Gadpuri Toll|07:50 AM
            Dudhola|08:05 AM
            Jaindapur|08:15 AM
            Siloni|08:20 AM
            KRMU CAMPUS|08:50 AM
        """),

        createRoute("F-4", "06:40 AM", """
            RPS Savana|07:00 AM
            SRS Royal Hills|07:12 AM
            Sec 17 Flyover CNG Pump|07:15 AM
            Kheri Pull|07:20 AM
            28/29 Market|07:25 AM
            Badkhal|07:27 AM
            Ankheer Gol Chakkar|07:30 AM
            Ankheer village|07:33 AM
            Delhi Masjid|07:40 AM
            Sainik Colony Red Light|07:45 AM
            KRMU CAMPUS|08:50 AM
        """),

        createRoute("F-5", "06:40 AM", """
            Piyush Heights|07:00 AM
            SRS Residence|07:05 AM
            Sector 15|07:20 AM
            Azronda|07:28 AM
            BK Gol Chakkar|07:30 AM
            Dayanand College|07:30 AM
            Mini By-Pass|07:33 AM
            Mulla Hotel|07:35 AM
            3 No. Masjid|07:40 AM
            Sainik Colony|07:45 AM
            Achiever|07:50 AM
            Pali|07:55 AM
            Nunhera|08:25 AM
            KRMU CAMPUS|08:50 AM
        """),

        createRoute("F-6", "06:40 AM", """
            Sec 3|07:10 AM
            Goodyer Chowk|07:15 AM
            Ballabhgarh Sohna Mor|07:20 AM
            Sec 22,23Red Light|07:25 AM
            Gochar Police Post|07:30 AM
            Dabua Nala|07:35 AM
            Sarurpur Chowk|07:37 AM
            Nagla Chowk|07:40 AM
            Khadi Mor|07:42 AM
            Pali Chowk|07:50 AM
            KRMU|08:55 AM
        """),

        // PALWAL SERIES

        createRoute("Palwal 1", "07:00 AM", """
            Alawalpur Village|07:05 AM
            Naya Gao|07:20 AM
            Mandi Chowk|07:23 AM
            Alawalpur Chowk Palwal|07:26 AM
            Bus Stand|07:30 AM
            Kithwadi Chowk|07:33 AM
            Nexa Showroom|07:35 AM
            Rasoolpur Chowk|07:37 AM
            Agra Chowk|07:42 AM
            Old Sohna Mor|07:47 AM
            Huda Sohna Road|07:53 AM
            Dhateer|08:15 AM
            Sohna|08:35 AM
            KRMU Campus|08:50 AM
        """),

        createRoute("Palwal 2", "07:00 AM", """
            Pappan Plaza|07:05 AM
            Huda Bridge/Flyover|07:07 AM
            Alawalpur Chowk Palwal|07:11 AM
            Kithwadi Chowk|07:15 AM
            Rasoolpur Chowk|07:17 AM
            Agra Chowk|07:19 AM
            Govt Hospital|07:21 AM
            Panchwati Chowk|07:23 AM
            Mandkola Road|07:26 AM
            Karna Gao Mor|07:31 AM
            Mahesh pur|07:36 AM
            Mandkola Village|07:44 AM
            Manuvash|08:00 AM
            Shilani Mor|08:10 AM
            Sohna|08:35 AM
            KRMU Campus|08:50 AM
        """)

    )

    fun getRoute(routeId: String): BusRoute? {

        val normalized = routeId
            .trim()
            .replace("-", "")
            .replace(" ", "")
            .uppercase()

        return routes.find {
            it.routeId
                .trim()
                .replace("-", "")
                .replace(" ", "")
                .uppercase() == normalized
        }
    }

    fun getAllRoutes(): List<BusRoute> {
        return routes
    }


}

