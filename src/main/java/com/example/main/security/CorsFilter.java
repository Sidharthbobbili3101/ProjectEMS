package com.example.main.security;


import java.io.IOException;


import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.core.Ordered;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@WebFilter("/*")
@Order(Ordered.HIGHEST_PRECEDENCE)

public class CorsFilter {

	 // implements Filter
	// @Override
	// public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
	// 		throws IOException, ServletException {

	// 	HttpServletRequest httpServletRequest = (HttpServletRequest) request;
	// 	HttpServletResponse httpServletResponse = (HttpServletResponse) response;
		
	// 	////

	// 	// Allow origins
	// 	httpServletResponse.setHeader("Access-Control-Allow-Origin", "*");

	// 	// Allow methods
	// 	httpServletResponse.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS, PATCH");

	// 	// Allow headers
	// 	httpServletResponse.setHeader("Access-Control-Allow-Headers",
	// 			"Content-Type, Authorization, Accept, Origin, X-Requested-With");

 //         httpServletResponse.setHeader("Access-Control-Expose-Headers", "Location");
	// 	// Max age
	// 	httpServletResponse.setHeader("Access-Control-Max-Age", "3600");

	// 	if ("OPTIONS".equalsIgnoreCase(httpServletRequest.getMethod())) {
	// 		// Handle preflight requests
	// 		httpServletResponse.setStatus(HttpServletResponse.SC_OK);
	// 	} else {
	// 		// Pass the request along the filter chain
	// 		chain.doFilter(request, response);
	// 	}
	// }

	// @Override
	// public void init(FilterConfig filterConfig) throws ServletException {
	// }

	// @Override
	// public void destroy() {
	// }


	@Bean
  public FilterRegistrationBean<CorsFilter> corsFilter() {
    CorsConfiguration corsConfiguration = new CorsConfiguration();
    corsConfiguration.setAllowCredentials(true);
    corsConfiguration.setAllowedOrigins("*");
    corsConfiguration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE"));
    corsConfiguration.setAllowedHeaders(Arrays.asList("Content-Type", "Authorization"," Accept","Origin","X-Requested-With"));
    
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", corsConfiguration);
    
    FilterRegistrationBean<CorsFilter> bean = new FilterRegistrationBean<>(new CorsFilter(source));
    bean.setOrder(Ordered.HIGHEST_PRECEDENCE);
    return bean;
  }
}

