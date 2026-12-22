package com.example.habittracker;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class HabitControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void createsHabit() throws Exception {
        mvc.perform(post("/api/habits").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Drink water\",\"frequency\":\"DAILY\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("Drink water"));
    }

    @Test
    void rejectsBlankName() throws Exception {
        mvc.perform(post("/api/habits").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\"}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void returnsNotFoundForUnknownHabit() throws Exception {
        mvc.perform(get("/api/habits/9999"))
            .andExpect(status().isNotFound());
    }
}
