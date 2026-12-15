package com.example.model

data class CultureAntibiotic(
    val id: String,
    val name: String
)

data class ClinicalTemplatePreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val values: Map<String, String>
)

object ClinicalTemplatesCatalog {

    const val CS_SPECIMEN = "cs_specimen"
    const val CS_RESULT = "cs_result"
    const val CS_ORGANISM = "cs_organism"
    const val CS_COLONY = "cs_colony"
    const val CS_INCUBATION = "cs_incubation"
    const val CS_METHOD = "cs_method"
    const val CS_INTERPRETATION = "cs_interpretation"

    const val HISTO_TYPE = "histo_type"
    const val HISTO_SPECIMEN = "histo_specimen"
    const val HISTO_CLINICAL = "histo_clinical"
    const val HISTO_GROSS = "histo_gross"
    const val HISTO_MICROSCOPY = "histo_microscopy"
    const val HISTO_IMPRESSION = "histo_impression"
    const val HISTO_ADVICE = "histo_advice"

    const val WIDAL_METHOD = "widal_method"
    const val WIDAL_IMPRESSION = "widal_impression"

    const val SEMEN_IMPRESSION = "semen_impression"

    val CULTURE_SPECIMENS = listOf(
        "Urine (Mid-Stream)",
        "Blood (Aerobic Bottle)",
        "Pus / Wound Swab",
        "Sputum",
        "Throat Swab",
        "Stool"
    )

    val CULTURE_RESULTS = listOf(
        "No Growth",
        "Significant Growth",
        "Heavy Growth",
        "Moderate Growth",
        "Scanty Growth"
    )

    val CULTURE_ORGANISMS = listOf(
        "Escherichia coli",
        "Klebsiella pneumoniae",
        "Staphylococcus aureus",
        "Pseudomonas aeruginosa",
        "Enterococcus faecalis",
        "Salmonella Typhi",
        "Proteus mirabilis"
    )

    val CULTURE_COLONIES = listOf(
        "> 10^5 CFU/ml",
        "10^4 - 10^5 CFU/ml",
        "Gram Negative Bacilli",
        "Gram Positive Cocci",
        "Pure Culture Isolated"
    )

    val CULTURE_INCUBATIONS = listOf(
        "48 hours at 37°C (Aerobic)",
        "5 days at 37°C (Aerobic Blood Culture)",
        "72 hours at 37°C (Aerobic)"
    )

    val ANTIBIOTICS: List<CultureAntibiotic> = listOf(
        CultureAntibiotic("cs_ab_amikacin", "Amikacin"),
        CultureAntibiotic("cs_ab_amoxiclav", "Amoxicillin + Clavulanic Acid"),
        CultureAntibiotic("cs_ab_azithromycin", "Azithromycin"),
        CultureAntibiotic("cs_ab_cefixime", "Cefixime"),
        CultureAntibiotic("cs_ab_cefoperazone", "Cefoperazone + Sulbactam"),
        CultureAntibiotic("cs_ab_ceftriaxone", "Ceftriaxone"),
        CultureAntibiotic("cs_ab_ciprofloxacin", "Ciprofloxacin"),
        CultureAntibiotic("cs_ab_cotrimoxazole", "Co-trimoxazole"),
        CultureAntibiotic("cs_ab_doxycycline", "Doxycycline"),
        CultureAntibiotic("cs_ab_gentamicin", "Gentamicin"),
        CultureAntibiotic("cs_ab_imipenem", "Imipenem"),
        CultureAntibiotic("cs_ab_levofloxacin", "Levofloxacin"),
        CultureAntibiotic("cs_ab_linezolid", "Linezolid"),
        CultureAntibiotic("cs_ab_meropenem", "Meropenem"),
        CultureAntibiotic("cs_ab_nitrofurantoin", "Nitrofurantoin"),
        CultureAntibiotic("cs_ab_norfloxacin", "Norfloxacin"),
        CultureAntibiotic("cs_ab_ofloxacin", "Ofloxacin"),
        CultureAntibiotic("cs_ab_piptaz", "Piperacillin + Tazobactam")
    )

    val CULTURE_ALL_KEYS: List<String> = listOf(
        CS_SPECIMEN, CS_RESULT, CS_ORGANISM, CS_COLONY, CS_INCUBATION, CS_METHOD, CS_INTERPRETATION
    ) + ANTIBIOTICS.map { it.id }

    val HISTO_ALL_KEYS: List<String> = listOf(
        HISTO_TYPE, HISTO_SPECIMEN, HISTO_CLINICAL, HISTO_GROSS, HISTO_MICROSCOPY, HISTO_IMPRESSION, HISTO_ADVICE
    )

    val CULTURE_PRESETS: List<ClinicalTemplatePreset> = listOf(
        ClinicalTemplatePreset(
            id = "urine_no_growth",
            title = "Urine C/S — No Growth",
            subtitle = "Standard 48 hrs sterile urine report",
            values = mapOf(
                CS_SPECIMEN to "Urine (Mid-Stream)",
                CS_RESULT to "No Growth",
                CS_INCUBATION to "48 hours at 37°C (Aerobic)",
                CS_INTERPRETATION to "No significant bacterial growth isolated in the given specimen."
            )
        ),
        ClinicalTemplatePreset(
            id = "urine_ecoli_sir",
            title = "Urine C/S — E. coli (S/I/R)",
            subtitle = "Growth + Antibiotic Sensitivity table",
            values = mapOf(
                CS_SPECIMEN to "Urine (Mid-Stream)",
                CS_RESULT to "Significant Growth",
                CS_ORGANISM to "Escherichia coli",
                CS_COLONY to "> 10^5 CFU/ml",
                CS_INCUBATION to "48 hours at 37°C (Aerobic)",
                CS_METHOD to "Kirby-Bauer Disc Diffusion",
                CS_INTERPRETATION to "Significant growth of Escherichia coli (> 10^5 CFU/ml) isolated. Antibiotic sensitivity pattern tabulated below.",
                "cs_ab_amikacin" to "S",
                "cs_ab_nitrofurantoin" to "S",
                "cs_ab_meropenem" to "S",
                "cs_ab_imipenem" to "S",
                "cs_ab_piptaz" to "S",
                "cs_ab_gentamicin" to "S",
                "cs_ab_ceftriaxone" to "I",
                "cs_ab_amoxiclav" to "I",
                "cs_ab_ciprofloxacin" to "R",
                "cs_ab_norfloxacin" to "R",
                "cs_ab_cefixime" to "R",
                "cs_ab_cotrimoxazole" to "R"
            )
        ),
        ClinicalTemplatePreset(
            id = "blood_no_growth",
            title = "Blood Culture — No Growth",
            subtitle = "5-day aerobic sterile blood culture",
            values = mapOf(
                CS_SPECIMEN to "Blood (Aerobic Bottle)",
                CS_RESULT to "No Growth",
                CS_INCUBATION to "5 days at 37°C (Aerobic Blood Culture)",
                CS_INTERPRETATION to "No aerobic bacterial growth detected after 5 days of incubation at 37°C."
            )
        ),
        ClinicalTemplatePreset(
            id = "blood_styphi_sir",
            title = "Blood Culture — S. Typhi (S/I/R)",
            subtitle = "Enteric fever isolate + sensitivity",
            values = mapOf(
                CS_SPECIMEN to "Blood (Aerobic Bottle)",
                CS_RESULT to "Significant Growth",
                CS_ORGANISM to "Salmonella Typhi",
                CS_COLONY to "Gram Negative Bacilli",
                CS_INCUBATION to "48 hours at 37°C (Aerobic)",
                CS_METHOD to "Kirby-Bauer Disc Diffusion",
                CS_INTERPRETATION to "Blood culture positive for Salmonella Typhi. Treat as per antibiotic susceptibility profile.",
                "cs_ab_ceftriaxone" to "S",
                "cs_ab_azithromycin" to "S",
                "cs_ab_cefixime" to "S",
                "cs_ab_meropenem" to "S",
                "cs_ab_cotrimoxazole" to "S",
                "cs_ab_amoxiclav" to "I",
                "cs_ab_ofloxacin" to "I",
                "cs_ab_ciprofloxacin" to "R"
            )
        ),
        ClinicalTemplatePreset(
            id = "pus_staph_sir",
            title = "Pus / Swab C/S — Staph. aureus",
            subtitle = "Wound swab isolate + S/I/R",
            values = mapOf(
                CS_SPECIMEN to "Pus / Wound Swab",
                CS_RESULT to "Heavy Growth",
                CS_ORGANISM to "Staphylococcus aureus",
                CS_COLONY to "Gram Positive Cocci",
                CS_INCUBATION to "48 hours at 37°C (Aerobic)",
                CS_METHOD to "Kirby-Bauer Disc Diffusion",
                CS_INTERPRETATION to "Heavy growth of Staphylococcus aureus isolated from specimen. Correlate clinically.",
                "cs_ab_linezolid" to "S",
                "cs_ab_amikacin" to "S",
                "cs_ab_gentamicin" to "S",
                "cs_ab_doxycycline" to "S",
                "cs_ab_amoxiclav" to "I",
                "cs_ab_levofloxacin" to "I",
                "cs_ab_ciprofloxacin" to "R",
                "cs_ab_azithromycin" to "R"
            )
        )
    )

    val SEMEN_IMPRESSION_OPTIONS = listOf(
        "Normozoospermia (Normal Semen Parameters as per WHO Criteria)",
        "Oligozoospermia (Reduced Sperm Concentration)",
        "Asthenozoospermia (Reduced Sperm Motility)",
        "Oligoasthenozoospermia (Low Count & Motility)",
        "Azoospermia (No Spermatozoa Seen in Centrifuged Deposit)",
        "Leukocytospermia — Correlate Clinically & Advise Semen Culture"
    )

    val SEMEN_PRESETS: List<ClinicalTemplatePreset> = listOf(
        ClinicalTemplatePreset(
            id = "semen_normal",
            title = "Normozoospermia (Normal)",
            subtitle = "WHO normal count & motility",
            values = mapOf(
                "semen_abstinence" to "3 Days",
                "semen_collection_mode" to "Masturbation",
                "semen_colour" to "Greyish White",
                "semen_viscosity" to "Normal",
                "semen_volume" to "2.5",
                "semen_ph" to "7.5",
                "semen_liquefaction" to "20",
                "semen_count" to "54",
                "semen_motility" to "65",
                "semen_prog_motility" to "45",
                "semen_non_prog" to "20",
                "semen_immotile" to "35",
                "semen_vitality" to "74",
                "semen_morphology" to "14",
                "semen_pus_cells" to "2",
                "semen_rbc" to "Nil",
                "semen_epi_cells" to "1 - 2",
                "semen_agglutination" to "Absent",
                SEMEN_IMPRESSION to "Normozoospermia (Normal Semen Parameters as per WHO Criteria)"
            )
        ),
        ClinicalTemplatePreset(
            id = "semen_oligo",
            title = "Oligozoospermia",
            subtitle = "Low sperm count (< 15 mill/ml)",
            values = mapOf(
                "semen_abstinence" to "3 Days",
                "semen_collection_mode" to "Masturbation",
                "semen_colour" to "Greyish White",
                "semen_viscosity" to "Normal",
                "semen_volume" to "2.0",
                "semen_ph" to "7.6",
                "semen_liquefaction" to "25",
                "semen_count" to "8.5",
                "semen_motility" to "44",
                "semen_prog_motility" to "32",
                "semen_non_prog" to "12",
                "semen_immotile" to "56",
                "semen_vitality" to "60",
                "semen_morphology" to "6",
                "semen_pus_cells" to "3",
                "semen_rbc" to "Nil",
                "semen_agglutination" to "Absent",
                SEMEN_IMPRESSION to "Oligozoospermia (Reduced Sperm Concentration). Repeat semen analysis advised after 2 - 4 weeks."
            )
        ),
        ClinicalTemplatePreset(
            id = "semen_astheno",
            title = "Asthenozoospermia",
            subtitle = "Reduced progressive motility",
            values = mapOf(
                "semen_abstinence" to "4 Days",
                "semen_collection_mode" to "Masturbation",
                "semen_colour" to "Greyish White",
                "semen_viscosity" to "Slightly Increased",
                "semen_volume" to "2.4",
                "semen_ph" to "7.5",
                "semen_liquefaction" to "30",
                "semen_count" to "38",
                "semen_motility" to "28",
                "semen_prog_motility" to "14",
                "semen_non_prog" to "14",
                "semen_immotile" to "72",
                "semen_vitality" to "52",
                "semen_morphology" to "8",
                "semen_pus_cells" to "6",
                "semen_rbc" to "Nil",
                "semen_agglutination" to "Absent",
                SEMEN_IMPRESSION to "Asthenozoospermia (Reduced Sperm Motility). Correlate clinically."
            )
        ),
        ClinicalTemplatePreset(
            id = "semen_azoo",
            title = "Azoospermia",
            subtitle = "No spermatozoa seen",
            values = mapOf(
                "semen_abstinence" to "3 Days",
                "semen_collection_mode" to "Masturbation",
                "semen_colour" to "Translucent White",
                "semen_viscosity" to "Normal",
                "semen_volume" to "1.8",
                "semen_ph" to "7.4",
                "semen_liquefaction" to "20",
                "semen_count" to "0",
                "semen_motility" to "0",
                "semen_pus_cells" to "2",
                "semen_rbc" to "Nil",
                "semen_agglutination" to "Absent",
                SEMEN_IMPRESSION to "Azoospermia (No Spermatozoa Seen in Wet Mount & Centrifuged Deposit). Advise repeat sample & FSH/LH correlation."
            )
        )
    )

    val HISTO_STUDY_TYPES = listOf(
        "HISTOPATHOLOGY (BIOPSY)",
        "CYTOLOGY (FNAC)",
        "CERVICAL PAP SMEAR (BETHESDA)",
        "FLUID CYTOLOGY"
    )

    val HISTO_PRESETS: List<ClinicalTemplatePreset> = listOf(
        ClinicalTemplatePreset(
            id = "histo_biopsy_benign",
            title = "Biopsy — Chronic Inflammation",
            subtitle = "Benign non-specific inflammatory biopsy",
            values = mapOf(
                HISTO_TYPE to "HISTOPATHOLOGY (BIOPSY)",
                HISTO_SPECIMEN to "Soft tissue / mucosal biopsy in 10% neutral buffered formalin",
                HISTO_CLINICAL to "Localized swelling / chronic lesion — rule out malignancy",
                HISTO_GROSS to "Received single grey-white soft tissue bit measuring 1.2 x 0.8 x 0.5 cm. Entire tissue processed in one cassette.",
                HISTO_MICROSCOPY to "H&E stained sections show benign lining epithelium with underlying fibrocollagenous stroma exhibiting dense lymphoplasmacytic infiltrate, scattered macrophages, and proliferating capillaries. No atypia, granuloma, or malignancy seen.",
                HISTO_IMPRESSION to "CHRONIC NON-SPECIFIC INFLAMMATION. NEGATIVE FOR MALIGNANCY.",
                HISTO_ADVICE to "Correlate clinically and radiologically."
            )
        ),
        ClinicalTemplatePreset(
            id = "histo_fnac_lymph",
            title = "FNAC — Reactive Lymphadenitis",
            subtitle = "Benign cervical/axillary node FNAC",
            values = mapOf(
                HISTO_TYPE to "CYTOLOGY (FNAC)",
                HISTO_SPECIMEN to "Right cervical lymph node — FNAC smears (Giemsa & Pap stained)",
                HISTO_CLINICAL to "Palpable cervical lymphadenopathy (1.5 cm, mobile, non-tender)",
                HISTO_GROSS to "Aspirate yielded blood-mixed particulate material. Four air-dried and alcohol-fixed smears prepared.",
                HISTO_MICROSCOPY to "Cellular smears show a polymorphous population of lymphoid cells comprising mature small lymphocytes, centrocytes, centroblasts, immunoblasts, and tingible body macrophages in a reactive background. No epithelioid granuloma, Reed-Sternberg cell, or atypical cells seen.",
                HISTO_IMPRESSION to "REACTIVE LYMPHOID HYPERPLASIA (REACTIVE LYMPHADENITIS).",
                HISTO_ADVICE to "Follow-up clinically; repeat FNAC or excision biopsy if node persists or enlarges."
            )
        ),
        ClinicalTemplatePreset(
            id = "histo_fnac_fibroadenoma",
            title = "FNAC — Fibroadenoma Breast",
            subtitle = "Benign proliferative breast lump",
            values = mapOf(
                HISTO_TYPE to "CYTOLOGY (FNAC)",
                HISTO_SPECIMEN to "Breast lump (Upper outer quadrant) — FNAC smears",
                HISTO_CLINICAL to "Well-circumscribed, mobile, painless breast lump",
                HISTO_GROSS to "Aspirate yielded cellular whitish material. Four smears stained with MGG and H&E.",
                HISTO_MICROSCOPY to "Smears are moderately cellular showing cohesive staghorn-like branching monolayered sheets of benign ductal epithelial cells with interspersed myoepithelial cells, numerous bare bipolar nuclei, and fibromyxoid stromal fragments in the background. No nuclear pleomorphism or atypia.",
                HISTO_IMPRESSION to "FIBROADENOMA OF BREAST (BENIGN PROLIFERATIVE BREAST DISEASE — C2).",
                HISTO_ADVICE to "Correlate with Triple Assessment (Clinical + USG / Mammography)."
            )
        ),
        ClinicalTemplatePreset(
            id = "histo_pap_nilm",
            title = "Pap Smear — NILM (Normal)",
            subtitle = "Bethesda System negative smear",
            values = mapOf(
                HISTO_TYPE to "CERVICAL PAP SMEAR (BETHESDA)",
                HISTO_SPECIMEN to "Cervical scrape smear (Ectocervix & Endocervix) — Conventional Pap",
                HISTO_CLINICAL to "Routine cervical screening / discharge per vaginum",
                HISTO_GROSS to "Received two alcohol-fixed glass slides stained by Papanicolaou method. Satisfactory for evaluation; endocervical / transformation zone component present.",
                HISTO_MICROSCOPY to "Smears show predominantly superficial and intermediate squamous epithelial cells with normal N:C ratio and regular chromatin, admixed with benign endocervical cells and mild neutrophilic infiltrate. No koilocytosis, dysplasia, or intraepithelial lesion seen.",
                HISTO_IMPRESSION to "NEGATIVE FOR INTRAEPITHELIAL LESION OR MALIGNANCY (NILM) — MILD NON-SPECIFIC INFLAMMATION.",
                HISTO_ADVICE to "Routine follow-up screening as per clinical guidelines."
            )
        ),
        ClinicalTemplatePreset(
            id = "histo_fluid_benign",
            title = "Fluid Cytology — Benign Effusion",
            subtitle = "Pleural / Ascitic fluid cytology",
            values = mapOf(
                HISTO_TYPE to "FLUID CYTOLOGY",
                HISTO_SPECIMEN to "Pleural / Ascitic fluid — Cytospin centrifuged smears",
                HISTO_CLINICAL to "Serous effusion — rule out malignant cells",
                HISTO_GROSS to "Received 15 ml slightly turbid straw-colored fluid. Centrifuged deposit smears stained with MGG and Pap.",
                HISTO_MICROSCOPY to "Smears show reactive mesothelial cells in small clusters and singly, admixed with mature lymphocytes, macrophages, and occasional neutrophils in a proteinaceous background. No malignant cells identified.",
                HISTO_IMPRESSION to "BENIGN REACTIVE EFFUSION — NEGATIVE FOR MALIGNANT CELLS.",
                HISTO_ADVICE to "Correlate with fluid biochemistry (ADA / Protein / Sugar) and imaging."
            )
        )
    )

    fun isCultureGrowth(values: Map<String, String>): Boolean {
        val res = values[CS_RESULT].orEmpty().trim().lowercase()
        val org = values[CS_ORGANISM].orEmpty().trim()
        val anyAb = ANTIBIOTICS.any { !values[it.id].isNullOrBlank() }
        if (res.contains("no growth") || res.contains("sterile") || res.contains("negative")) {
            return anyAb && org.isNotBlank()
        }
        return res.isNotBlank() || org.isNotBlank() || anyAb
    }

    fun selectedAntibiotics(values: Map<String, String>): List<Pair<String, String>> {
        return ANTIBIOTICS.mapNotNull { ab ->
            val grade = values[ab.id].orEmpty().trim().uppercase()
            if (grade in listOf("S", "I", "R")) ab.name to grade else null
        }
    }

    fun defaultCultureRemarks(specimen: String): List<String> {
        val isUrine = specimen.contains("urine", ignoreCase = true)
        return if (isUrine) {
            listOf(
                "There may be an alteration in the growth characteristic of an organism if the Patient is under treatment with any antibiotic and if not withdrawn at least 48 hours prior to this specimen. Hence the interpretation may be done accordingly.",
                "Urine sample containing over 10^5 colonies of organism/ml is reported as significant bacteriuria."
            )
        } else {
            listOf(
                "Prior antibiotic administration may suppress bacterial growth and yield false-negative culture results. Please correlate clinically.",
                "Sensitivity Legend: S = Sensitive, I = Intermediate, R = Resistant (Kirby-Bauer Disc Diffusion Method — CLSI Guidelines)."
            )
        }
    }

    fun suggestedWidalImpression(values: Map<String, String>): String {
        val overall = values["widal_result"].orEmpty().ifBlank { WidalMatrixHelper.autoOverallResult(values) }
        return if (overall.contains("POSITIVE", ignoreCase = true)) {
            "Significant agglutinin titre (>= 1:80) detected against Salmonella antigen(s). Suggestive of Enteric Fever (Typhoid). Correlate clinically and with Blood Culture / CBC."
        } else {
            "No significant agglutinin titre (< 1:80) detected against S. Typhi or S. Paratyphi antigens. A single negative test does not rule out early infection; repeat after 5 - 7 days if fever persists."
        }
    }
}
