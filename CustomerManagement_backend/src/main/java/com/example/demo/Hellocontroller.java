package com.example.demo;

import java.util.*;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class Hellocontroller {

	@GetMapping("/json")
	public Map<String,String> sayHello() {
		Map<String,String> map=new HashMap<>();
		
		map.put("Arati", "Jadhav");
		map.put("Hellow from ", "Jason");
		return map;
		}
}
