package com.citylist.db;

import com.citylist.service.dto.CityDto;
import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

@Component
public class CityDataLoader implements CommandLineRunner {

  private final CityDbRepository cityDbRepository;

  public CityDataLoader(CityDbRepository cityDbRepository) {
    this.cityDbRepository = cityDbRepository;
  }

  @Override
  public void run(String... args) throws Exception {
    if (!cityDbRepository.searchPage(new com.citylist.service.dto.CitySearchDto(), Pageable.unpaged())
        .isEmpty()) {
      return;
    }

    Path csvPath = Path.of("src/main/resources/test_data/cities.csv");

    List<CityDto> cities = new ArrayList<>();

    try (BufferedReader reader = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8);
        CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT.withFirstRecordAsHeader())) {

      for (CSVRecord record : csvParser) {
        CityDto city = new CityDto();
        city.setId(Long.parseLong(record.get("id")));
        city.setName(record.get("name"));
        city.setPhotoUrl(record.get("photo"));
        cities.add(city);
      }

      cityDbRepository.saveAll(cities);
    }

    System.out.println("✅ Cities loaded from CSV: " + cities.size());
  }
}