package com.ashwinkumard.SpringJDBCDemo;

import com.ashwinkumard.SpringJDBCDemo.model.Alien;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

@SpringBootApplication
public class SpringJdbcDemoApplication {

	public static void main(String[] args) {
		ApplicationContext context =  SpringApplication.run(SpringJdbcDemoApplication.class, args);

		Alien a1 = context.getBean(Alien.class);
		a1.setId(111);
		a1.setName("Navin");
		a1.setTech("Java");


		AlienRepo repo = context.getBean(AlienRepo.class);
		repo.save(a1);

		System.out.println(repo.findAll());
	}

}
