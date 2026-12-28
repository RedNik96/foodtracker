package de.nikdev.foodtracker;

import org.springframework.boot.SpringApplication;

/** Starts the application for local development, backed by a throwaway Postgres container. */
public class TestFoodtrackerApplication {

	public static void main(String[] args) {
		SpringApplication.from(FoodtrackerApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
