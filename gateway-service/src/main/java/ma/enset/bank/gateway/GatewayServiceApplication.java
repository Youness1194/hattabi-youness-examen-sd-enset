package ma.enset.bank.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

@SpringBootApplication
public class GatewayServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(GatewayServiceApplication.class, args);
	}

	@Bean
	RouteLocator routes(RouteLocatorBuilder b) {
		return b.routes()
				.route("beneficiary",
						r -> r.path("/beneficiary-service/**").filters(f -> f.stripPrefix(1))
								.uri("lb://beneficiary-service"))
				.route("transfer",
						r -> r.path("/transfer-service/**").filters(f -> f.stripPrefix(1)).uri("lb://transfer-service"))
				.route("chatbot",
						r -> r.path("/chatbot-service/**").filters(f -> f.stripPrefix(1)).uri("lb://chatbot-service"))
				.build();
	}

	@Bean
	@Order(Ordered.HIGHEST_PRECEDENCE)
	CorsWebFilter cors() {
		var c = new CorsConfiguration();
		c.addAllowedOrigin("*");
		c.addAllowedMethod("*");
		c.addAllowedHeader("*");
		var src = new UrlBasedCorsConfigurationSource();
		src.registerCorsConfiguration("/**", c);
		return new CorsWebFilter(src);
	}
}
