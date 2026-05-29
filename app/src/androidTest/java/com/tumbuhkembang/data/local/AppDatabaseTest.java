package com.tumbuhkembang.data.local;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import android.content.Context;
import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.tumbuhkembang.data.local.dao.ChildDao;
import com.tumbuhkembang.data.local.dao.MeasurementDao;
import com.tumbuhkembang.data.local.dao.UserDao;
import com.tumbuhkembang.data.local.db.AppDatabase;
import com.tumbuhkembang.data.local.entity.ChildEntity;
import com.tumbuhkembang.data.local.entity.MeasurementEntity;
import com.tumbuhkembang.data.local.entity.UserEntity;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.io.IOException;
import java.util.List;

@RunWith(AndroidJUnit4.class)
public class AppDatabaseTest {

    private AppDatabase db;
    private UserDao userDao;
    private ChildDao childDao;
    private MeasurementDao measurementDao;

    @Before
    public void createDb() {
        Context context = ApplicationProvider.getApplicationContext();
        // Use an in-memory database for clean, fast instrumentation tests
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase.class)
                .allowMainThreadQueries()
                .build();
        userDao = db.userDao();
        childDao = db.childDao();
        measurementDao = db.measurementDao();
    }

    @After
    public void closeDb() throws IOException {
        db.close();
    }

    @Test
    public void testUserChildMeasurementCrudAndCascadeDelete() {
        // 1. Create and insert a User
        UserEntity user = new UserEntity("rina@example.com", "Rina Ibu Rizky", "password123", System.currentTimeMillis());
        long userId = userDao.insert(user);
        user.id = userId;

        // Verify insertion
        UserEntity fetchedUser = userDao.getByEmail("rina@example.com");
        assertNotNull(fetchedUser);
        assertEquals("Rina Ibu Rizky", fetchedUser.name);

        // 2. Create and insert a Child profile under that User
        ChildEntity child = new ChildEntity(
                userId,
                "Rizky Pratama",
                "2025-09-28",
                "L",
                3200.0,
                49.5,
                33.0,
                "/media/avatar_rizky.png",
                "dr. Budi"
        );
        long childId = childDao.insert(child);
        child.id = childId;

        // Verify child count
        int childCount = childDao.getChildCountByUserId(userId);
        assertEquals(1, childCount);

        List<ChildEntity> children = childDao.getChildrenByUserId(userId);
        assertEquals(1, children.size());
        assertEquals("Rizky Pratama", children.get(0).name);

        // 3. Create and insert a Growth Measurement under the Child profile
        MeasurementEntity measurement = new MeasurementEntity(
                childId,
                "2026-05-28",
                8.5,
                68.0,
                42.0,
                "Rizky sudah bisa tengkurap sendiri",
                System.currentTimeMillis()
        );
        long measurementId = measurementDao.insert(measurement);
        measurement.id = measurementId;

        // Verify measurement exists
        MeasurementEntity fetchedMeasurement = measurementDao.getById(measurementId);
        assertNotNull(fetchedMeasurement);
        assertEquals(8.5, fetchedMeasurement.weight, 0.001);

        // 4. Test Cascade Delete
        // If we delete the child, the growth measurement should be automatically deleted by Room/SQLite
        childDao.delete(child);

        // Verify the child profile is deleted
        ChildEntity deletedChild = childDao.getById(childId);
        assertNull(deletedChild);

        // Verify cascade delete: the measurement record MUST be automatically purged!
        MeasurementEntity purgedMeasurement = measurementDao.getById(measurementId);
        assertNull(purgedMeasurement);
    }
}
