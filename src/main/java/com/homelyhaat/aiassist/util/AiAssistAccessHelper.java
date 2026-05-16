package com.homelyhaat.aiassist.util;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.evxperio.common.dto.RequestHeader;
import com.evxperio.common.util.CommonUtil;
import com.homelyhaat.common.exception.BadDataException;

@Component
public class AiAssistAccessHelper {

    private final CommonUtil commonUtil;

    public AiAssistAccessHelper(CommonUtil commonUtil) {
        this.commonUtil = commonUtil;
    }

    public UUID requireSellerPersonId(RequestHeader requestHeader) throws BadDataException {
        String personIdStr = commonUtil.getPersonIdFromRequestHeader(requestHeader);
        if (personIdStr == null || personIdStr.isBlank()) {
            throw new BadDataException("Authentication required");
        }
        try {
            return UUID.fromString(personIdStr.trim());
        } catch (IllegalArgumentException e) {
            throw new BadDataException("Invalid person id in token");
        }
    }
}
