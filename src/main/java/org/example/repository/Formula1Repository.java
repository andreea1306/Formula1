package org.example.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.model.Fahrer;
import org.example.model.RennenEreignis;
import org.example.model.Strafe;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Formula1Repository {

    private final ObjectMapper mapper = new ObjectMapper();

    public List<Fahrer> loadFahrer(String filePath) {
        try {
            return mapper.readValue(new File(filePath), new TypeReference<List<Fahrer>>(){});
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public List<RennenEreignis> loadEreignis(String filePath) {
        try {
            return mapper.readValue(new File(filePath), new TypeReference<List<RennenEreignis>>(){});
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public List<Strafe> loadStrafe(String filePath) {
        try {
            return mapper.readValue(new File(filePath), new TypeReference<List<Strafe>>(){});
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}
