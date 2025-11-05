package com.aaa.controller;

import com.aaa.entity.Genre;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Arrays;

@RestController
@RequestMapping("/api/genres")
@CrossOrigin(origins = "*")
public class GenreController {

    @GetMapping
    public List<Genre> getAllGenres() {
        return Arrays.asList(Genre.values());
    }
}
