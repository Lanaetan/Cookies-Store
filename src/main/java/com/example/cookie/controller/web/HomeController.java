package com.example.cookie.controller.web;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.cookie.entity.Event;
import com.example.cookie.entity.Product;
import com.example.cookie.repository.EventRepository;
import com.example.cookie.repository.ProductRepository;

@Controller
public class HomeController {
	
	private final EventRepository eventRepo;
	private final ProductRepository productRepo;
	
	public HomeController(EventRepository eventRepo, ProductRepository productRepo) {
		this.eventRepo = eventRepo;
		this.productRepo = productRepo;
	}
	
	@GetMapping("/")
	public String home(Model model) {
	    // 1. Load and name events
	    List<Event> events = eventRepo.findAll();
	    model.addAttribute("events", events); // Added explicit key string
	    
	    // 2. Load and name products
	    List<Product> products = productRepo.findAll();
	    model.addAttribute("products", products); // Added explicit key string
	    
	    return "index"; 
	}
	
	@GetMapping("/about")
	public String about(Model model) {
	    
	    return "about"; 
	}
}
