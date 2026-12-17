package com.ecommerce.apigateway;

import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.BooleanSpec;
import org.springframework.cloud.gateway.route.builder.Buildable;
import org.springframework.cloud.gateway.route.builder.PredicateSpec;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.cloud.gateway.route.builder.UriSpec;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Function;

@Configuration
public class GatewayConfig {

	@Bean
	public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
		// STEP 1
		RouteLocatorBuilder.Builder nestedBuilder =
				builder.routes();



		// PRODUCT
		// STEP 2
		Function<PredicateSpec, Buildable<Route>> productFunction =
				new Function<PredicateSpec, Buildable<Route>>() {

					@Override
					public Buildable<Route> apply(PredicateSpec ps) {

						// STEP 3
						PredicateSpec orderedSpec = ps.order(5);

						// STEP 4
						BooleanSpec pathSpec =
								orderedSpec.path("/products/**");

						// STEP 4.5
						UriSpec uriSpec = pathSpec.filters(fn -> fn.rewritePath("^", "/api/v1"));

						// STEP 5
						Buildable<Route> productRoute =
								pathSpec.uri("lb://ecomproduct");

						// STEP 6
						return productRoute;
					}
				};

		// STEP 7
		nestedBuilder.route("product-service", productFunction);

		// USER
		Function<PredicateSpec, Buildable<Route>> userFunction = (predicateSpec -> {

			PredicateSpec orderedSpec = predicateSpec.order(7);
			BooleanSpec booleanSpec = orderedSpec.path("/users/**");
			UriSpec uriSpec = booleanSpec.filters(f -> f.rewritePath("^", "/api/v1"));
			Buildable<Route> routeBuildable = uriSpec.uri("lb://ecomuser");
			return routeBuildable;
		});
		nestedBuilder.route("user-service", userFunction);

		nestedBuilder
				.route("order-service", fnRoute ->
						fnRoute
								.order(6)

								.path("/orders/**",
										"/cart-items/**")
								.filters(fn -> fn.rewritePath("^", "/api/v1"))
								.uri("lb://ecomorder")
				)
				.route("eureka-server", fnRoute ->
						fnRoute
								.order(8)
								.path("/eureka/main")
								.filters(
										filter -> filter.setPath("/"))
								.uri("http://localhost:8761")

				)
				.route("eureka-static-resources", fnRoute ->
						fnRoute
								.order(9)
								.path("/eureka/**")
								.uri("http://localhost:8761")
				);


		RouteLocator routeLocator = nestedBuilder.build();
		return routeLocator;
	}
}
