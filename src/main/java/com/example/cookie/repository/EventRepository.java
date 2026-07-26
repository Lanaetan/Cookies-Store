package com.example.cookie.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.cookie.entity.Event;

public interface EventRepository extends JpaRepository<Event, Integer>{

}
