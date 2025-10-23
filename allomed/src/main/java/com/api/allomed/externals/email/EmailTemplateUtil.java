package com.api.allomed.externals.email;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import com.api.allomed.configs.AppConfig;
import com.api.allomed.dtos.AppointmentDTO;

@Component
public class EmailTemplateUtil {

    private final TemplateEngine templateEngine;
    private final String BASE_URL;

    public EmailTemplateUtil(TemplateEngine templateEngine, AppConfig appConfig) {
        this.templateEngine = templateEngine;
        this.BASE_URL = appConfig.getBaseUrl();
    }

    public String sendEmailConfirmPassword(String username, String code) {

        Context context = new Context();
        context.setVariable("username", username);
        context.setVariable("code", code);

        // Load and process HTML template
        return templateEngine.process("mail-code", context);
    }

    public String sendEmailResetPassword(String resetLink) {

        Context context = new Context();
        context.setVariable("resetLink", resetLink);

        // Load and process HTML template
        return templateEngine.process("mail-reset-password", context);
    }

    public String sendEmailThanks(AppointmentDTO appointmentDTO) {

        Date startTimeDate = appointmentDTO.getStartTime();
        LocalDateTime startTime = startTimeDate.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE dd MMM HH:mm");
        String formattedStartTime = startTime.format(formatter);

        String bookingStatusLink = BASE_URL + "/hospital/appointments";
        String phone = "1234567890";

        Context context = new Context();
        context.setVariable("firstName", appointmentDTO.getApplicant().getFirstName());
        context.setVariable("lastName", appointmentDTO.getApplicant().getLastName());

        context.setVariable("providerFirstName", appointmentDTO.getProvider().getFirstName());
        context.setVariable("providerLastName", appointmentDTO.getProvider().getLastName());
        context.setVariable("speciality", appointmentDTO.getProvider().getSpeciality().getName());

        context.setVariable("startTime", formattedStartTime);
        context.setVariable("fee", appointmentDTO.getFee());
        context.setVariable("currency", appointmentDTO.getCurrency());

        context.setVariable("locationName", appointmentDTO.getLocation().getName());
        context.setVariable("locationArea", appointmentDTO.getLocation().getArea());
        context.setVariable("locationCity", appointmentDTO.getLocation().getState());
        context.setVariable("locationCountry", appointmentDTO.getLocation().getCountry());

        context.setVariable("bookingStatusLink", bookingStatusLink);
        context.setVariable("providerPhone", phone);

        // Load and process HTML template
        return templateEngine.process("mail-thank", context);
    }

    public String sendEmailAlertAppointment(AppointmentDTO appointmentDTO, String sName) {

        Date startTimeDate = appointmentDTO.getStartTime();
        LocalDateTime startTime = startTimeDate.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE dd MMM HH:mm");
        String formattedStartTime = startTime.format(formatter);
        String bookingStatusLink = BASE_URL + "/hospital/appointments";

        Context context = new Context();

        String doctorName = "Dr. " + appointmentDTO.getProvider().getFirstName() + " "
                + appointmentDTO.getProvider().getLastName();
        String secretaryName = sName != null ? "Mr./Mme. " + sName : null;

        String head = sName != null
                ? "Hello %s,\n\nA new appointment request has been submitted for %s.\n".formatted(
                secretaryName, doctorName)
                : String.format("Hello %s,\n\nYou've received a new appointment request from %s %s.\n",
                        doctorName, appointmentDTO.getApplicant().getFirstName(),
                        appointmentDTO.getApplicant().getLastName());

        context.setVariable("head", head);

        context.setVariable("patientFirstName", appointmentDTO.getApplicant().getFirstName());
        context.setVariable("patientLastName", appointmentDTO.getApplicant().getLastName());

        context.setVariable("startTime", formattedStartTime);
        context.setVariable("fee", appointmentDTO.getFee());
        context.setVariable("currency", appointmentDTO.getCurrency());

        context.setVariable("bookingStatusLink", bookingStatusLink);
        context.setVariable("applicantPhone", appointmentDTO.getApplicant().getPhone());

        // Load and process HTML template
        return templateEngine.process("mail-alert-appointment", context);
    }
}
