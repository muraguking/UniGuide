package com.jeff.eduguide.data

import com.jeff.eduguide.models.*

object FakeData {

    val currentUser = UserProfile(
        name = "Jeff Kamau",
        email = "jeff@example.com",
        phone = "+254712345678",
        kcseYear = 2024,
        meanGrade = "B+",
        subscriptionTier = SubscriptionTier.SCHOLAR,
        onboardingComplete = true
    )

    val programmes = listOf(
        Programme(
            id = "p1",
            name = "Bachelor of Medicine & Surgery (MBChB)",
            institution = "University of Nairobi",
            cluster = "Cluster 1A",
            cutoff2023 = 44.8,
            category = "Medicine & Health",
            duration = "6 Years · Full Time",
            isGovernmentSponsored = true,
            tier = TierType.REACH,
            description = "This programme prepares graduates for careers in medicine and surgery. Students study anatomy, physiology, pathology, and clinical medicine across six rigorous years.",
            careerPaths = listOf("Medical Doctor", "Surgeon", "Researcher", "Public Health Officer", "Specialist"),
            requiredSubjects = listOf("Biology", "Chemistry", "Physics or Mathematics", "English"),
            competitivenessScore = 95.0
        ),
        Programme(
            id = "p2",
            name = "BSc Computer Science",
            institution = "Kenyatta University",
            cluster = "Cluster 3A",
            cutoff2023 = 38.5,
            category = "Engineering & Tech",
            duration = "4 Years · Full Time",
            isGovernmentSponsored = true,
            tier = TierType.COMPETITIVE,
            description = "Covers software engineering, algorithms, data structures, and artificial intelligence. Graduates work across all sectors of the digital economy.",
            careerPaths = listOf("Software Engineer", "Data Scientist", "AI Engineer", "Systems Analyst", "CTO"),
            requiredSubjects = listOf("Mathematics", "Physics", "English"),
            competitivenessScore = 88.0
        ),
        Programme(
            id = "p3",
            name = "Bachelor of Laws (LLB)",
            institution = "University of Nairobi",
            cluster = "Cluster 3B",
            cutoff2023 = 41.2,
            category = "Law & Social Sciences",
            duration = "4 Years · Full Time",
            isGovernmentSponsored = true,
            tier = TierType.REACH,
            description = "A rigorous legal education covering constitutional, civil, criminal, and commercial law. Graduates proceed to the Kenya School of Law for pupillage.",
            careerPaths = listOf("Advocate", "State Counsel", "Corporate Lawyer", "Judge", "Legal Advisor"),
            requiredSubjects = listOf("English", "History or CRE", "Any Group II Subject"),
            competitivenessScore = 92.0
        ),
        Programme(
            id = "p4",
            name = "BSc Civil Engineering",
            institution = "JKUAT",
            cluster = "Cluster 2A",
            cutoff2023 = 39.8,
            category = "Engineering & Tech",
            duration = "5 Years · Full Time",
            isGovernmentSponsored = true,
            tier = TierType.COMPETITIVE,
            description = "Trains engineers in design, construction, and maintenance of infrastructure including roads, bridges, dams, and buildings.",
            careerPaths = listOf("Civil Engineer", "Structural Engineer", "Project Manager", "Urban Planner"),
            requiredSubjects = listOf("Mathematics", "Physics", "Chemistry", "English"),
            competitivenessScore = 85.0
        ),
        Programme(
            id = "p5",
            name = "Bachelor of Education (Science)",
            institution = "Kenyatta University",
            cluster = "Cluster 4A",
            cutoff2023 = 33.6,
            category = "Education",
            duration = "4 Years · Full Time",
            isGovernmentSponsored = true,
            tier = TierType.SAFE,
            description = "Produces qualified secondary school science teachers in Mathematics, Biology, Physics, and Chemistry.",
            careerPaths = listOf("Secondary Teacher", "Curriculum Developer", "Education Officer", "Lecturer"),
            requiredSubjects = listOf("Mathematics", "Biology or Physics", "Chemistry", "English"),
            competitivenessScore = 65.0
        ),
        Programme(
            id = "p6",
            name = "BSc Nursing",
            institution = "Moi University",
            cluster = "Cluster 1B",
            cutoff2023 = 36.4,
            category = "Medicine & Health",
            duration = "4 Years · Full Time",
            isGovernmentSponsored = true,
            tier = TierType.COMPETITIVE,
            description = "Prepares professional nurses with skills in patient care, health promotion, disease prevention, and clinical practice.",
            careerPaths = listOf("Registered Nurse", "Midwife", "Nurse Educator", "Ward Manager"),
            requiredSubjects = listOf("Biology", "Chemistry", "English", "Mathematics or Physics"),
            competitivenessScore = 82.0
        ),
        Programme(
            id = "p7",
            name = "Bachelor of Commerce (Finance)",
            institution = "Strathmore University",
            cluster = "Cluster 3C",
            cutoff2023 = 35.2,
            category = "Business & Economics",
            duration = "4 Years · Full Time",
            isGovernmentSponsored = false,
            tier = TierType.SAFE,
            description = "A business degree focused on financial management, accounting, investment, and economics in the East African context.",
            careerPaths = listOf("Financial Analyst", "Banker", "Accountant", "Investment Manager"),
            requiredSubjects = listOf("Mathematics", "English", "Business Studies"),
            competitivenessScore = 78.0
        ),
        Programme(
            id = "p8",
            name = "BSc Agricultural Engineering",
            institution = "Egerton University",
            cluster = "Cluster 2B",
            cutoff2023 = 31.0,
            category = "Agriculture & Environment",
            duration = "4 Years · Full Time",
            isGovernmentSponsored = true,
            tier = TierType.SAFE,
            description = "Combines engineering and agricultural sciences to solve food production and environmental challenges in Kenya.",
            careerPaths = listOf("Agricultural Engineer", "Irrigation Specialist", "Food Technologist"),
            requiredSubjects = listOf("Mathematics", "Physics", "Chemistry", "Biology"),
            competitivenessScore = 60.0
        ),
        Programme(
            id = "p9",
            name = "BSc Information Technology",
            institution = "JKUAT",
            cluster = "Cluster 3A",
            cutoff2023 = 34.8,
            category = "Engineering & Tech",
            duration = "4 Years · Full Time",
            isGovernmentSponsored = true,
            tier = TierType.SAFE,
            description = "Practical IT training covering networking, cybersecurity, database administration, and software development.",
            careerPaths = listOf("IT Manager", "Network Engineer", "Cybersecurity Analyst", "Database Admin"),
            requiredSubjects = listOf("Mathematics", "Physics", "English"),
            competitivenessScore = 72.0
        ),
        Programme(
            id = "p10",
            name = "Bachelor of Economics",
            institution = "University of Nairobi",
            cluster = "Cluster 3C",
            cutoff2023 = 37.9,
            category = "Business & Economics",
            duration = "4 Years · Full Time",
            isGovernmentSponsored = true,
            tier = TierType.COMPETITIVE,
            description = "Trains economists with skills in macro and microeconomics, econometrics, and public policy analysis.",
            careerPaths = listOf("Economist", "Policy Analyst", "Central Banker", "Researcher"),
            requiredSubjects = listOf("Mathematics", "English", "Geography or Business Studies"),
            competitivenessScore = 84.0
        ),
        Programme(
            id = "p11",
            name = "BSc Environmental Science",
            institution = "Egerton University",
            cluster = "Cluster 2C",
            cutoff2023 = 28.5,
            category = "Agriculture & Environment",
            duration = "4 Years · Full Time",
            isGovernmentSponsored = true,
            tier = TierType.SAFE,
            description = "Focuses on ecology, conservation, climate change, and environmental management in East Africa.",
            careerPaths = listOf("Environmental Officer", "Conservation Scientist", "Climate Analyst"),
            requiredSubjects = listOf("Biology", "Chemistry", "Geography", "English"),
            competitivenessScore = 55.0
        ),
        Programme(
            id = "p12",
            name = "Bachelor of Pharmacy",
            institution = "University of Nairobi",
            cluster = "Cluster 1A",
            cutoff2023 = 42.1,
            category = "Medicine & Health",
            duration = "5 Years · Full Time",
            isGovernmentSponsored = true,
            tier = TierType.REACH,
            description = "Trains pharmacists in drug therapy, pharmaceutical chemistry, pharmacology, and patient counselling.",
            careerPaths = listOf("Pharmacist", "Drug Researcher", "Regulatory Officer", "Clinical Pharmacist"),
            requiredSubjects = listOf("Biology", "Chemistry", "Mathematics or Physics", "English"),
            competitivenessScore = 93.0
        )
    )

    val institutions = listOf(
        Institution("i1", "University of Nairobi", "UoN", "National", "Nairobi", 512),
        Institution("i2", "Kenyatta University", "KU", "National", "Nairobi", 387),
        Institution("i3", "Strathmore University", "SU", "Private", "Nairobi", 124),
        Institution("i4", "Moi University", "MU", "National", "Eldoret", 298),
        Institution("i5", "JKUAT", "JKUAT", "National", "Juja", 334),
        Institution("i6", "Egerton University", "EU", "National", "Nakuru", 276)
    )

    val consultants = listOf(
        Consultant(
            id = "c1",
            name = "Amina Wanjiru",
            role = "Education Advisor · 7 years experience",
            specialties = listOf("KUCCPS Placement", "Local Universities", "Course Selection"),
            rating = 4.9f,
            reviewCount = 124,
            availability = "Available Today",
            priceInCredits = 1,
            initials = "AW"
        ),
        Consultant(
            id = "c2",
            name = "Dr. Brian Ochieng",
            role = "Medical Sciences Advisor · 9 years experience",
            specialties = listOf("Medicine & Health", "Sciences", "Research Careers"),
            rating = 4.8f,
            reviewCount = 98,
            availability = "Next: Thu 24 Apr",
            priceInCredits = 1,
            initials = "BO"
        ),
        Consultant(
            id = "c3",
            name = "Fatuma Hassan",
            role = "International Admissions Specialist · 6 years",
            specialties = listOf("International Universities", "Scholarships", "Postgraduate"),
            rating = 4.7f,
            reviewCount = 87,
            availability = "Available Today",
            priceInCredits = 1,
            initials = "FH"
        ),
        Consultant(
            id = "c4",
            name = "John Kariuki",
            role = "Career & TVET Advisor · 5 years experience",
            specialties = listOf("TVET Colleges", "Engineering", "Career Transitions"),
            rating = 4.6f,
            reviewCount = 63,
            availability = "Next: Fri 25 Apr",
            priceInCredits = 1,
            initials = "JK"
        )
    )

    val chatMessages = listOf(
        ChatMessage(
            id = "m1",
            content = "Hello! I'm your UniGuide AI. To get started, what was your KCSE mean grade?",
            isAi = true,
            timestamp = System.currentTimeMillis() - 120000
        ),
        ChatMessage(
            id = "m2",
            content = "I got a B+",
            isAi = false,
            timestamp = System.currentTimeMillis() - 60000
        ),
        ChatMessage(
            id = "m3",
            content = "Great! A B+ opens up a wide range of programmes. What subjects did you perform best in?",
            isAi = true,
            timestamp = System.currentTimeMillis() - 30000
        )
    )

    val notifications = listOf(
        Notification("n1", "AI Guide Ready", "Your AI session results are ready to view", "Just now", false, 0xFF4CAF50),
        Notification("n2", "Cut-off Alert", "BSc Computer Science at UoN cut-off dropped by 1.2 points", "2 hrs ago", false, 0xFFF59E0B),
        Notification("n3", "Consultation Confirmed", "Your session with Amina Wanjiru is confirmed for Thursday", "Yesterday", true, 0xFF2196F3),
        Notification("n4", "New Data", "2024 KUCCPS provisional cut-offs are now available", "2 days ago", true, 0xFF4CAF50),
        Notification("n5", "Reminder", "Complete your AI interview to get your course matches", "3 days ago", true, 0xFF9E9E9E)
    )

    val upcomingSession = ConsultationSession(
        id = "s1",
        consultant = consultants[0],
        dateTime = "Thu 24 Apr · 11:00 AM",
        status = SessionStatus.UPCOMING,
        type = "University Placement"
    )

    val completedSession = ConsultationSession(
        id = "s2",
        consultant = consultants[1],
        dateTime = "Mon 14 Apr · 2:00 PM",
        status = SessionStatus.COMPLETED,
        type = "Medicine & Sciences"
    )

    val sessions = listOf(upcomingSession, completedSession)

    // Cut-off history data for chart (year to score)
    val cutoffHistory = listOf(
        Pair(2018, 43.5f),
        Pair(2019, 44.0f),
        Pair(2020, 43.2f),
        Pair(2021, 44.5f),
        Pair(2022, 44.1f),
        Pair(2023, 44.8f)
    )
}
