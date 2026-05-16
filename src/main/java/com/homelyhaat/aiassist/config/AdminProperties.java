package com.homelyhaat.aiassist.config;

import java.util.Collections;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Same contract as backend-core {@code admin.phone-numbers} / {@code ADMIN_PHONE_NUMBERS}.
 */
@ConfigurationProperties(prefix = "admin")
public class AdminProperties {

    private List<String> phoneNumbers = Collections.emptyList();

    public List<String> getPhoneNumbers() {
        return phoneNumbers;
    }

    public void setPhoneNumbers(List<String> phoneNumbers) {
        this.phoneNumbers = phoneNumbers != null ? phoneNumbers : Collections.emptyList();
    }

    public boolean isAdminByPhone(String phoneCountryCode, String phoneNumber) {
        if (phoneNumbers.isEmpty()) {
            return false;
        }
        String digits = digitsOnly((phoneCountryCode != null ? phoneCountryCode : "")
                + (phoneNumber != null ? phoneNumber : ""));
        if (digits.isEmpty()) {
            return false;
        }
        for (String configured : phoneNumbers) {
            String configuredDigits = digitsOnly(configured);
            if (!configuredDigits.isEmpty() && configuredDigits.equals(digits)) {
                return true;
            }
        }
        return false;
    }

    private static String digitsOnly(String s) {
        return s == null ? "" : s.trim().replaceAll("\\D", "");
    }
}
