package com.example.campusassist.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import java.time.LocalTime

/**
 * Read-only bundled offline campus database containing offices, services, forms, hotlines, and guides.
 * Works entirely offline without internet connectivity.
 */
object CampusData {

    private val EIGHT_AM: LocalTime = LocalTime.of(8, 0)
    private val TWELVE_PM: LocalTime = LocalTime.of(12, 0)
    private val FIVE_PM: LocalTime = LocalTime.of(17, 0)
    private val EIGHT_PM: LocalTime = LocalTime.of(20, 0)

    const val CACHE_VERSION = "v2.0"

    val offices: List<Office> = listOf(
        Office(
            id = "administration",
            name = "ADMINISTRATION",
            department = "University Executive Offices, Registrar & SAS",
            icon = Icons.Filled.AccountBalance,
            categories = setOf(OfficeCategory.ADMINISTRATIVE),
            locationTag = Tag("Next to Office of the University President", Icons.Filled.Apartment, Tone.PRIMARY),
            highlightTag = Tag("Buildings G, J, K, P, Q, R, U", Icons.Filled.Speed, Tone.TERTIARY),
            address = "Four Storey Administration Building next to University President's Building",
            hours = OfficeHours(
                label = "Mon – Fri, 8:00 AM – 5:00 PM",
                note = "No Noon Break",
                opensAt = EIGHT_AM,
                closesAt = FIVE_PM
            ),
            contactSummary = "admin@nwssu.edu.ph • Local 101 / 102",
            tagsTitle = "Executive & Administrative Desks",
            tags = listOf("University Registrar", "President's Office", "Student Affairs (SAS)"),
            servicesTitle = "Administrative Services & Clearances:",
            servicesProvided = listOf(
                "Transcript of Records (TOR) & Diploma authentication",
                "Student Affairs Services (SAS) clearances & student welfare",
                "Alumni registration & executive clearance approvals"
            ),
            floor = "Admin Building • Level 1-4",
            wayfindingNote = "Follow signs for Admin Building and University President's Building.",
            head = "Atty. Lorelie Fabillar-Tangaran, DM",
            headTitle = "University President",
            phoneLabel = "Local 101 / 102",
            phoneNumber = "101",
            email = "admin@nwssu.edu.ph",
            landmarkNote = "Beside SAS Building, facing Socio Cultural Center",
            walkNote = "Quick Walk: ~2 mins from Main Gate",
            landmarks = listOf(
                Tag("Main Gate", Icons.Filled.Explore),
                Tag("Right side of the Campus", Icons.Filled.East),
                Tag("Ramp available", Icons.Filled.Accessible)
            ),
            handledServices = listOf(
                HandledService(
                    "Transcript of Records & Certifications", Icons.Filled.HistoryEdu,
                    "Official transcript application, grade certifications, and CAV processing.",
                    listOf(Tag("Registrar Window", tone = Tone.PRIMARY))
                ),
                HandledService(
                    "Student Affairs Services (SAS)", Icons.Filled.Diversity3,
                    "Student welfare, COR & ID validations, and organization accreditation.",
                    listOf(Tag("SAS Bldg R", tone = Tone.PRIMARY))
                ),
                HandledService(
                    "Executive & University Clearances", Icons.Filled.VerifiedUser,
                    "Final sign-offs and administrative endorsements.",
                    listOf(Tag("Admin Bldg P", tone = Tone.PRIMARY))
                )
            ),
            requirementsNote = "Bring valid Student ID or Government ID. For representatives, present an Authorization Letter.",
            tip = "SAS windows remain open during noon hour.",
            routeLabel = "Admin Building",
            routeSteps = listOf(
                Step("Enter NwSSU Main Gate", "Security outpost at Gate"),
                Step("Walk along Socio Cultural Center", "Pass by Socio Cultural Center"),
                Step("Arrive at Admin Building", "Executive offices on 2nd Floor to 4th Floor")
            ),
            keywords = "administration admin registrar president sas balay alumni powerhouse clearances transcript tor",
            rooms = listOf(
                CampusRoom("Records Office", "1st Floor", "Admin Building"),
                CampusRoom("Cashier", "1st Floor", "Admin Building"),
                CampusRoom("Vice President for Administrative Affairs", "2nd Floor", "Admin Building"),
                CampusRoom("VP-Admin Conference Room", "2nd Floor", "Admin Building"),
                CampusRoom("Planning Office", "2nd Floor", "Admin Building"),
                CampusRoom("Procurement Office & BAC Secretariat Office", "2nd Floor", "Admin Building"),
                CampusRoom("Quality Assurance & Accreditation Office", "2nd Floor", "Admin Building"),
                CampusRoom("Human Resources Management Office & Human Resources Development Office", "3rd Floor", "Admin Building"),
                CampusRoom("Office of the Supervising Administrative Officer-Admin", "3rd Floor", "Admin Building"),
                CampusRoom("Budget Office", "3rd Floor", "Admin Building"),
                CampusRoom("Accounting Office", "3rd Floor", "Admin Building"),
                CampusRoom("Project Development Office & External Affairs Office", "4th Floor", "Admin Building"),
                CampusRoom("Job Placement Office", "4th Floor", "Admin Building"),
                CampusRoom("Legal Unit Office", "4th Floor", "Admin Building"),
                CampusRoom("Office of the Chief Administrative Officer-Admin", "4th Floor", "Admin Building"),
                CampusRoom("Supply & Property Management Office", "1st Floor", "Office of the University President"),
                CampusRoom("University President's Office", "2nd Floor", "Office of the University President"),
                CampusRoom("University Health Center: General Medical Center & General Nursing Services", "1st Floor", "Student Affairs & Services (SAS)"),
                CampusRoom("University Health Center: Dental Services", "1st Floor", "Student Affairs & Services (SAS)"),
                CampusRoom("Institutional Supreme Student Council Office", "1st Floor", "Student Affairs & Services (SAS)"),
                CampusRoom("VP Academic Affairs Conference Room", "2nd Floor", "Student Affairs & Services (SAS)"),
                CampusRoom("VP Academic Affairs", "2nd Floor", "Student Affairs & Services (SAS)"),
                CampusRoom("Instructional Materials Development & Production Office", "2nd Floor", "Student Affairs & Services (SAS)"),
                CampusRoom("Office of the Director, Student Affairs & Services & Student Internship Program in the Philippines (SIPP)", "2nd Floor", "Student Affairs & Services (SAS)"),
                CampusRoom("Student Publication \"The Courier\"", "3rd Floor", "Student Affairs & Services (SAS)"),
                CampusRoom("Guidance & Testing Center", "3rd Floor", "Student Affairs & Services (SAS)"),
                CampusRoom("Guidance Counselor", "3rd Floor", "Student Affairs & Services (SAS)"),
                CampusRoom("Sports Director's Office", "3rd Floor", "Student Affairs & Services (SAS)"),
                CampusRoom("NWSSU Gym", "4th Floor", "Student Affairs & Services (SAS)")
            )
        ),
        Office(
            id = "management",
            name = "COLLEGE OF MANAGEMENT",
            department = "Business, Management & Hospitality Programs",
            icon = Icons.Filled.BusinessCenter,
            categories = setOf(OfficeCategory.ACADEMIC),
            locationTag = Tag("COM Building (I) & HRM (N, O)", Icons.Filled.BusinessCenter, Tone.PRIMARY),
            highlightTag = Tag("Buildings B, F, H, I, N, O", tone = Tone.SECONDARY),
            address = "Four Storey COM Building (Bldg I), HRM Buildings (N, O), Business Stalls (B)",
            hours = OfficeHours(label = "Mon – Fri, 8:00 AM – 8:00 PM", opensAt = EIGHT_AM, closesAt = EIGHT_PM),
            contactSummary = "management@nwssu.edu.ph • Local 201",
            tagsTitle = "Department Programs & Facilities",
            tags = listOf("Business Administration", "Hospitality Management", "Business Stalls", "Socio Cultural Center"),
            servicesTitle = "Management Department Services:",
            servicesProvided = listOf(
                "Business Administration course consultations & academic advising",
                "Hotel & Restaurant Management (HRM) culinary & hospitality labs",
                "Socio Cultural Center event venue bookings & student stall permits"
            ),
            floor = "College of Management Bldg (I) • Level 1-4",
            wayfindingNote = "Located along Campus Road adjacent to the Socio Cultural Center and University Hotel.",
            head = "Donald M. Patimo, DM",
            headTitle = "Dean, College of Management",
            phoneLabel = "Local 201",
            phoneNumber = "201",
            email = "management@nwssu.edu.ph",
            landmarkNote = "Near Socio Cultural Center and Business Development Center.",
            walkNote = "Quick Walk: ~3 mins from Main Gate",
            landmarks = listOf(
                Tag("Enter Main Gate", Icons.Filled.Explore),
                Tag("Socio Cultural Center", Icons.Filled.East)
            ),
            handledServices = listOf(
                HandledService(
                    "Academic Advising & Subject Enrolment", Icons.Filled.School,
                    "Curriculum evaluation and subject load approvals for Business & HM majors.",
                    listOf(Tag("Dean's Office Bldg I", tone = Tone.PRIMARY))
                ),
                HandledService(
                    "HM Laboratory & Hotel Training", Icons.Filled.Hotel,
                    "Practicum endorsements and HRM laboratory reservations.",
                    listOf(Tag("Bldg N / O", tone = Tone.PRIMARY))
                )
            ),
            requirementsNote = "Bring Student ID and Certificate of Registration (COR).",
            tip = "Business development center desks are open until 4:00 PM.",
            routeLabel = "COM Building",
            routeSteps = listOf(
                Step("Enter Main Gate", "Follow Campus Road heading south"),
                Step("Pass Socio Cultural Center", "Bldg I is on your right"),
                Step("Arrive at COM Building", "Dean's Office is at the Ground Floor")
            ),
            keywords = "college of management business hrm hotel restaurant stalls bldg i n o",
            rooms = listOf(
                CampusRoom("Faculty Room", "1st Floor"),
                CampusRoom("Food Technology Lab", "1st Floor"),
                CampusRoom("COM Research, Extension and SIPP Office", "1st Floor"),
                CampusRoom("COM Student Center", "1st Floor"),
                CampusRoom("COM Advertising Lab", "1st Floor"),
                CampusRoom("Motorpool UMMS Office", "1st Floor"),
                CampusRoom("Bartending Lab Room", "1st Floor"),
                CampusRoom("Food & Beverage Lab Room", "1st Floor"),
                CampusRoom("Cold Kitchen", "1st Floor"),
                CampusRoom("Housekeeping Lab Room", "1st Floor"),
                CampusRoom("Tourism Showroom", "2nd Floor"),
                CampusRoom("CSC-COM Office", "3rd Floor"),
                CampusRoom("Typing Lab", "3rd Floor"),
                CampusRoom("University Hotel & Restaurant", null)
            )
        ),
        Office(
            id = "engineering",
            name = "COLLEGE OF ENGINEERING AND ARCHITECHTURE",
            department = "Engineering, Architecture & Tech Research",
            icon = Icons.Filled.Engineering,
            categories = setOf(OfficeCategory.ACADEMIC),
            locationTag = Tag("Engineering Bldg (L) & Research (E)", Icons.Filled.Engineering, Tone.PRIMARY),
            highlightTag = Tag("Buildings L & E", tone = Tone.NEUTRAL),
            address = "Three CEA Building (Bldg L), Research & Extension Bldg (Bldg E)",
            hours = OfficeHours(label = "Mon – Fri, 8:00 AM – 5:00 PM", opensAt = EIGHT_AM, closesAt = EIGHT_PM),
            contactSummary = "cea@nwssu.edu.ph • Local 202",
            tagsTitle = "Engineering & Architecture Hub",
            tags = listOf("Civil Engineering", "Electrical Engineering", "Architecture Studios", "Research & Extension"),
            servicesTitle = "CEA Department Services:",
            servicesProvided = listOf(
                "Engineering CAD/CAM laboratory access & consultations",
                "Architecture drafting room and design studio reservations",
                "Research & Extension building food court & extension project submissions"
            ),
            floor = "Engineering Bldg (L) • Level 1-3",
            wayfindingNote = "Located near COM Department.",
            head = "Engr. Ignacio G. Tocayon, Jr.",
            headTitle = "Dean, College of Engineering & Architecture",
            phoneLabel = "Local 202",
            phoneNumber = "202",
            email = "cea@nwssu.edu.ph",
            landmarkNote = "Adjacent to Research & Extension Building",
            walkNote = "Quick Walk: ~3 mins from Main Gate",
            landmarks = listOf(
                Tag("Rueda Extension", Icons.Filled.Explore),
                Tag("Research Bldg E", Icons.Filled.East)
            ),
            handledServices = listOf(
                HandledService(
                    "Drafting & Laboratory Access", Icons.Filled.PrecisionManufacturing,
                    "Laboratory clearances and equipment borrowing for engineering projects.",
                    listOf(Tag("Bldg L Lab 2", tone = Tone.PRIMARY))
                )
            ),
            requirementsNote = "Safety gear and Student ID required in testing laboratories.",
            tip = "Food court is located at the Ground Floor of Research Bldg E.",
            routeLabel = "CEA Building",
            routeSteps = listOf(
                Step("Enter the Main Gate", "Right side of the Campus"),
                Step("Find CEA Building", "Engineering and Architecture Building")
            ),
            keywords = "college of engineering and architechture cea civil electrical architecture research bldg l e",
            rooms = listOf(
                CampusRoom("Automotive Tech", "1st Floor"),
                CampusRoom("Garments Tech", "1st Floor"),
                CampusRoom("Mechanical Tech", "1st Floor"),
                CampusRoom("Electronics", "1st Floor"),
                CampusRoom("Practical Arts", "1st Floor"),
                CampusRoom("Microbiology Lab", "1st Floor"),
                CampusRoom("Civil Technology", "1st Floor"),
                CampusRoom("Automotive Building", "1st Floor"),
                CampusRoom("Office of the Directors (General Services and Infrastructure Project Management Office)", "1st Floor"),
                CampusRoom("Faculty Room", "1st Floor"),
                CampusRoom("Office of the College Dean", "1st Floor"),
                CampusRoom("CET Function Room", "1st Floor"),
                CampusRoom("Drafting", "2nd Floor"),
                CampusRoom("UAPSA (United Architects of the Philippines Student Auxiliary)", "2nd Floor"),
                CampusRoom("Electrical Tech Lab", "2nd Floor")
            )
        ),
        Office(
            id = "agriculture",
            name = "COLLEGE OF AGRICULTURE AND TECHNOLOGY",
            department = "Agricultural Sciences & Environmental Tech",
            icon = Icons.Filled.Agriculture,
            categories = setOf(OfficeCategory.ACADEMIC),
            locationTag = Tag("Agri & Tech Building (M)", Icons.Filled.Agriculture, Tone.PRIMARY),
            highlightTag = Tag("Building M", tone = Tone.SECONDARY),
            address = "Two Storey CAT Building (Bldg M)",
            hours = OfficeHours(label = "Mon – Fri, 8:00 AM – 5:00 PM", opensAt = EIGHT_AM, closesAt = EIGHT_PM),
            contactSummary = "cat@nwssu.edu.ph • Local 203",
            tagsTitle = "Agriculture & Farming Tech",
            tags = listOf("Agro-Forestry", "Crop Science", "Soil Testing Lab", "Farming Extension"),
            servicesTitle = "CAT Department Services:",
            servicesProvided = listOf(
                "Agricultural science laboratory research & field trial permits",
                "Soil testing, plant pathology, and crop science consultations",
                "Farmers training extension programs and agri-tech workshops"
            ),
            floor = "College of Agriculture Bldg (M) • Level 1-2",
            wayfindingNote = "Located next to SAS Building",
            head = "Dr. Rosalia L. Briones",
            headTitle = "Dean, College of Agriculture & Technology",
            phoneLabel = "Local 203",
            phoneNumber = "203",
            email = "cat@nwssu.edu.ph",
            landmarkNote = "Located next to SAS Building",
            walkNote = "Quick Walk: ~3 mins from Main Gate",
            landmarks = listOf(Tag("Located next to SAS Building", Icons.Filled.Explore)),
            handledServices = listOf(
                HandledService(
                    "Soil Testing & Crop Consultation", Icons.Filled.Grass,
                    "Soil analysis and crop diagnostics for agriculture enrollees.",
                    listOf(Tag("Bldg M Lab 1", tone = Tone.PRIMARY))
                )
            ),
            requirementsNote = "Bring Student ID and laboratory request form.",
            tip = "Field plots are accessible behind Building M.",
            routeLabel = "Next to SAS Building",
            routeSteps = listOf(
                Step("Find SAS Building", "CAT Building is next to SAS Building"),
                Step("Arrive at CAT Building", "College of Agriculture and Technology")
            ),
            keywords = "college of agriculture and technology cat crop science soil agro-forestry bldg m",
            rooms = listOf(
                CampusRoom("CAT 106 (Agriculture Laboratory)", "1st Floor"),
                CampusRoom("CAT 105 (Environmental Science Lab)", "1st Floor"),
                CampusRoom("CAT 104 (Crop Science Lab 3)", "1st Floor"),
                CampusRoom("CAT 103 (Crop Science Lab 2)", "1st Floor"),
                CampusRoom("CAT 102 (Crop Science Lab 1)", "1st Floor"),
                CampusRoom("Department of Military Science & Tactics (DMST) Office", "1st Floor"),
                CampusRoom("CAT 201", "2nd Floor"),
                CampusRoom("CAT 202", "2nd Floor"),
                CampusRoom("CAT 203", "2nd Floor"),
                CampusRoom("CAT 204", "2nd Floor"),
                CampusRoom("Faculty Room", "2nd Floor"),
                CampusRoom("Dean's Offices", "2nd Floor"),
                CampusRoom("Armory", "2nd Floor")
            )
        ),
        Office(
            id = "computing",
            name = "COLLEGE OF COMPUTING AND INFORMATION SCIENCES",
            department = "Information Technology & Computer Science",
            icon = Icons.Filled.Computer,
            categories = setOf(OfficeCategory.ACADEMIC),
            locationTag = Tag("IT Building (D) & Extension (C)", Icons.Filled.Computer, Tone.PRIMARY),
            highlightTag = Tag("Buildings C & D", tone = Tone.TERTIARY),
            address = "Four Storey CCIS Building",
            hours = OfficeHours(label = "Mon – Fri, 8:00 AM – 8:00 PM", opensAt = EIGHT_AM, closesAt = EIGHT_PM),
            contactSummary = "ccis@nwssu.edu.ph • Local 204",
            tagsTitle = "Computing Studies and Computer Laboratories",
            tags = listOf("BS Info Tech", "BS Com Sci", "BS Info Sys", "BSEMC"),
            servicesTitle = "CCIS Department Services:",
            servicesProvided = listOf(
                "Computer laboratory access, programming environment setup, & Wi-Fi support",
                "IT capstone project defense scheduling & thesis repository access",
                "Campus portal user account password reset & IT technical assistance"
            ),
            floor = "CCIS Building • Ground to 4th Floor",
            wayfindingNote = "Located near the Main Gate",
            head = "Dr. Rodolfo F. Dollado, Jr.",
            headTitle = "Dean, College of Computing & Information Sciences",
            phoneLabel = "Local 204",
            phoneNumber = "204",
            email = "ccis@nwssu.edu.ph",
            landmarkNote = "Near Main Gate",
            walkNote = "Quick 1-minute walk from the Main Gate",
            landmarks = listOf(Tag("Main Gate", Icons.Filled.Explore), Tag(" ", Icons.Filled.East)),
            handledServices = listOf(
                HandledService(
                    "IT Account & Lab Pass", Icons.Filled.Key,
                    "Student portal password resets and computer laboratory reservations.",
                    listOf(Tag("Bldg D Room 201", tone = Tone.PRIMARY))
                )
            ),
            requirementsNote = "Present valid Student ID for computer lab entry.",
            tip = "Open lab hours: Mon - Fri, 7:00 AM - 9:00 PM.",
            routeLabel = "Main Gate",
            routeSteps = listOf(
                Step("Enter via Main Gate", "Pass by Registrar Office"),
                Step("Quick walk around the left side", "Four Storey CCIS Building")
            ),
            keywords = "college of computing and information sciences ccis it computer science bldg c d portal wifi",
            rooms = listOf(
                CampusRoom("Management Information System Office", "1st Floor"),
                CampusRoom("CCIS Faculty Office", "1st Floor"),
                CampusRoom("CCIS Dean's Office", "1st Floor"),
                CampusRoom("Conference Room", "1st Floor"),
                CampusRoom("Parking Lot", "1st Floor"),
                CampusRoom("Multimedia Room", "2nd Floor"),
                CampusRoom("Digital Animation Laboratory", "2nd Floor"),
                CampusRoom("Computer Laboratory 3", "2nd Floor"),
                CampusRoom("Computer Laboratory 2", "2nd Floor"),
                CampusRoom("Computer Laboratory 1", "2nd Floor"),
                CampusRoom("PATHFit Office", "3rd Floor"),
                CampusRoom("CCIS-CSC Office", "3rd Floor"),
                CampusRoom("NWSSU Multi-Purpose Cooperative Office", "4th Floor")
            )
        ),
        Office(
            id = "education",
            name = "COLLEGE OF EDUCATION",
            department = "Teacher Education & Pedagogy Programs",
            icon = Icons.Filled.School,
            categories = setOf(OfficeCategory.ACADEMIC),
            locationTag = Tag("COED Building (A)", Icons.Filled.School, Tone.PRIMARY),
            highlightTag = Tag("Building A", tone = Tone.NEUTRAL),
            address = "Four Storey COED Building (Bldg A)",
            hours = OfficeHours(label = "Mon – Fri, 8:00 AM – 8:00 PM", opensAt = EIGHT_AM, closesAt = EIGHT_PM),
            contactSummary = "coed@nwssu.edu.ph • Local 205",
            tagsTitle = "Teacher Training & Pedagogy",
            tags = listOf("Elementary Education", "Secondary Education", "Student Teaching", "Demonstration Room"),
            servicesTitle = "CoEd Department Services:",
            servicesProvided = listOf(
                "Student teaching & internship deployment endorsements",
                "Teacher Education curriculum evaluation & subject adding",
                "Demonstration teaching laboratory and audio-visual room bookings"
            ),
            floor = "Teacher Education Building (A) • Level 1-4",
            wayfindingNote = "Located near CCIS Building and CCJS Building",
            head = "Dr. Maria Lucil Hibaya-Dollado",
            headTitle = "Dean, College of Education",
            phoneLabel = "Local 205",
            phoneNumber = "205",
            email = "coed@nwssu.edu.ph",
            landmarkNote = "Directly accessible from Main Gate.",
            walkNote = "Quick Walk: ~2 mins from Main Gate",
            landmarks = listOf(Tag("Main Gate", Icons.Filled.Explore)),
            handledServices = listOf(
                HandledService(
                    "Student Teaching Endorsement", Icons.Filled.Badge,
                    "Practicum clearance and off-campus deployment permits.",
                    listOf(Tag("Dean's Office Bldg A", tone = Tone.PRIMARY))
                )
            ),
            requirementsNote = "Bring Student ID and clearance checklist.",
            tip = "Demonstration room bookings require 3 days advance notice.",
            routeLabel = "COED Building",
            routeSteps = listOf(
                Step("Enter Main Gate", "Walk pass by CCIS Building"),
                Step("Arrive at COED Building", "Four Storey COED Building")
            ),
            keywords = "college of education teacher education coed bldg a internship teaching"
        ),
        Office(
            id = "criminal_justice",
            name = "COLLEGE OF CRIMINAL JUSTICE AND SCIENCES",
            department = "Criminology, Forensics & Public Safety",
            icon = Icons.Filled.Gavel,
            categories = setOf(OfficeCategory.ACADEMIC, OfficeCategory.HEALTH_SAFETY),
            locationTag = Tag("CCJS Building (W)", Icons.Filled.Gavel, Tone.PRIMARY),
            highlightTag = Tag("Buildings W & X", tone = Tone.SECONDARY),
            address = "Four Storey CCJS Building (Bldg W)",
            hours = OfficeHours(label = "Mon – Fri, 8:00 AM – 8:00 PM", opensAt = EIGHT_AM, closesAt = EIGHT_PM),
            contactSummary = "ccjs@nwssu.edu.ph • Local 206",
            tagsTitle = "Criminology & Public Safety",
            tags = listOf("BS Criminology", "Forensic Lab", "Fingerprint Lab", "Tactical Formation"),
            servicesTitle = "CCJS Department Services:",
            servicesProvided = listOf(
                "Criminology laboratory clearance & fingerprinting technique practice",
                "Tactical formation and drill inspection coordination",
                "Crime scene investigation (CSI) simulation laboratory bookings"
            ),
            floor = "CCJS Building (W) • Ground to 4th Floor",
            wayfindingNote = "Located near COED and CCIS Building",
            head = "Dr. Armando A. Alviola",
            headTitle = "Dean, CCJS",
            phoneLabel = "Local 206",
            phoneNumber = "206",
            email = "ccjs@nwssu.edu.ph",
            landmarkNote = "Across COED Building",
            walkNote = "Quick Walk: ~3 mins from Main Gate",
            landmarks = listOf(Tag("Umbria Street Gate", Icons.Filled.Explore)),
            handledServices = listOf(
                HandledService(
                    "Criminology Lab Clearance", Icons.Filled.Fingerprint,
                    "Forensic lab equipment and fingerprint kit clearances.",
                    listOf(Tag("Bldg W", tone = Tone.PRIMARY))
                )
            ),
            requirementsNote = "Standard CCJS uniform required during lab sessions.",
            tip = "Tactical formation drills occur at the grandstand area.",
            routeLabel = "CCJS Area",
            routeSteps = listOf(
                Step("Enter via Main Gate", "Walk along CCIS and COED Department"),
                Step("Arrive at CCJS Building", "Dean's office on Ground Floor")
            ),
            keywords = "college of criminal justice and sciences ccjs criminology forensic bldg w x",
            rooms = listOf(
                CampusRoom("CCJS Faculty Room (College Dean)", "1st Floor"),
                CampusRoom("Criminology Laboratory", "2nd Floor"),
                CampusRoom("Acad 03", "2nd Floor"),
                CampusRoom("Acad 02 (Dev Com Lab)", "2nd Floor"),
                CampusRoom("Acad 01", "2nd Floor"),
                CampusRoom("Acad 301", "3rd Floor"),
                CampusRoom("Acad 302", "3rd Floor"),
                CampusRoom("Acad 303", "3rd Floor"),
                CampusRoom("Acad 304", "3rd Floor"),
                CampusRoom("Acad 305", "3rd Floor"),
                CampusRoom("Rooftop", "4th Floor")
            )
        ),
        Office(
            id = "nursing",
            name = "COLLEGE OF NURSING",
            department = "Nursing & Health Care Education",
            icon = Icons.Filled.LocalHospital,
            categories = setOf(OfficeCategory.ACADEMIC, OfficeCategory.HEALTH_SAFETY),
            locationTag = Tag("College of Nursing Bldg (V)", Icons.Filled.LocalHospital, Tone.SECONDARY),
            highlightTag = Tag("Building V", tone = Tone.ERROR),
            address = "Three Story CON Building, Above Registrar Office",
            hours = OfficeHours(label = "Mon – Fri, 8:00 AM – 8:00 PM", opensAt = EIGHT_AM, closesAt = EIGHT_PM),
            contactSummary = "nursing@nwssu.edu.ph • Local 207",
            tagsTitle = "Nursing & Clinical Training",
            tags = listOf("BS Nursing", "Nursing Skills Lab", "Clinical Duty Pass", "Health Triage"),
            servicesTitle = "Nursing Department Services:",
            servicesProvided = listOf(
                "Clinical duty pass endorsements and hospital affiliation scheduling",
                "Nursing virtual simulation and skills laboratory equipment borrowing",
                "Health assessment and medical triage training sessions"
            ),
            floor = "College of Nursing Bldg (V) • Level 1-3",
            wayfindingNote = "Located above Registrar Office and next to CCIS Building",
            head = "Dr. Bianca Genel B. Bedio",
            headTitle = "Dean, College of Nursing",
            phoneLabel = "Local 207",
            phoneNumber = "207",
            email = "nursing@nwssu.edu.ph",
            landmarkNote = "Above Registrar Office, Next to CCIS Building",
            walkNote = "Quick Walk: ~1 mins from Main Gate",
            landmarks = listOf(Tag("Umbria Street", Icons.Filled.Explore)),
            handledServices = listOf(
                HandledService(
                    "Clinical Duty Endorsement", Icons.Filled.MedicalServices,
                    "Hospital duty pass and affiliation clearances for nursing students.",
                    listOf(Tag("Bldg V Room 201", tone = Tone.PRIMARY))
                )
            ),
            requirementsNote = "Complete health clearance and Student ID required.",
            tip = "Skills laboratory requires white clinical uniform.",
            routeLabel = "CON Building",
            routeSteps = listOf(
                Step("Enter Main Gate", "Pass by Registrar Office"),
                Step("Arrive at CON Building", "College of Nursing")
            ),
            keywords = "college of nursing nursing health clinical duty bldg v hospital"
        ),
        Office(
            id = "graduate_school",
            name = "GRADUATE SCHOOL",
            department = "Postgraduate & Advanced Academic Studies",
            icon = Icons.Filled.Psychology,
            categories = setOf(OfficeCategory.ACADEMIC),
            locationTag = Tag("Graduate School Building (S)", Icons.Filled.Psychology, Tone.PRIMARY),
            highlightTag = Tag("Building S", tone = Tone.NEUTRAL),
            address = "COED Ground Floor",
            hours = OfficeHours(label = "Mon – Sat, 8:00 AM – 8:00 PM", opensAt = EIGHT_AM, closesAt = EIGHT_PM),
            contactSummary = "gradschool@nwssu.edu.ph • Local 208",
            tagsTitle = "Postgraduate Research & Studies",
            tags = listOf("Masteral Programs", "Doctoral Studies", "Thesis Defense", "Comprehensive Exam"),
            servicesTitle = "Graduate School Services:",
            servicesProvided = listOf(
                "Comprehensive examination application and schedule validation",
                "Masteral thesis & doctoral dissertation defense panel scheduling",
                "Postgraduate admissions, transcript evaluation, & research publication support"
            ),
            floor = "Graduate School Building (S) • Ground Floor",
            wayfindingNote = "Located on the ground floor of COED building",
            head = "Dr. Nancy Getalado-Lanuza",
            headTitle = "Dean, Graduate School",
            phoneLabel = "Local 208",
            phoneNumber = "208",
            email = "gradschool@nwssu.edu.ph",
            landmarkNote = "Ground Floor, COED Building",
            walkNote = "Quick Walk: ~3 mins from Main Gate",
            landmarks = listOf(Tag("Main Gate", Icons.Filled.Explore)),
            handledServices = listOf(
                HandledService(
                    "Comprehensive Exam & Defense", Icons.Filled.AutoStories,
                    "Comprehensive exam registration and thesis defense scheduling.",
                    listOf(Tag("Dean's Office Bldg S", tone = Tone.PRIMARY))
                )
            ),
            requirementsNote = "Bring Official Receipt for exam/defense fees.",
            tip = "Graduate office is open on Saturdays for weekend enrollees.",
            routeLabel = "Graduate School Area",
            routeSteps = listOf(
                Step("Enter Main Gate", "Pass by CCIS Building"),
                Step("Arrive at COED Ground floor", "Graduate School Building")
            ),
            keywords = "graduate school masteral doctoral thesis bldg s comprehensive exam"
        ),
        Office(
            id = "nstp",
            name = "NATIONAL SERVICE TRAINING PROGRAM",
            department = "ROTC, CWTS & LTS Community Training",
            icon = Icons.Filled.MilitaryTech,
            categories = setOf(OfficeCategory.STUDENT_AFFAIRS),
            locationTag = Tag("NSTP Area (Y)", Icons.Filled.MilitaryTech, Tone.PRIMARY),
            highlightTag = Tag("Socio Cultural Center", tone = Tone.SECONDARY),
            address = "Socio Cultural Center",
            hours = OfficeHours(label = "Mon – Fri, 8:00 AM – 12:00 PM", opensAt = EIGHT_AM, closesAt = TWELVE_PM),
            contactSummary = "nstp@nwssu.edu.ph • Local 209",
            tagsTitle = "Civic & Military Training",
            tags = listOf("ROTC Unit", "CWTS Community Service", "LTS Literacy Training", "Civic Welfare"),
            servicesTitle = "NSTP Office Services:",
            servicesProvided = listOf(
                "NSTP serial number verification & graduation clearance issuance",
                "CWTS & LTS community outreach project proposal endorsements",
                "ROTC battalion training formation and attendance records"
            ),
            floor = "Socio Cultural Center • Ground Floor",
            wayfindingNote = "Located at Socio Cultural Center",
            head = "Engr. Ryan Emil Zosa",
            headTitle = "Director, NSTP",
            phoneLabel = "Local 209",
            phoneNumber = "209",
            email = "nstp@nwssu.edu.ph",
            landmarkNote = "Located at Socio Cultural Center",
            walkNote = "Quick Walk: ~1 min from Main Gate",
            landmarks = listOf(Tag("Right side of the Campus", Icons.Filled.Explore)),
            handledServices = listOf(
                HandledService(
                    "NSTP Serial Number Clearance", Icons.Filled.MilitaryTech,
                    "Verification of NSTP component completion for graduation.",
                    listOf(Tag("Bldg Y Window 1", tone = Tone.PRIMARY))
                )
            ),
            requirementsNote = "Bring Student ID and NSTP completion slip.",
            tip = "ROTC formations take place on the Athletic Field on Saturdays/Sundays.",
            routeLabel = "NSTP Area",
            routeSteps = listOf(
                Step("Walk via Main Gate", "Towards Socio Cultural Center"),
                Step("Arrive at Socio Cultural Center", "NSTP Area")
            ),
            keywords = "national service training program nstp rotc cwts lts bldg y serial number"
        ),
        Office(
            id = "mini_park",
            name = "MINI PARK/LANDSCAPE",
            department = "Campus Greenery, Flagpole & Landmark Plaza",
            icon = Icons.Filled.Park,
            categories = setOf(OfficeCategory.FACILITIES),
            locationTag = Tag("Central Quadrangle & Flagpole", Icons.Filled.Park, Tone.SECONDARY),
            highlightTag = Tag("Flagpole & Landmark", tone = Tone.NEUTRAL),
            address = "Mini Park, Campus Flagpole & NwSSU Landmark Area",
            hours = OfficeHours(label = "Open 24/7 for Student Study & Assembly"),
            contactSummary = " ",
            tagsTitle = "Campus Park & Landmark Features",
            tags = listOf("Flag Ceremony Square", "Student Study Park", "NwSSU Landmark", "Greenery Zone"),
            servicesTitle = "Mini Park Facilities:",
            servicesProvided = listOf(
                "Open-air shaded student study benches & Wi-Fi coverage",
                "Weekly university flag raising assembly square",
                "Campus photo spot and green landscape recreation area"
            ),
            floor = "Central Quadrangle • Ground Park",
            wayfindingNote = "Located at the central hub of campus between the Athletic Field oval and Building E/G.",
            head = " ",
            headTitle = " ",
            phoneLabel = " ",
            phoneNumber = " ",
            email = " ",
            landmarkNote = "In front of the main Athletic Oval and Flagpole.",
            walkNote = "Quick Walk: ~2 mins from Main Gate",
            landmarks = listOf(Tag("Campus Flagpole", Icons.Filled.Explore)),
            handledServices = listOf(
                HandledService(
                    "Grounds & Park Reservation", Icons.Filled.Park,
                    "Permits for outdoor student gatherings and photo shoots.",
                    listOf(Tag("Grounds Desk", tone = Tone.PRIMARY))
                )
            ),
            requirementsNote = "Keep campus grounds clean. Dispose garbage in designated bins.",
            tip = "Campus Wi-Fi speed is strongest near the central flagpole benches.",
            routeLabel = "Central Quadrangle",
            routeSteps = listOf(
                Step("Walk straight from Main Gate", "Pass Socio Cultural Center"),
                Step("Arrive at Mini Park & Flagpole", "Central green plaza")
            ),
            keywords = "mini park landscape flagpole nwssu landmark park greenery outdoor study"
        ),
        Office(
            id = "athletics",
            name = "ATHLETICS AND RECREATIONAL AREA",
            department = "Sports, Physical Education & Gymnasium",
            icon = Icons.Filled.SportsSoccer,
            categories = setOf(OfficeCategory.FACILITIES, OfficeCategory.STUDENT_AFFAIRS),
            locationTag = Tag("Athletic Field & Courts", Icons.Filled.SportsSoccer, Tone.PRIMARY),
            highlightTag = Tag("Field, Oval & Grandstand (T)", tone = Tone.TERTIARY),
            address = "Athletic Field, Volleyball Courts, Sepak Takraw Court, Proposed Grandstand (Bldg T)",
            hours = OfficeHours(label = "Mon – Sun, 6:00 AM – 8:00 PM"),
            contactSummary = "sports@nwssu.edu.ph • Local 112",
            tagsTitle = "Sports & Recreation Facilities",
            tags = listOf("Athletic Oval", "Volleyball Courts", "Sepak Takraw", "Proposed Grandstand"),
            servicesTitle = "Athletics Department Services:",
            servicesProvided = listOf(
                "Athletic field and court reservations for intramurals & varsity training",
                "Physical Education (PE) class venue coordination and equipment borrowing",
                "University athletic competition hosting and sports equipment pass"
            ),
            floor = "Athletic Complex • Ground Field",
            wayfindingNote = "Around the large central green oval",
            head = " ",
            headTitle = " ",
            phoneLabel = " ",
            phoneNumber = " ",
            email = "sports@nwssu.edu.ph",
            landmarkNote = "The prominent green track and field oval at the center of the campus map.",
            walkNote = "Quick Walk: ~2 mins from Main Gate",
            landmarks = listOf(Tag("Athletic Field Oval", Icons.Filled.Explore)),
            handledServices = listOf(
                HandledService(
                    "Sports Field & Court Reservation", Icons.Filled.SportsBasketball,
                    "Court reservation for student organizations and varsity practices.",
                    listOf(Tag("Grandstand Office T", tone = Tone.PRIMARY))
                )
            ),
            requirementsNote = "Proper athletic footwear required on courts and running track.",
            tip = "Jogging track is open to students and faculty early morning (6:00 AM - 8:00 AM).",
            routeLabel = "Central Campus • Athletic Complex",
            routeSteps = listOf(
                Step("Enter Main Gate", "Head towards central field"),
                Step("Arrive at Athletic Oval & Courts", "Volleyball & Sepak Takraw courts on east side")
            ),
            keywords = "athletics and recreational area athletic field oval grandstand volleyball sepak takraw sports PE"
        ),
        Office(
            id = "business_development",
            name = "BUSINESS DEVELOPMENT CENTER",
            department = "Business Development & Affairs",
            icon = Icons.Filled.Store,
            categories = setOf(OfficeCategory.ADMINISTRATIVE),
            locationTag = Tag("Business Development Center", Icons.Filled.Store, Tone.PRIMARY),
            highlightTag = Tag("BDC Building", tone = Tone.NEUTRAL),
            address = "Business Development Center",
            hours = OfficeHours(label = "Mon – Fri, 8:00 AM – 5:00 PM", opensAt = EIGHT_AM, closesAt = FIVE_PM),
            contactSummary = " ",
            tagsTitle = "Business Desks & Services",
            tags = listOf("Business Affairs"),
            servicesTitle = "Business Development Services:",
            servicesProvided = listOf(
                "Business affairs coordination"
            ),
            floor = "Ground Floor",
            wayfindingNote = "At the back of the University Library",
            head = " ",
            headTitle = " ",
            phoneLabel = " ",
            phoneNumber = " ",
            email = " ",
            landmarkNote = "In front of COM Building",
            walkNote = " ",
            landmarks = emptyList(),
            handledServices = emptyList(),
            requirementsNote = " ",
            tip = "Test Booklet, ID Sling, PATHFit Uniform, University Uniform, and more",
            routeLabel = "In front of COM Building",
            routeSteps = emptyList(),
            keywords = "business development center affairs",
            rooms = listOf(
                CampusRoom("ASBAO", "Ground Floor")
            )
        )
    )

    val services: List<CampusService> = listOf(
        CampusService(
            id = "id-replacement",
            title = "Student ID Replacement",
            subtitle = "Lost or Damaged Card Services",
            icon = Icons.Filled.Badge,
            category = ServiceCategory.ID_CLEARANCE,
            durationTag = Tag("3–5 Days", Icons.Filled.Schedule),
            officeId = "administration",
            officeName = "Internet Laboratory",
            officeIcon = Icons.Filled.Domain,
            locationNote = "Internet Laboratory",
            fee = "₱50.00",
            requirements = listOf(
                Requirement("affidavit", "Affidavit of Loss (Notarized original)"),
                Requirement("photo", "1 × 1 Studio ID Photo (Plain white backdrop)"),
                Requirement("receipt", "Official Receipt from Cashier (Fee: ₱50.00)")
            ),
            steps = listOf(
                Step("Secure Request Form", "Fill out ID replacement request"),
                Step("Pay Replacement Fee", "Proceed to University Cashier, pay ₱50, and keep receipt.", officeId = "administration"),
                Step("Biometrics & Photo Capture", " ")
            ),
            quickLabel = "Internet Laboratory",
            quickBadge = Tag("1-2 Days"),
            keywords = "student id replacement lost damaged administration affidavit card rfid"
        ),
        CampusService(
            id = "tor",
            title = "Official Transcript (TOR)",
            subtitle = "Academic Credentials & Certifications",
            icon = Icons.Filled.Description,
            category = ServiceCategory.ACADEMIC,
            durationTag = Tag("7–10 Days", Icons.Filled.Schedule),
            officeId = "administration",
            officeName = "ADMINISTRATION (Registrar)",
            officeIcon = Icons.Filled.School,
            locationNote = "Registrar Office",
            fee = "₱100",
            requirements = listOf(
                Requirement("clearance", "Duly accomplished University Clearance slip"),
                Requirement("id", "Valid Student ID or Government Issued ID"),
                Requirement("stamps", "2 Documentary Revenue Stamps (BIR standard)")
            ),
            steps = listOf(
                Step("Submit Window Request", "Present requirements at Registrar Counter for assessment."),
                Step("Records Verification", "Office processes clearance validation and grades audit."),
                Step("Pick-up on Scheduled Date", "Claim sealed envelope using original claim stub and valid ID.")
            ),
            quickLabel = "Administration • Registrar Counter",
            quickBadge = Tag("Online Track", tone = Tone.SECONDARY),
            keywords = "official transcript of records tor administration registrar grades evaluation credentials"
        ),
        CampusService(
            id = "medical-clearance",
            title = "Annual Medical Clearance",
            subtitle = "Mandatory Enrollment Clearance",
            icon = Icons.Filled.MedicalServices,
            category = ServiceCategory.HEALTH,
            durationTag = Tag("Same Day", Icons.Filled.Bolt, Tone.SECONDARY),
            officeId = "administration",
            officeName = "University Health Center Gen. Medical Center & Gen. Nursing Services",
            officeIcon = Icons.Filled.LocalHospital,
            locationNote = "SAS Building",
            fee = "Free",
            requirements = listOf(
                Requirement("xray", "Chest X-Ray Result & Film (Within 6 months)"),
                Requirement("cbc", "Complete Blood Count (CBC) laboratory report"),
                Requirement("vax", "Updated Vaccination Card / Booster Record")
            ),
            steps = listOf(
                Step("Submit Labs at Triage", "Queue at Medical Station for vital signs and document verification."),
                Step("General Physical Examination", "Consultation with Physician in Consultation Room."),
                Step("Receive Stamped Clearance Slip", "Claim signed medical slip uploaded directly to student portal.")
            ),
            quickLabel = "SAS Building",
            quickBadge = Tag("Walk-in"),
            keywords = "medical dental clearance clinic health x-ray cbc vaccination doctor hospital certificate nursing"
        ),
        CampusService(
            id = "graduation-clearance",
            title = "Graduation University Clearance",
            subtitle = "Senior Exit Sign-off & Diploma Eligibility",
            icon = Icons.Filled.Verified,
            category = ServiceCategory.ID_CLEARANCE,
            durationTag = Tag("Multi-Office", Icons.Filled.Hub, Tone.PRIMARY),
            officeId = "administration",
            officeName = "ADMINISTRATION",
            officeIcon = Icons.Filled.FolderShared,
            locationNote = "Registrar Office",
            fee = "Graduation fee",
            involvedOffices = listOf(
                Tag("Library", Icons.Filled.LocalLibrary),
                Tag("Administration", Icons.Filled.Payments),
                Tag("Department Dean", Icons.Filled.School)
            ),
            clearanceRoute = listOf(
                Step("University Library", "Return all borrowed books & settle overdue fines."),
                Step("College Dean", "Submit bounded thesis copies & laboratory release."),
                Step("Cashier & Finance", "Zero-balance ledger verification & graduation fee.", officeId = "administration"),
                Step("Final Registrar Stamping", "Submit complete routing slip for graduation roster inclusion.", officeId = "administration")
            ),
            quickLabel = "Administration • Library • Accounting",
            quickBadge = Tag("Multi-Office", tone = Tone.PRIMARY),
            keywords = "graduation clearance administration library diploma exit form routing slip"
        ),
        CampusService(
            id = "adding-subjects",
            title = "Enrollment / Course Adding",
            subtitle = "Adding, Dropping & Shifting of Subjects",
            icon = Icons.Filled.PostAdd,
            category = ServiceCategory.ACADEMIC,
            durationTag = Tag("Priority", Icons.Filled.Bolt, Tone.TERTIARY),
            officeId = "administration",
            officeName = "Registrar Office",
            officeIcon = Icons.Filled.School,
            locationNote = "Registrar Office",
            fee = "₱30 / Subject",
            requirements = listOf(
                Requirement("form", "Accomplished Adding/Dropping Form"),
                Requirement("approval", "Dean's signature and adviser approval"),
                Requirement("cor", "Certificate of Registration (current term)")
            ),
            steps = listOf(
                Step("Get Adviser Approval", "Have your adviser sign the subject load form."),
                Step("Secure Dean's Signature", "Submit the signed form at your College Dean's office."),
                Step("Submit at Registrar", "Receive your updated Certificate of Registration.")
            ),
            quickLabel = "Registrar Office",
            quickBadge = Tag("Priority", tone = Tone.TERTIARY),
            keywords = "enrollment adding dropping shifting subjects course load admission registration education"
        ),
        CampusService(
            id = "tuition-payment",
            title = "Tuition Payment & Promissory Note",
            subtitle = "Student Account Settlement",
            icon = Icons.Filled.Payments,
            category = ServiceCategory.FINANCIAL,
            durationTag = Tag("Same Day", Icons.Filled.Bolt, Tone.SECONDARY),
            officeId = "administration",
            officeName = "Cashier Office",
            officeIcon = Icons.Filled.Payments,
            locationNote = "Cashier Office, Ground Floor",
            fee = "Per assessment",
            requirements = listOf(
                Requirement("assessment", "Assessment Form / Statement of Account"),
                Requirement("id", "Valid Student ID"),
                Requirement("promissory", "Signed Promissory Note (for installment)")
            ),
            steps = listOf(
                Step("Get a Queue Number", " "),
                Step("Pay at Cashier Windows", "Cash payment"),
                Step("Keep Official Receipt", "Receipts are required for exam permits and clearance.")
            ),
            quickLabel = "Administration • Cashier Windows",
            quickBadge = Tag("Same Day", tone = Tone.SECONDARY),
            keywords = "tuition payment promissory note cashier finance fees installment receipt administration"
        )
    )

    /** The four services shown under "Frequently Searched" on the dashboard. */
    val frequentServiceIds = listOf("id-replacement", "tor", "medical-clearance", "adding-subjects")

    val forms: List<CampusForm> = listOf(
        CampusForm(
            code = "REG-01",
            title = "TOR Application Form",
            description = "Official student request document for undergraduate, graduate, and certified true copies.",
            officeId = "administration",
            availability = "Physical copies available at Registrar Counter",
            fee = "Free / On Desk",
            sizeKb = 124,
            sampleGuide = listOf(
                "Write your full name exactly as it appears in your birth certificate.",
                "Indicate the number of copies and the purpose.",
                "Attach two documentary stamps on the upper-right box.",
                "Sign above your printed name and submit at Counter."
            ),
            keywords = "transcript tor records administration registrar application"
        ),
        CampusForm(
            code = "OSA-04",
            title = "ID Replacement Request Form",
            description = "Request form for lost or damaged campus RFID cards.",
            officeId = "administration",
            availability = "Available at Internet Laboratory",
            fee = "Free / On Desk",
            sizeKb = 98,
            sampleGuide = listOf(
                "Fill in your student number and college.",
                "Tick the reason for replacement (lost / damaged / name change).",
                "Attach the notarized Affidavit of Loss if lost.",
                "Submit with your Cashier receipt at Internet Laboratory."
            ),
            keywords = "student id replacement card lost administration sas"
        ),
        CampusForm(
            code = "REG-05",
            title = "Adding / Dropping Form",
            description = "Subject load adjustment form requiring adviser and Dean signatures.",
            officeId = "administration",
            availability = "Available at Registrar Office",
            fee = "Free / On Desk",
            sizeKb = 110,
            sampleGuide = listOf(
                "List subject codes to add on the left column and to drop on the right column.",
                "Have your adviser sign the approval box.",
                "Secure the Dean's signature before submission.",
                "Submit at Registrar."
            ),
            keywords = "adding dropping subjects enrollment registrar course education"
        ),
        CampusForm(
            code = "UHS-02",
            title = "Health Certificate Request",
            description = "Request form for medical clearance and health certificates.",
            officeId = "administration",
            availability = "Available at University Health Center Gen. Medical Center & Gen. Nursing Services",
            fee = "Free / On Desk",
            sizeKb = 86,
            sampleGuide = listOf(
                "Fill in personal details and emergency contact.",
                "List current medications and allergies.",
                "Attach your laboratory results.",
                "Submit at the Triage Station."
            ),
            keywords = "health certificate medical clearance clinic"
        ),
        CampusForm(
            code = "GRAD-01",
            title = "Graduation Clearance Form",
            description = "Routing slip signed by the Library, Dean, Cashier, and Registrar.",
            officeId = "administration",
            availability = "Available at Registrar Counter",
            fee = "Free / On Desk",
            sizeKb = 132,
            sampleGuide = listOf(
                "Follow the clearance order printed on the slip.",
                "Each office signs and stamps its own box.",
                "Do not skip an office — the Registrar checks the sequence.",
                "Submit the complete slip at Registrar Counter."
            ),
            keywords = "graduation clearance form routing slip diploma administration"
        )
    )

    val hotlines: List<Hotline> = listOf(
        Hotline(
            id = "drrm",
            name = "University Disaster Risk Reduction Management",
            badge = null,
            location = HotlineGroup.NWSSU.label,
            numbers = listOf("09268331316").distinct(),
            icon = Icons.Filled.Warning,
            actionIcon = Icons.Filled.Call,
            actionLabel = "Call Hotline",
            tone = Tone.ERROR,
            keywords = "disaster risk reduction management drrm nwssu emergency",
            group = HotlineGroup.NWSSU
        ),
        Hotline(
            id = "health_center",
            name = "University Health Center",
            badge = null,
            location = HotlineGroup.NWSSU.label,
            numbers = listOf("09176348096").distinct(),
            icon = Icons.Filled.LocalHospital,
            actionIcon = Icons.Filled.Call,
            actionLabel = "Call Hotline",
            tone = Tone.SECONDARY,
            keywords = "health center medical clinic nwssu emergency",
            group = HotlineGroup.NWSSU
        ),
        Hotline(
            id = "security",
            name = "Security Guard",
            badge = null,
            location = HotlineGroup.NWSSU.label,
            numbers = listOf("09154209350").distinct(),
            icon = Icons.Filled.LocalPolice,
            actionIcon = Icons.Filled.Call,
            actionLabel = "Call Hotline",
            tone = Tone.ERROR,
            keywords = "security guard campus patrol sos nwssu emergency",
            group = HotlineGroup.NWSSU
        ),
        Hotline(
            id = "cdrrmo",
            name = "CDRRMO",
            badge = null,
            location = HotlineGroup.CALBAYOG_CITY.label,
            numbers = listOf("09559758304", "09278134896", "09171558457").distinct(),
            icon = Icons.Filled.Security,
            actionIcon = Icons.Filled.Call,
            actionLabel = "Call Hotline",
            tone = Tone.ERROR,
            keywords = "cdrrmo disaster risk reduction calbayog city emergency",
            group = HotlineGroup.CALBAYOG_CITY
        ),
        Hotline(
            id = "bhert",
            name = "BHERT",
            badge = null,
            location = HotlineGroup.CALBAYOG_CITY.label,
            numbers = listOf("09155622752").distinct(),
            icon = Icons.Filled.HealthAndSafety,
            actionIcon = Icons.Filled.Call,
            actionLabel = "Call Hotline",
            tone = Tone.SECONDARY,
            keywords = "bhert health emergency calbayog city",
            group = HotlineGroup.CALBAYOG_CITY
        ),
        Hotline(
            id = "city_health",
            name = "City Health",
            badge = null,
            location = HotlineGroup.CALBAYOG_CITY.label,
            numbers = listOf("2091267").distinct(),
            icon = Icons.Filled.LocalHospital,
            actionIcon = Icons.Filled.Call,
            actionLabel = "Call Hotline",
            tone = Tone.SECONDARY,
            keywords = "city health hospital medical calbayog",
            group = HotlineGroup.CALBAYOG_CITY
        ),
        Hotline(
            id = "opcen",
            name = "OPCEN",
            badge = null,
            location = HotlineGroup.CALBAYOG_CITY.label,
            numbers = listOf("09155622753", "09455329047").distinct(),
            icon = Icons.Filled.SupportAgent,
            actionIcon = Icons.Filled.Call,
            actionLabel = "Call Hotline",
            tone = Tone.PRIMARY,
            keywords = "opcen operations center calbayog city emergency",
            group = HotlineGroup.CALBAYOG_CITY
        ),
        Hotline(
            id = "fire_station",
            name = "Fire Station",
            badge = null,
            location = HotlineGroup.CALBAYOG_CITY.label,
            numbers = listOf("376", "2096064", "09271279488").distinct(),
            icon = Icons.Filled.LocalFireDepartment,
            actionIcon = Icons.Filled.Call,
            actionLabel = "Call Hotline",
            tone = Tone.ERROR,
            keywords = "fire station emergency calbayog city",
            group = HotlineGroup.CALBAYOG_CITY
        ),
        Hotline(
            id = "calbayog_pnp",
            name = "Calbayog PNP",
            badge = null,
            location = HotlineGroup.CALBAYOG_CITY.label,
            numbers = listOf("09054254511").distinct(),
            icon = Icons.Filled.LocalPolice,
            actionIcon = Icons.Filled.Call,
            actionLabel = "Call Hotline",
            tone = Tone.ERROR,
            keywords = "calbayog pnp police station emergency",
            group = HotlineGroup.CALBAYOG_CITY
        ),
        Hotline(
            id = "calbayog_district_hospital",
            name = "Calbayog District Hospital",
            badge = null,
            location = HotlineGroup.CALBAYOG_CITY.label,
            numbers = listOf("2091566").distinct(),
            icon = Icons.Filled.LocalHospital,
            actionIcon = Icons.Filled.Call,
            actionLabel = "Call Hotline",
            tone = Tone.SECONDARY,
            keywords = "calbayog district hospital medical emergency",
            group = HotlineGroup.CALBAYOG_CITY
        ),
        Hotline(
            id = "st_camillus_hospital",
            name = "St. Camillus Hospital",
            badge = null,
            location = HotlineGroup.CALBAYOG_CITY.label,
            numbers = listOf("2099050", "09275628995").distinct(),
            icon = Icons.Filled.LocalHospital,
            actionIcon = Icons.Filled.Call,
            actionLabel = "Call Hotline",
            tone = Tone.SECONDARY,
            keywords = "st camillus hospital medical emergency calbayog",
            group = HotlineGroup.CALBAYOG_CITY
        ),
        Hotline(
            id = "adventist_hospital",
            name = "Adventist Hospital",
            badge = null,
            location = HotlineGroup.CALBAYOG_CITY.label,
            numbers = listOf("2091323").distinct(),
            icon = Icons.Filled.LocalHospital,
            actionIcon = Icons.Filled.Call,
            actionLabel = "Call Hotline",
            tone = Tone.SECONDARY,
            keywords = "adventist hospital medical emergency calbayog",
            group = HotlineGroup.CALBAYOG_CITY
        ),
        Hotline(
            id = "cswdo",
            name = "CSWDO",
            badge = null,
            location = HotlineGroup.CALBAYOG_CITY.label,
            numbers = listOf("2091217", "2091965").distinct(),
            icon = Icons.Filled.Groups,
            actionIcon = Icons.Filled.Call,
            actionLabel = "Call Hotline",
            tone = Tone.NEUTRAL,
            keywords = "cswdo social welfare development calbayog city",
            group = HotlineGroup.CALBAYOG_CITY
        ),
        Hotline(
            id = "samelco",
            name = "SAMELCO",
            badge = null,
            location = HotlineGroup.CALBAYOG_CITY.label,
            numbers = listOf("3011245", "09173102881").distinct(),
            icon = Icons.Filled.Bolt,
            actionIcon = Icons.Filled.Call,
            actionLabel = "Call Hotline",
            tone = Tone.TERTIARY,
            keywords = "samelco power electricity utility calbayog",
            group = HotlineGroup.CALBAYOG_CITY
        ),
        Hotline(
            id = "water_district",
            name = "Water District",
            badge = null,
            location = HotlineGroup.CALBAYOG_CITY.label,
            numbers = listOf("09952575814").distinct(),
            icon = Icons.Filled.WaterDrop,
            actionIcon = Icons.Filled.Call,
            actionLabel = "Call Hotline",
            tone = Tone.PRIMARY,
            keywords = "water district utility utility calbayog",
            group = HotlineGroup.CALBAYOG_CITY
        ),
        Hotline(
            id = "dpwh",
            name = "DPWH",
            badge = null,
            location = HotlineGroup.CALBAYOG_CITY.label,
            numbers = listOf("09177742474").distinct(),
            icon = Icons.Filled.Construction,
            actionIcon = Icons.Filled.Call,
            actionLabel = "Call Hotline",
            tone = Tone.PRIMARY,
            keywords = "dpwh public works highways calbayog",
            group = HotlineGroup.CALBAYOG_CITY
        )
    )

    val protocols: List<EmergencyProtocol> = listOf(
        EmergencyProtocol(
            id = "fire",
            title = "Fire Emergency Protocol",
            subtitle = "Immediate alarm, stairs & clear fields",
            icon = Icons.Filled.LocalFireDepartment,
            tone = Tone.TERTIARY,
            steps = listOf(
                Step("Activate Alarm Station", "Pull the nearest red manual fire station lever mounted by stairwell entrances."),
                Step("Evacuate via Stairwells", "Do NOT use elevators under any circumstances. Keep low if smoke is present.", isWarning = true),
                Step("Assemble at Athletic Field Oval", "Move at least 150 meters away from facades. Maintain clear road lanes."),
                Step("Accountability Check", "Report any trapped, missing, or injured peers immediately to Marshals.")
            )
        ),
        EmergencyProtocol(
            id = "earthquake",
            title = "Earthquake (Duck, Cover, Hold)",
            subtitle = "Drop, cover head, clear glass panels",
            icon = Icons.Filled.Vibration,
            tone = Tone.PRIMARY,
            steps = listOf(
                Step("Duck, Cover & Hold", "Drop to your hands and knees under a sturdy study desk or interior load-bearing beam."),
                Step("Shield Head & Neck", "Stay away from exterior glass windows, high bookshelves, and laboratory fixtures."),
                Step("Wait for Cease of Tremor", "Do not dash out during active shaking. Evacuate only after tremor completely stops."),
                Step("Proceed to Athletic Field Oval", "Walk calmly via exterior stairs. Beware of aftershocks and cracked masonry overhead.")
            )
        ),
        EmergencyProtocol(
            id = "medical",
            title = "Medical Emergency & First Aid",
            subtitle = "Triage, trauma care, and AED units",
            icon = Icons.Filled.HealthAndSafety,
            tone = Tone.ERROR,
            steps = listOf(
                Step("Assess Scene Safety", "Ensure no live electrical wires, toxic chemical fumes, or falling debris before approaching."),
                Step("Alert Triage (Ext. 7777)", "Provide building code, room number, casualty count, and whether person is conscious/breathing."),
                Step("Do Not Move Unless Imminent Danger", "Protect cervical spine if a fall or trauma occurred. Keep the patient warm and reassured."),
                Step("Deploy First Aiders & AED", "Automated External Defibrillators (AED) are located at main building reception lobbies.")
            )
        ),
        EmergencyProtocol(
            id = "typhoon",
            title = "Typhoon & Severe Weather",
            subtitle = "Signal suspension alerts & shelters",
            icon = Icons.Filled.Cyclone,
            tone = Tone.NEUTRAL,
            steps = listOf(
                Step("Signal Level Class Suspension", "Signal #1: Regular classes. Signal #2+: All collegiate classes and offices automatically suspended."),
                Step("Emergency Holding Zones", "Commuters stranded by flooding may shelter at the Socio Cultural Center (Bldg F)."),
                Step("Official Broadcast Frequency", "Tune to Campus FM radio or SMS Blast Channel. Do not rely on unverified social feeds.")
            )
        )
    )

    val guideTopics: List<GuideTopic> = listOf(
        GuideTopic(
            "Lost & Found", Icons.Filled.TravelExplore,
            "Report or claim items at the Main Gate Security Outpost. Items are kept for 60 days."
        ),
        GuideTopic(
            "Campus Wi-Fi", Icons.Filled.Wifi,
            "Connect to \"NwSSU-Student\" and sign in with your student number and portal password."
        ),
        GuideTopic(
            "Library Entry", Icons.Filled.LocalLibrary,
            "Tap your RFID Student ID at the turnstile. Open Mon – Sat, 7:00 AM – 8:00 PM."
        ),
        GuideTopic(
            "Assembly Points", Icons.AutoMirrored.Filled.ArrowForward,
            "Primary: Athletic Field Oval. Secondary: Mini Park / Central Quadrangle."
        )
    )

    val spotlights: Map<Persona, Spotlight> = mapOf(
        Persona.STUDENTS to Spotlight(
            location = "Admin Bldg 2 (P) • Ground Floor",
            title = "University Registrar & SAS",
            description = "Counter windows are open for verification, certificate issuance, and prerequisite evaluation today.",
            walkTime = "Approx. 2 min walk",
            officeId = "administration"
        ),
        Persona.FACULTY to Spotlight(
            location = "Admin Bldg 2 (P) • Ground Floor",
            title = "Finance & Payroll Windows",
            description = "Windows are reserved for faculty reimbursement, payroll concerns, and travel liquidation today.",
            walkTime = "Approx. 2 min walk",
            officeId = "administration"
        ),
        Persona.VISITORS to Spotlight(
            location = "Gate 1 • Main Entrance",
            title = "Visitor Registration Desk",
            description = "Present a valid ID at the Security HQ to receive a visitor pass and campus map before entering.",
            walkTime = "At the Main Gate",
            officeId = "administration"
        )
    )

    /** Quick chips on the dashboard; each chip filters the Frequently Searched list. */
    val dashboardChips: List<String> = listOf("All", "Administration", "Management", "Engineering", "Computing", "Education")

    val relatedQueries: List<String> = listOf("Student ID", "Clearance Form", "Health Certificate", "Adding of Subjects")

    fun office(id: String): Office? = offices.firstOrNull { it.id == id }

    fun service(id: String): CampusService? = services.firstOrNull { it.id == id }
}
