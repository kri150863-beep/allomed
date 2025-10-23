package com.api.allomed.enums;

import lombok.Getter;

/**
 * Enumeration of medical specialties for doctors in the allomed system.
 * This enum provides a standardized list of medical specialties that can be
 * assigned to doctors to categorize their areas of expertise.
 */
@Getter
public enum SpecialityEnum {
    
    GENERAL_PRACTICE("General Practice", "Primary healthcare and family medicine", "ti-stethoscope"),
    FAMILY_MEDICINE("Family Medicine", "Comprehensive healthcare for individuals and families", "ti-users"),
    INTERNAL_MEDICINE("Internal Medicine", "Diagnosis and treatment of adult diseases", "ti-heart"),
    PEDIATRICS("Pediatrics", "Medical care for infants, children, and adolescents", "ti-baby-carriage"),
    GERIATRICS("Geriatrics", "Healthcare for elderly patients", "ti-user"),
    GENERAL_SURGERY("General Surgery", "Surgical procedures for various conditions", "ti-scissors"),
    ORTHOPEDIC_SURGERY("Orthopedic Surgery", "Surgery of bones, joints, and musculoskeletal system", "ti-bone"),
    NEUROSURGERY("Neurosurgery", "Surgery of the nervous system", "ti-brain"),
    CARDIOVASCULAR_SURGERY("Cardiovascular Surgery", "Surgery of the heart and blood vessels", "ti-heartbeat"),
    PLASTIC_SURGERY("Plastic Surgery", "Reconstructive and cosmetic surgery", "ti-mood-smile"),
    UROLOGY("Urology", "Surgery and medicine of the urinary tract and male reproductive system", "ti-droplet"),
    OPHTHALMOLOGY("Ophthalmology", "Surgery and medicine of the eye", "ti-eye"),
    OTOLARYNGOLOGY("Otolaryngology", "Surgery of ear, nose, and throat (ENT)", "ti-ear"),
    
    CARDIOLOGY("Cardiology", "Diagnosis and treatment of heart conditions", "ti-heartbeat"),
    DERMATOLOGY("Dermatology", "Diagnosis and treatment of skin conditions", "ti-gender-androgyne"),
    ENDOCRINOLOGY("Endocrinology", "Diagnosis and treatment of hormonal disorders", "ti-flask"),
    GASTROENTEROLOGY("Gastroenterology", "Diagnosis and treatment of digestive system disorders", "ti-radioactive"),
    HEMATOLOGY("Hematology", "Diagnosis and treatment of blood disorders", "ti-droplet"),
    NEPHROLOGY("Nephrology", "Diagnosis and treatment of kidney diseases", "ti-filter"),
    NEUROLOGY("Neurology", "Diagnosis and treatment of nervous system disorders", "ti-brain"),
    ONCOLOGY("Oncology", "Diagnosis and treatment of cancer", "ti-plus"),
    PULMONOLOGY("Pulmonology", "Diagnosis and treatment of lung and respiratory diseases", "ti-wind"),
    RHEUMATOLOGY("Rheumatology", "Diagnosis and treatment of autoimmune and inflammatory diseases", "ti-bone"),
    INFECTIOUS_DISEASES("Infectious Diseases", "Diagnosis and treatment of infectious diseases", "ti-bug"),
    PSYCHIATRY("Psychiatry", "Diagnosis and treatment of mental health disorders", "ti-mood-happy"),
    PSYCHOLOGY("Psychology", "Mental health counseling and therapy", "ti-dumpling"),

    OBSTETRICS_GYNECOLOGY("Obstetrics & Gynecology", "Women's reproductive health and childbirth", "ti-woman"),

    EMERGENCY_MEDICINE("Emergency Medicine", "Acute care and emergency treatment", "ti-ambulance"),
    CRITICAL_CARE("Critical Care", "Intensive care for critically ill patients", "ti-alert-triangle"),
    ANESTHESIOLOGY("Anesthesiology", "Anesthesia and perioperative care", "ti-cloud"),
    
    RADIOLOGY("Radiology", "Medical imaging and diagnostic procedures", "ti-device-desktop-analytics"),
    PATHOLOGY("Pathology", "Laboratory diagnosis of diseases", "ti-microscope"),
    NUCLEAR_MEDICINE("Nuclear Medicine", "Nuclear imaging and therapy", "ti-atom"),
    
    REHABILITATION_MEDICINE("Rehabilitation Medicine", "Physical medicine and rehabilitation", "ti-wheelchair"),
    SPORTS_MEDICINE("Sports Medicine", "Treatment of sports-related injuries", "ti-olympics"),
    OCCUPATIONAL_MEDICINE("Occupational Medicine", "Workplace health and safety", "ti-briefcase"),
    PREVENTIVE_MEDICINE("Preventive Medicine", "Disease prevention and health promotion", "ti-shield-check"),
    PAIN_MANAGEMENT("Pain Management", "Chronic and acute pain treatment", "ti-pill"),
    PALLIATIVE_CARE("Palliative Care", "Comfort care for serious illnesses", "ti-heart-handshake"),
    
    DENTISTRY("Dentistry", "Oral health and dental care", "ti-dental"),
    ORTHODONTICS("Orthodontics", "Teeth alignment and bite correction", "ti-braces"),
    ORAL_SURGERY("Oral Surgery", "Surgical procedures of the mouth and jaw", "ti-building-hospital"),
    PERIODONTICS("Periodontics", "Treatment of gum diseases", "ti-asset"),
    ENDODONTICS("Endodontics", "Root canal therapy", "ti-device-nintendo"),

    VETERINARY_MEDICINE("Veterinary Medicine", "Animal health and medical care", "ti-paw"),

    ACUPUNCTURE("Acupuncture", "Traditional Chinese medicine with needle therapy", "ti-needle"),
    HOMEOPATHY("Homeopathy", "Alternative medicine using highly diluted substances", "ti-droplet-half"),
    NATUROPATHY("Naturopathy", "Natural and holistic healing approaches", "ti-leaf"),
    CHIROPRACTIC("Chiropractic", "Spinal manipulation and musculoskeletal treatment", "timeline-event-plus");

    private final String displayName;
    private final String description;
    private final String icon;

    SpecialityEnum(String displayName, String description, String icon) {
        this.displayName = displayName;
        this.description = description;
        this.icon = icon;
    }

}
