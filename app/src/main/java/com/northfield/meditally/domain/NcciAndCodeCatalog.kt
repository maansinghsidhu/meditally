package com.northfield.meditally.domain

/** Offline reference catalog of common CPT, HCPCS, CDT codes and NCCI-style bundling rules. */
object NcciAndCodeCatalog {

    /** Codes that normally represent a single encounter or complete diagnostic session per visit. */
    val singleEncounterCodes: Set<String> = setOf(
        "99281", "99282", "99283", "99284", "99285",
        "99202", "99203", "99204", "99205",
        "99211", "99212", "99213", "99214", "99215",
        "80053", "80048", "85025", "93000", "71046",
        "D0120", "D0140", "D0150", "D0210", "D1110",
    )

    /** Emergency, anesthesia, radiology, and lab code prefixes protected from OON balance billing. */
    fun isNoSurprisesProtectedCode(rawCode: String): Boolean {
        val code = rawCode.trim().uppercase()
        if (code in setOf("99281", "99282", "99283", "99284", "99285", "99291")) return true
        val numeric = code.toIntOrNull() ?: return false
        return numeric in 100..1999 || numeric in 70010..79999 || numeric in 80047..89398
    }

    /** NCCI-style unbundling table: billing both codes on the same date typically double-bills. */
    val ncciRules: List<NcciRule> = listOf(
        NcciRule(
            primaryCode = "80053",
            componentCode = "80048",
            rationale = "Comprehensive Metabolic Panel (80053) already includes all Basic Metabolic " +
                "Panel (80048) analytes.",
        ),
        NcciRule(
            primaryCode = "80053",
            componentCode = "84132",
            rationale = "Serum potassium (84132) is bundled inside Comprehensive Metabolic Panel (80053).",
        ),
        NcciRule(
            primaryCode = "80053",
            componentCode = "82565",
            rationale = "Serum creatinine (82565) is bundled inside Comprehensive Metabolic Panel (80053).",
        ),
        NcciRule(
            primaryCode = "93000",
            componentCode = "93005",
            rationale = "Complete 12-lead ECG (93000) includes both tracing (93005) and interpretation.",
        ),
        NcciRule(
            primaryCode = "93000",
            componentCode = "93010",
            rationale = "Complete 12-lead ECG (93000) already includes physician interpretation (93010).",
        ),
        NcciRule(
            primaryCode = "71046",
            componentCode = "71045",
            rationale = "Two-view chest X-ray (71046) supersedes single-view chest X-ray (71045) for the same exam.",
        ),
        NcciRule(
            primaryCode = "99284",
            componentCode = "99283",
            rationale = "Only one Emergency Department E&M level should be billed per encounter.",
        ),
        NcciRule(
            primaryCode = "99285",
            componentCode = "99284",
            rationale = "Only one Emergency Department E&M level should be billed per encounter.",
        ),
        NcciRule(
            primaryCode = "85025",
            componentCode = "85027",
            rationale = "CBC with automated differential (85025) includes the base CBC panel (85027).",
        ),
        NcciRule(
            primaryCode = "29881",
            componentCode = "29877",
            rationale = "Knee meniscectomy (29881) bundles chondroplasty (29877) in the same compartment.",
        ),
        NcciRule(
            primaryCode = "D0210",
            componentCode = "D0274",
            rationale = "Dental full-mouth X-ray series (D0210) already includes bitewing images (D0274).",
        ),
        NcciRule(
            primaryCode = "D4341",
            componentCode = "D1110",
            rationale = "Periodontal scaling & root planing (D4341) should not be billed alongside " +
                "routine cleaning (D1110) on the same date.",
        ),
    )

    val medicalCodes: List<MedicalCodeEntry> = listOf(
        MedicalCodeEntry(
            code = "99281",
            system = CodeSystem.CPT,
            category = "Emergency",
            title = "ED Visit Level 1 (Self-Limited)",
            plainEnglish = "Lowest-acuity emergency room evaluation for minor issues with minimal testing.",
            typicalAllowedMinCents = 8500,
            typicalAllowedMaxCents = 19500,
            commonErrorTip = "Check if facility fee was billed separately at a higher level than clinician note.",
        ),
        MedicalCodeEntry(
            code = "99283",
            system = CodeSystem.CPT,
            category = "Emergency",
            title = "ED Visit Level 3 (Low-Moderate)",
            plainEnglish = "Emergency visit with straightforward exam, X-ray, or basic lab work.",
            typicalAllowedMinCents = 18000,
            typicalAllowedMaxCents = 42000,
            commonErrorTip = "Verify only one ER E&M level appears per admission date.",
        ),
        MedicalCodeEntry(
            code = "99284",
            system = CodeSystem.CPT,
            category = "Emergency",
            title = "ED Visit Level 4 (Moderate-High)",
            plainEnglish = "Emergency room evaluation with multiple diagnostic tests, IV meds, or CT imaging.",
            typicalAllowedMinCents = 34000,
            typicalAllowedMaxCents = 78000,
            commonErrorTip = "Commonly upcoded to 99285 or duplicated across facility and physician bills.",
        ),
        MedicalCodeEntry(
            code = "99285",
            system = CodeSystem.CPT,
            category = "Emergency",
            title = "ED Visit Level 5 (High Complexity)",
            plainEnglish = "Highest-severity emergency evaluation requiring urgent multi-system stabilization.",
            typicalAllowedMinCents = 54000,
            typicalAllowedMaxCents = 125000,
            commonErrorTip = "Request clinical chart notes if billed without CT/MRI, IV drips, or acute risk.",
        ),
        MedicalCodeEntry(
            code = "99213",
            system = CodeSystem.CPT,
            category = "Outpatient",
            title = "Established Clinic Visit (20-29 min)",
            plainEnglish = "Standard follow-up appointment with a doctor or nurse practitioner.",
            typicalAllowedMinCents = 8500,
            typicalAllowedMaxCents = 16500,
            commonErrorTip = "Preventive annual physicals should not also bill 99213 unless a separate " +
                "acute issue was addressed.",
        ),
        MedicalCodeEntry(
            code = "99214",
            system = CodeSystem.CPT,
            category = "Outpatient",
            title = "Established Clinic Visit (30-39 min)",
            plainEnglish = "Detailed follow-up visit managing two or more chronic conditions or prescription changes.",
            typicalAllowedMinCents = 12500,
            typicalAllowedMaxCents = 23000,
            commonErrorTip = "Confirm visit notes document moderate decision-making or 30+ minutes spent.",
        ),
        MedicalCodeEntry(
            code = "99203",
            system = CodeSystem.CPT,
            category = "Outpatient",
            title = "New Patient Clinic Visit (30-44 min)",
            plainEnglish = "Initial outpatient consultation for a new patient with low-complexity workup.",
            typicalAllowedMinCents = 11500,
            typicalAllowedMaxCents = 21500,
            commonErrorTip = "Only applies if you have not seen any clinician in that group within 3 years.",
        ),
        MedicalCodeEntry(
            code = "99395",
            system = CodeSystem.CPT,
            category = "Preventive",
            title = "Preventive Annual Exam (18-39 yrs)",
            plainEnglish = "Routine yearly wellness physical covered at $0 cost-share by most ACA plans.",
            typicalAllowedMinCents = 14000,
            typicalAllowedMaxCents = 26000,
            commonErrorTip = "In-network preventive visits should have $0 copay/deductible.",
        ),
        MedicalCodeEntry(
            code = "80053",
            system = CodeSystem.CPT,
            category = "Laboratory",
            title = "Comprehensive Metabolic Panel (CMP)",
            plainEnglish = "14-test blood chemistry panel checking liver, kidney, glucose, and electrolytes.",
            typicalAllowedMinCents = 1400,
            typicalAllowedMaxCents = 4800,
            commonErrorTip = "Never pay for 80048, 84132, or 82565 billed separately on the same day.",
        ),
        MedicalCodeEntry(
            code = "80048",
            system = CodeSystem.CPT,
            category = "Laboratory",
            title = "Basic Metabolic Panel (BMP)",
            plainEnglish = "8-test blood panel covering electrolytes, glucose, and kidney function.",
            typicalAllowedMinCents = 1100,
            typicalAllowedMaxCents = 3500,
            commonErrorTip = "Bundled inside 80053 (CMP) if both appear on the same date.",
        ),
        MedicalCodeEntry(
            code = "85025",
            system = CodeSystem.CPT,
            category = "Laboratory",
            title = "Complete Blood Count w/ Differential",
            plainEnglish = "Standard blood test measuring red cells, white cells, platelets, and differential.",
            typicalAllowedMinCents = 1000,
            typicalAllowedMaxCents = 3200,
            commonErrorTip = "Should not appear alongside 85027 on the same specimen.",
        ),
        MedicalCodeEntry(
            code = "84443",
            system = CodeSystem.CPT,
            category = "Laboratory",
            title = "TSH Thyroid Stimulating Hormone",
            plainEnglish = "Blood test screening thyroid hormone levels.",
            typicalAllowedMinCents = 1800,
            typicalAllowedMaxCents = 5500,
            commonErrorTip = "Compare hospital lab charge vs standalone quest/labcorp allowed rate.",
        ),
        MedicalCodeEntry(
            code = "36415",
            system = CodeSystem.CPT,
            category = "Laboratory",
            title = "Routine Venipuncture (Blood Draw)",
            plainEnglish = "Needle blood draw charge to collect laboratory specimens.",
            typicalAllowedMinCents = 300,
            typicalAllowedMaxCents = 1500,
            commonErrorTip = "Many insurers bundle venipuncture into the office visit or lab panel.",
        ),
        MedicalCodeEntry(
            code = "93000",
            system = CodeSystem.CPT,
            category = "Cardiology",
            title = "Electrocardiogram (ECG) Complete",
            plainEnglish = "Complete 12-lead heart rhythm tracing including doctor interpretation.",
            typicalAllowedMinCents = 2200,
            typicalAllowedMaxCents = 6500,
            commonErrorTip = "Cannot be billed together with 93005 (tracing only) or 93010 (reading only).",
        ),
        MedicalCodeEntry(
            code = "93005",
            system = CodeSystem.CPT,
            category = "Cardiology",
            title = "ECG Tracing Only (Technical)",
            plainEnglish = "Technical ECG strip recording without physician interpretation.",
            typicalAllowedMinCents = 1200,
            typicalAllowedMaxCents = 4000,
            commonErrorTip = "Unbundled if 93000 is already billed for the same test.",
        ),
        MedicalCodeEntry(
            code = "93010",
            system = CodeSystem.CPT,
            category = "Cardiology",
            title = "ECG Interpretation & Report Only",
            plainEnglish = "Cardiologist/ER doctor professional fee for reading an ECG strip.",
            typicalAllowedMinCents = 1000,
            typicalAllowedMaxCents = 3000,
            commonErrorTip = "Unbundled if 93000 is already billed for the same test.",
        ),
        MedicalCodeEntry(
            code = "71046",
            system = CodeSystem.CPT,
            category = "Radiology",
            title = "Chest X-Ray, 2 Views",
            plainEnglish = "Front and side chest radiograph to inspect lungs, ribs, and heart silhouette.",
            typicalAllowedMinCents = 3500,
            typicalAllowedMaxCents = 11500,
            commonErrorTip = "Should not also list 71045 (1-view) on the same imaging study.",
        ),
        MedicalCodeEntry(
            code = "70450",
            system = CodeSystem.CPT,
            category = "Radiology",
            title = "CT Head/Brain Without Contrast",
            plainEnglish = "Non-contrast computed tomography scan of the head.",
            typicalAllowedMinCents = 15000,
            typicalAllowedMaxCents = 48000,
            commonErrorTip = "Protected by No Surprises Act if ordered by an out-of-network ER radiologist.",
        ),
        MedicalCodeEntry(
            code = "74177",
            system = CodeSystem.CPT,
            category = "Radiology",
            title = "CT Abdomen & Pelvis w/ Contrast",
            plainEnglish = "Combined abdominal and pelvic CT scan using IV contrast dye.",
            typicalAllowedMinCents = 29000,
            typicalAllowedMaxCents = 82000,
            commonErrorTip = "Watch for separate 74150/72192 billing instead of combined code 74177.",
        ),
        MedicalCodeEntry(
            code = "73721",
            system = CodeSystem.CPT,
            category = "Radiology",
            title = "MRI Lower Extremity Joint w/o Contrast",
            plainEnglish = "Detailed MRI scan of knee, ankle, or hip without contrast dye.",
            typicalAllowedMinCents = 28000,
            typicalAllowedMaxCents = 76000,
            commonErrorTip = "Hospital outpatient MRI often charges 3x-5x freestanding imaging centers.",
        ),
        MedicalCodeEntry(
            code = "96374",
            system = CodeSystem.CPT,
            category = "Infusion",
            title = "IV Push, Single or Initial Drug",
            plainEnglish = "Intravenous injection of medication given directly into an IV line.",
            typicalAllowedMinCents = 4500,
            typicalAllowedMaxCents = 14000,
            commonErrorTip = "Verify drug supply HCPCS J-code wasn't billed twice for one dose.",
        ),
        MedicalCodeEntry(
            code = "96360",
            system = CodeSystem.CPT,
            category = "Infusion",
            title = "IV Hydration Infusion (31-60 min)",
            plainEnglish = "First hour of intravenous saline or hydration fluids.",
            typicalAllowedMinCents = 5500,
            typicalAllowedMaxCents = 16000,
            commonErrorTip = "Cannot bill hydration if primary infusion was only for medication delivery.",
        ),
        MedicalCodeEntry(
            code = "J1100",
            system = CodeSystem.HCPCS,
            category = "Medication",
            title = "Dexamethasone Sodium Phosphate (1 mg)",
            plainEnglish = "Injectable corticosteroid medication billed per 1 mg unit.",
            typicalAllowedMinCents = 200,
            typicalAllowedMaxCents = 1200,
            commonErrorTip = "Check unit count! Hospitals often bill vials instead of exact mg units.",
        ),
        MedicalCodeEntry(
            code = "J2405",
            system = CodeSystem.HCPCS,
            category = "Medication",
            title = "Ondansetron (Zofran) Injection, 1 mg",
            plainEnglish = "Anti-nausea IV medication billed per 1 mg administered.",
            typicalAllowedMinCents = 200,
            typicalAllowedMaxCents = 1500,
            commonErrorTip = "Standard 4 mg dose = 4 units; flag if billed as 40+ units or inflated markup.",
        ),
        MedicalCodeEntry(
            code = "A0427",
            system = CodeSystem.HCPCS,
            category = "Ambulance",
            title = "ALS Emergency Ambulance Transport",
            plainEnglish = "Advanced Life Support emergency ground ambulance response.",
            typicalAllowedMinCents = 48000,
            typicalAllowedMaxCents = 145000,
            commonErrorTip = "Paired with A0425 mileage units; verify loaded miles match actual distance.",
        ),
        MedicalCodeEntry(
            code = "D0120",
            system = CodeSystem.CDT,
            category = "Dental Exam",
            title = "Periodic Oral Evaluation",
            plainEnglish = "Routine 6-month dental checkup for an established patient.",
            typicalAllowedMinCents = 4500,
            typicalAllowedMaxCents = 8500,
            commonErrorTip = "Most plans cover two periodic exams per 12 months at 100% in-network.",
        ),
        MedicalCodeEntry(
            code = "D0150",
            system = CodeSystem.CDT,
            category = "Dental Exam",
            title = "Comprehensive Oral Evaluation",
            plainEnglish = "Full initial dental exam for a new patient or major periodontal baseline.",
            typicalAllowedMinCents = 6500,
            typicalAllowedMaxCents = 12000,
            commonErrorTip = "Should not be billed every 6 months when D0120 applies.",
        ),
        MedicalCodeEntry(
            code = "D0210",
            system = CodeSystem.CDT,
            category = "Dental X-Ray",
            title = "Intraoral Complete Series (FMX)",
            plainEnglish = "Full-mouth set of 14-20 dental X-rays, usually once every 3-5 years.",
            typicalAllowedMinCents = 9500,
            typicalAllowedMaxCents = 17500,
            commonErrorTip = "Includes bitewings (D0274); flag if D0274 is billed on the same visit.",
        ),
        MedicalCodeEntry(
            code = "D0274",
            system = CodeSystem.CDT,
            category = "Dental X-Ray",
            title = "Bitewings — Four Radiographs",
            plainEnglish = "Four cavity-detecting side X-rays of upper and lower back teeth.",
            typicalAllowedMinCents = 5500,
            typicalAllowedMaxCents = 9500,
            commonErrorTip = "Bundled if D0210 full-mouth series was taken on the same date.",
        ),
        MedicalCodeEntry(
            code = "D1110",
            system = CodeSystem.CDT,
            category = "Dental Preventive",
            title = "Prophylaxis — Adult Cleaning",
            plainEnglish = "Routine preventive scaling and polishing above the gumline.",
            typicalAllowedMinCents = 8000,
            typicalAllowedMaxCents = 13500,
            commonErrorTip = "Cannot be billed alongside deep cleaning (D4341) on the same service date.",
        ),
        MedicalCodeEntry(
            code = "D2392",
            system = CodeSystem.CDT,
            category = "Dental Restorative",
            title = "Resin Composite Filling, 2 Surfaces (Posterior)",
            plainEnglish = "Tooth-colored filling covering two surfaces of a back molar or premolar.",
            typicalAllowedMinCents = 14500,
            typicalAllowedMaxCents = 28500,
            commonErrorTip = "Check if insurer downgraded composite reimbursement to amalgam (D2150) rate.",
        ),
        MedicalCodeEntry(
            code = "D2740",
            system = CodeSystem.CDT,
            category = "Dental Crown",
            title = "Crown — Porcelain / Ceramic",
            plainEnglish = "Full-coverage ceramic dental crown restoring a fractured or root-canaled tooth.",
            typicalAllowedMinCents = 85000,
            typicalAllowedMaxCents = 145000,
            commonErrorTip = "Watch for separate temporary crown or unapproved core buildup charges.",
        ),
        MedicalCodeEntry(
            code = "D4341",
            system = CodeSystem.CDT,
            category = "Dental Perio",
            title = "Periodontal Scaling & Root Planing (4+ teeth/quad)",
            plainEnglish = "Deep gum cleaning below the gumline for one quadrant of the mouth.",
            typicalAllowedMinCents = 19500,
            typicalAllowedMaxCents = 34000,
            commonErrorTip = "Verify pocket-depth charting justifies deep cleaning vs D1110 routine prophy.",
        ),
    )

    /** Searches offline CPT/HCPCS/CDT dictionary by code prefix, title, or plain-English keyword. */
    fun search(query: String, systemFilter: CodeSystem? = null): List<MedicalCodeEntry> {
        val trimmed = query.trim().lowercase()
        return medicalCodes.filter { entry ->
            val matchesSystem = systemFilter == null || entry.system == systemFilter
            val matchesQuery = trimmed.isEmpty() ||
                entry.code.lowercase().contains(trimmed) ||
                entry.title.lowercase().contains(trimmed) ||
                entry.plainEnglish.lowercase().contains(trimmed) ||
                entry.category.lowercase().contains(trimmed)
            matchesSystem && matchesQuery
        }
    }

    /** Finds a dictionary entry for exact code, or null if custom/unknown. */
    fun findByCode(code: String): MedicalCodeEntry? {
        val normalized = code.trim().uppercase()
        return medicalCodes.firstOrNull { it.code.equals(normalized, ignoreCase = true) }
    }

    /** Evaluates whether two billing codes conflict under NCCI-style bundling rules. */
    fun checkPairConflict(codeA: String, codeB: String): NcciRule? {
        val a = codeA.trim().uppercase()
        val b = codeB.trim().uppercase()
        if (a.isEmpty() || b.isEmpty() || a == b) return null
        return ncciRules.firstOrNull {
            (it.primaryCode == a && it.componentCode == b) ||
                (it.primaryCode == b && it.componentCode == a)
        }
    }
}
