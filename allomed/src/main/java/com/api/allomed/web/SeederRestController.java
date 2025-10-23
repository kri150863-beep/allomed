package com.api.allomed.web;

import java.text.SimpleDateFormat;
import java.time.ZoneId;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

import com.api.allomed.enums.SpecialityEnum;
import com.api.allomed.exceptions.roles.RoleNotFoundException;
import com.api.allomed.exceptions.roles.SpecialityNotFoundException;
import com.api.allomed.repository.AchievementRepository;
import com.api.allomed.repository.EducationRepository;
import com.api.allomed.repository.ExperienceRepository;
import com.api.allomed.repository.ExpertiseRepository;
import com.api.allomed.repository.LocationRepository;
import com.api.allomed.repository.RoleRepository;
import com.api.allomed.repository.SpecialityRepository;
import com.api.allomed.repository.UserRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.api.allomed.entities.Achievement;
import com.api.allomed.entities.Education;
import com.api.allomed.entities.Experience;
import com.api.allomed.entities.Expertise;
import com.api.allomed.entities.Location;
import com.api.allomed.entities.Role;
import com.api.allomed.entities.Speciality;
import com.api.allomed.entities.User;
import com.api.allomed.enums.CountryEnum;
import com.api.allomed.enums.GenderEnum;
import com.api.allomed.enums.RoleEnum;
import com.api.allomed.services.interfaces.CountryService;
import com.api.allomed.services.interfaces.CurrencyService;
import com.api.allomed.services.interfaces.DayService;
import com.api.allomed.services.interfaces.RoleService;
import com.api.allomed.services.interfaces.SpecialityService;
import com.api.allomed.utils.MyRandom;

import jakarta.transaction.Transactional;
import net.datafaker.Faker;

@RestController
@RequestMapping("/seeders")
public class SeederRestController {

    private final UserRepository userRepository;
    private final CountryService countryService;
    private final RoleService roleService;
    private final DayService dayService;
    private final CurrencyService currencyService;
    private final RoleRepository roleRepository;
    private final SpecialityRepository specialityRepository;
    private final SpecialityService specialityService;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final Faker faker = new Faker(Locale.ENGLISH);
    private final ExpertiseRepository expertiseRepository;
    private final AchievementRepository achievementRepository;
    private final EducationRepository educationRepository;
    private final ExperienceRepository experienceRepository;
    private final LocationRepository locationRepository;

    public SeederRestController(CountryService countryService, RoleService roleService, DayService dayService,
            CurrencyService currencyService, SpecialityService specialityService,
            UserRepository userRepository, BCryptPasswordEncoder bCryptPasswordEncoder, RoleRepository roleRepository,
            SpecialityRepository specialityRepository, ExpertiseRepository expertiseRepository,
            AchievementRepository achievementRepository, EducationRepository educationRepository,
            ExperienceRepository experienceRepository, LocationRepository locationRepository) {
        this.countryService = countryService;
        this.roleService = roleService;
        this.dayService = dayService;
        this.currencyService = currencyService;
        this.specialityService = specialityService;
        this.userRepository = userRepository;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.roleRepository = roleRepository;
        this.specialityRepository = specialityRepository;
        this.expertiseRepository = expertiseRepository;
        this.achievementRepository = achievementRepository;
        this.educationRepository = educationRepository;
        this.experienceRepository = experienceRepository;
        this.locationRepository = locationRepository;

    }

    @GetMapping("/all")
    public ResponseEntity<Map<String, String>> seedAll() {

        // seed roles
        roleService.init_roles();
        // seed specialitys
        specialityService.init_speciality();
        // seed currencies
        currencyService.init_currencies();
        // seed countries
        countryService.init_countries();
        // seed days
        dayService.init_days();
        return ResponseEntity.ok(Collections.singletonMap("message", "All Seeded !"));
    }

    @GetMapping("/admin")
    public ResponseEntity<Map<String, String>> seedAmin() {

        User admin = generateUser(1, bCryptPasswordEncoder, faker, RoleEnum.ADMIN);
        Random random = new Random();
        CountryEnum[] countries = CountryEnum.values();
        admin.setCountry(countries[random.nextInt(countries.length)].getName());
        userRepository.save(admin);
        return ResponseEntity.ok(Collections.singletonMap("message", "Admin Created !"));
    }

    @Transactional
    @GetMapping("/doctors/{count}")
    public ResponseEntity<Map<String, String>> seedDoctors(@PathVariable Long count) {

        Random random = new Random();
        CountryEnum[] countries = CountryEnum.values();
        SpecialityEnum[] values = SpecialityEnum.values();

        for (int i = 0; i < count; i++) {
            User doctor = generateUser(i, bCryptPasswordEncoder, faker, RoleEnum.DOCTOR);
            doctor.setCountry(countries[random.nextInt(countries.length)].getName());
            SpecialityEnum randomSpecialityEnum = values[random.nextInt(values.length)];
            Speciality speciality = specialityRepository.findByName(randomSpecialityEnum)
                    .orElseThrow(() -> new SpecialityNotFoundException("Speciality not found"));
            doctor.setSpeciality(speciality);

            User u = userRepository.save(doctor);
            seedExpertise(u);
            seedAchievement(u);
            seedEducation(u);
            seedExperience(u);
        }
        return ResponseEntity.ok(
                Collections.singletonMap("message", count + " Doctors have been created successfully!"));
    }

    @Transactional
    @GetMapping("/patients/{count}")
    public ResponseEntity<Map<String, String>> seedPatients(@PathVariable Long count) {

        Random random = new Random();
        CountryEnum[] countries = CountryEnum.values();
        for (int i = 0; i < count; i++) {
            User patient = generateUser(i, bCryptPasswordEncoder, faker, RoleEnum.PATIENT);
            patient.setCodeUHID(MyRandom.codeUHID());
            patient.setCountry(countries[random.nextInt(countries.length)].getName());
            userRepository.save(patient);
        }
        return ResponseEntity.ok(
                Collections.singletonMap("message", count + " Patients have been created successfully!"));
    }

    @Transactional
    @GetMapping("/secretaries/{count}")
    public ResponseEntity<Map<String, String>> seedSecretaries(@PathVariable Long count) {

        Random random = new Random();
        CountryEnum[] countries = CountryEnum.values();
        for (int i = 0; i < count; i++) {
            User secretary = generateUser(i, bCryptPasswordEncoder, faker, RoleEnum.SECRETARY);
            secretary.setCountry(countries[random.nextInt(countries.length)].getName());
            userRepository.save(secretary);
        }
        return ResponseEntity.ok(
                Collections.singletonMap("message", count + " Secretaries have been created successfully!"));
    }

    private User generateUser(int i, BCryptPasswordEncoder bCryptPasswordEncoder, Faker faker, RoleEnum _role) {
        User doctor = new User();
        doctor.setFirstName(faker.name().firstName());
        doctor.setLastName(faker.name().lastName());

        // Random Gender
        doctor.setGender(faker.bool().bool() ? GenderEnum.MALE : GenderEnum.FEMALE);

        // Random Birthdate (between 20 and 60 years old)
        Date birth = faker.date().birthday(20, 60);
        doctor.setBirthdate(birth.toInstant().atZone(ZoneId.systemDefault()).toLocalDate());

        // Contact Info
        doctor.setEmail(faker.internet().emailAddress());
        doctor.setUsername(faker.name().username());
        doctor.setPassword(bCryptPasswordEncoder.encode("123456789")); // secure default password
        doctor.setEnabled(true);
        doctor.setPhone(faker.phoneNumber().cellPhone());

        // Bio
        doctor.setBio(_role + " " + (i + 1) + " registered for demo seeding");

        // Address
        doctor.setAddress(faker.address().streetAddress());
        doctor.setArea(faker.address().secondaryAddress());
        doctor.setCity(faker.address().city());
        doctor.setState(faker.address().state());
        doctor.setPostcode(faker.address().zipCode());

        // Timestamps
        doctor.setCreatedAt(new Date());
        doctor.setUpdatedAt(new Date());

        Role role = roleRepository.findByName(_role)
                .orElseThrow(() -> new RoleNotFoundException("Role not found"));
        doctor.setRole(role);

        return doctor;
    }

    private void seedExpertise(User user) {
        Expertise expertise = new Expertise();
        expertise.setName(user.getSpeciality().getDisplayName());
        expertise.setDescription(faker.lorem().sentence());
        expertise.setUser(user);
        expertise.setCreatedAt(new Date());
        expertise.setUpdatedAt(new Date());
        expertiseRepository.save(expertise);
    }

    private void seedAchievement(User user) {
        Achievement achievement = new Achievement();
        achievement.setTitle(user.getSpeciality().getDisplayName());
        achievement.setAwardedBy(faker.university().name());
        achievement.setYearArchivement(String.valueOf(faker.number().numberBetween(2000, 2025))); // Random year
        achievement.setRemark(faker.lorem().sentence());
        achievement.setUser(user);
        achievement.setCreatedAt(new Date());
        achievement.setUpdatedAt(new Date());
        achievementRepository.save(achievement);
    }

    private void seedEducation(User user) {
        Education education = new Education();
        education.setTitle(user.getSpeciality().getDisplayName());
        education.setAwardedBy(faker.university().name());
        education.setYearCertified(String.valueOf(faker.number().numberBetween(2000, 2025))); // Random year
        education.setRemark(faker.lorem().sentence());
        education.setUser(user);
        education.setCreatedAt(new Date());
        education.setUpdatedAt(new Date());
        educationRepository.save(education);
    }

    private void seedExperience(User user) {

        SimpleDateFormat sdf = new SimpleDateFormat("mm/yyyy");
        // Create Experience object
        Experience experience = new Experience();
        // Generate random dates
        Date fromDate = faker.date().past(5000, java.util.concurrent.TimeUnit.DAYS); // Past date
        Date tillDate = faker.date().between(fromDate, new Date());

        experience.setTitle(user.getSpeciality().getDisplayName()); // Example: "Senior Surgeon"
        experience.setOrganisation(faker.company().name()); // Example: "Saint Mary Hospital"
        experience.setFromDate(sdf.format(fromDate));
        experience.setTillDate(sdf.format(tillDate));
        experience.setRemark(faker.lorem().sentence());

        experience.setUser(user);
        experience.setCreatedAt(new Date());
        experience.setUpdatedAt(new Date());
        experienceRepository.save(experience);
    }

    private void seedLocation(User user) {

        Location location = new Location();

        // Fill fields with fake data
        location.setName(faker.company().name()); // e.g. hospital or clinic name
        location.setHouseNum(faker.address().buildingNumber());
        location.setArea(faker.address().streetName());
        location.setDistrict(faker.address().city());
        location.setState(faker.address().state());
        location.setPostCode(faker.address().zipCode());
        location.setCountry(faker.address().country());

        // Geolocation
        location.setLatitude(Double.parseDouble(faker.address().latitude()));
        location.setLongitude(Double.parseDouble(faker.address().longitude()));

        // Dates
        Date createdAt = faker.date().past(1000, java.util.concurrent.TimeUnit.DAYS);
        Date updatedAt = faker.date().between(createdAt, new Date());
        location.setCreatedAt(createdAt);
        location.setUpdatedAt(updatedAt);
        location.setUser(user);
        locationRepository.save(location);
    }

    @Transactional
    @GetMapping("/profile/{userId}")
    public String GetMethodName(@PathVariable Long userId) {
        User entity = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        seedExpertise(entity);
        seedAchievement(entity);
        seedEducation(entity);
        seedExperience(entity);
        seedLocation(entity);
        return "Profile seeded successfully";
    }

}
