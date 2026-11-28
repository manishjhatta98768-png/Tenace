package com.example.data.model

enum class BoardType(val label: String, val fullName: String) {
    CBSE("CBSE", "CBSE Class 10 (NCERT)"),
    ICSE("ICSE", "ICSE Class 10"),
    STATE("State", "State Board Class 10")
}

enum class Subject(val label: String, val shortLabel: String) {
    MATH("Mathematics", "Math"),
    SCIENCE("Science", "Science"),
    SOCIAL_SCIENCE("Social Science", "SST"),
    ENGLISH("English", "English"),
    HINDI("Hindi", "Hindi")
}

enum class TutorMode(val label: String, val subtitle: String) {
    BOARD_SOLUTION("Board Solution", "Full step-wise answer with marking scheme"),
    STEP_HINT("Guided Hint", "Nudges you step-by-step like a tutor"),
    PYQ_PATTERN("PYQ Link", "Connects doubt to past year paper trends"),
    QUICK_RECAP("Quick Recap", "Crisp formulas, key terms & memory hooks")
}

enum class PracticeFormat(val label: String) {
    MIXED("Mixed Board PYQs"),
    MCQ("1M Competency MCQs"),
    ASSERTION_REASON("Assertion & Reason"),
    CASE_BASED("Case-Study Questions")
}

data class ChapterBlueprint(
    val id: String,
    val subject: Subject,
    val name: String,
    val typicalMarks: Int,
    val pyqFrequencyPerPaper: Int,
    val highYieldTopics: List<String>,
    val dominantQuestionFormat: String
)

object Class10SyllabusCatalog {
    val chapters: List<ChapterBlueprint> = listOf(
        // Mathematics
        ChapterBlueprint(
            id = "math_quad",
            subject = Subject.MATH,
            name = "Quadratic Equations",
            typicalMarks = 6,
            pyqFrequencyPerPaper = 3,
            highYieldTopics = listOf("Nature of roots (D = b^2 - 4ac)", "Speed-time word problems", "Factorization"),
            dominantQuestionFormat = "3M / 5M Word Problem"
        ),
        ChapterBlueprint(
            id = "math_trig",
            subject = Subject.MATH,
            name = "Trigonometry & Applications",
            typicalMarks = 12,
            pyqFrequencyPerPaper = 4,
            highYieldTopics = listOf("Trigonometric identities proofs", "Heights & Distances angles", "Standard values 0-90"),
            dominantQuestionFormat = "3M Proof + 4M Case Study"
        ),
        ChapterBlueprint(
            id = "math_tri",
            subject = Subject.MATH,
            name = "Triangles",
            typicalMarks = 8,
            pyqFrequencyPerPaper = 3,
            highYieldTopics = listOf("Basic Proportionality Theorem (BPT)", "AA / SAS Similarity criteria", "Ratio of perimeters"),
            dominantQuestionFormat = "5M Theorem + 1M MCQ"
        ),
        ChapterBlueprint(
            id = "math_ap",
            subject = Subject.MATH,
            name = "Arithmetic Progressions",
            typicalMarks = 6,
            pyqFrequencyPerPaper = 2,
            highYieldTopics = listOf("nth term & Sum of n terms", "Middle term / Ratio of sums", "Real-life installment cases"),
            dominantQuestionFormat = "4M Case-Based / 3M"
        ),
        ChapterBlueprint(
            id = "math_stat",
            subject = Subject.MATH,
            name = "Statistics & Probability",
            typicalMarks = 11,
            pyqFrequencyPerPaper = 4,
            highYieldTopics = listOf("Median with missing frequencies", "Mode of grouped data", "Cards & Dice probability"),
            dominantQuestionFormat = "5M Table + 1M MCQs"
        ),
        ChapterBlueprint(
            id = "math_surf",
            subject = Subject.MATH,
            name = "Surface Areas & Volumes",
            typicalMarks = 6,
            pyqFrequencyPerPaper = 2,
            highYieldTopics = listOf("Combined solids (cone + hemisphere)", "Hollow cylinder/capsule", "Water flow rate"),
            dominantQuestionFormat = "5M Long Numerical"
        ),

        // Science
        ChapterBlueprint(
            id = "sci_chem_rxn",
            subject = Subject.SCIENCE,
            name = "Chemical Reactions & Carbon",
            typicalMarks = 14,
            pyqFrequencyPerPaper = 5,
            highYieldTopics = listOf("Redox & double displacement", "Esterification & saponification", "Homologous series & IUPAC"),
            dominantQuestionFormat = "2M Balanced Eq + 5M Long"
        ),
        ChapterBlueprint(
            id = "sci_life",
            subject = Subject.SCIENCE,
            name = "Life Processes",
            typicalMarks = 9,
            pyqFrequencyPerPaper = 3,
            highYieldTopics = listOf("Human heart double circulation", "Nephron filtration", "Aerobic vs Anaerobic breakdown"),
            dominantQuestionFormat = "3M Diagram + 1M Assertion"
        ),
        ChapterBlueprint(
            id = "sci_light",
            subject = Subject.SCIENCE,
            name = "Light: Reflection & Refraction",
            typicalMarks = 10,
            pyqFrequencyPerPaper = 4,
            highYieldTopics = listOf("Mirror & Lens formula numericals", "Ray diagrams with sign convention", "Refractive index"),
            dominantQuestionFormat = "3M Numerical + 4M Case Study"
        ),
        ChapterBlueprint(
            id = "sci_elec",
            subject = Subject.SCIENCE,
            name = "Electricity & Magnetic Effects",
            typicalMarks = 13,
            pyqFrequencyPerPaper = 5,
            highYieldTopics = listOf("Series-Parallel circuit resistance", "Joule's heating & Power", "Fleming's Left-Hand Rule & Solenoid"),
            dominantQuestionFormat = "5M Circuit + 1M MCQ"
        ),
        ChapterBlueprint(
            id = "sci_heredity",
            subject = Subject.SCIENCE,
            name = "Heredity & Our Environment",
            typicalMarks = 8,
            pyqFrequencyPerPaper = 3,
            highYieldTopics = listOf("Dihybrid cross 9:3:3:1 ratio", "Sex determination", "10% Energy Law & Biomagnification"),
            dominantQuestionFormat = "2M / 3M Conceptual"
        ),

        // Social Science
        ChapterBlueprint(
            id = "sst_hist",
            subject = Subject.SOCIAL_SCIENCE,
            name = "Nationalism in India & Europe",
            typicalMarks = 14,
            pyqFrequencyPerPaper = 4,
            highYieldTopics = listOf("Non-Cooperation & Civil Disobedience", "Unification of Italy & Germany", "Map Work: Congress Sessions"),
            dominantQuestionFormat = "5M Essay + 2M Map"
        ),
        ChapterBlueprint(
            id = "sst_civics",
            subject = Subject.SOCIAL_SCIENCE,
            name = "Power Sharing & Federalism",
            typicalMarks = 10,
            pyqFrequencyPerPaper = 4,
            highYieldTopics = listOf("Belgium vs Sri Lanka model", "Union, State & Concurrent lists", "Decentralization 1992"),
            dominantQuestionFormat = "1M Assertion + 3M Short"
        ),
        ChapterBlueprint(
            id = "sst_econ",
            subject = Subject.SOCIAL_SCIENCE,
            name = "Money, Credit & Globalization",
            typicalMarks = 12,
            pyqFrequencyPerPaper = 4,
            highYieldTopics = listOf("Formal vs Informal credit & SHGs", "Role of RBI", "MNCs & WTO impact"),
            dominantQuestionFormat = "4M Case Study + 3M"
        ),
        ChapterBlueprint(
            id = "sst_geo",
            subject = Subject.SOCIAL_SCIENCE,
            name = "Resources, Agriculture & Minerals",
            typicalMarks = 12,
            pyqFrequencyPerPaper = 4,
            highYieldTopics = listOf("Alluvial vs Black soil", "Kharif & Rabi cropping", "Map: Dams, Coal & Iron mines"),
            dominantQuestionFormat = "3M + 3M Map Work"
        ),

        // English
        ChapterBlueprint(
            id = "eng_grammar",
            subject = Subject.ENGLISH,
            name = "Reading, Grammar & Analytical Writing",
            typicalMarks = 30,
            pyqFrequencyPerPaper = 6,
            highYieldTopics = listOf("Reported speech & Determiners", "Formal letter to Editor", "Analytical paragraph from chart"),
            dominantQuestionFormat = "1M Editing + 5M Writing"
        ),
        ChapterBlueprint(
            id = "eng_lit",
            subject = Subject.ENGLISH,
            name = "First Flight & Footprints Without Feet",
            typicalMarks = 40,
            pyqFrequencyPerPaper = 8,
            highYieldTopics = listOf("Extract-based comprehension", "Character sketches & theme comparison", "Poetic devices"),
            dominantQuestionFormat = "5M Extract + 6M Value-Based"
        ),

        // Hindi
        ChapterBlueprint(
            id = "hin_grammar",
            subject = Subject.HINDI,
            name = "Vyakaran & Rachnatmak Lekhan",
            typicalMarks = 30,
            pyqFrequencyPerPaper = 6,
            highYieldTopics = listOf("Vachya, Pad Parichay & Alankar", "Aupcharik Patra & Anuchhed", "Vigyapan / Sandesh Lekhan"),
            dominantQuestionFormat = "1M MCQ + 5M Lekhan"
        ),
        ChapterBlueprint(
            id = "hin_lit",
            subject = Subject.HINDI,
            name = "Kshitij & Kritika Sahitya",
            typicalMarks = 34,
            pyqFrequencyPerPaper = 7,
            highYieldTopics = listOf("Pathit Gadyansh & Kavyansh", "Surdas ke Pad & Ram-Lakshman", "Value-based long answers"),
            dominantQuestionFormat = "5M Extract + 3M Short"
        )
    )

    fun chaptersFor(subject: Subject): List<ChapterBlueprint> =
        chapters.filter { it.subject == subject }
}
