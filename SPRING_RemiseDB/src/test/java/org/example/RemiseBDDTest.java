package org.example;

import org.example.exception.RemiseException;
import org.example.service.RemiseTauxBDD;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.DatabasePopulatorUtils;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class RemiseBDDTest {

    private JdbcTemplate jdbcTemplate;
    private RemiseTauxBDD remiseTauxBDD;

    @BeforeEach
    public void setup() {
        DriverManagerDataSource ds = new DriverManagerDataSource();
        ds.setDriverClassName("org.h2.Driver");
        // Use a unique in-memory database name per test to avoid "table already exists" errors
        String uniqueDbName = "testdb_" + System.nanoTime();
        ds.setUrl("jdbc:h2:mem:" + uniqueDbName + ";DB_CLOSE_DELAY=-1");
        ds.setUsername("sa");
        ds.setPassword("");

        // populate schema and data from resources/schema.sql and resources/data.sql
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
        populator.addScript(new ClassPathResource("schema.sql"));
        populator.addScript(new ClassPathResource("data.sql"));
        DatabasePopulatorUtils.execute(populator, ds);

        jdbcTemplate = new JdbcTemplate(ds);

        remiseTauxBDD = new RemiseTauxBDD(jdbcTemplate);
    }

    @Test
    public void calculer_shouldReturnCorrectReduction_forMatchingRange() {
        double montant = 600.0; // matches 500-10000 range in data.sql (taux 20)
        double reduction = remiseTauxBDD.calculer(montant);
        assertEquals(montant * 0.20, reduction, 1e-9);
    }

    @Test
    public void calculer_shouldReturnZero_whenNoRangeMatches() {
        double montant = 20000.0; // outside inserted ranges
        double reduction = remiseTauxBDD.calculer(montant);
        assertEquals(0.0, reduction, 1e-9);
    }

    @Test
    public void calculer_shouldThrow_forNonPositiveMontant() {
        assertThrows(RemiseException.class, () -> remiseTauxBDD.calculer(0));
    }
}
