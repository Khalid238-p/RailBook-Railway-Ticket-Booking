package com.khalid.railbook.repository;

import com.khalid.railbook.db.Database;
import com.khalid.railbook.model.Train;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Integration test of the SQL layer against a temporary SQLite file. */
public class TrainRepositoryTest {
    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    private TrainRepository repo;

    @Before
    public void setUp() throws IOException {
        String url = "jdbc:sqlite:" + folder.newFile("test.db").getAbsolutePath();
        repo = new TrainRepository(new Database(url));
    }

    @Test
    public void searchIsCaseInsensitiveAndPartial() {
        List<Train> result = repo.search("belag", "MUMB");
        assertEquals(1, result.size());
        assertEquals("11005", result.get(0).getNumber());
    }

    @Test
    public void blankSearchReturnsAllSeededTrains() {
        assertEquals(5, repo.search("", "").size());
    }

    @Test
    public void updateAvailableSeatsIsPersisted() {
        int id = repo.findAll().get(0).getId();
        repo.updateAvailableSeats(id, 7);
        assertEquals(7, repo.findById(id).get().getAvailableSeats());
    }

    @Test
    public void findByIdReturnsEmptyForUnknownTrain() {
        assertFalse(repo.findById(9999).isPresent());
        assertTrue(repo.findById(1).isPresent());
    }
}
