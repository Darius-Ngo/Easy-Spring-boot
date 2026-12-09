package com.example.todo;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

	@GetMapping("/hello")
	public Map<String, String> hello() {
		return Map.of("message", "Xin chào Spring");
	}

    @GetMapping("/hello/{name}")
    public Map<String, String> helloName(@PathVariable String name) {
        return Map.of("message", "Xin chào " + name);
    }

	@GetMapping("/hello/name")
    public Map<String, String> helloNameParam(@RequestParam("name") String name) {
        return Map.of("message", "Xin chào " + name);
    }
}
