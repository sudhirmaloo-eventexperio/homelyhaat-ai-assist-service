package com.homelyhaat.aiassist.service;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.evxperio.common.dto.RequestHeader;
import com.evxperio.common.logging.CommonLogger;
import com.evxperio.common.util.CommonUtil;
import com.homelyhaat.aiassist.config.AdminProperties;
import com.homelyhaat.auth.entity.Person;
import com.homelyhaat.auth.repository.PersonRepository;

@Service
public class AdminPhoneAuthService {

    private static final CommonLogger logger = new CommonLogger(AdminPhoneAuthService.class);

    private final CommonUtil commonUtil;
    private final AdminProperties adminProperties;
    private final PersonRepository personRepository;

    public AdminPhoneAuthService(CommonUtil commonUtil,
                                 AdminProperties adminProperties,
                                 PersonRepository personRepository) {
        this.commonUtil = commonUtil;
        this.adminProperties = adminProperties;
        this.personRepository = personRepository;
    }

    public boolean isAdminCaller(RequestHeader requestHeader) {
        if (requestHeader == null) {
            return false;
        }
        String personIdStr = commonUtil.getPersonIdFromRequestHeader(requestHeader);
        if (personIdStr == null || personIdStr.isBlank()) {
            return false;
        }
        try {
            UUID personId = UUID.fromString(personIdStr.trim());
            Optional<Person> personOpt = personRepository.findById(personId);
            if (personOpt.isEmpty()) {
                return false;
            }
            Person person = personOpt.get();
            boolean admin = adminProperties.isAdminByPhone(person.getPhoneCountryCode(), person.getPhoneNumber());
            if (admin) {
                logger.info("Admin phone matched for AI assist bypass - personId: {}", personId);
            }
            return admin;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
