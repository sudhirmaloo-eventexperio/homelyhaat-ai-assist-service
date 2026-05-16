package com.homelyhaat.aiassist.web.filter;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.evxperio.auth.common.filter.BaseJwtAuthenticationFilter;

@Component
@Order(2)
public class JwtAuthenticationFilter extends BaseJwtAuthenticationFilter {
}
