package com.homelyhaat.aiassist.web.filter;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.evxperio.auth.common.filter.BaseJwtCookieAuthenticationFilter;

@Component
@Order(1)
public class JwtCookieAuthenticationFilter extends BaseJwtCookieAuthenticationFilter {
}
