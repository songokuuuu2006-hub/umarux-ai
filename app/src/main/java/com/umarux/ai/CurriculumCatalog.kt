package com.umarux.ai

/**
 * Moroccan school pathway catalogue for UMARUX AI.
 * Track names follow the owner's requested structure. Lesson content is added
 * separately and must be checked against the current official curriculum.
 */
data class StudyPath(
    val id: String,
    val label: String,
    val languageTrack: String
)

data class StudyLevel(
    val id: String,
    val label: String,
    val paths: List<StudyPath>
)

object CurriculumCatalog {
    private fun makePath(id: String, label: String, type: String = "عام") =
        StudyPath(id, label, type)

    private fun single(id: String, label: String) =
        StudyLevel(id, label, listOf(makePath("${id}_all", "جميع المواد")))

    val levels: List<StudyLevel> = listOf(
        single("primary_1", "الأولى ابتدائي"),
        single("primary_2", "الثانية ابتدائي"),
        single("primary_3", "الثالثة ابتدائي"),
        single("primary_4", "الرابعة ابتدائي"),
        single("primary_5", "الخامسة ابتدائي"),
        single("primary_6", "السادسة ابتدائي"),

        StudyLevel("middle_7", "الأولى إعدادي", listOf(
            makePath("middle_7_general", "المسلك العام"),
            makePath("middle_7_international", "المسلك الدولي", "دولي")
        )),
        StudyLevel("middle_8", "الثانية إعدادي", listOf(
            makePath("middle_8_general", "المسلك العام"),
            makePath("middle_8_international", "المسلك الدولي", "دولي")
        )),
        StudyLevel("middle_9", "الثالثة إعدادي", listOf(
            makePath("middle_9_general", "المسلك العام"),
            makePath("middle_9_international", "المسلك الدولي", "دولي")
        )),

        StudyLevel("common_core", "الجذع المشترك", listOf(
            makePath("cc_science_international", "علوم — مسلك دولي", "دولي"),
            makePath("cc_literature_humanities", "آداب وعلوم إنسانية"),
            makePath("cc_economics", "اقتصاد")
        )),

        StudyLevel("bac_1", "الأولى باكالوريا", listOf(
            makePath("bac1_math_international", "علوم رياضية — دولي", "دولي"),
            makePath("bac1_experimental_international", "علوم تجريبية — دولي", "دولي"),
            makePath("bac1_literature_humanities", "آداب وعلوم إنسانية")
        )),

        StudyLevel("bac_2", "الثانية باكالوريا", listOf(
            makePath("bac2_math_international", "علوم رياضية — دولي", "دولي"),
            makePath("bac2_physics_international", "علوم فيزيائية — دولي", "دولي"),
            makePath("bac2_life_earth_international", "علوم الحياة والأرض — دولي", "دولي"),
            makePath("bac2_physics_general", "علوم فيزيائية — عام"),
            makePath("bac2_literature", "آداب"),
            makePath("bac2_humanities", "علوم إنسانية"),
            makePath("bac2_economics", "علوم اقتصادية")
        ))
    )

    fun level(id: String): StudyLevel? = levels.firstOrNull { it.id == id }

    fun path(levelId: String, pathId: String): StudyPath? =
        level(levelId)?.paths?.firstOrNull { it.id == pathId }
}
