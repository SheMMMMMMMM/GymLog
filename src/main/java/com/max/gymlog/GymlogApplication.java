package com.max.gymlog;

import com.max.gymlog.config.GymLogConfigService;
import com.max.gymlog.formatter.WorkoutFormatter;
import com.max.gymlog.notification.NotificationService;
import com.max.gymlog.service.UserService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import tools.jackson.databind.ObjectMapper;

import java.util.logging.Logger;

@SpringBootApplication
public class GymlogApplication {

	public static void main(String[] args) {
		Logger log = Logger.getLogger(GymlogApplication.class.getName());
		log.info("GymlogApplication started");
		ConfigurableApplicationContext context = SpringApplication.run(GymlogApplication.class, args);
		ObjectMapper mapper = new ObjectMapper();
		WorkoutFormatter workoutFormatter = context.getBean(WorkoutFormatter.class);
		String json = mapper.writeValueAsString(workoutFormatter);
		workoutFormatter.format("CHEST");
		System.out.println(json);
		WorkoutFormatter workoutFormatter2 = context.getBean(WorkoutFormatter.class);
		System.out.println(workoutFormatter.equals(workoutFormatter2));

		NotificationService service  = context.getBean(NotificationService.class);
		service.send("Workout created");

		GymLogConfigService gymLogConfigService = context.getBean(GymLogConfigService.class);
		gymLogConfigService.printSpringConfiguration();

		UserService userService = context.getBean(UserService.class);
		userService.testAop();



	}

}
